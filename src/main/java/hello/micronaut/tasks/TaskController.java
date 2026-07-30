package hello.micronaut.tasks;

import hello.micronaut.users.UserRepository;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.rules.SecurityRule;
import jakarta.validation.Valid;

import java.util.List;

// @Secured at class level means every route here requires a valid JWT — Micronaut
// checks the Authorization: Bearer <token> header before any method runs. Compare
// with HelloController (unsecured) and RegisterController (explicitly anonymous).
@Controller("/tasks")
@Secured(SecurityRule.IS_AUTHENTICATED)
public class TaskController {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskController(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // authentication.getName() is the email we passed to AuthenticationResponse.success()
    // at login time — it's baked into the JWT, not looked up from a session store.
    private Long currentUserId(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user no longer exists"))
                .id();
    }

    @Get
    public List<Task> list(Authentication authentication) {
        return taskRepository.findByUserId(currentUserId(authentication));
    }

    @Post
    @Status(HttpStatus.CREATED)
    public Task create(@Body @Valid NewTaskRequest request, Authentication authentication) {
        return taskRepository.save(Task.newTask(currentUserId(authentication), request.title()));
    }

    @Post("/{id}/complete")
    public HttpResponse<Task> complete(Long id, Authentication authentication) {
        Long userId = currentUserId(authentication);
        return taskRepository.findByIdAndUserId(id, userId)
                .map(existing -> taskRepository.update(new Task(existing.id(), existing.userId(), existing.title(), true)))
                .map(HttpResponse::ok)
                .orElseGet(HttpResponse::notFound);
    }

    @Delete("/{id}")
    public HttpResponse<Void> delete(Long id, Authentication authentication) {
        Long userId = currentUserId(authentication);
        if (taskRepository.findByIdAndUserId(id, userId).isEmpty()) {
            return HttpResponse.notFound();
        }
        taskRepository.deleteByIdAndUserId(id, userId);
        return HttpResponse.noContent();
    }
}
