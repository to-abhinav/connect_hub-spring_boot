<div align="center">

# Connect Hub

**A full-stack Smart Contact Manager built with Spring Boot, Spring Security (OAuth2 + Form Login), PostgreSQL, Cloudinary, Thymeleaf, and Tailwind CSS.**

[![Java](https://img.shields.io/badge/Java-25-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-OAuth2%20%2B%20Form-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=flat-square&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Templates-005F0F?style=flat-square&logo=thymeleaf&logoColor=white)](https://www.thymeleaf.org/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-3.4-06B6D4?style=flat-square&logo=tailwindcss&logoColor=white)](https://tailwindcss.com/)
[![Cloudinary](https://img.shields.io/badge/Cloudinary-Media%20Storage-3448C5?style=flat-square&logo=cloudinary&logoColor=white)](https://cloudinary.com/)

</div>

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [Tech Stack](#tech-stack)
- [Architecture & Data Model](#architecture--data-model)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Configuration Reference](#configuration-reference)
- [Routes & API Endpoints](#routes--api-endpoints)
- [Validation Rules](#validation-rules)
- [Testing](#testing)
- [Current Status & Roadmap](#current-status--roadmap)
- [Author](#author)

---

## Overview

**Connect Hub** (`Connect-Hub`) is a web-based contact management platform that lets users securely organize, search, update, and access their personal and professional network from a clean, responsive dashboard.

It pairs server-rendered **Thymeleaf** views and **Tailwind CSS** (with persistent Light/Dark mode) with a layered **Spring Boot** backend, **PostgreSQL** persistence via Spring Data JPA, **BCrypt** + **OAuth2** authentication (Google and GitHub), and **Cloudinary** cloud image hosting for contact avatars.

---

## Key Features

### Authentication & User Access
- **Email & Password Authentication**: User registration (`/register`) with Jakarta Bean Validation and BCrypt password hashing (`BCryptPasswordEncoder`), paired with Spring Security form login (`/login` → `/auth`).
- **OAuth2 Social Sign-In**: One-click sign-in with **Google** and **GitHub** (`OAuthAuthenticationSuccessHandler`), automatically provisioning new user accounts on first login (with fallback email/name handling for GitHub accounts whose public email is hidden).
- **Protected User Workspace**: All `/user/**` endpoints are secured behind Spring Security authentication, with global logged-in user resolution (`RootController` + `GetEmailHelper`) across both local and OAuth2 sessions.

### Contact Management (CRUD)
- **Create Contacts**: Add contacts (`/user/contacts/add`) with name, email, phone number, physical address, notes/description, website URL, LinkedIn profile, favorite toggle, and custom profile photo upload.
- **Paginated & Sortable Directory**: View contacts (`/user/contacts`) with configurable page size (`1`–`100`, default `10`), sorting (`sortBy` / `direction`, default `name asc`), out-of-range page clamping back to the last valid page, and windowed ellipsis pagination (`1 ... 9 10 11 ... 20`).
- **Multi-Field Keyword Search**: Case-insensitive search across contact `name`, `email`, and `phoneNumber` scoped strictly to the authenticated owner (`ContactRepository.searchByUserAndKeyword`), preserving sort and pagination parameters.
- **Quick-View Modal**: Clicking **View** fetches contact details asynchronously from `GET /api/contacts/{contactId}` and displays a native `<dialog>` modal with avatar fallback, favorite indicator, `tel:` / `mailto:` quick actions, and sanitized `http(s)://` Website and LinkedIn pills.
- **Edit & Ownership Enforcement**: Update existing contacts (`/user/contacts/update/{id}`) with owner verification (returns HTTP `403 Forbidden` if another user attempts access). Preserves existing contact photos when no new image is uploaded.
- **Safe Deletion**: Delete confirmation modal (`deleteAlert.html`) displaying the target contact's name before removing the record.

### Media Handling & UI/UX
- **Cloudinary Image Pipeline**: Uploads contact avatars with UUID public IDs and serves cropped `500×500` (`crop: "fill"`) image URLs via `ImageServiceImplementation`.
- **Custom File Validation**: `@ValidFile` / `FileValidator` validates uploaded images for type (`image/png`, `image/jpeg`) and size (`<= 2 MB`).
- **Light & Dark Theme**: Pre-paint theme initialization respecting `localStorage` and `prefers-color-scheme`, plus an animated navbar theme switcher (`script.js`).
- **Flash Notifications**: Session-backed alert banners (`Message`, `MessageEnum`, `SessionHelper`) supporting severity styles (`green`, `red`, `yellow`, `blue`) and optional 5-second auto-dismissal.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Runtime** | Java 25 |
| **Framework** | Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `devtools`) |
| **Security & Auth** | Spring Security (`DaoAuthenticationProvider`, BCrypt), OAuth2 Client (Google, GitHub) |
| **Templating** | Thymeleaf (`spring-boot-starter-thymeleaf`) |
| **Styling & Frontend** | Tailwind CSS `^3.4.19` (`darkMode: "selector"`), Vanilla JavaScript, Geist Font |
| **Database & ORM** | PostgreSQL, Spring Data JPA / Hibernate (`spring-boot-starter-data-jpa`) |
| **Validation** | Jakarta Bean Validation (`spring-boot-starter-validation`) + custom `@ValidFile` |
| **Cloud Media** | Cloudinary Java SDK (`cloudinary-http5` `2.0.0`) |
| **Boilerplate Reduction** | Lombok |
| **Testing** | JUnit 5, Mockito, Spring Boot Test (`@WebMvcTest`, `MockMvc`) |
| **Build Tool** | Apache Maven / Maven Wrapper (`mvnw`, `mvnw.cmd`) |

---

## Architecture & Data Model

Connect Hub follows a standard Spring MVC layered architecture:

1. **Controllers** (`controllers/`) handle HTTP requests, form validation, session flash messages, ownership checks, and REST JSON responses (`ApiController`).
2. **Services** (`services/` & `services/impelimentation/`) encapsulate business rules, pagination/sorting (`Pageable`), BCrypt encoding, and Cloudinary uploads.
3. **Repositories** (`repositories/`) extend `JpaRepository` with custom JPQL search queries scoped to the logged-in `User`.
4. **Entities** (`entities/`) define JPA mappings and Spring Security `UserDetails`.

```mermaid
erDiagram
    USERS ||--o{ CONTACT : "owns"
    CONTACT ||--o{ SOCIAL_LINK : "has"

    USERS {
        string userId PK
        string name
        string email UK
        string password
        string about
        string profilePic
        string phone
        boolean enabled
        boolean emailVerified
        boolean phoneVerified
        enum provider "SELF, GOOGLE, GITHUB"
        string providerUserId
        list roleList
    }

    CONTACT {
        string id PK
        string name
        string email
        string phoneNumber
        string address
        string picture
        string description
        boolean favorite
        string websiteLink
        string linkedInLink
        string cloudinaryImagePublicId
        string user_id FK
    }

    SOCIAL_LINK {
        long id PK
        string title
        string link
        string contact_id FK
    }
```

---

## Project Structure

```text
Connect-Hub/
├── pom.xml                                  # Maven configuration (Spring Boot 4.2.0, Java 25)
├── package.json                             # Tailwind CSS dev dependency
├── tailwind.config.js                       # Tailwind CSS config (selector-based dark mode)
├── mvnw / mvnw.cmd                          # Maven Wrapper scripts
└── src/
    ├── main/
    │   ├── java/com/connect/hub/
    │   │   ├── ConnectHubApplication.java
    │   │   ├── config/
    │   │   │   ├── AppConfig.java                         # Cloudinary bean configuration
    │   │   │   ├── OAuthAuthenticationSuccessHandler.java # Google & GitHub OAuth2 user provisioning
    │   │   │   └── SecurityConfig.java                    # Filter chain, form login, logout, OAuth2
    │   │   ├── controllers/
    │   │   │   ├── ApiController.java                     # REST endpoint for contact modal data
    │   │   │   ├── ContactController.java                 # CRUD, pagination, search, ownership checks
    │   │   │   ├── PageController.java                    # Public pages & user registration
    │   │   │   ├── RootController.java                    # Global loggedInUser model attribute
    │   │   │   └── UserController.java                    # User dashboard & profile views
    │   │   ├── entities/
    │   │   │   ├── Contact.java
    │   │   │   ├── Provider.java                          # SELF, GOOGLE, GITHUB
    │   │   │   ├── SocialLink.java
    │   │   │   └── User.java                              # Implements UserDetails
    │   │   ├── forms/
    │   │   │   ├── ContactForm.java
    │   │   │   └── RegisterForm.java
    │   │   ├── helpers/
    │   │   │   ├── AppConstants.java                      # App metadata, role, Cloudinary crop constants
    │   │   │   ├── GetEmailHelper.java                    # Extracts email across Auth & OAuth2 tokens
    │   │   │   ├── Message.java
    │   │   │   ├── MessageEnum.java
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   └── SessionHelper.java                     # Flash message cleanup
    │   │   ├── repositories/
    │   │   │   ├── ContactRepository.java
    │   │   │   └── UserRepo.java
    │   │   ├── services/
    │   │   │   ├── ContactService.java
    │   │   │   ├── ImageService.java
    │   │   │   ├── UserServices.java
    │   │   │   └── impelimentation/
    │   │   │       ├── ContactServiceImplementation.java
    │   │   │       ├── ImageServiceImplementation.java
    │   │   │       ├── SecurityCustomUserDetailService.java
    │   │   │       └── UserServiceImpl.java
    │   │   └── validator/
    │   │       ├── FileValidator.java                     # PNG/JPEG & 2 MB max size check
    │   │       └── ValidFile.java
    │   └── resources/
    │       ├── application.properties
    │       ├── static/
    │       │   ├── css/
    │       │   │   ├── input.css
    │       │   │   └── output.css
    │       │   ├── images/defaultProfileImage.webp
    │       │   └── javascript/
    │       │       ├── contact.js                         # Contact detail modal logic & fetch
    │       │       └── script.js                          # Dark/light theme toggle
    │       └── templates/
    │           ├── base.html
    │           ├── Home.html, About.html, Services.html, contact.html
    │           ├── login.html, register.html
    │           ├── fragments/
    │           │   ├── contactModal.html
    │           │   ├── deleteAlert.html
    │           │   ├── message.html
    │           │   └── navbar.html
    │           └── user/
    │               ├── addContact.html, contacts.html, updateContact.html
    │               ├── dashboard.html, profile.html
    │               └── sidebar.html, userNavbar.html
    └── test/java/com/connect/hub/
        ├── ConnectHubApplicationTests.java
        ├── controllers/
        │   ├── ContactControllerPaginationTest.java
        │   └── ContactControllerUpdateTest.java
        └── services/
            └── ContactServiceImplementationTest.java
```

---

## Prerequisites

Make sure the following are installed/available before running locally:

- **Java Development Kit (JDK) 25**
- **PostgreSQL** (running locally or accessible via JDBC)
- **Cloudinary Account** (Cloud Name, API Key, API Secret — needed for uploading contact photos)
- **Google & GitHub OAuth2 Credentials** *(optional, required if testing social sign-in)*
- **Node.js & npm** *(optional, only needed when editing Tailwind CSS templates and rebuilding `output.css`)*

---

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/to-abhinav/connect_hub-spring_boot.git
cd connect_hub-spring_boot
```

### 2. Create the PostgreSQL database

Open `psql` or pgAdmin and create the database expected by the default configuration:

```sql
CREATE DATABASE connect_hub;
```

Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`, so tables (`users`, `contact`, `social_link`, and element collections) will be created automatically on startup.

### 3. Configure `application.properties`

Update `src/main/resources/application.properties` with your own local database credentials, Cloudinary keys, and OAuth2 credentials (avoid committing personal secrets to version control):

```properties
spring.application.name=Connect-Hub
server.port=8081

# PostgreSQL Datasource
spring.datasource.url=jdbc:postgresql://localhost:5432/connect_hub
spring.datasource.username=<your-postgres-username>
spring.datasource.password=<your-postgres-password>

# JPA / Hibernate
spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update

spring.thymeleaf.servlet.produce-partial-output-while-processing=false

# OAuth2 - Google
spring.security.oauth2.client.registration.google.client-name=GOOGLE
spring.security.oauth2.client.registration.google.client-id=<your-google-client-id>
spring.security.oauth2.client.registration.google.client-secret=<your-google-client-secret>

# OAuth2 - GitHub
spring.security.oauth2.client.registration.github.client-id=<your-github-client-id>
spring.security.oauth2.client.registration.github.client-secret=<your-github-client-secret>

# Cloudinary
cloudinary.cloud-name=<your-cloudinary-cloud-name>
cloudinary.api-key=<your-cloudinary-api-key>
cloudinary.api-secret=<your-cloudinary-api-secret>

# Multipart Upload Limits
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=15MB
```

> [!TIP]
> Because the server runs on port **`8081`**, register these authorized redirect URIs when configuring OAuth2 providers:
> - **Google**: `http://localhost:8081/login/oauth2/code/google`
> - **GitHub**: `http://localhost:8081/login/oauth2/code/github`

### 4. (Optional) Rebuild Tailwind CSS

A compiled `src/main/resources/static/css/output.css` is already included. If you modify styles or HTML templates, install Node dev dependencies and run the Tailwind watcher:

```bash
npm install
npx tailwindcss -i src/main/resources/static/css/input.css -o src/main/resources/static/css/output.css --watch
```

### 5. Run the application

Using the included Maven Wrapper:

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd spring-boot:run
```

Once started, visit:
- Application home: **http://localhost:8081**
- Sign in page: **http://localhost:8081/login**
- Registration page: **http://localhost:8081/register**

---

## Configuration Reference

| Key / Constant | Default / Value | Purpose |
| :--- | :--- | :--- |
| `server.port` | `8081` | Embedded web server port |
| `spring.jpa.hibernate.ddl-auto` | `update` | Automatic schema creation/migration |
| `spring.servlet.multipart.max-file-size` | `10MB` | Maximum multipart file size accepted by Spring |
| `spring.servlet.multipart.max-request-size` | `15MB` | Maximum total multipart request payload |
| `AppConstants.USER_ROLE` | `ROLE_USER` | Default role assigned to newly registered/OAuth2 users |
| `AppConstants.CONTACT_IMAGE_WIDTH` | `500` | Cloudinary transformed avatar width (px) |
| `AppConstants.CONTACT_IMAGE_HEIGHT` | `500` | Cloudinary transformed avatar height (px) |
| `AppConstants.CONTACT_IMAGE_CROP` | `fill` | Cloudinary crop mode |

---

## Routes & API Endpoints

### Public Routes

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/` | Redirects to `/home` |
| `GET` | `/home` | Public landing page |
| `GET` | `/about` | About page |
| `GET` | `/services` | Services page |
| `GET` | `/login` | Sign-in page (`?error` and `?logout` status alerts) |
| `POST` | `/auth` | Spring Security form login handler (`email`, `password`) |
| `GET` | `/register` | Account registration page |
| `POST` | `/register-user` | Validates and registers a new user account |
| `GET` | `/oauth2/authorization/google` | Initiates Google OAuth2 login |
| `GET` | `/oauth2/authorization/github` | Initiates GitHub OAuth2 login |
| `POST` | `/logout` | Signs out and redirects to `/login?logout=true` |

### Authenticated User Routes (`/user/**`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/user/dashboard` | Personalized user dashboard |
| `GET` | `/user/profile` | Authenticated user profile view |
| `GET` | `/user/contacts` | Paginated, sortable, searchable contact list (`page`, `size`, `sortBy`, `direction`, `keyword`) |
| `GET` | `/user/contacts/add` | Renders the Add Contact form |
| `POST` | `/user/contacts/add` | Validates form, uploads optional photo to Cloudinary, saves contact |
| `GET` | `/user/contacts/update/{id}` | Renders Edit Contact form (enforces contact ownership; `403` otherwise) |
| `POST` | `/user/contacts/update/{id}` | Validates and updates contact details and optional new photo (`403` if not owner) |
| `GET` | `/user/contacts/delete/{id}` | Deletes contact by ID and redirects with a timed confirmation banner |

### REST API

| Method | Endpoint | Response | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/contacts/{contactId}` | `200 OK` (`Contact` JSON) | Fetches a contact's details to populate the quick-view modal |

---

## Validation Rules

### User Registration (`RegisterForm`)
- **Name**: Required (`@NotBlank`), minimum `3` characters.
- **Email**: Required (`@NotBlank`), valid email format (`@Email`), unique in `users` table.
- **Password**: Required (`@NotBlank`), minimum `7` characters on server validation (`minlength="8"` on form input, plus client-side match check with `confirmPassword`).
- **Phone**: Required (`@NotBlank`), `9` to `12` characters.
- **About**: Required (`@NotBlank`).

### Contact Creation & Update (`ContactForm` / `Contact`)
- **Name**: Required (`@NotBlank`).
- **Email**: Valid email format (`@Email`).
- **Phone Number**: Must match `^(\+91[- ]?)?[6-9]\d{9}$` (10-digit Indian mobile numbers starting with `6`–`9`, optional `+91` prefix).
- **Contact Image** (`@ValidFile`): Optional; when provided, must be `image/png` or `image/jpeg` and smaller than `2 MB`.

---

## Testing

The project includes unit and controller slice tests under `src/test/java/com/connect/hub/`:

- **`ContactControllerPaginationTest`**: Verifies windowed ellipsis page calculation (`buildPageNumbers`), empty states, search keyword trimming and parameter preservation, and out-of-range page fallback.
- **`ContactControllerUpdateTest`**: Verifies contact update form rendering, `403 Forbidden` ownership enforcement, field updates with/without new Cloudinary uploads, and validation error handling.
- **`ContactServiceImplementationTest`**: Verifies pagination bounds clamping, sorting direction handling, blank keyword fallback, and contact update behavior.
- **`ConnectHubApplicationTests`**: Spring Boot application context smoke test.

Run the test suite with:

```bash
# Linux / macOS
./mvnw test

# Windows
.\mvnw.cmd test
```

---

## Current Status & Roadmap

Features currently scaffolded in the repository and planned for future iterations:
- [ ] **User Profile Editing & Password Change**: Complete `user/profile.html` with live profile updates and password management (`ProfileForm`, `ChangePasswordForm`).
- [ ] **Multiple Social Links Management**: Surface CRUD UI for the `SocialLink` entity on contacts beyond Website and LinkedIn.
- [ ] **Password Reset & Additional Pages**: Implement handlers for `/forgot-password` and `/apps` links.
- [ ] **Externalized Secrets**: Move OAuth2 and Cloudinary credentials in `application.properties` to environment variables / `.env` injection.
- [ ] **Ownership Check on Delete & REST API**: Apply the same owner verification used in contact updates to `GET /user/contacts/delete/{id}` and `GET /api/contacts/{contactId}`.

---

## Author

**Abhinav Tomar** — [@to-abhinav](https://github.com/to-abhinav)
Repository: [connect_hub-spring_boot](https://github.com/to-abhinav/connect_hub-spring_boot)
