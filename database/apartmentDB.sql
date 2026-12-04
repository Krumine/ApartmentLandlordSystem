-- MySQL 8+ / MariaDB 10.4+. New database name preserves the old rentflow database.
-- No demo accounts or SMS tables. Import using phpMyAdmin or MySQL Workbench.
CREATE DATABASE IF NOT EXISTS rentflow_landlord CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE rentflow_landlord;

CREATE TABLE IF NOT EXISTS application_lock (lock_id INT PRIMARY KEY) ENGINE=InnoDB;
INSERT IGNORE INTO application_lock(lock_id) VALUES(1);

CREATE TABLE IF NOT EXISTS users (
 user_id BIGINT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL, role ENUM('Admin','Staff') NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS units (
 unit_id BIGINT AUTO_INCREMENT PRIMARY KEY, unit_number VARCHAR(30) NOT NULL UNIQUE,
 description VARCHAR(255) NOT NULL DEFAULT '', monthly_rate DECIMAL(12,2) NOT NULL,
 status ENUM('Vacant','Occupied','Under repair') NOT NULL DEFAULT 'Vacant', CHECK(monthly_rate>0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tenants (
 tenant_id BIGINT AUTO_INCREMENT PRIMARY KEY, full_name VARCHAR(150) NOT NULL,
 contact_number VARCHAR(30) NOT NULL, identification_number VARCHAR(80) NOT NULL DEFAULT '',
 emergency_contact VARCHAR(150) NOT NULL DEFAULT '',
 emergency_contact_number VARCHAR(30) NOT NULL DEFAULT '',
 archived BOOLEAN NOT NULL DEFAULT FALSE,
 INDEX idx_tenant_name(full_name)
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS leases (
 lease_id BIGINT AUTO_INCREMENT PRIMARY KEY, tenant_id BIGINT NOT NULL, unit_id BIGINT NOT NULL,
 start_date DATE NOT NULL, end_date DATE NOT NULL, monthly_rent DECIMAL(12,2) NOT NULL,
 deposit_required DECIMAL(12,2) NOT NULL DEFAULT 0, advance_required DECIMAL(12,2) NOT NULL DEFAULT 0,
 daily_late_fee DECIMAL(12,2) NOT NULL DEFAULT 0, status ENUM('Active','Ended') NOT NULL DEFAULT 'Active',
 active_unit_id BIGINT GENERATED ALWAYS AS(CASE WHEN status='Active' THEN unit_id ELSE NULL END) STORED,
 UNIQUE KEY uq_active_unit(active_unit_id), FOREIGN KEY(tenant_id) REFERENCES tenants(tenant_id),
 FOREIGN KEY(unit_id) REFERENCES units(unit_id), CHECK(end_date>start_date),
 CHECK(monthly_rent>0 AND deposit_required>=0 AND advance_required>=0 AND daily_late_fee>=0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rent_bills (
 bill_id BIGINT AUTO_INCREMENT PRIMARY KEY, lease_id BIGINT NOT NULL,
 period_start DATE NOT NULL, period_end DATE NOT NULL, due_date DATE NOT NULL,
 rent_amount DECIMAL(12,2) NOT NULL, UNIQUE KEY uq_period(lease_id,period_start),
 UNIQUE KEY uq_bill_lease(bill_id,lease_id), FOREIGN KEY(lease_id) REFERENCES leases(lease_id),
 CHECK(period_end>=period_start AND rent_amount>0)
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS payments (
 payment_id BIGINT AUTO_INCREMENT PRIMARY KEY, lease_id BIGINT NOT NULL, bill_id BIGINT NULL,
 payment_type ENUM('Rent','Advance payment','Security deposit','Late fee') NOT NULL,
 amount DECIMAL(12,2) NOT NULL, payment_date DATE NOT NULL, receipt_number VARCHAR(60) NOT NULL UNIQUE,
 received_by BIGINT NOT NULL, calculation_basis DECIMAL(12,2) NOT NULL, calculation_units INT NOT NULL DEFAULT 1,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(lease_id) REFERENCES leases(lease_id),
 FOREIGN KEY(bill_id,lease_id) REFERENCES rent_bills(bill_id,lease_id),
 FOREIGN KEY(received_by) REFERENCES users(user_id), INDEX idx_payment_date(payment_date),
 CHECK(amount>0 AND calculation_basis>=0 AND calculation_units>=0),
 CHECK((payment_type IN('Rent','Late fee') AND bill_id IS NOT NULL)
    OR (payment_type IN('Advance payment','Security deposit') AND bill_id IS NULL))
) ENGINE=InnoDB;


-- Allocation moves an existing advance credit to a bill; it is not new income.
CREATE TABLE IF NOT EXISTS advance_allocations (
 payment_id BIGINT NOT NULL, bill_id BIGINT NOT NULL, amount DECIMAL(12,2) NOT NULL,
 PRIMARY KEY(payment_id,bill_id), FOREIGN KEY(payment_id) REFERENCES payments(payment_id),
 FOREIGN KEY(bill_id) REFERENCES rent_bills(bill_id), CHECK(amount>0)
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS settlements (
 settlement_id BIGINT AUTO_INCREMENT PRIMARY KEY, lease_id BIGINT NOT NULL UNIQUE,
 move_out_date DATE NOT NULL, deposit_held DECIMAL(12,2) NOT NULL, advance_credit DECIMAL(12,2) NOT NULL DEFAULT 0,
 unpaid_rent DECIMAL(12,2) NOT NULL, late_fees DECIMAL(12,2) NOT NULL,
 damage_description VARCHAR(500) NOT NULL DEFAULT '', damage_amount DECIMAL(12,2) NOT NULL,
 refund_amount DECIMAL(12,2) GENERATED ALWAYS AS
   (GREATEST(deposit_held+advance_credit-unpaid_rent-late_fees-damage_amount,0)) STORED,
 amount_owed DECIMAL(12,2) GENERATED ALWAYS AS
   (GREATEST(unpaid_rent+late_fees+damage_amount-deposit_held-advance_credit,0)) STORED,
 refund_status ENUM('Pending','Paid') NOT NULL DEFAULT 'Pending', approved_by BIGINT NOT NULL,
 approved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(lease_id) REFERENCES leases(lease_id), FOREIGN KEY(approved_by) REFERENCES users(user_id),
 CHECK(deposit_held>=0 AND advance_credit>=0 AND unpaid_rent>=0 AND late_fees>=0 AND damage_amount>=0)
) ENGINE=InnoDB;

-- Payment calendar view used by ScheduleDao/PaymentCalendar.
-- Kept in sync with database/schema_updates.sql for existing databases.
CREATE OR REPLACE VIEW payment_schedule AS
SELECT
    b.bill_id    AS schedule_id,
    b.lease_id   AS lease_id,
    b.due_date   AS due_date,
    b.rent_amount AS amount_due,
    b.period_start AS period_start,
    b.period_end AS period_end,
    CASE
        WHEN s.settlement_id IS NOT NULL AND b.period_start > s.move_out_date THEN 'Cancelled'
        WHEN s.settlement_id IS NOT NULL THEN 'Settled'
        WHEN COALESCE(paid.total, 0) + COALESCE(adv.total, 0) >= b.rent_amount
             AND COALESCE(adv.total, 0) > 0 THEN 'Advance-covered'
        WHEN COALESCE(paid.total, 0) + COALESCE(adv.total, 0) >= b.rent_amount THEN 'Paid'
        WHEN b.due_date < CURDATE() THEN 'Overdue'
        WHEN COALESCE(paid.total, 0) + COALESCE(adv.total, 0) > 0 THEN 'Partial'
        ELSE 'Upcoming'
    END AS status
FROM rent_bills b
LEFT JOIN settlements s ON s.lease_id = b.lease_id
LEFT JOIN (
    SELECT bill_id, SUM(amount) AS total
    FROM payments
    WHERE payment_type = 'Rent' AND bill_id IS NOT NULL
    GROUP BY bill_id
) paid ON paid.bill_id = b.bill_id
LEFT JOIN (
    SELECT bill_id, SUM(amount) AS total
    FROM advance_allocations
    GROUP BY bill_id
) adv ON adv.bill_id = b.bill_id;
