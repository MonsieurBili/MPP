package org.example.rest;

import domain.Competition;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.concurrent.Callable;

import static org.springframework.http.MediaType.APPLICATION_JSON;

public class RestClientCompetition {

    public static final String URL = "http://localhost:8080/competitions";

    private final RestClient restClient = RestClient.builder()
            .requestInterceptor(new CustomRestClientInterceptor())
            .build();

    private <T> T execute(Callable<T> callable) {
        try {
            return callable.call();
        } catch (ResourceAccessException | HttpClientErrorException e) {
            throw new RuntimeException("Error: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error: " + e.getMessage(), e);
        }
    }


    public Competition[] getAll() {
        return execute(() -> restClient.get()
                .uri(URL)
                .retrieve()
                .body(Competition[].class));
    }


    public Competition getById(long id) {
        return execute(() -> restClient.get()
                .uri(URL + "/{id}", id)
                .retrieve()
                .body(Competition.class));
    }


    public Competition[] getByLength(int length) {
        return execute(() -> restClient.get()
                .uri(URL + "?length={length}", length)
                .retrieve()
                .body(Competition[].class));
    }


    public Competition create(Competition competition) {
        return execute(() -> restClient.post()
                .uri(URL)
                .contentType(APPLICATION_JSON)
                .body(competition)
                .retrieve()
                .body(Competition.class));
    }


    public Competition update(Competition competition) {
        return execute(() -> restClient.put()
                .uri(URL + "/{id}", competition.getId())
                .contentType(APPLICATION_JSON)
                .body(competition)
                .retrieve()
                .body(Competition.class));
    }


    public void delete(long id) {
        execute(() -> {
            restClient.delete()
                    .uri(URL + "/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
            return null;
        });
    }


    private static class CustomRestClientInterceptor implements ClientHttpRequestInterceptor {
        @Override
        public ClientHttpResponse intercept(
                HttpRequest request,
                byte[] body,
                ClientHttpRequestExecution execution) throws IOException {

            System.out.println("\n[REST CLIENT] Sending" + request.getMethod() +
                    " to " + request.getURI());
            if (body.length > 0) {
                System.out.println("[REST CLIENT] Body send: " + new String(body));
            }

            ClientHttpResponse response = null;
            try {
                response = execution.execute(request, body);
                System.out.println("[REST CLIENT] Status received: " + response.getStatusCode());
            } catch (IOException ex) {
                System.err.println("[REST CLIENT] Error: " + ex.getMessage());
                throw ex;
            }
            return response;
        }
    }
}
