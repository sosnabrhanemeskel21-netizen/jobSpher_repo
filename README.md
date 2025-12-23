# Jobspher - Complete Full-Stack Job Platform

Jobspher is a production-ready full-stack web application for job posting and application management, built with Spring Boot (Java 17) and React.js.

## 🏗️ Architecture

- **Backend**: Spring Boot 3.4.12 (Java 17) with Maven
- **Frontend**: React 19 (Create React App)
- **Database**: PostgreSQL 15
- **Authentication**: JWT-based with role-based access control (RBAC)
- **File Storage**: Local filesystem (`uploads/` directory) with S3-ready architecture

## 📋 Features

### Roles & Permissions
- **ADMIN**: Verify payments, approve/reject jobs, manage system
- **EMPLOYER**: Create company, upload payment proof, post jobs, manage applications
- **JOB_SEEKER**: Browse jobs, apply with resume, track application status

### Core Flows
1. **Employer Registration → Company Setup → Payment Upload → Admin Verification → Job Posting**
2. **Job Creation → Admin Approval → Public Listing**
3. **Job Application → Employer Review → Status Updates → Notifications**
4. **Notification System**: Real-time notifications for key events

### Key Features
- ✅ JWT-based authentication with role-based access control
- ✅ Manual payment verification workflow
- ✅ Job posting with admin approval
- ✅ Application management with status tracking
- ✅ File uploads (resumes, payment proofs, logos)
- ✅ Search and filtering for jobs
- ✅ In-app notifications
- ✅ Responsive UI (mobile + desktop)
- ✅ RESTful API with OpenAPI/Swagger documentation
- ✅ Docker support for easy deployment

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 18+ and npm
- Docker and Docker Compose (recommended)

### Option 1: Docker Compose (Recommended)

```bash
# Clone the repository
git clone <repository-url>
cd project_sw

# Start all services
docker-compose up -d

# Wait for services to start (about 30 seconds)
# Backend will be available at http://localhost:8080
# Frontend will be available at http://localhost:3000
# PostgreSQL will be available at localhost:5432
```

### Option 2: Local Development

#### Backend Setup

```bash
cd backend/jobSpher

# Ensure PostgreSQL is running locally
# Update application.properties with your database credentials

# Run the application
mvn spring-boot:run
```

Backend will start on `http://localhost:8080`

#### Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Start development server
npm start
```

Frontend will start on `http://localhost:3000`

## 🔐 Default Credentials

After starting the application, the following default admin user is created:

- **Email**: `admin@jobspher.com`
- **Password**: `admin123`
- **Role**: ADMIN

**Note**: For production, change the admin password immediately!

## 📚 API Documentation

Once the backend is running, access the Swagger UI at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

## 🗄️ Database

### Schema
The database schema is automatically created via Flyway migrations:
- `users` - User accounts with roles
- `companies` - Employer company profiles
- `manual_payments` - Payment proof uploads
- `jobs` - Job postings
- `applications` - Job applications
- `notifications` - In-app notifications

### Database Configuration

Default PostgreSQL connection (can be changed in `application.properties`):
- **Host**: localhost
- **Port**: 5432
- **Database**: jobSpher_DB
- **Username**: postgres
- **Password**: 1234

## 📁 Project Structure

```
project_sw/
├── backend/
│   └── jobSpher/
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/com/jobSpher/jobSpher/
│       │   │   │   ├── controller/     # REST controllers
│       │   │   │   ├── service/        # Business logic
│       │   │   │   ├── repository/     # Data access
│       │   │   │   ├── model/          # Entity models
│       │   │   │   ├── dto/            # Data transfer objects
│       │   │   │   ├── security/       # JWT & security config
│       │   │   │   └── config/         # Configuration classes
│       │   │   └── resources/
│       │   │       ├── db/migration/   # Flyway migrations
│       │   │       └── application.properties
│       │   └── test/                   # Tests
│       └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── components/    # React components
│   │   ├── pages/         # Page components
│   │   ├── services/      # API services
│   │   └── context/       # React context
│   └── Dockerfile
├── docker-compose.yml
└── README.md
```

## 🔌 API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token

### Users
- `GET /api/users/me` - Get current user profile
- `PUT /api/users/me` - Update profile
- `GET /api/users/notifications` - Get user notifications

