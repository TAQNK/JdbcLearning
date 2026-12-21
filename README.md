# JDBC --- Complete Backend Developer Notes

> A practical, industry-oriented guide to Java Database Connectivity
> (JDBC), from first connection to production-grade database
> engineering.
>
> **Stack used in examples:** Java 21+, Maven, PostgreSQL, PostgreSQL
> JDBC Driver.\
> **Audience:** Java learners preparing for backend development, Spring
> Boot, Hibernate/JPA, and backend interviews.

------------------------------------------------------------------------

## Table of Contents

1.  [What Is JDBC?](#1-what-is-jdbc)
2.  [Why JDBC Exists](#2-why-jdbc-exists)
3.  [JDBC Architecture and Internal
    Flow](#3-jdbc-architecture-and-internal-flow)
4.  [Where JDBC Fits in Industry](#4-where-jdbc-fits-in-industry)
5.  [Project Setup](#5-project-setup)
6.  [Database Connection
    Fundamentals](#6-database-connection-fundamentals)
7.  [Core JDBC API Components](#7-core-jdbc-api-components)
8.  [Executing SQL](#8-executing-sql)
9.  [ResultSet and Data Mapping](#9-resultset-and-data-mapping)
10. [CRUD and the DAO Pattern](#10-crud-and-the-dao-pattern)
11. [Resource Management](#11-resource-management)
12. [SQL Injection and Query Safety](#12-sql-injection-and-query-safety)
13. [Transactions and ACID](#13-transactions-and-acid)
14. [Concurrency, Isolation, and
    Locking](#14-concurrency-isolation-and-locking)
15. [Connection Management and
    Pooling](#15-connection-management-and-pooling)
16. [Batch Processing](#16-batch-processing)
17. [Pagination and Large Result
    Sets](#17-pagination-and-large-result-sets)
18. [Generated Keys and Stored
    Procedures](#18-generated-keys-and-stored-procedures)
19. [Metadata, Warnings, and
    Exceptions](#19-metadata-warnings-and-exceptions)
20. [Large Objects and Data Types](#20-large-objects-and-data-types)
21. [Performance and Production
    Practices](#21-performance-and-production-practices)
22. [JDBC in Spring, Hibernate, and
    JPA](#22-jdbc-in-spring-hibernate-and-jpa)
23. [Real-World Industry Workflows](#23-real-world-industry-workflows)
24. [Advanced Backend Concepts](#24-advanced-backend-concepts)
25. [Testing JDBC Applications](#25-testing-jdbc-applications)
26. [Common Mistakes](#26-common-mistakes)
27. [Interview and Conceptual Question
    Bank](#27-interview-and-conceptual-question-bank)
28. [Hands-On Project Roadmap](#28-hands-on-project-roadmap)
29. [Recommended Learning Sequence](#29-recommended-learning-sequence)
30. [Official References](#30-official-references)

------------------------------------------------------------------------

## 1. What Is JDBC?

**JDBC (Java Database Connectivity)** is a standard Java API used by
Java applications to communicate with relational databases.

It provides interfaces and classes for:

-   Establishing database connections.
-   Sending SQL statements.
-   Supplying parameters to SQL queries.
-   Reading query results.
-   Managing transactions.
-   Retrieving generated keys.
-   Inspecting database and result-set metadata.
-   Handling database errors.

JDBC is an API, not a database and not itself a database driver.

### JDBC API vs JDBC Driver

  -----------------------------------------------------------------------
  JDBC API                            JDBC Driver
  ----------------------------------- -----------------------------------
  Standard Java programming interface Database-specific implementation

  Defines interfaces such as          Implements communication with a
  `Connection` and                    particular database
  `PreparedStatement`                 

  Designed to provide a consistent    Handles database-specific protocol
  programming model                   and behaviour

  Part of the Java platform           Added as a dependency for the
  (`java.sql`, `javax.sql`)           selected database
  -----------------------------------------------------------------------

Examples:

-   `java.sql.Connection` --- JDBC interface.
-   `java.sql.PreparedStatement` --- JDBC interface.
-   `org.postgresql.Driver` --- PostgreSQL JDBC driver.
-   `com.mysql.cj.jdbc.Driver` --- MySQL Connector/J driver.

The driver translates JDBC operations into the database's communication
protocol and converts database responses into JDBC objects.

------------------------------------------------------------------------

## 2. Why JDBC Exists

Java applications and databases are separate systems. A Java application
needs a defined way to send database requests and interpret database
responses.

Without a common API, application code would need to depend directly on
each database vendor's proprietary interface.

JDBC provides a standard abstraction:

-   Application code uses familiar JDBC interfaces.
-   A vendor-specific driver handles communication with the chosen
    database.
-   A database can often be changed with limited application changes.

**Portability is not automatic.** SQL syntax, data types, generated-key
behaviour, locking features, stored procedures, and database-specific
functions can differ between database engines. Changing the driver may
therefore require SQL and schema changes.

### Why this matters in backend development

JDBC gives developers control over SQL and database interactions.
Understanding it makes higher-level technologies such as Spring JDBC,
MyBatis, Hibernate, and Spring Data JPA easier to reason about.

------------------------------------------------------------------------

## 3. JDBC Architecture and Internal Flow

A typical JDBC interaction has these parts:

1.  **Java application:** Contains controllers, services,
    repositories/DAOs, and business logic.
2.  **JDBC API:** Provides interfaces such as `Connection`, `Statement`,
    `PreparedStatement`, and `ResultSet`.
3.  **JDBC driver:** Implements the database-specific communication.
4.  **Database server:** Parses and plans SQL, executes statements,
    applies constraints and transaction rules, and reads or writes
    stored data.

### Connection flow

When application code requests a connection:

1.  The application calls `DriverManager.getConnection(...)` or obtains
    a connection from a `DataSource`.
2.  `DriverManager` selects a registered driver capable of handling the
    JDBC URL, or the configured `DataSource` creates or borrows a
    connection.
3.  The driver establishes the required network communication with the
    database server.
4.  The database authenticates the supplied credentials and establishes
    a session.
5.  The driver returns a JDBC `Connection` object to the application.
6.  The application creates statements and executes SQL through that
    connection.

The exact internal implementation depends on the driver and database.

### Query flow

1.  Java creates a `PreparedStatement`.
2.  Java binds values to its parameters.
3.  The driver sends the statement and parameter values to the database.
4.  The database parses/plans and executes the SQL.
5.  The database sends the result or update count.
6.  The driver exposes the result through a `ResultSet` or an update
    count.
7.  Java reads the result and maps it into application objects.
8.  The application closes the result set, statement, and connection (or
    returns a pooled connection).

### Important distinction

JDBC does not execute SQL inside the Java process. The database server
performs the database work. JDBC is the application-side API and driver
pathway used to request that work.

------------------------------------------------------------------------

## 4. Where JDBC Fits in Industry

JDBC remains important because many Java database technologies use it
directly or indirectly.

  -----------------------------------------------------------------------
  Industry/application    Typical database work   Why reliable
                                                  JDBC/database handling
                                                  matters
  ----------------------- ----------------------- -----------------------
  Banking                 Transfers, balances,    Multiple updates must
                          statements, ledger      be atomic and auditable
                          entries                 

  E-commerce              Orders, payments,       Concurrent purchases
                          inventory, customer     must not oversell stock
                          records                 

  Education/LMS           Enrollment, grades,     Relationships and
                          courses, attendance     transaction consistency
                                                  matter

  Payment processing      Payment state,          Duplicate requests and
                          reconciliation,         uncertain outcomes must
                          idempotency records     be handled safely

  Enterprise systems      Employee, payroll,      Data integrity, access
                          procurement, reporting  control, and audit
                                                  trails are essential

  Analytics/reporting     Aggregations, joins,    Query design and memory
                          exports, large result   management affect
                          sets                    performance

  Logistics               Shipments, tracking     High-volume updates and
                          events, warehouse       reliable event
                          inventory               processing matter
  -----------------------------------------------------------------------

### Example: E-commerce checkout

A typical checkout may involve:

1.  Validate the customer and cart.
2.  Verify product prices and availability using authoritative database
    values.
3.  Reserve or decrement inventory safely.
4.  Create an order and its order-item rows.
5.  Record payment state or a payment attempt.
6.  Commit the database transaction.
7.  Trigger external work, such as payment-provider calls or message
    publication, using an appropriate distributed workflow.

Do not assume a database transaction can atomically include an unrelated
payment provider or message broker. Those systems require additional
patterns, such as idempotency, retries, sagas, or the transactional
outbox.

### Example: Banking transfer

A transfer may debit one account, credit another, and create ledger
records. These database changes should be committed together. If a
required step fails, the transaction should be rolled back. Production
financial systems also need authorization, auditability, idempotency,
reconciliation, and carefully designed concurrency controls.

------------------------------------------------------------------------

## 5. Project Setup

### Prerequisites

-   JDK 21 or another supported JDK.
-   IntelliJ IDEA or another Java IDE.
-   Maven.
-   PostgreSQL installed and running.
-   Basic SQL knowledge.

### Create a Maven project

Example structure:

``` text
JdbcLearning/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/example/jdbc/
        │       ├── Main.java
        │       ├── config/
        │       ├── dao/
        │       ├── model/
        │       └── service/
        └── resources/
```

### Add the PostgreSQL JDBC dependency

Use the current version recommended by the official PostgreSQL JDBC
documentation. Example Maven coordinates:

``` xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.7.15</version>
</dependency>
```

Check the official release page before using a version in a new project.

### Create a practice database

``` sql
CREATE DATABASE jdbc_lab;
```

Connect to `jdbc_lab`, then create a table:

``` sql
CREATE TABLE customers (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    balance NUMERIC(12, 2) NOT NULL CHECK (balance >= 0),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

### Why Maven?

Maven manages dependencies, versions, build lifecycle, and project
structure. It downloads the JDBC driver and places it on the project's
classpath.

------------------------------------------------------------------------

## 6. Database Connection Fundamentals

### JDBC URL structure

A PostgreSQL JDBC URL commonly looks like:

``` text
jdbc:postgresql://localhost:5432/jdbc_lab
```

Parts:

-   `jdbc` --- JDBC URL prefix.
-   `postgresql` --- driver/database subprotocol.
-   `localhost` --- database host.
-   `5432` --- database port (may differ in a local installation).
-   `jdbc_lab` --- database name.

### Credentials and configuration

Do not commit database passwords to Git. Use environment variables,
deployment configuration, or a managed secrets system.

Common configuration values:

-   JDBC URL.
-   Database username.
-   Database password.
-   Connection timeout.
-   Pool size.
-   SSL settings where required.

### DriverManager

`DriverManager` is a straightforward way to obtain connections and is
useful for learning and small utilities.

### DataSource

`DataSource` is the preferred connection-factory abstraction for managed
application environments. It can be configured with pooling,
credentials, and other connection properties.

### Is `Class.forName()` required?

Older JDBC examples explicitly load a driver:

``` java
Class.forName("org.postgresql.Driver");
```

Modern JDBC drivers normally register themselves through Java's
service-provider mechanism when the driver is on the classpath. Explicit
loading is usually unnecessary.

### Connection lifecycle

A connection is a resource. Acquire it for a unit of work, use it, and
close it promptly. In pooled applications, closing the logical
connection normally returns it to the pool rather than physically
closing the underlying database connection.

------------------------------------------------------------------------

## 7. Core JDBC API Components

### 7.1 DriverManager

A utility class that selects a registered driver for a JDBC URL and
provides a connection.

Best suited to simple examples and basic connection acquisition.

### 7.2 DataSource

A connection factory abstraction. Commonly used with connection pools in
production applications.

### 7.3 Connection

Represents a database connection/session from the application's
perspective.

Responsibilities include:

-   Creating statements.
-   Managing auto-commit.
-   Starting and completing transactions.
-   Setting transaction isolation.
-   Creating savepoints.
-   Inspecting connection state.

A `Connection` should generally not be shared concurrently between
unrelated application threads.

### 7.4 Statement

Executes SQL without parameter placeholders. It can be suitable for
fixed SQL, but string concatenation with user-controlled input is
unsafe.

### 7.5 PreparedStatement

Executes parameterized SQL. It supports typed parameter binding and is
the normal choice for queries involving values from users or application
data.

Benefits:

-   Helps prevent SQL injection through parameter binding.
-   Makes parameter types explicit.
-   Improves readability and maintainability.
-   May enable driver/server-side statement reuse or preparation,
    depending on configuration and driver behaviour.

Parameter placeholders represent values, not SQL identifiers. They
cannot directly substitute table names, column names, or sort
directions.

### 7.6 CallableStatement

Used to invoke stored procedures and supported database functions. It
can accept input, output, and input/output parameters.

### 7.7 ResultSet

Represents tabular query output. It provides a cursor for reading rows
and getter methods for retrieving column values.

### 7.8 ResultSetMetaData

Provides information about the columns in a result set, such as column
count, labels, and SQL types.

### 7.9 DatabaseMetaData

Provides information about the database, driver, supported features, and
schema metadata.

------------------------------------------------------------------------

## 8. Executing SQL

JDBC offers three commonly discussed execution methods:

  -----------------------------------------------------------------------
  Method                  Typical use             Return value
  ----------------------- ----------------------- -----------------------
  `executeQuery()`        A query expected to     `ResultSet`
                          return a result set,    
                          usually `SELECT`        

  `executeUpdate()`       `INSERT`, `UPDATE`,     Affected-row count or
                          `DELETE`, and some DDL  other update count
                          statements              

  `execute()`             Statements that may     Boolean indicating
                          produce a result set or whether the first
                          update count            result is a `ResultSet`
  -----------------------------------------------------------------------

### Why affected-row counts matter

An update count of zero can mean that no row matched the condition. An
application should not assume that an update succeeded merely because no
exception occurred.

For example, an inventory update should verify that the expected row was
affected.

### SQL statements and business meaning

-   `INSERT` creates records.
-   `SELECT` reads records.
-   `UPDATE` changes records.
-   `DELETE` removes records.
-   DDL statements create or alter database structures.
-   Stored procedure calls execute database-side routines.

------------------------------------------------------------------------

## 9. ResultSet and Data Mapping

### Cursor behaviour

A newly created `ResultSet` cursor is positioned before the first row.
Calling `next()` advances to the next row and returns `true` when a row
is available. It returns `false` when no more rows remain.

JDBC column indexes are **1-based**, not 0-based.

### Reading by label or index

Reading by column label is often easier to maintain:

-   `getLong("id")`
-   `getString("email")`
-   `getBigDecimal("balance")`

Reading by index can be useful in tightly controlled queries, but it is
more sensitive to column ordering.

### SQL NULL vs Java primitive defaults

A subtle issue: primitive getters such as `getInt()` return a primitive
value. If the SQL column is `NULL`, `getInt()` returns `0`; call
`wasNull()` immediately after that getter to determine whether the SQL
value was actually null.

For nullable values, wrapper types and typed `getObject()` calls can
make the distinction clearer.

### Mapping rows to Java objects

Do not expose a live `ResultSet` to the web/controller layer. Map rows
into Java objects such as records or DTOs while the result set is open.

Example model:

``` java
public record Customer(
    long id,
    String fullName,
    String email,
    BigDecimal balance
) {}
```

Benefits:

-   Separates database access from API response design.
-   Avoids leaking JDBC resource lifecycles across layers.
-   Makes testing and business logic easier.
-   Allows the application to transform or validate data.

### One row vs many rows

A query that expects one record should explicitly handle the zero-row
and multiple-row cases. A query returning a collection should iterate
through the complete result set and map each row.

------------------------------------------------------------------------

## 10. CRUD and the DAO Pattern

CRUD means Create, Read, Update, and Delete.

### DAO (Data Access Object)

The DAO pattern isolates database access code from business logic.

Typical responsibilities:

-   Build and execute SQL.
-   Bind parameters.
-   Map result rows to Java objects.
-   Translate database outcomes into application-level results.
-   Manage JDBC resources within the intended transaction boundary.

### Service layer

The service layer contains business rules and coordinates operations. It
is commonly the correct place to define a business transaction that
spans multiple DAO/repository operations.

### Typical layered architecture

``` text
React / Browser / Mobile Client
             |
          HTTP API
             |
         Controller
             |
          Service
      (business rules,
       transaction boundary)
             |
       DAO / Repository
             |
        JDBC / Spring JDBC
             |
       DataSource / Pool
             |
         JDBC Driver
             |
       Database Server
```

### Why separate layers?

-   Controllers handle transport concerns.
-   Services coordinate use cases and transactions.
-   DAOs/repositories handle persistence.
-   Models/DTOs represent data.

This makes the application easier to test, maintain, and evolve.

### CRUD design considerations

-   Validate input before database operations.
-   Enforce important invariants with database constraints too.
-   Use parameterized SQL.
-   Check affected-row counts.
-   Avoid returning raw JDBC objects outside the persistence layer.
-   Choose appropriate return types, such as `Optional<T>` for a
    possibly absent single record.
-   Use transactions when multiple changes must succeed together.

------------------------------------------------------------------------

## 11. Resource Management

Important JDBC resources include:

-   `Connection`
-   `Statement` / `PreparedStatement`
-   `ResultSet`

They should be closed promptly to release database and application
resources.

### Try-with-resources

JDBC resources implement `AutoCloseable`, so Java's try-with-resources
statement can close them automatically, including when exceptions occur.

Use nested try-with-resources when a connection, statement, and result
set are all needed.

### Why resource leaks are serious

A leaked connection may remain checked out from a pool. Enough leaked
connections can exhaust the pool, causing otherwise healthy application
requests to wait or fail.

### Close order

Nested try-with-resources naturally closes resources in reverse
declaration order: result set, statement, then connection.

### Pooled connections

Calling `close()` on a connection obtained from a pool normally returns
the logical connection to the pool. It is still essential to close it.

------------------------------------------------------------------------

## 12. SQL Injection and Query Safety

SQL injection occurs when untrusted input is incorporated into SQL
syntax in a way that changes the query's meaning.

Unsafe approach:

-   Build SQL by concatenating raw user input.

Safer approach:

-   Use `PreparedStatement`.
-   Bind values using the correct setter.
-   Validate input according to business rules.
-   Use least-privilege database accounts.
-   Avoid exposing raw SQL errors to clients.

### Dynamic SQL identifiers

Placeholders cannot represent table names, column names, or `ASC`/`DESC`
keywords. If a query needs a dynamic sort column, map the user's choice
to a fixed allowlist of known column names. Never concatenate arbitrary
user input into SQL identifiers.

### Defence in depth

Parameterized SQL is essential, but it does not replace authorization,
validation, least privilege, secure credential handling, or careful
error handling.

------------------------------------------------------------------------

## 13. Transactions and ACID

A transaction groups database operations into one logical unit of work.

### Auto-commit

A JDBC connection commonly starts with auto-commit enabled. In this
mode, each completed statement is committed automatically according to
JDBC/database semantics.

For a multi-statement transaction:

1.  Disable auto-commit.
2.  Execute all required statements using the same connection.
3.  Commit if every required operation succeeds.
4.  Roll back if the transaction must be cancelled.
5.  Restore or close the connection safely.

### ACID properties

  -----------------------------------------------------------------------
  Property                Meaning                 Banking example
  ----------------------- ----------------------- -----------------------
  Atomicity               All transaction         Debit and credit belong
                          operations succeed or   together
                          none are committed      

  Consistency             Transactions preserve   Balance and foreign-key
                          defined integrity rules constraints remain
                                                  valid

  Isolation               Concurrent transactions Concurrent transfers do
                          are controlled to avoid not corrupt balances
                          invalid interference    

  Durability              Committed changes       A committed transfer
                          survive failures        remains persisted
                          covered by the          
                          database's durability   
                          guarantees              
  -----------------------------------------------------------------------

### Why the same connection matters

A transaction belongs to a database connection/session. If two DAO
methods independently acquire different connections, their operations
are not automatically part of one transaction.

The service layer should coordinate the same transaction context across
all participating database operations.

### Rollback

Rollback cancels the uncommitted work in the current transaction. It
does not undo a transaction that has already committed.

### Savepoints

A savepoint marks a position inside a transaction. Rolling back to it
can undo work performed after that point while retaining earlier
uncommitted work.

### Transaction boundaries

Keep transactions focused and reasonably short. Avoid waiting on user
input or making slow external network calls while holding database locks
or a connection unnecessarily.

------------------------------------------------------------------------

## 14. Concurrency, Isolation, and Locking

Concurrent requests can read and modify the same records. Database
correctness requires deliberate concurrency control.

### Common anomalies

-   **Dirty read:** A transaction reads another transaction's
    uncommitted changes.
-   **Non-repeatable read:** A transaction reads the same row twice and
    sees a different committed value.
-   **Phantom read:** Repeating a condition-based query returns a
    different set of matching rows because another transaction changed
    qualifying records.
-   **Lost update:** One transaction's update overwrites another
    transaction's change without detecting the conflict.

### JDBC isolation levels

  -----------------------------------------------------------------------
  JDBC isolation level                General guarantee
  ----------------------------------- -----------------------------------
  `TRANSACTION_READ_UNCOMMITTED`      Weakest standard isolation; may
                                      permit dirty reads

  `TRANSACTION_READ_COMMITTED`        Prevents dirty reads

  `TRANSACTION_REPEATABLE_READ`       Prevents dirty and non-repeatable
                                      reads

  `TRANSACTION_SERIALIZABLE`          Strongest standard isolation;
                                      transactions behave as if
                                      serialized, subject to database
                                      implementation
  -----------------------------------------------------------------------

Database engines differ in their exact implementations. For example,
PostgreSQL treats `READ UNCOMMITTED` as `READ COMMITTED`.

### Pessimistic locking

A query such as `SELECT ... FOR UPDATE` can lock selected rows for the
transaction so conflicting updates must wait.

Use when the application needs to read a record and then make a
coordinated decision based on it.

Trade-offs:

-   Waiting and lock contention.
-   Risk of deadlocks.
-   Longer transactions can reduce throughput.

### Optimistic locking

Use a version column or equivalent condition. An update succeeds only if
the record's version is still the expected version.

If zero rows are updated, another transaction may have changed the
record. The application can retry or report a conflict.

### Inventory example

For a product with one unit remaining, avoid a separate unprotected read
followed by an unconditional decrement.

Use one conditional update:

``` sql
UPDATE products
SET stock = stock - 1
WHERE id = ?
  AND stock >= 1;
```

Check the affected-row count. One updated row indicates a successful
reservation; zero means the condition was not satisfied or the record
did not exist.

### Deadlocks

A deadlock occurs when transactions wait on each other's locks in a
cycle.

Ways to reduce risk:

-   Acquire locks in a consistent order.
-   Keep transactions short.
-   Update only required rows.
-   Use appropriate indexes.
-   Retry transactions that fail with a retryable deadlock/serialization
    error, with bounded retries and backoff.

------------------------------------------------------------------------

## 15. Connection Management and Pooling

### Why connection creation is expensive

Establishing a physical database connection can involve network setup,
authentication, server-side session creation, and resource allocation.

Creating a new physical connection for every request can waste time and
database resources.

### Connection pooling

A connection pool maintains a bounded set of reusable physical
connections.

Typical lifecycle:

1.  Application requests a connection.
2.  Pool lends an available logical connection.
3.  Application executes database work.
4.  Application closes the logical connection.
5.  Pool resets appropriate state and makes the physical connection
    available again.

### HikariCP

HikariCP is a widely used JDBC connection-pooling library and is
commonly used in Spring Boot applications.

Common configuration concepts:

-   Maximum pool size.
-   Minimum idle connections.
-   Connection acquisition timeout.
-   Idle timeout.
-   Maximum lifetime.
-   Validation/health checks.
-   Pool metrics.

### Pool sizing

A larger pool is not automatically faster. Each connection consumes
resources on the application and database sides. Too many concurrent
database sessions can increase contention and reduce database
throughput.

Choose pool size based on measured workload, database capacity, query
duration, concurrency, and deployment topology. Account for the total
number of application instances, not just one instance.

### Connection exhaustion

Possible causes:

-   Connections not closed.
-   Slow or blocked queries.
-   Long-running transactions.
-   Pool too small for the actual workload.
-   Database overloaded or unavailable.
-   Application concurrency exceeds database capacity.

Monitor active, idle, pending, and timed-out connection metrics.

### DriverManager vs DataSource

  -----------------------------------------------------------------------
  DriverManager                       DataSource
  ----------------------------------- -----------------------------------
  Direct connection acquisition API   Connection-factory abstraction

  Simple for learning and small       Better suited to managed
  utilities                           application configuration

  No built-in pooling                 Can be backed by a pool

  Application often contains direct   Easier to replace/configure the
  acquisition details                 connection provider
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 16. Batch Processing

Batch processing groups multiple SQL operations to reduce repeated
application-to-database execution overhead.

### Typical use cases

-   Importing customer records.
-   Bulk inventory updates.
-   Loading reporting data.
-   Processing scheduled data feeds.
-   Migrating records between systems.

### JDBC batch workflow

1.  Create a `PreparedStatement`.
2.  Bind values for one record.
3.  Call `addBatch()`.
4.  Repeat for additional records.
5.  Call `executeBatch()`.
6.  Commit the transaction when appropriate.

### Important considerations

-   Process records in manageable chunks.
-   Choose transaction boundaries deliberately.
-   Handle `BatchUpdateException`.
-   Understand that drivers may return `SUCCESS_NO_INFO` or
    `EXECUTE_FAILED`.
-   Validate data before submitting large batches.
-   Avoid holding huge batches in memory.
-   Measure actual performance; batching behaviour varies by driver and
    database.

Batching reduces round trips or execution overhead in many scenarios,
but exact performance improvements depend on driver configuration and
workload.

------------------------------------------------------------------------

## 17. Pagination and Large Result Sets

Do not load millions of records into application memory just to display
one page.

### Offset pagination

``` sql
SELECT id, full_name, email
FROM customers
ORDER BY id
LIMIT ?
OFFSET ?;
```

Advantages:

-   Simple page-number model.
-   Convenient for small and moderate datasets.

Disadvantages:

-   Large offsets can become expensive.
-   Concurrent inserts/deletes can cause page contents to shift.

### Keyset pagination

``` sql
SELECT id, full_name, email
FROM customers
WHERE id > ?
ORDER BY id
LIMIT ?;
```

Advantages:

-   Efficient for sequential navigation when supported by an appropriate
    index.
-   Avoids scanning and discarding a large offset.

Disadvantages:

-   Less convenient for jumping directly to an arbitrary page.
-   Requires a stable ordering key or composite cursor.

### Fetch size

`Statement.setFetchSize()` gives the driver a hint about how many rows
to fetch at a time. Its effect depends on the driver and connection
configuration. It is not a universal guarantee of server-side streaming.

For PostgreSQL, cursor-based fetching has specific requirements,
including transaction and auto-commit considerations. Check the driver
documentation.

### Large result-set practices

-   Select only required columns.
-   Filter at the database.
-   Use indexes that support the query.
-   Paginate or stream appropriately.
-   Map rows promptly.
-   Avoid retaining unnecessary objects in memory.

------------------------------------------------------------------------

## 18. Generated Keys and Stored Procedures

### Generated keys

Databases often generate identity or sequence values for inserted
records.

JDBC supports requesting generated keys when preparing an insert, then
reading them from `getGeneratedKeys()`.

Typical use case:

1.  Insert an order.
2.  Retrieve its generated order ID.
3.  Insert order-item rows referencing that order ID.
4.  Commit the transaction.

Generated-key support and behaviour can vary by driver and database.

### CallableStatement

`CallableStatement` is used to call stored procedures and supported
database functions.

It can support:

-   IN parameters.
-   OUT parameters.
-   INOUT parameters.
-   Result sets, depending on database and routine.

### When stored procedures are useful

-   Database-centric workflows.
-   Reusable logic shared by multiple applications.
-   Operations that benefit from running close to the data.
-   Existing enterprise systems with established stored-procedure
    contracts.

Trade-offs include database-vendor coupling, versioning complexity,
testing considerations, and the need to decide where business logic
should live.

------------------------------------------------------------------------

## 19. Metadata, Warnings, and Exceptions

### ResultSetMetaData

Can inspect:

-   Number of columns.
-   Column labels and names.
-   SQL types.
-   Precision and scale.
-   Nullability metadata where provided.

Useful for generic data tools, export utilities, and dynamic reporting.

### DatabaseMetaData

Can inspect:

-   Database product and version.
-   Driver name and version.
-   Supported SQL features.
-   Catalogs, schemas, tables, and columns.
-   Transaction support and isolation capabilities.

### SQLWarning

Some JDBC operations can produce warnings without failing. Warnings can
be retrieved from relevant JDBC objects and should be inspected when the
application needs to react to them.

### SQLException

Important information includes:

-   Error message.
-   SQLState.
-   Vendor-specific error code.
-   Chained exceptions.
-   Next exception, where supplied.

### Error-handling principles

-   Do not expose raw database details to public API clients.
-   Log useful diagnostic context without logging passwords or sensitive
    data.
-   Preserve the original exception when rollback also fails.
-   Translate low-level persistence errors into meaningful application
    errors.
-   Distinguish constraint violations, connectivity failures, timeouts,
    deadlocks, and serialization failures.
-   Retry only errors that are safe and appropriate to retry.

------------------------------------------------------------------------

## 20. Large Objects and Data Types

### BLOB

Binary Large Object. May be used for binary content such as documents or
images, depending on the system's storage design.

### CLOB

Character Large Object. Used for large text content.

### Other important JDBC types

-   `VARCHAR` / `CHAR` --- character data.
-   `INTEGER` / `BIGINT` --- integer values.
-   `NUMERIC` / `DECIMAL` --- exact decimal values.
-   `DATE` --- date without time.
-   `TIME` --- time without date.
-   `TIMESTAMP` --- date-time without a time zone.
-   Time-zone-aware database types --- use suitable Java time types and
    verify driver mapping.

### Financial values: BigDecimal vs double

Use `BigDecimal` for monetary and other exact decimal values. Binary
floating-point types such as `double` cannot exactly represent many
decimal fractions.

Create values from strings or exact integer representations rather than
from an already-rounded binary floating-point value.

### Store files in the database or object storage?

This is an architectural decision.

Database storage can simplify transactional metadata and access control,
but large binary content can increase database size, backup time, and
storage costs.

Object storage is often used for large files, while the database stores
metadata and object references. The right design depends on consistency,
security, access patterns, and operational requirements.

------------------------------------------------------------------------

## 21. Performance and Production Practices

### Query performance

-   Retrieve only the columns needed.
-   Avoid unnecessary queries.
-   Use indexes based on real query patterns.
-   Inspect query plans with database tools.
-   Avoid functions or casts that prevent useful index access where
    possible.
-   Paginate large result sets.
-   Batch suitable bulk operations.
-   Measure before optimizing.

### N+1 query problem

An application loads a list of parent records and then executes an
additional query for each parent to load related data.

For example:

-   One query loads 100 orders.
-   100 more queries load each order's items.

Possible solutions:

-   Use a join when appropriate.
-   Fetch related data in batches.
-   Use carefully designed `IN` queries.
-   Use ORM fetch strategies deliberately.
-   Avoid producing huge duplicate result sets through careless joins.

### Query timeout

Use query timeouts where appropriate to prevent a request from waiting
indefinitely on a database operation. Timeout behaviour and cancellation
support can vary by driver/database.

### Indexes

Indexes can improve reads but consume storage and add work to inserts,
updates, and deletes. Indexes should support actual filtering, joining,
sorting, and uniqueness requirements.

### Observability

Production systems should monitor:

-   Query latency.
-   Error rates.
-   Connection pool usage.
-   Slow queries.
-   Lock waits and deadlocks.
-   Transaction duration.
-   Database CPU, memory, and storage.
-   Retry counts and timeout counts.

### Security

-   Use least-privilege database accounts.
-   Keep credentials in a secrets manager or secure deployment
    configuration.
-   Encrypt network connections where required.
-   Avoid logging secrets or sensitive data.
-   Validate authorization at the service/API layer.
-   Parameterize SQL values.
-   Apply schema constraints as a second line of defence.

------------------------------------------------------------------------

## 22. JDBC in Spring, Hibernate, and JPA

JDBC is a foundation beneath many Java persistence technologies.

  -----------------------------------------------------------------------
  Technology              Role                    Relationship to JDBC
  ----------------------- ----------------------- -----------------------
  JDBC                    Low-level Java database Directly exposes
                          API                     database access
                                                  primitives

  Spring JDBC             SQL-focused helper      Uses JDBC while
                          framework               reducing boilerplate

  MyBatis                 SQL mapping framework   Executes SQL through
                                                  JDBC

  JPA                     Persistence             Implementations
                          specification           commonly use JDBC
                                                  underneath

  Hibernate               ORM and JPA             Uses JDBC for
                          implementation          relational database
                                                  communication

  Spring Data JPA         Repository abstraction  Commonly delegates to a
                                                  JPA provider such as
                                                  Hibernate
  -----------------------------------------------------------------------

### Direct JDBC

Advantages:

-   Maximum control over SQL.
-   Clear visibility into database operations.
-   Useful for complex or highly tuned queries.

Trade-offs:

-   More resource-management and mapping code.
-   More repetitive boilerplate.

### Spring JdbcTemplate

Simplifies:

-   Connection acquisition and release.
-   Statement execution.
-   Result-set iteration.
-   Exception translation.

The developer still writes SQL and defines row mapping.

### Hibernate/JPA

Provides:

-   Entity mapping.
-   Object relationships.
-   Persistence context.
-   Dirty checking.
-   Entity lifecycle management.
-   Query abstractions.

Trade-offs:

-   More abstraction and configuration.
-   Generated SQL must still be understood.
-   Fetching and transaction behaviour require careful design.
-   Complex queries may still benefit from explicit SQL.

### Which is better?

There is no universal winner.

Choose based on query complexity, performance requirements, domain
model, team familiarity, and maintainability. Production applications
may use more than one persistence approach for different workloads.

------------------------------------------------------------------------

## 23. Real-World Industry Workflows

### 23.1 User registration

Typical flow:

1.  Client submits registration data over HTTPS.
2.  Controller validates request structure.
3.  Service validates business rules.
4.  Password is hashed using a suitable password-hashing algorithm;
    plaintext passwords are never stored.
5.  Repository inserts the user using parameterized SQL.
6.  Database unique constraints prevent duplicate email records.
7.  Application handles a uniqueness conflict appropriately.
8.  API returns a safe response without exposing internal database
    details.

Important topics:

-   Input validation.
-   Password hashing.
-   Unique constraints.
-   Prepared statements.
-   Error translation.
-   Authentication and authorization.

### 23.2 Login

Typical flow:

1.  Receive credentials over HTTPS.
2.  Find the account by a normalized identifier.
3.  Retrieve the stored password hash.
4.  Verify the password using the password-hashing library.
5.  Apply rate limiting and account-security rules.
6.  Issue an appropriate session or token.
7.  Do not store or log plaintext passwords.

JDBC retrieves the user record; authentication logic belongs in the
security/service layer.

### 23.3 E-commerce checkout

Typical database work:

-   Verify cart and product records.
-   Validate price and availability from trusted server-side data.
-   Reserve inventory.
-   Insert order and order items.
-   Record payment state.
-   Commit database changes.

Concurrency concerns:

-   Two users buying the last unit.
-   Duplicate checkout requests.
-   Retry after network timeout.
-   Payment provider success but application response lost.

Useful patterns:

-   Conditional updates or row locks.
-   Unique idempotency keys.
-   Explicit order/payment state machines.
-   Transactional outbox.
-   Reconciliation jobs.

### 23.4 Banking transfer

Typical database work:

-   Verify accounts and authorization.
-   Validate transfer amount.
-   Debit and credit within one transaction.
-   Insert ledger entries.
-   Commit.
-   Record an audit trail.

Important concerns:

-   Atomicity.
-   Constraints.
-   Lock ordering.
-   Idempotency.
-   Isolation.
-   Auditability.
-   Reconciliation.

### 23.5 Learning Management System (LMS)

Typical tables:

-   `users`
-   `students`
-   `courses`
-   `enrollments`
-   `assignments`
-   `submissions`
-   `grades`

Example workflow: enrolling a student should check course availability
and duplicate enrollment, then insert the enrollment record. A unique
constraint on the student/course pair protects against duplicate
enrollment even when concurrent requests arrive.

### 23.6 Reporting and analytics

Typical work:

-   Aggregations.
-   Joins.
-   Date-range filtering.
-   Pagination.
-   CSV exports.
-   Scheduled reporting.

Important concerns:

-   Query plans.
-   Index design.
-   Fetch size.
-   Memory use.
-   Read replicas or analytical systems where appropriate.

------------------------------------------------------------------------

## 24. Advanced Backend Concepts

These topics go beyond the JDBC API but are essential for understanding
real backend systems.

### 24.1 Uncertain commit outcome

A client may send `COMMIT`, the database may commit successfully, and
the network may fail before the client receives confirmation.

The application cannot safely conclude that the transaction failed.

A blind retry may duplicate the business operation. Use idempotency
keys, unique business constraints, and a way to query the operation's
recorded state.

### 24.2 Idempotency

An operation is idempotent when repeating it with the same logical
request does not produce additional unintended effects.

Payment and order APIs commonly use idempotency keys:

1.  Client sends a unique request key.
2.  Backend stores the key with the operation.
3.  A unique constraint prevents duplicate processing.
4.  A repeated request returns the previously recorded outcome or a safe
    in-progress response.

The exact design must handle concurrent requests using the same key.

### 24.3 Transactional outbox

Problem: A service updates the database and then publishes a message. If
the database commit succeeds but message publication fails, downstream
systems never learn about the change.

Outbox approach:

1.  Write business data and an outbox event in the same database
    transaction.
2.  Commit both together.
3.  A separate publisher reads unsent outbox records.
4.  Publisher sends events to the message broker.
5.  Mark or track successfully published events.
6.  Consumers handle duplicate delivery safely.

The outbox closes the database/message dual-write gap, but delivery is
generally at least once, so consumers should be idempotent.

### 24.4 Sagas

A saga coordinates a multi-step business workflow across independent
services. Each step has a compensating action where possible.

This is useful when a single ACID transaction cannot span multiple
services or databases.

### 24.5 Why not call external APIs inside a database transaction?

External calls can be slow, unavailable, or unpredictable. Holding a
database transaction open during them can retain locks and connections,
increase contention, and cause pool exhaustion.

Prefer short database transactions and explicit workflow states. Use
asynchronous processing, outbox, saga, or other suitable patterns for
cross-system coordination.

### 24.6 Java locks vs database locks

Java `synchronized` or `Lock` coordinates threads within a JVM/process.
It does not automatically coordinate other application instances.

Database locks coordinate transactions across clients connected to the
same database. Distributed applications usually need database
constraints, transactions, and appropriate distributed coordination
rather than relying only on in-process locks.

### 24.7 Retries

Retries can help with transient failures, but unsafe retries can
duplicate writes.

Use:

-   Bounded retry attempts.
-   Backoff and jitter.
-   Classification of retryable errors.
-   Idempotent operation design.
-   Transaction restart where required.
-   Monitoring to prevent retry storms.

------------------------------------------------------------------------

## 25. Testing JDBC Applications

### Unit tests

Test service logic independently by mocking repository interfaces where
appropriate.

### Integration tests

Test actual SQL, mappings, constraints, and transactions against a real
database engine.

Tools and approaches include:

-   Testcontainers with PostgreSQL.
-   A dedicated test database.
-   Database migration tools such as Flyway or Liquibase.
-   Repository integration tests.

An in-memory database can be convenient, but it may behave differently
from PostgreSQL or MySQL. For database-specific SQL and behaviour, test
against the actual database engine.

### Important test cases

-   Successful insert and retrieval.
-   Duplicate email constraint violation.
-   Missing record.
-   SQL NULL mapping.
-   Rollback after a later operation fails.
-   Concurrent inventory update.
-   Deadlock or serialization retry behaviour where relevant.
-   Batch failure handling.
-   Connection pool exhaustion/timeout behaviour.
-   Query pagination boundaries.

------------------------------------------------------------------------

## 26. Common Mistakes

1.  Using string concatenation for user-controlled SQL values.
2.  Forgetting to close `ResultSet`, statements, or connections.
3.  Sharing one connection concurrently across unrelated threads.
4.  Assuming `executeUpdate()` returning without exception means a row
    was changed.
5.  Ignoring SQL `NULL` when using primitive getters.
6.  Using `double` for exact financial amounts.
7.  Opening a separate connection for each DAO method in a multi-step
    transaction.
8.  Keeping transactions open while calling slow external services.
9.  Loading huge result sets into memory.
10. Creating a new physical connection for every request in a
    high-throughput server.
11. Making the connection pool arbitrarily large.
12. Retrying non-idempotent operations blindly.
13. Exposing database exception messages to API clients.
14. Relying only on Java validation instead of database constraints.
15. Assuming SQL syntax and behaviour are identical across database
    engines.
16. Ignoring indexes and query execution plans.
17. Treating a successful HTTP response as proof that an external
    payment and database update are globally atomic.
18. Logging credentials, tokens, or sensitive customer information.

------------------------------------------------------------------------

## 27. Interview and Conceptual Question Bank

Use these questions to test understanding. Try to explain each answer
with an example, not just a definition.

### Level 1 --- JDBC fundamentals

1.  What is JDBC, and why was it introduced?
2.  What is the difference between JDBC API and JDBC Driver?
3.  What happens internally when `DriverManager.getConnection()` is
    called?
4.  What is the structure of a JDBC URL?
5.  Why is `Class.forName()` generally unnecessary in modern JDBC?
6.  What is the difference between `Statement`, `PreparedStatement`, and
    `CallableStatement`?
7.  Why is `PreparedStatement` preferred for user input?
8.  What is the difference between `execute()`, `executeQuery()`, and
    `executeUpdate()`?
9.  How does the `ResultSet` cursor work?
10. Why does JDBC column indexing start at 1?
11. What happens when `getInt()` reads SQL `NULL`?
12. Why must JDBC resources be closed?

### Level 2 --- Application architecture

13. Explain how a React form submission reaches a database through JDBC.
14. Why should database credentials never be sent to React?
15. What is the DAO pattern?
16. What is the difference between DAO/repository and service?
17. Why should the service layer coordinate business transactions?
18. How do you retrieve an automatically generated ID?
19. Why map `ResultSet` rows into Java objects?
20. Why is returning a raw `ResultSet` from a controller a poor design?
21. What happens when a database constraint is violated?
22. How should SQL exceptions be handled in a production application?

### Level 3 --- Transactions and concurrency

23. What is a database transaction?
24. Explain ACID using a banking example.
25. What is auto-commit?
26. What happens if the second query fails after the first query
    succeeds?
27. How do you ensure multiple DAO operations participate in one
    transaction?
28. What is a dirty read?
29. What is a non-repeatable read?
30. What is a phantom read?
31. Explain JDBC transaction isolation levels.
32. What is the difference between optimistic and pessimistic locking?
33. What happens when two users purchase the last available product?
34. What is a deadlock?
35. How can deadlocks be reduced in a banking application?
36. What is a savepoint?

### Level 4 --- Connection management and performance

37. Why is repeatedly creating physical database connections expensive?
38. What is connection pooling?
39. How does HikariCP help?
40. What happens when `close()` is called on a pooled connection?
41. Why is `DataSource` useful compared with direct `DriverManager`
    usage?
42. What happens when a connection pool is exhausted?
43. How would you choose a connection pool size?
44. What is batch processing?
45. What is the difference between offset and keyset pagination?
46. How does fetch size help with large result sets?
47. What is the N+1 query problem?
48. How would you investigate a slow SQL query?
49. What is a connection leak?
50. Why should a `Connection` not be shared concurrently across threads?

### Level 5 --- Advanced backend engineering

51. What if the database commits but the application loses the network
    response?
52. How do you design an idempotent payment API?
53. What is the transactional outbox pattern?
54. How do you keep database changes consistent with Kafka or another
    message broker?
55. How do you handle concurrent inventory updates?
56. Why should external API calls generally not happen inside a database
    transaction?
57. What is the difference between database locks and Java
    `synchronized`?
58. How should an application respond to serialization failures?
59. How do indexes affect read and write performance?
60. How would you test JDBC repository code against a real database?
61. Why might a connection pool be exhausted even when individual
    queries are fast?
62. How would you investigate production database latency?

### Scenario-based questions

63. A customer clicks Pay twice because the page appears frozen. How do
    you prevent duplicate payment processing?
64. An order is committed, but publishing its event to a message broker
    fails. How do you recover?
65. Two warehouse workers reserve the last item at the same time. How do
    you preserve inventory correctness?
66. A connection pool shows all connections active. What metrics and
    code paths do you inspect?
67. A transaction's commit call throws a network exception. How do you
    determine whether the operation committed?
68. A report query returns millions of rows. How do you avoid memory
    exhaustion?
69. A user updates a record that another user has already changed. How
    can optimistic locking detect this?
70. A batch import fails halfway through. What transaction and recovery
    strategy would you choose?

------------------------------------------------------------------------

## 28. Hands-On Project Roadmap

### Capstone: JDBC Banking and Commerce System

Build one application that gradually introduces the core JDBC and
backend concepts.

Suggested tables:

-   `customers`
-   `accounts`
-   `products`
-   `orders`
-   `order_items`
-   `transactions`
-   `inventory`
-   `idempotency_keys`
-   `outbox_events`

### Milestones

  -----------------------------------------------------------------------
  Milestone               Implementation          Concepts learned
  ----------------------- ----------------------- -----------------------
  1                       Connect PostgreSQL      Driver, URL, connection
                          using JDBC              

  2                       Customer CRUD           Statements, parameters,
                                                  ResultSet

  3                       DAO and service layers  Separation of concerns

  4                       Registration and login  Constraints, password
                          persistence             hashing integration

  5                       Account transfers       ACID, commit, rollback

  6                       Product checkout        Atomic updates and
                                                  transactions

  7                       Concurrent inventory    Locks, isolation,
                          reservations            optimistic concurrency

  8                       Connection pooling      DataSource and HikariCP

  9                       Bulk customer import    Batch processing

  10                      Search and reporting    Joins, indexes,
                                                  pagination

  11                      Idempotent order        Unique keys and retry
                          creation                safety

  12                      Event publishing        Transactional outbox

  13                      Integration tests       Testcontainers and real
                                                  database behaviour

  14                      Observability           Pool metrics, query
                                                  latency, error
                                                  monitoring
  -----------------------------------------------------------------------

### Suggested package structure

``` text
com.example.application
├── config
│   └── DataSourceConfig
├── controller
├── service
├── dao
│   ├── CustomerDao
│   ├── AccountDao
│   └── OrderDao
├── model
├── dto
├── exception
└── Main
```

For a plain JDBC learning project, the controller layer can be omitted
initially. Add Spring Boot and HTTP endpoints later, after the
persistence and transaction concepts are clear.

------------------------------------------------------------------------

## 29. Recommended Learning Sequence

Do not jump directly to Hibernate or advanced pooling before
understanding the JDBC foundation.

  -----------------------------------------------------------------------
  Phase                   Topics                  Expected outcome
  ----------------------- ----------------------- -----------------------
  1                       JDBC architecture and   Connect Java to
                          project setup           PostgreSQL

  2                       Statement and           Execute safe SQL
                          PreparedStatement       

  3                       ResultSet and object    Convert rows into Java
                          mapping                 objects

  4                       CRUD and DAO pattern    Build a maintainable
                                                  persistence layer

  5                       Transactions and ACID   Implement reliable
                                                  multi-query operations

  6                       Isolation and locking   Handle concurrent
                                                  requests

  7                       DataSource and HikariCP Manage connections
                                                  efficiently

  8                       Batch, pagination, and  Work with larger
                          performance             datasets

  9                       Exceptions, metadata,   Build reliable database
                          and testing             code

  10                      Spring JDBC and         Understand higher-level
                          Hibernate               abstractions

  11                      Idempotency, outbox,    Understand distributed
                          and sagas               backend workflows
  -----------------------------------------------------------------------

### Suggested study method for each topic

For every concept:

1.  Understand the purpose.
2.  Draw the data flow.
3.  Implement a small example.
4.  Identify what can fail.
5.  Test the failure case.
6.  Explain the concept using a real-world scenario.
7.  Answer at least two interview questions.
8.  Connect it to Spring Boot or production architecture.

------------------------------------------------------------------------

## 30. Official References

Use official documentation for version-specific behaviour and API
details.

-   [Java JDBC API
    documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/package-summary.html)
-   [Java `Connection`
    API](https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/Connection.html)
-   [Java `PreparedStatement`
    API](https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/PreparedStatement.html)
-   [Java `ResultSet`
    API](https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/ResultSet.html)
-   [PostgreSQL JDBC
    documentation](https://jdbc.postgresql.org/documentation/)
-   [PostgreSQL JDBC downloads](https://jdbc.postgresql.org/download/)
-   [PostgreSQL transaction
    isolation](https://www.postgresql.org/docs/current/transaction-iso.html)
-   [PostgreSQL explicit
    locking](https://www.postgresql.org/docs/current/explicit-locking.html)
-   [HikariCP project and
    configuration](https://github.com/brettwooldridge/HikariCP)
-   [Spring JDBC
    reference](https://docs.spring.io/spring-framework/reference/data-access/jdbc.html)
-   [Spring transaction
    management](https://docs.spring.io/spring-framework/reference/data-access/transaction.html)
-   [Testcontainers for Java](https://java.testcontainers.org/)

------------------------------------------------------------------------

## Final Checklist

Before considering JDBC fundamentals complete, make sure you can:

-   [ ] Explain JDBC API vs JDBC driver.
-   [ ] Draw the complete Java-to-database communication flow.
-   [ ] Configure Maven and a JDBC driver.
-   [ ] Connect to PostgreSQL.
-   [ ] Explain `DriverManager` and `DataSource`.
-   [ ] Use `Connection`, `Statement`, and `PreparedStatement`.
-   [ ] Explain `execute`, `executeQuery`, and `executeUpdate`.
-   [ ] Iterate through and map a `ResultSet`.
-   [ ] Handle SQL `NULL` correctly.
-   [ ] Implement CRUD using a DAO.
-   [ ] Use try-with-resources correctly.
-   [ ] Explain SQL injection and parameter binding.
-   [ ] Implement commit and rollback.
-   [ ] Explain ACID and isolation levels.
-   [ ] Handle concurrent updates safely.
-   [ ] Explain connection pooling and HikariCP.
-   [ ] Implement batch processing.
-   [ ] Implement pagination.
-   [ ] Retrieve generated keys.
-   [ ] Understand SQL exceptions and SQLState.
-   [ ] Test persistence code against PostgreSQL.
-   [ ] Explain how Spring JDBC and Hibernate use JDBC.
-   [ ] Describe idempotency and the transactional outbox.

**Core principle:** JDBC is not just about sending SQL from Java. It is
about managing database resources, preserving data integrity, handling
concurrency, and designing reliable communication between an application
and its database.
