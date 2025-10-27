package com.Todo.Todo.Service;

import com.Todo.Todo.Repository.TodoRepository;
import com.Todo.Todo.model.Status;
import com.Todo.Todo.model.Todo;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;
import java.util.Optional;

import java.util.List;

@Service
public class TodoService {

    private final TodoRepository repo;

    public TodoService(TodoRepository repo) {
        this.repo = repo;
    }

    public List<Todo> findAll(Sort sort) {
        return repo.findAll(sort);
    }

    public List<Todo> findByStatus(Status status, Sort sort) {
        // simple: use repository status, then sort in-memory by createdAt if needed
        List<Todo> result = repo.findByStatus(status);
        result.sort((a,b) -> b.getCreatedAt().compareTo(a.getCreatedAt())); // newest first
        return result;
    }

    public Optional<Todo> findById(Long id) { return repo.findById(id); }

    public Todo save(Todo todo) { return repo.save(todo); }

    public void deleteById(Long id) { repo.deleteById(id); }

    public void markAsDone(Long id) {
        repo.findById(id).ifPresent(t -> {
            t.setStatus(Status.DONE);
            repo.save(t);
        });
    }
}
