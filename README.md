# demo
# Spring Boot – Student Management System

A hands-on Java backend development project designed to help students understand Spring Boot, MVC architecture, RESTful Web Services, Spring Data JPA, Hibernate and CRUD operations through practical implementation.

This project follows a progressive learning approach, starting from basic HTTP endpoints and gradually evolving into a database-backed backend application.

## Student handbook

[Open the Spring Boot Student Management handbook](docs/README.md) for the current PostgreSQL setup, REST API lab, ten-student dataset and repository query reference.

## Learning Objectives

- Understand Spring Boot fundamentals.
- Configure and run a Spring Boot application.
- Understand Maven and dependency management.
- Implement Model–View–Controller (MVC) architecture.
- Render static and dynamic HTML pages.
- Develop RESTful APIs.
- Handle HTTP requests and responses.
- Understand JSON serialization and deserialization.
- Implement CRUD operations.
- Understand Spring Beans, IoC and Dependency Injection.
- Integrate databases using Spring Data JPA and Hibernate.
- Manage source code using Git and GitHub.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring MVC | Web application and request handling |
| Maven | Build and dependency management |
| Thymeleaf | Server-side HTML rendering |
| Apache Tomcat | Embedded web server |
| Jackson | JSON serialization and deserialization |
| HTML, CSS and JavaScript | Presentation layer |
| IntelliJ IDEA / VS Code | Development environment |
| Postman | API testing |
| Git and GitHub | Version control |
| Spring Data JPA | Upcoming database integration |
| Hibernate | Upcoming ORM implementation |
| PostgreSQL | Planned relational database |

## Prerequisites

Before running this project, ensure the following software is available:

- Java Development Kit (JDK) 21
- IntelliJ IDEA or Visual Studio Code
- Git
- Postman (optional)
- Basic knowledge of Java, OOP and Collections

A separate Maven or Apache Tomcat installation is not required.

## Getting Started

### 1. Clone the Repository

Copy the repository URL from GitHub and execute:

```bash
git clone <repository-url>
```

Navigate to the cloned project directory.

### 2. Verify Java Installation

```bash
java -version
```

Ensure Java 21 is installed and configured.

### 3. Open the Project

Using IntelliJ IDEA:

1. Select File → Open.
2. Select the project directory.
3. Trust the project if prompted.
4. Allow Maven to download the required dependencies.
5. Configure the Project SDK as Java 21.

Using VS Code:

Install the following extensions:

```bash
code --install-extension vscjava.vscode-java-pack
code --install-extension vmware.vscode-boot-dev-pack
```

Open the project:

```bash
code .
```

### 4. Run the Application

Using IntelliJ IDEA, open `DemoApplication.java` and execute the main method.

Alternatively, use the Maven Wrapper.

macOS / Linux:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

To perform a clean build and run:

```bash
./mvnw clean spring-boot:run
```

### 5. Access the Application

Open the following URL in your browser:

http://localhost:8081

## Application Configuration

Configuration settings are maintained in:

```text
src/main/resources/application.properties
```

Current configuration:

```properties
spring.application.name=demo
server.port=8081
```

The server port can be modified according to availability.

## Project Structure

The project follows the standard Maven and Spring Boot directory structure.

```text
demo/
├── .mvn/
│   └── wrapper/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/demo/
│   │   │       ├── DemoApplication.java
│   │   │       ├── HelloController.java
│   │   │       ├── StudentRestController.java
│   │   │       └── model/
│   │   │           └── Student.java
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       │   └── home.html
│   │       └── application.properties
│   └── test/
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

The project structure will expand as Service, Repository and database layers are introduced.

## Understanding the Project Components

| Component | Responsibility |
|---|---|
| DemoApplication.java | Application entry point |
| HelloController.java | MVC controller and HTML rendering |
| StudentRestController.java | Student REST API endpoints |
| Student.java | Student data model |
| home.html | Thymeleaf view template |
| application.properties | Application configuration |
| pom.xml | Maven dependencies and build configuration |
| static/ | Static HTML, CSS, JavaScript and images |
| templates/ | Dynamic HTML templates |

## MVC Architecture

MVC stands for Model–View–Controller.

- Model: Represents application data.
- View: Displays information to the user.
- Controller: Handles requests and coordinates application operations.

```mermaid
flowchart TD
    A[Client / Browser] --> B[DispatcherServlet]
    B --> C[Controller]
    C --> D[Model]
    D --> E[Thymeleaf View]
    E --> F[HTML Response]
    F --> A
```

The application demonstrates both traditional MVC and REST API development.

## REST API Architecture

```mermaid
flowchart TD
    A[Client / Postman / Frontend]
    A -->|HTTP Request| B[REST Controller]
    B --> C[Java Model and Collections]
    C --> D[Jackson Serialization]
    D -->|JSON Response| A
