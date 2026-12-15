package com.exemplo.inventory.controller;

import com.exemplo.inventory.dto.ReservationRequest;
import com.exemplo.inventory.dto.ReservationResponse;
import com.exemplo.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping
    public boolean isInStock(@RequestParam String skuCode, @RequestParam Integer quantity){
        return inventoryService.isInStock(skuCode, quantity);
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserve(@Valid @RequestBody ReservationRequest request){
        return inventoryService.reserve(request);
    }

    @PostMapping("/reservations/{orderNumber}/confirmation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirm(@PathVariable String orderNumber) {
        inventoryService.confirm(orderNumber);
    }

    @DeleteMapping("/reservations/{orderNumber}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@PathVariable String orderNumber) {
        inventoryService.release(orderNumber);
    }

}
