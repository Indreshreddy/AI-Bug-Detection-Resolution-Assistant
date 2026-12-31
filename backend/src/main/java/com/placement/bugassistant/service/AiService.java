
package com.placement.bugassistant.service;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AiService {

    private static final Logger log =
            LoggerFactory.getLogger(AiService.class);

    @Value("${gemini.api-key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-3.5-flash-lite}")
    private String model;

    private final RestClient client;

    public AiService() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(15));
        factory.setReadTimeout(Duration.ofSeconds(120));

        this.client = RestClient.builder()
                .requestFactory(factory)
                .build();
    }

    public String ask(String prompt) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Gemini API key is not configured."
            );
        }

        if (prompt == null || prompt.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "AI prompt cannot be empty."
            );
        }

        Map<String, Object> part =
                Map.of("text", prompt);

        Map<String, Object> content =
                Map.of("parts", List.of(part));

        Map<String, Object> body =
                Map.of("contents", List.of(content));

        try {

            Map<?, ?> response = client.post()
                    .uri(
                            "https://generativelanguage.googleapis.com/v1beta/models/"
                                    + model + ":generateContent"
                    )
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response != null
                    && response.get("candidates") instanceof List<?> candidates
                    && !candidates.isEmpty()) {

                Object first = candidates.get(0);

                if (first instanceof Map<?, ?> candidate
                        && candidate.get("content") instanceof Map<?, ?> result
                        && result.get("parts") instanceof List<?> parts) {

                    StringBuilder output = new StringBuilder();

                    for (Object item : parts) {

                        if (item instanceof Map<?, ?> p
                                && p.get("text") instanceof String text) {

                            output.append(text);
                        }
                    }

                    if (!output.isEmpty()) {
                        return output.toString();
                    }
                }
            }

            log.warn("Gemini returned no usable text response.");

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Gemini returned no usable response. Please retry."
            );

        } catch (ResponseStatusException e) {

            throw e;

        } catch (RestClientResponseException e) {

            int status = e.getStatusCode().value();

            log.error("Gemini API returned HTTP status: {}", status);

            if (status == 429) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Gemini request limit reached. Please try again later."
                );
            }

            if (status == 400 || status == 404) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Gemini rejected the request. Check the model name and request configuration."
                );
            }

            if (status == 401 || status == 403) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Gemini API authentication failed. Check your API key."
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Gemini API is temporarily unavailable."
            );

        } catch (ResourceAccessException e) {

            log.error("Gemini connection or response timed out.");

            throw new ResponseStatusException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "Gemini took too long to respond. Please retry."
            );

        } catch (Exception e) {

            log.error("Unexpected Gemini integration error.", e);

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Gemini AI service is temporarily unavailable."
            );
        }
    }
}
