package com.loanflow.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="loan_documents")
public class LoanDocument {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private LoanApplication application;
 private String documentType; private String originalFilename; private String storedFilename;
 private String verificationStatus="PENDING"; private LocalDateTime uploadedAt=LocalDateTime.now();
 public LoanDocument() {}
 public LoanDocument(LoanApplication a,String t,String o,String s){application=a;documentType=t;originalFilename=o;storedFilename=s;}
 public Long getId(){return id;} public LoanApplication getApplication(){return application;} public String getDocumentType(){return documentType;}
 public String getOriginalFilename(){return originalFilename;} public String getStoredFilename(){return storedFilename;}
 public String getVerificationStatus(){return verificationStatus;} public void setVerificationStatus(String v){verificationStatus=v;}
 public LocalDateTime getUploadedAt(){return uploadedAt;}
}
