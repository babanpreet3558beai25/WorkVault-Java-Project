# WorkVault - Web Frontend

An HTML + CSS (+ a little JavaScript) frontend for the existing WorkVault Java project.
All existing Java files are unchanged. Everything below was ADDED.

## Run (from inside the WorkVault_Java_Project folder)

Windows (PowerShell / Command Prompt):

    javac -d out src\*.java
    java -cp out WebServer

macOS / Linux:

    javac -d out src/*.java
    java -cp out WebServer

(or just double-click `run.bat` on Windows / run `./run.sh` on macOS/Linux)

Then open **http://localhost:8080** in your browser. Press Ctrl + C in the terminal to stop.
Different port: `java -cp out WebServer 9090`

## Notes
- Do not run the console `Main` and the web server at the same time - they share the `data/` CSV files.
- The server only listens on your own computer (127.0.0.1).
- Console and web use the same accounts and data: register in one, log in from the other.

## New files
- src/WebServer.java         bridge between the browser and your existing classes
- frontend/*.html            login, register, dashboard, notes, file records, directory, account
- frontend/css/              base.css, auth.css, app.css
- frontend/js/               app.js (shared) + one small script per page
- run.bat, run.sh            optional one-click start
