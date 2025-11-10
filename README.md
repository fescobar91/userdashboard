# User Dashboard - Full Stack Application

A comprehensive full-stack application built with **Angular 19** (frontend) and **Spring Boot 3.5.7** (backend), featuring user management, JWT authentication, admin audit logs, and Kafka event streaming.

## **Architecture Overview**

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Angular 19    │    │  Spring Boot    │    │   PostgreSQL    │
│   Frontend      │◄──►│   Backend       │◄──►│   Database      │
│  (Port 4200)    │    │  (Port 8080)    │    │  (Port 5432)    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                              │
                              ▼
                       ┌─────────────────┐
                       │  Apache Kafka   │
                       │  Event Stream   │
                       │  (Port 9092)    │
                       └─────────────────┘
```

## **Features**

### **Authentication & Authorization**
- JWT-based authentication
- Role-based access control (USER, ADMIN)
- Secure route protection
- Admin-only sections

### **User Management**
- User registration and login
- Profile management
- Admin user CRUD operations
- Password encryption with BCrypt

### **Audit System**
- Kafka event streaming for all user operations
- Real-time audit log collection
- Admin-only audit log viewer
- Event details with JSON payload inspection

### **Technical Features**
- Reactive programming with RxJS
- RESTful API design
- Docker containerization
- CORS configuration
- Swagger API documentation
- Responsive UI design

## 🛠️ **Technology Stack**

### **Frontend**
- **Angular 19.2.15** - Modern web framework
- **TypeScript** - Type-safe development
- **RxJS** - Reactive programming
- **Angular Router** - Client-side routing
- **HTTP Client** - API communication

### **Backend**
- **Spring Boot 3.5.7** - Java framework
- **Spring Security** - Authentication & authorization
- **Spring Data JPA** - Database operations
- **PostgreSQL** - Primary database
- **Apache Kafka** - Event streaming
- **JWT** - Token-based authentication
- **Swagger/OpenAPI** - API documentation

### **Infrastructure**
- **Docker & Docker Compose** - Containerization
- **Zookeeper** - Kafka coordination
- **Maven** - Build automation

## **Prerequisites**

Before running this application, ensure you have:

- **Node.js** (v18 or higher)
- **npm** (v9 or higher)
- **Java 17** or higher
- **Maven 3.6+**
- **Docker** and **Docker Compose**
- **Git**

## **Quick Start**

### **1. Clone the Repository**
```bash
git clone <repository-url>
cd userdashboard
```

### **2. Start Backend Services (Docker)**
```bash
cd backend
docker-compose up -d
```

This will start:
- PostgreSQL database (port 5432)
- Zookeeper (port 2181)
- Kafka (port 9092)
- Spring Boot API (port 8080)

### **3. Start Frontend Development Server**
```bash
cd frontend
npm install
npm start
```

The frontend will be available at: **http://localhost:4200**

### **4. Verify Services**
Check that all services are running:
```bash
cd backend
docker-compose ps
```

## **Default Users**

The application comes with pre-configured users:

### **Administrator**
- **Email:** `admin@example.com`
- **Password:** `admin123`
- **Role:** ADMIN
- **Access:** Full system access + audit logs

### **Regular User**
- Create new users through registration
- **Role:** USER
- **Access:** Personal profile only

## 🧪 **Testing the Application**

### **1. Authentication Flow**
1. Navigate to **http://localhost:4200**
2. Click "Login"
3. Use admin credentials: `admin@example.com` / `admin123`
4. Verify you see the admin navigation menu

### **2. User Management (Admin Only)**
1. Login as admin
2. Navigate to "Manage Users"
3. **Create User:** Fill the form and create a new user
4. **Edit User:** Click edit icon, modify details, save
5. **Delete User:** Click delete icon to remove user
6. Verify Kafka events are generated for each operation

### **3. Audit Logs (Admin Only)**
1. Login as admin
2. Navigate to "Audit Logs"
3. View real-time events from Kafka
4. Expand JSON payloads to see event details
5. Refresh to see new events

### **4. Regular User Experience**
1. Register a new account
2. Login with new credentials
3. View personal profile
4. Verify limited navigation (no admin sections)

## **Development**

### **Frontend Development**
```bash
cd frontend
npm install
npm start          # Development server
npm run build      # Production build
npm run test       # Run tests
```

### **Backend Development**
```bash
cd backend
mvn clean package -DskipTests    # Build JAR
docker-compose restart backend   # Restart with new code
mvn spring-boot:run              # Run locally (requires local DB)
```

### **Database Access**
Connect to PostgreSQL:
```bash
docker exec -it userdb psql -U userapi_user -d userapi_db
```

### **Kafka Monitoring**
View Kafka topics and messages:
```bash
cd backend
docker-compose exec kafka kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic user-events \
  --from-beginning