```

The initial implementation uses Java Collections for temporary data storage. This will later be replaced with database persistence using Spring Data JPA and Hibernate.

## Student Model

The Student class represents structured student information.

Example JSON representation:

```json
{
    "id": 101,
    "name": "Arun",
    "department": "CSE",
    "rollNumber": "CSE001"
}
```

The model demonstrates Java concepts including:

- Classes and objects
- Encapsulation
- Constructors
- Getters and setters
- Collections
- Object serialization

## HTTP Methods and CRUD Operations

| HTTP Method | CRUD Operation | Purpose |
|---|---|---|
| GET | Read | Retrieve information |
| POST | Create | Create new records |
| PUT | Update | Replace existing records |
| PATCH | Update | Partially update records |
| DELETE | Delete | Remove records |

## API Endpoints

### Base URL

```text
http://localhost:8081
```

### MVC Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | / | Render the home page |

### REST API Learning Exercises

The following endpoints are introduced throughout the REST API lessons. Availability depends on the current lesson and repository commit.

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/students | Retrieve all students |
| GET | /api/student?id=101 | Retrieve student using a query parameter |
| GET | /api/students/101 | Retrieve student using a path variable |
| GET | /api/students/filter?department=CSE | Filter students by department |
| GET | /api/students/search?department=CSE&minId=101&maxId=105 | Filter using multiple query parameters |
| GET | /api/departments/CSE/students/101 | Retrieve using multiple path variables |
| GET | /api/departments/CSE/students?name=Arun | Combine path variables and query parameters |

### Upcoming CRUD Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/students | Create a student |
| PUT | /api/students/101 | Update student information |
| PATCH | /api/students/101 | Partially update student information |
| DELETE | /api/students/101 | Delete a student |

## API Request Examples

### Retrieve All Students

```bash
curl http://localhost:8081/api/students
```

### Retrieve a Specific Student

```bash
curl http://localhost:8081/api/students/101
```

### Multiple Request Parameters

```bash
curl "http://localhost:8081/api/students/search?department=CSE&minId=101&maxId=105"
```

### Multiple Path Variables

```bash
curl http://localhost:8081/api/departments/CSE/students/101
```

### Create a Student

The following example applies after implementing the POST endpoint.

```bash
curl -X POST http://localhost:8081/api/students \
-H "Content-Type: application/json" \
-d '{"id":106,"name":"Sanjay","department":"CSE","rollNumber":"CSE006"}'
```

## Important Spring Boot Annotations

| Annotation | Description |
|---|---|
| @SpringBootApplication | Configures and bootstraps the application |
| @Controller | Handles MVC requests |
| @RestController | Handles REST API requests |
| @RequestMapping | Defines request mappings |
| @GetMapping | Handles GET requests |
| @PostMapping | Handles POST requests |
| @PutMapping | Handles PUT requests |
| @PatchMapping | Handles PATCH requests |
| @DeleteMapping | Handles DELETE requests |
| @RequestParam | Extracts request parameters |
| @PathVariable | Extracts URL path variables |
| @RequestBody | Maps request body data to Java objects |
| @ResponseBody | Returns data directly in the response body |
| @ModelAttribute | Binds request parameters to model objects |
| @Component | Identifies Spring-managed components |
| @Service | Identifies service-layer components |
| @Repository | Identifies data-access components |
| @Autowired | Supports dependency injection |
| @Entity | Maps a Java class as a persistent entity |
| @Id | Identifies an entity's primary key |
| @GeneratedValue | Configures automatic primary key generation |
| @Table | Configures database table mapping |
| @Column | Configures database column mapping |

## HTTP Status Codes

| Status Code | Meaning |
|---|---|
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 405 | Method Not Allowed |
| 409 | Conflict |
| 415 | Unsupported Media Type |
| 500 | Internal Server Error |

## API Testing

APIs can be tested using:

- Browser
- Chrome Developer Tools
- Postman
- cURL
- IntelliJ HTTP Client, where available

Using Chrome Developer Tools:

1. Open the application in Chrome.
2. Right-click and select Inspect.
3. Navigate to the Network tab.
4. Refresh the page.
5. Select the corresponding request.
6. Inspect Headers, Payload, Response and Timing.

Using Postman:

1. Select the appropriate HTTP method.
2. Enter the API URL.
3. Configure request headers if required.
4. For JSON requests, select Body → raw → JSON.
5. Enter the request body.
6. Click Send.
7. Verify the response body and status code.

## Learning Roadmap

### Module 1 – Introduction to Spring Boot

- [x] Introduction to Spring Framework and Spring Boot
- [x] Spring Initializr
- [x] IntelliJ IDEA and VS Code setup
- [x] Maven and dependencies
- [x] Spring Boot application structure
- [x] Application entry point
- [x] Embedded Tomcat server
- [x] Application configuration
- [x] MVC architecture
- [x] Controllers and multiple controllers
- [x] Thymeleaf and dynamic HTML rendering

### Module 2 – Spring Boot Web Services

- [x] Introduction to REST APIs
- [x] REST Controllers
- [x] HTTP GET requests
- [x] JSON responses
- [x] Map and List collections
- [x] Java Model classes and POJO
- [x] Serialization and deserialization concepts
- [x] Request parameters
- [x] Path variables
- [x] Multiple request parameters
- [x] Multiple path variables
- [x] Optional and default parameters
- [x] Combining request parameters and path variables
- [ ] POST Mapping
- [ ] RequestBody
- [ ] PUT Mapping
- [ ] PATCH Mapping
- [ ] DELETE Mapping
- [ ] ResponseEntity
- [ ] Complete API testing using Postman

### Module 3 – Spring Data JPA and Hibernate

- [ ] Spring Beans
- [ ] Inversion of Control (IoC)
- [ ] Dependency Injection
- [ ] Service layer
- [ ] Repository layer
- [ ] Object Relational Mapping (ORM)
- [ ] JDBC fundamentals
- [ ] Introduction to JPA
- [ ] Introduction to Hibernate
- [ ] Spring Data JPA
- [ ] PostgreSQL setup
- [ ] Database connectivity
- [ ] Entity and table mapping
- [ ] Primary keys
- [ ] JpaRepository

### Module 4 – Database CRUD Operations

- [ ] Create student
- [ ] Retrieve all students
- [ ] Retrieve student by ID
- [ ] Update student
- [ ] Delete student
- [ ] Custom queries
- [ ] Input validation
- [ ] Exception handling
- [ ] HTTP status code handling
- [ ] End-to-end API testing

## Planned Layered Architecture

```mermaid
flowchart TD
    A[Client / Frontend]
    A --> B[REST Controller]
    B --> C[Service Layer]
    C --> D[Repository Layer]
    D --> E[Spring Data JPA]
    E --> F[Hibernate ORM]
    F --> G[(PostgreSQL Database)]
