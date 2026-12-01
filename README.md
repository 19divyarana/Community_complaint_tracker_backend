# Community Complaint Tracker

A REST API for residents to report community issues (water, electricity, roads, etc.) and for admins to track them. When a complaint is submitted, **Groq AI** automatically assigns a **category**, **priority**, and a short **summary**.

Built with **Spring Boot**, **JPA/Hibernate**, **MySQL**, and the **Groq API**.

---

## Features

- Create complaints with AI-generated category, priority, and summary
- List and filter complaints by status and category
- Look up complaints by resident email
- Update complaint status (e.g. `OPEN` -> `IN_PROGRESS`)
- Add admin/resident comments to a complaint
- Re-run AI analysis on any complaint
- Dashboard stats: counts by status and category
- Delete complaints

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17+ |
| Framework | Spring Boot |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL |
| AI | Groq API |
| Build tool | Maven |
| IDE | Eclipse |

## Architecture

Layered architecture:

```
Controller  ->  Service  ->  Repository  ->  Database
 (REST API)    (business     (JPA/Hibernate)   (MySQL)
               logic + Groq)
```

- **Controller**: handles HTTP requests and responses
- **Service**: business logic and Groq AI integration
- **Repository**: database access through JPA
- **Database**: stores complaints and comments

---

## Prerequisites

- JDK 17 or higher
- Maven
- MySQL server running locally
- Eclipse IDE (or any Java IDE)
- A Groq API key from https://console.groq.com

## Setup (Eclipse)

### 1. Import the project
`File > Import > Maven > Existing Maven Projects` and select this project folder.

### 2. Create the database
```sql
CREATE DATABASE complaint_tracker;
```

### 3. Configure database credentials
Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/complaint_tracker
spring.datasource.username=YOUR_DB_USERNAME
spring.datasource.password=YOUR_DB_PASSWORD
spring.jpa.hibernate.ddl-auto=update
```

> Adjust the property names to match your existing file. Hibernate creates the tables automatically when `ddl-auto` is `update`.

### 4. Set your Groq API key
The key is read from the `GROQ_API_KEY` environment variable. **Never commit it to Git.**

**In Eclipse:**
`Run > Run Configurations > (select your app) > Environment tab > New`
- Name: `GROQ_API_KEY`
- Value: `your_key_here`

**Or from a terminal:**

```bash
# Linux / macOS
export GROQ_API_KEY=your_key_here

# Windows (PowerShell)
$env:GROQ_API_KEY="your_key_here"
```

### 5. Run the application
Right-click `ComplaintTrackerApplication.java` > `Run As > Java Application`.

Or from the command line:

```bash
mvn spring-boot:run
```

The API starts at **http://localhost:8080**.

---

## API Endpoints

Base URL: `http://localhost:8080`

| Method | URL | Purpose |
|---|---|---|
| POST | `/api/complaints` | Create a complaint (Groq sets category, priority, summary) |
| GET | `/api/complaints?status=OPEN&category=WATER` | List / filter complaints |
| GET | `/api/complaints/{id}` | Get one complaint |
| GET | `/api/complaints/resident?email=a@b.com` | Get complaints by resident email |
| PATCH | `/api/complaints/{id}/status` | Update status |
| POST | `/api/complaints/{id}/comments` | Add a comment |
| POST | `/api/complaints/{id}/reanalyze` | Re-run Groq analysis |
| DELETE | `/api/complaints/{id}` | Delete a complaint |
| GET | `/api/complaints/stats` | Counts by status and category |

### Request bodies

**Create complaint** - `POST /api/complaints`
```json
{
  "title": "No water supply",
  "description": "No water in Block B since morning",
  "location": "Block B",
  "residentName": "Ravi",
  "residentEmail": "ravi@mail.com"
}
```

**Update status** - `PATCH /api/complaints/{id}/status`
```json
{
  "status": "IN_PROGRESS"
}
```

**Add comment** - `POST /api/complaints/{id}/comments`
```json
{
  "author": "Admin",
  "message": "Plumber assigned"
}
```

---

## Quick Test with cURL

```bash
# Create a complaint
curl -X POST http://localhost:8080/api/complaints \
  -H "Content-Type: application/json" \
  -d '{"title":"No water supply","description":"No water in Block B since morning","location":"Block B","residentName":"Ravi","residentEmail":"ravi@mail.com"}'

# List open water complaints
curl "http://localhost:8080/api/complaints?status=OPEN&category=WATER"

# Update status
curl -X PATCH http://localhost:8080/api/complaints/1/status \
  -H "Content-Type: application/json" \
  -d '{"status":"IN_PROGRESS"}'

# Add a comment
curl -X POST http://localhost:8080/api/complaints/1/comments \
  -H "Content-Type: application/json" \
  -d '{"author":"Admin","message":"Plumber assigned"}'

# View stats
curl http://localhost:8080/api/complaints/stats
```

You can also test with **Postman** or **Insomnia** using the same URLs and bodies.

---

## How the AI Analysis Works

1. A resident submits a complaint (title, description, location).
2. The service sends the complaint text to the Groq API.
3. Groq returns a **category**, **priority**, and **summary**.
4. These are saved with the complaint in the database.
5. If the analysis looks wrong, call `POST /api/complaints/{id}/reanalyze` to run it again.

## Troubleshooting

| Problem | Fix |
|---|---|
| `Communications link failure` | Make sure MySQL is running and the URL, username, and password are correct |
| `Unknown database 'complaint_tracker'` | Run `CREATE DATABASE complaint_tracker;` |
| AI fields are empty or the Groq call fails | Check that `GROQ_API_KEY` is set in your Run Configuration and the key is valid |
| `Port 8080 already in use` | Stop the other app, or set `server.port=8081` in `application.properties` |
| Java version errors | Make sure Eclipse is using JDK 17 or higher |

## Security Note

Do not hardcode or commit your Groq API key or database password. Use environment variables and add any local config files containing secrets to `.gitignore`.

## Future Improvements

- Authentication and role-based access (resident vs admin)
- Email notifications on status changes
- Image attachments for complaints
- Pagination and sorting on list endpoints
- Swagger / OpenAPI documentation

## License

Add your preferred license here (e.g. MIT).
