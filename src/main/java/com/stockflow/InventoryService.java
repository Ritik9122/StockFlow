package com.stockflow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
import java.math.BigDecimal;
import java.time.Instant;
@Service
public class InventoryService {
 private final ProductRepository products; private final SaleRepository sales;
 public InventoryService(ProductRepository products,SaleRepository sales){this.products=products;this.sales=sales;}
 private ResponseStatusException bad(String message){return new ResponseStatusException(HttpStatus.BAD_REQUEST,message);}
 private Product locked(Long id){return products.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));}
 private void validate(Product p){if(p.name==null||p.name.isBlank()||p.name.length()>150||p.sku==null||p.sku.isBlank()||p.sku.length()>60||p.price==null||p.price.signum()<0||p.price.compareTo(new BigDecimal("999999999999.99"))>0||p.price.scale()>2||p.stock<0||p.reorderLevel<0)throw bad("Enter valid name, SKU, price and non-negative quantities");}
 @Transactional public Product create(Product p){validate(p);p.id=null;p.sku=p.sku.trim().toUpperCase(Locale.ROOT);if(products.existsBySku(p.sku))throw bad("SKU already exists");return products.save(p);}
 @Transactional public Product update(Long id,Product input){validate(input);Product p=locked(id);String sku=input.sku.trim().toUpperCase(Locale.ROOT);if(!p.sku.equals(sku)&&products.existsBySku(sku))throw bad("SKU already exists");p.sku=sku;p.name=input.name;p.price=input.price;p.stock=input.stock;p.reorderLevel=input.reorderLevel;return p;}
 @Transactional public void delete(Long id){products.delete(locked(id));}
 @Transactional public Sale order(Long id,int quantity,String customerName,String city,String state,String phone,String pinCode){if(customerName==null||customerName.isBlank()||customerName.length()>120||city==null||city.isBlank()||city.length()>100||state==null||state.isBlank()||state.length()>100||phone!=null&&phone.length()>20||pinCode!=null&&!pinCode.isBlank()&&!pinCode.matches("[0-9]{6}"))throw bad("Enter valid customer name, city, state and optional contact details");if(quantity<=0)throw bad("Quantity must be positive");Product p=locked(id);if(quantity>p.stock)throw bad("Insufficient stock");p.stock-=quantity;Sale s=new Sale();s.customerName=customerName.trim();s.city=city.trim();s.state=state.trim();s.phone=phone;s.pinCode=pinCode;s.productId=p.id;s.productName=p.name;s.quantity=quantity;s.total=p.price.multiply(BigDecimal.valueOf(quantity));if(s.total.precision()>18)throw bad("Order amount too large");s.createdAt=Instant.now();return sales.save(s);}
 public List<Product> search(String q){List<Product> result=new ArrayList<>();String term=q.toLowerCase(Locale.ROOT);for(Product p:products.findAll())if(p.name.toLowerCase(Locale.ROOT).contains(term)||p.sku.toLowerCase(Locale.ROOT).contains(term))result.add(p);result.sort(Comparator.comparing(p->p.name.toLowerCase(Locale.ROOT)));return result;}
 public List<Product> alerts(){PriorityQueue<Product> queue=new PriorityQueue<>(Comparator.comparingInt((Product p)->p.stock-p.reorderLevel).thenComparing(p->p.id));for(Product p:products.findAll())if(p.stock<=p.reorderLevel)queue.add(p);List<Product> result=new ArrayList<>();while(!queue.isEmpty())result.add(queue.poll());return result;}
 public List<Sale> orders(){return sales.findAllByOrderByIdDesc();}
 public Map<String,Object> stats(){List<Product> list=products.findAll();List<Sale> history=sales.findAll();return Map.of("products",list.size(),"units",list.stream().mapToLong(p->p.stock).sum(),"orders",history.size(),"revenue",history.stream().map(s->s.total).reduce(BigDecimal.ZERO,BigDecimal::add));}
}
