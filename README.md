
# FarmDregs — Agricultural Waste E-Commerce Platform

**A multi-role agricultural-waste procurement platform connecting farmers with industries through product discovery, inventory management, and seller-coordinated order fulfilment.**

FarmDregs is designed to connect farmers who have agricultural waste and biomass available with industrial buyers who can use these materials as raw inputs for products such as biofuel, compost, and fertilisers.

The platform provides a digital marketplace where farmers can publish agricultural-waste listings, while industries can discover materials, compare suppliers, purchase available quantities, and coordinate orders directly with the respective farmers.

FarmDregs represents the continued development of my earlier project, [Agri-Waste E-Commerce Website](https://github.com/jayadithyapraneeth/Agri-Waste-E-Commerce-Website), which I led as team lead. The original application was developed through a team effort, with the product direction, frontend requirements, and parts of the core business concept shaped collaboratively by my team and me. I was the sole backend developer, responsible for handling the backend implementation and database design using Jakarta Servletss, JDBC, and MySQL.

The project subsequently evolved from its initial Servlet-based implementation into a more structured Spring Boot application, which I independently migrated, redesigned, and developed with an expanded backend architecture and refined business workflows.

## 1. Problem and Business Concept

Agricultural waste is often underutilised because farmers may lack convenient access to industries that can process or reuse these materials.

At the same time, industries that depend on agricultural biomass may face difficulties discovering suppliers, comparing available quantities and prices, and coordinating procurement.

FarmDregs addresses this gap by connecting both sides through a shared platform.

### User Roles

**Farmers — Sellers**

- Register and verify their accounts.
- Publish agricultural-waste product listings.
- Specify available quantities, unit prices, and product descriptions.
- Manage existing listings and inventory.
- Receive and respond to buyer orders.
- Track order status and manage cancellations.

**Industrial Buyers**

- Register and verify their accounts.
- Browse available agricultural-waste materials.
- Discover farmers supplying a particular material.
- Compare supplier-specific prices and availability.
- Maintain a shopping cart containing products from different farmers.
- Place orders and monitor their progress.
- View order history and manage cancellations.

## 2. Core Application Workflows

### Account Registration and Verification

The application supports separate registration workflows for farmers and industrial buyers.

Registration details are initially stored in temporary registration records. A six-digit email OTP is generated and sent to the registered email address.

After successful OTP verification, the application creates the permanent user profile and corresponding login credentials, then removes the temporary registration record.

### Product Listing and Inventory Management

Farmers can create, update, and remove agricultural-waste product listings.

Each listing contains information such as:

- Material or crop name.
- Available quantity.
- Unit price.
- Product description.
- Product image.

The platform maintains farmer-specific listings while also presenting aggregated inventory information to buyers.

### Product Discovery

Industrial buyers can browse the available material catalogue and identify farmers supplying a particular material.

The discovery workflow provides supplier-specific information, allowing buyers to compare available quantities and prices before selecting products.

The backend also supports product-image retrieval and region-based supplier discovery.

### Shopping Cart and Multi-Seller Orders

The shopping-cart workflow supports selecting products from multiple farmers.

A buyer can therefore prepare a single checkout containing multiple agricultural-waste products supplied by different sellers.

When an order is placed, the backend creates the corresponding order records and coordinates seller-specific notifications. Each order line retains its seller and product association, allowing the respective farmers to manage their portions of the order independently.

### Order Management

The application supports:

- Buyer and farmer order-history views.
- Order placement.
- Seller-side order-status updates.
- Order cancellation by the relevant user.
- Order-related email notifications.

The order lifecycle includes states such as placed, accepted, rejected, cancelled, and delivered.

Payment-status fields are maintained in the order model, but payment gateway integration is not currently implemented.

## 3. Backend Architecture

The Spring Boot implementation follows a layered architecture that separates HTTP request handling, business logic, persistence, and data representation.

### Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Backend framework | Spring Boot 4.1.1 |
| Web layer | Spring MVC / REST Controllers |
| Persistence | Spring Data JPA |
| ORM | Hibernate |
| Database | MySQL |
| Frontend | HTML, CSS, JavaScript |
| Email | Spring Mail |
| Build tool | Maven |
| Container packaging | Docker |

### Application Layers

**Controllers**

REST controllers expose endpoints for authentication, registration, product discovery, user information, and order management.

**Services**

Service classes coordinate business workflows, validate operations, manage transactions, and interact with repositories.

**Repositories**

Spring Data JPA repositories provide persistence operations and custom queries for application-specific data retrieval.

**Entities and DTOs**

JPA entities represent persistent domain data, while DTOs carry request and response information between the frontend and backend.

The application also uses projections for selected database queries where retrieving a complete entity is unnecessary.

## 4. Database Architecture and Business Logic

MySQL is used as the primary relational database.

The schema models the relationships between farmers, industrial buyers, product listings, aggregated inventory, shopping carts, login credentials, temporary registrations, and order history.

The database design also uses composite keys and relational constraints to represent seller-specific product listings and multi-seller order records.

### Database Triggers

The project uses nine MySQL triggers to coordinate selected business operations at the database level.

Examples include:

- Creating and updating aggregate inventory information when farmers publish product listings.
- Maintaining available inventory quantities when farmer-specific stock changes.
- Updating minimum and maximum prices based on supplier listings.
- Adjusting available stock when an order is accepted.
- Restoring stock when an accepted order is cancelled or removed.

This approach allows selected derived inventory values and business-state transitions to be maintained close to the underlying data.

The Java service layer and database triggers therefore share responsibility for coordinating application workflows.

## 5. Email and Asynchronous Processing

Email communication is integrated into important application workflows.

The platform uses email OTP verification during registration and sends notifications related to order placement and cancellation.

Order-related notifications are dispatched through a dedicated asynchronous mail service. This separates notification delivery from the main order-processing flow, allowing the application to continue its primary operation without waiting for every email operation to finish.

## 6. Frontend Integration

The web frontend is built using HTML, CSS, and JavaScript and is served from the Spring Boot application's static resources.

The frontend communicates with the backend through REST endpoints for registration, authentication, product discovery, shopping-cart operations, and order management.

This keeps the user interface and business logic separated at the application-code level while allowing them to be packaged and deployed together.


## 7. Project Origin and Independent Evolution

FarmDregs originated from an earlier team project, **Agri-Waste E-Commerce Website**. My team and I collaboratively developed the initial product concept, including its frontend direction and parts of the core business idea. I led the project and was its sole backend developer, responsible for the Jakarta Servlets, JDBC, and MySQL implementation.

The original project established the agricultural-waste procurement concept and its core business workflows, connecting farmers who supply agricultural waste with industrial buyers who require these materials.

Being the only Backend developer in the original project, I subsequently took the project forward independently by developing the Spring Boot version presented in this repository.

This was not simply a framework replacement or a direct copy of the earlier implementation. I independently carried out the migration and restructuring of the application, reworking its backend around Spring Boot, REST APIs, Spring Data JPA, repositories, DTOs, projections, and service-layer responsibilities. I also refined the database interactions and continued developing and refining the business workflows.

AI assistance was used during parts of the migration, particularly when adapting JDBC-oriented persistence operations to JPA-based implementations. I reviewed, understood, and modified the generated code to satisfy the application's requirements.

**Ownership distinction:**
- **Original Servlet/JDBC application:** Team project, jointly developed by my team and me.
- **FarmDregs Spring Boot application:** Independently migrated, redesigned, and implemented by me.

FarmDregs therefore represents my independent technical continuation and evolution of the original project, which I led as team lead and sole backend developer.

## 8. Current Scope and Limitations

FarmDregs implements the core account, product, inventory, shopping-cart, and order-management workflows.

Some capabilities remain outside the current implementation:

- **Payment gateway:** No external payment gateway is integrated. Payment-status fields exist, but actual online payment processing is not available.
- **Logistics and delivery pricing:** The complete logistics-cost calculation and collection workflow is not implemented.
- **Production security:** Authentication and authorization require further hardening before the application can be treated as production-ready.
- **Operational deployment:** Production deployment would require externalised secrets, secure configuration, and additional operational safeguards.

## 9. Repository Structure

```text
FarmDregs-V2-SpringBoot/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/springboottransition/
│   │   │       └── farmdregs_v2_springboot/
│   │   │           ├── config/
│   │   │           ├── controller/
│   │   │           ├── dto/
│   │   │           ├── entity/
│   │   │           ├── repository/
│   │   │           └── service/
│   │   │               └── async/
│   │   └── resources/
│   │       ├── static/
│   │       ├── resourcefiles/
│   │       └── application.properties
│   └── test/
├── Dockerfile
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

The `resourcefiles/` directory contains supporting database schema and archived project-code material.

## 10. Running the Application

### Prerequisites

- Java 21
- MySQL
- Maven (optional, as the repository includes the Maven wrapper)

### Database Setup

Create a MySQL database and restore the schema from:

```text
src/main/resources/resourcefiles/agriwasteecommerceplatform_v2_dbschema.sql
```

The repository also contains a schema-with-data dump. Use it only after reviewing its contents and confirming that it does not expose personal or sensitive information.

Configure the database connection and email settings outside the source code before starting the application.

The application currently expects the following database environment variables:

```text
agriwasteecommerceplatform_db_url
db_userid
db_password
```

The datasource URL should use the JDBC MySQL format:

```text
jdbc:mysql://localhost:3306/your_database_name
```

### Build and Run

On Windows:

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

On Linux or macOS:

```bash
./mvnw clean package
./mvnw spring-boot:run
```

The application is configured to run on port `8080` by default.


## 11. Project Ownership and Contributions

I led the original Agri-Waste E-Commerce Website project as its team lead and served as its sole backend developer. I subsequently developed the FarmDregs Spring Boot implementation independently, taking responsibility for its backend architecture, database design, and application workflows.

**Original Agri-Waste E-Commerce Website — Team Project**

As team lead, I guided the development of the original agricultural-waste e-commerce platform alongside my team. While we collaboratively established the product direction, frontend requirements, and parts of the core business concept, I independently handled the backend development using Jakarta Servlets, JDBC, and MySQL. 

This phase introduced the business concept, user roles, and foundational application workflows using Jakarta Servlets, JDBC, and MySQL.

**FarmDregs — Independent Spring Boot Development**

I independently developed the Spring Boot version, taking responsibility for:

- Reworking the application architecture using Spring Boot and REST APIs.
- Implementing backend business workflows and service-layer responsibilities.
- Developing the JPA entities, repositories, DTOs, and projections.
- Designing and refining the **MySQL schema, relationships, constraints, and trigger-based business logic**.
- Implementing registration, OTP verification, authentication workflows, product management, inventory operations, and multi-seller order processing.
- Migrating the earlier JDBC-oriented persistence implementation to JPA, using AI assistance where appropriate and reviewing and adapting the generated implementation.
- Integrating the backend with the web frontend.

This Spring Boot repository represents my individual enhanced-workflow implementation and engineering work, building upon the business concept and foundational team project that preceded it.

---

**Repository:** [FarmDregs V2 — Spring Boot](https://github.com/jayadithyapraneeth/FarmDregs-V2-SpringBoot)
