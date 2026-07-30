package hello.micronaut.tasks;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.security.authentication.UsernamePasswordCredentials;
import io.micronaut.security.token.render.AccessRefreshToken;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@MicronautTest
class TaskControllerTest {

    @Inject
    @Client("/")
    HttpClient client;

    private String registerAndLogin() {
        String email = "task-test-" + UUID.randomUUID() + "@example.com";
        String password = "correct horse battery staple";

        client.toBlocking().exchange(HttpRequest.POST("/register",
                new hello.micronaut.users.RegisterRequest(email, password)));

        AccessRefreshToken token = client.toBlocking().retrieve(
                HttpRequest.POST("/login", new UsernamePasswordCredentials(email, password)),
                AccessRefreshToken.class);
        return token.getAccessToken();
    }

    @Test
    void tasksRequireAuthentication() {
        var ex = assertThrows(HttpClientResponseException.class, () ->
                client.toBlocking().exchange(HttpRequest.GET("/tasks")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void createListCompleteAndDeleteATask() {
        String accessToken = registerAndLogin();

        Task created = client.toBlocking().retrieve(
                HttpRequest.POST("/tasks", new NewTaskRequest("Learn Micronaut")).bearerAuth(accessToken),
                Task.class);
        assertEquals("Learn Micronaut", created.title());
        assertFalse(created.done());

        Task[] all = client.toBlocking().retrieve(
                HttpRequest.GET("/tasks").bearerAuth(accessToken), Task[].class);
        assertTrue(java.util.Arrays.stream(all).anyMatch(t -> t.id().equals(created.id())));

        Task completed = client.toBlocking().retrieve(
                HttpRequest.POST("/tasks/" + created.id() + "/complete", null).bearerAuth(accessToken),
                Task.class);
        assertTrue(completed.done());

        client.toBlocking().exchange(
                HttpRequest.DELETE("/tasks/" + created.id()).bearerAuth(accessToken));
    }

    @Test
    void blankTitleIsRejected() {
        String accessToken = registerAndLogin();
        var ex = assertThrows(HttpClientResponseException.class, () ->
                client.toBlocking().exchange(
                        HttpRequest.POST("/tasks", new NewTaskRequest("")).bearerAuth(accessToken)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void eachUserOnlySeesTheirOwnTasks() {
        String userAToken = registerAndLogin();
        String userBToken = registerAndLogin();

        client.toBlocking().exchange(
                HttpRequest.POST("/tasks", new NewTaskRequest("User A's task")).bearerAuth(userAToken));
        client.toBlocking().exchange(
                HttpRequest.POST("/tasks", new NewTaskRequest("User B's task")).bearerAuth(userBToken));

        Task[] userATasks = client.toBlocking().retrieve(
                HttpRequest.GET("/tasks").bearerAuth(userAToken), Task[].class);
        Task[] userBTasks = client.toBlocking().retrieve(
                HttpRequest.GET("/tasks").bearerAuth(userBToken), Task[].class);

        assertTrue(java.util.Arrays.stream(userATasks).allMatch(t -> t.title().equals("User A's task")));
        assertTrue(java.util.Arrays.stream(userBTasks).allMatch(t -> t.title().equals("User B's task")));
    }
}
