package com.hapms.bloodbank.controller;

import com.hapms.bloodbank.model.Donor;
import com.hapms.bloodbank.service.DonorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/donors")
public class DonorController {

    private final DonorService donorService;

    @Autowired
    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @PostMapping
    public ResponseEntity<?> register(@Valid @RequestBody Donor donor) {
        try {
            Donor saved = donorService.registerDonor(donor);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/eligible")
    public ResponseEntity<List<Donor>> getEligibleDonors(@RequestParam String bloodType) {
        return ResponseEntity.ok(donorService.findEligibleDonors(bloodType));
    }

    @PostMapping("/{id}/donations")
    public ResponseEntity<?> recordDonation(@PathVariable Long id,
                                             @RequestParam(required = false) String date) {
        try {
            LocalDate donationDate = date != null ? LocalDate.parse(date) : LocalDate.now();
            Donor updated = donorService.recordDonation(id, donationDate);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
