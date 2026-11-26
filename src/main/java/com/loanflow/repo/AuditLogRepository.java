package com.loanflow.repo;
import com.loanflow.model.AuditLog; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface AuditLogRepository extends JpaRepository<AuditLog,Long>{List<AuditLog> findAllByOrderByCreatedAtDesc();}
