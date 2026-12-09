package com.antoniasava.pingwatch.check;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class HttpUrlChecker implements UrlChecker {

    private static final int MAX_ERROR_LENGTH = 500;

    private final HttpClient client;
    private final Duration timeout;

    public HttpUrlChecker(@Value("${pingwatch.checks.timeout-seconds:10}") long timeoutSeconds) {
        this.timeout = Duration.ofSeconds(timeoutSeconds);
        this.client = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    @Override
    public CheckOutcome check(String url) {
        long start = System.nanoTime();
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(timeout)
                    .header("User-Agent", "PingWatch/0.1")
                    .GET()
                    .build();
            HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
            int statusCode = response.statusCode();
            boolean up = statusCode >= 200 && statusCode < 400;
            return new CheckOutcome(up, statusCode, elapsedMillis(start), up ? null : "HTTP " + statusCode);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new CheckOutcome(false, null, elapsedMillis(start), "Check interrupted");
        } catch (IOException | IllegalArgumentException e) {
            return new CheckOutcome(false, null, elapsedMillis(start), describe(e));
        }
    }

    private static long elapsedMillis(long startNanos) {
        return Duration.ofNanos(System.nanoTime() - startNanos).toMillis();
    }

    private static String describe(Exception e) {
        String message = e.getMessage();
        String text = e.getClass().getSimpleName() + (message == null || message.isBlank() ? "" : ": " + message);
        return text.length() > MAX_ERROR_LENGTH ? text.substring(0, MAX_ERROR_LENGTH) : text;
    }
}
