package com.stockflow;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="sales")
public class Sale {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public Long productId;
 @Column(length=120) public String customerName;
 @Column(length=100) public String city;
 @Column(length=100) public String state;
 @Column(length=20) public String phone;
 @Column(length=6) public String pinCode;
 public String productName;
 public int quantity;
 @Column(precision=18,scale=2) public BigDecimal total;
 public Instant createdAt;
}
