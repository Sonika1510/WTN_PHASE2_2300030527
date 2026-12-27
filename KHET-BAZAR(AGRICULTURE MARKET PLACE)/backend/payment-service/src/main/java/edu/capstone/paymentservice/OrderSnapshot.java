package edu.capstone.paymentservice;

import edu.capstone.paymentservice.OrderStatusValue;
import java.math.BigDecimal;
import java.util.UUID;

public record OrderSnapshot(UUID id, UUID buyerId, UUID farmerId, BigDecimal total, OrderStatusValue status) {}
