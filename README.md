# Translation Management Service

A high-performance, scalable Translation Management Service built with Spring Boot for managing translations across multiple locales with tag-based organization.

## Features

- **Multi-locale Support**: Store and manage translations for multiple locales (en, fr, es, and more)
- **Tag-based Organization**: Tag translations for context (web, mobile, desktop)
- **CRUD Operations**: Create, update, view, and delete translations
- **Advanced Search**: Search translations by tags, keys, or content
- **JSON Export**: Export translations in JSON format optimized for frontend applications
- **Token-based Authentication**: Secure API with JWT authentication
- **High Performance**: Optimized for <200ms response times and <500ms for large dataset exports
- **Scalability**: Tested with 100k+ records
- **Docker Support**: Containerized deployment with Docker Compose
- **OpenAPI Documentation**: Interactive API documentation with Swagger UI

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA** (Hibernate)
- **Spring Security** (JWT)
- **H2 Database** (Development)
- **PostgreSQL** (Production)
- **Maven**
- **Docker & Docker Compose**
- **OpenAPI/Swagger**

## Design Principles

### SOLID Principles

1. **Single Responsibility**: Each service class has a single, well-defined responsibility
   - `TranslationService`: Manages translation business logic
   - `LocaleService`: Manages locale operations
   - `AuthService`: Handles authentication

2. **Open/Closed**: Services are open for extension through interfaces, closed for modification

3. **Liskov Substitution**: Service implementations can be substituted without breaking functionality

4. **Interface Segregation**: Focused interfaces (`TranslationService`, `LocaleService`, `AuthService`)

5. **Dependency Inversion**: High-level modules depend on abstractions (interfaces), not concrete implementations

### Database Design

- **Optimized Schema**: Indexed columns for fast queries
  - Composite index on `(translation_key, locale_code)`
  - Index on `locale_code`
  - Index on `updated_at` for efficient exports
  - Index on tag relationships

- **Normalized Structure**: Separate tables for translations, locales, and tags with proper relationships

- **Batch Operations**: Optimized batch inserts/updates for bulk operations

### Performance Optimizations

1. **Caching**: Caffeine cache for frequently accessed translations
2. **Lazy Loading**: JPA lazy loading for relationships
3. **Batch Processing**: Batch inserts for bulk data operations
4. **Optimized Queries**: Custom JPQL queries with proper joins
5. **Pagination**: All list endpoints support pagination
6. **Connection Pooling**: HikariCP for efficient database connections

## Setup Instructions

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose (optional, for containerized deployment)

### Local Development Setup

1. **Clone the repository**
   ```bash
   cd E:\translation-management-service
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   The application will start on `http://localhost:8080`

4. **Access Swagger UI**
   ```
   http://localhost:8080/swagger-ui.html
   ```

5. **Access H2 Console** (Development)
   ```
   http://localhost:8080/h2-console
   JDBC URL: jdbc:h2:mem:translationdb
   Username: sa
   Password: (empty)
   ```

### Docker Setup

1. **Build and run with Docker Compose**
   ```bash
   docker-compose up -d
   ```

   This will:
   - Start PostgreSQL database
   - Build and start the Spring Boot application
   - Expose the application on port 8080

2. **View logs**
   ```bash
   docker-compose logs -f app
   ```

3. **Stop services**
   ```bash
   docker-compose down
   ```

### Populate Database with Test Data

To populate the database with 100,000+ records for performance testing:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=populate
```

Or if running the JAR directly:
```bash
java -jar target/translation-management-service-1.0.0.jar populate
```

**Note**: This will create 100,000 translation records. The process may take a few minutes.

## API Endpoints

### Authentication

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer"
}
```

### Translations

All translation endpoints require authentication. Include the token in the Authorization header:
```
Authorization: Bearer <token>
```

#### Create Translation
```http
POST /api/translations
Content-Type: application/json

{
  "key": "button.save",
  "content": "Save",
  "localeCode": "en",
  "tags": ["web", "mobile"]
}
```

#### Update Translation
```http
PUT /api/translations/{id}
Content-Type: application/json

{
  "key": "button.save",
  "content": "Save Updated",
  "localeCode": "en",
  "tags": ["web"]
}
```

#### Get Translation
```http
GET /api/translations/{id}
```

#### Search Translations
```http
GET /api/translations?search=save&tags=web,mobile&page=0&size=20
```

