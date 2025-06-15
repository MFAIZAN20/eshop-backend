# Contributing to EShop Backend

Thank you for your interest in contributing to the EShop backend API! We welcome contributions from the community.

## 🚀 Getting Started

1. **Fork the repository** on GitHub
2. **Clone your fork** locally
   ```bash
   git clone https://github.com/your-username/eshop-backend.git
   cd eshop-backend
   ```
3. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

## 📝 Development Guidelines

### Code Style
- Follow Kotlin coding conventions
- Use meaningful variable and function names
- Add comments for complex business logic
- Keep functions small and focused

### Commit Messages
- Use clear, descriptive commit messages
- Start with an emoji and brief description
- Example: `🔧 Fix user authentication bug`

### Testing
- Write unit tests for new features
- Ensure all tests pass before submitting PR
- Test API endpoints manually

## 🛠️ Setting Up Development Environment

1. **Prerequisites**
   - Java 21+
   - PostgreSQL 12+
   - Gradle 8.x

2. **Database Setup**
   ```sql
   CREATE DATABASE eshop;
   ```

3. **Environment Configuration**
   - Copy `application.properties`
   - Update database credentials
   - Configure JWT secret

4. **Run the Application**
   ```bash
   ./gradlew bootRun
   ```

## 📋 Pull Request Process

1. **Update the README.md** if needed
2. **Ensure tests pass** locally
3. **Commit your changes**
   ```bash
   git commit -m "✨ Add your feature description"
   ```
4. **Push to your branch**
   ```bash
   git push origin feature/your-feature-name
   ```
5. **Create a Pull Request** on GitHub

## 🔍 Code Review Process

- All PRs require review before merging
- Address review comments promptly
- Maintain code quality standards
- Ensure backward compatibility

## 🐛 Reporting Issues

- Use GitHub Issues for bug reports
- Provide detailed steps to reproduce
- Include error messages and stack traces
- Suggest potential solutions if possible

## 📚 API Documentation

- Keep API documentation up to date
- Document new endpoints thoroughly
- Include request/response examples

## 🎯 Feature Requests

- Open GitHub Issues for feature requests
- Provide detailed use cases
- Discuss implementation approaches

## 📄 License

By contributing, you agree that your contributions will be licensed under the MIT License.

Thank you for contributing to EShop! 🎉