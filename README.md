# Medical Store Management System

## Project Summary
The **Medical Store Management System** is a full-stack web application designed to streamline the day-to-day operations of a pharmacy. It provides comprehensive features for inventory management, sales processing (POS), purchase management, and user administration. The system distinguishes between **Admin** and **Pharmacist** roles, offering tailored dashboards and permissions for each.

Key functionalities include:
- **Dashboard**: Visual analytics of sales and profits (accessible to Admins and Pharmacists).
- **Inventory Management**: Add, update, delete, and search medicines. Filter by category.
- **Sales (POS)**: Efficient billing system with automatic invoice generation and print support. Handles customer management and duplicate processing.
- **Purchases**: specific modules for managing stock intake from suppliers.
- **User Management**: Role-based access control (RBAC) using JWT authentication.

## Tech Stack
- **Backend**: Java, Spring Boot, Spring Security (JWT), Spring Data JPA.
- **Frontend**: React.js, Vite, Tailwind CSS, Lucide React (Icons), Recharts (Visualization).
- **Database**: PostgreSQL.
- **Build Tools**: Maven (Backend), npm (Frontend).

---

## Setup Instructions

### 1. Prerequisites
Ensure you have the following installed on your system:
- **Java Development Kit (JDK) 17** or higher.
- **Node.js** (v16 or higher) and **npm**.
- **PostgreSQL** database server.
- **IDE** (VS Code, IntelliJ IDEA, or Eclipse).

### 2. Database Setup (PostgreSQL)
1. Open your PostgreSQL tool (pgAdmin or command line).
2. Create a new database named `medical_store`:
   ```sql
   CREATE DATABASE medical_store;
   ```
3. The application is configured to automatically create tables (`ddl-auto: update`). You do not need to run SQL scripts manually for schema creation.
4. **Important**: Configure your database credentials in the backend.
   - Open `src/main/resources/application.properties`.
   - Update `spring.datasource.username` and `spring.datasource.password` with your PostgreSQL credentials.

### 3. Backend Setup (Spring Boot)
1. Navigate to the project root directory.
2. Install dependencies and build the project:
   ```bash
   ./mvnw clean install
   ```
   (Or use your IDE's Maven import feature).
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
4. The backend server will start at `http://localhost:8080`.

### 4. Frontend Setup (React)
1. Navigate to the `frontend` directory:
   ```bash
   cd frontend
   ```
2. Install Node dependencies:
   ```bash
   npm install
   ```
3. Start the development server:
   ```bash
   npm run dev
   ```
4. The application will be accessible at `http://localhost:5173`.

---

## Usage Guide

### Default Roles
The system supports two primary roles. You may need to seed the database or register:
- **Admin**: Full access to all modules, including user management and sensitive reports.
- **Pharmacist**: Access to Sales, Inventory, and Dashboard visualizations.

### Common Flows
1. **Login**: Use your registered credentials to log in.
2. **Dashboard**: View high-level metrics and charts.
3. **Inventory**: Go to "Medicines" to add stock. Use the Search bar to find items by name or batch.
4. **Billing**: Go to "Sales". Select medicines, enter customer details (optional), and click "Checkout & Print Bill".

## Troubleshooting
- **Backend Fails to Start**: Check if PostgreSQL is running and credentials in `application.properties` are correct.
- **Frontend API Errors**: Ensure the backend is running on port 8080. Check browser console for CORS or connection refused errors.
- **Blank Page on Invoice**: Ensure your backend code is up-to-date (fixed Date serialization issues) and restart the backend.

---

**Developed by:** [Your Name/Team]
**Version:** 1.0.0
