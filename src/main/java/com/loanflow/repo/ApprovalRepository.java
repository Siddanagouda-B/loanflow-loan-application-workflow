package com.loanflow.repo;
import com.loanflow.model.Approval; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ApprovalRepository extends JpaRepository<Approval,Long>{List<Approval> findByApplicationId(Long applicationId);}
