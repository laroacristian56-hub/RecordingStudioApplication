# Recording Studio Application

A Java console application for managing a recording studio catalog of artists, albums, songs, users, and playlists. It uses JDBC and MySQL and is organized into model, repository, service, and console-view packages.

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [Use Cases](#use-cases)
- [Getting Started](#getting-started)
- [Running the App](#running-the-app)
- [Sample Usage](#sample-usage)
- [Design Notes](#design-notes)
- [Troubleshooting](#troubleshooting)
- [Author](#author)
- [Acknowledgements](#acknowledgements)

## Features

- Create, view, update, search, archive, restore, and permanently delete artists, albums, songs, and playlists.
- Register and log in with passwords hashed using BCrypt.
- Assign `USER` and `ADMIN` roles. Registration creates a `USER`; admins can manage users, including their role and password.
- Allow users to browse artists, albums, and songs, search songs, manage their own playlist, and add or remove songs from it.
- Enforce one playlist per user in the service layer. This application-level rule is not backed by a checked-in database schema or a verified database `UNIQUE` constraint.
- Support many-to-many playlist/song associations through `playlist_songs`.
- Search artists, albums, songs, users, and playlists.
- Use `PreparedStatement` for SQL parameter binding.
- Re-display active lists after successful create, update, and delete operations, allow Enter to keep existing values during updates, and ask for confirmation before permanent deletion.
- Clear the console between menu screens when the terminal supports ANSI escape sequences.

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Database | MySQL |
| Data access | JDBC |
| Build tool | Maven |
| Password hashing | jBCrypt (`org.mindrot:jbcrypt` 0.4) |
| MySQL driver | MySQL Connector/J 9.7.0 |
| IDE | IntelliJ IDEA (optional) |

## Architecture

The application separates console interaction, business logic, and database access:

```text
Console views (cliview)
        |
        v
Services (validation and application rules)
        |
        v
Repositories (JDBC and SQL)
        |
        v
      MySQL
```

The `model` package contains the application entities. `config.DbConnection` provides JDBC connections. The service and repository layers expose interfaces with implementation classes. Console views handle menu input and output.

## Project Structure

```text
RecordingStudioApplication
├── pom.xml
├── README.md
└── src/main/java/com/joysistvi/recordingapp
    ├── App.java
    ├── config
    │   └── DbConnection.java
    ├── cliview
    │   ├── AlbumView.java
    │   ├── ArtistView.java
    │   ├── PlaylistView.java
    │   ├── SongView.java
    │   └── UserView.java
    ├── model
    │   ├── Album.java
    │   ├── Artist.java
    │   ├── Playlist.java
    │   ├── Song.java
    │   └── User.java
    ├── repository
    │   ├── AlbumRepository.java
    │   ├── AlbumRepositoryImpl.java
    │   ├── ArtistRepository.java
    │   ├── ArtistRepositoryImpl.java
    │   ├── PlaylistRepository.java
    │   ├── PlaylistRepositoryImpl.java
    │   ├── SongRepository.java
    │   ├── SongRepositoryImpl.java
    │   ├── UserRepository.java
    │   └── UserRepositoryImpl.java
    └── service
        ├── AlbumService.java
        ├── AlbumServiceImpl.java
        ├── ArtistService.java
        ├── ArtistServiceImpl.java
        ├── PlaylistService.java
        ├── PlaylistServiceImpl.java
        ├── SongService.java
        ├── SongServiceImpl.java
        ├── UserService.java
        └── UserServiceImpl.java
```

## Database Design

The connection configuration targets a MySQL database named `studio_db` on `localhost:3306`. The repository does not currently include a `database/schema.sql` file; create the database tables before running the application.

The JDBC code expects the following tables and columns:

| Table | Columns expected by the application |
|---|---|
| `artists` | `id`, `name`, `is_archived` |
| `albums` | `id`, `name`, `year`, `artist_id`, `is_archived` |
| `songs` | `id`, `title`, `genre`, `length`, `album_id`, `is_archived` |
| `users` | `id`, `username`, `password`, `email`, `role`, `is_archived` |
| `playlists` | `id`, `name`, `user_id`, `is_archived` |
| `playlist_songs` | `playlist_id`, `song_id` |

The expected relationships are:

```mermaid
erDiagram
    ARTISTS ||--o{ ALBUMS : creates
    ALBUMS ||--o{ SONGS : contains
    USERS ||--o| PLAYLISTS : owns
    PLAYLISTS ||--o{ PLAYLIST_SONGS : contains
    SONGS ||--o{ PLAYLIST_SONGS : appears_in
```

Use integer IDs for primary and foreign keys, text columns for names and song details, and a boolean-compatible column for each `is_archived` field. `songs.length` stores text such as `3:45`. The playlist limit is checked by the service; add a unique constraint on `playlists.user_id` in your database if you also need the rule enforced at the database level.

## Use Cases

**Both roles**
- Log in.

**USER**
- Register an account.
- Browse artists, albums, and songs.
- Search songs.
- View, create, or delete their own playlist.
- Add or remove songs in their own playlist.

**ADMIN**
- Manage artists, albums, songs, playlists, and users.
- Search records and archive, restore, or permanently delete records.
- Update users' usernames, email addresses, roles, and passwords.

Self-registration assigns the `USER` role. To create the first administrator, register an account and promote it in MySQL:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

## Getting Started

### Prerequisites

- JDK 21 or newer
- MySQL server
- Maven 3.8 or newer
- Git

### 1. Clone the repository

```bash
git clone https://github.com/laroacristian56-hub/b526-csp1-laroa-johnCristian.git
cd b526-csp1-laroa-johnCristian
```

### 2. Create and configure the database

Create a database named `studio_db`, then create the tables and columns listed in [Database Design](#database-design). No schema or sample-data SQL file is included in this repository.

Open `src/main/java/com/joysistvi/recordingapp/config/DbConnection.java` and set the JDBC URL, username, and password for your MySQL installation. The defaults currently target `jdbc:mysql://localhost:3306/studio_db` with the MySQL user `root`. Do not commit real database credentials.

### 3. Build the project

From the repository root, run:

```bash
mvn clean test
```

## Running the App

### IntelliJ IDEA

1. Open the project and allow IntelliJ to import the Maven dependencies.
2. Confirm MySQL is running and `DbConnection.java` has the correct connection settings.
3. Run `com.joysistvi.recordingapp.App`.
4. If screen clearing does not work, enable **Emulate terminal in output console** in the run configuration.

### Maven command line

The project does not configure a shaded JAR. To launch the main class with Maven, run:

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.joysistvi.recordingapp.App
```

## Sample Usage

The application starts with this authentication menu:

```text
=== RECORDING STUDIO APP ===
1. Login
2. Register Account
3. Exit
```

After a regular user logs in:

```text
=== USER DASHBOARD ===
1. Browse Artists, Albums, Songs
2. Search Songs
3. Manage Playlist
4. Add / Remove Songs in Playlist
0. Logout
```

Administrators can access song, artist, album, playlist, and user management menus.

## Design Notes

- Passwords are hashed with BCrypt on account creation and when an administrator changes a password.
- SQL values are passed through `PreparedStatement` parameters.
- Active and archived records are handled separately by repository queries.
- Playlist ownership is restricted through the logged-in user's ID in the user-facing menu.
- The one-playlist-per-user rule is enforced in the service layer; a database constraint is recommended for stronger enforcement.
- Services perform validation and print validation feedback; repositories execute SQL and report SQL errors to the console.

## Troubleshooting

| Problem | What to check |
|---|---|
| `No suitable driver found` | Build and run through Maven or IntelliJ so Maven dependencies, including MySQL Connector/J, are on the classpath. |
| `Access denied for user` | Check the username and password in `DbConnection.java`. |
| `Unknown database 'studio_db'` | Create the `studio_db` database and the required tables listed above. |
| `Communications link failure` | Make sure MySQL is running and listening on the configured host and port. |
| Screen does not clear | Use a terminal that supports ANSI escape sequences; in IntelliJ, enable **Emulate terminal in output console**. |
| `mvn` is not recognized | Install Maven and add its `bin` directory to `PATH`, or configure IntelliJ to use its bundled Maven installation. |

## Author

**John Cristian B. Laroa**

GitHub: [@laroacristian56-hub](https://github.com/laroacristian56-hub)

## Acknowledgements

- Jareth Ronquillo and Joysis Tech Voc Inc.
