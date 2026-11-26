package com.loanflow.model;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDateTime;
@Entity @Table(name="loan_applications")
public class LoanApplication {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Customer customer;
 private String loanType; private BigDecimal requestedAmount; private Integer tenureMonths; private String purpose;
 @Enumerated(EnumType.STRING) private ApplicationStatus status=ApplicationStatus.SUBMITTED;
 private LocalDateTime createdAt=LocalDateTime.now(); private LocalDateTime updatedAt=LocalDateTime.now();
 public LoanApplication() {}
 public LoanApplication(Customer c,String t,BigDecimal a,Integer m,String p){customer=c;loanType=t;requestedAmount=a;tenureMonths=m;purpose=p;}
 @PreUpdate public void touch(){updatedAt=LocalDateTime.now();}
 public Long getId(){return id;} public Customer getCustomer(){return customer;} public void setCustomer(Customer v){customer=v;}
 public String getLoanType(){return loanType;} public void setLoanType(String v){loanType=v;}
 public BigDecimal getRequestedAmount(){return requestedAmount;} public void setRequestedAmount(BigDecimal v){requestedAmount=v;}
 public Integer getTenureMonths(){return tenureMonths;} public void setTenureMonths(Integer v){tenureMonths=v;}
 public String getPurpose(){return purpose;} public void setPurpose(String v){purpose=v;}
 public ApplicationStatus getStatus(){return status;} public void setStatus(ApplicationStatus v){status=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
