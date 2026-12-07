# Privacy-First Community Reporting App

A privacy-focused web application that enables residents
to report community and municipal issues without mandatory
registration or disclosure of personal information.

The platform provides anonymous reporting, private complaint
tracking, secure administrator access, two-way communication,
and automated complaint lifecycle management.

## Overview

Traditional community reporting systems often require residents
to create accounts or provide personal information before
submitting complaints.

The Privacy-First Community Reporting App addresses this
problem by allowing residents to report issues anonymously
while maintaining communication with administrators through
unique private tracking codes.

The system is designed around data minimization, accessibility,
security, and automated data retention.

## Key Features

### Resident Portal

- Anonymous complaint submission
- Multiple complaint categories
- Custom complaint categories
- Location and description entry
- Optional photo attachments
- Unique private tracking codes
- Real-time status lookup
- Two-way communication with administrators
- Administrator message count indicator
- Optional email notifications
- Submission confirmation emails

### Administrator Portal

- Password-protected administrator access
- Centralized complaint management dashboard
- Complaint statistics and status summaries
- Complaint status management
- Secure photo attachment viewing
- Communication with anonymous residents

### Automated Complaint Management

- Automatic deletion of resolved complaints after 30 days
- Automatic renewal of unresolved complaints every 30 days
- Duplicate complaint detection
- Cascading deletion of associated records
- Scheduled database maintenance

## Privacy and Security

Privacy is a central design principle of the application.

The following mechanisms are implemented:

| Mechanism | Purpose |
|---|---|
| Anonymous reporting | Eliminates mandatory resident registration |
| UUID tracking codes | Enables private complaint access |
| Optional email collection | Minimizes personal data collection |
| BCrypt password hashing | Protects stored administrator passwords |
| Spring Security | Controls access to protected resources |
| CSRF protection | Prevents unauthorized cross-site requests |
| Parameterized SQL queries | Reduces SQL injection risks |
| Image re-encoding | Removes original embedded image metadata |
| Server-side validation | Rejects invalid submissions |
| Honeypot protection | Detects basic automated spam submissions |
| Duplicate detection | Reduces repeated unresolved complaints |
| Automated data retention | Limits unnecessary data storage |
| Environment variables | Keeps credentials outside source code |

Residents are not required to provide their name,
telephone number, or email address.

Optional email addresses are not displayed on the
administrator dashboard.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend development |
| Spring Boot | Application framework |
| Spring MVC | HTTP request handling |
| Spring Security | Authentication and authorization |
| Spring JDBC | Database connectivity |
| SQLite | Persistent data storage |
| Thymeleaf | Server-side HTML rendering |
| HTML5 | Frontend structure |
| CSS3 | User interface styling |
| JavaScript | Client-side functionality |
| Apache Tomcat | Embedded web server |
| Maven | Build and dependency management |
| JUnit | Automated testing |
| Mockito | Mock-based testing |
| Gmail SMTP | Email notifications |
| Git and GitHub | Version control |

## System Architecture

The application follows a client-server architecture
with a layered backend design.

```text
          Resident / Administrator
                     |
                Web Browser
                     |
               HTTP Requests
                     |
              Embedded Tomcat
                     |
          Spring Security Filters
                     |
           Spring MVC Controllers
                     |
                Service Layer
                     |
              Repository Layer
                     |
               SQLite Database
```

The architecture separates presentation, business logic,
and database operations to improve maintainability and
testability.

Additional components include:

- Email service for optional notifications
- Scheduled tasks for complaint lifecycle management
- Photo processing service for image validation and sanitization

## Complaint Lifecycle

```text
Complaint Submission
         |
   Input Validation
         |
   Database Storage
         |
 Tracking Code Generation
         |
       PENDING
         |
    Administrator Review
         |
     IN_PROGRESS
         |
      RESOLVED
         |
  30-Day Retention Period
         |
   Automatic Deletion
```

Unresolved complaints are renewed every 30 days while
retaining their original complaint ID and tracking code.

Administrators may update complaint statuses as necessary,
including reopening previously resolved complaints.

## Database Design

The application uses six relational database tables.

| Table | Description |
|---|---|
| complaints | Stores complaint details and statuses |
| complaint_tracking | Stores private tracking codes and optional emails |
| complaint_renewals | Maintains complaint renewal information |
| admins | Stores administrator usernames and password hashes |
| photos | Stores sanitized image attachments |
| complaint_messages | Stores resident and administrator messages |

Foreign key constraints maintain relationships between
records.

Cascading deletion automatically removes associated tracking
information, renewal records, photos, and messages when
a complaint is deleted.

## Anonymous Communication

Residents and administrators can communicate without
requiring residents to create an account.

Residents access their complaint conversation using
their private tracking code.

The communication system supports:

- Administrator messages
- Anonymous resident replies
- Persistent conversation history
- Administrator message count indicators
- Optional email notifications for new administrator messages
- Automatic deletion of conversations with expired complaints

Tracking codes must be kept confidential because possession
of a valid code grants access to its associated conversation.

## Photo Uploads

The application supports optional photo attachments
to provide additional evidence of reported issues.

Upload restrictions include:

