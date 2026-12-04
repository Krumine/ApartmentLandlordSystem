

-- 1. Tenant archiving (required by TenantDao.java / Tenant.java)
ALTER TABLE tenants
    ADD COLUMN IF NOT EXISTS archived BOOLEAN NOT NULL DEFAULT FALSE AFTER emergency_contact;



-- 1b. Emergency contact number (record-keeping)
ALTER TABLE tenants
    ADD COLUMN IF NOT EXISTS emergency_contact_number VARCHAR(30) NOT NULL DEFAULT '' AFTER emergency_contact;
-- 2. Payment calendar view (required by ScheduleDao.java / PaymentCalendar.java)
--    Maps each persisted rental period (rent_bills) to the proposal's
--    payment_schedule schema and derives its current status from payments.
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

-- 3. Verify
-- DESCRIBE tenants;
-- DESCRIBE payment_schedule;
