# Pokédex

A retro-styled Java desktop application for managing Pokémon data. The project was built with Java Swing in NetBeans and uses Microsoft SQL Server as the database backend.

The application includes user authentication, role-based admin actions, Pokémon CRUD functionality, type/weakness/ability management, image handling, RSS feed loading, and XML export.

## Repository description

Retro Java Swing Pokédex with SQL Server database, authentication, admin CRUD, RSS feed import, image handling, and XML export.

## Features

- User registration and login
- Password hashing with SHA-256
- Role-based access control for admin features
- Add, edit, delete, and view Pokémon
- Assign Pokémon types, weaknesses, abilities, category, legendary status, and image
- Pokémon image preview and drag-and-drop image import
- Ability management
- RSS feed import from a Pokémon news feed
- RSS feed list with local image caching
- XML export for Pokémon data
- Retro-themed Swing interface
- Background music and sound effects with mute option

## Tech stack

- Java
- Java Swing
- Maven
- Microsoft SQL Server
- SQL Server Management Studio
- JDBC
- JAXB
- RSS/XML parsing
- Java Sound API

## Project structure

```text
Pokedex/
├── pom.xml
├── database/
│   └── PokedexApp.sql
├── assets/
│   ├── fonts/
│   ├── music/
│   ├── pokemon/
│   └── rss/
└── src/
    └── main/
        └── java/
            └── pokedexapp/
                ├── dao/
                ├── gui/
                ├── model/
                ├── service/
                └── util/
```

## Requirements

Before running the project, install:

- JDK 20 or newer
- Apache Maven
- NetBeans IDE
- Microsoft SQL Server
- SQL Server Management Studio

## Database setup

1. Open SQL Server Management Studio.
2. Connect to your local SQL Server instance.
3. Open the SQL script from:

```text
database/PokedexApp.sql
```

4. Execute the script to create the database, tables, stored procedures, default types, weaknesses, abilities, and a demo admin user.

The application expects a database named:

```text
PokedexDB
```

## Database connection

The database connection is configured in:

```text
src/main/java/pokedexapp/util/DBConnection.java
```

For local use, update the SQL Server username and password on your own machine. Do not commit real credentials to GitHub.

Example placeholder configuration:

```java
private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=PokedexDB;encrypt=true;trustServerCertificate=true;";
private static final String USER = "your_sql_server_username";
private static final String PASS = "your_sql_server_password";
```

For a more secure setup, the credentials should be loaded from environment variables instead of being hardcoded in the source code.

## Running the application

### Option 1: Run from NetBeans

1. Open NetBeans.
2. Choose `File > Open Project`.
3. Select the project folder that contains `pom.xml`.
4. Make sure SQL Server is running.
5. Make sure the `PokedexDB` database exists.
6. Run the login form:

```text
src/main/java/pokedexapp/gui/LoginFrame.java
```

### Option 2: Run with Maven

From the project root, run:

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass=pokedexapp.gui.LoginFrame
```

## Demo login

If the demo admin seed is kept in the SQL script, the default login is:

```text
Username: admin
Password: admin123
```

This account is intended only for local development and demonstration.

## Important security note

This project is a student desktop application and portfolio project. It should not be used as a production authentication system without improvements such as salted password hashing, stronger password policies, externalized configuration, and better error handling.

## Suggested GitHub cleanup before publishing

Before uploading this project to GitHub, remove generated files and local runtime files:

```text
target/
assets/rss/*
assets/pokemon/*
```

Also make sure that real database usernames, passwords, exported XML files, or personal files are not committed.

## Future improvements

- Move database credentials to environment variables
- Add a setup guide with screenshots
- Improve password hashing with salt
- Add validation for duplicate Pokémon entries
- Add import from XML
- Add unit tests for DAO and service layers
- Package the application as an executable JAR
- Improve UI layout responsiveness

## Author

Created by j4cksparr0w as a Java desktop application project.