Parameters:
- `search`: Search term for key or content (optional)
- `tags`: Comma-separated list of tags (optional)
- `page`: Page number (default: 0)
- `size`: Page size (default: 20)

#### Delete Translation
```http
DELETE /api/translations/{id}
```

#### Export Translations by Locale
```http
GET /api/translations/export/{localeCode}
```

Returns JSON object with key-value pairs:
```json
{
  "button.save": "Save",
  "button.cancel": "Cancel",
  "label.name": "Name"
}
```

#### Export All Translations
```http
GET /api/translations/export
```

Returns array of translation exports for all locales:
```json
[
  {
    "locale": "en",
    "translations": {
      "button.save": "Save",
      "button.cancel": "Cancel"
    },
    "timestamp": 1699123456789
  },
  {
    "locale": "fr",
    "translations": {
      "button.save": "Enregistrer",
      "button.cancel": "Annuler"
    },
    "timestamp": 1699123456789
  }
]
```

### Locales

#### Create Locale
```http
POST /api/locales?code=de&name=German
```

#### Get All Locales
```http
GET /api/locales
```

#### Get Locale by Code
```http
GET /api/locales/{code}
```

## Default Credentials

- **Username**: `admin`
- **Password**: `admin123`

**Note**: Change these credentials in production!

## Testing

### Run All Tests
```bash
mvn test
```

### Run Tests with Coverage Report
```bash
mvn clean test jacoco:report
```

Coverage report will be generated at: `target/site/jacoco/index.html`

### Test Coverage

The project includes:
- **Unit Tests**: Service layer, utilities
- **Integration Tests**: Full API endpoints with database
- **Performance Tests**: Response time validation for <200ms and <500ms requirements

## Performance Benchmarks

- **Search Endpoint**: < 200ms for 1000+ records
- **Export Endpoint**: < 500ms for 10,000+ translations
- **Create/Update**: < 200ms per operation
- **Concurrent Operations**: Supports 10+ concurrent threads

## Configuration

### Application Properties

Key configuration in `application.yml`:

```yaml
spring:
  cache:
    type: caffeine
    caffeine:
      spec: maximumSize=10000,expireAfterWrite=5m

jwt:
  secret: your-256-bit-secret-key
  expiration: 86400000  # 24 hours
```

### Environment Variables

For production, set these environment variables:

- `JWT_SECRET`: JWT secret key (minimum 32 characters)
- `DB_HOST`: Database host
- `DB_PORT`: Database port
- `DB_NAME`: Database name
- `DB_USER`: Database username
- `DB_PASSWORD`: Database password

## Project Structure

```
src/
├── main/
│   ├── java/com/digitaltolk/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # JPA entities
│   │   ├── exception/      # Exception handlers
│   │   ├── repository/     # JPA repositories
│   │   ├── security/       # Security configuration
│   │   ├── service/        # Business logic (interfaces)
│   │   │   └── impl/       # Service implementations
│   │   ├── util/           # Utility classes
│   │   └── command/        # Command line runners
│   └── resources/
│       ├── application.yml
│       └── application-prod.yml
└── test/
    └── java/com/digitaltolk/
        ├── controller/      # Controller tests
        ├── integration/     # Integration tests
        ├── performance/     # Performance tests
        ├── service/         # Service tests
        └── util/            # Utility tests
```

## Database Schema

### Translations Table
- `id`: Primary key
- `translation_key`: Translation key (indexed)
- `content`: Translation content
- `locale_code`: Foreign key to locales (indexed)
- `created_at`: Creation timestamp
- `updated_at`: Last update timestamp (indexed)
- `version`: Optimistic locking version

### Locales Table
- `code`: Primary key (e.g., "en", "fr", "es")
- `name`: Locale name (e.g., "English", "French")

### Tags Table
- `id`: Primary key
- `name`: Tag name (unique, indexed)

### Translation_Tags Table (Join Table)
- `translation_id`: Foreign key to translations
- `tag_id`: Foreign key to tags
- Composite index on both columns

## Security

- JWT-based authentication
- Password encryption with BCrypt
- Stateless session management
- Role-based access control (ready for extension)

## Future Enhancements

- CDN integration for static translation files
- Translation versioning
- Translation approval workflow
- Bulk import/export (CSV, Excel)
- Translation memory
- Machine translation integration
- Real-time collaboration

## License

This project is created for DigitalTolk code test evaluation.

## Contact

For questions or issues, please contact the development team.

