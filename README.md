# 🎓 E-Learning Platform for Rural Students

A **Full-Stack Enterprise Web Application** built with Java Spring Boot, designed to provide free online education to underserved rural students.

---

## 🚀 Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3.2, Spring MVC |
| ORM | Hibernate / Spring Data JPA |
| Database | MySQL 8.x |
| Security | Spring Security 6 (BCrypt + Role-based) |
| Frontend | Thymeleaf, Vanilla CSS |
| Multithreading | `@Async` + `@Scheduled` |
| JDBC | Raw `PreparedStatement` for reports |
| Build | Maven |
| Java | Java 17 |

---

## 📋 Prerequisites

1. **Java 17+** — Download from [adoptium.net](https://adoptium.net)
2. **Maven 3.9+** — Download from [maven.apache.org](https://maven.apache.org)
3. **MySQL 8+** — Installed and running locally
4. **Eclipse IDE** (Spring Tools Suite recommended) or IntelliJ IDEA

---

## ⚙️ Setup Instructions

### Step 1: Create MySQL Database

Open MySQL Workbench or CLI and run:

```sql
CREATE DATABASE IF NOT EXISTS elearning_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### Step 2: Configure Database Credentials

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/elearning_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root          # ← Change to your MySQL username
spring.datasource.password=root          # ← Change to your MySQL password
```

### Step 3: Import into Eclipse

1. Open Eclipse → **File → Import → Maven → Existing Maven Projects**
2. Browse to the `Java Mini Project` folder
3. Click **Finish** — Maven will download all dependencies
4. Wait for the build to complete (check the Progress tab)

### Step 4: Run the Application

**Option A — Eclipse:**
- Right-click `ElearningApplication.java` → **Run As → Spring Boot App**

**Option B — Maven CLI:**
```bash
cd "d:\Java Mini Project"
mvn spring-boot:run
```

**Option C — Package & Run:**
```bash
mvn clean package -DskipTests
java -jar target/elearning-platform-1.0.0.jar
```

### Step 5: Access the Application

Open your browser and go to: **http://localhost:8080**

---

## 👥 Default Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Student | Register at `/register` | (your choice) |

> The admin user is **auto-created** by `DataInitializer.java` on first startup.

---

## 📁 Project Structure

```
src/main/java/com/elearning/
├── ElearningApplication.java          ← Main entry point (@EnableAsync, @EnableScheduling)
│
├── config/
│   ├── SecurityConfig.java            ← Spring Security (BCrypt, role-based URL rules)
│   ├── AsyncConfig.java               ← Thread pool for @Async methods
│   └── DataInitializer.java           ← Seeds roles and default admin user
│
├── controller/
│   ├── AuthController.java            ← /login, /register
│   ├── HomeController.java            ← /, /dashboard (role-redirect)
│   ├── AdminController.java           ← /admin/** (courses, lessons, quizzes, reports)
│   └── StudentController.java         ← /student/** (browse, enroll, lessons, quiz, progress)
│
├── service/
│   ├── CustomUserDetailsService.java  ← Spring Security UserDetailsService
│   ├── UserService.java               ← Registration, user lookup
│   ├── CourseService.java             ← Course CRUD
│   ├── LessonService.java             ← Lesson CRUD
│   ├── QuizService.java               ← Quiz/Question CRUD + auto-evaluation
│   ├── EnrollmentService.java         ← Enrollment + lesson progress tracking
│   ├── ResultService.java             ← Quiz result retrieval
│   ├── NotificationService.java       ← @Async + @Scheduled (MULTITHREADING)
│   └── JdbcReportService.java         ← Raw JDBC PreparedStatement (JDBC REQUIREMENT)
│
├── repository/
│   ├── UserRepository.java
│   ├── RoleRepository.java
│   ├── CourseRepository.java
│   ├── LessonRepository.java
│   ├── QuizRepository.java
│   ├── QuestionRepository.java
│   ├── EnrollmentRepository.java
│   ├── ResultRepository.java
│   └── LessonProgressRepository.java
│
└── entity/
    ├── User.java                      ← @Entity, @ManyToMany (roles)
    ├── Role.java                      ← @Entity
    ├── Course.java                    ← @Entity, @OneToMany (lessons, quizzes)
    ├── Lesson.java                    ← @Entity, @ManyToOne (course)
    ├── Quiz.java                      ← @Entity, @OneToMany (questions)
    ├── Question.java                  ← @Entity, @ManyToOne (quiz)
    ├── Enrollment.java                ← @Entity, @ManyToOne (user, course)
    ├── Result.java                    ← @Entity, @ManyToOne (user, quiz)
    └── LessonProgress.java            ← @Entity, @ManyToOne (user, lesson)

src/main/resources/
├── application.properties             ← All app config
├── db-init.sql                        ← DB setup + sample data SQL
└── templates/
    ├── home.html                      ← Public landing page
    ├── auth/
    │   ├── login.html                 ← Spring Security login form
    │   └── register.html              ← Student registration
    ├── admin/
    │   ├── dashboard.html             ← Admin overview + stats
    │   ├── reports.html               ← JDBC PreparedStatement reports
    │   ├── courses/ (list, form, view)
    │   ├── lessons/ (form)
    │   ├── quizzes/ (form, view)
    │   └── users/  (list)
    ├── student/
    │   ├── dashboard.html             ← Student overview
    │   ├── progress.html              ← Full progress dashboard
    │   ├── courses/ (list, view)
    │   ├── lessons/ (view - YouTube embed)
    │   └── quizzes/ (take, result)
    └── error/
        └── access-denied.html         ← Custom 403 page

src/main/resources/static/
└── css/style.css                      ← Global premium dark-mode styles
```

---

## 🗄️ Database Design (7 Normalized Tables)

```
users ──────────────────────────── user_roles ─── roles
  │  (id, fullName, username,         (many-to-many)
  │   email, password, location)
  │
  ├──(created_by_id)──→ courses ──────────────────────────────────────────┐
  │                        │ (id, title, description, category, level)     │
  │                        │                                               │
  │                     lessons                                         quizzes
  │                  (id, title, videoUrl,                       (id, title, passingPct)
  │                   durationMinutes, lessonOrder)                        │
  │                                                                    questions
  ├──(user_id)──→ enrollments ←──(course_id)                   (optionA/B/C/D, correctAnswer)
  │                (progressPercentage, completed)
  │
  ├──(user_id)──→ lesson_progress ←──(lesson_id)
  │
  └──(user_id)──→ results ←──(quiz_id)
                  (score, percentage, passed)
```

---

## ✨ Feature Summary

### ✅ Core Requirements Met

| Requirement | Implementation |
|------------|----------------|
| Spring Boot, Spring MVC | `ElearningApplication.java`, all controllers |
| Hibernate JPA | All entities with `@Entity`, `@OneToMany`, `@ManyToOne`, `@ManyToMany` |
| MySQL (5+ tables) | 7 tables: users, roles, courses, lessons, quizzes, questions, enrollments, results, lesson_progress |
| Thymeleaf Frontend | All pages under `src/main/resources/templates/` |
| Spring Security | `SecurityConfig.java` — BCrypt, role-based URL protection |
| Layered Architecture | controller → service → repository → entity |
| JDBC PreparedStatement | `JdbcReportService.java` — course enrollment & performance reports |
| @Async (Multithreading) | `NotificationService.sendQuizResultNotification()` — runs on separate thread |
| @Scheduled (Multithreading) | `NotificationService.generateDailyProgressReport()` — midnight cron job |
| Form Validation | `@Valid`, `BindingResult`, `@NotBlank`, `@Email`, `@Size` on User entity |
| CRUD Operations | Full CRUD for Courses, Lessons, Quizzes, Questions, Users |
| Role-based Auth | ROLE_ADMIN, ROLE_STUDENT with different dashboards |
| Transaction Management | `@Transactional` on all service methods |
| Comments in Code | Detailed Javadoc comments throughout all classes |

---

## 🧵 Multithreading Details

### @Async — Quiz Submission Notification
```java
// NotificationService.java
@Async("taskExecutor")   // Runs on ELearn-Async-N thread
public void sendQuizResultNotification(User student, Quiz quiz, int score, ...) {
    Thread.sleep(1000);  // Simulates email I/O without blocking request
    System.out.println("[ASYNC] Notification sent to " + student.getEmail());
}
```

### @Scheduled — Daily Progress Reports  
```java
@Scheduled(cron = "0 0 0 * * ?")     // Every midnight
public void generateDailyProgressReport() { ... }

@Scheduled(fixedRate = 3600000)        // Every 1 hour
public void sendActivityReminders() { ... }
```

---

## 🔌 JDBC PreparedStatement Example

```java
// JdbcReportService.java
String sql = "SELECT c.title, COUNT(e.id) AS enrollment_count " +
             "FROM courses c LEFT JOIN enrollments e ON c.id = e.course_id " +
             "WHERE c.active = ? GROUP BY c.id ORDER BY enrollment_count DESC";

try (Connection conn = dataSource.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {
    ps.setBoolean(1, true);           // Parameterized — safe from SQL injection
    ResultSet rs = ps.executeQuery();
    while (rs.next()) { ... }
}
```

---

## 🔐 Security URL Matrix

| URL Pattern | Access |
|-------------|--------|
| `/`, `/login`, `/register`, `/css/**` | Public (anyone) |
| `/admin/**` | `ROLE_ADMIN` only |
| `/student/**` | `ROLE_STUDENT` only |
| `/dashboard` | Authenticated (redirects by role) |
| `/logout` | Authenticated |

---

## 🎨 Frontend Design

- **Theme:** Premium dark-mode with glassmorphism accents
- **Colors:** Purple (`#6c63ff`), Teal (`#00d4aa`), Red accent (`#ff6b6b`)
- **Fonts:** Inter (body), Poppins (headings) via Google Fonts
- **Features:** Hover animations, gradient progress bars, score circle, countdown timer

---

## 📌 How to Test Key Features

### 1. Admin Flow
1. Login as `admin / admin123`
2. Go to **Courses → New Course**, create a course
3. Open the course → **Add Lesson** (paste a YouTube embed URL)
4. **Add Quiz** → open quiz → **Add Questions**
5. Check **Reports** page for JDBC-generated data

### 2. Student Flow
1. Register a new student account at `/register`
2. Login → Browse Courses → Click **Enroll**
3. Click a lesson to watch it (auto-marked complete)
4. Take the quiz → results appear instantly
5. Check **My Progress** for progress bars and quiz history

### 3. Multithreading (verify in console)
- After quiz submission, look for:  
  `[ASYNC NOTIFICATION] [Thread: ELearn-Async-1] Notification sent to ...`
- On startup, `@Scheduled` tasks appear every hour:  
  `[SCHEDULED TASK] [Thread: scheduling-1] Checking for inactive students at ...`

---

## 🐞 Troubleshooting

| Problem | Solution |
|---------|----------|
| `Access denied for user 'root'@'localhost'` | Update `spring.datasource.password` in `application.properties` |
| `Port 8080 already in use` | Change `server.port=8081` |
| `Table doesn't exist` | Set `spring.jpa.hibernate.ddl-auto=create` for first run |
| Thymeleaf template not found | Ensure templates are in `src/main/resources/templates/` |
| `@Async` not working | Ensure `@EnableAsync` is on `ElearningApplication.java` |
| Login always fails | Check BCrypt encoding; don't double-encode passwords |
