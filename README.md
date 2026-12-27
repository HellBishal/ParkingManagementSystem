# Parking Management System

A desktop application built with Java Swing and MySQL to manage vehicle entry, exit and parking charges.

## Features
- Admin login
- Vehicle entry with free slot selection
- Vehicle exit with automatic charge calculation
- Cash or QR payment, confirmed by staff
- Receipt that can be saved as a text file
- Slot status view
- Today's income report

## Tech Stack
Java (JDK 26), Swing and AWT, MySQL (XAMPP), JDBC, Maven, IntelliJ IDEA

## How to Run
1. Start MySQL (and Apache) in XAMPP.
2. In phpMyAdmin, run the script in `database.sql`.
3. Open the project in IntelliJ and load the Maven dependencies.
4. Run `LoginForm`.

Default login: username `admin`, password `admin123`.

For QR payment, add your own `qr.png` to `src/main/resources`.

## Charges
Car: Rs. 50 per hour. Bike: Rs. 20 per hour. Minimum one hour.
