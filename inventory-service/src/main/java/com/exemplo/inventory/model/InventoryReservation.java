package com.exemplo.inventory.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "t_inventory_reservation")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryReservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderNumber;
    private String skuCode;
    private Integer quantity;

    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    private ReservationStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static InventoryReservation reserve(String orderNumber, String skuCode, Integer quantity) {
        InventoryReservation reservation = new InventoryReservation();

        reservation.orderNumber = orderNumber;
        reservation.skuCode = skuCode;
        reservation.quantity = quantity;
        reservation.status = ReservationStatus.RESERVED;
        reservation.createdAt = LocalDateTime.now();
        reservation.updatedAt = reservation.createdAt;
        return reservation;
    }

    public void confirm() {
        this.status = ReservationStatus.CONFIRMED;
        this.updatedAt = LocalDateTime.now();
    }

    public void release() {
        this.status = ReservationStatus.RELEASED;
        this.updatedAt = LocalDateTime.now();
    }

}
