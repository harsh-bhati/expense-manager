# Mini Expense Manager

A full-stack application to track daily expenses with automatic categorization, CSV import, and anomaly detection.


<img width="1798" height="833" alt="dashboard" src="https://github.com/user-attachments/assets/5dea20db-a6ee-4932-8428-2c8444e82b5d" />
<img width="1450" height="840" alt="adding expense" src="https://github.com/user-attachments/assets/854a259e-ba29-45e1-9983-aa0ffa82ad05" />
<img width="1668" height="798" alt="uploading csv file" src="https://github.com/user-attachments/assets/942d4aa7-cfa6-4530-913b-8593c80f634e" />
<img width="1795" height="852" alt="all expenses" src="https://github.com/user-attachments/assets/93df1826-7425-4003-94ce-05fd6cc5bdcc" />

## Features
- **Add Expense Manually**: Date, Amount, Vendor Name, Description. Category is auto-assigned from vendor (e.g., Swiggy → Food).
- **Upload via CSV**: Bulk import expenses. Expected columns: `date`, `amount`, `vendor` (or `vendorName`), `description`.
- **Rule-Based Categorization**: Built-in vendor-to-category mapping (Swiggy, Zomato → Food; Amazon, Flipkart → Shopping; etc.).
- **Anomaly Detection**: Expenses > 3× the average for their category are flagged.
- **Dashboard**: Monthly totals per category, top 5 vendors by spend, and list of anomalies.

## Tech Stack

- **Frontend**: React + TypeScript (Vite)
- **Backend**: Java Spring Boot
- **Database**: PostgreSQL

## Prerequisites

- Java 17+
- Node.js 18+
- PostgreSQL
- Maven

## Setup

### 1. Database

Create a PostgreSQL database:

```sql
CREATE DATABASE expense_manager;
```

### 2. Backend Configuration

Edit `expense-manager-backend/src/main/resources/application.properties` if needed:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/expense_manager
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### 3. Run Backend

```bash
cd expense-manager-backend
mvn spring-boot:run
```

Backend runs at http://localhost:8080

### 4. Run Frontend

```bash
cd expense-manager-frontend
npm install
npm run dev
```

Frontend runs at http://localhost:5173 with API proxy to backend.

## Usage

1. **Dashboard**: View monthly summary, category totals, top vendors, and anomalies.
2. **Add**: Add a single expense. Category is inferred from vendor name.
3. **Upload**: Upload a CSV file. Use `sample-expenses.csv` in the project root as a template.
4. **List**: Browse all expenses. Anomalies are highlighted.

## CSV Format

| Column   | Description   |
|----------|---------------|
| date     | YYYY-MM-DD    |
| amount   | Number        |
| vendor   | Vendor name   |
| description | Optional   |

## Vendor → Category Examples

| Vendor  | Category   |
|---------|------------|
| Swiggy, Zomato | Food |
| Amazon, Flipkart | Shopping |
| Uber, Ola | Transport |
| Netflix, Spotify | Entertainment |
| Blinkit, BigBasket | Groceries |

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/expenses | List all expenses |
| POST | /api/expenses | Add expense |
| POST | /api/expenses/upload | Upload CSV |
| GET | /api/expenses/dashboard?year=&month= | Dashboard data |
| GET | /api/expenses/category/{category} | Filter by category |

## Troubleshooting

**"column anomaly does not exist"**: The app runs an automatic migration on startup. If the error persists, run manually:
```bash
psql -U postgres -d expense_manager -f expense-manager-backend/add-anomaly-column.sql
```
