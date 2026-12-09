package com.chubb.policy.application;

import com.chubb.policy.domain.*;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.*;

public final class PolicySpecifications {
 private PolicySpecifications() {}
 public static Specification<Policy> filters(String search, PolicyStatus status, LineOfBusiness lob, String region, Boolean flagged) {
  return (root, query, cb) -> {
   List<Predicate> p=new ArrayList<>();
   if(search!=null&&!search.isBlank()){String q="%"+search.toLowerCase(Locale.ROOT)+"%"; p.add(cb.or(cb.like(cb.lower(root.get("policyNumber")),q),cb.like(cb.lower(root.get("policyholderName")),q),cb.like(cb.lower(root.get("underwriter")),q)));}
   if(status!=null)p.add(cb.equal(root.get("status"),status));
   if(lob!=null)p.add(cb.equal(root.get("lineOfBusiness"),lob));
   if(region!=null&&!region.isBlank())p.add(cb.equal(cb.lower(root.get("region")),region.toLowerCase(Locale.ROOT)));
   if(flagged!=null)p.add(cb.equal(root.get("flaggedForReview"),flagged));
   return cb.and(p.toArray(Predicate[]::new));
  };
 }
}
