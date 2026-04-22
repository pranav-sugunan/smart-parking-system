# Smart Parking System

A Java-based parking management application with web interface for users and administrators to manage vehicle parking sessions, payments, and slot availability.

## Project Overview

This project implements a complete parking management system with the following components:

- Backend: Java servlet-based application running on Tomcat
- Frontend: HTML/CSS web interface with responsive design
- Database: MySQL for persistent data storage
- Deployment: Automated shell script for building and deploying the WAR file

## Project Structure

```
parking-system/
├── backend/                 Java backend source code
│   ├── src/                 Source files organized by package
│   │   └── com/parking/     Main application package
│   │       ├── controller/  Request handlers (servlets)
│   │       ├── service/     Business logic layer
│   │       ├── dao/         Data access objects
│   │       ├── model/       Entity classes
│   │       ├── observer/    Event notification system
│   │       ├── exception/   Custom exceptions
│   │       └── util/        Utility classes
│   ├── sql/                 Database schema files
│   ├── resources/           Configuration files (db.properties)
│   ├── webapp/              Web application metadata
│   └── lib/                 External dependencies
├── frontend/                HTML and CSS files
│   ├── login.html           User login page
│   ├── user-dashboard.html  User parking management interface
│   ├── admin-dashboard.html Administrator dashboard
│   └── css/                 Stylesheet directory
└── deploy.sh               Automated deployment script

```

## Key Features

User Features:
- Register and login with authentication
- View available parking slots by type
- Start and end parking sessions
- View parking history
- Process payments for parking sessions

Admin Features:
- Monitor all parking slots and their occupancy
- View user and vehicle information
- Generate parking reports
- Manage slot configurations
- View payment records

## Technical Architecture

### Backend

The backend follows enterprise Java patterns:

Controllers handle HTTP requests and route them to appropriate services. Servlets process user actions like login, parking operations, and payments.

Services implement core business logic including parking session management, payment processing, and vehicle operations. Multiple implementations allow for flexible billing strategies and authentication methods.

DAOs provide database access for all entities. Abstract interfaces allow switching between different data storage implementations.

Models represent domain entities including users, vehicles, parking slots, sessions, and payments.

Observer pattern is used for real-time slot status notifications when vehicles enter or leave.

### Frontend

The interface uses standard HTML5 and CSS with no external frameworks. Layout is responsive and works on various screen sizes.

JavaScript handles form validation, async requests to the backend, and dynamic content updates.

Authentication state is maintained through session cookies managed by the server.

### Database

MySQL schema supports all application entities with proper relationships and constraints. Multiple schema versions track database evolution through project phases.

## Installation and Setup

### Prerequisites

- Java Development Kit (JDK 8 or later)
- Tomcat 9
- MySQL Server
- Linux/macOS with bash shell

### Database Setup

Create a MySQL database and run the schema:

```
mysql -u root -p < backend/sql/schema.sql
```

Update the database credentials in backend/resources/db.properties with your MySQL connection details.

### Building and Deploying

The deploy.sh script automates the entire build and deployment process:

```
./deploy.sh
```

This script will:
1. Compile all Java source files
2. Package the application into a WAR file
3. Stop the running Tomcat instance
4. Deploy the new WAR as the ROOT application
5. Start Tomcat and verify the deployment

### Accessing the Application

Once deployed, open your browser and navigate to:

```
http://localhost:8080
```

You will be presented with the login page. Use your configured credentials to access user or admin features.

## Running Tests

Smoke tests are included to verify basic functionality:

```
javac -cp "lib/mysql-connector.jar" Phase4SmokeTest.java
java -cp "lib/mysql-connector.jar:." Phase4SmokeTest
```

These tests verify core operations like parking sessions, payments, and user management without requiring manual UI interaction.

## Development Notes

### Adding New Features

Services can be extended by implementing the interface contracts. For example, different billing strategies can be added by implementing the BillingStrategy interface.

New database entities can be added by creating model classes and corresponding DAO implementations.

Frontend pages follow a consistent structure with form submission to servlets and JavaScript-based response handling.

### Database Schema Versions

The sql/ directory contains multiple schema files representing different project phases:
- schema.sql: Initial design
- schema_phase3.sql: Intermediate improvements
- schema_phase4.sql: Latest stable version

Migrate by running the appropriate schema file for your target version.

### Common Issues

If the application fails to start, check:
- Tomcat is installed at ~/tomcat9
- MySQL server is running
- Database credentials in db.properties are correct
- Port 8080 is available

If compilation fails, verify servlet-api.jar and mysql-connector.jar are in the lib/ directory.

## Architecture Patterns Used

Observer Pattern: Slot status changes trigger notifications to observers for real-time updates.

DAO Pattern: Data access is abstracted through interfaces, allowing different storage implementations.

Strategy Pattern: Billing calculations can use different rate strategies without changing core logic.

Singleton Pattern: Database connections use a singleton holder for safe instance management.

MVC Pattern: Controllers handle requests, services manage business logic, and views render responses.

## Future Enhancements

- Real-time slot availability updates via WebSocket
- Mobile app for iOS and Android
- Payment gateway integration for credit card processing
- Email notifications for payment reminders
- Advanced reporting and analytics
- API-based integration with external parking operators
