# 🚀 ProjectPulse

### Understand Your Codebase. Discover Your Project's Pulse.

ProjectPulse is a Git-based repository analysis platform that transforms GitHub development activity into clear, meaningful insights.

It helps developers explore repository information, analyze commit history, understand contributor activity, and gain visibility into project development.

## ✨ Features

- **GitHub Repository Analysis:** Enter a GitHub repository URL to retrieve repository information.
- **Commit Tracking:** Fetch commit history and examine commit messages, authors, and dates.
- **Contributor Analytics:** Identify contributors and view their contribution counts.
- **Repository Statistics:** Display total commits, contributors, stars, and forks.
- **Activity Summary:** Highlight the most active contributor and latest commit date.
- **Commit Filtering:** Filter commits by author or date range.
- **Database Integration:** Store repository and commit information using MySQL.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend development |
| Spring Boot | REST API development |
| React.js | Frontend development |
| JavaScript | Frontend functionality |
| MySQL | Database |
| GitHub REST API | Repository and commit data |
| Maven | Backend dependency management |
| Vite | Frontend development environment |
| Git & GitHub | Version control |

## 🏗️ Project Structure

```text
ProjectPulse/
│
├── Backend/
│   └── Server/
│       ├── src/
│       │   └── main/
│       │       ├── java/
│       │       └── resources/
│       └── pom.xml
│
├── Frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   └── vite.config.js
│
├── .gitignore
└── README.md
```

## ⚙️ Getting Started

### Prerequisites

Make sure you have installed:

- Java JDK 21 or later
- Node.js and npm
- MySQL Server
- Git

### 1. Clone the repository

```bash
git clone https://github.com/NandiniKoli/ProjectPulse.git
cd ProjectPulse
```

### 2. Configure the database

Create a MySQL database:

```sql
CREATE DATABASE projectpulse;
```

Configure your database credentials in the backend's `application.properties`.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/projectpulse
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8080
```

**Security:** Replace `YOUR_PASSWORD` with your local database password. Never commit real credentials to GitHub.

### 3. Run the backend

Open the Backend/Server folder in VS Code and run the Spring Boot application.

Backend URL:

```text
http://localhost:8080
```

### 4. Run the frontend

Open another terminal:

```bash
cd Frontend
npm install
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

## 🔌 API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/test` | Test backend connectivity |
| GET | `/api/github/repos/{owner}/{name}` | Fetch repository details |
| GET | `/api/github/saved/{owner}/{name}` | Retrieve saved repository |
| GET | `/api/github/repos/{owner}/{name}/commits` | Fetch repository commits |
| GET | `/api/github/repos/{owner}/{name}/contributors` | Fetch contributor statistics |
| GET | `/api/github/repos/{owner}/{name}/activity` | Retrieve repository activity |
| GET | `/api/github/repos/{owner}/{name}/commits/filter?author={author}` | Filter commits by author |
| GET | `/api/github/repos/{owner}/{name}/commits/date?startDate={start}&endDate={end}` | Filter commits by date |

## 📊 How It Works

1. The user enters a GitHub repository URL.
2. The React frontend sends a request to the Spring Boot backend.
3. The backend communicates with the GitHub REST API.
4. Repository and commit information is retrieved and stored in MySQL.
5. ProjectPulse processes contributor and activity information.
6. The dashboard presents repository analytics.

## 🔮 Future Enhancements

- Interactive contribution and activity charts.
- Export repository analytics as CSV and PDF.
- Advanced team contribution insights.
- AI-powered repository analysis.
- Improved authentication and private repository support.

## 🎯 Project Goal

The goal of ProjectPulse is to make GitHub repository activity easier to understand by converting development data into useful, accessible insights.

## 👩‍💻 Author

**Nandini Koli**

- GitHub: [@NandiniKoli](https://github.com/NandiniKoli)

---

⭐ If you find ProjectPulse interesting, consider giving the repository a star!

**Built with Java, Spring Boot, React and MySQL.**
