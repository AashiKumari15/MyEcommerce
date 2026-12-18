# MyEcommerce | Customer and product management

A Java web application for maintaining a store’s customer records and product catalog. Staff can find a customer by ID, email or phone, update contact details, and manage product prices and stock through browser forms.

**Java 21 · Spring MVC · JSP · JDBC · MySQL · Maven · Tomcat 10.1**

[Review the integration tests](src/test/java/com/ecommerce/ShopTest.java) · [Inspect the database schema](src/main/resources/schema.sql) · [Browse the Java source](src/main/java/com/ecommerce)

## What happens when a save fails?

A submitted form is only the start of a write. If the database rejects the change, the user needs to know the record was never saved. The integration test `failedWriteDoesNotReportSuccess` deliberately triggers a database failure and checks that the application does not report success.

| Scenario | How the application handles it |
| --- | --- |
| Two customers use the same email | A unique database index protects customer records against duplicate addresses. |
| A product form contains an invalid price or stock value | The service validates the input before the DAO writes to the database. |
| A requested record no longer exists | The application distinguishes a missing record from a database failure. |

## Follow a request

1. A Spring MVC controller receives the form submission.
2. The service checks business rules and calls a data access object (DAO).
3. The DAO executes SQL through JDBC. MySQL stores the customer and product records.
4. The controller selects a JSP view to display the result or explain what went wrong.

## Run the eight integration tests

With JDK 21 and Maven installed, run these commands from a terminal.

```bash
git clone https://github.com/AashiKumari15/MyEcommerce.git
cd MyEcommerce
mvn test
```

MockMvc exercises the request handlers and JDBC code against a temporary H2 database. The suite covers customer and product lifecycles, duplicate email, invalid customer data, price and stock validation, missing records and a failed write. The failure test intentionally logs a database error. These tests run without Tomcat or MySQL and do not render JSP pages.

## Run the web application

1. Create a MySQL database named `ecommerce_db`, select it and run [schema.sql](src/main/resources/schema.sql). The script leaves existing tables unchanged. For an existing installation, compare column types and nullability, then check for duplicate emails before adding any missing unique index on `customer.email`.
2. Set the following environment variables for Tomcat. Use a dedicated database account with limited privileges and keep credentials outside the repository.

| Variable | Value |
| --- | --- |
| `ECOMMERCE_DB_URL` | Defaults to `jdbc:mysql://localhost:3306/ecommerce_db` |
| `ECOMMERCE_DB_USER` | Application database user. Defaults to `root` |
| `ECOMMERCE_DB_PASSWORD` | Password for the database user |

3. Run `mvn package`. Maven includes MySQL Connector/J in `target/MyEcommerce.war`.
4. Deploy the WAR to Tomcat 10.1 and open [MyEcommerce locally](http://localhost:8080/MyEcommerce/) if using the default port and context path. In Eclipse, you can also import the existing Maven project and deploy through the Servers view.

**Try it locally:** Register a sample customer, find the record by email, then try registering the same email again. Check that only one record exists. Next, add a product, update its stock and verify the new quantity in the product list.

## Scope

This version focuses on customer and catalog management. Authentication, authorization, shopping carts and order history are planned features. Use sample data for local demonstrations.
