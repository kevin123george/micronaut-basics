package hello.micronaut.users;

import io.micronaut.data.annotation.DateCreated;
import io.micronaut.data.annotation.GeneratedValue;
import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;

import java.time.Instant;

@MappedEntity("users")
public record AppUser(
        @Id @GeneratedValue Long id,
        String email,
        String passwordHash,
        @DateCreated Instant createdAt
) {
    // Convenience constructor for inserts — id and createdAt are assigned by the database.
    public static AppUser newUser(String email, String passwordHash) {
        return new AppUser(null, email, passwordHash, null);
    }
}
