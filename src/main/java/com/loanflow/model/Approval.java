package com.loanflow.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="approvals")
public class Approval {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private LoanApplication application;
 private String decision; private String comments; private String approver; private LocalDateTime decidedAt=LocalDateTime.now();
 public Approval() {}
 public Approval(LoanApplication a,String d,String c,String u){application=a;decision=d;comments=c;approver=u;}
 public Long getId(){return id;} public LoanApplication getApplication(){return application;} public String getDecision(){return decision;}
 public String getComments(){return comments;} public String getApprover(){return approver;} public LocalDateTime getDecidedAt(){return decidedAt;}
}
