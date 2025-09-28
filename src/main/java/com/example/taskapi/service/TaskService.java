package com.example.taskapi.service;

import com.example.taskapi.model.Task;
import com.example.taskapi.model.TaskExecution;
import com.example.taskapi.repo.TaskRepository;
import com.example.taskapi.util.CommandValidator;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class TaskService {
    private final TaskRepository repo;

    public TaskService(TaskRepository repo) { this.repo = repo; }

    public List<Task> all() { return repo.findAll(); }
    public Optional<Task> get(String id) { return repo.findById(id); }
    public void save(Task t) { repo.save(t); }
    public void delete(String id) { repo.deleteById(id); }
    public List<Task> findByName(String q) { return repo.findByNameContains(q); }

    public TaskExecution runTaskCommand(String taskId) throws Exception {
        Task t = repo.findById(taskId).orElseThrow(() -> new IllegalArgumentException("task not found"));
        String cmd = t.getCommand();
        if (!CommandValidator.isSafe(cmd)) throw new IllegalArgumentException("command not allowed or unsafe");

        Instant start = Instant.now();
        ProcessBuilder pb = new ProcessBuilder();
        // simple split
        String[] parts = cmd.split("\\s+");
        pb.command(parts);
        Process p = pb.start();

        boolean finished = p.waitFor(10, TimeUnit.SECONDS); // timeout 10s
        Instant end = Instant.now();

        StringBuilder out = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                finished ? p.getInputStream() : p.getErrorStream()
        ))) {
            String line;
            while ((line = br.readLine()) != null) {
                out.append(line).append(System.lineSeparator());
            }
        }
        if (!finished) {
            p.destroyForcibly();
            out.append("<<TIMEOUT>>");
        }

        TaskExecution exec = new TaskExecution(start, end, out.toString().trim());
        t.getTaskExecutions().add(exec);
        repo.save(t);
        return exec;
    }
}
