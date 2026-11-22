
# Database Setup

## Requirements

- MySQL Server 8.4
- MySQL Workbench (recommended)

## 1. Create the database

Open MySQL Workbench and execute:

```sql
SOURCE path/to/project/database/schema.sql;
```

## 2. Insert initial data

Execute:

```sql
SOURCE path/to/project/database/seed.sql;
```

Run the seed script only once on a newly initialized database.

## 3. Create the application user

Each developer must create their own local MySQL application account.

Replace `YOUR_PASSWORD` with a strong personal password.

```sql
CREATE USER 'carbone_app'@'localhost'
IDENTIFIED BY 'YOUR_PASSWORD';

GRANT SELECT, INSERT, UPDATE, DELETE
ON suivi_carbone.*
TO 'carbone_app'@'localhost';
```

## 4. Configure the Java application

Copy:

`src/main/resources/db.properties.example`

to:

`src/main/resources/db.properties`

Update the password in `db.properties`:

```properties
db.url=jdbc:mysql://localhost:3307/suivi_carbone
db.username=carbone_app
db.password=YOUR_PASSWORD
```

Never commit `db.properties` to GitHub.

## 5. Test the connection

From the project root, run:

```bash
mvn clean test
```

A successful test confirms that Java can connect to MySQL.
