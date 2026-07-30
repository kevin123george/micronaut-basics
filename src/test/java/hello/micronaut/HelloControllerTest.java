package hello.micronaut;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// @MicronautTest boots the whole app (a real embedded server on a random port)
// for each test class. @Client injects an HttpClient wired to that instance —
// this is a real HTTP round trip, not a mocked call.
@MicronautTest
class HelloControllerTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void indexReturnsGreeting() {
        String response = client.toBlocking().retrieve(HttpRequest.GET("/hello"));
        assertEquals("Hello, Micronaut!", response);
    }

    @Test
    void greetIncludesPathVariable() {
        String response = client.toBlocking().retrieve(HttpRequest.GET("/hello/Astra"));
        assertEquals("Hello, Astra!", response);
    }
}
