package hello.micronaut.tasks;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;

// The shape of a POST /tasks request body. @NotBlank is a Bean Validation
// constraint — Micronaut validates it automatically before the controller
// method runs, returning a 400 if it fails (no manual "if (title == null)").
@Serdeable
public record NewTaskRequest(@NotBlank String title) {
}
