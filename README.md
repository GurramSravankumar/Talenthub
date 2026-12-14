# 🚀 TalentHub — Full-Stack Recruitment & AI Resume Matching Platform

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)](https://react.dev/)
[![Axios](https://img.shields.io/badge/Axios-1.7-5A29E4?logo=axios&logoColor=white)](https://axios-http.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![JWT](https://img.shields.io/badge/Security-Stateless%20JWT-7C3AED)](#)

> A modern, LinkedIn-inspired job recruitment and talent intelligence platform powered by **Spring Boot REST APIs**, **Hibernate L2 Ehcache**, **Apache PDFBox + OpenAI ATS Resume Analysis**, and a **React + Vite + Axios** frontend styled in **Violet**, **Sky Blue**, and **Light Gray**.

👤 **Author & Application Owner:** **Gurram Sravan Kumar** (`gurramsravankr@gmail.com`)

---

## 📂 Repository Structure

```text
talenthub/
├── 📄 README.md               # Project documentation, architecture & API diagrams
├── ☕ talenthub/              # Spring Boot 4 REST API Backend (Java 21 + Maven)
└── ⚛️ talenthub-frontend/     # React 18 + Vite + Axios UI (Violet / Sky Blue / Light Gray)
```

---

## 🏗️ System Architecture Diagram

```mermaid
flowchart LR
    subgraph Client ["⚛️ React Frontend (Vite :5173)"]
        UI["🎨 LinkedIn-Style UI\n(Violet · Sky Blue · Light Gray)"]
        AX["🔌 Axios Client\n(JWT Interceptor + FormData)"]
        UI --> AX
    end

    subgraph Security ["🔐 Spring Security (:8080)"]
        FILTER["🛡️ OAuth2 Resource Server\n(HmacSHA256 JWT Filter)"]
    end

    subgraph Backend ["☕ Spring Boot Application"]
        CTRL["🌐 17 REST Controllers\n(/api/v1/**)"]
        SVC["⚙️ Business Services\n+ AuditLog & Notifications"]
        CACHE["⚡ Ehcache / Spring Cache\n(jobs, companies, skills, candidates)"]
        AI["🤖 AI Resume Analyzer\n(PDFBox + OpenAI / Local Fallback)"]
        SEED["🌱 DataSeeder\n(Admin Owner Provisioning)"]
    end

    subgraph Storage ["💾 Persistence & External"]
        DB[("🐬 MySQL 8\n(talenthub DB)")]
        FS["📁 Local PDF Storage\n(Resume Files)"]
        OAI["✨ OpenAI API\n(gpt-4o-mini)"]
    end

    AX -- "REST JSON / Multipart PDF\n(Vite /api Proxy)" --> FILTER
    FILTER --> CTRL
    CTRL --> SVC
    SVC <--> CACHE
    SVC --> AI
    SVC --> DB
    SVC --> FS
    AI -.-> OAI
    SEED --> DB
```

---

## 🗄️ Database Entity & Relationship Mapping

```mermaid
erDiagram
    USER ||--o| CANDIDATE : "has profile"
    USER ||--o| RECRUITER : "works as"
    USER ||--o{ NOTIFICATION : "receives"
    USER ||--o{ COMPANY_REQUEST : "submits"

    CANDIDATE ||--|| PROFILE : "owns"
    PROFILE ||--o{ ADDRESS : "has"
    CANDIDATE ||--o{ EXPERIENCE : "logs"
    CANDIDATE ||--o{ EDUCATION : "logs"
    CANDIDATE ||--o{ CERTIFICATION : "earns"
    CANDIDATE ||--o{ PROJECT : "builds"
    CANDIDATE ||--o{ RESUME : "uploads PDF"
    CANDIDATE }o--o{ SKILL : "possesses"
    PROJECT }o--o{ SKILL : "uses"

    COMPANY ||--o{ RECRUITER : "employs"
    COMPANY ||--o{ JOB : "publishes"
    RECRUITER ||--o{ JOB : "posts"
    RECRUITER ||--o{ INTERVIEW : "conducts"

    JOB ||--o{ APPLICATION : "receives"
    CANDIDATE ||--o{ APPLICATION : "submits"
    RESUME ||--o{ APPLICATION : "attached to"

    APPLICATION ||--o{ APPLICATION_STAGE_HISTORY : "tracks"
    APPLICATION ||--o{ INTERVIEW : "schedules"
```

---

## 🔄 End-to-End Recruitment & Application Workflow

```mermaid
flowchart TD
    A["👤 Register / Login\n(/api/v1/auth)"] --> B{"Role Path"}

    B -- "Candidate" --> C["📝 Create Profile & Career History\n(/api/v1/candidates, experiences, educations)"]
    C --> D["📄 Upload PDF Resume\n(POST /api/v1/resumes)"]
    D --> E["🤖 Optional AI ATS Match\n(POST /api/v1/ai/resume-analyzer/upload)"]
    E --> F["📨 Apply to Active Job\n(POST /api/v1/applications)"]

    B -- "Company / Recruiter" --> G["🏢 Submit Company Request or Join\n(/api/v1/company-requests, /recruiters/join)"]
    G --> H["🛡️ Admin Approves Company & Recruiter\n(/api/v1/company-requests/{id}/approve)"]
    H --> I["📢 Post Active Jobs\n(POST /api/v1/jobs)"]

    F --> J["🔍 Recruiter Reviews Resume PDF & Profile\n(GET /api/v1/applications/job/{jobId})"]
    I --> J
    J --> K["📊 Move Pipeline Stage\nAPPLIED → SCREENING → INTERVIEW → OFFER → HIRED"]
    K --> L["📅 Schedule / Complete Interview\n(/api/v1/interviews)"]
    L --> M["🔔 Real-Time Alerts\n(/api/v1/notifications/me)"]
```

---

## 🗺️ Frontend-to-Backend API Mapping

| Icon | Module | Frontend Route | Backend Controller Endpoints | Access |
| :---: | --- | --- | --- | --- |
| 🔐 | **Authentication** | `/login`, `/register` | `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `GET /api/v1/users/me` | 🌐 Public / Auth |
| 💼 | **Jobs Feed** | `/` | `GET /api/v1/jobs?keyword=`, `GET /api/v1/jobs/{id}`, `GET /api/v1/jobs/company/{id}` | 🌐 Public |
| 🏢 | **Companies** | `/companies` | `GET /api/v1/companies`, `GET /api/v1/companies/{id}`, `POST /api/v1/company-requests`, `POST /api/v1/recruiters/join/{id}` | 🌐 Public / Auth |
| 👤 | **Candidate Profile** | `/candidate` | `GET/PUT /api/v1/candidates/me/profile`, `/addresses`, `/experiences`, `/educations`, `/certifications`, `/skills`, `/projects` | 🔑 Authenticated |
| 📄 | **PDF Resumes** | `/candidate` | `POST /api/v1/resumes` (multipart), `GET /me`, `GET /{id}/file` (PDF blob), `PATCH /{id}/primary`, `DELETE /{id}` | 🔑 Authenticated |
| 📋 | **Applications** | `/applications` | `POST /api/v1/applications`, `GET /me`, `GET /{id}/stages`, `PATCH /{id}/withdraw` | 🔑 Authenticated |
| 🤖 | **AI ATS Match** | `/ai-analyzer` | `POST /api/v1/ai/resume-analyzer/upload`, `POST /api/v1/ai/resume-analyzer/analyze` | 🔑 Authenticated |
| 📅 | **Interviews** | `/interviews` | `GET /candidate/me`, `GET /recruiter/me`, `POST /api/v1/interviews`, `PUT /{id}/reschedule`, `PATCH /{id}/complete`, `PATCH /{id}/cancel` | 🔑 Candidate / Recruiter |
| 🧑‍💼 | **Recruiter Hub** | `/recruiter` | `GET /recruiters/me`, `POST/PUT/PATCH/DELETE /jobs`, `GET /applications/job/{id}`, `PATCH /applications/{id}/stage`, `PUT /companies/{id}` | 🏷️ HR / Manager / CEO / Admin |
| 🛡️ | **Admin Console** | `/admin` | `GET /company-requests/pending`, `PATCH /approve`, `PATCH /reject`, `GET /companies/all`, `PATCH /companies/{id}/status`, `PATCH /recruiters/{id}/approve` | 👑 ADMIN Only |
| 🔔 | **Notifications** | `/notifications` | `GET /api/v1/notifications/me`, `PATCH /api/v1/notifications/{id}/read` | 🔑 Authenticated |

---

## ✨ Demonstration Highlights

- 🎨 **Modern LinkedIn-Inspired UI:** Built with React 18 + Vite + Axios using **Violet (`#7C3AED`)**, **Sky Blue (`#0EA5E9`)**, and **Light Gray (`#F3F4F6`)**.
- 📄 **Careful PDF Resume Handling:**
  - Client-side verification of `.pdf` extension, `application/pdf` MIME type, and `%PDF-` magic header bytes before upload.
  - Real-time Axios upload progress bar and clean multipart `FormData` transmission.
  - Authenticated PDF preview modal & download using Axios `responseType: 'blob'` with Bearer JWT headers.
- ⚡ **Caching & Performance:** Spring Cache + Ehcache L2 caching on `jobs`, `activeJobs`, `companies`, `skills`, and `candidates`.
- 🤖 **AI Resume Analyzer:** Extracts text via Apache PDFBox and evaluates skill match using OpenAI `gpt-4o-mini` (with an automatic deterministic local fallback when `OPENAI_API_KEY` is not configured).
- 🌱 **Auto-Seeded Admin Owner:** `com.sk.talenthub.common.config.DataSeeder` automatically creates the Admin Owner on startup if not present.

---

## 🚀 Quick Start (Demo Setup)

### 1️⃣ Prerequisites
- ☕ **Java 21+**
- 🐬 **MySQL 8+** running on `localhost:3306`
- 🟢 **Node.js 20+** and **npm**

### 2️⃣ Start Spring Boot Backend (`:8080`)
```powershell
cd talenthub
.\mvnw.cmd spring-boot:run
```
> MySQL database `talenthub` is auto-created (`createDatabaseIfNotExist=true`).  
> Optional: Set `OPENAI_API_KEY` environment variable to enable live OpenAI ATS analysis (local fallback works out-of-the-box without a key).

### 3️⃣ Start React Frontend (`:5173`)
```powershell
cd talenthub-frontend
npm install
npm run dev
```
Open **http://localhost:5173** in your browser.

### 4️⃣ Seeded Demo Accounts (For Demo)
On startup, `DataSeeder` automatically provisions:
- 👑 **Admin Owner:** Gurram Sravan Kumar — `gurramsravankr@gmail.com` / `Sravan@9398` (`ADMIN`)
- 🏢 **Company:** `Trisul Pvt. Ltd.` (`ACTIVE`)
- 🧑‍💼 **Manager (controls HR & Company):** Sahida — `sahida@gmail.com` / `sahida@9398` (`MANAGER`)
- 📋 **HR (3 active jobs: Java Developer, MERN Stack Developer, Data Analyst):** Pavan Kalyan — `pavankalyan@gmail.com` / `pavan@9398` (`HR`)
- 👤 **Candidates (with profiles, PDF resumes, applications & interviews):**
  - `aarav.sharma@gmail.com` / `Aarav@9398`
  - `priya.nair@gmail.com` / `Priya@9398`
  - `rahul.verma@gmail.com` / `Rahul@9398`

*(Update or externalize credentials before deploying to production.)*

---

## 🧪 Running Tests

### Backend Unit, Controller, Repository & E2E Tests
```powershell
cd talenthub
.\mvnw.cmd test
```

### Frontend Production Build Check
```powershell
cd talenthub-frontend
npm run build
```

---

## 📄 Ownership

Developed and maintained by **Gurram Sravan Kumar** (`gurramsravankr@gmail.com`).


Thank you for reading my project description