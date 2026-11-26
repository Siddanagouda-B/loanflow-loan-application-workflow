package com.loanflow.controller;
import com.loanflow.model.*; import com.loanflow.repo.*; import com.loanflow.service.AuditService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.*; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.util.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/loans")
public class LoanController {
 private final LoanApplicationRepository loans; private final CustomerRepository customers; private final AuditService audit;
 public LoanController(LoanApplicationRepository l,CustomerRepository c,AuditService a){loans=l;customers=c;audit=a;}
 public record LoanRequest(@NotBlank String loanType,@NotNull @DecimalMin("1000.00") BigDecimal requestedAmount,@NotNull @Min(3) @Max(360) Integer tenureMonths,@NotBlank String purpose){}
 @PostMapping public ResponseEntity<?> create(@Valid @RequestBody LoanRequest r,Authentication auth){
  Customer c=customers.findByUserUsername(auth.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"Customer profile required"));
  LoanApplication x=loans.save(new LoanApplication(c,r.loanType(),r.requestedAmount(),r.tenureMonths(),r.purpose()));
  audit.record(auth.getName(),"APPLICATION_SUBMITTED","LOAN_APPLICATION",x.getId(),"Loan request submitted");
  return ResponseEntity.status(201).body(x);
 }
 @GetMapping public List<LoanApplication> all(Authentication a){
  if(hasRole(a,"ADMIN")||hasRole(a,"LOAN_OFFICER")||hasRole(a,"APPROVER"))return loans.findAll();
  return loans.findByCustomerUserUsername(a.getName());
 }
 @GetMapping("/{id}") public LoanApplication one(@PathVariable Long id,Authentication a){LoanApplication x=loans.findById(id).orElseThrow();
  if(!hasRole(a,"ADMIN")&&!hasRole(a,"LOAN_OFFICER")&&!hasRole(a,"APPROVER")&&!x.getCustomer().getUser().getUsername().equals(a.getName()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  return x;}
 @PatchMapping("/{id}/status") @PreAuthorize("hasAnyRole('ADMIN','LOAN_OFFICER')")
 public LoanApplication status(@PathVariable Long id,@RequestBody Map<String,String> body,Authentication a){
  LoanApplication x=loans.findById(id).orElseThrow(); ApplicationStatus next=ApplicationStatus.valueOf(body.get("status"));
  boolean valid=(x.getStatus()==ApplicationStatus.SUBMITTED&&(next==ApplicationStatus.DOCUMENTS_PENDING||next==ApplicationStatus.UNDER_REVIEW||next==ApplicationStatus.REJECTED))
   ||(x.getStatus()==ApplicationStatus.DOCUMENTS_PENDING&&(next==ApplicationStatus.UNDER_REVIEW||next==ApplicationStatus.REJECTED))
   ||(x.getStatus()==ApplicationStatus.UNDER_REVIEW&&(next==ApplicationStatus.APPROVED||next==ApplicationStatus.REJECTED));
  if(!valid)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid status transition");
  if(next==ApplicationStatus.APPROVED)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only an approver can approve a loan");
  ApplicationStatus old=x.getStatus();x.setStatus(next);x=loans.save(x);audit.record(a.getName(),"STATUS_CHANGED","LOAN_APPLICATION",id,old+" -> "+next);return x;
 }
 private boolean hasRole(Authentication a,String role){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_"+role));}
}
