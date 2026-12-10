# AI Resume Analyzer

A full-stack web app that analyzes a resume (PDF) against a job description and tells the candidate how well they fit, with concrete ways to improve.

**Tech stack:** Java 21 · Spring Boot 3 · Spring Data JPA · MySQL · Apache PDFBox · React 19 · Vite · Bootstrap 5 · jsPDF

## Features

- **Upload a resume PDF** and a job description (as a PDF *or* pasted text)
- **Candidate details extraction**: name, email, phone and education
- **Three scores**
  - **Job Match**: share of the job's required skills found in the resume, blended with keyword overlap
  - **ATS Score**: contact details, standard sections (Education, Skills, Projects/Experience, Certifications) and job keywords
  - **Resume Score**: overall strength (skills, projects, internships, publications, hackathons, competitive programming)
- **Skill gap analysis**: detects 60+ technical skills with whole-word matching (so *JavaScript* is not counted as *Java*, and *GitHub* is not counted as *Git*)
- **Strengths and personalised suggestions**
- **Analysis history** saved in MySQL: view past reports again or delete them
- **Download the report as a PDF**
- Clear error messages for non-PDF, empty or scanned (image-only) files

## Architecture

```
frontend/  (React, port 5173)  ──HTTP──▶  backend/  (Spring Boot, port 8081)  ──JPA──▶  MySQL
                                              │
                                              ├─ PDFUtil         PDF → text (PDFBox)
                                              ├─ ResumeParser    name / email / phone / education / sections
                                              ├─ SkillMatcher    skill dictionary with alias + word-boundary matching
                                              └─ ResumeAnalyzer  scores, strengths, suggestions
```

## Getting started

### Prerequisites
- Java 21+, Maven (or the included `mvnw`)
- Node.js 20+
- MySQL 8 running locally

### 1. Backend

The database `resume_analyzer` is created automatically on first run. Credentials come from environment variables:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/resume_analyzer?createDatabaseIfNotExist=true` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | *(empty)* |
| `CORS_ORIGINS` | `http://localhost:5173` |

```powershell
cd backend
$env:DB_PASSWORD = "your-mysql-password"
./mvnw spring-boot:run
```

### 2. Frontend

```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173.

## REST API

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/analysis/analyze` | multipart: `resume` (PDF) + `jobDescription` (PDF) **or** `jobDescriptionText` |
| `GET` | `/analysis/history` | All saved analyses, newest first |
| `GET` | `/analysis/{id}` | One analysis |
| `DELETE` | `/analysis/{id}` | Delete an analysis |
| `POST` | `/resume/upload` | Resume-only analysis against commonly requested skills |
| `POST` | `/job/upload` | Extract required skills from a job description PDF |

Errors return JSON such as `{"error": "Resume must be a PDF file."}` with a 4xx status.

## Tests

```powershell
cd backend
./mvnw test
```

Unit tests cover skill matching, resume parsing and scoring. Integration tests exercise the REST API end to end with generated PDFs and an in-memory H2 database, so no MySQL is needed to run them.

## Author

**Sharmitha K**, B.E. Electronics and Communication Engineering
