# EShop Backend - Testing Guide

## Overview
This guide covers the testing strategy and practices for the EShop backend API.

## Testing Pyramid

```
Unit Tests (Bottom Layer)
├── Service Layer Tests
├── Repository Layer Tests
└── Utility Class Tests

Integration Tests (Middle Layer)
├── Controller Integration Tests
├── Database Integration Tests
└── External API Tests

End-to-End Tests (Top Layer)
├── API Endpoint Tests
└── User Journey Tests
```

## Running Tests

### All Tests
```bash
./gradlew test
```

### Specific Test Class
```bash
./gradlew test --tests "*UserServiceTest*"
```

### With Coverage Report
```bash
./gradlew test jacocoTestReport
```

## Test Categories

### Unit Tests
- Test individual methods and functions
- Mock external dependencies
- Focus on business logic

### Integration Tests
- Test component interactions
- Use test database
- Verify data flow between layers

### API Tests
- Test REST endpoints
- Verify HTTP status codes
- Validate request/response formats

## Test Structure

```
src/test/kotlin/com/example/eshop/
├── unit/
│   ├── service/
│   ├── repository/
│   └── util/
├── integration/
│   ├── controller/
│   └── repository/
└── e2e/
    └── api/
```

## Best Practices

### Naming Conventions
- Test classes: `*Test.kt`
- Test methods: `should*When*`

### Test Data
- Use test fixtures for consistent data
- Avoid hard-coded values
- Clean up after tests

### Assertions
- Use descriptive assertion messages
- Test both positive and negative scenarios
- Verify edge cases

## Mocking Strategy

### Service Layer
```kotlin
@MockK
lateinit var userRepository: UserRepository

@InjectMocks
lateinit var userService: UserService
```

### External APIs
```kotlin
@MockBean
lateinit var externalApiClient: ExternalApiClient
```

## Database Testing

### Test Database Setup
```kotlin
@SpringBootTest
@ActiveProfiles("test")
class UserServiceTest {
    // Tests run against H2 in-memory database
}
```

### Data Cleanup
```kotlin
@AfterEach
fun cleanup() {
    // Clean test data
}
```

## Performance Testing

### Load Testing
```bash
# Use tools like JMeter or k6
# Test concurrent users
# Monitor response times
```

### Memory Testing
```kotlin
@Test
fun `should handle large datasets efficiently`() {
    // Test with 1000+ records
}
```

## CI/CD Integration

### GitHub Actions
```yaml
- name: Run Tests
  run: ./gradlew test
- name: Generate Coverage
  run: ./gradlew jacocoTestReport
```

### Quality Gates
- Minimum 80% code coverage
- All tests must pass
- No critical security vulnerabilities

## Debugging Tests

### Enable Debug Logging
```kotlin
@Test
fun debugTest() {
    // Add logging
    logger.info("Debugging test execution")
}
```

### Test Reports
- View HTML reports in `build/reports/tests/`
- Coverage reports in `build/reports/jacoco/`

## Common Issues

### Flaky Tests
- Avoid timing dependencies
- Use proper synchronization
- Mock external services

### Database State
- Ensure test isolation
- Use transactions for rollbacks
- Clean up test data

### Mock Setup
- Verify mock interactions
- Use appropriate matchers
- Avoid over-mocking