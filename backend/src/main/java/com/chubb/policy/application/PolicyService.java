package com.chubb.policy.application;

import com.chubb.policy.domain.*;
import com.chubb.policy.infrastructure.PolicyRepository;
import org.springframework.cache.annotation.*;
import org.springframework.context.ApplicationEventPublisher;
import com.chubb.policy.kafka.event.PolicyEvent;
import com.chubb.policy.kafka.event.PolicyEventRequested;
import java.time.Instant;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional(readOnly=true)
public class PolicyService {
 private final PolicyRepository repository;
 private final ApplicationEventPublisher eventPublisher;
 public PolicyService(PolicyRepository repository, ApplicationEventPublisher eventPublisher){
  this.repository=repository; this.eventPublisher=eventPublisher;
 }
 public Page<Policy> search(String q, PolicyStatus status, LineOfBusiness lob, String region, Boolean flagged, Pageable pageable){
  return repository.findAll(PolicySpecifications.filters(q,status,lob,region,flagged),pageable);
 }
 @Transactional
 @Caching(evict = {
         @CacheEvict(value = "policyById", allEntries = true),
         @CacheEvict(value = "policySummary", allEntries = true)
 })
 public int flag(List<UUID> ids) {

  if (ids == null || ids.isEmpty()) {
   throw new IllegalArgumentException(
           "At least one policy ID is required"
   );
  }

  if (ids.size() > 100) {
   throw new IllegalArgumentException(
           "A maximum of 100 policies can be flagged per request"
   );
  }

  Set<UUID> uniqueIds = new HashSet<>(ids);
  List<Policy> found = repository.findAllById(uniqueIds);

  if (found.size() != uniqueIds.size()) {
   throw new PolicyNotFoundException(
           "One or more policy IDs were not found"
   );
  }

  int newlyFlaggedCount = 0;

  for (Policy policy : found) {

   if (!policy.isFlaggedForReview()) {

    policy.flagForReview();
    newlyFlaggedCount++;

    eventPublisher.publishEvent(
            new PolicyEventRequested(
                    new PolicyEvent(
                            UUID.randomUUID(),
                            "POLICY_FLAGGED_FOR_REVIEW",
                            policy.getId(),
                            policy.getPolicyNumber(),
                            policy.getStatus().name(),
                            true,
                            Instant.now()
                    )
            )
    );
   }
  }

  return newlyFlaggedCount;
 }

 @Transactional
 @Caching(evict={@CacheEvict(value="policyById",allEntries=true),@CacheEvict(value="policySummary",allEntries=true)})
 public Policy updateStatus(UUID id, PolicyStatus newStatus) {
  Policy policy = repository.findById(id).orElseThrow(() -> new PolicyNotFoundException(id));
  if (newStatus == null) throw new IllegalArgumentException("status is required");
  if (policy.getStatus() != newStatus) {
   policy.changeStatus(newStatus);
   eventPublisher.publishEvent(new PolicyEventRequested(new PolicyEvent(
    UUID.randomUUID(), "POLICY_STATUS_CHANGED", policy.getId(), policy.getPolicyNumber(),
    newStatus.name(), policy.isFlaggedForReview(), Instant.now())));
  }
  return policy;
 }

 @Cacheable(value = "policyById", key = "#id")
 public Policy get(UUID id) {
  return repository.findById(id)
          .orElseThrow(() -> new PolicyNotFoundException(id));
 }

 @Cacheable("policySummary") public Map<String,Object> summary(){
  Map<String,Long> statusCounts=new LinkedHashMap<>(); for(PolicyStatus s:PolicyStatus.values())statusCounts.put(s.name(),repository.countByStatus(s));
  Map<String,Object> result=new LinkedHashMap<>(); result.put("totalPolicies",repository.count()); result.put("countsByStatus",statusCounts);
  Map<String,java.math.BigDecimal> premiumByLine=new LinkedHashMap<>();
  repository.premiumTotalsByLineOfBusiness().forEach(row -> premiumByLine.put(((LineOfBusiness)row[0]).name(),(java.math.BigDecimal)row[1]));
  result.put("premiumByLineOfBusiness",premiumByLine);
  result.put("expiringInNext30Days",repository.countByExpiryDateBetween(LocalDate.now(),LocalDate.now().plusDays(30))); return result;
 }
}
