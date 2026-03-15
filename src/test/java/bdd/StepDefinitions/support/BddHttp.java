
package bdd.StepDefinitions.support;

import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class BddHttp {
    private final String base;
    private final HttpClient client;

    public BddHttp() {
        BddServerSupport.startIfNeeded();
        this.base = BddServerSupport.baseUrl();
        CookieManager cm = new CookieManager();
        cm.setCookiePolicy(CookiePolicy.ACCEPT_ALL);
        this.client = HttpClient.newBuilder().cookieHandler(cm).followRedirects(HttpClient.Redirect.NEVER).build();
    }

    public HttpResponse<String> get(String path) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + path)).GET().build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<String> postForm(String path, String form) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    public static void assertRedirectTo(HttpResponse<?> res, String expectedPath) {
        assertTrue(res.statusCode() >= 300 && res.statusCode() <= 399, "Debe ser redirección 3xx");
        assertTrue(res.headers().firstValue("Location").orElse("").endsWith(expectedPath),
                () -> "Location debe terminar en " + expectedPath);
    }
}
