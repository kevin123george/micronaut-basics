package hello.micronaut.tasks;

import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

// An interface is the entire implementation — Micronaut Data generates the SQL
// at COMPILE time from the method name (findByUserId → "WHERE user_id = ?") and
// from the return/parameter types. No runtime reflection, no proxies, and any
// mistake (e.g. a typo'd property name) is a compile error, not a 3am prod bug.
@JdbcRepository(dialect = Dialect.POSTGRES)
public interface TaskRepository extends CrudRepository<Task, Long> {

    List<Task> findByUserId(Long userId);

    Optional<Task> findByIdAndUserId(Long id, Long userId);

    void deleteByIdAndUserId(Long id, Long userId);
}
