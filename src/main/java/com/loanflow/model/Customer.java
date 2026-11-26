package com.loanflow.model;
import jakarta.persistence.*;
@Entity @Table(name="customers")
public class Customer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String fullName; @Column(unique=true) private String email; private String phone; private String city;
 @OneToOne private User user;
 public Customer() {}
 public Customer(String n,String e,String p,String c,User u){fullName=n;email=e;phone=p;city=c;user=u;}
 public Long getId(){return id;} public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;} public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getCity(){return city;} public void setCity(String v){city=v;} public User getUser(){return user;} public void setUser(User v){user=v;}
}
