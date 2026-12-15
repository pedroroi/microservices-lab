package com.exemplo.inventory.repository;

import com.exemplo.inventory.model.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    // Consulta para saber se o produto do codigo x tem na quantidade igual ou superior
    boolean existsBySkuCodeAndQuantityGreaterThanEqual(String skuCode, Integer quantity);

    // Busca o registro de estoque pelo SKU para consulta simples (sem bloqueio no banco)
    Optional<Inventory> findBySkuCode(String skuCode);

    /* Busca o registro pelo SKU aplicando lock pessimista de escrita (SELECT ... FOR UPDATE).
     Bloqueia a linha no banco até o fim da transação, impedindo que requisições simultâneas
     leiam ou alterem o mesmo saldo ao mesmo tempo (evita condição de corrida / venda duplicada) */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Inventory> findWithLockBySkuCode(String skuCode);
}
