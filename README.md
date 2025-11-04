# Java Student Management System (Oracle DB)

This is a desktop CRUD (Create, Read, Update, Delete) application built with Java Swing and connected to an Oracle database using JDBC.

## Features
* **Add, Update, Delete:** Perform full CRUD operations for student records.
* **Scrollable Results:** Uses a `PreparedStatement` to create a `ResultSet.TYPE_SCROLL_INSENSITIVE`.
* **Navigate Records:** Users can load all students from a specific semester and use "Next" and "Previous" buttons to navigate the results.
* **Resource Management:** Uses `try-catch-finally` blocks to manually close all JDBC connections, statements, and result sets to prevent data leaks.
