package com.loanflow.repo;
import com.loanflow.model.Customer; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface CustomerRepository extends JpaRepository<Customer,Long>{Optional<Customer> findByUserUsername(String username);}
