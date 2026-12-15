package com.exemplo.inventory.repository;

import com.exemplo.inventory.model.InventoryReservation;
import com.exemplo.inventory.model.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, Long> {

    /* Busca a reserva de estoque pelo número do pedido (leitura simples, sem bloqueio) */
    Optional<InventoryReservation> findByOrderNumber(String orderNumber);

    /* Busca a reserva de estoque pelo número do pedido aplicando lock pessimista de escrita (FOR UPDATE).
     Evita condições de corrida quando múltiplas requisições tentam confirmar ou cancelar o mesmo pedido */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<InventoryReservation> findWithLockByOrderNumber(String orderNumber);

    /*
     Consulta apenas o código SKU associado a um número de pedido (projeção leve).
     Evita carregar a entidade inteira na memória quando apenas o SKU é necessário
     (ex.: para aplicar lock no produto antes da reserva) */
    @Query("select r.skuCode from InventoryReservation r where r.orderNumber = :orderNumber")
    Optional<String> findSkuCodeByOrderNumber(@Param("orderNumber") String orderNumber);

    /*
     Busca um lote de até 100 reservas com determinado status criadas antes da data/hora limite.
     Utilizado por rotinas agendadas (jobs) para expirar reservas pendentes em lotes controlados,
     aproveitando o índice composto (status, created_at).
     */
    List<InventoryReservation> findTop100ByStatusAndCreatedAtBefore(ReservationStatus status, LocalDateTime limit);

}