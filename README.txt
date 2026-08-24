# Expense Tracker

Android application for tracking personal expenses.
University project for the Mobile Application Programming course, 2025/2026.

## Features

- Add, edit and delete expenses (CRUD)
- Each expense has a description, amount, category and date
- Total amount of all expenses shown on the main screen
- Data is stored locally and survives restarting the app

## Technologies

- Java and XML
- Room persistence library (SQLite)
- RecyclerView with a custom adapter and CardView
- ConstraintLayout

## Structure

- `Expense` - entity, one row of the database table
- `ExpenseDao` - database operations
- `AppDatabase` - Room database
- `ExpenseAdapter` - adapter for the RecyclerView
- `MainActivity` - list of expenses
- `AddEditActivity` - form for adding and editing

Minimum SDK: 24