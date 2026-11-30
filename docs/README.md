# Spring Boot Student Management handbook

Build and test a database-backed Java API using the Student Management project. You will run the application, follow a request from Spring MVC to PostgreSQL, and use a ten-student dataset to practise CRUD and repository queries.

Start with one operating-system setup lesson. Complete the PostgreSQL lessons before running the current application. Each core lesson links to source code, includes a practice task, and gives you a way to check your work.

## Core lessons

| Lesson | What you will do |
| --- | --- |
| [01. Spring Boot, Java and Maven](01-spring-boot-java-maven.mdx) | Identify the project entry point, dependencies and build commands. |
| [02. macOS setup](02-macos-setup.mdx) | Install JDK 21, open the repository and verify Maven. |
| [03. Windows setup](03-windows-setup.mdx) | Install JDK 21, configure PowerShell and verify Maven. |
| [04. PostgreSQL setup and pgAdmin](04-postgresql-setup.mdx) | Install PostgreSQL, connect as an administrator and create a classroom database and role. |
| [05. Connect and run the application](05-connect-and-run.mdx) | Configure `.env`, start Spring Boot and verify the connection with SQL. |
| [06. Spring MVC and Thymeleaf](06-mvc-and-thymeleaf.mdx) | Trace an HTML response through a controller, model and view. |
| [07. Packages and service architecture](07-packages-and-service.mdx) | Follow constructor injection and trace controller, service, entity and repository responsibilities. |
| [08. REST requests and CRUD](08-rest-crud.mdx) | Send GET, POST, PUT, PATCH and DELETE requests and inspect the status codes. |
| [09. Bulk operations and ten-student dataset](09-bulk-operations.mdx) | Load the ten classroom students and test bulk deletion. |
| [10. Validation and HTTP errors](10-validation.mdx) | Check request binding, business rules and database constraints. |
| [11. JPA, Hibernate and persistence](11-jpa-and-hibernate.mdx) | Map `Student` to PostgreSQL and compare `persist`, `save`, flush and commit. |
| [12. Repository derived queries](12-derived-queries.mdx) | Read all six repository declarations, practise with 22 keywords and compare JPQL with native SQL. |

## Planned lessons

| Lesson | Learning goal |
| --- | --- |
| [13. Data transfer objects](planned/13-dto.mdx) | Give an API its own request and response types. |
| [14. Centralized exception handling](planned/14-exceptions.mdx) | Give API clients a consistent error format. |
| [15. Spring Security](planned/15-security.mdx) | Authenticate users and authorize student reads and writes. |

## Quick links

- [REST endpoint reference](08-rest-crud.mdx#endpoint-reference)
- [Copy the ten-student JSON](09-bulk-operations.mdx#ten-student-payload)
- [Repository keyword reference](12-derived-queries.mdx#keyword-reference)
- [Repository source and project README](../README.md)