```

## **API Documentation**

Once the backend is running, access Swagger documentation at:
**http://localhost:8080/swagger-ui/index.html**

### **Key Endpoints**

#### **Authentication**
- `POST /auth/login` - User login
- `POST /auth/register` - User registration

#### **User Management**
- `GET /api/users/me` - Get current user
- `GET /api/users` - List all users (Admin)
- `POST /api/users` - Create user (Admin)
- `PUT /api/users/{id}` - Update user (Admin)
- `DELETE /api/users/{id}` - Delete user (Admin)

#### **Admin Operations**
- `GET /api/admin/test` - Test admin access
- `GET /api/admin/status` - System status
- `GET /api/admin/audit-logs` - Get audit logs
- `GET /api/admin/audit-logs/recent` - Get recent logs

## **Docker Services**

The application runs the following Docker containers:

| Service | Container | Port | Description |
|---------|-----------|------|-------------|
| PostgreSQL | `userdb` | 5432 | Primary database |
| Zookeeper | `zookeeper` | 2181 | Kafka coordination |
| Kafka | `kafka` | 9092 | Event streaming |
| Backend API | `userapi` | 8080 | Spring Boot application |

## **Troubleshooting**

### **Common Issues**

**1. Port Already in Use**
```bash
# Check what's using the port
netstat -ano | findstr :8080
# Stop conflicting services or change ports
```

**2. Docker Services Not Starting**
```bash
cd backend
docker-compose down
docker-compose up -d --force-recreate
```

**3. Frontend Build Errors**
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

**4. Database Connection Issues**
```bash
# Check PostgreSQL container
docker-compose logs userdb
# Restart database
docker-compose restart userdb
```

### **Logs and Debugging**

**Backend Logs:**
```bash
cd backend
docker-compose logs -f backend
```

**Database Logs:**
```bash
docker-compose logs -f userdb
```

**Kafka Logs:**
```bash
docker-compose logs -f kafka
```

## **Project Structure**

```
userdashboard/
├── backend/                 # Spring Boot API
│   ├── src/main/java/
│   │   └── com/francisco/userapi/
│   │       ├── controller/  # REST endpoints
│   │       ├── service/     # Business logic
│   │       ├── model/       # JPA entities
│   │       ├── repository/  # Data access
│   │       ├── config/      # Configuration
│   │       └── dto/         # Data transfer objects
│   ├── docker-compose.yml  # Infrastructure services
│   └── Dockerfile          # Backend container
│
├── frontend/               # Angular application
│   ├── src/app/
│   │   ├── components/     # UI components
│   │   ├── services/       # HTTP services
│   │   ├── models/         # TypeScript interfaces
│   │   ├── guards/         # Route protection
│   │   └── app.routes.ts   # Route configuration
│   └── package.json
│
└── README.md              # This file
```

## **Contributing**

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## **License**

This project is licensed under the MIT License.

## **Support**

For issues or questions:
1. Check the troubleshooting section
2. Review application logs
3. Create an issue in the repository

---

**Happy coding!**