package com.example.taskapi.repo;

import com.example.taskapi.model.Task;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class TaskRepository {
    private final Map<String, Task> store = new ConcurrentHashMap<>();

    public List<Task> findAll() { return new ArrayList<>(store.values()); }
    public Optional<Task> findById(String id) { return Optional.ofNullable(store.get(id)); }
    public void save(Task task) { store.put(task.getId(), task); }
    public void deleteById(String id) { store.remove(id); }
    public List<Task> findByNameContains(String q) {
        List<Task> res = new ArrayList<>();
        for (Task t : store.values()) {
            if (t.getName() != null && t.getName().toLowerCase().contains(q.toLowerCase())) res.add(t);
        }
        return res;
    }
}
