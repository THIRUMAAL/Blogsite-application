# Blog Site Backend - RESTful Microservice

A Spring Boot RESTful microservice application for a blog site that allows users to register, add, delete, and search blogs across various categories.

## 🚀 Technology Stack

- **Java**: 17
- **Spring Boot**: 3.1.5
- **Spring Data JPA**: For database operations
- **H2 Database**: In-memory database (can be easily replaced with MySQL/PostgreSQL)
- **Lombok**: To reduce boilerplate code
- **Maven**: Build tool

## 📋 User Stories Implemented

### ✅ US_01: User Registration
- **Endpoint**: `POST /api/v1.0/blogsite/user/register`
- **Validations**:
  - All fields mandatory
  - Email must contain "@" and ".com"
  - Password must be alphanumeric and at least 8 characters

### ✅ US_02: Add New Blog
- **Endpoint**: `POST /api/v1.0/blogsite/user/blogs/add/{blogname}`
- **Validations**:
  - Blog Name: minimum 20 characters
  - Category: minimum 20 characters
  - Article: minimum 1000 words
  - All fields mandatory
  - Timestamp: auto-generated (current time)

### ✅ US_03: View and Delete Blogs
- **Get All User Blogs**: `GET /api/v1.0/blogsite/user/getall`
- **Delete Blog**: `DELETE /api/v1.0/blogsite/user/delete/{blogname}`
- Users can only delete their own blogs

### ✅ US_04: View Blog Details
- **Get by Category**: `GET /api/v1.0/blogsite/blogs/info/{category}`
- **Get by Category and Date Range**: `GET /api/v/1.0/blogsite/blogs/get/{category}/{durationFrom}/{durationTo}`
- Uses **Builder Pattern** (Creational Design Pattern) for response composition

## 📁 Project Structure

```
blogsite-backend/
├── src/
│   ├── main/
│   │   ├── java/com/blogsite/
│   │   │   ├── BlogSiteApplication.java         # Main application class
│   │   │   ├── config/
│   │   │   │   └── CorsConfig.java              # CORS configuration
│   │   │   ├── controller/
│   │   │   │   ├── UserController.java          # User endpoints
│   │   │   │   └── BlogController.java          # Blog endpoints
│   │   │   ├── dto/
│   │   │   │   ├── UserRegistrationDTO.java     # User registration DTO
│   │   │   │   ├── BlogRequestDTO.java          # Blog creation DTO
│   │   │   │   └── BlogResponseDTO.java         # Blog response DTO (Builder)
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java  # Global exception handler
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── ResourceAlreadyExistsException.java
│   │   │   │   └── ValidationException.java
│   │   │   ├── model/
│   │   │   │   ├── User.java                    # User entity
│   │   │   │   └── Blog.java                    # Blog entity
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java          # User repository
│   │   │   │   └── BlogRepository.java          # Blog repository
│   │   │   └── service/
│   │   │       ├── UserService.java             # User business logic
│   │   │       └── BlogService.java             # Blog business logic
│   │   └── resources/
│   │       └── application.properties           # Application configuration
│   └── test/
├── pom.xml                                       # Maven configuration
└── README.md                                     # This file
```

## 🔗 REST API Endpoints

### User Endpoints

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| POST | `/api/v1.0/blogsite/user/register` | Register new user | UserRegistrationDTO |

### Blog Endpoints

| Method | Endpoint | Description | Headers |
|--------|----------|-------------|---------|
| POST | `/api/v1.0/blogsite/user/blogs/add/{blogname}` | Add new blog | User-Email |
| GET | `/api/v1.0/blogsite/user/getall` | Get all user blogs | User-Email |
| DELETE | `/api/v1.0/blogsite/user/delete/{blogname}` | Delete blog | User-Email |
| GET | `/api/v1.0/blogsite/blogs/info/{category}` | Get blogs by category | - |
| GET | `/api/v/1.0/blogsite/blogs/get/{category}/{from}/{to}` | Get blogs by category & date | - |

## 📊 Request/Response Examples

### 1. User Registration
**Request:**
```bash
POST http://localhost:8080/api/v1.0/blogsite/user/register
Content-Type: application/json

{
  "userName": "John Doe",
  "userEmail": "john.doe@example.com",
  "password": "Password123"
}
```

**Response:**
```json
{
  "message": "User registered successfully",
  "userName": "John Doe",
  "userEmail": "john.doe@example.com"
}
```

### 2. Add New Blog
**Request:**
```bash
POST http://localhost:8080/api/v1.0/blogsite/user/blogs/add/My Amazing Blog Post Title
Content-Type: application/json
User-Email: john.doe@example.com

{
  "blogName": "My Amazing Blog Post Title",
  "category": "Technology and Innovation",
  "article": "[1000+ words article content here...]",
  "authorName": "John Doe"
}
```

**Response:**
```json
{
  "message": "Blog added successfully",
  "blogName": "My Amazing Blog Post Title",
  "category": "Technology and Innovation"
}
```

### 3. Get All User Blogs
**Request:**
```bash
GET http://localhost:8080/api/v1.0/blogsite/user/getall
User-Email: john.doe@example.com
```

**Response:**
```json
[
  {
    "id": 1,
    "blogName": "My Amazing Blog Post Title",
    "category": "Technology and Innovation",
    "article": "...",
    "authorName": "John Doe",
    "timestamp": "2025-11-08T12:00:00",
    "userEmail": "john.doe@example.com"
  }
]
```

### 4. Delete Blog
**Request:**
```bash
DELETE http://localhost:8080/api/v1.0/blogsite/user/delete/My Amazing Blog Post Title
User-Email: john.doe@example.com
```

