package com.chubb.policy;
import com.chubb.policy.application.*;
import com.chubb.policy.domain.*;
import com.chubb.policy.infrastructure.PolicyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.InjectMocks;import org.mockito.Mock;import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class PolicyServiceTest {
 @Mock PolicyRepository repository; @Mock ApplicationEventPublisher eventPublisher; @InjectMocks PolicyService service;
 @Test void flagMarksEveryRequestedPolicy(){
  Policy p=new Policy("POL-1","Pacific Logistics",LineOfBusiness.MARINE,PolicyStatus.ACTIVE,new java.math.BigDecimal("1200"),"SGD",java.time.LocalDate.now(),java.time.LocalDate.now().plusDays(365),"Singapore","A. Tan");
  UUID id=UUID.randomUUID(); ReflectionTestUtils.setField(p, "id", id); when(repository.findAllById(anySet())).thenReturn(List.of(p));
  assertEquals(1,service.flag(List.of(id))); assertTrue(p.isFlaggedForReview());
 }
 @Test void flagRejectsEmptyIds(){assertThrows(IllegalArgumentException.class,()->service.flag(List.of()));}
}
