# EShop Backend - Deployment Guide

## Overview
This guide covers deploying the EShop backend to production environments.

## Prerequisites

### System Requirements
- Ubuntu 20.04+ / CentOS 7+
- Java 21+ installed
- PostgreSQL 12+ installed
- Nginx (for reverse proxy)
- SSL certificate (Let's Encrypt recommended)

### Network Requirements
- Port 80/443 open for HTTP/HTTPS
- Port 5432 for PostgreSQL (internal only)
- Port 8080 for application (internal only)

## Environment Setup

### 1. Server Preparation
```bash
# Update system
sudo apt update && sudo apt upgrade -y

# Install Java
sudo apt install openjdk-21-jdk -y

# Install PostgreSQL
sudo apt install postgresql postgresql-contrib -y
```

### 2. Database Setup
```bash
# Switch to postgres user
sudo -u postgres psql

# Create database and user
CREATE DATABASE eshop;
CREATE USER eshop_user WITH ENCRYPTED PASSWORD 'your_secure_password';
GRANT ALL PRIVILEGES ON DATABASE eshop TO eshop_user;
\q
```

### 3. Application Configuration
```bash
# Create application directory
sudo mkdir -p /opt/eshop
sudo chown -R $USER:$USER /opt/eshop

# Copy application files
cp eshop/build/libs/*.jar /opt/eshop/
cp application-production.properties /opt/eshop/
```

## Production Configuration

### application-production.properties
```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/api

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/eshop
spring.datasource.username=eshop_user
spring.datasource.password=your_secure_password
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false

# JWT Configuration
app.jwt.secret=your-256-bit-secret-key-here
app.jwt.expiration-ms=3600000

# Logging
logging.level.root=INFO
logging.level.com.example.eshop=DEBUG
logging.file.name=/opt/eshop/logs/eshop.log

# Security
server.ssl.enabled=true
server.ssl.key-store=/opt/eshop/ssl/keystore.p12
server.ssl.key-store-password=your-keystore-password
server.ssl.keyStoreType=PKCS12
```

## Systemd Service

### Create Service File
```bash
sudo nano /etc/systemd/system/eshop.service
```

### Service Configuration
```ini
[Unit]
Description=EShop Backend API
After=network.target postgresql.service

[Service]
Type=simple
User=eshop
Group=eshop
WorkingDirectory=/opt/eshop
ExecStart=/usr/bin/java -Xmx2g -Xms1g -jar eshop.jar --spring.profiles.active=production
Restart=always
RestartSec=10

# Security settings
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=strict
ReadWritePaths=/opt/eshop

# Environment variables
Environment=JAVA_OPTS=-Xmx2g -Xms1g
Environment=SPRING_PROFILES_ACTIVE=production

[Install]
WantedBy=multi-user.target
```

### Service Management
```bash
# Reload systemd
sudo systemctl daemon-reload

# Enable service
sudo systemctl enable eshop

# Start service
sudo systemctl start eshop

# Check status
sudo systemctl status eshop

# View logs
sudo journalctl -u eshop -f
```

## Nginx Configuration

### Install Nginx
```bash
sudo apt install nginx -y
```

### SSL Certificate (Let's Encrypt)
```bash
# Install Certbot
sudo apt install certbot python3-certbot-nginx -y

# Get SSL certificate
sudo certbot --nginx -d yourdomain.com
```

### Nginx Configuration
```nginx
server {
    listen 80;
    server_name yourdomain.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name yourdomain.com;

    # SSL configuration
    ssl_certificate /etc/letsencrypt/live/yourdomain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/yourdomain.com/privkey.pem;

    # Security headers
    add_header X-Frame-Options DENY;
    add_header X-Content-Type-Options nosniff;
    add_header X-XSS-Protection "1; mode=block";
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains";

    # API proxy
    location /api/ {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # Timeout settings
        proxy_connect_timeout 30s;
        proxy_send_timeout 30s;
        proxy_read_timeout 30s;
    }

    # Static files (if serving frontend)
    location / {
        root /var/www/html;
        try_files $uri $uri/ /index.html;
    }
}
```

## Docker Deployment

### Dockerfile
```dockerfile
FROM openjdk:21-jdk-slim

WORKDIR /app

# Copy JAR file
COPY build/libs/eshop-*.jar app.jar

# Create non-root user
RUN groupadd -r eshop && useradd -r -g eshop eshop
RUN chown -R eshop:eshop /app
USER eshop

EXPOSE 8080

ENTRYPOINT ["java", \
    "-Xmx512m", \
    "-Xms256m", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "app.jar"]
```

### Docker Compose
```yaml
version: '3.8'

services:
  eshop:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=production
      - SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/eshop
      - SPRING_DATASOURCE_USERNAME=eshop_user
      - SPRING_DATASOURCE_PASSWORD=secure_password
    depends_on:
      - db
    networks:
      - eshop-network

  db:
    image: postgres:15
    environment:
      - POSTGRES_DB=eshop
      - POSTGRES_USER=eshop_user
      - POSTGRES_PASSWORD=secure_password
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./schema.sql:/docker-entrypoint-initdb.d/01-schema.sql
      - ./data.sql:/docker-entrypoint-initdb.d/02-data.sql
    networks:
      - eshop-network

volumes:
  postgres_data:

networks:
  eshop-network:
    driver: bridge
```

## Monitoring & Logging

### Log Rotation
```bash
# Create logrotate configuration
sudo nano /etc/logrotate.d/eshop

# Add configuration
/opt/eshop/logs/*.log {
    daily
    missingok
    rotate 52
    compress
    delaycompress
    notifempty
    create 644 eshop eshop
    postrotate
        systemctl reload eshop
    endscript
}
```

### Health Checks
```bash
# Application health check
curl -f http://localhost:8080/api/actuator/health

# Database connectivity
curl -f http://localhost:8080/api/actuator/health/db
```

## Backup Strategy

### Database Backup
```bash
# Create backup script
sudo nano /opt/eshop/backup.sh

# Add backup commands
#!/bin/bash
BACKUP_DIR="/opt/eshop/backups"
DATE=$(date +%Y%m%d_%H%M%S)

# Create backup directory
mkdir -p $BACKUP_DIR

# Database backup
pg_dump -U eshop_user -h localhost eshop > $BACKUP_DIR/eshop_$DATE.sql

# Compress backup
gzip $BACKUP_DIR/eshop_$DATE.sql

# Keep only last 7 days
find $BACKUP_DIR -name "*.gz" -mtime +7 -delete
```

### Automated Backups
```bash
# Add to crontab
sudo crontab -e

# Add line for daily backup at 2 AM
0 2 * * * /opt/eshop/backup.sh
```

## Security Hardening

### Firewall Configuration
```bash
# UFW configuration
sudo ufw allow ssh
sudo ufw allow 'Nginx Full'
sudo ufw --force enable
```

### SSL/TLS Configuration
```nginx
# Strong SSL configuration
ssl_protocols TLSv1.2 TLSv1.3;
ssl_ciphers ECDHE-RSA-AES256-GCM-SHA512:DHE-RSA-AES256-GCM-SHA512:ECDHE-RSA-AES256-GCM-SHA384;
ssl_prefer_server_ciphers off;
```

### Security Updates
```bash
# Automated security updates
sudo apt install unattended-upgrades -y
sudo dpkg-reconfigure unattended-upgrades
```

## Scaling Considerations

### Horizontal Scaling
- Use load balancer (Nginx, HAProxy)
- Session management (Redis, database)
- Database read replicas

### Vertical Scaling
- Monitor resource usage
- Adjust JVM heap size
- Database connection pool tuning

## Troubleshooting

### Common Issues

#### Application Won't Start
```bash
# Check logs
sudo journalctl -u eshop -n 50

# Check Java process
ps aux | grep java

# Check port availability
netstat -tlnp | grep 8080
```

#### Database Connection Issues
```bash
# Test database connection
sudo -u postgres psql -d eshop -c "SELECT 1;"

# Check PostgreSQL logs
sudo tail -f /var/log/postgresql/postgresql-*.log
```

#### High Memory Usage
```bash
# Monitor JVM memory
jstat -gcutil <pid> 1000

# Adjust JVM settings
JAVA_OPTS="-Xmx1g -Xms512m -XX:+UseG1GC"
```

## Maintenance

### Update Procedure
```bash
# Stop service
sudo systemctl stop eshop

# Backup database
/opt/eshop/backup.sh

# Deploy new version
cp new-version.jar /opt/eshop/eshop.jar

# Start service
sudo systemctl start eshop

# Monitor logs
sudo journalctl -u eshop -f
```

### Monitoring Commands
```bash
# System resources
htop
df -h
free -h

# Application metrics
curl http://localhost:8080/api/actuator/metrics

# Database status
sudo -u postgres psql -d eshop -c "SELECT * FROM pg_stat_activity;"
```