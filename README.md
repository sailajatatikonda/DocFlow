# DocFlow – Document Verification and Approval System

## Project Overview

DocFlow is a Java Full Stack web application designed to simplify document submission, verification, and approval processes. It allows users to upload documents and track their verification status. Reviewers can access submitted documents and approve, reject, or request corrections with remarks.

The application provides separate functionalities for users and reviewers, ensuring secure document management through role-based access control.

## Technologies Used

**Frontend**
- HTML
- CSS
- JavaScript

**Backend**
- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- REST APIs
- Maven

**Database**
- MySQL

## Main Features

### User
- Register and log in securely.
- Upload documents in PDF, JPG, JPEG, and PNG formats.
- View uploaded documents.
- Track document verification status.
- View reviewer remarks.
- Resubmit documents when corrections are requested.

### Reviewer
- Log in through reviewer credentials.
- View submitted documents.
- View uploaded document files.
- Approve documents.
- Reject documents with remarks.
- Request corrections with instructions.

## Document Status

- **PENDING** – Document is waiting for verification.
- **APPROVED** – Document has been approved.
- **REJECTED** – Document has been rejected.
- **CORRECTION_REQUIRED** – User needs to submit a corrected document.

## Project Structure

```text
DocFlow/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/docflow/backend/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   └── service/
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── static/
│   │   │       └── application.properties
│   │   │
│   │   └── test/
│   │
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── .gitignore
└── README.md
```

## Running the Project Locally

### Backend

1. Install Java 21 and MySQL.
2. Create a MySQL database named `docflow_db`.
3. Configure the database username and password in your local environment.
4. Set the `DB_PASSWORD` environment variable.
5. Open the backend folder in PowerShell.
6. Run:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend URL: `http://localhost:8080`

The frontend is served by Spring Boot, so a separate frontend server is not required.

## Security

- Session-based authentication.
- Role-based authorization for users and reviewers.
- Password hashing using BCrypt.
- Document ownership validation.
- File extension and signature validation.
- Configured file upload size restrictions.

## Future Enhancements

- Email notifications for document status updates.
- Advanced document validation.
- Cloud-based document storage.
- Document download functionality.
- Improved reporting and analytics.

## Author

**TATIKONDA SAILAJA**

B.Tech – Computer Science and Engineering

Pragati Engineering College