### Companies (Employer)
- `POST /api/companies` - Create company profile
- `GET /api/companies/my` - Get my company
- `PUT /api/companies/my` - Update company

### Payments (Employer)
- `POST /api/payments/upload` - Upload payment proof
- `GET /api/payments/status` - Get payment status
- `GET /api/payments/my` - Get all my payments

### Jobs
- `POST /api/jobs` - Create job (Employer only, requires verified payment)
- `GET /api/jobs` - Search jobs (with filters: keyword, category, location, salary)
- `GET /api/jobs/{id}` - Get job details
- `GET /api/jobs/my` - Get my jobs (Employer)

### Applications
- `POST /api/applications` - Apply to job (Job Seeker)
- `GET /api/applications/my` - Get my applications
- `GET /api/applications/job/{jobId}` - Get applications for a job (Employer)
- `PUT /api/applications/{id}/status` - Update application status (Employer)

### Admin
- `GET /api/admin/payments` - Get pending payments
- `PUT /api/admin/payments/{id}/verify` - Verify/reject payment
- `GET /api/admin/jobs/pending` - Get pending jobs
- `PUT /api/admin/jobs/{id}/approve` - Approve job
- `PUT /api/admin/jobs/{id}/reject` - Reject job

### Files
- `POST /api/files/upload` - Upload file (resume, payment, logo)
- `GET /api/files/download/{filePath}` - Download file

## 🧪 Testing

### Backend Tests
```bash
cd backend/jobSpher
mvn test
```

### Frontend Tests
```bash
cd frontend
npm test
```

## 📦 Building for Production

### Backend
```bash
cd backend/jobSpher
mvn clean package
# JAR file will be in target/jobSpher-0.0.1-SNAPSHOT.jar
```

### Frontend
```bash
cd frontend
npm run build
# Build files will be in build/
```

## 🐳 Docker Commands

```bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Rebuild after code changes
docker-compose up -d --build

# Remove volumes (clears database)
docker-compose down -v
```

## 🔒 Security Notes

1. **JWT Secret**: Change `jwt.secret` in `application.properties` for production
2. **Database Password**: Change default PostgreSQL password
3. **Admin Password**: Change default admin password after first login
4. **HTTPS**: Use HTTPS in production (configure reverse proxy)
5. **File Upload**: Implement file type and size validation (already included)
6. **CORS**: Update CORS configuration for production domain

## 📝 Environment Variables

### Backend (`application.properties`)
- `spring.datasource.url` - Database URL
- `spring.datasource.username` - Database username
- `spring.datasource.password` - Database password
- `jwt.secret` - JWT signing secret (min 256 bits)
- `jwt.expiration` - Token expiration in milliseconds
- `file.upload-dir` - File upload directory

### Frontend (`.env`)
- `REACT_APP_API_URL` - Backend API URL (default: http://localhost:8080/api)

## 🚢 Production Deployment

### Switching to AWS S3 for File Storage

1. Add AWS SDK dependency to `pom.xml`:
```xml
<dependency>
    <groupId>com.amazonaws</groupId>
    <artifactId>aws-java-sdk-s3</artifactId>
</dependency>
```

2. Update `FileStorageService` to use S3 instead of local filesystem
3. Set environment variables:
   - `AWS_ACCESS_KEY_ID`
   - `AWS_SECRET_ACCESS_KEY`
   - `AWS_S3_BUCKET_NAME`
   - `AWS_REGION`

### Deployment Checklist
- [ ] Change JWT secret
- [ ] Change database passwords
- [ ] Update CORS configuration
- [ ] Enable HTTPS
- [ ] Configure file storage (S3 or similar)
- [ ] Set up monitoring and logging
- [ ] Configure backup strategy
- [ ] Set up CI/CD pipeline

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Troubleshooting

### Backend won't start
- Check PostgreSQL is running
- Verify database credentials in `application.properties`
- Check port 8080 is not in use

### Frontend can't connect to backend
- Verify `REACT_APP_API_URL` is correct
- Check CORS configuration
- Ensure backend is running

### Database connection errors
- Verify PostgreSQL is running
- Check connection string in `application.properties`
- Ensure database `jobSpher_DB` exists

## 📞 Support

For issues and questions, please open an issue on GitHub.

---

**Built with ❤️ for job seekers and employers**
