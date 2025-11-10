# 🛠️ Development Commands Reference

## 📦 Backend (Spring Boot)

### Build and Compilation
```bash
# Compile without running tests
mvn clean package -DskipTests

# Compile and run tests
mvn clean test

# Run specific test only
mvn test -Dtest=UserServiceTest

# Clean project
mvn clean

# View dependency tree
mvn dependency:tree
```

### Execution
```bash
# Run with Maven
mvn spring-boot:run

# Run JAR directly
java -jar target/userapi-0.0.1-SNAPSHOT.jar

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Run in debug mode (port 5005)
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

### Docker
```bash
# Start all services
docker-compose up -d

# View logs from all services
docker-compose logs -f

# View logs from specific service
docker-compose logs -f backend
docker-compose logs -f postgres
docker-compose logs -f kafka

# Stop services
docker-compose stop

# Stop and remove containers
docker-compose down

# Stop and remove containers + volumes
docker-compose down -v

# Recreate containers
docker-compose up -d --force-recreate

# Check services status
docker-compose ps

# Restart specific service
docker-compose restart backend
```

### Database (PostgreSQL)
```bash
# Connect to PostgreSQL from Docker
docker exec -it userdb psql -U postgres -d userdb

# Commands inside psql:
\dt                 # List tables
\d users           # Describe users table
SELECT * FROM users;
\q                 # Exit
```

### Kafka
```bash
# List topics
docker-compose exec kafka kafka-topics.sh --list --bootstrap-server localhost:9092

# Create topic
docker-compose exec kafka kafka-topics.sh --create --topic user-events --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1

# Consume messages from beginning
docker-compose exec kafka kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic user-events --from-beginning

# Produce messages manually
docker-compose exec kafka kafka-console-producer.sh --bootstrap-server localhost:9092 --topic user-events
```

---

## 🎨 Frontend (Angular)

### Installation
```bash
# Install dependencies
npm install

# Install specific dependency
npm install rxjs@latest

# Install dev dependency
npm install --save-dev @types/node
```

### Development
```bash
# Start development server
npm start
# or
ng serve

# Start on different port
ng serve --port 4300

# Start and open browser automatically
ng serve --open

# Watch mode (recompile automatically)
ng build --watch
```

### Build
```bash
# Development build
npm run build
# or
ng build

# Production build
ng build --configuration production

# Build with optimizations
ng build --prod --aot --build-optimizer
```

### Testing
```bash
# Run unit tests
npm test
# or
ng test

# Run tests once
ng test --watch=false

# Run tests with coverage
ng test --code-coverage

# View coverage report
# Open: coverage/index.html
```

### Code Generation
```bash
# Generate component
ng generate component components/my-component
# or
ng g c components/my-component

# Generate service
ng generate service services/my-service
# or
ng g s services/my-service

# Generate guard
ng generate guard guards/my-guard

# Generate interceptor
ng generate interceptor interceptors/my-interceptor

# Generate interface
ng generate interface models/my-model
```

### Linting and Formatting
```bash
# Run linter
ng lint

# Auto-fix linting errors
ng lint --fix
```

### Analysis
```bash
# Analyze bundle size
ng build --stats-json
# Then use: npx webpack-bundle-analyzer dist/frontend/stats.json

# View project information
ng version
```

---

## 🔍 Debugging

### Backend
```bash
# Real-time logs
docker-compose logs -f backend

# View error logs
docker-compose logs backend | grep ERROR

# Connect to container
docker exec -it userapi bash
```

### Frontend
```bash
# View compilation errors
npm run build 2>&1 | grep error

# Clear Angular cache
rm -rf .angular/cache
npm run build
```

---

## 🧪 Testing with curl

### Authentication
```bash
# Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@test.com","password":"admin123"}'

# Register
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Test User","email":"test@example.com","password":"test123"}'
```

### Users (with JWT)
```bash
# Get current user
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# List users (ADMIN)
curl -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Create user (ADMIN)
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"New User","email":"new@example.com","password":"pass123","role":"USER"}'

# Update user (ADMIN)
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Updated Name","email":"updated@example.com","password":"newpass","role":"USER"}'

# Delete user (ADMIN)
curl -X DELETE http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 🚀 Deployment

### Backend
```bash
# Create executable JAR
mvn clean package -DskipTests

# Run JAR on server
java -jar target/userapi-0.0.1-SNAPSHOT.jar

# With environment variables
java -jar \
  -Dspring.datasource.url=jdbc:postgresql://prod-db:5432/userdb \
  -Dspring.datasource.username=prod_user \
  -Dspring.datasource.password=prod_pass \
  target/userapi-0.0.1-SNAPSHOT.jar
```

### Frontend
```bash
# Production build
ng build --configuration production

# Files will be in: dist/frontend/browser/
# Upload these files to your web server (Nginx, Apache, etc.)
```

---

## 📊 Monitoring

### Resource usage
```bash
# Docker stats
docker stats

# View application logs
tail -f backend/logs/application.log

# View JVM memory
docker exec userapi jstat -gc 1
```

### Health Checks
```bash
# Backend health
curl http://localhost:8080/actuator/health

# Database connection
docker exec userdb pg_isready -U postgres
```

---

## 🔧 Troubleshooting

### Clean everything and start fresh
```bash
# Backend
cd backend
docker-compose down -v
mvn clean
rm -rf target/

# Frontend
cd ../frontend
rm -rf node_modules/
rm -rf dist/
rm -rf .angular/
npm install
```

### Port already in use
```bash
# See what's using port 8080
netstat -ano | findstr :8080

# Kill process (Windows)
taskkill /PID <PID> /F

# See what's using port 4200
netstat -ano | findstr :4200
```

### Restart everything
```bash
# Stop Docker services
cd backend
docker-compose down

# Wait and restart
docker-compose up -d

# Restart backend
mvn spring-boot:run

# Restart frontend
cd ../frontend
npm start
```

---

**💡 Tip:** Save these commands in a notes file for quick access during development.
