# Food Waste Inventory Manager (FWIM)

**Student Name:** Anasofia Chavez

## Project Description
Food Waste Inventory Manager (FWIM) is a JavaFX desktop application with SQLite designed to help households reduce food waste, save money, and manage groceries effectively. Because printed expiration or "best-by" dates often fade over time and consumers can easily forget stored items, FWIM organizes groceries by expiration date and food category, color-codes approaching expiration dates, and allows customizable reminders.

## Features
- **Interactive Dashboard & Mind-Map Navigation:** The sidebar is paired with an expandable expiration-year tree (`2026`, `2027`, `2028`) that branches into food categories, plus a "View All Products" mode to return to the default dashboard.
- **Full CRUD Operations:** Add, view, edit, and delete single or several grocery items (or clear all items), for product name, food category, quantity, expiration date, and optional notes.
- **Color-Coded Urgency & Filtering:** Automatically highlights groceries in **Green** (Fresh), **Yellow** (2–3 weeks until expiration), **Red** (1 week until expiration), and **Grey** (Day of or past expiration), with a color filter.
- **Personalized Reminders:** Custom lead-time alerts (in weeks or months) by specific food category or urgency color.
- **Input Validation & Exception Handling:** Validates form inputs before database insertion and wraps SQLite operations in `try-with-resources` blocks.

## Technologies Used
- **Language:** Java (JDK 21+)
- **GUI:** JavaFX & Custom CSS
- **Database:** SQLite (`sqlite-jdbc`)
- **Build Tool:** Apache Maven & Maven Wrapper

## Instructions for Running the Project
1. Ensure **Java JDK 21 or newer** is installed on your system.
2. Clone this repository:
   ```bash
   git clone https://github.com/anasofiachavez001-debug/fwim.git
   cd fwim