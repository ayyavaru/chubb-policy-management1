package com.chubb.policy.infrastructure;

import com.chubb.policy.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.time.LocalDate;
import java.util.UUID;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

public interface PolicyRepository extends JpaRepository<Policy, UUID>, JpaSpecificationExecutor<Policy> {
    long countByStatus(PolicyStatus status);
    long countByExpiryDateBetween(LocalDate from, LocalDate to);
    @Query("select p.lineOfBusiness, sum(p.premiumAmount) from Policy p group by p.lineOfBusiness")
    List<Object[]> premiumTotalsByLineOfBusiness();
}
