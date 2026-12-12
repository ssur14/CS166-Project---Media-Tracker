# Media Tracker

By Shikha Suralikal

## Compile

Requires JDK 8 or newer (`javac -version` should print a version). Run from the project folder.

Change the settings in src/DatabaseConnection.java to match your PostgreSQL database.

**Mac / Linux**

```
mkdir -p out
javac -d out src/*.java src/ManagementForms/*.java
```

**Windows (PowerShell)**

```
mkdir out
javac -d out src\Main.java src\DatabaseConnection.java src\DatabaseInitializer.java src\ManagementForms\*.java
```

No output means it compiled.

## Load the database

Run this from the project folder, because it reads the scripts from `sql/`. Wait for `Database initialized.`

**Mac / Linux**

```
java -cp "out:lib/postgresql-42.7.15.jar" DatabaseInitializer
```

**Windows**

```
java -cp "out;lib\postgresql-42.7.15.jar" DatabaseInitializer
```

## Run

**Mac / Linux**

```
java -cp "out:lib/postgresql-42.7.15.jar" Main
```

**Windows**

```
java -cp "out;lib\postgresql-42.7.15.jar" Main

```


Admin User: alex_rivera <br>
Admin Password: hash_pw_991a

Register a new account to use as a regular user.
