# **Topic 12 — Mini CRUD Project: Student Management System 🚀**

Now it's time to combine everything you've learned in JDBC into one practical project!

We'll build a **Student Management System** using:

- Java
- JDBC
- PostgreSQL
- Maven
- VS Code
- HikariCP for connection pooling

And yes! Your special requirement is included: **the Create operation will insert 3 students at once using JDBC Batch Processing**, rather than inserting them one by one.

## **1. What are we building?**

CRUD stands for:

| Operation      | Meaning  | Functionality                         |
| -------------- | -------- | ------------------------------------- |
| **C — Create** | Insert   | Insert 3 students at once             |
| **R — Read**   | Retrieve | Display all students and search by ID |
| **U — Update** | Modify   | Update student information            |
| **D — Delete** | Remove   | Delete a student by ID                |

## **2. Project structure**

We'll organize our project like this:

```
StudentManagementSystem/
│
├── src/main/java/
│   └── com/student/
│       ├── Main.java
│       ├── DBConnection.java
│       ├── Student.java
│       └── StudentDAO.java
│
└── pom.xml
```

What each class does:

| Class               | Responsibility                   |
| ------------------- | -------------------------------- |
| `Main.java`         | Application entry point and menu |
| `DBConnection.java` | Database connection pool         |
| `Student.java`      | Student model                    |
| `StudentDAO.java`   | CRUD database operations         |

We'll build and test each component step by step.

## **3. Our database design**

We'll use your existing PostgreSQL database: `studentdb`.

Our `students` table will contain:

| Column   | Data type    | Purpose                             |
| -------- | ------------ | ----------------------------------- |
| `id`     | INTEGER      | Automatically generated primary key |
| `name`   | VARCHAR(100) | Student name                        |
| `age`    | INTEGER      | Student age                         |
| `course` | VARCHAR(100) | Enrolled course                     |
| `marks`  | NUMERIC(5,2) | Student marks                       |

## **4. Step 1 — Prepare the database**

Open PostgreSQL using pgAdmin or your SQL editor and execute:

```
CREATE TABLE IF NOT EXISTS students (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INTEGER,
    course VARCHAR(100),
    marks NUMERIC(5, 2)
);
```

This creates the table only if it doesn't already exist. It won't delete your existing student records.

Verify the table:

```
SELECT * FROM students;
```

If you already have the `students` table from our earlier JDBC exercises, simply verify that its columns match our design.

## **5. Important concept — JDBC Batch Processing**

This is the special feature we'll use for your Create operation.

Normally, you could insert three students using three separate `executeUpdate()` calls.

Instead, we'll use:

- `setString()` / `setInt()` to provide each student's information.
- `addBatch()` to add each student's INSERT operation to the batch.
- `executeBatch()` to submit all three operations together.
- `commit()` to confirm all three insertions.

The key pattern will look like this:

```
PreparedStatement ps = con.prepareStatement(
    "INSERT INTO students (name, age, course, marks) VALUES (?, ?, ?, ?)"
);

// Student 1
ps.setString(1, "Asha");
ps.setInt(2, 21);
ps.setString(3, "Java");
ps.setBigDecimal(4, new BigDecimal("85.50"));
ps.addBatch();

// Student 2
// Set the four parameters for student 2.
ps.addBatch();

// Student 3
// Set the four parameters for student 3.
ps.addBatch();

// Execute all three insertions.
int[] results = ps.executeBatch();
```

Notice that we call `addBatch()` three times but `executeBatch()` only once!

This is the JDBC batch API documented by Oracle.

//Step 2
## **Step 2 — Prepare the Maven project**

We'll use your existing Java + PostgreSQL setup and add HikariCP for connection pooling. No need to recreate the project if you already have a working Maven project.

### **2.1 Check your project structure**

For this mini-project, we'll use:

```
StudentManagementSystem/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── student/
│                   ├── Main.java
│                   ├── DBConnection.java
│                   ├── Student.java
│                   └── StudentDAO.java
└── pom.xml
```

### **2.2 Check your Maven dependencies**

Open `pom.xml`. You should have the PostgreSQL driver and HikariCP dependencies.

Add these inside the `<dependencies>` section of your `pom.xml`:

**1. PostgreSQL JDBC driver**

You may already have this dependency:

```
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.7.14</version>
</dependency>
```

**2. HikariCP connection pool**

Add this if it isn't already present:

```
<dependency>
    <groupId>com.zaxxer</groupId>
    <artifactId>HikariCP</artifactId>
    <version>6.3.0</version>
</dependency>
```

### **2.3 Reload Maven**

