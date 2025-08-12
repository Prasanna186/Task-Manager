# 🗂️ Task Manager with Priority Levels & Bar Chart

A clean, intuitive Java Swing application to manage tasks with **priority levels** and **status tracking**, powered by **SQLite** for storage and **JFreeChart** for visualization.

## ✨ Features
- ➕ **Add Tasks** with title, description, priority, and status
- 📝 **Edit or Delete** existing tasks
- 🔍 **Filter** tasks by priority and/or status
- 📊 **View Task Statistics** using a bar chart
- 💾 Data stored locally in **SQLite**
- 🎨 Minimal & clean GUI


## ⚙️ Requirements
- Java 8 or above
- SQLite JDBC Driver
- JFreeChart & JCommon libraries



## 📦 Setup

1️⃣ **Clone the repository**
```bash
git clone https://github.com/Prasanna186/task-manager.git
cd task-manager

Download dependencies
Place the following JAR files in your project directory:

sqlite-jdbc-3.50.3.0.jar

jfreechart-1.5.4.jar

jcommon-1.0.24.jar

**Compile** - javac -cp ".;sqlite-jdbc-3.50.3.0.jar;jfreechart-1.5.4.jar;jcommon-1.0.24.jar" TaskManager.java

**Run** - java -cp ".;sqlite-jdbc-3.50.3.0.jar;jfreechart-1.5.4.jar;jcommon-1.0.24.jar" TaskManager
