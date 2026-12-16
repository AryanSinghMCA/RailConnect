# RailConnect — Intelligent Railway Reservation System

**Java Swing | JDK 17+ | No database | No external libraries**

## Start on Windows
1. Install JDK 17 or newer (the JDK must include `javac`).
2. Extract the ZIP to a normal folder, such as Desktop.
3. Double-click `RUN_PROJECT.bat`.
4. The script compiles the source and starts the desktop app.

PowerShell:
```powershell
javac -encoding UTF-8 -d out src\railway\*.java
java -cp out railway.Main
```

## Features
- Professional desktop dashboard
- 6 sample trains and route search
- Passenger booking and automatic seat allocation
- Unique PNR generation and enquiry
- Ticket cancellation
- FIFO waiting queue and priority waiting heap
- Automatic waiting-list promotion when a confirmed ticket is cancelled
- Ticket records and persistent local storage

## DSA implemented in code
- Array — seat allocation
- Singly linked list — passenger records
- Circular queue — normal waiting list
- Binary max heap — priority waiting list
- Linked stack — cancellation history
- HashMap — PNR index

## Storage
No MySQL, JDBC, Maven or internet is needed. Data is saved in `data/railconnect.bin`.
Delete this file (with the app closed) to reset sample data.

**Academic simulation only:** not connected to IRCTC or Indian Railways. Train details and priority rules are sample data for DSA demonstration.
