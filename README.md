# Smart Parking Lot Management System

A comprehensive Spring Boot application for managing parking lots with multiple floors, automatic spot allocation, fee calculation, and real-time availability tracking.

## 🚀 Features

### Core Functionality
- **Automatic Spot Allocation**: Intelligent assignment based on vehicle type (Motorcycle, Car, Bus)
- **Multi-Floor Support**: Manage parking lots with multiple floors
- **Real-Time Availability**: Live updates of spot availability
- **Flexible Fee Calculation**: Multiple pricing strategies (Hourly, Flat, Vehicle-based)
- **Payment Processing**: Support for different payment methods
- **Comprehensive Logging**: Detailed audit trails and performance monitoring

### Technical Features
- **Optimistic Locking**: Concurrent access control with version management
- **Strategy Pattern**: Pluggable allocation and fee calculation algorithms
- **RESTful API**: Clean REST endpoints for all operations
- **Database Integration**: JPA/Hibernate with H2 database
- **Structured Logging**: JSON-formatted logs with request tracing
- **Exception Handling**: Comprehensive error handling and user-friendly responses

### Class Diagram

<img width="7959" height="3626" alt="image" src="https://github.com/user-attachments/assets/25a9126a-a1c4-481e-a23b-0446844e503e" />


## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+ or Gradle 7.0+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## 🛠️ Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd smart-parking-lot
```

### 2. Build the Project
```bash
# Using Gradle (recommended)
./gradlew build

# Using Maven
mvn clean install
```

### 3. Run the Application
```bash
# Using Gradle
./gradlew bootRun

# Using Maven
mvn spring-boot:run

# Or run the JAR file
java -jar build/libs/smart-parking-lot-0.0.1-SNAPSHOT.jar
```

### 4. Access the Application
- **Application**: http://localhost:8080
- **H2 Database Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:parkingLot`
  - Username: `user`
  - Password: `password`

## 🏗️ Project Structure

```
src/
├── main/
│   ├── java/com/nexacraft/smart/parking/lot/
│   │   ├── config/                 # Configuration classes
│   │   ├── controller/             # REST controllers
│   │   ├── entity/                 # JPA entities
│   │   ├── exception/              # Custom exceptions
│   │   ├── repository/             # Data access layer
│   │   ├── service/                # Business logic
│   │   └── stategy/                # Strategy pattern implementations
│   │       ├── allocation/         # Spot allocation strategies
│   │       ├── fee/                # Fee calculation strategies
│   │       └── payment_processor/  # Payment processing strategies
│   └── resources/
│       ├── application.properties  # Application configuration
│       └── logback-spring.xml      # Logging configuration
└── test/                          # Test classes
```

## 🔧 Configuration

### Application Properties
```properties
# Application Configuration
spring.application.name=smart-parking-lot
allocation.strategy=RandomAllocation

# Database Configuration
spring.datasource.url=jdbc:h2:mem:parkingLot
spring.datasource.username=user
spring.datasource.password=password
spring.h2.console.enabled=true

# Logging Configuration
logging.level.com.nexacraft.smart.parking.lot=INFO
logging.level.org.hibernate.SQL=DEBUG
```

### Strategy Configuration
- **Allocation Strategy**: `RandomAllocation` or `FirstComeFirstServe`
- **Fee Strategy**: `hourlyFee`, `flatFee`, or `vehicleFee`
- **Payment Processor**: `cardProcessor` or `cashProcessor`

## 📚 API Documentation

### Base URL
```
http://localhost:8080/v1
```

### Endpoints

#### Parking Lot Management
```bash
# Create a parking lot
POST /v1/lots
Content-Type: application/json
{
  "name": "Downtown Parking",
  "address": "123 Main St"
}

# Register floors to a parking lot
POST /v1/lots/register/{lotId}
Content-Type: application/json
[
  {
    "isUnderMaintenance": false,
    "isFull": false
  }
]

# Register spots to a floor
POST /v1/spots/register/{floorId}
Content-Type: application/json
[
  {
    "spotType": "Car",
    "isUnderMaintenance": false,
    "isOccupied": false
  }
]
```

#### Vehicle Operations
```bash
# Add vehicles
POST /v1/vehicles
Content-Type: application/json
[
  {
    "vehicleType": "Car",
    "vehicleNumber": "ABC123"
  }
]

# Get all vehicles
GET /v1/Vehicles
```

