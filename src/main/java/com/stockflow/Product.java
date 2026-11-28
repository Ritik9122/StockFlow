package com.stockflow;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true) public String sku;
 @Column(nullable=false) public String name;
 @Column(nullable=false,precision=14,scale=2) public BigDecimal price;
 public int stock;
 public int reorderLevel;
}
