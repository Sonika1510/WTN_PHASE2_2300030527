package edu.capstone.inventoryservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

class InventoryStockValidationTest {
    private final UUID product = UUID.randomUUID();
    private final UUID farmer = UUID.randomUUID();
    private final ProductStockRepository stocks = mock(ProductStockRepository.class);
    private final StockReservationRepository reservations = mock(StockReservationRepository.class);
    private final ReservationItemRepository items = mock(ReservationItemRepository.class);
    private final OutboxRepository outbox = mock(OutboxRepository.class);
    private final ProductStock stock = new ProductStock(product, farmer, new BigDecimal("50.000"));
    private final RestClient.Builder client = RestClient.builder().baseUrl("https://product.invalid");
    private final MockRestServiceServer products = MockRestServiceServer.bindTo(client).build();
    private InventoryService service;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        when(stocks.findById(product)).thenReturn(Optional.of(stock));
        when(stocks.save(any(ProductStock.class))).thenAnswer(call -> call.getArgument(0));
        service = new InventoryService(stocks, reservations, items, mock(ProcessedEventRepository.class),
                outbox, client.build(), mock(tools.jackson.databind.ObjectMapper.class), 15);
        mvc = MockMvcBuilders.standaloneSetup(new InventoryController(service))
                .setControllerAdvice(new InventoryApiExceptionHandler()).build();
    }

    private void expectOwner(UUID owner) {
        products.expect(requestTo("https://product.invalid/products/" + product))
                .andRespond(withSuccess("{\"id\":\"" + product + "\",\"farmerId\":\"" + owner + "\"}",
                        MediaType.APPLICATION_JSON));
    }

    private ResultActions correct(String quantity, String role) throws Exception {
        return mvc.perform(put("/inventory/products/{id}", product)
                .header("X-User-Id", farmer).header("X-User-Role", role)
                .contentType(MediaType.APPLICATION_JSON).content("{\"availableKg\":" + quantity + "}"));
    }

    @AfterEach
    void noReservationOrEventWrites() {
        products.verify();
        verifyNoInteractions(outbox, reservations, items);
    }

    @ParameterizedTest
    @CsvSource({"0.000,0.000", "0.001,0.001", "50.000,50.000", "1.0000,1.000",
            "1.2340,1.234", "999999999.999,999999999.999", "999999999.9990,999999999.999"})
    void acceptsExactValues(String input, String expected) throws Exception {
        expectOwner(farmer);
        correct(input, "FARMER").andExpect(status().isOk());
        assertEquals(new BigDecimal(expected), stock.getAvailableKg());
        assertEquals(BigDecimal.ZERO, stock.getReservedKg());
        verify(stocks).save(stock);
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "-1.000", "1000000000.000", "1e9"})
    void dtoRejectsBeforeLookup(String input) throws Exception {
        correct(input, "FARMER").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.availableKg").exists());
        verifyNoInteractions(stocks);
        assertEquals(new BigDecimal("50.000"), stock.getAvailableKg());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.2345", "1.0001", "1e-4"})
    void rejectsPrecisionWithoutRounding(String input) throws Exception {
        expectOwner(farmer);
        correct(input, "FARMER").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("0.001")));
        assertEquals(new BigDecimal("50.000"), stock.getAvailableKg());
        verify(stocks, never()).save(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"-1.000", "1000000000.000", "1.2345"})
    void directServiceAlsoRejectsInvalidInput(String input) {
        expectOwner(farmer);
        var error = assertThrows(ResponseStatusException.class, () ->
                service.correctStock(farmer, product, input == null ? null : new BigDecimal(input)));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals(new BigDecimal("50.000"), stock.getAvailableKg());
        verify(stocks, never()).save(any());
    }

    @Test
    void fullReleaseFitsAfterCorrectionAtCombinedLimit() throws Exception {
        expectOwner(farmer);
        var held = new BigDecimal("0.001");
        assertTrue(stock.reserve(held));
        correct("999999999.998", "FARMER").andExpect(status().isOk());
        assertEquals(held, stock.getReservedKg());
        assertEquals(new BigDecimal("999999999.998"), stock.getAvailableKg());
        verify(stocks).save(stock);
        stock.release(held);
        assertEquals(new BigDecimal("999999999.999"), stock.getAvailableKg());
        assertEquals(new BigDecimal("0.000"), stock.getReservedKg());
    }

    @Test
    void combinedOverflowByOneGramLeavesBothBalancesIntact() throws Exception {
        expectOwner(farmer);
        assertTrue(stock.reserve(new BigDecimal("0.001")));
        correct("999999999.999", "FARMER").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("reserved")));
        assertEquals(new BigDecimal("49.999"), stock.getAvailableKg());
        assertEquals(new BigDecimal("0.001"), stock.getReservedKg());
        verify(stocks, never()).save(any());
    }

    @Test
    void zeroAvailableDoesNotCancelHeldStock() throws Exception {
        expectOwner(farmer);
        assertTrue(stock.reserve(new BigDecimal("5.000")));
        correct("0", "FARMER").andExpect(status().isOk());
        assertEquals(new BigDecimal("0.000"), stock.getAvailableKg());
        assertEquals(new BigDecimal("5.000"), stock.getReservedKg());
    }

    @Test
    void initializesMissingStockForOwner() throws Exception {
        expectOwner(farmer);
        when(stocks.findById(product)).thenReturn(Optional.empty());
        correct("50", "FARMER").andExpect(status().isOk());
        verify(stocks).save(argThat(s -> farmer.equals(s.getFarmerId()) && product.equals(s.getProductId())
                && s.getReservedKg().signum() == 0 && new BigDecimal("50.000").equals(s.getAvailableKg())));
    }

    @Test
    void wrongRoleCannotCorrect() throws Exception {
        correct("1", "RETAILER").andExpect(status().isForbidden());
        verifyNoInteractions(stocks);
    }

    @Test
    void wrongProductOwnerCannotCorrect() throws Exception {
        expectOwner(UUID.randomUUID());
        correct("1", "FARMER").andExpect(status().isForbidden());
        verifyNoInteractions(stocks);
    }

    @Test
    void wrongStockOwnerCannotCorrect() throws Exception {
        expectOwner(farmer);
        var other = new ProductStock(product, UUID.randomUUID(), BigDecimal.TEN);
        when(stocks.findById(product)).thenReturn(Optional.of(other));
        correct("1", "FARMER").andExpect(status().isForbidden());
        assertEquals(BigDecimal.TEN, other.getAvailableKg());
        verify(stocks, never()).save(any());
    }
}
