# 🛡️ Insurance Fraud Investigator — Frontend

An Angular 20 frontend for the Automated Insurance Claim Fraud Investigator system.

---

## 🧠 Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Angular 20 (Standalone Components) |
| UI Library | Angular Material |
| Styling | TailwindCSS v3 |
| State | Angular Signals |
| HTTP | HttpClient + Functional Interceptor |
| Notifications | ngx-toastr |
| Auth | JWT (localStorage) |

---

## 📁 Project Structure

```
fraud-investigator-frontend
├─ angular.json
├─ tailwind.config.js
├─ package.json
├─ src
│  ├─ app
│  │  ├─ app.config.ts
│  │  ├─ app.routes.ts
│  │  ├─ app.ts
│  │  ├─ app.html
│  │  ├─ core
│  │  │  ├─ guards
│  │  │  │  ├─ auth.guard.ts
│  │  │  │  └─ role.guard.ts
│  │  │  ├─ interceptors
│  │  │  │  └─ jwt.interceptor.ts
│  │  │  ├─ models
│  │  │  │  ├─ claim.model.ts
│  │  │  │  ├─ document.model.ts
│  │  │  │  ├─ fraud-report.model.ts
│  │  │  │  └─ user.model.ts
│  │  │  └─ services
│  │  │     ├─ auth.service.ts
│  │  │     ├─ claim.service.ts
│  │  │     └─ document.service.ts
│  │  └─ features
│  │     ├─ admin
│  │     │  ├─ claim-detail/
│  │     │  ├─ claim-list/
│  │     │  └─ fraud-report/
│  │     ├─ auth
│  │     │  ├─ login/
│  │     │  └─ register/
│  │     └─ user
│  │        ├─ dashboard/
│  │        ├─ my-claims/
│  │        └─ new-claim/
│  ├─ environments
│  │  ├─ environment.ts
│  │  └─ environment.prod.ts
│  ├─ main.ts
│  ├─ styles.css
│  └─ material-theme.scss
```

---

## 🔐 User Roles & Access

| Role | Access |
|------|--------|
| `USER` | Dashboard, New Claim, My Claims |
| `ADMIN` | All Claims, Claim Detail, Fraud Report, Approve/Reject |
| `INVESTIGATOR` | Same as ADMIN |

---

## 🗺️ Routes

| Route | Access | Description |
|-------|--------|-------------|
| `/login` | Public | Login page |
| `/register` | Public | Register page |
| `/dashboard` | USER+ | User dashboard with claim stats |
| `/claims/new` | USER+ | Submit new claim (3-step stepper) |
| `/claims/my` | USER+ | View own claims |
| `/admin/claims` | ADMIN+ | All claims with filter |
| `/admin/claims/:id` | ADMIN+ | Claim detail + actions |
| `/admin/reports/:id` | ADMIN+ | Full fraud investigation report |

---

## 🔄 New Claim Flow

```
Step 1 → Fill claim info (vehicle, chassis, date, location)
Step 2 → Upload documents (ACCIDENT_PHOTO, FIR, REPAIR_BILL, VEHICLE_INFO)
Step 3 → Submit for AI analysis
```

---

## 🚀 Getting Started

### Prerequisites
- Node.js 20+
- Angular CLI 20+

### Setup

1. Clone the repository:
```bash
git clone <repo-url>
cd fraud-investigator-frontend
```

2. Install dependencies:
```bash
npm install
```

3. Configure environment — `src/environments/environment.ts`:
```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```

4. Run the application:
```bash
ng serve
```

App starts at `http://localhost:4200`

---

## 🏗️ Build

```bash
# Production build
ng build --configuration=production
# Output: dist/fraud-investigator-frontend/
```

---

## 🔧 Key Angular 20 Patterns Used

| Pattern | Usage |
|---------|-------|
| Standalone Components | All components — no NgModule |
| Signals | State management (`signal`, `computed`) |
| `inject()` | Dependency injection in components |
| `@if / @for` | New control flow syntax |
| Functional Guards | `authGuard`, `adminGuard` |
| Functional Interceptor | `jwtInterceptor` — auto-attaches Bearer token |
| Lazy Loading | All routes use `loadComponent` |

---

## 📬 API Integration

| Component | Method | Endpoint |
|-----------|--------|----------|
| Login | POST | `/auth/login` |
| Register | POST | `/auth/register` |
| New Claim | POST | `/claims` |
| Upload Document | POST | `/claims/{id}/documents/upload` |
| My Claims | GET | `/claims/my-claims` |
| All Claims | GET | `/claims` |
| Claim Detail | GET | `/claims/{id}` |
| AI Analysis | POST | `/claims/{id}/analyze` |
| Fraud Report | GET | `/claims/{id}/report` |
| Update Status | PATCH | `/claims/{id}/status` |

---

## 📊 Fraud Score Display

| Score | Color | Risk |
|-------|-------|------|
| 0–40 | 🟢 Green | Low |
| 41–70 | 🟡 Yellow | Medium |
| 71–100 | 🔴 Red | High |

---

*Built using Angular 20 + Angular Material + TailwindCSS*