- Maximum of five images per complaint
- Maximum file size of 5 MB per image
- JPEG and PNG formats
- Maximum image dimensions of 5000 x 5000 pixels
- Server-side image validation
- Image re-encoding to remove original embedded metadata

Sanitized images are stored directly in the SQLite database.

Residents are encouraged to avoid uploading photographs
containing faces, vehicle registration plates, or other
identifiable information.

## Email Notifications

Email notifications are optional and are not required
to submit or track complaints.

The application supports three notification types:

1. Complaint submission confirmation with a tracking code
2. Complaint status update notification
3. New administrator message notification

Email delivery is handled through Gmail SMTP.

Email delivery failures are handled without preventing
the core complaint reporting functionality from operating.

## Installation and Setup

### Prerequisites

- Java Development Kit 21
- Git
- Internet connection for initial dependency downloads
- Gmail account and App Password for optional email delivery

Maven is provided through the Maven Wrapper included
in the repository.

### Clone the Repository

```bash
git clone https://github.com/sigdelshashwat-cmyk/privacy-first-community-reporting.git
cd privacy-first-community-reporting
```

Repository access is required if the repository is private.

### Configure Administrator Credentials

For the first application startup, an administrator
password must be configured.

On macOS using zsh:

```bash
read -s "ADMIN_PASSWORD?Enter administrator password: "
export ADMIN_PASSWORD
```

The default administrator username is:

```text
admin
```

The password is hashed using BCrypt before being stored
in the database.

The administrator account persists across application
restarts.

### Configure Email Notifications (Optional)

On macOS using zsh:

```bash
export SMTP_USERNAME="your-email@gmail.com"

read -s "SMTP_PASSWORD?Enter Gmail App Password: "
export SMTP_PASSWORD
```

Email credentials must never be committed to the repository.

The application can operate without email configuration.

### Start the Application

```bash
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Djava.awt.headless=true"
```

### Access the Application

Resident portal:

```text
http://localhost:8080
```

Complaint tracking:

```text
http://localhost:8080/track
```

Administrator dashboard:

```text
http://localhost:8080/admin
```

The application is configured to run locally on port 8080.

## Project Structure

```text
reporting/
|
|-- src/
|   |-- main/
|   |   |-- java/com/community/reporting/
|   |   |-- resources/
|   |       |-- templates/
|   |       |-- static/css/
|   |       |-- application.properties
|   |       |-- schema.sql
|   |
|   |-- test/
|       |-- java/com/community/reporting/
|
|-- .mvn/
|-- .gitignore
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
|-- README.md
```

The backend includes controllers, services, repositories,
domain models, security configuration, and scheduled tasks.

## Automated Testing

The project includes 68 automated tests covering business
logic, database operations, security, image processing,
communication, and email functionality.

| Test Class | Number of Tests |
|---|---:|
| ComplaintTest | 2 |
| ComplaintServiceTest | 3 |
| ComplaintControllerTest | 15 |
| ComplaintRepositoryTest | 7 |
| HomeControllerTest | 1 |
| ReportingApplicationTests | 1 |
| PhotoServiceTest | 8 |
| PhotoRepositoryTest | 5 |
| SecurityTest | 9 |
| ComplaintMessageServiceTest | 10 |
| EmailServiceTest | 7 |
| **Total** | **68** |

### Testing Coverage

- Complaint submission and validation
- Duplicate complaint prevention
- Complaint status management
- Tracking code validation
- Database persistence
- Automated complaint deletion
- Unresolved complaint renewal
- Authentication and authorization
- CSRF protection
- Photo upload validation
- Image metadata removal
- Anonymous communication
- Conversation isolation
- Administrator message counting
- Cascading record deletion
- Email generation
- Email delivery failure handling

### Run the Tests

```bash
./mvnw test -Djava.awt.headless=true
```

Database integration tests use isolated test databases
to protect application data.

Email unit tests use Mockito to simulate email delivery
without sending actual emails.

## Current Limitations

The application is currently a locally hosted prototype
and has not been deployed to a production environment.

Known limitations include:

- Production HTTPS deployment is not implemented.
- SQLite has limited scalability for high-concurrency use.
- Basic spam protection cannot prevent all automated submissions.
- Duplicate detection does not identify semantic similarity.
- Email ownership is not independently verified.
- Tracking codes act as bearer credentials.
- Image metadata removal does not anonymize visible content.
- Database deletion does not guarantee forensic data erasure.
- External email providers may retain previously sent emails.
- Failed email notifications are not automatically retried.
- Administrator access currently uses a single administrative role.
- Messaging endpoints require additional automated
  authorization coverage.

## Future Improvements

- Production deployment with HTTPS
- Advanced spam detection
- Request rate limiting
- Email ownership verification
- Semantic duplicate complaint detection
- Multiple administrator roles and permissions
- Automated image anonymization
- Geographic information system integration
- Scalable production database integration
- Improved accessibility
- Complaint analytics and reporting
- Asynchronous email delivery and retry mechanisms

## Project Status

Core application development is complete.

The application provides a functional prototype for
privacy-focused community reporting, anonymous communication,
secure complaint management, and automated data retention.

Further improvements will focus on production readiness,
scalability, accessibility, and security hardening.