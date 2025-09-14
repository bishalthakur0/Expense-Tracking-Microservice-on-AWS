# Expense Tracking Microservice

This project is an Expense Tracking Microservice built with Spring Boot.

## Setup Instructions

### 1. Database Setup (MySQL)

Before running the application, you need to set up a MySQL database.

1.  **Install MySQL Server**: If you don't have MySQL installed, download and install it from the official MySQL website: [https://dev.mysql.com/downloads/mysql/](https://dev.mysql.com/downloads/mysql/)

2.  **Create Database**: Open your MySQL client (e.g., MySQL Workbench, command-line client) and create a new database named `expensetracker`.

    ```sql
    CREATE DATABASE expensetracker;
    ```

3.  **Configure Database Credentials**: Ensure the `application.properties` file (located in `src/main/resources/`) has the correct database credentials. By default, it's configured as:

    ```properties
    spring.datasource.url=jdbc:mysql://localhost:3306/expensetracker
    spring.datasource.username=root
    spring.datasource.password=password
    ```

    If your MySQL username or password is different, please update these values accordingly.

### 2. Build and Run the Application

1.  **Build the project**: Navigate to the project root directory in your terminal and run:

    ```bash
    mvn clean install
    ```

2.  **Run the application**: After a successful build, run the application using:

    ```bash
    mvn spring-boot:run
    ```

    The application should start on `http://localhost:8080`.

## API Endpoints

### User Management

*   **Register**: `POST /api/users/register`
    *   Body: `{ "username": "testuser", "password": "password" }`
*   **Login**: `POST /api/users/login`
    *   Body: `{ "username": "testuser", "password": "password" }`
    *   Returns JWT token in response body.

### Expense Management (Requires JWT in Authorization header: `Bearer <token>`)

*   **Add Expense**: `POST /api/expenses`
    *   Body: `{ "description": "Groceries", "amount": 50.0, "category": "Food", "date": "2023-01-15" }`
*   **Get All Expenses**: `GET /api/expenses`
*   **Get Expense by ID**: `GET /api/expenses/{id}`
*   **Update Expense**: `PUT /api/expenses/{id}`
    *   Body: `{ "description": "Groceries", "amount": 60.0, "category": "Food", "date": "2023-01-15" }`
*   **Delete Expense**: `DELETE /api/expenses/{id}`
*   **Filter Expenses by Date Range**: `GET /api/expenses/filter/date?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD`
*   **Filter Expenses by Category**: `GET /api/expenses/filter/category?category=Food`

### Reporting (Requires JWT in Authorization header: `Bearer <token>`)

*   **Total Expenses**: `GET /api/reports/total`
*   **Category Distribution**: `GET /api/reports/category-distribution`
*   **Daily Spending**: `GET /api/reports/daily-spending`
*   **All Expenses for Report**: `GET /api/reports/all-expenses`