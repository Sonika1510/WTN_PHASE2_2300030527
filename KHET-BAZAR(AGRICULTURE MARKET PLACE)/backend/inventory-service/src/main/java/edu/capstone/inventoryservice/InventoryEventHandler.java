package edu.capstone.inventoryservice;

import edu.capstone.events.MarketplaceEvent;
import java.time.Instant;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventHandler {
    private final InventoryService inventory;

    public InventoryEventHandler(InventoryService inventory) { this.inventory = inventory; }

    public void handle(MarketplaceEvent event, String topic) {
        retry(() -> inventory.process(event, topic));
    }

    public void expire(java.util.UUID orderId) {
        retry(() -> inventory.expire(orderId, Instant.now()));
    }

    private void retry(Runnable operation) {
        for (int attempt = 0; attempt < 5; attempt++) {
            try {
                operation.run();
                return;
            } catch (OptimisticLockingFailureException | DataIntegrityViolationException exception) {
                if (attempt == 4) throw exception;
                try {
                    Thread.sleep(20L * (attempt + 1));
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted while retrying stock update", interrupted);
                }
            }
        }
    }
}
