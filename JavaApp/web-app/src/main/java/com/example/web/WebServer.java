package com.example.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;

/** HTTP server of the JDK: serves the page from the classpath and sends /api requests to the API. */
public class WebServer {

    private static final String PAGE = "/web/index.html";

    private final ShopRobotApi api;
    private HttpServer server;

    /** Creates the server over the API. */
    public WebServer(ShopRobotApi api) {
        this.api = api;
    }

    /** Starts listening on the port of this computer only (localhost). */
    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", port), 0);
        server.createContext("/api/", this::handleApi);
        server.createContext("/", this::handlePage);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
    }

    /** Port the server is listening on (useful when it was started on port 0). */
    public int port() {
        return server.getAddress().getPort();
    }

    /** Stops the server. */
    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handleApi(HttpExchange exchange) throws IOException {
        Map<String, String> params = parseParams(exchange.getRequestURI().getRawQuery());
        if ("POST".equals(exchange.getRequestMethod())) {
            try (InputStream body = exchange.getRequestBody()) {
                params.putAll(parseParams(new String(body.readAllBytes(), StandardCharsets.UTF_8)));
            }
        }
        ApiResponse response = api.handle(exchange.getRequestMethod(), exchange.getRequestURI().getPath(), params);
        send(exchange, response.status(), "application/json; charset=utf-8",
                response.body().getBytes(StandardCharsets.UTF_8));
    }

    // Only the page itself is served; any other path gets the page too, so links with # still work
    private void handlePage(HttpExchange exchange) throws IOException {
        try (InputStream page = WebServer.class.getResourceAsStream(PAGE)) {
            if (page == null) {
                send(exchange, 404, "text/plain; charset=utf-8",
                        "The page web/index.html is not in the classpath.".getBytes(StandardCharsets.UTF_8));
                return;
            }
            send(exchange, 200, "text/html; charset=utf-8", page.readAllBytes());
        }
    }

    private static void send(HttpExchange exchange, int status, String type, byte[] bytes) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    /** Reads "a=1&b=two" (URL encoded) into a map. */
    static Map<String, String> parseParams(String text) {
        Map<String, String> params = new LinkedHashMap<>();
        if (text == null || text.isBlank()) {
            return params;
        }
        for (String pair : text.split("&")) {
            int eq = pair.indexOf('=');
            String key = eq < 0 ? pair : pair.substring(0, eq);
            String value = eq < 0 ? "" : pair.substring(eq + 1);
            params.put(URLDecoder.decode(key, StandardCharsets.UTF_8), URLDecoder.decode(value, StandardCharsets.UTF_8));
        }
        return params;
    }
}
