package com.hapms.bloodbank.repository;

import com.hapms.bloodbank.model.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DonorRepository extends JpaRepository<Donor, Long> {

    /**
     * All queries here use parameterized JPQL (:bloodType, :email) rather
     * than string concatenation. This is the actual mechanism that closes
     * off SQL-injection — Spring Data binds parameters through JDBC
     * PreparedStatements under the hood, so user input is never spliced
     * directly into the SQL string regardless of what characters it
     * contains.
     */
    @Query("SELECT d FROM Donor d WHERE d.bloodType = :bloodType AND d.eligible = true")
    List<Donor> findEligibleDonorsByBloodType(@Param("bloodType") String bloodType);

    Optional<Donor> findByEmail(String email);

    boolean existsByEmail(String email);
}
