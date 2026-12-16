# PathFinder: Hiking Event Management System

## Project overview

The project is the development of a web-based application for the Cairn Hiking Club to manage hiking events, match members to hikes suited to their skill levels, and share event information with both club members and the general public.

This repository holds the group's work on the Cairn Hiking Event Management System (CAR-HMS).

For more information about the CAR-HMS, please consult the initial requirements document (CAR-Req-01).

## Backend integrations and scheduled triggers

The backend uses Open-Meteo for weather forecasts. Configure `OPEN_METEO_URL` to override the endpoint. Calls have short timeouts and forecast failures are treated as unavailable weather so reminders can still be sent.

Email is sent through Spring Mail. The default SMTP settings target a local Mailpit instance; start one with:

```sh
docker run --rm -p 1025:1025 -p 8025:8025 axllent/mailpit
```

Mailpit's inbox is available at `http://localhost:8025`. Override the SMTP host and port with `MAIL_HOST` and `MAIL_PORT`; credentials and sender address can be set with `MAIL_USERNAME`, `MAIL_PASSWORD`, and `MAIL_FROM`.

Hike-closure and reminder notifications are queued before SMTP delivery and retried every five seconds when delivery fails.

Startup loads missing trails from `src/main/resources/data/ncc-trails.json` through `TrailRepository`. Set `NCC_TRAILS_RESOURCE` to use another Spring resource location. Additional trail names and difficulty ratings follow the [NCC's Gatineau Park hiking page](https://ncc-ccn.gc.ca/places/hiking-and-walking-gatineau-park); trailhead coordinates in the bundled list are approximate reference points, not an official NCC geospatial export.

Run the PostgreSQL, Mailpit, and backend stack with Docker Compose:

```sh
docker compose up --build
```

In the Compose network, the backend connects to Mailpit using `MAIL_HOST=mailpit` and `MAIL_PORT=1025`. PostgreSQL and Mailpit's inbox are published at `localhost:5432` and `http://localhost:8025`. Stop the services with `docker compose down`; the PostgreSQL named volume is retained.

Hikes past their registration deadline are closed every 15 minutes. Hikes starting the next day receive reminders at 9:00 AM America/Toronto. Adjust these schedules with `CLOSE_HIKES_CRON`, `HIKE_REMINDERS_CRON`, and `SCHEDULER_TIME_ZONE`.

Administrators can trigger a manual run without waiting for the scheduled window:

```text
POST /api/admin/triggers/close-hikes
POST /api/admin/triggers/send-reminders
POST /api/admin/triggers/close-hikes/{hikeId}
POST /api/admin/triggers/send-reminders/{hikeId}
```

All endpoints require an administrator JWT. Manual close closes future open/full hikes regardless of their registration deadline; manual reminders are sent to confirmed participants of future, non-cancelled hikes. The `{hikeId}` endpoints target only the specified hike. Scheduled reminders also include hikes whose registration has already closed.

## Team members

| Name         | GitHub username |
| ------------ | --------------- |
| Rayhan       | RayhanKarim1342 |
| Daniel       | DanielSohrabi   |
| Samarventhan | SS-SSUMO21      |
| Abdul        | abdulrasool05   |
| Ruqyyah      | ruqyyah1        |

## Frontend

The Docker Compose command above also builds and starts the Angular frontend. Open http://localhost:4200 to use the application.

## Sign out and sign up for a hike

The hike browser reads live data from `GET /api/hikes` and `GET /api/hikes/{hikeId}`. A signed-in hiker can confirm a spot or join a full hike's waitlist using `POST /api/hikes/{hikeId}/signups` with their bearer JWT. The response includes the sign-up status, updated hike status, and waitlist position when applicable. The API checks active membership, skill eligibility, hike status, and the registration deadline; signup notifications are sent through the existing event listener.

Sign out uses authenticated `POST /api/auth/logout`. The server revokes the submitted JWT until its expiry, and the frontend clears the local session only after the logout request succeeds. Reusing a revoked token returns `401 Unauthorized`.

### Local demo hikes

The startup SQL seed adds four reusable demo hikes with capacities of 1, 2, 3, and 4. “Demo Waitlist Hike” starts full with one confirmed signup and one waitlisted signup; the other three start open. The seed is idempotent and runs whenever the backend starts.

The development demo accounts can sign in at `http://localhost:4200` with password `DemoPass123!`:

| Email | Seeded status |
| --- | --- |
| `demo.confirmed@example.test` | Confirmed on Demo Waitlist Hike |
| `demo.waitlisted@example.test` | Waitlisted at position 1 on Demo Waitlist Hike |
| `demo.organizer@example.test` | Active hiker with valid EXPERT organizer certification |
| `demo.admin@example.test` | Administrator; can access the admin System Actions panel |

The organizer account can create hikes through the organizer UI. Use another hiker account (register with invitation code `DEV-HIKER-INVITE`) to test creating a new sign-up. SQL-seeded signups are initial fixtures and do not send emails; signups submitted through the application trigger the email flow.

These are development-only credentials. The startup SQL seed is loaded automatically, so do not deploy the demo password or seeded admin account to a public environment.

### Hiking map bonus

Trail maps appear while creating, browsing, managing, and viewing sign-ups for hikes. Organizers can click the map, drag the meeting marker, or edit the latitude/longitude fields before creating a hike. Bundled route lines use the NCC's published trail geometry where available and schematic fallback lines for remaining demo trails; they are not intended for precise navigation. OpenStreetMap tiles require an internet connection and include map attribution.
