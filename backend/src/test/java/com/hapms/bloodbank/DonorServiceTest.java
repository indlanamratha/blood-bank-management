package com.hapms.bloodbank;

import com.hapms.bloodbank.model.Donor;
import com.hapms.bloodbank.service.DonorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class DonorServiceTest {

    @Autowired
    private DonorService donorService;

    @Test
    void registersEligibleDonorSuccessfully() {
        Donor donor = new Donor();
        donor.setFirstName("Maria");
        donor.setLastName("Santos");
        donor.setEmail("maria.santos@example.com");
        donor.setBloodType("O-");
        donor.setDateOfBirth(LocalDate.now().minusYears(28));

        Donor saved = donorService.registerDonor(donor);

        assertNotNull(saved.getId());
        assertTrue(saved.isEligible());
    }

    @Test
    void rejectsDonorBelowMinimumAge() {
        Donor donor = new Donor();
        donor.setFirstName("Alex");
        donor.setLastName("Young");
        donor.setEmail("alex.young@example.com");
        donor.setBloodType("A+");
        donor.setDateOfBirth(LocalDate.now().minusYears(15));

        assertThrows(IllegalArgumentException.class, () -> donorService.registerDonor(donor));
    }

    @Test
    void rejectsDuplicateEmailRegistration() {
        Donor donor1 = new Donor();
        donor1.setFirstName("Sam");
        donor1.setLastName("Lee");
        donor1.setEmail("sam.lee@example.com");
        donor1.setBloodType("B+");
        donor1.setDateOfBirth(LocalDate.now().minusYears(30));
        donorService.registerDonor(donor1);

        Donor donor2 = new Donor();
        donor2.setFirstName("Samuel");
        donor2.setLastName("Lee");
        donor2.setEmail("sam.lee@example.com"); // same email
        donor2.setBloodType("AB+");
        donor2.setDateOfBirth(LocalDate.now().minusYears(25));

        assertThrows(IllegalArgumentException.class, () -> donorService.registerDonor(donor2));
    }

    @Test
    void donationMarksDonorTemporarilyIneligible() {
        Donor donor = new Donor();
        donor.setFirstName("Priya");
        donor.setLastName("Nair");
        donor.setEmail("priya.nair@example.com");
        donor.setBloodType("AB-");
        donor.setDateOfBirth(LocalDate.now().minusYears(35));
        Donor saved = donorService.registerDonor(donor);

        assertTrue(saved.isEligible());
        Donor afterDonation = donorService.recordDonation(saved.getId(), LocalDate.now());
        assertFalse(afterDonation.isEligible());
        assertEquals(LocalDate.now(), afterDonation.getLastDonationDate());
    }

    @Test
    void findsEligibleDonorsByBloodType() {
        Donor donor = new Donor();
        donor.setFirstName("Chen");
        donor.setLastName("Wu");
        donor.setEmail("chen.wu@example.com");
        donor.setBloodType("O+");
        donor.setDateOfBirth(LocalDate.now().minusYears(40));
        donorService.registerDonor(donor);

        List<Donor> results = donorService.findEligibleDonors("O+");
        assertFalse(results.isEmpty());
        assertTrue(results.stream().anyMatch(d -> d.getEmail().equals("chen.wu@example.com")));
    }
}
