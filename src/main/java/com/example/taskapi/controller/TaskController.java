package com.example.taskapi.controller;

import com.example.taskapi.model.Task;
import com.example.taskapi.model.TaskExecution;
import com.example.taskapi.service.TaskService;
import com.example.taskapi.util.CommandValidator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService svc;

    public TaskController(TaskService svc) { this.svc = svc; }

    // GET /tasks or GET /tasks?id=123
    @GetMapping
    public ResponseEntity<?> getTasks(@RequestParam(required = false) String id) {
        if (id == null) {
            return ResponseEntity.ok(svc.all());
        } else {
            return svc.get(id).map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("task not found"));
        }
    }

    // PUT /tasks  (create/update)
    @PutMapping
    public ResponseEntity<?> putTask(@RequestBody Task t) {
        if (t.getId() == null || t.getId().isBlank()) return ResponseEntity.badRequest().body("id required");
        if (t.getCommand() == null || !CommandValidator.isSafe(t.getCommand()))
            return ResponseEntity.badRequest().body("command is unsafe or not allowed");
        svc.save(t);
        return ResponseEntity.ok(t);
    }

    // DELETE /tasks/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable String id) {
        if (svc.get(id).isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("task not found");
        svc.delete(id);
        return ResponseEntity.noContent().build();
    }

    // GET /tasks/search?name=foo
    @GetMapping("/search")
    public ResponseEntity<?> searchByName(@RequestParam String name) {
        List<Task> found = svc.findByName(name);
        if (found.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("no tasks found");
        return ResponseEntity.ok(found);
    }

    // PUT /tasks/{id}/executions  - run command for the task id
    @PutMapping("/{id}/executions")
    public ResponseEntity<?> runExecution(@PathVariable String id) {
        try {
            TaskExecution exec = svc.runTaskCommand(id);
            return ResponseEntity.ok(exec);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("execution failed: " + e.getMessage());
        }
    }
}
