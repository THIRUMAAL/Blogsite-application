# Backend Quick Start Guide

## 🚀 Run the Backend in 3 Steps

### Step 1: Navigate to Backend Directory
```bash
cd "/Users/traja/Desktop/Blog site application/blogsite-backend"
```

### Step 2: Build the Project
```bash
mvn clean install
```

### Step 3: Run the Application
```bash
mvn spring-boot:run
```

The backend will start on **http://localhost:8080**

---

## ✅ Verify It's Running

Visit: http://localhost:8080/h2-console

- **JDBC URL**: `jdbc:h2:mem:blogsitedb`
- **Username**: `sa`
- **Password**: (leave empty)

---

## 📋 All Endpoints Ready

| Method | Endpoint | Status |
|--------|----------|--------|
| POST | `/api/v1.0/blogsite/user/register` | ✅ Ready |
| POST | `/api/v1.0/blogsite/user/blogs/add/{blogname}` | ✅ Ready |
| GET | `/api/v1.0/blogsite/user/getall` | ✅ Ready |
| DELETE | `/api/v1.0/blogsite/user/delete/{blogname}` | ✅ Ready |
| GET | `/api/v1.0/blogsite/blogs/info/{category}` | ✅ Ready |
| GET | `/api/v/1.0/blogsite/blogs/get/{category}/{from}/{to}` | ✅ Ready |

---

## 🧪 Quick Test

```bash
# Test User Registration
curl -X POST http://localhost:8080/api/v1.0/blogsite/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "Test User",
    "userEmail": "test@example.com",
    "password": "Test1234"
  }'
```

Expected Response:
```json
{
  "message": "User registered successfully",
  "userName": "Test User",
  "userEmail": "test@example.com"
}
```

---

## ⚙️ What's Configured

- ✅ H2 In-Memory Database
- ✅ CORS enabled for `http://localhost:3000`
- ✅ All validations active
- ✅ Global exception handling
- ✅ Builder Pattern for responses
- ✅ Auto-generated timestamps

---

## 🔄 Integration with Frontend

1. Start Backend: `mvn spring-boot:run` (Port 8080)
2. Start Frontend: `npm start` (Port 3000)
3. Both will communicate seamlessly!

---

## 📊 Features Implemented

### User Registration (US_01) ✅
- All fields mandatory
- Email validation (@ and .com)
- Password: alphanumeric, min 8 chars

### Add Blog (US_02) ✅
- Blog Name: min 20 chars
- Category: min 20 chars
- Article: min 1000 words
- Timestamp: auto-generated

### View & Delete (US_03) ✅
- Get all user blogs
- Delete own blogs only

### Search (US_04) ✅
- By category
- By category + date range
- Uses Builder Pattern

---

## 🛑 Stop the Application

Press `Ctrl + C` in the terminal

---

## 💡 Troubleshooting

**Port 8080 already in use?**
```bash
# Find process using port 8080
lsof -i :8080
# Kill it
kill -9 <PID>
```

**Maven not found?**
```bash
# Install Maven (macOS)
brew install maven
```

**Build errors?**
- Ensure Java 17 is installed
- Run: `java -version`

---

## 🎉 You're All Set!

Backend is fully functional and ready to integrate with the React frontend!

