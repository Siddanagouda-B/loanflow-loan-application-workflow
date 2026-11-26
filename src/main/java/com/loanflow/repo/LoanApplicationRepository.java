package com.loanflow.repo;
import com.loanflow.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface LoanApplicationRepository extends JpaRepository<LoanApplication,Long>{
 List<LoanApplication> findByCustomerUserUsername(String username);
 List<LoanApplication> findByStatus(ApplicationStatus status);
}
