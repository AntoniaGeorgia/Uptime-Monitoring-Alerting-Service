package com.antoniasava.pingwatch.check;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;

import static org.assertj.core.api.Assertions.assertThat;

class HttpUrlCheckerTest {

    private final HttpUrlChecker checker = new HttpUrlChecker(5);
    private HttpServer server;
    private String baseUrl;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/ok", exchange -> respond(exchange, 200));
        server.createContext("/error", exchange -> respond(exchange, 500));
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void reportsUpForSuccessfulResponse() {
        CheckOutcome outcome = checker.check(baseUrl + "/ok");

        assertThat(outcome.up()).isTrue();
        assertThat(outcome.statusCode()).isEqualTo(200);
        assertThat(outcome.errorMessage()).isNull();
    }

    @Test
    void reportsDownForServerError() {
        CheckOutcome outcome = checker.check(baseUrl + "/error");

        assertThat(outcome.up()).isFalse();
        assertThat(outcome.statusCode()).isEqualTo(500);
        assertThat(outcome.errorMessage()).isEqualTo("HTTP 500");
    }

    @Test
    void reportsDownWhenConnectionFails() {
        CheckOutcome outcome = checker.check("http://127.0.0.1:1/");

        assertThat(outcome.up()).isFalse();
        assertThat(outcome.statusCode()).isNull();
        assertThat(outcome.errorMessage()).isNotBlank();
    }

    private static void respond(HttpExchange exchange, int status) throws IOException {
        exchange.sendResponseHeaders(status, -1);
        exchange.close();
    }
}
