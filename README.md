# Task Manager — Full Stack Application (with Test Suite)

A full-stack Task Management application built with **Spring Boot 4** (backend) and **React + Vite** (frontend). Users can create, track, filter, and manage tasks with priorities and due dates.

This version adds a **complete test suite** covering all three layers of the backend — repository, service, and controller — so every change is verified before it ships.

---

## 🚀 Features

- **CRUD Operations:** Create, Read, Update (Mark as Complete), and Delete tasks
- **Priority Levels:** `LOW`, `MEDIUM`, `HIGH` with color-coded badges
- **Smart Sorting:** Tasks sorted by priority (High → Low), then earliest due date
- **Dynamic Filtering:** Filter by completion status and priority level
- **Validation & Error Handling:** Backend validation with structured error responses (400 / 404 / 500)
- **Responsive UI:** Clean, modern interface built with custom CSS

---

## 🧪 Test Suite

| Test class | Type | Tests | What it verifies |
|---|---|---|---|
| `TaskRepositoryTest` | `@DataJpaTest` + H2 | 3 | Auto-generated SQL queries + entity mapping |
| `TaskServiceTest` | Mockito (`@Mock`) | 6 | Business logic — creation, lookup, sorting, completion, deletion |
| `TaskControllerTest` | `@WebMvcTest` + `MockMvc` | 8 | HTTP status codes + JSON responses for every endpoint |
| **Total** | | **17** | |

Run the full suite:

```bash
./mvnw test
```

**All 17 tests pass in under 5 seconds** — no MySQL required (repository tests use an in-memory H2 database).

---

## 🛠️ Tech Stack

**Backend:**
- Java 17+
- Spring Boot 4 (Web MVC, Data JPA)
- Hibernate
- H2 (test scope)
- Maven

**Testing:**
- JUnit 5
- Mockito
- AssertJ
- MockMvc
- `@DataJpaTest`, `@WebMvcTest`

**Frontend:**
- React + Vite
- Axios
- Custom CSS

---

## 📂 Project Structure

```
Project-3---task-manager-with-tests/
├── src/
│   ├── main/java/com/inika/task_manager/    # Backend source
│   │   ├── TaskController.java
│   │   ├── TaskService.java
│   │   ├── TaskRepository.java
│   │   ├── Task.java
│   │   ├── TaskRequestDTO.java
│   │   ├── Priority.java
│   │   ├── TaskNotFoundException.java
│   │   └── GlobalExceptionHandler.java
│   └── test/java/com/inika/task_manager/    # Test suite
│       ├── TaskRepositoryTest.java
│       ├── TaskServiceTest.java
│       └── TaskControllerTest.java
├── pom.xml
└── task_manager_frontend/                   # React + Vite frontend
```

---

## ⚙️ Getting Started

### Prerequisites
- Java 17+ and Maven
- Node.js and npm
- MySQL (for running the app locally)

### 1. Run the Backend

```bash
./mvnw spring-boot:run
```

Backend runs on `http://localhost:8080`.

### 2. Run the Frontend (second terminal)

```bash
cd task_manager_frontend
npm install
npm run dev
```

Frontend runs on `http://localhost:5173`.

### 3. Run the Tests

```bash
./mvnw test
```

No MySQL needed — tests use an in-memory H2 database.

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/tasks` | Create a task |
| `GET` | `/api/tasks` | List tasks (optional `?completed=` and `?priority=` filters) |
| `GET` | `/api/tasks/{id}` | Get one task |
| `PUT` | `/api/tasks/{id}` | Update a task |
| `PATCH` | `/api/tasks/{id}/complete` | Mark a task complete |
| `DELETE` | `/api/tasks/{id}` | Delete a task |

---

## 👩‍💻 Author

**Inika Kumar**
- GitHub: [@inikakumar](https://github.com/inikakumar)
```
