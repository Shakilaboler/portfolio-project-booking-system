> **Team project.** Built collaboratively during a training program. Team: [@fbwfresh](https://github.com/fbwfresh), [@josephychin](https://github.com/josephychin), [@acetaiji108](https://github.com/acetaiji108) and me. My contributions are the commits by [@Sboler](https://github.com/Sboler), my earlier GitHub account. Starter template provided by GitHub Classroom.

# Hustle Hospital Booking System

A REST service for a small clinic.
It stores doctors and patients and lets a patient book an appointment with a doctor.
Data lives in Amazon DynamoDB.
A set of plain HTML and JavaScript pages in `Frontend/` calls the API.

Author: Shakila Boler

## Tech stack

- Java 17
- Spring Boot 2.7 (web, validation, actuator)
- Spring Data DynamoDB
- JUnit 5, Mockito, AssertJ and Spring MockMvc for tests
- Gradle 8.10 (wrapper included)
- GitHub Actions for CI

## Version 2 upgrade

The original was a 2023 bootcamp capstone built on a course starter template.
Version 2 keeps the same REST endpoints and JSON field names, so the existing web pages still work.
It fixes real bugs, removes template leftovers and adds real tests.

### Bugs fixed

- **Updating a missing doctor crashed.** `PUT /doctor` threw a NullPointerException (HTTP 500). It now returns 404.
- **Updating a missing patient reported success.** `PUT /patient` returned 200 but saved nothing. It now returns 404.
- **The isActive flag could never change.** `PUT /doctor` ignored `isActive`. It is now applied when sent and kept when left out.
- **Deleting a missing doctor returned 400.** It now returns 404. The service no longer reads the doctor twice.
- **`GET /doctor/all` returned 201 Created** with a fake `Location` header. It now returns 200 OK.
- **Booking twice silently overwrote the first appointment.** Appointments are keyed by patient, so a second booking replaced the first with no warning. It now returns 409 Conflict. A new `DELETE /appointment/{patientId}` cancels a booking.
- **Appointments were booked for people who do not exist.** Booking now checks that the patient and the doctor exist (404) and that the doctor is active (409).
- **`findByDoctorId` looked up the wrong key.** It searched the patient-keyed table by doctor id, so it never found anything. It now filters on the doctor id. It is exposed as `GET /appointment/doctor/{doctorId}`.
- **Validation never ran.** The request classes had `@NotEmpty` annotations but the controllers did not use `@Valid`. Bad input now returns 400 with a clear message.
- **The doctor create request required a `doctorId`** that the server ignores and generates itself. That rule is gone.
- **Dates were free text.** "tomorrow" or "2023-02-30" were saved as a date of birth. Dates are now parsed with `java.time` in `YYYY-MM-DD` or `MM/DD/YYYY` form, saved as ISO dates, and checked: no future birth dates and no past appointments.
- **The appointment table key did not match the table definition.** The code used `patientId` while `Appointment.yaml` defines `PatientId`. They now match.
- **Doctor JSON could show both `isActive` and `active`.** The response is now a record with one `isActive` field.

### Modernized

- Java 8 to Java 17. Domain models and API models are records.
- The two DynamoDB client beans shared one name and relied on Spring silently skipping the second. Each now has an explicit, opposite condition.
- `GET /` now returns a small status object instead of an empty body.
- Services return `Optional` instead of `null`.
- One `@RestControllerAdvice` maps errors to 400, 404 and 409 with a JSON body: `status`, `error`, `message`.
- A `Clock` bean makes date rules testable.
- Spring Boot 2.6.3 to 2.7.18. Gradle 7.0.2 to 8.10.2.
- `./gradlew test` no longer needs Node, Yarn, Docker or DynamoDB. The frontend is bundled only with `-PwithFrontend`.
- Integration tests are opt-in with `-Pintegration`. They can use DynamoDB Local or Docker.

### Removed

- Starter template leftovers: the `Example*` classes and pages, empty scheduler and cache classes, the unused `Utilities` module, and the course build conventions in `buildSrc` (old SpotBugs, Checkstyle and Dagger setup that does not run on Gradle 8).
- Compiled `.class` files, duplicate "copy 2/3/4" files, `.DS_Store` files and a Yarn error log that had been committed.
- Springfox. It is no longer maintained and conflicts with Spring Boot 2.6 and later. Springdoc already serves the API docs.
- Spring Cloud AWS and the CloudWatch metrics export. They were tied to the course AWS account. Prometheus metrics remain at `/actuator/prometheus`.

### Still to do

- Spring Boot 3 is blocked by Spring Data DynamoDB, which has no Boot 3 release. A move to the AWS SDK v2 Enhanced Client would unblock it.
- An appointment is still keyed by patient, so a patient can hold one appointment at a time. A real clinic would key it by an appointment id.
- The frontend still uses webpack 4. It may need `NODE_OPTIONS=--openssl-legacy-provider` on new Node versions.
- The scripts in `buildScripts/` and the pipeline shell scripts target the original course AWS account. They are kept for reference only.

## API

| Method | Path | Result |
| --- | --- | --- |
| GET | `/doctor/all` | All doctors, sorted by name |
| GET | `/doctor/{doctorId}` | One doctor or 404 |
| POST | `/doctor` | Create a doctor. Body: `name`, `dob` |
| PUT | `/doctor` | Update. Body: `doctorId`, `name`, `dob`, optional `isActive` |
| DELETE | `/doctor/{doctorId}` | 204, or 404 |
| GET | `/patient/all` | All patients, sorted by name |
| GET | `/patient/{patientId}` | One patient or 404 |
| POST | `/patient` | Create a patient. Body: `name`, `dob`, `insurance` |
| PUT | `/patient` | Update. Body: `patientId`, `name`, `dob`, optional `insurance` |
| GET | `/appointment/all` | All appointments, soonest first |
| GET | `/appointment/{patientId}` | The patient's appointment or 404 |
| GET | `/appointment/doctor/{doctorId}` | A doctor's appointments |
| POST | `/appointment` | Book. Body: `patientId`, `doctorId`, `date`, optional `appointmentDescription` |
| DELETE | `/appointment/{patientId}` | Cancel. 204, or 404 |

Dates are accepted as `YYYY-MM-DD` or `MM/DD/YYYY` and returned as `YYYY-MM-DD`.
API docs are at `/swagger-ui.html` while the app runs.

## Build and test

You need JDK 17 or newer. Nothing else.

```bash
./gradlew test
```

This runs 79 unit tests: service rules with Mockito, controller tests with MockMvc, and date parsing.

### Integration tests

These run the full app against a real DynamoDB. Start DynamoDB Local on port 8000, then:

```bash
DYNAMODB_ENDPOINT=http://localhost:8000 ./gradlew :IntegrationTests:test -Pintegration
```

Without `DYNAMODB_ENDPOINT` they start a DynamoDB Local container with Docker.

## Run locally

1. Start DynamoDB Local on port 8000. With Docker: `./local-dynamodb.sh`. Without Docker, download the DynamoDB Local jar from AWS and run `java -jar DynamoDBLocal.jar -inMemory -port 8000`.
2. Start the app with the `local` profile on port 5001. Tables are created on startup.

```bash
export AWS_ACCESS_KEY_ID=local AWS_SECRET_ACCESS_KEY=local AWS_REGION=us-east-1
./gradlew :Application:bootRun
```

To bundle the web pages too (needs Node and Yarn): `./gradlew :Application:bootJar -PwithFrontend`.

On startup Spring Data DynamoDB logs a compatibility warning about the Spring Data version. It is expected. All endpoints were checked against DynamoDB Local.

## Sample run

```text
$ curl -s -X POST localhost:5001/doctor -H 'Content-Type: application/json' \
    -d '{"name":"Ann Lee","dob":"01/02/1980"}'
{"isActive":true,"doctorId":"9ed53a53-e67b-48ca-90d2-aa3700e4b276","name":"Ann Lee","dob":"1980-01-02"}

$ curl -s -X POST localhost:5001/patient -H 'Content-Type: application/json' \
    -d '{"name":"Sam Rivera","dob":"2001-07-04","insurance":"Aetna"}'
{"patientId":"ad11ebba-af75-4767-9bc5-6b3d875ed6ff","name":"Sam Rivera","dob":"2001-07-04","insurance":"Aetna"}

$ curl -s -w ' HTTP %{http_code}' -X POST localhost:5001/appointment -H 'Content-Type: application/json' \
    -d '{"patientId":"ad11ebba-...","doctorId":"9ed53a53-...","date":"2030-03-15","appointmentDescription":"Annual checkup"}'
{"patientId":"ad11ebba-...","doctorId":"9ed53a53-...","date":"2030-03-15","appointmentDescription":"Annual checkup"} HTTP 201

$ # The same booking again
{"status":409,"error":"Conflict","message":"Patient ad11ebba-... already has an appointment. Cancel it before booking a new one."} HTTP 409

$ curl -s -w ' HTTP %{http_code}' -X POST localhost:5001/patient -H 'Content-Type: application/json' \
    -d '{"name":"X","dob":"2023-02-30","insurance":"None"}'
{"status":400,"error":"Bad Request","message":"dob must be a valid date in YYYY-MM-DD or MM/DD/YYYY format. Got: \"2023-02-30\"."} HTTP 400
```

## Project layout

```text
Application/       Spring Boot service
  controller/      REST endpoints, request and response records, error handler
  service/         Business rules and date parsing
  repositories/    DynamoDB repositories and table records
IntegrationTests/  End-to-end tests against a real DynamoDB (opt-in)
Frontend/          HTML and JavaScript pages
```
