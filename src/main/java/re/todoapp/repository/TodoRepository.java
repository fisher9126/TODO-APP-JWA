package re.todoapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import re.todoapp.model.Todo;

public interface TodoRepository extends JpaRepository<Todo, Long> {
}
