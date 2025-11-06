# 🔒 Secure Document Vault

A full-stack application for securely storing and managing encrypted documents with JWT-based authentication.

## 🌟 Features

- **🔐 User Authentication**: JWT-based secure login and registration
- **📁 File Upload**: Upload any type of file (PDF, images, documents, etc.)
- **🔒 AES-256-GCM Encryption**: All files encrypted before storage
- **📥 Secure Download**: Files decrypted only during download
- **🗑️ File Management**: Delete files securely
- **👤 User-Specific Storage**: Each user has their own encrypted folder
- **🎨 Modern UI**: Beautiful, responsive React interface
- **🔑 Role-Based Access**: USER and ADMIN roles support

## 🛠️ Tech Stack

### Backend
- **Spring Boot 3.1.5** - Application framework
- **Spring Security** - Authentication & authorization
- **JWT (jjwt 0.11.5)** - Token-based authentication
- **Spring Data JPA** - Database operations
- **H2 Database** - In-memory database (development)
- **Lombok** - Reduce boilerplate code
- **AES-256-GCM** - File encryption

### Frontend
- **React 18** - UI framework
- **React Router DOM** - Client-side routing
- **Axios** - HTTP client
- **Context API** - State management
- **Modern CSS** - Custom styling with animations

## 📁 Project Structure

```
secure-document-vault/
├── backend/                          # Spring Boot Backend
│   ├── src/main/
│   │   ├── java/com/rohini/vault/
│   │   │   ├── VaultApplication.java          # Main application
│   │   │   ├── model/
│   │   │   │   ├── User.java                  # User entity
│   │   │   │   └── Document.java              # Document entity
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java        # User CRUD
│   │   │   │   └── DocumentRepository.java    # Document CRUD
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java           # Authentication logic
│   │   │   │   ├── UserDetailsServiceImpl.java # User details
│   │   │   │   └── DocumentService.java       # File operations
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java        # Auth endpoints
│   │   │   │   └── DocumentController.java    # Document endpoints
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java        # Security configuration
│   │   │   │   └── jwt/
│   │   │   │       ├── JwtService.java        # JWT utilities
│   │   │   │       └── JwtAuthenticationFilter.java
│   │   │   └── util/
│   │   │       └── FileEncryptionUtil.java    # AES encryption
│   │   └── resources/
│   │       └── application.yml                 # Configuration
│   └── pom.xml                                 # Maven dependencies
│
├── frontend/                         # React Frontend
│   ├── public/
│   │   └── index.html
│   ├── src/
│   │   ├── components/
│   │   │   └── PrivateRoute.js               # Protected routes
│   │   ├── context/
│   │   │   └── AuthContext.js                # Global auth state
│   │   ├── pages/
│   │   │   ├── Login.js                      # Login page
│   │   │   ├── Register.js                   # Registration page
│   │   │   ├── Dashboard.js                  # Main dashboard
│   │   │   ├── Auth.css                      # Auth styling
│   │   │   └── Dashboard.css                 # Dashboard styling
│   │   ├── services/
│   │   │   └── api.js                        # API calls
│   │   ├── App.js                            # Main component
│   │   ├── App.css                           # App styling
│   │   ├── index.js                          # Entry point
│   │   └── index.css                         # Global styles
│   └── package.json                           # Dependencies
│
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- **Java 17+** installed
- **Maven** installed
- **Node.js 16+** and **npm** installed

### 1. Clone the Repository

```bash
cd secure-document-vault
```

### 2. Start the Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend will run on: **http://localhost:8080**

### 3. Start the Frontend

Open a new terminal:

```bash
cd frontend
npm install
npm start
```

Frontend will run on: **http://localhost:3000**

## 📖 Usage Guide

### 1. Register a New User

1. Open http://localhost:3000
2. Click "Register here"
3. Fill in:
   - Username
   - Email
   - Password (min 6 characters)
   - Confirm Password
4. Click "Create Account"
5. You'll be auto-logged in and redirected to dashboard

### 2. Login

1. Visit http://localhost:3000/login
2. Enter your username and password
3. Click "Login"
4. Redirected to dashboard with your documents

### 3. Upload Documents

1. In the dashboard, click "Select File"
2. Choose any file (PDF, images, docs, etc.)
3. Optionally add a description
4. Click "Upload & Encrypt"
5. File is encrypted with AES-256 and stored securely

### 4. Download Documents

1. Find your document in the grid
2. Click "Download" button
3. File is decrypted and downloaded to your computer

### 5. Delete Documents

1. Click "Delete" button on any document
2. Confirm deletion
3. File is permanently removed from server and database

## 🔒 Security Features

### Authentication
- JWT tokens with 24-hour expiration
- BCrypt password hashing (cost factor 10)
- Stateless session management
- CORS protection

### File Encryption
- **Algorithm**: AES-256-GCM
- **Key Size**: 256 bits
- **IV**: 12 bytes, randomly generated per file
- **Authentication Tag**: 128 bits
- Files encrypted before writing to disk
- Decryption only during download (in-memory)

### Access Control
- Users can only access their own files
- Database queries filtered by ownership
- JWT validation on every request
- Protected routes in frontend

### Storage
- User-specific folders: `uploads/<username>/`
- Unique filenames using UUID
- Original filenames stored in database
- Encrypted files on disk

## 🌐 API Endpoints

### Authentication Endpoints (Public)

#### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "john",
  "email": "john@example.com",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john",
  "message": "User registered successfully"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john",
  "message": "Login successful"
}
```

