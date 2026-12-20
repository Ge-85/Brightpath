# Brightpath – Tutoring Service Management and Matching System

A JavaFX Object-Oriented Programming (OOP) desktop application built in pure Java for managing tutoring requests, tutor discovery, applications, agent assistance, and administrative oversight.

## Key Features
- Role-Based Access Control: Separate dashboards and workflows for Family, Tutor, Agent, and Administrator accounts.
- Tutor Request & Matching Workflow: Families post tutoring requests (DatePicker, ComboBox, budget, location), search tutors using multi-criteria Stream filters, and review incoming applications.
- Tutor Applications: Tutors browse open requests and submit applications; accepting an application automatically updates the request status to MATCHED.
- Agent Assistance & Commissions: Families can request agent matching assistance, and agents track recommendations and commission records.
- Local File Persistence: Automatically serializes and restores application data (brightpath-data.ser) using ObjectOutputStream and ObjectInputStream.

## Project Structure
- src/model/ – Domain entities, abstract User hierarchy, Searchable interface, status enums, and custom exceptions.
- src/service/ – Business logic, Java Streams filtering (MatchingService), authentication, and file serialization (StorageService).
- src/ui/ – Pure JavaFX user interface (MainApp.java).

## How to Run
1. Install JDK 17+ and extract the JavaFX SDK to C:\javafx-sdk-27.0.1.1.
2. Open the project folder in Visual Studio Code.
3. Launch via **Run -> Start Debugging (F5)** using .vscode/launch.json.
