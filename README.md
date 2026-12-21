# Recording Studio Console Application

This project is a console-based Recording Studio system written in Java. It uses JDBC and MySQL to manage artists, albums, songs, users, and playlists.

The application has two account roles:

- `ADMIN` manages the catalog, users, playlists, and playlist songs.
- `USER` browses the catalog and manages personal playlists only.

## Instructor Login Accounts

After importing `schema.sql`, the instructor can log in using these sample accounts:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| User | `user` | `user123` |

The database stores BCrypt password hashes. The values in the Password column above are the plain-text credentials used in the login screen.

## Overview

The program follows a layered structure:

```text
CLI View -> Service -> Repository -> MySQL
```

The view layer handles menus and console output. The service layer checks input and business rules. The repository layer runs SQL using `PreparedStatement`.

## Features and Use Cases

### Authentication

- Register a new account
- Login using BCrypt password verification
- Use the same username/password login screen for both admin and user accounts; the role decides which dashboard opens
- Reject registration when the username or email already exists, even if the old account is archived
- Open the correct dashboard based on the account role
- Logout without closing the program
- Exit only from the main authentication menu

### Admin features

An admin can:

- Manage artists
- Manage albums
- Manage songs
- Manage users
- Manage playlists
- Add songs to a playlist
- Remove songs from a playlist
- Search records
- Archive and restore records
- Permanently delete records

### User features

A normal user can:

- Browse active artists, albums, and songs
- Search the music catalog
- Create a personal playlist
- Rename a personal playlist
- Search personal playlists
- Add songs to a personal playlist
- Remove songs from a personal playlist
- Archive, restore, or delete a personal playlist

Playlist actions are owner-scoped, so a normal user cannot edit another user's playlist by entering its ID.

## Sample Menus

Authentication menu:

```text
=== RECORDING STUDIO ===
1. Login
2. Register
0. Exit
```

Admin dashboard:

```text
=== ADMIN DASHBOARD ===
1. Song Management
2. Artist Management
3. Album Management
4. Playlist Management
5. Users Management
0. Logout
```

User dashboard:

```text
=== USER DASHBOARD ===
1. Browse Music Catalog
2. My Playlists
0. Logout
```

## Tech Stack

| Tool | Purpose |
|---|---|
| Java 17 | Main programming language |
| JDBC | Database access |
| MySQL/MariaDB | Database server |
| Maven | Dependency/project management |
| MySQL Connector/J | MySQL JDBC driver |
| jBCrypt | Password hashing |
| XAMPP | Local MySQL environment |

## Architecture and Data Flow

Example when creating a playlist:

```text
MyPlaylistView
  -> PlaylistService
  -> PlaylistRepository
  -> MySQL playlists table
```

Example when logging in:

```text
UserView login prompt
  -> UserService
  -> UserRepository
  -> users table
  -> BCrypt password check
```

`App.java` wires the dependencies in this order:

```text
DbConnection -> Repositories -> Services -> Views -> App menus
```

## Project Structure

```text
src/main/java/com/joysistvi/recordingapp/
├── App.java
├── cliview/
│   ├── AlbumView.java
│   ├── ArtistView.java
│   ├── BrowseCatalogView.java
│   ├── ConsoleHelper.java
│   ├── MyPlaylistView.java
│   ├── PlaylistView.java
│   ├── SongView.java
│   └── UserView.java
├── config/
│   └── DbConnection.java
├── model/
│   ├── Album.java
│   ├── Artist.java
│   ├── Playlist.java
│   ├── Song.java
│   └── User.java
├── repository/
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
└── service/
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

The SQL script is included in the repository root:

```text
schema.sql
```

The schema creates the `studio_db` database and these tables:

- `artists`
- `albums`
- `songs`
- `users`
- `playlists`
- `playlist_songs`

Relationships:

- one artist can have many albums
- one album can have many songs
- one user can have many playlists
- one playlist can contain many songs
- one song can appear in many playlists

`playlist_songs` is the junction table for the many-to-many playlist/song relationship.

Important columns:

- `is_archived` — used for soft delete/archive and restore
- `role` — stores `ADMIN` or `USER`
- `password` — stores a BCrypt hash
- `user_id` — connects a playlist to its owner

## Getting Started

### Requirements

- JDK 17 or newer
- IntelliJ IDEA or another Java IDE
- Maven support
- XAMPP/MySQL running locally

### Database setup

1. Start MySQL in XAMPP.
2. Open phpMyAdmin.
3. Import `schema.sql` or paste it into the SQL tab.
4. Run the script.
5. Confirm that the `studio_db` database and tables were created.

### Demo accounts

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| User | `user` | `user123` |

These demo passwords are stored in the SQL file as BCrypt hashes.

### Connection settings

The connection settings are in:

```text
src/main/java/com/joysistvi/recordingapp/config/DbConnection.java
```

Default values:

```text
jdbc:mysql://localhost:3306/studio_db
username: root
password: empty
```

## Running the Application

### IntelliJ IDEA

1. Open the project.
2. Allow Maven to load the dependencies in `pom.xml`.
3. Open `App.java`.
4. Run the `main` method.

### Terminal/macOS/Linux

```bash
mvn clean compile
mvn dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
java -cp "target/classes:$(cat target/classpath.txt)" com.joysistvi.recordingapp.App
```

## Console UI/UX

- Major menus use `clearScreen()`.
- Tables use fixed-width columns.
- Long text is shortened with `...` so table borders do not break.
- Numeric prompts repeat when the user enters letters, symbols, or blank input.
- Actions print success or failure feedback.
- Empty lists display a readable message instead of crashing.

## Design Decisions

### Why soft delete is included

Archiving changes `is_archived` instead of deleting the row immediately. This allows the record to be restored if the action was a mistake.

### Why BCrypt is used

Passwords should not be saved as plain text. BCrypt creates a salted hash, making stored passwords safer.

### Why PreparedStatement is used

`PreparedStatement` separates SQL from user input. This is safer and cleaner than building SQL strings directly with user values.

### Why playlists are owner-scoped

A normal user should only control playlists owned by that user. Admin accounts can manage playlists for all users.

## Learning Path / 3-Day Plan

### Day 1: Database and repositories

- Design the tables
- Connect Java to MySQL
- Implement CRUD SQL methods
- Learn `ResultSet` mapping

### Day 2: Services and validation

- Validate blank values and invalid IDs
- Add BCrypt registration/login
- Separate admin and user behavior
- Implement archive/restore logic

### Day 3: Console menus and final polish

- Build the dashboard menus
- Format tables with fixed columns
- Add screen clearing
- Test invalid input and edge cases
- Prepare README and database schema

## Troubleshooting

### The app cannot connect to the database

Make sure MySQL is running and check `DbConnection.java`.

### A table does not exist

Import `schema.sql` again and verify that `studio_db` was created.

### Demo login does not work

Check that the `password` column contains the BCrypt hash from the SQL file. Do not replace it with plain text.

### Duplicate username or email

Use another username/email because both columns are unique.

### The screen does not fully clear inside the IDE

Some IDE consoles do not support ANSI clear-screen codes perfectly. The menu still works; a real terminal usually displays it better.

## Final Testing Checklist

- Register a new user
- Login with correct and incorrect passwords
- Login as admin and open every management menu
- Logout and confirm that the authentication menu returns
- Login as a normal user
- Browse and search the catalog
- Create, rename, archive, restore, and delete a playlist
- Add and remove a song in a playlist
- Enter letters into numeric prompts
- Try empty searches and non-existent IDs
- Confirm that no unhandled exception appears

## Author

Jenelyn Mae V. Malunes
