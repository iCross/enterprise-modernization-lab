package com.example.modernization.policy;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import com.example.modernization.policy.persistence.PolicyRepository;
import com.example.modernization.policy.persistence.QuoteRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PolicyApiIntegrationTest {

  @Autowired MockMvc mvc;
  @Autowired ObjectMapper objectMapper;
  @Autowired PolicyRepository policies;
  @Autowired QuoteRepository quotes;

  @BeforeEach
  void clearTransactionalData() {
    policies.deleteAll();
    quotes.deleteAll();
  }

  @Test
  void exposesProductsAndHealthWithCorrelationIds() throws Exception {
    mvc.perform(get("/api/v1/products").header("X-Correlation-ID", "test-request-1"))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Correlation-ID", "test-request-1"))
        .andExpect(jsonPath("$", hasSize(2)))
        .andExpect(jsonPath("$[0].code").value("TERM_LIFE"));

    mvc.perform(get("/actuator/health"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"));

    mvc.perform(get("/actuator/prometheus"))
        .andExpect(status().isOk())
        .andExpect(content().string(org.hamcrest.Matchers.containsString("jvm_memory_used_bytes")));
  }

  @Test
  void createsQuoteThenIssuesAndReadsPolicy() throws Exception {
    JsonNode quote = createQuote();
    String policyBody =
        """
        {"quoteId":"%s","effectiveDate":"%s"}
        """
            .formatted(quote.get("id").asText(), LocalDate.now().plusDays(1));

    String response =
        mvc.perform(
                post("/api/v1/policies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(policyBody))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andReturn()
            .getResponse()
            .getContentAsString();
    String policyId = objectMapper.readTree(response).get("id").asText();

    mvc.perform(get("/api/v1/policies/{id}", policyId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.quoteId").value(quote.get("id").asText()));
  }

  @Test
  void preventsIssuingTwoPoliciesForOneQuote() throws Exception {
    String quoteId = createQuote().get("id").asText();
    String body =
        """
        {"quoteId":"%s","effectiveDate":"%s"}
        """
            .formatted(quoteId, LocalDate.now().plusDays(1));

    mvc.perform(post("/api/v1/policies").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isCreated());
    mvc.perform(post("/api/v1/policies").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("RESOURCE_CONFLICT"));
  }

  @Test
  void returnsStandardErrorsForValidationAndMissingResources() throws Exception {
    mvc.perform(
            post("/api/v1/quotes")
                .header("X-Correlation-ID", "validation-42")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"productCode\":\"TERM_LIFE\",\"applicantAge\":12,\"coverageAmount\":1}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
        .andExpect(jsonPath("$.correlationId").value("validation-42"))
        .andExpect(jsonPath("$.violations", hasSize(2)));

    mvc.perform(get("/api/v1/policies/missing"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
  }

  private JsonNode createQuote() throws Exception {
    String response =
        mvc.perform(
                post("/api/v1/quotes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"productCode\":\"TERM_LIFE\",\"applicantAge\":35,\"coverageAmount\":100000}"))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.annualPremium").value(80.00))
            .andReturn()
            .getResponse()
            .getContentAsString();
    return objectMapper.readTree(response);
  }
}
