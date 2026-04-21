# ⛽ Gas Booking System (Java + JDBC)

A desktop-based Gas Booking System developed using **Java Swing** and **JDBC (MySQL)**. This application allows users to register, log in, book gas cylinders, track bookings, view history, and generate invoices.

---

## 🚀 Features

- 🔐 User Registration & Login Authentication
- ⛽ Book Gas Cylinder (LPG / PNG)
- 📅 Select Delivery Date (Date Picker)
- 📍 Address-based booking
- 📊 Track Booking Status (Processing / Out for Delivery / Delivered)
- 📜 View Booking History with Filters & Sorting
- 🧾 Generate and Print Invoice
- 📱 Interactive GUI using Java Swing

---

## 🛠️ Technologies Used

- Java (Swing for GUI)
- JDBC (Java Database Connectivity)
- MySQL Database
- JDatePicker (for date selection)

---

## 📂 Project Structure

```
gas-booking-system/
│
├── src/
│   └── gasbookingsystem/
│       └── GasBookingSystem.java
│
├── lib/ (optional for external jars)
│   └── jdatepicker.jar
│
├── database/
│   └── gas_booking.sql
│
└── README.md
```

---

## 🗄️ Database Setup

1. Open MySQL and create database:
```sql
CREATE DATABASE gas_booking;
USE gas_booking;
```

2. Create Users Table:
```sql
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    username VARCHAR(50) UNIQUE,
    password VARCHAR(50)
);
```

3. Create Bookings Table:
```sql
CREATE TABLE bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50),
    gas_type VARCHAR(10),
    delivery_date DATE,
    status VARCHAR(20),
    address TEXT,
    price DOUBLE
);
```

---

## ⚙️ How to Run

1. Clone the repository:
```bash
git clone https://github.com/your-username/gas-booking-system-java.git
```

2. Open in IDE (Eclipse / IntelliJ / NetBeans)

3. Add MySQL Connector JAR:
- Download MySQL Connector/J
- Add it to project libraries

4. Update DB credentials in code:
```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/gas_booking";
private static final String DB_USER = "root";
private static final String DB_PASS = "root";
```

5. Run:
- Execute `GasBookingSystem.java`

---

## 🎯 Project Workflow

1. User registers and logs in  
2. Books a gas cylinder with type, date, and address  
3. Tracks booking status dynamically  
4. Views past booking history  
5. Generates invoice for latest booking  

---

## 💡 Future Enhancements

- 🔐 Password encryption (Hashing)
- 🌐 Convert into Web App (Spring Boot / MERN)
- 📲 SMS/Email notifications
- 💳 Online payment integration
- 👨‍💼 Admin dashboard

---

## 🤝 Contributing

1. Fork the repo  
2. Create a new branch  
3. Make changes  
4. Submit a Pull Request  

---

## 👨‍💻 Author

**Beniel J**  
- Java Developer | Full Stack Enthusiast  
- Passionate about building real-world applications  

---

## ⭐ Support

If you like this project, give it a ⭐ on GitHub!