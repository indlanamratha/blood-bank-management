package com.hapms.bloodbank.controller;

import com.hapms.bloodbank.model.BloodUnit;
import com.hapms.bloodbank.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    @Autowired
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getAvailableCount(@RequestParam String bloodType) {
        long count = inventoryService.getAvailableCount(bloodType);
        return ResponseEntity.ok(Map.of("bloodType", bloodType, "availableUnits", count));
    }

    @GetMapping("/units")
    public ResponseEntity<List<BloodUnit>> getAvailableUnits(@RequestParam String bloodType) {
        return ResponseEntity.ok(inventoryService.getAvailableUnits(bloodType));
    }

    @PostMapping("/units")
    public ResponseEntity<BloodUnit> addUnit(@Valid @RequestBody BloodUnit unit) {
        BloodUnit saved = inventoryService.addUnit(unit);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PatchMapping("/units/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam BloodUnit.UnitStatus status) {
        try {
            BloodUnit updated = inventoryService.updateUnitStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/expiring")
    public ResponseEntity<List<BloodUnit>> getExpiringSoon(@RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(inventoryService.findExpiringSoon(days));
    }
}
