package com.exemplo.inventory.service;

import com.exemplo.inventory.dto.ReservationRequest;
import com.exemplo.inventory.dto.ReservationResponse;
import com.exemplo.inventory.exception.InsufficientStockException;
import com.exemplo.inventory.exception.InvalidReservationException;
import com.exemplo.inventory.exception.ReservationNotFoundException;
import com.exemplo.inventory.exception.UnknownSkuException;
import com.exemplo.inventory.model.Inventory;
import com.exemplo.inventory.model.InventoryReservation;
import com.exemplo.inventory.model.ReservationStatus;
import com.exemplo.inventory.repository.InventoryRepository;
import com.exemplo.inventory.repository.InventoryReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository reservationRepository;

    @Transactional(readOnly = true)
    public boolean isInStock(String skuCode, Integer quantity) {
        return inventoryRepository.existsBySkuCodeAndQuantityGreaterThanEqual(skuCode, quantity);
    }

    @Transactional
    public ReservationResponse reserve(ReservationRequest request) {

        // Trava a linha do produto. Reservas do mesmo SKU passam a esperar em fila
        Inventory inventory = inventoryRepository.findWithLockBySkuCode(request.skuCode())
                .orElseThrow(() -> new UnknownSkuException(request.skuCode()));

        // Já com a trava, verifica se este pedido já reservou (repetição segura)
        Optional<InventoryReservation> existing = reservationRepository.findByOrderNumber(request.orderNumber());
        if (existing.isPresent()) {
            InventoryReservation reservation = existing.get();
            if (!reservation.getSkuCode().equals(request.skuCode())
                || !reservation.getQuantity().equals(request.quantity())) {
                throw new InvalidReservationException(
                        "O pedido %s já tem uma reserva com outros dados.".formatted(request.orderNumber()));
            }
            log.info("Reserva repetida, devolvendo a existente: orderNumber={}", request.orderNumber());
            return ReservationResponse.from(reservation);
        }

        // Confere e abate
        if (inventory.getQuantity() < request.quantity()) {
            throw new InsufficientStockException(request.skuCode(), request.quantity());
        }

        inventory.setQuantity(inventory.getQuantity() - request.quantity());

        InventoryReservation saved = reservationRepository.save(
                InventoryReservation.reserve(request.orderNumber(), request.skuCode(), request.quantity()));
                log.info("Estoque reservado: orderNumber={}, quantity={}, restante={}",
                        saved.getOrderNumber(), saved.getQuantity(), inventory.getQuantity());
                return ReservationResponse.from(saved);
    }

    @Transactional
    public void confirm(String orderNumber) {
        InventoryReservation reservation = reservationRepository.findWithLockByOrderNumber(orderNumber)
                .orElseThrow(() -> new ReservationNotFoundException(orderNumber));
        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            throw new InvalidReservationException(
                    "A reserva do pedido %s já foi liberada.".formatted(orderNumber)
            );
        }
        reservation.confirm();
        log.info("Reserva confirmada: orderNumber={}", orderNumber);
    }

    @Transactional
    public void release(String orderNumber) {
        Optional<String> skuCode = reservationRepository.findSkuCodeByOrderNumber(orderNumber);
        if (skuCode.isEmpty()) {
            log.info("Nada a liberar: orderNumber={}", orderNumber);
            return;
        }

        // Mesma ordem de travas do reserve(): primeiro o produto, depois a reserva
        Inventory inventory = inventoryRepository.findWithLockBySkuCode(skuCode.get())
                .orElseThrow();
        InventoryReservation reservation = reservationRepository.findWithLockByOrderNumber(orderNumber)
                .orElseThrow();

        if (reservation.getStatus() == ReservationStatus.RESERVED) {
            log.info("Reserva não está pendente, naada a liberar: orderNumber={}, status={}",
                    orderNumber, reservation.getStatus());
            return;
        }

        inventory.setQuantity(inventory.getQuantity() - reservation.getQuantity());
        reservation.release();
        log.info("Reserva liberada: orderNumber={}, devolvidas={}", orderNumber, reservation.getQuantity());
    }

}
