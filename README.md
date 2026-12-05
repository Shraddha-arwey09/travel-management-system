# Travel Management System

## Project Overview
The Travel Management System is a backend REST API application developed using Java and Spring Boot.

It allows users to search for flights, create and manage flight bookings, and securely access APIs using JWT authentication and role-based authorization.

## Technologies Used
- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT (JSON Web Token)
- MySQL
- Maven
- Postman
- Git and GitHub

## Features

### 1. User Authentication
- User registration and login
- Password encryption using BCrypt
- JWT-based authentication
- Role-based authorization with USER and ADMIN roles

### 2. Flight Management
- Add new flights
- View all available flights
- Search flights by source, destination, and departure date
- Retrieve flight details by ID
- Update flight information
- Delete flights

### 3. Booking Management
- Create flight bookings
- View booking details
- Update bookings
- Cancel bookings
- Automatically update available seats
- Calculate total booking price
- Restrict users to accessing their own bookings

## Role-Based Access

| Operation | USER | ADMIN |
|---|---|---|
| View flights | Yes | Yes |
| Add flights | No | Yes |
| Update flights | No | Yes |
| Delete flights | No | Yes |
| Access booking APIs | Yes | Yes |

## API Endpoints

### Authentication
| Method | Endpoint |
|---|---|
| POST | `/api/auth/register` |
| POST | `/api/auth/login` |

### Flights
| Method | Endpoint |
|---|---|
| POST | `/api/flights` |
| GET | `/api/flights` |
| GET | `/api/flights/{id}` |
| GET | `/api/flights/search` |
| PUT | `/api/flights/{id}` |
| DELETE | `/api/flights/{id}` |

### Bookings
| Method | Endpoint |
|---|---|
| POST | `/api/bookings` |
| GET | `/api/bookings` |
| GET | `/api/bookings/{id}` |
| PUT | `/api/bookings/{id}` |
| PUT | `/api/bookings/{id}/cancel` |
| DELETE | `/api/bookings/{id}` |

## Database
MySQL is used to store:
- User information
- Flight information
- Booking information

## How to Run the Project

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Configure the MySQL database.
4. Set the required database credentials.
5. Configure the `JWT_SECRET` environment variable.
6. Run the Spring Boot application.
7. Test the REST APIs using Postman.

## Security
- Passwords are stored using BCrypt encryption.
- Protected endpoints require a valid JWT token.
- Access is controlled through USER and ADMIN roles.
- Users can access only their own bookings.

## Future Enhancements
- Frontend integration
- Online payment integration
- Email booking confirmations
- Booking history and reports


## API Documentation – Swagger

This project uses Swagger UI (OpenAPI) to document and test REST APIs.

### Access Swagger UI

Start the Spring Boot application and open:

http://localhost:8080/swagger-ui/index.html

OpenAPI JSON documentation:

http://localhost:8080/v3/api-docs

### Authentication using JWT

1. Register a new user using `POST /api/auth/register`.
2. Login using `POST /api/auth/login`.
3. Copy the JWT token from the login response.
4. Click the **Authorize** button in Swagger UI.
5. Paste your JWT token and click Authorize.
6. You can now access protected APIs based on your assigned role.

### API Modules

- **Authentication:** User registration and login.
- **Flight Management:** Create, view, update, delete and search flights.
- **Booking Management:** Create, view, update and cancel bookings.

### Role-Based Access

| Role | Permissions |
|---|---|
| USER | View flights and manage own bookings |
| ADMIN | Manage flights and access booking APIs |

### Testing

The project includes JUnit and Mockito tests for service and controller layers.

Run all tests using Maven:

```bash
mvn test
```
