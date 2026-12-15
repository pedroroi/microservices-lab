package com.exemplo.inventory.service;

import com.exemplo.inventory.model.InventoryReservation;
import com.exemplo.inventory.model.ReservationStatus;
import com.exemplo.inventory.repository.InventoryReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class StaleReservationMonitor {

    private final InventoryReservationRepository reservationRepository;

    @Value("${inventory.reservation.stale-after}")
    private Duration staleAfter;

    @Scheduled(fixedDelayString = "${inventory.reservation.check-interval}")
    public void reportStaleReservations() {
        List<InventoryReservation> stale = reservationRepository.findTop100ByStatusAndCreatedAtBefore(
                ReservationStatus.RESERVED, LocalDateTime.now().minus(staleAfter)
        );
        stale.forEach(r -> log.warn(
                "Reserva sem confirmação há mais de {}: orderNumber={}, skuCode={}, quantity={}",
                staleAfter, r.getOrderNumber(), r.getSkuCode(), r.getQuantity()
                ));
    }
}
