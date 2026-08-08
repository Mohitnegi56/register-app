# Java Register Application & Management System

A full-fledged, standalone Desktop Application written in **Java (JDK 21 LTS Compatible)** using Java Swing. Built with modern dark/light aesthetic styling, PBKDF2 password hashing, role-based access control, file persistence, user administration, Maven support, and an integrated electronics Resistor Color Code calculator.

---

## 🚀 Quick Start Guide

### Option 1: Run Pre-built Executable JAR (Recommended)
Double-click `run.bat` or run in terminal:
```cmd
java -jar RegisterApp.jar
```

### Option 2: Build and Run with Maven (JDK 21)
```cmd
mvn clean package
java -jar target/RegisterApp.jar
```
Or run directly:
```cmd
mvn exec:java
```

### Option 3: Compile with JDK 21 release flag
```cmd
javac --release 21 -d bin -sourcepath src src/com/app/Main.java
java -cp bin com.app.Main
```

---

## 🔑 Default Login Credentials

| Username | Password | Role | Description |
| :--- | :--- | :--- | :--- |
| **`admin`** | `Admin@123` | **ADMIN** | Full administrative access (user directory, role editing, account deletion) |
| **`johndoe`** | `User@123` | **USER** | Standard user account |

---

## ✨ Features & Capabilities

1. **User Authentication & Security**:
   - Salted PBKDF2/SHA-256 secure password hashing.
   - Login dialog with password visibility toggle and automated credential seeding.
   - Password recovery via security question & answer verification.
   - Session tracking (last login time, account activation state).

2. **User Registration**:
   - Real-time password strength meter (Weak / Medium / Strong with color indicators).
   - Validation checks for username format, email regex, phone numbers, and matching passwords.
   - Role assignment (Admin, Manager, Standard User).

3. **Admin Directory & User Management**:
   - Interactive `JTable` rendering all registered accounts.
   - Dynamic real-time live search (by name, email, or username).
   - Role-based filtering.
   - Administrative controls to toggle active/disabled state, change roles, or delete users.

4. **User Profile**:
   - Editable personal details (Full Name, Email, Phone).
   - Password change workflow requiring current password validation.

5. **Electronics Resistor Color Code & SMD Calculator**:
   - Supports 4-Band, 5-Band, and 6-Band resistor calculations.
   - Dynamic graphic rendering of resistor body and band colors.
   - Resistance values in $\Omega$, $k\Omega$, $M\Omega$, $G\Omega$ and tolerance percentages.
   - SMD resistor code lookup tool (3-digit, 4-digit, and 'R' codes like `103`, `4702`, `1R5`).

6. **Data Persistence**:
   - Thread-safe file persistence saved in `data/users.dat`.
   - Requires **zero external database dependencies** or setup.

---

## 📁 Package Architecture

```
register app/
├── src/
│   └── com/app/
│       ├── Main.java                      # Application Entry Point
│       ├── model/                         # Data Entities
│       │   ├── Role.java
│       │   ├── User.java
│       │   └── Resistor.java
│       ├── dao/                           # Persistence Layer
│       │   └── DataStorage.java
│       ├── service/                       # Business Logic
│       │   ├── PasswordHasher.java
│       │   ├── AuthService.java
│       │   └── UserService.java
│       ├── ui/                            # Swing Presentation Layer
│       │   ├── MainFrame.java
│       │   ├── LoginDialog.java
│       │   ├── RegisterPanel.java
│       │   ├── DashboardPanel.java
│       │   ├── UserManagementPanel.java
│       │   ├── ProfilePanel.java
│       │   ├── ResistorCalculatorPanel.java
│       │   ├── theme/
│       │   │   └── ThemeManager.java
│       │   └── components/
│       │       ├── CustomButton.java
│       │       ├── CustomTextField.java
│       │       └── CardPanel.java
│       └── util/
│           └── ValidationUtil.java
├── bin/                                   # Compiled Class Files
├── data/                                  # Persistent File Storage
├── RegisterApp.jar                        # Executable JAR
├── run.bat                                # Windows Batch Launcher
└── README.md
```
