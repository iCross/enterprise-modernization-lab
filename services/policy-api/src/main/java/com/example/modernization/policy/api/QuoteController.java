package com.example.modernization.policy.api;

import com.example.modernization.policy.api.dto.CreateQuoteRequest;
import com.example.modernization.policy.api.dto.QuoteResponse;
import com.example.modernization.policy.service.PolicyApplicationService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/quotes")
public class QuoteController {
  private final PolicyApplicationService service;

  public QuoteController(PolicyApplicationService service) {
    this.service = service;
  }

  @PostMapping
  ResponseEntity<QuoteResponse> create(@Valid @RequestBody CreateQuoteRequest request) {
    var response = service.createQuote(request);
    return ResponseEntity.created(URI.create("/api/v1/quotes/" + response.id())).body(response);
  }
}