**Response:**
```json
{
  "message": "Blog deleted successfully",
  "blogName": "My Amazing Blog Post Title"
}
```

### 5. Get Blogs by Category
**Request:**
```bash
GET http://localhost:8080/api/v1.0/blogsite/blogs/info/Technology and Innovation
```

**Response (Uses Builder Pattern):**
```json
[
  {
    "id": 1,
    "blogName": "My Amazing Blog Post Title",
    "category": "Technology and Innovation",
    "article": "...",
    "authorName": "John Doe",
    "timestamp": "2025-11-08T12:00:00"
  }
]
```

### 6. Get Blogs by Category and Date Range
**Request:**
```bash
GET http://localhost:8080/api/v/1.0/blogsite/blogs/get/Technology and Innovation/2025-11-01/2025-11-30
```

**Response (Uses Builder Pattern):**
```json
[
  {
    "id": 1,
    "blogName": "My Amazing Blog Post Title",
    "category": "Technology and Innovation",
    "article": "...",
    "authorName": "John Doe",
    "timestamp": "2025-11-08T12:00:00"
  }
]
```

## 🛠️ Installation & Setup

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Steps

1. **Navigate to backend directory:**
   ```bash
   cd blogsite-backend
   ```

2. **Build the project:**
   ```bash
   mvn clean install
   ```

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application:**
   - API Base URL: http://localhost:8080
   - H2 Console: http://localhost:8080/h2-console
     - JDBC URL: `jdbc:h2:mem:blogsitedb`
     - Username: `sa`
     - Password: (leave empty)

## 🎨 Design Patterns Used

### 1. **Builder Pattern** (Creational Design Pattern)
- Used in `BlogResponseDTO` for composing response objects
- Implemented as per requirement for date range endpoint
- Provides clean and flexible object construction

```java
BlogResponseDTO.builder()
    .id(blog.getId())
    .blogName(blog.getBlogName())
    .category(blog.getCategory())
    .article(blog.getArticle())
    .authorName(blog.getAuthorName())
    .timestamp(blog.getTimestamp())
    .build();
```

### 2. **Repository Pattern**
- Used for data access abstraction
- `UserRepository` and `BlogRepository`

### 3. **Service Layer Pattern**
- Business logic separated in service classes
- `UserService` and `BlogService`

### 4. **DTO Pattern**
- Data Transfer Objects for API requests and responses
- Separates internal models from API contracts

## ✅ Validations Implemented

### User Registration
- ✅ User Name: Required
- ✅ Email: Required, must contain "@" and ".com"
- ✅ Password: Required, alphanumeric, minimum 8 characters
- ✅ Duplicate email check

### Blog Creation
- ✅ Blog Name: Required, minimum 20 characters, unique
- ✅ Category: Required, minimum 20 characters
- ✅ Article: Required, minimum 1000 words
- ✅ Author Name: Required
- ✅ Timestamp: Auto-generated
- ✅ Duplicate blog name check

### Blog Deletion
- ✅ Blog must exist
- ✅ User can only delete own blogs

### Date Range Query
- ✅ Valid date format (yyyy-MM-dd)
- ✅ Start date before end date

## 🔒 Security Features

- Input validation on all endpoints
- Global exception handling
- CORS configuration for frontend integration
- Email-based blog ownership verification

## 📦 Database Schema

### User Table
```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_name VARCHAR(255) NOT NULL,
    user_email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);
```

### Blog Table
```sql
CREATE TABLE blogs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    blog_name VARCHAR(255) NOT NULL UNIQUE,
    category VARCHAR(255) NOT NULL,
    article TEXT NOT NULL,
    author_name VARCHAR(255) NOT NULL,
    timestamp TIMESTAMP NOT NULL,
    user_email VARCHAR(255) NOT NULL
);
```

## 🧪 Testing

### Using cURL

```bash
# Register User
curl -X POST http://localhost:8080/api/v1.0/blogsite/user/register \
  -H "Content-Type: application/json" \
  -d '{"userName":"John Doe","userEmail":"john@example.com","password":"Pass1234"}'

# Add Blog
curl -X POST "http://localhost:8080/api/v1.0/blogsite/user/blogs/add/My Test Blog Title Here" \
  -H "Content-Type: application/json" \
  -H "User-Email: john@example.com" \
  -d '{"blogName":"My Test Blog Title Here","category":"Technology and Innovation","article":"[1000 words...]","authorName":"John Doe"}'
```

### Using Postman
1. Import the collection (if provided)
2. Set base URL: `http://localhost:8080`
3. Add headers as needed (`Content-Type`, `User-Email`)
4. Test each endpoint

## 🔧 Configuration

### Changing Database
To use MySQL instead of H2, update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/blogsitedb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

### Changing Port
```properties
server.port=9090
```

## 🚀 Deployment

### Building JAR
```bash
mvn clean package
java -jar target/blogsite-backend-1.0.0.jar
```

### Docker (Optional)
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/blogsite-backend-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

## 📝 Notes

- H2 in-memory database is used by default (data is lost on restart)
- For production, use a persistent database (MySQL, PostgreSQL)
- Password hashing should be implemented for production
- JWT authentication can be added for enhanced security

## 🤝 Integration with Frontend

The backend is configured to work with the React frontend on `http://localhost:3000`. CORS is enabled for seamless integration.

Frontend should include `User-Email` header in requests for authenticated endpoints.

---

**All user stories from the backend use case documentation have been implemented successfully!** ✅

**Ready for production deployment after configuring persistent database and security enhancements.**

