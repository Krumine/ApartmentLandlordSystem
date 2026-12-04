# Apartment Landlord System v2

A **Java Swing desktop application** backed by **MySQL/MariaDB** for managing apartment rental operations — units, tenants, leases, payments, move-out settlements, and reports.

Built as an OOP course project demonstrating layered architecture, design patterns, and database-driven workflows.

---

## Features

### Core Modules
- **Unit Management** — CRUD for units with status (Vacant / Occupied / Under repair)
- **Tenant Records** — Full name, contact, ID, emergency contact + number (record-keeping only, no SMS)
- **Lease Management** — Link tenant to unit with rent, deposit, advance, daily late fee, dates
- **Payments** — Rent, Advance, Security Deposit, Late Fee with auto-generated receipts (`RF-date-UUID`)
- **Payment Calendar** — Month-grid with color-coded statuses (Paid, Advance-covered, Partial, Overdue, Upcoming, Settled, Cancelled) driven by `payment_schedule` DB view
- **Late Fees** — Automatic: overdue days × lease daily fee

### Settlement Workflow (5 Steps)
1. **Calculate** — Preview deductions: `deposit + advance − unpaid rent − late fees − damages`
2. **Save Calculation** — Snapshot stored; **lease stays active** for collections
3. **Record Collection** — Accept partial amounts; deduction order: rent → late fees → remainder adds to advance credit; updates `advance_credit`, `unpaid_rent`, `late_fees`; receipt `SETTLE-{id}-{UUID}`
4. **Close Lease** — Enabled only when `amountOwed == 0`; ends lease + marks unit Vacant
5. **Confirm Refund Paid** — Sets `refund_status = Paid`; UI shows refund as `0.00`

### Reports (Export + Print)
- Collections Report
- Arrears Report
- Occupancy Report
- Settlement Report

### Security & Access
- **Admin** — Full access including Accounts (user management)
- **Staff** — Limited: Dashboard, Tenants, Payments
- PreparedStatements everywhere, transactional writes with rollback, role-checked at service layer

---

## Architecture

```
UI (Swing) → Service Layer → DAO Layer → MySQL/MariaDB
```

| Layer | Key Classes |
|-------|-------------|
| UI | `App`, `*Panel`, `PaymentCalendar`, `LoginFrame` |
| Service | `RentalService`, `RentalData`, `Billing`, `AuthService`, `ExportService`, `Validation` |
| DAO | `DBConnection`, `Jdbc`, `*Dao` (Tenant, Unit, Lease, Payment, Settlement, Schedule, User) |
| Model | `User`→`Admin`/`Staff`, `Payment`→`Rent`/`Advance`/`Deposit`/`LateFee`, `Lease`, `Tenant`, `Unit`, `DepositSettlement` |
| Reports | `Reportable` interface + implementations |

**OOP Principles Applied**
- **Encapsulation** — Private final fields, validation in constructors
- **Inheritance** — `User`, `Payment` hierarchies
- **Polymorphism** — `computeAmountDue()`, `getDescription()`, `generateReport()`
- **Abstraction** — Abstract classes, interfaces (`Reportable`, `AppContext`)

---

## Database

- **Database:** `rentflow_landlord` (XAMPP MariaDB/MySQL)
- **User:** `root` (empty password by default)
- **Key Tables:** `users`, `units`, `tenants`, `leases`, `rent_bills`, `payments`, `advance_allocations`, `settlements`, `application_lock`
- **View:** `payment_schedule` — powers calendar & schedule table status
- **Schema Files:** `database/apartmentDB.sql` (fresh), `database/schema_updates.sql` (idempotent upgrades)

---

## Requirements

- **Java 21+**
- **MySQL Connector/J** (tested with `mysql-connector-j-26.10.0.jar`)
- **XAMPP** (MariaDB/MySQL) running on `localhost:3306`

---

## Run

```powershell
# Compile
javac --module-path "mysql-connector-j-26.10.0.jar" --release 21 -d bin -encoding UTF-8 $(Get-ChildItem -Recurse -Filter "*.java" -Path src | Select-Object -ExpandProperty FullName)

# Run
java --module-path "bin;mysql-connector-j-26.10.0.jar" -m apartmentLandlordSystem/uiPackage.App
```

> The main app opens **maximized**; Login/Register dialogs are normal-sized.

---

## Project Structure

```
apartmentLandlordSystem/
├── database/
│   ├── apartmentDB.sql
│   └── schema_updates.sql
├── src/
│   ├── module-info.java
│   ├── db.properties          # (gitignored - local DB config)
│   ├── dbAccessObjects/
│   ├── model/
│   ├── report/
│   ├── service/
│   └── uiPackage/
├── bin/                       # (gitignored - compiled classes)
├── .gitignore
└── README.md
```

---

## License

Academic project — free to use for learning/reference.