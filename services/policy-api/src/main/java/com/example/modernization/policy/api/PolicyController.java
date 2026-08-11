package com.example.modernization.policy.api;

import com.example.modernization.policy.api.dto.CreatePolicyRequest;
import com.example.modernization.policy.api.dto.PolicyResponse;
import com.example.modernization.policy.service.PolicyApplicationService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/policies")
public class PolicyController {
  private final PolicyApplicationService service;

  public PolicyController(PolicyApplicationService service) {
    this.service = service;
  }

  @PostMapping
  ResponseEntity<PolicyResponse> create(@Valid @RequestBody CreatePolicyRequest request) {
    var response = service.createPolicy(request);
    return ResponseEntity.created(URI.create("/api/v1/policies/" + response.id())).body(response);
  }

  @GetMapping("/{id}")
  PolicyResponse get(@PathVariable String id) {
    return service.getPolicy(id);
  }
}
