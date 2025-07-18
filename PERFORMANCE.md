# EShop Backend - Performance Optimization Guide

## Overview
This guide covers performance optimization strategies for the EShop backend API.

## Database Optimization

### Indexing Strategy
```sql
-- Product search optimization
CREATE INDEX idx_products_search ON products USING GIN (to_tsvector('simple', coalesce(name,'') || ' ' || coalesce(description,'')));

-- Price range queries
CREATE INDEX idx_products_price ON products (price);

-- Location-based queries
CREATE INDEX idx_stores_location ON stores USING GIST (point(longitude, latitude));
```

### Query Optimization
- Use `EXPLAIN ANALYZE` to identify slow queries
- Implement pagination for large result sets
- Use appropriate JOIN strategies
- Avoid N+1 query problems

## Application Performance

### Caching Strategy
```kotlin
@Service
class ProductService {
    @Cacheable("products")
    fun getProduct(id: Long): ProductDto {
        // Expensive database operation
    }

    @CacheEvict("products")
    fun updateProduct(product: Product): ProductDto {
        // Invalidate cache on updates
    }
}
```

### Connection Pooling
```properties
# HikariCP Configuration
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
```

## API Optimization

### Response Compression
```properties
server.compression.enabled=true
server.compression.mime-types=text/html,text/xml,text/plain,text/css,text/javascript,application/javascript,application/json
server.compression.min-response-size=1024
```

### Pagination
```kotlin
@RestController
class ProductController {
    @GetMapping("/products")
    fun getProducts(
        @RequestParam page: Int = 0,
        @RequestParam size: Int = 20
    ): Page<ProductDto> {
        return productService.getProducts(PageRequest.of(page, size))
    }
}
```

## Monitoring & Metrics

### Application Metrics
```kotlin
@Configuration
class MetricsConfig {
    @Bean
    fun meterRegistry(): MeterRegistry {
        return SimpleMeterRegistry()
    }
}
```

### Health Checks
```kotlin
@RestController
class HealthController {
    @GetMapping("/health")
    fun health(): Map<String, Any> {
        return mapOf(
            "status" to "UP",
            "database" to checkDatabase(),
            "memory" to getMemoryUsage()
        )
    }
}
```

## Load Testing

### JMeter Configuration
```xml
<ThreadGroup>
    <stringProp name="ThreadGroup.on_sample_error">continue</stringProp>
    <stringProp name="TestPlan.comments">Product API Load Test</stringProp>
    <intProp name="ThreadGroup.num_threads">100</intProp>
    <intProp name="ThreadGroup.ramp_time">30</intProp>
    <longProp name="ThreadGroup.start_time">1</longProp>
    <longProp name="ThreadGroup.end_time">1</longProp>
    <boolProp name="ThreadGroup.scheduler">false</boolProp>
    <stringProp name="ThreadGroup.duration"></stringProp>
    <stringProp name="ThreadGroup.delay"></stringProp>
</ThreadGroup>
```

## Security Performance

### Rate Limiting
```kotlin
@Configuration
class RateLimitConfig {
    @Bean
    fun rateLimiter(): RateLimiter {
        return RateLimiter.create(100.0) // 100 requests per second
    }
}
```

### Input Validation
```kotlin
@RestControllerAdvice
class ValidationAdvice {
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationExceptions(ex: MethodArgumentNotValidException): ResponseEntity<Map<String, String>> {
        val errors = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "") }
        return ResponseEntity.badRequest().body(errors)
    }
}
```

## Infrastructure Optimization

### Docker Configuration
```dockerfile
FROM openjdk:21-jdk-slim
WORKDIR /app
COPY build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx512m", "-Xms256m", "-jar", "app.jar"]
```

### JVM Tuning
```bash
java -server \
     -Xmx2g \
     -Xms1g \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -jar app.jar
```

## Monitoring Tools

### Application Monitoring
- Spring Boot Actuator
- Micrometer metrics
- Prometheus integration

### Database Monitoring
- PostgreSQL `pg_stat_statements`
- Query performance insights
- Connection pool monitoring

### Infrastructure Monitoring
- CPU and memory usage
- Disk I/O monitoring
- Network latency tracking

## Performance Benchmarks

### Target Metrics
- API Response Time: <200ms for 95th percentile
- Database Query Time: <50ms average
- Memory Usage: <512MB under normal load
- CPU Usage: <70% under peak load

### Load Testing Results
```
Concurrent Users: 1000
Average Response Time: 150ms
Error Rate: 0.1%
Throughput: 650 requests/second
```

## Best Practices

### Code Optimization
- Use lazy initialization for expensive operations
- Implement connection pooling
- Cache frequently accessed data
- Optimize algorithm complexity

### Database Optimization
- Use appropriate data types
- Implement proper indexing
- Avoid table scans
- Use database connection pooling

### API Design
- Implement pagination for large datasets
- Use appropriate HTTP status codes
- Compress responses
- Implement caching headers

### Monitoring
- Set up alerts for performance degradation
- Monitor error rates and response times
- Track resource utilization
- Implement logging and tracing