package com.hapms.bloodbank;

import com.hapms.bloodbank.model.BloodUnit;
import com.hapms.bloodbank.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class InventoryServiceTest {

    @Autowired
    private InventoryService inventoryService;

    private BloodUnit newUnit(String bloodType, long donorId) {
        BloodUnit unit = new BloodUnit();
        unit.setBloodType(bloodType);
        unit.setDonorId(donorId);
        unit.setCollectionDate(LocalDate.now());
        unit.setExpirationDate(LocalDate.now().plusDays(42));
        return unit;
    }

    @Test
    void addingUnitIncreasesAvailableCount() {
        long before = inventoryService.getAvailableCount("A+");
        inventoryService.addUnit(newUnit("A+", 1L));
        long after = inventoryService.getAvailableCount("A+");
        assertEquals(before + 1, after);
    }

    @Test
    void issuingUnitDecreasesAvailableCount() {
        BloodUnit unit = inventoryService.addUnit(newUnit("B-", 2L));
        long beforeIssue = inventoryService.getAvailableCount("B-");

        inventoryService.updateUnitStatus(unit.getId(), BloodUnit.UnitStatus.ISSUED);
        long afterIssue = inventoryService.getAvailableCount("B-");

        assertEquals(beforeIssue - 1, afterIssue);
    }

    @Test
    void findsUnitsExpiringSoon() {
        BloodUnit soonToExpire = newUnit("O-", 3L);
        soonToExpire.setExpirationDate(LocalDate.now().plusDays(2));
        inventoryService.addUnit(soonToExpire);

        BloodUnit notExpiringSoon = newUnit("O-", 4L);
        notExpiringSoon.setExpirationDate(LocalDate.now().plusDays(40));
        inventoryService.addUnit(notExpiringSoon);

        List<BloodUnit> expiring = inventoryService.findExpiringSoon(7);
        assertTrue(expiring.stream().anyMatch(u -> u.getDonorId().equals(3L)));
        assertFalse(expiring.stream().anyMatch(u -> u.getDonorId().equals(4L)));
    }

    @Test
    void rejectsStatusUpdateForNonexistentUnit() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.updateUnitStatus(99999L, BloodUnit.UnitStatus.ISSUED));
    }
}
