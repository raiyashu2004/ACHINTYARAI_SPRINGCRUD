# Student Management – Spring Boot + JDBC

A Spring Boot REST API that performs CRUD operations on a **Student** entity
using **JdbcTemplate** (plain SQL, no ORM/Hibernate).

---

## Project Structure

```
student-management/
├── pom.xml
└── src/
    └── main/
        ├── java/com/example/studentmanagement/
        │   ├── StudentManagementApplication.java   ← Entry point
        │   ├── controller/
        │   │   └── StudentController.java          ← REST layer
        │   ├── service/
        │   │   ├── StudentService.java             ← Business interface
        │   │   └── StudentServiceImpl.java         ← Business logic
        │   ├── repository/
        │   │   ├── StudentRepository.java          ← Data-access interface
        │   │   └── StudentRepositoryImpl.java      ← JdbcTemplate CRUD
        │   ├── model/
        │   │   └── Student.java                    ← Entity class
        │   └── exception/
        │       ├── StudentNotFoundException.java
        │       └── GlobalExceptionHandler.java
        └── resources/
            ├── application.properties              ← DB config
            └── schema.sql                          ← Auto DDL
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| JDK  | 17+     |
| Maven | 3.8+  |
| PostgreSQL | 14+ |

---

## Database Setup

```sql
-- 1. Create the database
CREATE DATABASE studentdb;

-- 2. Create a user (optional but recommended)
CREATE USER student_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE studentdb TO student_user;
```

The `students` table is created **automatically** at startup via `schema.sql`.

---

## Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/studentdb
spring.datasource.username=postgres
spring.datasource.password=your_password
```

---

## Running the Application

```bash
# Clone / navigate to the project root
mvn spring-boot:run
```

The API starts on **http://localhost:8080**.

---

## REST API Reference

### Create a Student
```
POST /students
Content-Type: application/json

{
  "name":   "Alice Smith",
  "email":  "alice@example.com",
  "course": "Computer Science"
}
```
**Response 201 Created**
```json
{ "id": 1, "name": "Alice Smith", "email": "alice@example.com", "course": "Computer Science" }
```

---

### Get All Students
```
GET /students
```
**Response 200 OK**
```json
[
  { "id": 1, "name": "Alice Smith", "email": "alice@example.com", "course": "Computer Science" },
  { "id": 2, "name": "Bob Jones",   "email": "bob@example.com",   "course": "Mathematics" }
]
```

---

### Get Student by ID
```
GET /students/1
```
**Response 200 OK** – returns the student object.  
**Response 404 Not Found** – if ID does not exist.

---

### Update a Student
```
PUT /students/1
Content-Type: application/json

{
  "name":   "Alice Updated",
  "email":  "alice@example.com",
  "course": "Data Science"
}
```
**Response 200 OK** – returns the updated student.

---

### Delete a Student
```
DELETE /students/1
```
**Response 204 No Content** – on success.  
**Response 404 Not Found** – if ID does not exist.

---

## Running Tests

```bash
mvn test
```

---

## Error Response Format

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status":    404,
  "error":     "Not Found",
  "message":   "Student not found with ID: 99"
}
```

Validation errors return a `details` map of field → message pairs.
