# Calendar Application

A feature-rich desktop calendar application built with Java Swing that allows users to manage events, tasks, and appointments with support for iCalendar (.ics) format.

## Screenshots

### Main Application Window
<!-- Add screenshot of the main calendar view here -->
![Main Calendar View](screenshots/main-view.png)

### Event View
<!-- Add screenshot of event creation/management here -->
![Event View](screenshots/events.png)


## Prerequisites

Before running this application, ensure you have the following installed:

- **Java Development Kit (JDK) 17** or higher
  - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/)
  - Verify installation: `java -version`
  
- **Apache Maven 3.x** or higher
  - Download from [Maven Official Site](https://maven.apache.org/download.cgi)
  - Verify installation: `mvn -version`

## Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/KDim67/Calendar.git
   ```

2. **Build the project with Maven**
   ```bash
   mvn clean package
   ```

   This will:
   - Compile the source code
   - Package the application into a JAR file
   - Copy all dependencies to `target/lib/`

## How to Run

### Option 1: Run the JAR file directly

After building the project, run:

```bash
java -jar target/Calendar-1.0-SNAPSHOT.jar
```

### Option 2: Run with dependencies

```bash
java -cp "target/Calendar-1.0-SNAPSHOT.jar;target/lib/*" org.example.CalendarApp
```



## Dependencies

This project uses the following main dependencies:

- **ical4j (4.0.0-rc1)**: iCalendar format support for reading and writing .ics files
- **Logback (1.2.3)**: Logging framework
- **SLF4J (1.7.31)**: Logging facade
- **Commons Libraries**: Various Apache Commons utilities
  - commons-lang3
  - commons-collections4
  - commons-codec
  - commons-validator

All dependencies are managed through Maven and will be automatically downloaded during the build process.