In VS Code:

1. Save `pom.xml`.
2. Open the Command Palette with `Ctrl + Shift + P`.
3. Search for **Maven: Reload Project** and run it.
4. Wait for Maven to download the dependencies.
5. Open the terminal and run:

```
mvn clean compile
```

Expected result: BUILD SUCCESS


//Step3
## **Step 3 — Create the Student model class**

First, let's understand why we need this class.

A `Student` object represents one student in our application. Instead of passing individual values like name, age, course, and marks everywhere, we'll group them into one object.

### **3.1 Create&#x20;**`Student.java`

Inside `com.student`, create a file named `Student.java`.

```
package com.student;

import java.math.BigDecimal;

public class Student {

    private int id;
    private String name;
    private int age;
    private String course;
    private BigDecimal marks;

    public Student(int id, String name, int age,
                   String course, BigDecimal marks) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.course = course;
        this.marks = marks;
    }

    public Student(String name, int age,
                   String course, BigDecimal marks) {
        this.name = name;
        this.age = age;
        this.course = course;
        this.marks = marks;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getCourse() {
        return course;
    }

    public BigDecimal getMarks() {
        return marks;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public void setMarks(BigDecimal marks) {
        this.marks = marks;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", course='" + course + '\'' +
                ", marks=" + marks +
                '}';
    }
}
```

### **3.2 Understand the important parts**

| Code                     | Purpose                                       |
| ------------------------ | --------------------------------------------- |
| `private` fields         | Encapsulate student data                      |
| Constructor with `id`    | Creates a student retrieved from the database |
| Constructor without `id` | Creates a new student before insertion        |
| Getters                  | Read field values                             |
| Setters                  | Modify field values                           |
| `toString()`             | Displays student information                  |

**Why&#x20;**`BigDecimal`**&#x20;for marks?**

Your PostgreSQL column uses `NUMERIC(5,2)`. Java's `BigDecimal` represents decimal values accurately, unlike `float` or `double`, which can introduce rounding errors.

### **3.3 Your task**

1. Create `Student.java`.
2. Copy the code.
3. Save the file.
4. Run:

```
mvn clean compile
```

//Step 4
## Step 4 — Create `DBConnection.java`
Now we'll create a shared database connection pool using HikariCP.

**Why do we need this?**

Instead of creating a new database connection every time we perform CRUD operations, HikariCP manages reusable connections.

Create `DBConnection.java` inside `com.student.
package com.student`;

```
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public class DBConnection {

    private static final HikariDataSource dataSource;

    static {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl("jdbc:postgresql://localhost:5432/studentdb");
        config.setUsername(System.getenv("DB_USERNAME"));
        config.setPassword(System.getenv("DB_PASSWORD"));

        config.setMaximumPoolSize(5);

        dataSource = new HikariDataSource(config);
    }

    public static DataSource getDataSource() {
        return dataSource;
    }

    public static void closePool() {
        dataSource.close();
    }
}
```

#### Understand the important methods
- `HikariConfig`: configures the connection pool.
- `setJdbcUrl()`: specifies the PostgreSQL database.
- `setUsername() / setPassword()`: reads your credentials from environment variables.
- `setMaximumPoolSize(5)`: allows at most five pooled connections.
- `new HikariDataSource(config)`: creates the connection pool.
- `getDataSource()`: provides access to the shared pool.
- `closePool()`: shuts down the pool when the application exits.

**Important:** The static initialization creates the pool once, rather than creating a new pool for every database operation.

If you have a question of what this block of code does 
```
static {
    // Code to initialize static data
}
```
Then [Click Me](./StaticInitializationBlock.md)

//Step 5
### Step 5 — Test the database connection
Before implementing CRUD operations, let's verify that our HikariCP pool can actually connect to PostgreSQL.

Open `Main.java` and add:
```
package com.student;

import java.sql.Connection;
import javax.sql.DataSource;

public class Main {

    public static void main(String[] args) {

        try {
            DataSource dataSource = DBConnection.getDataSource();

            try (Connection con = dataSource.getConnection()) {

                if (con.isValid(5)) {
                    System.out.println("Database connected successfully!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConnection.closePool();
        }
    }
}
```


#### Understand the important parts
- `DBConnection.getDataSource()` retrieves our shared pool.
- `dataSource.getConnection()` borrows a connection from HikariCP.
- `con.isValid(5)` checks whether the connection is valid, with a timeout of up to five seconds.
- `try-with-resources` automatically closes the borrowed connection, returning it to the pool.
- `DBConnection.closePool()` shuts down the pool when the application finishes.

