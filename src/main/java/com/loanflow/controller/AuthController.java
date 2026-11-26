package com.loanflow.controller;
import com.loanflow.model.*; import com.loanflow.repo.*; import com.loanflow.security.JwtService; import com.loanflow.service.AuditService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.*; import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final AuthenticationManager auth; private final UserRepository users; private final CustomerRepository customers; private final PasswordEncoder encoder; private final JwtService jwt; private final AuditService audit;
 public AuthController(AuthenticationManager a,UserRepository u,CustomerRepository c,PasswordEncoder e,JwtService j,AuditService au){auth=a;users=u;customers=c;encoder=e;jwt=j;audit=au;}
 public record RegisterRequest(@NotBlank String username,@Size(min=8) String password,@NotBlank String fullName,@Email String email,@NotBlank String phone,String city){}
 public record LoginRequest(String username,String password){}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){
  if(users.existsByUsername(r.username()))return ResponseEntity.badRequest().body(Map.of("error","Username already exists"));
  User u=users.save(new User(r.username(),encoder.encode(r.password()),Role.CUSTOMER,r.fullName()));
  Customer c=customers.save(new Customer(r.fullName(),r.email(),r.phone(),r.city(),u)); audit.record(u.getUsername(),"REGISTERED","CUSTOMER",c.getId(),"Customer account created");
  return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Registration successful. Please log in.","customerId",c.getId()));
 }
 @PostMapping("/login") public Map<String,String> login(@RequestBody LoginRequest r){
  auth.authenticate(new UsernamePasswordAuthenticationToken(r.username(),r.password())); User u=users.findByUsername(r.username()).orElseThrow();
  return Map.of("token",jwt.generate(u.getUsername(),u.getRole().name()),"username",u.getUsername(),"role",u.getRole().name(),"fullName",u.getFullName());
 }
}
