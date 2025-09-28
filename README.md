# Task API (Spring Boot)

Simple in-memory REST API for managing "Task" objects and running their shell commands.

Build & run:
```
mvn clean package
mvn spring-boot:run
```

Notes:
- Command validation allows only a small whitelist: echo, date, ls, pwd, uname, cat, whoami.
- Execution uses ProcessBuilder with a 10s timeout and stores output in taskExecutions.
- This is a demo. For production, use containers or Kubernetes job execution and stronger sandboxing.