**Important:** Closing `con` does not shut down the pool. It returns the connection to HikariCP.

//Step 6
## **Step 6 — Create&#x20;**`StudentDAO.java`

**DAO** stands for *Data Access Object*.

Its responsibility is to communicate with the database. We'll keep SQL queries and JDBC operations inside this class rather than mixing them into `Main.java`.

Our DAO will eventually contain:

| Method             | Responsibility             |
| ------------------ | -------------------------- |
| `createStudents()` | Insert exactly 3 students  |
| `getAllStudents()` | Retrieve all students      |
| `getStudentById()` | Search by ID               |
| `updateStudent()`  | Update student information |
| `deleteStudent()`  | Delete a student           |

We'll implement and test one operation at a time.

### **6.1 Create the class**

Inside `com.student`, create `StudentDAO.java`.

Start with this code:

### **6.2 Implement the first operation:&#x20;**`createStudents()`

Add the following code to `StudentDAO.java`:

```
package com.student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import javax.sql.DataSource;

public class StudentDAO {

    private final DataSource dataSource;

    public StudentDAO() {
        this.dataSource = DBConnection.getDataSource();
    }

    public void createStudents(List<Student> students)
            throws SQLException {

        if (students.size() != 3) {
            throw new IllegalArgumentException(
                "Exactly 3 students must be inserted."
            );
        }

        String sql = """
                INSERT INTO students (name, age, course, marks)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = dataSource.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                for (Student student : students) {

                    ps.setString(1, student.getName());
                    ps.setInt(2, student.getAge());
                    ps.setString(3, student.getCourse());
                    ps.setBigDecimal(4, student.getMarks());

                    ps.addBatch();
                }

                int[] results = ps.executeBatch();

                con.commit();

                System.out.println(
                    results.length + " students inserted successfully!"
                );

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }
}
```

### **6.3 Understand the important concepts**

**1. Why&#x20;**`DataSource`**?**

```
private final DataSource dataSource;
```

It holds a reference to our shared HikariCP connection pool.

**2. Why&#x20;**`setAutoCommit(false)`**?**

```
con.setAutoCommit(false);
```

We want all three insertions to be treated as one transaction.

If an insertion fails, we can roll back the transaction rather than leave a partially completed batch.

**3. What does&#x20;**`addBatch()`**&#x20;do?**

```
ps.addBatch();
```

It adds the current set of SQL parameter values to the batch.

We call it three times, once for each student.

**4. What does&#x20;**`executeBatch()`**&#x20;do?**

```
int[] results = ps.executeBatch();
```

It executes the accumulated batch of SQL operations.

**5. Why&#x20;**`commit()`**?**

```
con.commit();
```

It permanently commits the successful transaction.

### **6.4 Test our first CRUD operation**

Temporarily replace the contents of `Main.java` with:

```
package com.student;

import java.math.BigDecimal;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        StudentDAO studentDAO = new StudentDAO();

        List<Student> students = List.of(

            new Student(
                "Ram", 21, "Java",
                new BigDecimal("85.50")
            ),

            new Student(
                "Sita", 22, "Python",
                new BigDecimal("90.00")
            ),

            new Student(
                "Hari", 20, "Spring Boot",
                new BigDecimal("88.75")
            )
        );

        try {
            studentDAO.createStudents(students);

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            DBConnection.closePool();
        }
    }
}
```

Run `Main.java`.

Expected output

```
3 students inserted successfully!
```

Then execute this SQL in PostgreSQL:

```
SELECT * FROM students;
```

You should see the three newly inserted students.


//Step 7
## Step 7 — Read Operation
Now let's implement two methods:
1. `getAllStudents()` — retrieve every student.
2. `getStudentById(int id)` — retrieve one student using their ID.

### 7.1 Create a reusable mapping method
Before implementing the two methods, understand this:

When PostgreSQL returns a row, JDBC gives us a `ResultSet`. We need to convert each row into a Java Student object.

Add this private method inside `StudentDAO.java`:
```
private Student mapStudent(java.sql.ResultSet rs)
        throws SQLException {

    return new Student(
        rs.getInt("id"),
        rs.getString("name"),
        rs.getInt("age"),
        rs.getString("course"),
        rs.getBigDecimal("marks")
    );
}
```

This method maps database columns to Java object fields.

### 7.2 Implement `getAllStudents()`
Add this method inside `StudentDAO.java`:
```
public List<Student> getAllStudents() throws SQLException {

    String sql = "SELECT * FROM students";

    List<Student> students = new java.util.ArrayList<>();

    try (Connection con = dataSource.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         java.sql.ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            students.add(mapStudent(rs));
        }
    }

    return students;
}
```

