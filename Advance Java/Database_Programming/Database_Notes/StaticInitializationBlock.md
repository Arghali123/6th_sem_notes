

It looks like a method, but it isn't a method. Let's understand it step by step.

## **1. What is a static initialization block?**

A static initialization block is a block of code inside a class that executes **automatically when the JVM initializes that class**.

Syntax:

```
static {
    // Code to initialize static data
}
```

Notice:

- It has the `static` keyword.
- It doesn't have a method name.
- It doesn't have a return type.
- You don't call it manually.

## **2. Why are we using it in DBConnection?**

Look at this declaration:

```
private static final HikariDataSource dataSource;
```

We declared a static variable, but we haven't assigned any value to it yet.

We need to initialize it exactly once before using it.

That's why we use:

```
static {
    HikariConfig config = new HikariConfig();

    config.setJdbcUrl("jdbc:postgresql://localhost:5432/studentdb");
    config.setUsername(System.getenv("DB_USERNAME"));
    config.setPassword(System.getenv("DB_PASSWORD"));

    config.setMaximumPoolSize(5);

    dataSource = new HikariDataSource(config);
}
```

When Java initializes `DBConnection`, this block runs automatically and creates the connection pool.

### **3. How does it execute?**

**1. JVM initializes&#x20;**`DBConnection`

**2. Static initialization block executes**

**3. HikariConfig is configured**

**4. HikariDataSource creates the pool**

**5.&#x20;**`dataSource`**&#x20;is ready to use**

For example, when another class first calls:

```
DataSource ds = DBConnection.getDataSource();
```

Java initializes `DBConnection` before executing `getDataSource()`. Therefore, the static block runs first.

## **4. Why not put everything inside a normal method?**

We could write:

```
public static DataSource getDataSource() {
    HikariConfig config = new HikariConfig();

    config.setJdbcUrl("jdbc:postgresql://localhost:5432/studentdb");
    config.setUsername(System.getenv("DB_USERNAME"));
    config.setPassword(System.getenv("DB_PASSWORD"));

    config.setMaximumPoolSize(5);

    return new HikariDataSource(config);
}
```

But there's a problem!

Every time we call `getDataSource()`, it creates a **new connection pool**.

Imagine calling this method 10 times. You could accidentally create 10 different pools!

Our static initialization block avoids that by creating the pool once and reusing it.

## **5. Remember this distinction**

| Feature                 | Static block                | Static method               |
| ----------------------- | --------------------------- | --------------------------- |
| Has a name?             | No                          | Yes                         |
| Called manually?        | No                          | Yes                         |
| Executes automatically? | During class initialization | No                          |
| Main purpose            | Initialize static data      | Perform reusable operations |
