package com.hapms.bloodbank.service;

import com.hapms.bloodbank.model.BloodUnit;
import com.hapms.bloodbank.repository.BloodInventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class InventoryService {

    private final BloodInventoryRepository inventoryRepository;

    @Autowired
    public InventoryService(BloodInventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Cached because this is queried constantly (dashboard views, every
     * request-fulfillment check) but only changes when a unit is
     * collected, issued, or expires.
     */
    @Cacheable(value = "inventoryCounts", key = "#bloodType")
    public long getAvailableCount(String bloodType) {
        return inventoryRepository.countAvailableByBloodType(bloodType);
    }

    public List<BloodUnit> getAvailableUnits(String bloodType) {
        return inventoryRepository.findAvailableByBloodType(bloodType);
    }

    /**
     * Any write to inventory must evict the cached count for that blood
     * type — otherwise the cache would serve stale availability numbers,
     * which is a real risk in a system tracking a medical resource.
     */
    @CacheEvict(value = "inventoryCounts", key = "#unit.bloodType")
    public BloodUnit addUnit(BloodUnit unit) {
        return inventoryRepository.save(unit);
    }

    @CacheEvict(value = "inventoryCounts", allEntries = true)
    public BloodUnit updateUnitStatus(Long unitId, BloodUnit.UnitStatus newStatus) {
        BloodUnit unit = inventoryRepository.findById(unitId)
                .orElseThrow(() -> new IllegalArgumentException("Blood unit not found: " + unitId));
        unit.setStatus(newStatus);
        return inventoryRepository.save(unit);
    }

    public List<BloodUnit> findExpiringSoon(int daysAhead) {
        return inventoryRepository.findExpiringBefore(LocalDate.now().plusDays(daysAhead));
    }
}
