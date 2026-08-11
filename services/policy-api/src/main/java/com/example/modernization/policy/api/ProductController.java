package com.example.modernization.policy.api;

import com.example.modernization.policy.api.dto.ProductResponse;
import com.example.modernization.policy.service.PolicyApplicationService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
  private final PolicyApplicationService service;

  public ProductController(PolicyApplicationService service) {
    this.service = service;
  }

  @GetMapping
  List<ProductResponse> list() {
    return service.listProducts();
  }
}
