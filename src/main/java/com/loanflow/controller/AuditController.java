package com.loanflow.controller;
import com.loanflow.model.AuditLog;import com.loanflow.repo.AuditLogRepository;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/audit-logs") public class AuditController {
 private final AuditLogRepository repo;public AuditController(AuditLogRepository r){repo=r;}
 @GetMapping @PreAuthorize("hasAnyRole('ADMIN','LOAN_OFFICER','APPROVER')") public List<AuditLog> all(){return repo.findAllByOrderByCreatedAtDesc();}
}
