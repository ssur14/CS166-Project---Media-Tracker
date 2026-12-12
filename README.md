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
