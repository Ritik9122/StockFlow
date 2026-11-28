package com.stockflow;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.*;
@RestController @RequestMapping("/api")
public class InventoryController {
 private final InventoryService service;
 public InventoryController(InventoryService service){this.service=service;}
 @GetMapping("/products") public List<Product> products(@RequestParam(defaultValue="") String q){return service.search(q);}
 @PostMapping("/products") @ResponseStatus(HttpStatus.CREATED) public Product create(@RequestBody Product p){return service.create(p);}
 @PutMapping("/products/{id}") public Product update(@PathVariable Long id,@RequestBody Product p){return service.update(id,p);}
 @DeleteMapping("/products/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
 public record OrderRequest(Long productId,int quantity,String customerName,String city,String state,String phone,String pinCode){}
 @PostMapping("/orders") @ResponseStatus(HttpStatus.CREATED) public Sale order(@RequestBody OrderRequest r){if(r.productId()==null)throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Product required");return service.order(r.productId(),r.quantity(),r.customerName(),r.city(),r.state(),r.phone(),r.pinCode());}
 @GetMapping("/orders") public List<Sale> orders(){return service.orders();}
 @GetMapping("/alerts") public List<Product> alerts(){return service.alerts();}
 @GetMapping("/stats") public Map<String,Object> stats(){return service.stats();}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<Map<String,String>> conflict(){return ResponseEntity.status(409).body(Map.of("message","Database constraint conflict"));}
}
