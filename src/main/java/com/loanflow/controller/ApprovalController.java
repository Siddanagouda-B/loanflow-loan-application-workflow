package com.loanflow.controller;
import com.loanflow.model.*;import com.loanflow.repo.*;import com.loanflow.service.AuditService;
import org.springframework.http.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/loans/{loanId}/approvals")
public class ApprovalController {
 private final LoanApplicationRepository loans;private final ApprovalRepository approvals;private final AuditService audit;
 public ApprovalController(LoanApplicationRepository l,ApprovalRepository a,AuditService au){loans=l;approvals=a;audit=au;}
 @PostMapping @PreAuthorize("hasAnyRole('ADMIN','APPROVER')") public ResponseEntity<?> decide(@PathVariable Long loanId,@RequestBody Map<String,String> b,Authentication auth){
  LoanApplication x=loans.findById(loanId).orElseThrow();String decision=b.get("decision");
  if(!List.of("APPROVED","REJECTED").contains(decision))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Decision must be APPROVED or REJECTED");
  if(x.getStatus()!=ApplicationStatus.UNDER_REVIEW)throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Application must be UNDER_REVIEW before final decision");
  if(decision.equals("APPROVED")){x.setStatus(ApplicationStatus.APPROVED);}else{x.setStatus(ApplicationStatus.REJECTED);}
  loans.save(x);Approval ap=approvals.save(new Approval(x,decision,b.getOrDefault("comments",""),auth.getName()));
  audit.record(auth.getName(),"LOAN_"+decision,"LOAN_APPLICATION",loanId,b.getOrDefault("comments","Final decision recorded"));return ResponseEntity.status(201).body(ap);
 }
 @GetMapping public List<Approval> list(@PathVariable Long loanId){return approvals.findByApplicationId(loanId);}
}
