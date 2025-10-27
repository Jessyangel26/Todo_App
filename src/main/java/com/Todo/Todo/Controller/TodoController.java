package com.Todo.Todo.Controller;

import com.Todo.Todo.Service.TodoService;
import com.Todo.Todo.model.Status;
import com.Todo.Todo.model.Todo;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/todos")
public class TodoController {
    private final TodoService service;

    public TodoController(TodoService service) {
        this.service = service;
    }

    // List with filter and sorting (default newest first)
    @GetMapping
    public String list(@RequestParam(required = false, defaultValue = "ALL") String filter, Model model) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        model.addAttribute("filter", filter);

        if ("PENDING".equalsIgnoreCase(filter)) {
            model.addAttribute("todos", service.findByStatus(Status.PENDING, sort));
        } else if ("DONE".equalsIgnoreCase(filter)) {
            model.addAttribute("todos", service.findByStatus(Status.DONE, sort));
        } else {
            model.addAttribute("todos", service.findAll(sort));
        }

        return "todos/list";
    }

    // Show add form
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("todo", new Todo());
        return "todos/form";
    }

    // Save new
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("todo") Todo todo, BindingResult br) {
        if (br.hasErrors()) {
            return "todos/form";
        }
        // createdAt should already be set on creation; for edits, preserve original createdAt if present
        service.save(todo);
        return "redirect:/todos";
    }

    // Edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Todo todo = service.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid todo Id:" + id));
        model.addAttribute("todo", todo);
        return "todos/form";
    }

    // Delete
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteById(id);
        return "redirect:/todos";
    }

    // Mark as done (inline)
    @GetMapping("/done/{id}")
    public String markDone(@PathVariable Long id, @RequestParam(required = false, defaultValue = "ALL") String filter) {
        service.markAsDone(id);
        return "redirect:/todos?filter=" + filter;
    }
}
