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
./gradlew test --tests "com.anderson.pdfconverter.ParserUnitTests"

# Run specific test method
./gradlew test --tests "com.anderson.pdfconverter.NubankParserTest.canParse should return true only when Nubank markers are present"

# Run tests with verbose output
./gradlew test --info

# Run tests in continuous mode (watch for changes)
./gradlew test --continuous
```

## 2. Technology Stack

- **Framework:** Spring Boot 3.4.5
- **Language:** Kotlin 2.1.21
- **JVM:** Java 17
- **Build Tool:** Gradle 9.8.0 (via `./gradlew`)
- **PDF Processing:** Apache PDFBox 2.0.29
- **Testing:** JUnit 5, MockK 1.13.8, Kotest 5.8.0, Spring MockMvc

## 3. Project Structure

This project follows **Clean Architecture** with the following layers:

```
src/main/kotlin/com/anderson/pdfconverter/
├── adapters/                  # External interfaces
│   └── http/                  # REST controllers (PdfController, ProductController)
├── application/               # Application services and use cases
│   └── service/               # Business logic services
│       └── parser/            # PDF statement parsers (ItauParser, MercadoPagoParser, NubankParser)
├── domain/                    # Domain layer (entities, ports)
│   ├── model/                 # Domain models (Transaction, Product)
│   └── ports/in/              # Input port interfaces (CsvFormatter, GetProductByIdQuery)
├── common/                    # Shared utilities
│   └── util/                  # Helper functions (CsvEscapeUtil, MonetaryValueConverter, PdfTextExtractor)
└── PdfConverterApplication.kt # Spring Boot entry point
```

## 4. Code Style Guidelines

### General Principles
- Prefer Kotlin over Java unless explicitly required
- Follow Clean Code and Clean Architecture principles
- Use meaningful, descriptive names for classes, functions, and variables
- Keep functions small and focused on a single responsibility
- Avoid unnecessary complexity and over-engineering

### Naming Conventions
- **Classes:** PascalCase (e.g., `PdfStatementService`, `MercadoPagoParser`)
- **Functions:** camelCase (e.g., `convertPdfToCsv`, `parse`)
- **Variables:** camelCase (e.g., `inputStream`, `transactions`)
- **Constants:** UPPER_SNAKE_CASE (e.g., `FORMULA_TRIGGERS`)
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

### Resource & Error Handling
- Always wrap `PDDocument` and `InputStream` instances in `.use { ... }` blocks to prevent resource leaks
- Use `try-catch` for recoverable errors and return appropriate HTTP status codes without leaking internal exception messages
- Log errors with SLF4J (`LoggerFactory`) with appropriate context
- Never swallow exceptions silently

```kotlin
// Good resource handling example
val text = PDDocument.load(inputStream).use { document ->
    PDFTextStripper().getText(document)
}
```

## 5. Testing Guidelines

### Test Framework
- Use **JUnit 5** as the testing framework
- Use **MockK** for mocking
- Use **Spring MockMvc** (`MockMvcBuilders.standaloneSetup`) for controller tests
- Use **Kotest** for property-based testing when appropriate

### Test Structure
Follow **Given-When-Then** (BDD) structure:

```kotlin
@Test
fun `escape should quote values containing commas`() {
    // Given
    val input = "Cafe, Padaria"

    // When
    val escaped = CsvEscapeUtil.escape(input)

    // Then
    assertEquals("\"Cafe, Padaria\"", escaped)
}
```

### Test Naming
- Use descriptive test names that explain the scenario
- Format: `should [expected behavior] when [condition]`
- Example: `convertPdf should return 400 when uploaded file is empty`

### Test Location
- Unit and controller tests: `src/test/kotlin/`
- Match package structure with main source
- Test class name: `<ClassName>Test` or `<ClassName>Tests`

## 6. Git Conventions

### Commit Messages
- Use clear, concise commit messages
- Start with a verb (Add, Fix, Update, Remove)
- Keep the first line under 72 characters
- Add details in the body if needed

### Branch Naming
- Use descriptive branch names
- Examples: `feature/add-new-parser`, `fix/audit-issues`

## 7. Adding New Features

### Adding a New Bank Parser
1. Create a new class implementing `PdfStatementParser` interface
2. Implement `canParse(text: String): Boolean` with specific bank markers
3. Implement `parse(inputStream: InputStream): List<Transaction>` using `.use { ... }` on `PDDocument`
4. Register as a Spring `@Component`
5. Add detection logic in `ParserDetectorService`
6. Add unit tests covering `canParse` and `parse`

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

## 8. Configuration

### Application Configuration
- Use `src/main/resources/application.yaml` for default configuration
- Use environment-specific profiles (e.g., `application-dev.yaml`) as needed

### Application Ports
- Default HTTP port: `8080`

## 9. Important Files

- `build.gradle.kts` - Build configuration and dependencies
- `src/main/resources/application.yaml` - Application configuration
- `doc/improvements.md` - Session improvement notes
- `README.md` - Project overview and API documentation
