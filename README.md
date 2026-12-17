# DevConnect API (Lab 01)

Group: A (starter configuration uses the `devconnecta` database and `devconnect_a` user).

## Setup

Requires Java 17+, Maven, and PostgreSQL. Create a local PostgreSQL database and user, then configure the connection without committing credentials:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/devconnecta
export DB_USERNAME=devconnect_a
export DB_PASSWORD=your_local_password
mvn spring-boot:run
```

`DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` are optional environment variables. The URL and username default to the course starter values; the password has no default. Hibernate uses `ddl-auto=update` for local development.

Skill references use existing rows in the `skills` table. Send their numeric IDs in create/update request bodies; this project does not expose skill management endpoints.

## DTO contracts

Developer create and PUT request fields: `name`, `email`, `phoneNumber`, `bio`, optional `githubUrl`, optional `linkedInUrl`, optional `yearsOfExperience`, and optional `skillIds` (array of existing skill IDs). `name`, `email`, `phoneNumber`, and `bio` are required. PUT replaces all editable values; omitted optional values are cleared and omitted `skillIds` clears skills.

Project create and PUT request fields: `projectTitle`, `description`, `ownerId` (existing developer ID), optional `githubUrl`, and optional `techStackIds` (existing skill IDs). Title, description, and owner are required. PUT replaces all editable values; omitted optional values and tech stack are cleared.

PATCH accepts a JSON object with any editable fields from the corresponding request. Omitted fields remain unchanged. An explicit `null` clears nullable fields (`githubUrl`, `linkedInUrl`, `yearsOfExperience`, and skill ID collections). Null or blank required text fields and a null owner ID return `400 Bad Request`. IDs and creation/update timestamps are server controlled.

Developer responses contain `id`, profile fields, `skills` as skill names, `activeProjectCount`, and creation/update timestamps. Project responses contain `id`, title, description, GitHub URL, `ownerId`, `techStack` as skill names, and creation timestamp. Neither response nests persistence entities. Projects by developer includes projects the developer owns or has joined as a member.

## Endpoints

| Method | Path | Behavior |
|---|---|---|
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Get developer; 404 if missing |
| GET | `/api/v1/developers/search?skill=Java` | Case-insensitive skill search |
| POST | `/api/v1/developers` | Create developer; 201, duplicate email/phone 409 |
| PUT | `/api/v1/developers/{id}` | Replace editable profile fields |
| PATCH | `/api/v1/developers/{id}` | Update supplied profile fields |
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{id}` | Get project; 404 if missing |
| GET | `/api/v1/projects/search?skill=Java` | Case-insensitive tech stack search |
| GET | `/api/v1/projects/developers/{id}` | Projects owned or joined by developer |
| POST | `/api/v1/projects` | Create project; 201 |
| PUT | `/api/v1/projects/{id}` | Replace editable project fields |
| PATCH | `/api/v1/projects/{id}` | Update supplied project fields |

Collection endpoints return `200 OK` with an empty array when there are no results. Missing resources return `404`; duplicate developer email or phone returns `409`; invalid PATCH values return `400`.

## Request and verification checklist

Use Postman or another HTTP client. First create a developer and use its returned ID as a project `ownerId`. Use skill IDs already present in the database.

Automated verification performed: `mvn test` passes the Spring context test and MockMvc API flow test using an isolated H2 database. The API test covers create, list, retrieve, PUT, PATCH preservation and null behavior, matching and nonmatching skill searches, duplicate developer conflict, missing IDs, and project lookup by both owner and member. PostgreSQL persistence across an application restart remains a manual check. This checklist is the included equivalent request checklist; no Postman collection is included.

- [ ] Create a developer; retrieve it by ID; list developers.
- [ ] PUT a developer and confirm all editable fields reflect the replacement.
- [ ] PATCH only `bio`; confirm other values remain unchanged. PATCH `githubUrl` to `null` and confirm it clears.
- [ ] Search developers with a matching skill and a nonmatching skill.
- [ ] Repeat create with an existing email or phone and confirm `409`; request an unknown developer ID and confirm `404`.
- [ ] Create a project; retrieve it by ID; list projects.
- [ ] PUT a project and PATCH only its description; confirm untouched fields remain unchanged.
- [ ] Search projects with matching and nonmatching skills; request projects by the owner ID and by a member ID.
- [ ] Request an unknown project and developer ID and confirm `404`.
- [ ] Restart the application and confirm created/updated data persists. Inspect JSON for DTO fields only and no nested entity graph.
