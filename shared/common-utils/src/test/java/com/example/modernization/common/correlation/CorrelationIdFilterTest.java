package com.example.modernization.common.correlation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class CorrelationIdFilterTest {

  private final CorrelationIdFilter filter = new CorrelationIdFilter();

  @Test
  void propagatesSafeCallerValueAndClearsContext() throws ServletException, IOException {
    var request = new MockHttpServletRequest();
    request.addHeader(CorrelationIds.HEADER, "local-demo:42");
    var response = new MockHttpServletResponse();

    filter.doFilter(request, response, new MockFilterChain());

    assertEquals("local-demo:42", response.getHeader(CorrelationIds.HEADER));
    assertFalse(RequestContext.correlationId().isPresent());
    assertFalse(MDC.getCopyOfContextMap() != null && MDC.getCopyOfContextMap().containsKey("correlationId"));
  }

  @Test
  void replacesUnsafeCallerValue() throws ServletException, IOException {
    var request = new MockHttpServletRequest();
    request.addHeader(CorrelationIds.HEADER, "unsafe\nlog-entry");
    var response = new MockHttpServletResponse();

    filter.doFilter(request, response, new MockFilterChain());

    assertNotNull(response.getHeader(CorrelationIds.HEADER));
    assertFalse(response.getHeader(CorrelationIds.HEADER).contains("\n"));
  }

  @Test
  void clearsContextWhenDownstreamFails() {
    var request = new MockHttpServletRequest();
    request.addHeader(CorrelationIds.HEADER, "local-demo:failure");
    var response = new MockHttpServletResponse();

    assertThrows(
        ServletException.class,
        () ->
            filter.doFilter(
                request,
                response,
                (ignoredRequest, ignoredResponse) -> {
                  assertEquals("local-demo:failure", RequestContext.correlationId().orElseThrow());
                  throw new ServletException("simulated downstream failure");
                }));

    assertFalse(RequestContext.correlationId().isPresent());
    assertFalse(MDC.getCopyOfContextMap() != null && MDC.getCopyOfContextMap().containsKey("correlationId"));
  }
}
