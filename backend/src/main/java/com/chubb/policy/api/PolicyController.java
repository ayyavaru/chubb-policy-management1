package com.chubb.policy.api;

import com.chubb.policy.application.PolicyService;
import com.chubb.policy.domain.LineOfBusiness;
import com.chubb.policy.domain.Policy;
import com.chubb.policy.domain.PolicyStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/policies")
public class PolicyController {

 private final PolicyService service;

 public PolicyController(PolicyService service) {
  this.service = service;
 }

 // Search, filter, sort and paginate policies
 @GetMapping
 public Page<PolicyResponse> list(
         @RequestParam(required = false) String search,
         @RequestParam(required = false) PolicyStatus status,
         @RequestParam(required = false) LineOfBusiness lineOfBusiness,
         @RequestParam(required = false) String region,
         @RequestParam(required = false) Boolean flaggedForReview,
         @RequestParam(defaultValue = "0") int page,
         @RequestParam(defaultValue = "20") int size,
         @RequestParam(defaultValue = "policyNumber") String sortBy,
         @RequestParam(defaultValue = "asc") String sortDirection) {

  if (page < 0 || size < 1 || size > 100) {
   throw new IllegalArgumentException(
           "page must be >= 0 and size must be between 1 and 100"
   );
  }

  Set<String> allowedSortFields = Set.of(
          "policyNumber",
          "policyholderName",
          "premiumAmount",
          "effectiveDate",
          "expiryDate",
          "status",
          "createdAt"
  );

  if (!allowedSortFields.contains(sortBy)) {
   throw new IllegalArgumentException(
           "Unsupported sortBy field: " + sortBy
   );
  }

  Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection)
          ? Sort.Direction.DESC
          : Sort.Direction.ASC;

  Sort sort = Sort.by(direction, sortBy);

  return service.search(
          search,
          status,
          lineOfBusiness,
          region,
          flaggedForReview,
          PageRequest.of(page, size, sort)
  ).map(PolicyResponse::from);
 }

 // Get policy by ID
 @GetMapping("/{id}")
 public PolicyResponse get(@PathVariable UUID id) {
  return PolicyResponse.from(service.get(id));
 }

 // Update policy status
 @PatchMapping("/{id}/status")
 public PolicyResponse updateStatus(
         @PathVariable UUID id,
         @Valid @RequestBody StatusRequest request) {

  return PolicyResponse.from(
          service.updateStatus(id, request.status())
  );
 }

 // Bulk flag policies for review
 @PatchMapping("/flag")
 public Map<String, Object> flag(
         @Valid @RequestBody FlagRequest request) {

  int count = service.flag(request.policyIds());

  return Map.of(
          "flaggedCount", count,
          "message", "Policies flagged for review"
  );
 }

 // Get policy summary
 @GetMapping("/summary")
 public Map<String, Object> summary() {
  return service.summary();
 }

 // Request DTOs
 public record FlagRequest(
         @NotEmpty(message = "At least one policy ID is required")
         List<UUID> policyIds
 ) {
 }

 public record StatusRequest(
         @NotNull(message = "Policy status is required")
         PolicyStatus status
 ) {
 }

 // Response DTO
 public record PolicyResponse(
         UUID id,
         String policyNumber,
         String policyholderName,
         LineOfBusiness lineOfBusiness,
         PolicyStatus status,
         BigDecimal premiumAmount,
         String currency,
         LocalDate effectiveDate,
         LocalDate expiryDate,
         String region,
         String underwriter,
         boolean flaggedForReview,
         Instant createdAt,
         Instant updatedAt
 ) {

  public static PolicyResponse from(Policy policy) {
   return new PolicyResponse(
           policy.getId(),
           policy.getPolicyNumber(),
           policy.getPolicyholderName(),
           policy.getLineOfBusiness(),
           policy.getStatus(),
           policy.getPremiumAmount(),
           policy.getCurrency(),
           policy.getEffectiveDate(),
           policy.getExpiryDate(),
           policy.getRegion(),
           policy.getUnderwriter(),
           policy.isFlaggedForReview(),
           policy.getCreatedAt(),
           policy.getUpdatedAt()
   );
  }
 }
}
