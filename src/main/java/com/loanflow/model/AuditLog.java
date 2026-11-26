package com.loanflow.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="audit_logs")
public class AuditLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String actor; private String action; private String entityType; private Long entityId; @Column(length=1000) private String details;
 private LocalDateTime createdAt=LocalDateTime.now();
 public AuditLog() {}
 public AuditLog(String a,String ac,String et,Long ei,String d){actor=a;action=ac;entityType=et;entityId=ei;details=d;}
 public Long getId(){return id;} public String getActor(){return actor;} public String getAction(){return action;}
 public String getEntityType(){return entityType;} public Long getEntityId(){return entityId;} public String getDetails(){return details;} public LocalDateTime getCreatedAt(){return createdAt;}
}
