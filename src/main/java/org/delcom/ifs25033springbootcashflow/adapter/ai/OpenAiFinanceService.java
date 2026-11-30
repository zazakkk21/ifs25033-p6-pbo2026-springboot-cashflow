package org.delcom.ifs25033springbootcashflow.adapter.ai;

import org.delcom.ifs25033springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25033springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25033springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25033springbootcashflow.domain.repository.IFinanceAiService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OpenAiFinanceService implements IFinanceAiService {
    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenAiFinanceService(String endpoint, String apiKey, String model) {
        this(endpoint, apiKey, model, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build(),
                new ObjectMapper());
    }

    public OpenAiFinanceService(
            String endpoint,
            String apiKey,
            String model,
            HttpClient httpClient,
            ObjectMapper objectMapper
    ) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Prompt keuangan tidak boleh kosong");
        }
        if (endpoint == null || endpoint.isBlank()) {
            throw new ValidationException("Konfigurasi OPENAI_ENDPOINT belum diatur");
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new ValidationException("Konfigurasi OPENAI_KEY belum diatur");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(normalizeEndpoint(endpoint.trim())))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey.trim())
                .timeout(Duration.ofSeconds(60))
                .POST(HttpRequest.BodyPublishers.ofString(buildRequestBody(prompt.trim())))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new DomainException("Pemanggilan API AI terinterupsi");
        } catch (IOException ex) {
            throw new DomainException("Gagal menghubungi server AI: " + ex.getMessage());
        }
        if (response.statusCode() != 200) {
            String detail = formatErrorDetail(response.body());
            String message = "Layanan AI mengembalikan error (" + response.statusCode() + ")";
            throw new DomainException(detail.isEmpty() ? message : message + ": " + detail);
        }
        return parseResponse(response.body());
    }

    private String formatErrorDetail(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return "";
        }

        String detail = responseBody.trim();
        detail = detail.replace(apiKey.trim(), "[REDACTED]");
        detail = detail.replaceAll("(?i)Bearer\\s+[^\\s\"\\\\]+", "Bearer [REDACTED]");
        if (detail.length() > 500) {
            detail = detail.substring(0, 500) + "...";
        }
        return detail;
    }

    private String normalizeEndpoint(String value) {
        String base = value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
        return base.endsWith("/chat/completions") ? base : base + "/chat/completions";
    }

    private String buildRequestBody(String prompt) throws DomainException {
        String instructions = """
                Kamu adalah asisten pencatatan keuangan pribadi. Berikan hanya JSON array transaksi.
                Tiap item memiliki description (string), amount (bilangan bulat dalam rupiah), dan type
                (INCOME atau EXPENSE). Jangan sertakan markdown atau teks di luar JSON.
                """;
        try {
            String selectedModel = model == null || model.isBlank() ? "gpt-4o-mini" : model.trim();
            return objectMapper.writeValueAsString(Map.of(
                    "model", selectedModel,
                    "messages", List.of(
                            Map.of("role", "system", "content", instructions),
                            Map.of("role", "user", "content", prompt)
                    ),
                    "temperature", 0.4
            ));
        } catch (Exception ex) {
            throw new DomainException("Gagal menyusun request AI: " + ex.getMessage());
        }
    }

    private List<AiGeneratedTransaction> parseResponse(String responseBody) throws DomainException {
        try {
            JsonNode choices = objectMapper.readTree(responseBody).get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new DomainException("Respon AI tidak memiliki pilihan");
            }
            JsonNode content = choices.get(0).get("message").get("content");
            if (content == null) {
                throw new DomainException("Konten respon AI kosong");
            }
            String contentText = content.asString("");
            if (contentText.isBlank()) {
                throw new DomainException("Konten respon AI kosong");
            }
            JsonNode items = objectMapper.readTree(stripMarkdownCodeFence(contentText));
            if (!items.isArray()) {
                throw new DomainException("Respon AI harus berupa JSON array");
            }
            List<AiGeneratedTransaction> transactions = new ArrayList<>();
            for (JsonNode item : items) {
                String description = item.path("description").asString("");
                long amount = item.path("amount").asLong(0);
                TransactionType type = TransactionType.valueOf(item.path("type").asString("").toUpperCase());
                transactions.add(new AiGeneratedTransaction(description, amount, type));
            }
            if (transactions.isEmpty()) {
                throw new DomainException("AI tidak menghasilkan transaksi yang valid");
            }
            return transactions;
        } catch (DomainException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new DomainException("Gagal memproses respon AI: " + ex.getMessage());
        }
    }

    private String stripMarkdownCodeFence(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int newline = trimmed.indexOf('\n');
            trimmed = newline < 0 ? trimmed.substring(3) : trimmed.substring(newline + 1);
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }
}
