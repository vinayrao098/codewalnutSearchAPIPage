# Product Search

A lightweight Spring Boot + React product search application implementing the search requirements from the SearchHub specification (prefix matching on `nameKey`, active-only filtering, category filter, deterministic ordering, server-side pagination, and input validation). Authentication, admin visibility controls, and deployment setup are intentionally omitted.

## Prerequisites
- Java 21+
- Maven 3.9+
- Node.js 20+ and npm

## Run the Backend (`:8080`)
```sh
cd backend
mvn spring-boot:run
```
Seeds deterministic fixtures (`FIX-001`–`FIX-007`) and 60 sample products into an in-memory H2 database on startup.

Example request:
```sh
curl "http://localhost:8080/api/products/search?q=alpha&category=TOOLS&page=0&size=2"
```

## Run the Frontend (`:5173`)
```sh
cd frontend
npm install
npm run dev
```
Open http://localhost:5173. Vite proxies `/api/products` to `http://localhost:8080`.

## Run Tests
Backend unit and MockMvc API tests:
```sh
cd backend
mvn test
```

Frontend unit/component tests:
```sh
cd frontend
npm test
```

## AI Usage & Verification
- **AI tool used:** Antigravity (AI coding assistant) to scaffold the Spring Boot search API, JPA repository/indexes, React search page, and unit/integration tests from the search specification.
- **How results were checked:**
  - Reviewed all generated Java and React files for spec compliance (input validation, `Locale.ROOT` normalization, literal LIKE escaping, active-only filtering, deterministic sorting, 300 ms debouncing, and stale-response cancellation).
  - Ran backend unit and `MockMvc` API tests (`mvn test`: 7 passed, 0 failed).
  - Ran frontend Vitest tests (`npm test`: 2 passed, 0 failed) and production build (`npm run build`).
  - Verified live responses from `http://localhost:8080/api/products/search` and the Vite proxy at `http://localhost:5173`.