#### Parking Operations
```bash
# Vehicle entry
POST /v1/entry/{lotId}
Content-Type: application/json
{
  "vehicleId": 1
}

# Vehicle exit
POST /v1/exit/{ticketId}
```

### Example API Usage

#### 1. Setup Parking Lot
```bash
# 1. Create parking lot
curl -X POST http://localhost:8080/v1/lots \
  -H "Content-Type: application/json" \
  -d '{"name": "Mall Parking", "address": "456 Shopping Ave"}'

# 2. Add floors (assuming lotId=1)
curl -X POST http://localhost:8080/v1/lots/register/1 \
  -H "Content-Type: application/json" \
  -d '[{"isUnderMaintenance": false, "isFull": false}]'

# 3. Add spots (assuming floorId=1)
curl -X POST http://localhost:8080/v1/spots/register/1 \
  -H "Content-Type: application/json" \
  -d '[{"spotType": "Car", "isUnderMaintenance": false, "isOccupied": false}]'
```

#### 2. Vehicle Entry/Exit Flow
```bash
# 1. Add vehicle
curl -X POST http://localhost:8080/v1/vehicles \
  -H "Content-Type: application/json" \
  -d '[{"vehicleType": "Car", "vehicleNumber": "XYZ789"}]'

# 2. Vehicle entry (assuming lotId=1, vehicleId=1)
curl -X POST http://localhost:8080/v1/entry/1 \
  -H "Content-Type: application/json" \
  -d '{"vehicleId": 1}'

# 3. Vehicle exit (assuming ticketId=1)
curl -X POST http://localhost:8080/v1/exit/1
```

## 🧪 Testing

### Running Tests
```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests SmartParkingLotApplicationTests

# Generate test report
./gradlew test jacocoTestReport
```

### Test Coverage
The project includes comprehensive test coverage:

#### Unit Tests
- **Service Layer Tests**: Business logic validation
- **Repository Tests**: Data access layer testing
- **Strategy Tests**: Algorithm validation
- **Controller Tests**: API endpoint testing

#### Integration Tests
- **End-to-End Workflows**: Complete parking scenarios
- **Database Integration**: JPA/Hibernate testing
- **Concurrent Access**: Multi-threaded operations

#### Test Scenarios Covered
```java
// Example test scenarios
@Test
void shouldAllocateSpotForVehicle() {
    // Test spot allocation logic
}

@Test
void shouldCalculateFeeCorrectly() {
    // Test fee calculation strategies
}

@Test
void shouldHandleConcurrentAccess() {
    // Test optimistic locking
}

@Test
void shouldProcessPaymentSuccessfully() {
    // Test payment processing
}
```

### Test Reports
- **Coverage Report**: `build/reports/jacoco/test/html/index.html`
- **Test Results**: `build/reports/tests/test/index.html`

## 📊 Monitoring & Logging

### Log Files
- **Application Logs**: `logs/smart-parking-lot.log`
- **Audit Logs**: `logs/audit.log`
- **Error Logs**: `logs/error.log`

### Log Levels
- **INFO**: Business operations and key events
- **DEBUG**: Detailed operation flow and performance metrics
- **WARN**: Non-critical issues and missing data
- **ERROR**: Exceptions and system failures

### Monitoring Features
- **Request Tracing**: Unique request IDs for tracking
- **Performance Metrics**: Operation timing and throughput
- **Audit Trail**: Complete business event logging
- **Error Tracking**: Comprehensive exception handling

## 🔒 Concurrency & Performance

### Optimistic Locking
- **Version Management**: Automatic conflict detection
- **Retry Mechanism**: Automatic retry with exponential backoff
- **Data Consistency**: Prevents concurrent modification issues

### Performance Features
- **Database Optimization**: Efficient queries and indexing
- **Caching**: Strategy pattern for reusable components
- **Connection Pooling**: Optimized database connections

## 🚀 Deployment

### Production Configuration
```properties
# Production database
spring.datasource.url=jdbc:postgresql://localhost:5432/parking_lot
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# Logging
logging.level.com.nexacraft.smart.parking.lot=WARN
logging.file.name=/var/log/smart-parking-lot/application.log
```

### Docker Deployment
```dockerfile
FROM openjdk:17-jre-slim
COPY build/libs/smart-parking-lot-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the documentation in `/docs`
- Review the test cases for usage examples

## 🔄 Version History

- **v1.0.0**: Initial release with basic parking management
- **v1.1.0**: Enhanced with strategy patterns and payment processing
