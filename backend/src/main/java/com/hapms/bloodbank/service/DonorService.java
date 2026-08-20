package com.hapms.bloodbank.service;

import com.hapms.bloodbank.model.Donor;
import com.hapms.bloodbank.repository.DonorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class DonorService {

    private static final int MINIMUM_DAYS_BETWEEN_DONATIONS = 56; // ~8 weeks, standard whole-blood interval
    private static final int MINIMUM_DONOR_AGE = 17;

    private final DonorRepository donorRepository;

    @Autowired
    public DonorService(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }

    public Donor registerDonor(Donor donor) {
        if (donorRepository.existsByEmail(donor.getEmail())) {
            throw new IllegalArgumentException("A donor with this email is already registered");
        }
        int age = Period.between(donor.getDateOfBirth(), LocalDate.now()).getYears();
        if (age < MINIMUM_DONOR_AGE) {
            throw new IllegalArgumentException("Donor does not meet minimum age requirement");
        }
        return donorRepository.save(donor);
    }

    public List<Donor> findEligibleDonors(String bloodType) {
        return donorRepository.findEligibleDonorsByBloodType(bloodType);
    }

    /**
     * Recalculates donor eligibility based on the minimum interval since
     * their last donation. Called after recording a new donation.
     */
    public Donor recordDonation(Long donorId, LocalDate donationDate) {
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new IllegalArgumentException("Donor not found: " + donorId));
        donor.setLastDonationDate(donationDate);
        donor.setEligible(false); // becomes ineligible again until the interval passes
        return donorRepository.save(donor);
    }

    /**
     * Re-checks eligibility for all donors whose last donation was long
     * enough ago that they should be eligible again. In production this
     * would run as a scheduled job rather than on-demand.
     */
    public void refreshEligibility() {
        LocalDate cutoff = LocalDate.now().minusDays(MINIMUM_DAYS_BETWEEN_DONATIONS);
        for (Donor donor : donorRepository.findAll()) {
            if (!donor.isEligible() && donor.getLastDonationDate() != null
                    && donor.getLastDonationDate().isBefore(cutoff)) {
                donor.setEligible(true);
                donorRepository.save(donor);
            }
        }
    }
}
