# React + Spring Boot POC

**Author:** Gopinath Rao Anumantha Rao  
**GitHub:** [github.com/gopinathrao-anumantharao](https://github.com/gopinathrao-anumantharao)  
**Stack:** React 18 · Spring Boot 4.0.4 · Java 21 · H2 · Maven · Swagger/OpenAPI 3

A full-stack payment dashboard POC demonstrating React fundamentals connected to a real Spring Boot REST API.

---

## Project Structure

```
react-springboot-poc/
│
├── README.md
├── .gitignore
│
├── react-guide/
│   └── react-fundamentals.html         ← Interactive React guide (open in browser)
│                                          Covers: components, useState, useEffect,
│                                          useContext, useMemo, props, forms, lists
│
├── frontend/
│   └── payment-dashboard.html          ← React app (open in browser — no npm needed)
│
└── backend/                            ← Spring Boot project
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/gopinath/poc/
        │   │   ├── PaymentApplication.java         ← Run this
        │   │   ├── config/OpenApiConfig.java        ← Swagger setup
        │   │   ├── controller/PaymentController.java← REST API
        │   │   ├── service/PaymentService.java      ← Business logic
        │   │   ├── repository/PaymentRepository.java← JPA queries
        │   │   └── entity/Payment.java              ← DB entity
        │   └── resources/
        │       ├── application.yml                  ← H2 + JPA config
        │       └── data.sql                         ← 8 seed payments
        └── test/java/com/gopinath/poc/
            ├── unit/PaymentServiceUnitTest.java     ← Mockito, BDD, Parameterized
            ├── slice/PaymentRepositorySliceTest.java← JPA queries against H2
            ├── slice/PaymentControllerSliceTest.java← HTTP layer, service mocked
            ├── integration/PaymentIntegrationTest.java ← Full service+DB flow
            └── api/PaymentApiTest.java              ← Full HTTP round-trip tests
```

---

## React Concepts Demonstrated

| Concept | File | What it does |
|---------|------|-------------|
| `useState` | `payment-dashboard.html` → usePayments hook | Payments list, loading, search, form data |
| `useEffect` | `payment-dashboard.html` → usePayments hook | Fetches from Spring Boot API on page load |
| `useMemo` | `payment-dashboard.html` → usePayments hook | Filters/sorts without re-calling the API |
| `useCallback` | `payment-dashboard.html` → usePayments hook | Stable functions for add/update/delete |
| `createContext` | `payment-dashboard.html` → AppProvider | Shared theme + toast notifications |
| `useContext` | Every component | Reads theme without prop drilling |
| Custom Hook | `usePayments()` | All data logic extracted (like Angular service) |
| Props | `StatCard`, `StatusBadge` | Data passed from parent to child |
| Callback Props | `PaymentForm` | `onAdd`, `onClose` — child notifies parent |
| Controlled Form | `PaymentForm`, `EditForm` | `value={state}` + `onChange={setter}` |
| Conditional Render | Dashboard | `{loading && <Spinner/>}`, `{error && <Banner/>}` |
| List Render | Payment table | `{payments.map(p => <tr key={p.id}>)}` |

---

## How to Run

### Step 1 — Start Spring Boot

**In IntelliJ:**
1. `File → Open` → select the `backend` folder
2. Open `PaymentApplication.java`
3. Click **▶ Run** next to the `main` method

**Or terminal:**
```bash
cd backend
mvn spring-boot:run
```

Look for: `Started PaymentApplication in 2.x seconds` in the console.

---

### Step 2 — Open the React frontend

1. Double-click `frontend/payment-dashboard.html`
2. Opens in your browser automatically
3. Top-right shows: `● Spring Boot connected`

---

### Step 3 — Read the React guide

Double-click `react-guide/react-fundamentals.html` for the interactive guide covering every React concept used in this project — with live demos, Angular comparisons, and a self-test quiz.

---

## Viewing the H2 Database

```
URL:      http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:paymentdb    ← must be exact
User:     sa
Password: (leave blank)
```

**Useful SQL:**
```sql
SELECT * FROM payments;
SELECT status, COUNT(*), SUM(amount) FROM payments GROUP BY status;
SELECT * FROM payments WHERE from_account = 'Gopinath Rao Anumantha Rao';
```

---

## API Endpoints

Base URL: `http://localhost:8080/api/payments`

| Method | URL | Description |
|--------|-----|-------------|
| `GET` | `/api/payments` | All payments |
| `GET` | `/api/payments/{id}` | Single payment |
| `GET` | `/api/payments/stats` | Dashboard summary |
| `GET` | `/api/payments/search?term=Gopinath` | Search |
| `POST` | `/api/payments` | Create |
| `PUT` | `/api/payments/{id}` | Update |
| `PATCH` | `/api/payments/{id}/status?status=completed` | Change status |
| `DELETE` | `/api/payments/{id}` | Delete |

**Swagger UI:** `http://localhost:8080/swagger-ui.html` — try all endpoints in the browser.

---

## Tests

```bash
cd backend
mvn test
```

| File | Type | Key concepts |
|------|------|-------------|
| `PaymentServiceUnitTest` | Unit | `@ExtendWith(MockitoExtension)`, BDD given/when/then, `@ParameterizedTest` |
| `PaymentRepositorySliceTest` | Repository | `@SpringBootTest + @Transactional`, real H2, custom JPQL queries |
| `PaymentControllerSliceTest` | Controller | `@MockitoBean`, `TestRestTemplate`, HTTP status codes |
| `PaymentIntegrationTest` | Integration | Full service + repository + H2 — nothing mocked |
| `PaymentApiTest` | REST API | `RANDOM_PORT`, full HTTP round-trip, CORS verification |

---

## Pushing to GitHub

```bash
cd react-springboot-poc

git init
git add .
git commit -m "Initial commit: React + Spring Boot POC

React 18: useState, useEffect, useMemo, useContext, custom hooks, controlled forms
Spring Boot 4.0.4: REST CRUD API, Swagger/OpenAPI 3, H2, JPA
Testing: Unit, Repository, Controller, Integration, REST API tests
React guide: Interactive fundamentals reference with live demos"

git remote add origin https://github.com/gopinathrao-anumantharao/react-springboot-poc.git
git branch -M main
git push -u origin main
```

---

## Quick Reference

```
START:        Run PaymentApplication.java in IntelliJ
FRONTEND:     Open frontend/payment-dashboard.html in browser
REACT GUIDE:  Open react-guide/react-fundamentals.html in browser
SWAGGER:      http://localhost:8080/swagger-ui.html
H2 CONSOLE:   http://localhost:8080/h2-console  (jdbc:h2:mem:paymentdb / sa / blank)
API:          http://localhost:8080/api/payments
TESTS:        cd backend && mvn test
```
