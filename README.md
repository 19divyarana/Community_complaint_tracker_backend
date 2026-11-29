# Community Complaint Tracker (Spring Boot + JPA/Hibernate + Groq AI)

Layered architecture: **Controller -> Service -> Repository -> Database**

## Eclipse setup
1. File > Import > Maven > Existing Maven Projects > select this folder.
2. Create DB: `CREATE DATABASE complaint_tracker;`
3. Edit DB username/password in `src/main/resources/application.properties`.
4. Set your Groq key (https://console.groq.com): Run > Run Configurations > Environment tab > add `GROQ_API_KEY`.
5. Right-click `ComplaintTrackerApplication.java` > Run As > Java Application (JDK 17+).

## Endpoints (http://localhost:8080)
| Method | URL | Purpose |
|---|---|---|
| POST | /api/complaints | Create (Groq sets category, priority, summary) |
| GET | /api/complaints?status=OPEN&category=WATER | List / filter |
| GET | /api/complaints/{id} | Get one |
| GET | /api/complaints/resident?email=a@b.com | Complaints by resident |
| PATCH | /api/complaints/{id}/status | Update status |
| POST | /api/complaints/{id}/comments | Add comment |
| POST | /api/complaints/{id}/reanalyze | Re-run Groq analysis |
| DELETE | /api/complaints/{id} | Delete |
| GET | /api/complaints/stats | Counts by status and category |

POST /api/complaints body:
{"title":"No water supply","description":"No water in Block B since morning","location":"Block B","residentName":"Ravi","residentEmail":"ravi@mail.com"}

PATCH status body: {"status":"IN_PROGRESS"}
Comment body: {"author":"Admin","message":"Plumber assigned"}
