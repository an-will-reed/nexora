package smartappliance.db;

/** Generated from sql/schema.sql - keep both in sync. */
final class Schema {
    private Schema() {}

    static final String[] TABLES = {
        """
        CREATE TABLE IF NOT EXISTS users (
            user_id        INT AUTO_INCREMENT PRIMARY KEY,
            full_name      VARCHAR(100) NOT NULL,
            email          VARCHAR(120) NOT NULL UNIQUE,
            phone          VARCHAR(15)  NOT NULL,
            address        VARCHAR(255),
            password_hash  VARCHAR(255) NOT NULL,
            role           ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
            active         TINYINT(1)   NOT NULL DEFAULT 1,
            created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
        ) ENGINE=InnoDB
        """,
        """
        CREATE TABLE IF NOT EXISTS products (
            product_id      INT AUTO_INCREMENT PRIMARY KEY,
            name            VARCHAR(120) NOT NULL,
            category        VARCHAR(60)  NOT NULL,
            description     VARCHAR(255),
            specifications  VARCHAR(500),
            price           DECIMAL(10,2) NOT NULL CHECK (price >= 0),
            stock           INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
            warranty_months INT NOT NULL DEFAULT 12 CHECK (warranty_months >= 0),
            active          TINYINT(1) NOT NULL DEFAULT 1,
            created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ) ENGINE=InnoDB
        """,
        """
        CREATE TABLE IF NOT EXISTS orders (
            order_id         INT AUTO_INCREMENT PRIMARY KEY,
            user_id          INT NOT NULL,
            product_id       INT NOT NULL,
            quantity         INT NOT NULL CHECK (quantity > 0),
            unit_price       DECIMAL(10,2) NOT NULL,
            total_amount     DECIMAL(12,2) NOT NULL,
            shipping_address VARCHAR(255) NOT NULL,
            order_date       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
            status           ENUM('Placed','Confirmed','Shipped','Delivered','Cancelled') NOT NULL DEFAULT 'Placed',
            delivered_on     DATE NULL,
            warranty_end     DATE NULL,
            CONSTRAINT fk_orders_user    FOREIGN KEY (user_id)    REFERENCES users(user_id)       ON DELETE RESTRICT,
            CONSTRAINT fk_orders_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE RESTRICT
        ) ENGINE=InnoDB
        """,
        """
        CREATE TABLE IF NOT EXISTS second_hand (
            listing_id     INT AUTO_INCREMENT PRIMARY KEY,
            seller_id      INT NOT NULL,
            appliance_name VARCHAR(120) NOT NULL,
            category       VARCHAR(60)  NOT NULL,
            description    VARCHAR(500),
            item_condition ENUM('Like New','Good','Fair','Needs Repair') NOT NULL,
            price          DECIMAL(10,2) NOT NULL CHECK (price >= 0),
            contact        VARCHAR(30) NOT NULL,
            status         ENUM('Available','Sold','Removed') NOT NULL DEFAULT 'Available',
            listed_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
            CONSTRAINT fk_second_hand_user FOREIGN KEY (seller_id) REFERENCES users(user_id) ON DELETE RESTRICT
        ) ENGINE=InnoDB
        """,
        """
        CREATE TABLE IF NOT EXISTS service_centres (
            centre_id INT AUTO_INCREMENT PRIMARY KEY,
            name      VARCHAR(150) NOT NULL,
            city      VARCHAR(100) NOT NULL,
            address   VARCHAR(255) NOT NULL,
            phone     VARCHAR(30)  NOT NULL,
            services  VARCHAR(255) NOT NULL
        ) ENGINE=InnoDB
        """,
        """
        CREATE TABLE IF NOT EXISTS repairs (
            repair_id      INT AUTO_INCREMENT PRIMARY KEY,
            user_id        INT NOT NULL,
            appliance_name VARCHAR(120) NOT NULL,
            problem        VARCHAR(500) NOT NULL,
            centre_id      INT NULL,
            preferred_date DATE NULL,
            booking_date   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
            status         ENUM('Booked','In Progress','Completed','Cancelled') NOT NULL DEFAULT 'Booked',
            admin_notes    VARCHAR(255),
            CONSTRAINT fk_repairs_user   FOREIGN KEY (user_id)   REFERENCES users(user_id)              ON DELETE RESTRICT,
            CONSTRAINT fk_repairs_centre FOREIGN KEY (centre_id) REFERENCES service_centres(centre_id)  ON DELETE SET NULL
        ) ENGINE=InnoDB
        """,
        """
        CREATE TABLE IF NOT EXISTS complaints (
            complaint_id   INT AUTO_INCREMENT PRIMARY KEY,
            user_id        INT NOT NULL,
            complaint_type ENUM('Product','Repair Service') NOT NULL,
            reference_id   INT NULL,
            description    VARCHAR(500) NOT NULL,
            status         ENUM('Registered','In Review','Resolved','Rejected') NOT NULL DEFAULT 'Registered',
            resolution     VARCHAR(500),
            created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
            CONSTRAINT fk_complaints_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE RESTRICT
        ) ENGINE=InnoDB
        """,
        """
        CREATE TABLE IF NOT EXISTS feedback (
            feedback_id INT AUTO_INCREMENT PRIMARY KEY,
            user_id     INT NOT NULL,
            category    ENUM('Product','Repair Service') NOT NULL,
            subject     VARCHAR(150) NOT NULL,
            rating      TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
            comments    VARCHAR(500),
            created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
            CONSTRAINT fk_feedback_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE RESTRICT,
            CONSTRAINT uq_feedback UNIQUE (user_id, category, subject)
        ) ENGINE=InnoDB
        """
    };
}