### Document Endpoints (Protected - Requires JWT)

#### Upload Document
```http
POST /api/documents/upload
Authorization: Bearer <token>
Content-Type: multipart/form-data

FormData:
  - file: <file>
  - description: "My document" (optional)

Response:
{
  "message": "Document uploaded and encrypted successfully",
  "document": {
    "id": 1,
    "filename": "uuid.pdf",
    "originalFilename": "resume.pdf",
    "fileSize": 1024000,
    "encrypted": true
  }
}
```

#### Get User's Documents
```http
GET /api/documents
Authorization: Bearer <token>

Response:
[
  {
    "id": 1,
    "filename": "uuid.pdf",
    "originalFilename": "resume.pdf",
    "path": "uploads/john/uuid.pdf",
    "fileSize": 1024000,
    "contentType": "application/pdf",
    "encrypted": true,
    "uploadDate": "2025-11-04T10:30:00"
  }
]
```

#### Download Document
```http
GET /api/documents/download/{id}
Authorization: Bearer <token>

Response: File (decrypted)
Headers:
  Content-Disposition: attachment; filename="resume.pdf"
  Content-Type: application/octet-stream
```

#### Delete Document
```http
DELETE /api/documents/{id}
Authorization: Bearer <token>

Response:
{
  "message": "Document deleted successfully"
}
```

## ⚙️ Configuration

### Backend Configuration (`application.yml`)

```yaml
jwt:
  secret: YourSecretKeyForJWTTokenGenerationMustBeLongEnoughForHS256Algorithm
  expiration: 86400000  # 24 hours

file:
  upload-dir: ./uploads

spring:
  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 50MB
```

### Frontend Configuration (`api.js`)

```javascript
const API_BASE_URL = 'http://localhost:8080/api';
```

## 📊 Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP
);
```

### User Roles Table
```sql
CREATE TABLE user_roles (
    user_id BIGINT,
    role VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### Documents Table
```sql
CREATE TABLE file_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    filename VARCHAR(255) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    path VARCHAR(500) NOT NULL,
    owner_id BIGINT NOT NULL,
    upload_date TIMESTAMP,
    file_size BIGINT,
    content_type VARCHAR(100),
    encrypted BOOLEAN,
    description TEXT,
    FOREIGN KEY (owner_id) REFERENCES users(id)
);
```

## 🔧 Development

### H2 Console (Development)
Access H2 database console:
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:vaultdb`
- Username: `sa`
- Password: (empty)

### Running Tests
```bash
cd backend
mvn test
```

## 🚀 Production Deployment

### Switch to PostgreSQL

1. Add PostgreSQL dependency to `pom.xml`
2. Update `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/vaultdb
    username: your_username
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update
```

### Environment Variables

Set these as environment variables in production:
```bash
JWT_SECRET=your-secure-secret-key
DB_URL=jdbc:postgresql://...
DB_USERNAME=...
DB_PASSWORD=...
UPLOAD_DIR=/secure/path/uploads
```

## 🎯 Future Enhancements

- [ ] File sharing between users
- [ ] Admin dashboard to view all users
- [ ] File versioning
- [ ] Folder organization
- [ ] Advanced search and filters
- [ ] File preview (images, PDFs)
- [ ] Two-factor authentication (2FA)
- [ ] Email notifications
- [ ] Cloud storage integration (AWS S3)
- [ ] Audit logs
- [ ] Document approval workflow
- [ ] Bulk operations

## 📝 License

This project is open source and available under the MIT License.

## 👨‍💻 Author

Rohini

## 🤝 Contributing

Contributions, issues, and feature requests are welcome!

## ⭐ Show Your Support

Give a ⭐️ if this project helped you!

---

**Secure Document Vault** - Keep your files safe with military-grade encryption! 🔒







