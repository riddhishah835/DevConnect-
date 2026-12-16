# DevConnect API (Group A)

## Setup
1. Needs Java 17 or higher and PostgreSQL on port 5432.
2. Run each statement separately:
   CREATE USER devconnect_a WITH PASSWORD 'your_password';
   CREATE DATABASE devconnecta OWNER devconnect_a;
3. Set the environment variable DB_PASSWORD in the run configuration.
4. Run DevConnectApplication.
5. Add skills (in the devconnecta database):
   INSERT INTO skills (name, category) VALUES ('Java','Backend'), ('Spring','Backend'), ('React','Frontend');

## Endpoints (base: http://localhost:8080/api/v1)
| Method | Developers | Projects |
|---|---|---|
| POST (create) | /developers | /projects |
| GET (list) | /developers | /projects |
| GET (by ID) | /developers/{id} | /projects/{id} |
| PUT | /developers/{id} | /projects/{id} |
| PATCH | /developers/{id} | /projects/{id} |
| GET (search) | /developers/search?skill= | /projects/search?skill= |

Projects by developer (owned or member): GET /projects/developers/{id}

## Fields
- Developer request (POST, PUT): name, email, phoneNumber (e.g. +919876543210), bio, githubUrl, linkedInUrl, yearsOfExperience, skillIds
- Developer response: id, name, email, bio, yearsOfExperience, githubUrl, linkedinUrl, skills, activeProjectCount (projects owned), createdAt, updatedAt
- Project request (POST, PUT): title, description, ownerId, githubUrl, skillIds
- Project response: id, title, description, ownerId, ownerName, githubUrl, skills, createdAt

PATCH accepts the same fields. Omitted or null fields stay unchanged.
PUT replaces all editable fields.

## Checks performed (Postman)
Create, list, get by ID, PUT, PATCH, matching and non-matching skill search,
projects by developer, unknown ID (404), duplicates (409), data kept after restart.

## Known limitations
- No endpoint to create skills or project members.
- Project requests and PATCH requests are not validated, so missing required
  project fields can return a 500 error.