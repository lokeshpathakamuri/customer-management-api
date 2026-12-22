# customer-management-api
Spring Boot project to learn GitHub Copilot and Cloud Agent

Spring boot Annotations we have used in our porject:
@Valid : it will trigger the validation rules which we have in DTO/POJO classes.
@RequestBody : converts Json request into Java Object
@GetMapping : Maps HTTP GET requests to controller methods
@PostMapping : to create the object or customers
@PutMapping : to update the record
@DeleteMapping : to delete the records
@PathVariable : Extracts values from URL paths
@Transactional: Manages database transaction boundaries
@Entity : tell JPA that this Java class represents a database entity
@Table : represents which database table this entity maps to
@Column : Specifies how a Java field maps to a database column and its constraints.
@Id : Identifies the primary key of the database table.
@GeneratedValue : ells JPA how the primary key should be generated
@PrePersist : executes before a new entity is inserted into the database
@PreUpdate : This executes before JPA updates an existing entity in the database

# Customer Management Application

A full-stack Customer Management application built using **Java, Spring Boot, React and Vite**.

The application provides REST APIs for managing customer records and a React-based frontend to interact with those APIs.

## Tech Stack

### Backend
- Java 21
- Spring Boot 4.1.3
- Spring Data JPA
- Hibernate
- H2 Database
- Maven
- JUnit 5 and Mockito

### Frontend
- React
- JavaScript
- Vite
- HTML5 and CSS3
- Fetch API

## Features

### Backend
- Create a customer
- Retrieve all customers
- Retrieve a customer by ID
- Update customer details
- Delete a customer
- Request validation
- Centralized exception handling
- Unit and integration tests

### Frontend
- View all customers
- Create a new customer
- Update existing customer details
- Form validation and error feedback
- Loading and success messages
- Integration with Spring Boot REST APIs

## Project Structure

```text
customer-management-api/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/lokesh/customermanagement/
│   └── test/
│
├── frontend/
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── styles/
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Prerequisites

Make sure the following are installed:

- Java 21
- Node.js and npm
- Git

Maven is not required separately because the project includes the Maven Wrapper.

## Running the Backend

1. Clone the repository:

```bash
git clone https://github.com/lokeshpathakamuri/customer-management-api.git
```

2. Navigate to the project root:

```bash
cd customer-management-api
```

3. Run the Spring Boot application.

**Windows PowerShell:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

The backend starts at:

```text
http://localhost:8080
```

## Running the Frontend

Open another terminal and navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the Vite development server:

```bash
npm run dev
```

The frontend is available at:

```text
http://localhost:5173
```

The Vite development server proxies `/api` requests to the Spring Boot backend running on port `8080`.

Make sure the backend is running before using the frontend.

## REST API Endpoints

Base URL: `/api/customers`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/customers` | Create a customer |
| GET | `/api/customers` | Retrieve all customers |
| GET | `/api/customers/{id}` | Retrieve a customer by ID |
| PUT | `/api/customers/{id}` | Update a customer |
| DELETE | `/api/customers/{id}` | Delete a customer |

## Running Backend Tests

**Windows PowerShell:**

```powershell
.\mvnw.cmd test
```

**Linux / macOS:**

```bash
./mvnw test
```

## Architecture

The application follows a layered backend architecture:

```text
React Frontend
      |
      | HTTP / JSON
      |
Spring Boot REST Controller
      |
Service Layer
      |
Repository Layer
      |
H2 Database
```

The frontend communicates with the backend through REST APIs using the Fetch API.

## Author

**Lokesh Pathakamuri**

GitHub: https://github.com/lokeshpathakamuri