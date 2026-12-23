# ClashFree - Smart University Timetable Management System

Java desktop application (Swing) with an MS Access database and a small built-in web view.
Course project for Object Oriented Programming Lab (CSC-210), Bahria University Karachi Campus.

Team: Muhammad Shahmeer (02-134261-075), Mustufa Ansari (02-134261-074), Abdullah Farooq (02-134261-087)

## Open in NetBeans

1. File > Open Project and choose this folder (it is a Maven project, NetBeans reads pom.xml).
2. The first build downloads the UCanAccess driver for MS Access automatically (internet needed once).
3. Right click the project > Run (or press F6).

## First run

* The program creates `ClashFree.accdb` in the project folder, builds the tables and fills sample data.
* You can open `ClashFree.accdb` in Microsoft Access to see the tables: Users, Teachers, Rooms, Sections, Courses, TimetableEntries.
* Every later run loads the records from the database.

## Logins

| Username | Password | Role    | Can do                                   |
|----------|----------|---------|------------------------------------------|
| admin    | admin123 | Admin   | manage records, generate timetable, save |
| ali      | ali123   | Teacher | view the timetable only                  |
| sara     | sara123  | Teacher | view the timetable only                  |

Three wrong attempts block the login screen.

## Using the program

* Timetable tab: pick a section, click Generate timetable, click a cell to see details, place or remove a class by hand.
* Teachers / Courses / Rooms / Sections tabs: add, edit, delete and search records (Admin only).
* Save to database writes everything to `ClashFree.accdb`. You are also asked to save when closing.
* Start web view runs a web page on http://localhost:8080 with the same login and the weekly timetable.

## Project structure

```
src/main/java/clashfree
    Main.java                program entry
    AppData.java             loads and saves everything through the database
    model/                   Teacher, Room (Classroom, LabRoom), Section, Course (TheoryCourse, LabCourse),
                             TimetableEntry, Timetable, Department, User (Admin, TeacherUser), TimeSlots
    logic/                   LoginManager, Scheduler (recursive backtracking), QualityScore, SampleData
    db/                      DatabaseManager (MS Access through UCanAccess JDBC)
    ui/                      NetBeans GUI Builder forms (each has a .java and a .form file, open the Design tab):
                             LoginFrame, MainFrame (JFrame Forms); TimetablePanel, TeacherPanel, CoursePanel,
                             RoomPanel, SectionPanel (JPanel Forms); Refreshable (interface), UiHelper, FormDialog
    web/                     WebServer (built-in HTTP server, same classes and data)
```

## Running without NetBeans

```
mvn package
java -jar target/ClashFree-1.0.jar
```
