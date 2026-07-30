package hello.micronaut.tasks;

import io.micronaut.data.annotation.GeneratedValue;
import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;
import io.micronaut.serde.annotation.Serdeable;

// @MappedEntity wires this into Micronaut Data (the "users" table via JdbcRepository).
// @Serdeable (still) makes it JSON (de)serializable for the HTTP layer. The two
// concerns — persistence mapping and wire format — are independent annotations
// on the same type; nothing stops you from having separate DTOs later if they diverge.
@MappedEntity("tasks")
@Serdeable
public record Task(
        @Id @GeneratedValue Long id,
        Long userId,
        String title,
        boolean done
) {
    public static Task newTask(Long userId, String title) {
        return new Task(null, userId, title, false);
    }
}
