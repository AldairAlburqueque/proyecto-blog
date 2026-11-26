package com.blog.proyecto_blog.infrastructure;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThat;

class RequestCorrelationFilterTest {

    @Test
    void shouldAddRequestIdToResponseAndMdc() throws Exception {
        // Arrange
        RequestCorrelationFilter filter =
                new RequestCorrelationFilter();

        MockHttpServletRequest request =
                new MockHttpServletRequest("GET", "/blog/list");

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        // Act
        filter.doFilter(request, response, (req, res) -> {
            String requestId = MDC.get(
                    RequestCorrelationFilter.REQUEST_ID_MDC_KEY
            );

            assertThat(requestId).isNotBlank();
            assertThat(response.getHeader(
                    RequestCorrelationFilter.REQUEST_ID_HEADER
            )).isEqualTo(requestId);
        });

        // Assert
        String responseRequestId = response.getHeader(
                RequestCorrelationFilter.REQUEST_ID_HEADER
        );

        assertThat(responseRequestId).isNotBlank();
        assertThatCode(() -> UUID.fromString(responseRequestId))
                .doesNotThrowAnyException();

        assertThat(MDC.get(
                RequestCorrelationFilter.REQUEST_ID_MDC_KEY
        )).isNull();
    }
}