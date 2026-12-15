package com.exemplo.inventory;

import com.exemplo.inventory.dto.ReservationRequest;
import com.exemplo.inventory.exception.InsufficientStockException;
import com.exemplo.inventory.repository.InventoryRepository;
import com.exemplo.inventory.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class InventoryReservationTests {

    @Autowired
    InventoryService inventoryService;

    @Autowired
    InventoryRepository inventoryRepository;

    @Test
    void onlyOneOfTwoConcurrentReservationsSucceedsWhenStockCoversOnlyOne() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            Future<Boolean> first = pool.submit(reserveAfter(start, "pedido-a", "pixel_8", 60));
            Future<Boolean> second = pool.submit(reserveAfter(start, "pedido-b", "pixel_8", 60));
            start.countDown();

            int successes = (first.get(10, TimeUnit.SECONDS) ? 1 : 0)
                    + (second.get(10, TimeUnit.SECONDS) ? 1 : 0);
            assertThat(successes).isEqualTo(1);
        }
    }

    @Test
    void repeatingTheSameReservationDecreasesStockOnlyOnce() {
        ReservationRequest request = new ReservationRequest("pedido-c", "galaxy_24", 10);
         inventoryService.reserve(request);
         inventoryService.reserve(request);

         assertThat(quantityOf("galaxy_24")).isEqualTo(90);
    }

    @Test
    void releasingReturnsStockOnlyOnce() {
        inventoryService.reserve(new ReservationRequest("pedido-d", "oneplus_12", 30));

        inventoryService.release("pedido-d");
        inventoryService.release("pedido-d");

        assertThat(quantityOf("oneplus_12")).isEqualTo(100);
    }

    private Callable<Boolean> reserveAfter(CountDownLatch start, String orderNumber, String skuCode, int quantity) {
        return () -> {
            start.await();
            try {
                inventoryService.reserve(new ReservationRequest(orderNumber, skuCode, quantity));
                return true;
            } catch (InsufficientStockException e) {
                return false;
            }
        };
    }

    private int quantityOf(String skuCode) {
        return inventoryRepository.findBySkuCode(skuCode).orElseThrow().getQuantity();
    }
}
