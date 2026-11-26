package com.loanflow.service;
import com.loanflow.model.AuditLog; import com.loanflow.repo.AuditLogRepository; import org.springframework.stereotype.Service;
@Service public class AuditService {
 private final AuditLogRepository repo; public AuditService(AuditLogRepository r){repo=r;}
 public void record(String actor,String action,String type,Long id,String details){repo.save(new AuditLog(actor,action,type,id,details));}
}