#### How does it work?
- `executeQuery()` executes a SELECT statement.
- `rs.next()` moves to the next row.
- `mapStudent(rs)` converts the current row into a Student.
- `students.add()` stores the object in our list.
- Finally, we return the complete list.

### 7.3 Implement `getStudentById()`
Add this method:
```
public Student getStudentById(int id) throws SQLException {

    String sql = "SELECT * FROM students WHERE id = ?";

    try (Connection con = dataSource.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, id);

        try (java.sql.ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return mapStudent(rs);
            }
        }
    }

    return null;
}
```

Notice that we use `?` as a parameter placeholder and `setInt()` to supply the ID. This is safer than concatenating user input into SQL.

### Step 7.4 Test both methods
Temporarily update `Main.java`:
```
package com.student;

import java.sql.SQLException;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        StudentDAO studentDAO = new StudentDAO();

        try {
            System.out.println("===== ALL STUDENTS =====");

            List<Student> students = studentDAO.getAllStudents();

            for (Student student : students) {
                System.out.println(student);
            }

            System.out.println("\n===== SEARCH STUDENT =====");

            Student student = studentDAO.getStudentById(1);

            if (student != null) {
                System.out.println(student);
            } else {
                System.out.println("Student not found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();

        } finally {
            DBConnection.closePool();
        }
    }
}
```

Run the application.

**Expected behavior:** It displays all students, followed by the student whose ID is `1` (assuming that ID exists).

### One important distinction to remember
- `executeQuery()` → Used for SELECT; returns a ResultSet.
- `executeUpdate() `→ Used for INSERT, UPDATE and DELETE; returns the number of affected rows.

//Step 8
# **Step 8 — Update and Delete Operations**

We'll implement both methods inside `StudentDAO.java`.

## **8.1 Update operation**

**Goal:** Update an existing student's information using their ID.

For example, suppose student ID `1` changes their course to Spring AI and marks to `95.50`.

Our SQL query:

```
UPDATE students
SET name = ?, age = ?, course = ?, marks = ?
WHERE id = ?;
```

Add this method inside `StudentDAO.java`:

```
public boolean updateStudent(Student student) throws SQLException {

    String sql = """
            UPDATE students
            SET name = ?, age = ?, course = ?, marks = ?
            WHERE id = ?
            """;

    try (Connection con = dataSource.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, student.getName());
        ps.setInt(2, student.getAge());
        ps.setString(3, student.getCourse());
        ps.setBigDecimal(4, student.getMarks());
        ps.setInt(5, student.getId());

        int rows = ps.executeUpdate();

        return rows > 0;
    }
}
```

### **Understand the important part**

```
int rows = ps.executeUpdate();
```

This returns the number of rows affected.

```
return rows > 0;
```

- `true` → Student was successfully updated.
- `false` → No student with that ID was found.

## **8.2 Delete operation**

**Goal:** Delete a student using their ID.

SQL query:

```
DELETE FROM students WHERE id = ?;
```

Add this method inside `StudentDAO.java`:

```
public boolean deleteStudent(int id) throws SQLException {

    String sql = "DELETE FROM students WHERE id = ?";

    try (Connection con = dataSource.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        return rows > 0;
    }
}
```

The logic is similar to Update. We execute the DELETE query and check how many rows were affected.

## **8.3 Test Update and Delete**

Temporarily replace your `Main.java` with:

```
package com.student;

import java.math.BigDecimal;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        StudentDAO dao = new StudentDAO();

        try {

            // UPDATE
            Student updatedStudent = new Student(
                    1,
                    "Ram",
                    21,
                    "Spring AI",
                    new BigDecimal("95.50")
            );

            boolean updated = dao.updateStudent(updatedStudent);

            System.out.println(
                    updated ? "Student updated successfully!"
                            : "Student not found!"
            );

            // DELETE
            boolean deleted = dao.deleteStudent(2);

            System.out.println(
                    deleted ? "Student deleted successfully!"
                            : "Student not found!"
            );

        } catch (SQLException e) {
            e.printStackTrace();

        } finally {
            DBConnection.closePool();
        }
    }
}
```

Assumption: Student IDs 1 and 2 exist. Adjust them if your database has different IDs.

### **Expected output**

```
Student updated successfully!
Student deleted successfully!
```

Verify the changes in PostgreSQL:

```
SELECT * FROM students;
```

You should see:

- Student ID 1 with updated course and marks.
- Student ID 2 removed.

