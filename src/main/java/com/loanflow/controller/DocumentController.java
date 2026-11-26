package com.loanflow.controller;
import com.loanflow.model.*; import com.loanflow.repo.*; import com.loanflow.service.AuditService;
import org.springframework.beans.factory.annotation.Value; import org.springframework.http.*; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MultipartFile; import java.nio.file.*; import java.util.*;
@RestController @RequestMapping("/api/loans/{loanId}/documents")
public class DocumentController {
 private final LoanApplicationRepository loans; private final LoanDocumentRepository docs; private final AuditService audit;
 @Value("${loanflow.upload-dir}") private String uploadDir;
 public DocumentController(LoanApplicationRepository l,LoanDocumentRepository d,AuditService a){loans=l;docs=d;audit=a;}
 @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public ResponseEntity<?> upload(@PathVariable Long loanId,@RequestParam String documentType,@RequestParam MultipartFile file,Authentication auth)throws Exception{
  LoanApplication loan=loans.findById(loanId).orElseThrow();
  if(!loan.getCustomer().getUser().getUsername().equals(auth.getName())&&!role(auth,"ADMIN")&&!role(auth,"LOAN_OFFICER"))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN);
  if(file.isEmpty()||file.getSize()>10*1024*1024)throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"File must be non-empty and at most 10MB");
  String original=Path.of(file.getOriginalFilename()==null?"document":file.getOriginalFilename()).getFileName().toString();
  String stored=UUID.randomUUID()+"_"+original;Path dir=Paths.get(uploadDir);Files.createDirectories(dir);Files.copy(file.getInputStream(),dir.resolve(stored),StandardCopyOption.REPLACE_EXISTING);
  LoanDocument d=docs.save(new LoanDocument(loan,documentType,original,stored));audit.record(auth.getName(),"DOCUMENT_UPLOADED","LOAN_DOCUMENT",d.getId(),"Uploaded "+documentType+" for application "+loanId);
  return ResponseEntity.status(201).body(d);
 }
 @GetMapping public List<LoanDocument> list(@PathVariable Long loanId,Authentication a){return docs.findByApplicationId(loanId);}
 @PatchMapping("/{documentId}/verify") @PreAuthorize("hasAnyRole('ADMIN','LOAN_OFFICER')")
 public LoanDocument verify(@PathVariable Long loanId,@PathVariable Long documentId,@RequestBody Map<String,String> b,Authentication a){
  LoanDocument d=docs.findById(documentId).orElseThrow();if(!d.getApplication().getId().equals(loanId))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND);
  String v=b.get("status");if(!List.of("VERIFIED","REJECTED").contains(v))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST);
  d.setVerificationStatus(v);d=docs.save(d);audit.record(a.getName(),"DOCUMENT_"+v,"LOAN_DOCUMENT",d.getId(),"Document verification updated");return d;
 }
 private boolean role(Authentication a,String r){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_"+r));}
}
