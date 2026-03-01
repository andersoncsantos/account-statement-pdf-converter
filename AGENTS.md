# AGENTS.md - PDF Converter Project Guidelines

This document provides guidelines for agentic coding agents working on this repository.

## 1. Build and Test Commands

### Build Commands
```bash
# Run the application
./gradlew bootRun

# Clean and build
./gradlew clean build

# Generate JAR file
./gradlew bootJar

# Check dependencies
./gradlew dependencies
```

### Test Commands
```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests "com.anderson.pdfconverter.TransactionMapperTest"

# Run specific test method
./gradlew test --tests "com.anderson.pdfconverter.TransactionMapperTest.toAvro should convert Transaction to TransactionAvro"

# Run tests with verbose output
./gradlew test --info

# Run tests in continuous mode (watch for changes)
./gradlew test --continuous
```

## 2. Technology Stack

- **Framework:** Spring Boot 3.3.7
- **Language:** Kotlin 1.9.25
- **JVM:** Java 17
- **Build Tool:** Gradle 8.14.3
- **PDF Processing:** Apache PDFBox 2.0.29
- **Messaging:** Apache Kafka with Avro serialization
- **Testing:** JUnit 5, MockK, Kotest

## 3. Project Structure

This project follows **Clean Architecture** with the following layers:

```
src/main/kotlin/com/anderson/pdfconverter/
├── adapters/           # External interfaces (HTTP, Kafka, etc.)
│   ├── http/          # REST controllers
│   ├── kafka/         # Kafka producers/consumers
│   └── avro/          # Avro mappers
├── application/       # Application services and use cases
│   └── service/       # Business logic services
│       └── parser/    # PDF parsers for different banks
├── domain/           # Domain layer (entities, ports)
│   ├── model/         # Domain models
│   └── ports/         # Interface definitions
├── common/            # Shared utilities
│   └── util/          # Helper functions
└── configuration/     # Spring configuration
```

## 4. Code Style Guidelines

### General Principles
- Prefer Kotlin over Java unless explicitly required
- Follow Clean Code and Clean Architecture principles
- Use meaningful, descriptive names for classes, functions, and variables
- Keep functions small and focused on a single responsibility
- Avoid unnecessary complexity and over-engineering

### Naming Conventions
- **Classes:** PascalCase (e.g., `PdfToCsvService`, `TransactionMapper`)
- **Functions:** camelCase (e.g., `convertPdfToCsv`, `parseTransactions`)
- **Variables:** camelCase (e.g., `inputStream`, `transactionList`)
- **Constants:** UPPER_SNAKE_CASE (e.g., `MAX_RETRY_ATTEMPTS`)
- **Packages:** lowercase with dots (e.g., `com.anderson.pdfconverter`)

### Imports
- Use explicit imports (no wildcard imports)
- Order imports alphabetically within groups
- Group imports: standard library, external libraries, project imports

### Formatting
- Use 4 spaces for indentation (Kotlin default)
- Keep line length under 120 characters when practical
- Use blank lines to separate logical sections
- Use `//` for single-line comments, `/* */` for multi-line
- Avoid unnecessary comments - code should be self-explanatory

### Types
- Use explicit types for public API functions
- Prefer `val` over `var` whenever possible
- Use nullable types (`?`) when a value can be null
- Avoid `Any` and `Object` types unless necessary

### Error Handling
- Use try-catch for recoverable errors
- Let exceptions propagate for unrecoverable errors
- Log errors with appropriate context before throwing
- Use custom exceptions for domain-specific error cases
- Never swallow exceptions silently

```kotlin
// Good error handling example
fun sendTransaction(topic: String, transaction: TransactionAvro) {
    try {
        kafkaTemplate.send(topic, transaction)
    } catch (e: SerializationException) {
        logger.error("Schema registration failed for topic: {}", topic, e)
        throw e
    }
}
```

## 5. Testing Guidelines

### Test Framework
- Use **JUnit 5** as the testing framework
- Use **MockK** for mocking
- Use **Kotest** for property-based testing when appropriate

### Test Structure
Follow **Given-When-Then** (BDD) structure:

```kotlin
@Test
fun `toAvro should convert Transaction to TransactionAvro`() {
    // Given
    val transaction = Transaction(
        date = "2024-01-15",
        description = "Coffee Shop",
        amount = "15.50",
        balance = "1000.00"
    )

    // When
    val avro = TransactionMapper.toAvro(transaction)

    // Then
    assertEquals("2024-01-15", avro.getDate())
    assertEquals("Coffee Shop", avro.getDescription())
}
```

### Test Naming
- Use descriptive test names that explain the scenario
- Format: `should [expected behavior] when [condition]`
- Example: `should return empty list when PDF has no transactions`

### Test Location
- Unit tests: `src/test/kotlin/`
- Match package structure with main source
- Test class name: `<ClassName>Test` or `<ClassName>PropertyTest` for property-based tests

## 6. Git Conventions

### Commit Messages
- Use clear, concise commit messages
- Start with a verb (Add, Fix, Update, Remove)
- Keep the first line under 72 characters
- Add details in the body if needed

### Branch Naming
- Use descriptive branch names
- Examples: `feature/add-new-parser`, `fix/kafka-error-handling`

## 7. Adding New Features

### Adding a New Bank Parser
1. Create a new class implementing `PdfStatementParser` interface
2. Implement `canParse(text: String): Boolean` for detection
3. Implement `parse(inputStream: InputStream): List<Transaction>`
4. Register as a Spring `@Component`
5. Add detection logic in `ParserDetectorService`

Example:
```kotlin
@Component
class NewBankParser : PdfStatementParser {
    override fun canParse(text: String): Boolean {
        return text.contains("BANK_IDENTIFIER", ignoreCase = true)
    }

    override fun parse(inputStream: InputStream): List<Transaction> {
        // Implementation
    }
}
```

### Adding New Kafka Topics
1. Define Avro schema in `src/main/avro/`
2. Run `./gradlew generateAvroJava` to generate Java classes
3. Create mapper functions in `adapters/avro/`
4. Use `KafkaMessageProducer` to publish messages

## 8. Configuration

### Environment Variables
- Use `application.yml` for default configuration
- Use environment-specific profiles (e.g., `application-dev.yml`)
- Secrets should be managed via Vault (configured in `VaultSecrets.kt`)

### Application Ports
- Default: `8080`
- Actuator: `8081`
- Kafka: `9092` (local)

## 9. Important Files

- `build.gradle.kts` - Build configuration and dependencies
- `src/main/resources/application.yml` - Application configuration
- `docker-compose.yml` - Local Kafka and services setup
- `KAFKA_SETUP.md` - Kafka setup instructions
- `README.md` - Project overview and API documentation
