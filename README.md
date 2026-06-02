# ImpanoX – Talent Discovery & Growth Platform  
**A Spring Boot REST API for managing employee skills, locations, and recognition**

---

## Project Overview

**ImpanoX** helps companies:
- Discover hidden employee talents
- Track skill growth
- Plan training & promotions
- Recognize high performers

---

## Entity Relationship Diagram (ERD)

<img width="481" height="410" alt="ImpanoX ERD diagram" src="https://github.com/user-attachments/assets/57e7d10b-a67f-4884-a86a-aea21034c163" />


erDiagram
    LocationType {
        String PROVINCE
        String DISTRICT
        String SECTOR
        String CELL
        String VILLAGE
    }

    ProficiencyLevel {
        String BEGINNER
        String INTERMEDIATE
        String ADVANCED
    }

    SkillType {
        String CREATIVE
        String TECHNICAL
        String LEADERSHIP
        String ENTREPRENEURIAL
        String LANGUAGE
        String HOBBY
    }

    Location ||--o{ Employee : "works in"
    Location ||--o{ Location : "has parent"
    Employee ||--o{ EmployeeSkill : "possesses"
    Skill ||--o{ EmployeeSkill : "is rated in"
    Employee ||--o{ Recognition : "receives"

    Location {
        UUID id PK
        LocationType location_type
        String name
        String code
        UUID parent_id FK
    }

    Employee {
        UUID id PK
        String first_name
        String last_name
        String email "unique"
        String code "unique"
        LocalDate hire_date
        UUID location_id FK
    }

    Skill {
        UUID id PK
        String name "unique"
        String code
        String description
        SkillType category
        Boolean is_core
    }

    EmployeeSkill {
        UUID id PK
        UUID employee_id FK
        UUID skill_id FK
        String proficiency_level
        LocalDate acquisition_date
        String progress_notes
    }

    Recognition {
        UUID id PK
        UUID employee_id FK "unique"
        String code "unique"
        String description
        LocalDate date_awarded
        String awarded_by
    }
```

---

## API Endpoints (Employee Module)

| Method | Endpoint | Description | Status |
|-------|---------|-------------|--------|
| `POST` | `/api/employees` | Create new employee | 201 / 409 |
| `GET` | `/api/employees/{id}` | Get employee by ID | 200 / 404 |
| `GET` | `/api/employees` | Get all employees | 200 |
| `PUT` | `/api/employees/{code}` | Update by code | 200 / 404 |
| `DELETE` | `/api/employees/{code}` | Delete by code | 200 / 404 |

---

## Tech Stack

- **Java 21**
- **Spring Boot 3.4.3**
- **Spring Data JPA**
- **PostgreSQL**
- **Maven**
- **UUID as Primary Key**

---

## How to Run

```bash
# 1. Clone repo
git clone <your-repo-url>

# 2. Configure PostgreSQL in application.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/impanox
spring.datasource.username=your_user
spring.datasource.password=your_pass

# 3. Run
mvn spring-boot:run
```

---

## Project Structure

```
src/
 └── main/
     ├── java/com/example/ImpanoX/
     │   ├── model/        → Entities (Employee, Location, etc.)
     │   ├── repository/   → JpaRepository interfaces
     │   ├── service/      → Business logic
     │   └── controller/   → REST APIs
     └── resources/
         └── application.properties
```

---
