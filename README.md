# ClashFree: Smart University Timetable Management System

ClashFree is a Java desktop application that manages a university department's
academic records and automatically builds a weekly timetable in which no teacher,
room or student section is booked twice at the same time. It was developed as the
final project for Object-Oriented Programming Lab (CSL-210) at Bahria University,
Karachi Campus.

## The Problem
Making a timetable by hand is slow and error-prone. Teachers get two classes in
the same hour, rooms are double-booked, or labs end up in ordinary classrooms.
One small change can force the whole timetable to be checked again. ClashFree
stores all records in one place, checks every rule before placing a class, and
explains why a placement is refused.

## Features
- Login with Admin and Teacher roles, blocked after three wrong attempts
- Add, edit, delete, search and view teachers, courses, rooms and sections
- Weekly availability grid for each teacher (5 days × 6 slots)
- Automatic timetable generation
- Manual class placement with clear clash messages
- Quality score based on gaps and teacher overload
- Read-only web view at `http://localhost:8080`
- Permanent storage in Microsoft Access

## How the Scheduler Works
1. Creates the weekly sessions: two for each theory course and one for each lab.
2. Sorts them so the most constrained sessions are placed first.
3. Tries days, time slots and rooms for each session.
4. Uses recursive backtracking to undo a choice that leads to a dead end.
5. Stops at 200,000 steps if it cannot find a solution.

With the sample data, all 20 sessions are placed in 20 steps with no clashes.

## OOP Concepts Used
| Concept | Example |
|---|---|
| Encapsulation | Private fields accessed through methods |
| Inheritance | `TheoryCourse` and `LabCourse` extend `Course` |
| Polymorphism | Each course type defines its own slots and room type |
| Abstraction | Abstract `Course`, `Room` and `User` classes |
| Interface | All five panels implement `Refreshable` |
| Aggregation | `Department` holds teachers, rooms and courses |
| Composition | `Timetable` owns its `TimetableEntry` objects |
| Exception handling | Invalid actions produce readable messages |

## Tech Stack
Java 11, Java Swing, Apache NetBeans, Maven, Microsoft Access,
UCanAccess 5.0.1 and the JDK's built-in HTTP server.

## Getting Started
1. Install JDK 11 or later and Apache NetBeans.
2. Clone this repository and open it in NetBeans.
3. Build once with an internet connection to download dependencies.
4. Run the project (F6). The database is created automatically.

| Username | Password | Role |
|---|---|---|
| admin | admin123 | Admin |
| ali | ali123 | Teacher |
| sara | sara123 | Teacher |

These are demo accounts only.

## Testing
All 50 test cases passed, covering timetable rules, input validation,
login and database connectivity.

## Limitations and Future Work
- Store passwords as salted hashes instead of plain text
- Add a user management screen
- Update only changed database rows
- Improve timetables using the quality score
- Allow custom days and time slots

## About Me
I'm **Muhammad Shahmeer**, a BS Computer Science student at Bahria University,
Karachi Campus. I work with C/C++, Python, HTML, CSS, JavaScript and React, and
I have a strong interest in cybersecurity and ethical hacking. I have also
tutored O-Level and A-Level students in science, maths and computer science.

In ClashFree, I was mainly responsible for the data classes, the inheritance
structure and the GUI screens.

## Team
| Member | Main Responsibility |
|---|---|
| Muhammad Shahmeer | Data classes, inheritance and GUI |
| Mustufa Ansari | Scheduler, recursion and conflict checking |
| Abdullah Farooq | Login, database, quality score, web view and testing |

**Instructor:** Soomal Fatima
