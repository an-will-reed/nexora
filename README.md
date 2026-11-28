# NEXORA - Electrical Appliance Management System

Java 17+ | Swing | JDBC | MySQL 8.0.16+

## Run
1. Install JDK 17 or newer and MySQL 8 (server running).
2. Put `mysql-connector-j-8.x.x.jar` into the `lib` folder.
3. Windows: double-click `build_and_run.bat`   |   Linux/macOS: `./build_and_run.sh`
   (In NetBeans/IntelliJ/Eclipse: add the jar to the project libraries and run `smartappliance.Main`.)
4. First start: the app asks for your MySQL host/user/password if it cannot connect, then creates the
   database `smart_appliance_db`, all tables and sample data automatically. Settings are saved in
   `db.properties` (not in source code; do not share or commit this file).

## Default administrator
Email `admin@smartappliance.com`  Password `Admin1234`  -> change it at once with "Change password".

## Structure
- `smartappliance.db`  database layer: connection, DAOs (CRUD), validation, password hashing (PBKDF2)
- `smartappliance.ui`  look and feel, login, main window, reusable widgets
- `smartappliance.ui.pages`  one class per screen (customer pages and admin pages)
- `sql/schema.sql`  the full schema (the app also creates it automatically)







OOPS- MICROPROJECT

               " SMART ELECTRICAL APPLIANCE MANAGEMENT SYSTEM "

INDRODUCTION:-

    The Smart Electrical Appliance Management System is a Java-based application designed to simplify electrical appliance shopping, second-hand appliance sales, repair services, and customer support.The system provides a common platform where users can explore new electrical appliances, check product details and prices, purchase products, and buy or sell used appliances at affordable prices.The application allows users to list second-hand appliances for sale by providing product details, condition, price, and contact information. Interested buyers can browse the available used appliances and contact the sellers. The system also enables customers to book repair services by providing appliance details and describing the problems they face. In addition, the application helps users find nearby electrical shops and service centres by displaying their addresses, contact numbers, and available services. Customers can register complaints related to purchased products or repair services and track their complaint status. Other features include customer registration and login, warranty information, order tracking, repair history, and service feedback.
    An administrator can manage products, second-hand listings, customer details, orders, repair requests, service centre information, and complaints. The system can be developed using Java for application logic, Java Swing for the graphical user interface, JDBC for database connectivity, and MySQL for data storage. The main objective of this project is to provide a convenient and organized platform for purchasing new and second-hand electrical appliances, selling used products, finding repair services, and managing customer complaints. It aims to encourage the reuse of appliances, reduce electronic waste, and improve customer convenience through a single integrated system.

KEY FEATURES:=

    1. User Registration and Login

        <> Allows customers to create accounts and log in securely.
        <> Provides access to personalized services and account information.

    2. New Appliance Shopping

        <> Displays available electrical appliances with product names, descriptions,prices, and specifications.
        <> Enables customers to browse products and place orders.

    3. Second-Hand Appliance Marketplace

        <> Allows users to buy and sell used electrical appliances.
        <> Enables sellers to list products with descriptions, condition, prices, and contact details.
        <> Helps buyers find affordable appliances.

    4. Repair Service Booking

        <> Allows customers to book repair services for electrical appliances.
        <> Collects appliance details and descriptions of technical problems.
        <> Helps organize repair requests and service information.

    5. Electrical Shop and Service Centre Locator

        <> Displays information about electrical shops and repair centres.
        <> Provides addresses, contact numbers, and available services.

    6. Order Tracking

        <> Allows customers to check the status of their orders.
        <> Helps users monitor their purchases.

    7. Warranty Information

        <> Maintains warranty details for eligible purchased appliances.
        <> Helps customers check warranty-related information.
    
    8. Complaint Management

        <> Enables customers to register complaints about products or repair services.
        <> Allows customers to track complaint status and resolution progress.

    9. Repair History

        <> Maintains records of previous repair requests and services.
        <> Helps customers refer to their appliance maintenance history.
    
    10. Customer Feedback and Reviews
        
        <> Allows customers to share feedback about products and repair services.
        <> Helps improve service quality and customer satisfaction.

    11. Administrator Dashboard

        <> Enables the administrator to manage products, users, orders, and second-hand listings.
        <> Supports the management of repair requests, service centres, and customer complaints.
    
    12. Database Management
        
        <> Stores customer details, product information, orders, repair requests, and complaint records in a MySQL database.
        <> Uses JDBC to connect the Java application to the database


Student 1 – Database & Backend Logic
        Anitta

    Design the database schema (tables for users, products, second-hand listings, orders, repairs, complaints, etc.).

    Implement JDBC connectivity between Java and MySQL.

    Write backend logic for CRUD operations (Create, Read, Update, Delete).

    Ensure data integrity (constraints, relationships, normalization).

 Student 2 – Frontend (GUI)
        Akash

    Develop the Java Swing interface (login, product catalog, second-hand listings, repair booking, complaint registration).

    Create user-friendly forms for product details, service requests, and feedback.

    Implement navigation flow between modules (menus, buttons, panels).

    Focus on UI/UX design for clarity and ease of use.

Student 3 – Application Features & Business Logic
        Swetha

    Implement core functionalities:

    New product purchase flow

    Second-hand appliance listing & browsing

    Repair service booking

    Complaint registration & tracking

    Handle order tracking, warranty info, repair history.

    Integrate search functionality for nearby shops/service centres.

Student 4 – Admin & System Management
        Archana
    
    Build admin dashboard:

    Manage products, listings, customers, orders, repairs, complaints.

    Update service centre information.

    Implement authentication & role-based access (customer vs admin).

    Add report generation (sales, repairs, complaints summary).

    Ensure system security (basic validations, restricted access).