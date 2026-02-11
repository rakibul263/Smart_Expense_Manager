# Smart Expense Manager 💰

A production-grade Fintech application built with JavaFX, featuring a modern UI, SQLite database, and comprehensive expense tracking capabilities.

## 🚀 Key Features
- **Fintech UI/UX**: Indigo/Emerald color theme, card-based layout, and smooth hover animations.
- **Dashboard**: Interactive pie and bar charts for visual financial insights.
- **Expense Tracking**: Add expenses/income with custom categories.
- **Dynamic Categories**: "Other" category selection dynamically reveals a custom input field.
- **Cross-Platform**: Runs smoothly on Windows, macOS, and Linux.

## 🛠️ Technology Stack Used

*   **Java 17+**: The modern, core programming language for the backend logic.
*   **JavaFX 21**: For building the rich, responsive, and modern user interface.
*   **SQLite**: A robust, serverless database engine for secure local data storage.
*   **Maven**: Dependency management and build automation.
*   **Libraries**:
    *   **Ikonli**: For scalable, high-quality vector icons (FontAwesome).
    *   **BCrypt**: For industry-standard secure password hashing.
    *   **PDFBox**: For generating professional PDF reports.

## 💻 How to Run (Installation)

### Prerequisites
*   [Java Development Kit (JDK) 17](https://www.oracle.com/java/technologies/downloads/) or higher installed. (Check with `java -version`)
*   [Maven](https://maven.apache.org/download.cgi) installed. (Check with `mvn -version`)

### 🪟 Windows Users
1.  Open **Command Prompt (cmd)** or **PowerShell**.
2.  Navigate to the project directory:
    ```cmd
    cd path\to\SmartExpenseManager
    ```
3.  Build and Run the application:
    ```cmd
    mvn clean javafx:run
    ```

### 🍎 macOS Users
1.  Open **Terminal**.
2.  Navigate to the project directory:
    ```bash
    cd path/to/SmartExpenseManager
    ```
3.  Ensure database permissions (if needed):
    ```bash
    chmod -R 755 database
    ```
4.  Build and Run the application:
    ```bash
    mvn clean javafx:run
    ```

## ⚠️ Troubleshooting

### Common Issues

**1. JavaFX Module Issues**
If you see `module not found` errors:
- Ensure you are running with a compatible JDK (17+).
- Run `mvn clean install` to force dependency download.

**2. Database Locked / Permission Denied**
- Ensure no other instance of the app or a DB viewer (like DB Browser for SQLite) has the `.db` file open.
- On macOS/Linux, verify read/write permissions for the `database/` folder.

**3. Graphical Glitches**
- Update your graphics drivers.
- If using a VM, enable 3D acceleration.

## 📂 Project Structure
```
src/main/java/com/expensemanager/
├── controller/       # UI Logic (Dashboard, Forms)
├── dao/              # Database Access Objects
├── model/            # Data Models (User, Transaction)
├── service/          # Business Logic
├── util/             # Helpers (DBConnection, PasswordUtil)
└── MainApp.java      # Entry Point

src/main/resources/com/expensemanager/view/
├── *.fxml            # UI Layouts
└── style.css         # Global Styling
```

---
*Built for the "Fintech Makeover" Project.*
