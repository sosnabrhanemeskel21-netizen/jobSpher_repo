# Open Questions & Implementation Decisions

This document lists assumptions and decisions made during implementation where the design documents were not fully explicit.

## 1. Password Hashing
**Decision**: Using BCrypt with strength 10 (default Spring Security)
**Location**: `SecurityConfig.java` - PasswordEncoder bean
**Note**: Passwords are never stored in plaintext

## 2. JWT Token Expiration
**Decision**: 24 hours (86400000 milliseconds)
**Location**: `application.properties` - `jwt.expiration`
**Note**: Can be configured via environment variable

## 3. File Upload Limits
**Decision**: 
- Maximum file size: 10MB
- Payment proofs: Images (jpg, png) and PDF
- Resumes: PDF, DOC, DOCX
- Logos: Images only
**Location**: `FileStorageService.java`, `application.properties`

## 4. File Storage Structure
**Decision**: Local filesystem with structure:
- `uploads/payments/{uuid}.{ext}`
- `uploads/resumes/{uuid}.{ext}`
- `uploads/logos/{uuid}.{ext}`
**Location**: `FileStorageService.java`
**Note**: Ready for S3 migration (see README)

## 5. Job Search Pagination
**Decision**: Default page size of 10 items
**Location**: `JobController.java`
**Note**: Configurable via query parameters

## 6. Notification Types
**Decision**: String-based types:
- `PAYMENT_VERIFIED`
- `PAYMENT_REJECTED`
- `JOB_APPROVED`
- `JOB_REJECTED`
- `NEW_APPLICATION`
- `APPLICATION_STATUS_UPDATED`
**Location**: `NotificationService.java`, `Notification.java`

## 7. Application Status Flow
**Decision**: Linear progression:
- PENDING → SHORTLISTED → INTERVIEW → HIRED/REJECTED
**Location**: `Application.java` enum
**Note**: Employers can update status directly to any state

## 8. Company Payment Verification
**Decision**: Single payment verification enables all job postings
**Location**: `JobService.java` - `createJob` method
**Note**: Once verified, company can post unlimited jobs

## 9. Job Status Flow
**Decision**: 
- PENDING_APPROVAL → APPROVED/REJECTED → CLOSED (optional)
**Location**: `Job.java` enum
**Note**: Only APPROVED jobs appear in public search

## 10. CORS Configuration
**Decision**: Allow localhost:3000 for development
**Location**: `SecurityConfig.java`
**Note**: Must be updated for production domain

## 11. Database Migration Strategy
**Decision**: Flyway for schema management
**Location**: `db/migration/` directory
**Note**: Hibernate ddl-auto set to "update" for development

## 12. Admin User Creation
**Decision**: Created via `DataInitializationService` on startup
**Location**: `DataInitializationService.java`
**Note**: Only creates if doesn't exist

## 13. Error Handling
**Decision**: Global exception handler returns JSON error responses
**Location**: `GlobalExceptionHandler.java`
**Note**: Validation errors return field-level messages

## 14. API Response Format
**Decision**: Direct entity/DTO responses (not wrapped)
**Location**: All controllers
**Note**: Errors follow standard format: `{ "error": "message" }`

## 15. Frontend Routing
**Decision**: React Router with protected routes
**Location**: `App.js`, `PrivateRoute.js`
**Note**: Role-based route protection

## 16. i18n Implementation
**Decision**: Scaffold provided, full implementation requires react-i18next
**Location**: `frontend/src/i18n/index.js`
**Note**: English and Amharic translations scaffolded

## 17. Testing Strategy
**Decision**: 
- Backend: JUnit with Spring Boot Test
- Frontend: Jest + React Testing Library
**Location**: Test directories
**Note**: Basic test structure provided, full coverage pending

## 18. Docker Configuration
**Decision**: Multi-stage builds for optimization
**Location**: Dockerfiles
**Note**: Frontend uses nginx for production serving

## 19. Environment Variables
**Decision**: Spring Boot properties with environment variable override support
**Location**: `application.properties`
**Note**: Docker Compose uses environment variables

## 20. Swagger/OpenAPI
**Decision**: SpringDoc OpenAPI 3.0
**Location**: `OpenApiConfig.java`
**Note**: Accessible at `/swagger-ui.html`

---

**Note**: All decisions follow Spring Boot and React best practices. For production deployment, review security configurations, CORS settings, and file storage strategy.

