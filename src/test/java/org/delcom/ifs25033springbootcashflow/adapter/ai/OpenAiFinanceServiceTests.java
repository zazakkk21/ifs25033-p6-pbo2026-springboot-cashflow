package org.delcom.ifs25033springbootcashflow.adapter.ai;

import org.delcom.ifs25033springbootcashflow.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

class OpenAiFinanceServiceTests {
    @Test
    @SuppressWarnings("unchecked")
    void includesSanitizedProviderDetailsForHttpErrors() throws Exception {
        String apiKey = "test-api-key";
        HttpClient httpClient = mock(HttpClient.class);
        HttpResponse<String> response = mock(HttpResponse.class);
        doReturn(response).when(httpClient).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
        doReturn(400).when(response).statusCode();
        doReturn("{\"error\":\"Invalid model\", \"authorization\":\"Bearer " + apiKey + "\"}")
                .when(response).body();

        OpenAiFinanceService service = new OpenAiFinanceService(
                "https://example.test/v1", apiKey, "test-model", httpClient,
                new tools.jackson.databind.ObjectMapper());

        DomainException exception = assertThrows(
                DomainException.class,
                () -> service.generateTransactions("catat makan siang 35000")
        );

        assertTrue(exception.getMessage().contains("Invalid model"));
        assertFalse(exception.getMessage().contains(apiKey));
        assertTrue(exception.getMessage().contains("[REDACTED]"));
    }
}
