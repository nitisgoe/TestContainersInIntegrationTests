# TestContainersInIntegrationTests

A Spring Boot REST API for user management, demonstrating best practices in service, repository, and controller layers, with integrated security and validation.

## Features
- User registration and retrieval endpoints
- Spring Security with BCrypt password encoding
- JPA/Hibernate for persistence (H2 in-memory database by default)
- DTO and ModelMapper for data transfer
- Exception handling and validation
- Integration and repository tests using JUnit and Spring Boot Test 
- TestContainers for integration testing with PostgreSQL

## Endpoints
POST /users – Create a new user
GET /users?page=0&limit=2 – List users with pagination

## Getting Started
### Prerequisites
- Java 11+
- Maven

## Project Structure
- service/ – Business logic
- io/ – JPA entities and repositories
- ui/controllers/ – REST controllers
- ui/request/response/ – API models

## Technologies
- Spring Boot
- Spring Data JPA
- H2 Database
- ModelMapper
- JUnit 5
- TestContainers

## Testing & TestContainers
This project uses a comprehensive testing strategy with JUnit 5, Spring Boot Test, and TestContainers for integration testing with MySQL.

## Test Types
- Unit & Integration Tests:
  - Unit tests for service and repository layers.
  - Integration tests for controller endpoints and JPA repositories.
  - @DataJpaTest for JPA repository and entity integration tests.
  - @SpringBootTest for full application context and REST API integration tests.
  - @TestMethodOrder, @Order, and @TestInstance for controlling test execution order and lifecycle.
  
- TestContainers:
  - @Testcontainers and @Container are used to spin up a real MySQL container for integration tests (UserControllerWithTestContainersIntegrationTests).
  - MySQLContainer from TestContainers library is used to provide a real database environment for tests, ensuring production-like reliability.

## Key Annotations
- @DataJpaTest: Loads only JPA components for fast repository/entity tests.
- @SpringBootTest: Loads the full Spring context for end-to-end tests.
- @Testcontainers: Enables TestContainers support.
- @Container: Marks a container managed by TestContainers.
- @Autowired: Injects Spring beans into test classes.
- @BeforeEach: Setup logic before each test.
- @Test, @DisplayName, @Order: JUnit 5 test definitions and metadata.
- @TestPropertySource: Loads custom properties for tests.

## Example Test Scenarios
### Entity & Repository Tests:
- Validate entity constraints (e.g., unique userId, field length).
- Test repository methods (e.g., find by email, find by domain).
### Controller Integration Tests:
- Test user creation, login, and JWT-protected endpoints.
- Verify error handling (e.g., forbidden access without JWT).
### TestContainers Integration:
- Start a real MySQL container for API tests.
- Ensure the application works with a real database, not just H2.

## Running Tests
 - ./mvnw test