# EduConnect trainer TMS

## Project layout

The Maven project is `educonnect`.
   * `com.tms.model` holds domain objects;
   * `com.tms.view.ConsoleView` owns console input/output;
   * `com.tms.controller.EduConnectController` dispatches commands;
   * `GlobalExceptionHandler` is the single request error boundary;
   * `com.tms.service` owns business rules and multi-step writes;
   * `com.tms.dao` owns JDBC and row mapping.
   * `EduConnectApp` only wires these parts together.

## Requirements

- JDK 25 and MySQL 8.4 LTS.
- Maven 3.9 or newer.
- MySQL Connector/J and HikariCP are resolved by Maven from `pom.xml`.

## Database and application setup

From the Maven project root (`tms-application/educonnect`), open the MySQL client with `mysql -u root -p`. Enter the password at its prompt. In the MySQL client, type these commands in order:

```sql
CREATE DATABASE IF NOT EXISTS tms_db;
SOURCE sql/01_schema.sql
SOURCE sql/02_enrollment_procedure.sql
SOURCE sql/03_seed.sql
SOURCE sql/04_basic.sql
SOURCE sql/05_joins.sql
SOURCE sql/06_aggregation.sql
SOURCE sql/07_advanced.sql
SOURCE sql/08_json_windows_cte.sql
SOURCE sql/09_program_objects.sql
```

The seed and challenge scripts are intended to run **once** on an empty schema. Some challenge tasks insert/update rows and create program objects. For a clean replay, use a separate scratch database and adjust `USE tms_db` in copies of the scripts. Do not reset a database containing class work.

From the Maven project root (`tms-application/educonnect`), set these environment variables in the shell that launches Maven; supply the password locally and do not commit it:

```powershell
$env:TMS_JDBC_URL = 'jdbc:mysql://127.0.0.1:3306/tms_db'
$env:TMS_DB_USER = 'root'
$env:TMS_DB_PASSWORD = Read-Host 'MySQL password'
mvn -DskipTests package
mvn exec:java
```

The JDBC URL has a **single** `?` before query parameters if parameters are added. Credentials are separate environment variables. The console accepts `0` to exit, `1` through `5` for parameterized CRUD on the six case-study tables plus Batches, and `6` through `14` for business flows, analytics, and a concurrent read dashboard. Use `Table` names printed by the menu and exact column names from `EntityTable` for generic CRUD. Prefer the business-flow menu for enrollment, payment, lessons, and quiz actions; generic CRUD is for demonstrating database access and constraints.

The global console handler reports expected domain and input failures and returns to the menu. It logs database failures with their cause and reports a safe message. Unexpected runtime failures are logged and stop the menu to protect state. Startup configuration failures fail fast before the menu opens. Do not put passwords in logs or commits.

## Design and data integrity

The six official tables are Students, Instructors, Courses, Lessons, Enrollments and QuizResults. Batches, LessonCompletions and payment status are approved extensions needed to express capacity, actual lesson completion and payment-gated access. `BatchID` in Enrollments ties a seat to a batch. `sp_enroll_learner` locks the batch row and owns the enrollment transaction. Java calls it through `CallableStatement`; callers must not assume an outer Java rollback can undo its internal commit. `completeLesson` uses a separate Java-owned transaction for completion plus progress update. SQL constraints and foreign keys protect durable data, while service validation gives clearer messages.

The schema is normalized around independent students, instructors, courses, lessons, batches, enrollments, quiz results and completion events. `ProgressPercent` in Enrollments and `AvailableLessonCount` added by the SQL challenge are deliberate derived fields: they make reporting convenient but can drift when rows are changed outside the service. Recalculate or remove them before production use. Generic CRUD permits such direct changes for teaching purposes; use the service flows for invariant-preserving operations.

```mermaid
erDiagram
    Instructors ||--o{ Courses : teaches
    Courses ||--o{ Lessons : contains
    Courses ||--o{ Batches : scheduled_as
    Students ||--o{ Enrollments : makes
    Courses ||--o{ Enrollments : receives
    Batches ||--o{ Enrollments : assigns
    Students ||--o{ QuizResults : attempts
    Courses ||--o{ QuizResults : assesses
    Enrollments ||--o{ LessonCompletions : records
    Lessons ||--o{ LessonCompletions : completed_as
```
