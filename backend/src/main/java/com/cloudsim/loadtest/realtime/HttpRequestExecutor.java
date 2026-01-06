package com.cloudsim.loadtest.realtime;

import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Executes HTTP requests and measures response times.
 * 
 * Uses Java 11+ HttpClient for non-blocking HTTP requests.
 * Thread-safe and can be reused across multiple requests.
 */
@Slf4j
public class HttpRequestExecutor {
    
    private final HttpClient httpClient;
    private final String targetUrl;
    private final int timeoutMs;
    
    /**
     * Creates a new HTTP executor
     * 
     * @param targetUrl URL to send requests to
     * @param timeoutMs Request timeout in milliseconds
     */
    public HttpRequestExecutor(String targetUrl, int timeoutMs) {
        this.targetUrl = targetUrl;
        this.timeoutMs = timeoutMs;
        
        // Create HTTP client with connection pool and timeout
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(timeoutMs))
                .version(HttpClient.Version.HTTP_1_1)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }
    
    /**
     * Executes a single HTTP GET request synchronously and measures latency.
     * 
     * WARNING: This sends real traffic to the target URL.
     * 
     * @return RequestResult containing success status and response time
     */
    public RequestResult executeRequest() {
        long startTime = System.currentTimeMillis();
        
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(targetUrl))
                    .timeout(Duration.ofMillis(timeoutMs))
                    .GET()
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            int statusCode = response.statusCode();
            boolean success = statusCode >= 200 && statusCode < 400;
            
            return new RequestResult(success, responseTime, statusCode);
            
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            log.debug("Request failed: {}", e.getMessage());
            return new RequestResult(false, responseTime, 0);
        }
    }
    
    /**
     * Executes a single HTTP GET request asynchronously.
     * 
     * WARNING: This sends real traffic to the target URL.
     * 
     * @return CompletableFuture containing the RequestResult
     */
    public CompletableFuture<RequestResult> executeRequestAsync() {
        long startTime = System.currentTimeMillis();
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(targetUrl))
                .timeout(Duration.ofMillis(timeoutMs))
                .GET()
                .build();
        
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    long endTime = System.currentTimeMillis();
                    long responseTime = endTime - startTime;
                    
                    int statusCode = response.statusCode();
                    boolean success = statusCode >= 200 && statusCode < 400;
                    
                    return new RequestResult(success, responseTime, statusCode);
                })
                .exceptionally(e -> {
                    long endTime = System.currentTimeMillis();
                    long responseTime = endTime - startTime;
                    
                    log.debug("Async request failed: {}", e.getMessage());
                    return new RequestResult(false, responseTime, 0);
                });
    }
    
    /**
     * Shuts down the HTTP client gracefully
     */
    public void shutdown() {
        // HttpClient doesn't need explicit shutdown, but we keep this for future extensions
        log.debug("HTTP executor shutdown");
    }
    
    /**
     * Simple data class to hold request result
     */
    public static class RequestResult {
        public final boolean success;
        public final long responseTimeMs;
        public final int statusCode;
        
        public RequestResult(boolean success, long responseTimeMs, int statusCode) {
            this.success = success;
            this.responseTimeMs = responseTimeMs;
            this.statusCode = statusCode;
        }
    }
}
