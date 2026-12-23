# PDF Converter API

A Spring Boot REST API service that converts Brazilian bank PDF statements into UTF-8 CSV format with automatic bank parser detection and CSV formula-injection protection.

## Architecture Overview

```mermaid
graph TB
    Client[Client Application] --> Controller[PdfController]
    Controller --> Service[PdfStatementService]
    Service --> Detector[ParserDetectorService]
    Detector --> Extractor[PdfTextExtractor]
    Detector --> Parser1[NubankParser]
    Detector --> Parser2[MercadoPagoParser]
    Detector --> Parser3[ItauParser]
    Service --> Formatter[TransactionCsvFormatter]
    Formatter --> Escape[CsvEscapeUtil]
    Formatter --> CSV[UTF-8 CSV Output]
```

## Quick Start

### Prerequisites
- Java 17+
- Gradle 9.8.0+ (included via `./gradlew`)

### Running the Application
```bash
# Run the application
./gradlew bootRun

# The API will be available at http://localhost:8080
```

## API Endpoints

### Convert PDF to CSV
```http
POST /api/pdf/convert
Content-Type: multipart/form-data

file: [PDF file]
```

**Success Response:**
```http
200 OK
Content-Type: text/csv;charset=UTF-8
Content-Disposition: attachment; filename=extrato.csv

Data,Descrição,Valor (R$)
09/07/2025,Transferência Pix enviada,-0.01
21/07/2025,Pagamento,0.46
```

**Error Responses:**
- `400 Bad Request`: Empty uploaded file, unsupported bank statement format, or corrupted/invalid PDF.
- `500 Internal Server Error`: Generic error message (`Erro interno ao processar o PDF`) without exposing internal details.

## Supported Banks

| Bank            | Detection Markers                                      | Format Support |
|-----------------|--------------------------------------------------------|----------------|
| **Nubank**      | `"Movimentações"` + `"nubank.com.br"`                  | Full           |
| **MercadoPago** | `"DETALHE DOS MOVIMENTOS"`                             | Full           |
| **Itaú**        | `"EXTRATO DE CONTA"` (non-MercadoPago) or `"Itaú"`     | Full           |

## Parser Detection Flow

```mermaid
flowchart TD
    Start([PDF Upload]) --> Empty{File Empty?}
    Empty -->|Yes| BadRequest[400 Bad Request]
    Empty -->|No| Extract[Extract Full Text]
    Extract --> Nubank{Nubank markers?}
    Nubank -->|Yes| NubankParser[NubankParser]
    Nubank -->|No| MercadoPago{MercadoPago markers?}
    MercadoPago -->|Yes| MercadoPagoParser[MercadoPagoParser]
    MercadoPago -->|No| Itau{Itaú markers?}
    Itau -->|Yes| ItauParser[ItauParser]
    Itau -->|No| Fallback[Try All Parsers]
    Fallback --> Found{Parser Found?}
    Found -->|Yes| Parse[Parse Transactions]
    Found -->|No| BadRequest
    NubankParser --> Parse
    MercadoPagoParser --> Parse
    ItauParser --> Parse
    Parse --> CSV[Format & Escape CSV]
    CSV --> End([200 OK text/csv UTF-8])
```

## Technology Stack

- **Framework:** Spring Boot 3.4.5
- **Language:** Kotlin 2.1.21
- **JVM:** Java 17
- **Build Tool:** Gradle 9.8.0 (wrapper)
- **PDF Processing:** Apache PDFBox 2.0.29
- **Testing:** JUnit 5, MockK 1.13.8, Kotest 5.8.0, Spring MockMvc

## Testing

```bash
# Run all tests
./gradlew test

# Run specific test classes
./gradlew test --tests "com.anderson.pdfconverter.ParserUnitTests"
./gradlew test --tests "com.anderson.pdfconverter.NubankParserTest"
./gradlew test --tests "com.anderson.pdfconverter.CsvEscapeUtilTest"
./gradlew test --tests "com.anderson.pdfconverter.adapters.http.PdfControllerTest"
```

## Domain Model

- `Transaction(date: String, description: String, amount: String, balance: String? = null)`
- `TransactionCsvFormatter` formats transactions into `Data,Descrição,Valor (R$)` and escapes descriptions via `CsvEscapeUtil` (quoting `,`, `"`, `\n`, `\r`, and neutralizing leading formula triggers `=`, `+`, `-`, `@`, `\t`, `\r`).

## Development

### Adding a New Bank Parser

1. Implement `PdfStatementParser` and annotate with `@Component`:
```kotlin
@Component
class NewBankParser : PdfStatementParser {
    override fun canParse(text: String): Boolean {
        return text.contains("BANK_IDENTIFIER", ignoreCase = true)
    }

    override fun parse(inputStream: InputStream): List<Transaction> {
        // Use PDDocument.load(inputStream).use { ... }
    }
}
```
2. Register detection heuristics in `ParserDetectorService.kt`.
3. Add unit tests under `src/test/kotlin/com/anderson/pdfconverter/`.

### Build Commands

```bash
# Clean and build
./gradlew clean build

# Generate executable JAR
./gradlew bootJar

# Check dependencies
./gradlew dependencies
```

## Example Usage

```bash
curl -X POST http://localhost:8080/api/pdf/convert \
  -F "file=@extrato.pdf" \
  --output extrato.csv
```

## License

This project is licensed under the MIT License.