```

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses |
| Service | Implements business logic |
| Repository | Provides data-access operations |
| Entity | Represents persistent application data |
| Database | Provides permanent storage |

## Git and GitHub Workflow

This repository follows incremental development, with commits created after individual lessons or features.

Check project status:

```bash
git status
```

Stage changes:

```bash
git add .
```

Commit changes:

```bash
git commit -m "feat: implement student REST APIs"
```

Push changes:

```bash
git push origin main
```

View commit history:

```bash
git log --oneline
```

### Commit Message Convention

| Prefix | Purpose |
|---|---|
| feat | Introduce a new feature |
| fix | Fix an existing issue |
| docs | Update documentation |
| refactor | Improve code structure |
| test | Add or modify tests |
| chore | Update configuration or development tooling |

Example:

```text
feat: implement multiple request parameters
feat: implement student registration API
feat: integrate Spring Data JPA
fix: resolve student retrieval issue
docs: update project README
```

## Build and Test

Compile the application:

```bash
./mvnw compile
```

Run automated tests:

```bash
./mvnw test
```

Create the application JAR:

```bash
./mvnw clean package
```

The generated build artifacts will be available inside the `target/` directory.

## Common Issues and Troubleshooting

| Issue | Solution |
|---|---|
| Port 8080 already in use | Configure another port in application.properties |
| Whitelabel Error Page | Verify the endpoint and controller mapping |
| Maven dependency error | Reload Maven dependencies |
| Controller not detected | Verify component scanning and package structure |
| HTML page not rendering | Verify Thymeleaf dependency and template location |
| Run button unavailable | Run DemoApplication.java instead of a controller |
| Changes not reflected | Stop the application and perform a clean build |
| 400 Bad Request | Verify required parameters and request body |
| 405 Method Not Allowed | Verify the HTTP request method |
| 415 Unsupported Media Type | Verify the Content-Type header |

## Current Limitations

- Student data is currently stored temporarily using Java Collections.
- Data resets when the application restarts.
- Database persistence is planned for the JPA and Hibernate module.
- Authentication and authorization are not implemented.
- Comprehensive server-side validation and automated testing are pending.
- Dependency security warnings must be reviewed before production deployment.

## Security Guidelines

- Never commit passwords, API keys or access tokens.
- Use environment variables for sensitive configuration.
- Keep project dependencies updated.
- Review vulnerability reports before deployment.
- Exclude generated build artifacts and local configuration files from Git.

## Future Enhancements

- PostgreSQL database integration
- Spring Data JPA and Hibernate
- Complete CRUD operations
- DTOs and validation
- Global exception handling
- Pagination, sorting and filtering
- Spring Security
- JWT authentication
- Swagger / OpenAPI documentation
- React frontend integration
- Docker containerization
- Cloud deployment

## Official Documentation

- Spring Boot: https://spring.io/projects/spring-boot
- Spring Initializr: https://start.spring.io
- Spring Framework: https://spring.io/projects/spring-framework
- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- Hibernate: https://hibernate.org
- PostgreSQL: https://www.postgresql.org/docs/
- Maven: https://maven.apache.org
- IntelliJ IDEA: https://www.jetbrains.com/idea/
- Postman: https://learning.postman.com
- Git: https://git-scm.com/doc

## Project Purpose

This repository is maintained for educational and hands-on training purposes. Each lesson introduces new concepts and gradually transforms a basic Spring Boot application into a structured, database-backed backend system.

**Learn → Implement → Test → Commit → Improve**
