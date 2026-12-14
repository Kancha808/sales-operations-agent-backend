# Sales Operations AI Agent

An intelligent sales management and analytics application built using Java, Spring Boot, React, and AI integration. The system helps sales teams analyze opportunities, monitor business performance, manage follow-ups, and create sales proposals.

## 1. Project Overview

The Sales Operations AI Agent is designed to simplify sales operations by combining backend business logic, sales data analysis, and AI-powered assistance.

Instead of manually checking sales records, users can work with opportunity data, review sales performance, manage follow-up activities, and generate proposal recommendations.

### Key Objectives

- Centralize sales opportunity information.
- Analyze deal values and sales performance.
- Track upcoming and overdue follow-ups.
- Create and manage follow-up change proposals.
- Detect invalid or conflicting business operations.
- Provide an AI-assisted interface for sales-related questions.
- Display business insights through an interactive dashboard.

## 2. Technology Stack

| Layer | Technology |
|---|---|
| Backend | Java 17 |
| Framework | Spring Boot 4.2.0 |
| REST APIs | Spring Web |
| Validation | Jakarta Bean Validation |
| Frontend | React.js |
| Frontend tooling | Vite |
| Styling | CSS |
| Data processing | Apache Commons CSV |
| AI integration | Spring AI, OpenAI |
| Build tool | Maven |
| Testing | JUnit 5, Mockito |
| API testing | Postman |
| Version control | Git, GitHub |

## 3. Main Features

### Dashboard
- Total sales opportunities.
- Deal value and sales performance.
- Sales analytics.
- Follow-up overview.
- Top customer accounts.
- Business performance charts.

### Opportunity Management
- Read sales records from CSV.
- View customer and opportunity information.
- Track deal stage and deal value.
- View sales owner and team information.
- Analyze individual opportunities.

### Follow-up Management
- Track customer follow-up dates.
- Identify overdue follow-ups.
- Manage follow-up activities.
- Maintain follow-up change history.

### Proposal Management
- Create follow-up change proposals.
- Validate opportunity records.
- Handle invalid opportunity IDs.
- Detect conflicting operations.
- Track proposal information and changes.

### AI Assistant
- Sales-related question answering.
- Opportunity information analysis.
- Sales operations assistance.
- Business insights based on available sales data.

*Live OpenAI responses require valid API credentials and completed Spring AI configuration.*

## 4. Project Architecture

```text
sales-operations-agent/
│
├── backend/
│   └── src/main/java/com/salesagent/
│       │
│       ├── controller/
│       ├── entity/
│       ├── dto/
│       ├── service/
│       ├── serviceimpl/
│       ├── repository/
│       ├── exception/
│       └── SalesOperationsAgentApplication.java
│
│   └── src/main/resources/
│       ├── application.properties
│       ├── sales_records.csv
│       ├── sales_playbook.txt
│       └── data_dictionary.txt
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── api.js
│   │   ├── data.js
│   │   └── App.jsx
│   │
│   └── package.json
│
└── README.md
```

*Adjust the directory names to match your actual repository structure.*

## 5. API Documentation

The backend exposes REST APIs for sales operations.

| API | HTTP Method | Purpose |
|---|---|---|
| `/api/sales` | GET | Retrieve sales records |
| `/api/sales/count` | GET | Retrieve sales record count |
| `/proposals` | POST | Create a follow-up change proposal |

Additional dashboard, analytics, follow-up, and proposal retrieval endpoints are part of the application development.

Check the corresponding controller classes for the exact endpoint paths and request formats.

## 6. Business Workflow

```text
Sales CSV Data
      |
      v
CSV Data Service
      |
      v
Opportunity Objects
      |
      v
Business Logic Layer
      |
      +------------------+
      |                  |
      v                  v
Sales Analytics    Follow-up Management
      |                  |
      v                  v
Dashboard          Proposal Management
      |                  |
      +---------+--------+
                |
                v
           React UI
                |
                v
        AI Assistant Layer
```

## 7. Error Handling and Validation

The project includes business-level validation and exception handling.

Examples:

- ResourceNotFoundException: Handles missing opportunity records.
- ConflictException: Handles conflicting business operations.
- Bean Validation: Validates incoming API requests.
- Invalid record IDs: Prevents operations on nonexistent opportunities.

## 8. Testing

The project uses JUnit 5 and Spring Boot testing support.

Testing scenarios include:

- Application context loading.
- Proposal creation.
- Invalid opportunity ID validation.
- Missing record handling.
- Conflict handling.
- Business service validation.

Run backend tests:

```bash
mvnw.cmd clean test
```

Build the application:

```bash
mvnw.cmd clean package
```

## 9. Installation and Setup

### Prerequisites

- Java 17 or later.
- Maven.
- Node.js and npm.
- IntelliJ IDEA or VS Code.
- Postman.

### Step 1: Clone Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### Step 2: Start Backend

```bash
cd sales-operations-agent
mvnw.cmd clean install
mvnw.cmd spring-boot:run
```

### Step 3: Start Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

### Step 4: Access Application

```text
Frontend: http://localhost:5173
Backend:  http://localhost:8080
```

### Step 5: Configure AI Integration

Add your OpenAI API key through an environment variable when enabling the Spring AI integration.

Never commit API keys or other secrets to GitHub.




## 10. Author

*Kanchan Wadode*

Full Stack Developer with AWS | Spring Boot | React | AI Integration

Project: Sales Operations AI Agent
