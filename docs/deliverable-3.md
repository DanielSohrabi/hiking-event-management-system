<div align="center">

# PathFinder

## Deliverable 3: Complete System and Infrastructure Implementation

**Hiking Event Management System for the Cairn Hiking Club (CAR-HMS)**

---

**Team Name:** DARRS
**Product Name:** PathFinder
**Course:** SEG 3102
**Professor:** Boqi Chen
**Deliverable Number:** 3
**Submission Date:** December 6, 2026

</div>

### Team Members

| Team Member | GitHub Username | Student Number |
|---|---|---|
| Abdul Rasool | abdulrasool05 | 300363106 |
| Samarventhan Surendran | SS-SSUMO21 | 300376981 |
| Daniel Sohrabi | DanielSohrabi | 300351607 |
| Rayhan Karim | RayhanKarim1342 | 300377828 |
| Ruqyyah Hassan | ruqyyah1 | 300383524 |

---

## 1. Executive Summary

The purpose of this document is to outline the roles our team members played for Deliverable 3 and present the complete system and infrastructure implementation for our hiking event management system, PathFinder. Additionally, this document outlines the assumptions made, any changes to the domain and application layers, design updates for the hiking map feature, and the architectural justifications for quality attributes, concurrency, and deployment. It also provides the user experience designs, a generative AI usage declaration, and a link to our demonstration video. The intended readers are the team members working on this project, the teaching assistants, and the professor.

---

## 2. Description of Team and Roles

| Team Member | Role | Description |
|---|---|---|
| Abdul | Team Member | • Configured Spring Security and JWT authentication for role-based access across the REST API.<br>• Created REST API endpoints for user sign-in and registration, issuing JWT tokens on authentication.<br>• End-to-end implementation of the Cancel Signup and Update Hiker use cases (frontend, API, backend).<br>• Implemented the Admin Users management page, as well as viewing all signed-up hikes for a user.<br>• Created UX wireframes.<br>• Aided in completing the bonus.<br>• Presented a video demonstration of the application. |
| Samarventhan | Team Member | • Implemented the Open-Meteo weather service adapter with fallback handling for unreachable forecasts.<br>• Implemented the Spring Mail email service adapter and domain event listeners for hike and sign-up notifications.<br>• Implemented the startup NCC trail data loader for Gatineau Park trail records.<br>• Set up scheduled automation and manual admin trigger endpoints for closing hikes and sending reminders.<br>• Implemented the Sign Up for Hike (with waitlist support) and Sign Out (with token revocation) use cases.<br>• Created the storyboards for the Sign Out and Sign Up for Hike use cases.<br>• Contributed to the hiking map bonus feature and testing. |
| Daniel | Team Member | • Set up the PostgreSQL database and connected it to the repository.<br>• Designed the PostgreSQL database schema.<br>• Implemented the database repositories.<br>• Implemented the frontend and backend of the Sign Up, Sign In and Browse Hikes use cases.<br>• Created the storyboard for the Sign In use case.<br>• Created UX wireframes.<br>• Presented a video demonstration of the application.<br>• Contributed to the hiking map bonus feature and testing. |
| Rayhan | Team Member | • Set up the core Angular and frontend codebase.<br>• Fully implemented the sign in, sign out, and register screens to work with the JWT implementation.<br>• Implemented full functionality for the Send Hike Reminder and Close Hike use cases.<br>• Helped work on and implement the bonus with the team.<br>• Worked on the Gen AI declaration and References list.<br>• Edited the final presentation video. |
| Ruqyyah | Team Member | • Implemented the Create Hike and Cancel Hike frontend flows, including trail selection, validation and backend integration.<br>• Added persistent email queuing and retries for hike creation and cancellation notifications.<br>• Configured Docker Compose and frontend deployment with Nginx.<br>• Created the Create Hike storyboard and deployment diagram, wrote the architecture justification, and tested the hike-management functionality. |

> **Note:** For the implementation of the Bonus, the team worked together on one device and the code was committed through the device of Samarventhan.

---

## 3. Assumptions

### Assumptions

- **Browse Hikes:** Skill levels map to a trail difficulty with the following mappings:
  - Beginner → Easy
  - Intermediate → Moderate
  - Advanced → Difficult
  - Expert → Most Difficult
- **Browse Hikes:** There is no hike-specific detail page; all the information of the hike is included on each hike's card.
- **Browse Hikes:** The default browse hikes page shows hikes in ascending date order.
- **Browse Hikes:** The meeting point for a hike in Browse Hikes is "TRAILNAME trailhead (approximate)". In "My Hikes", it shows the exact coordinates.
- **Browse Hikes:** Full hikes are shown in the browse hikes list.
- **Trail usage reporting:** The reporting period includes both the start and end dates, and hikes are selected using their scheduled start date. The number of hikes excludes cancelled hikes, which are counted separately. Participants are counted as confirmed sign-ups on non-cancelled hikes. Waitlisted and cancelled sign-ups are excluded. A hiker signed up for two matching hikes counts twice.
- **Send Hike Reminder and Close Hike:** The system uses a Spring scheduler that checks hikes and sets the status to closed for eligible hikes every 15 minutes (the backend still checks whether a registration deadline has passed before loading hikes, so closed hikes are not browsable immediately after the deadline has been reached). For the daily reminders, the reminder email is sent every day at 9 am for the hikes that start the next day. The scheduler timezone is set to Toronto, as the NCC is within the Eastern Time Zone.
- **Update Hiker:** Because each hiker is uniquely identified by email, a hiker's email address cannot be edited after registration, so authentication credentials and hiker profiles stay in sync.
- All outgoing emails are queued in an `email_outbox` table in PostgreSQL and retried every 5 seconds, so SMTP outages do not roll back sign-ups, cancellations, closures, or reminders.
- Since this is a single page application, JWTs are stored in the browser using `sessionStorage` when signing in, and expire every 24 hours. When a user signs out, the backend also records the token as invalidated in the database until it expires. This ensures a logged-out token cannot be reused.
- **Weather service:** Open-Meteo is queried for a single forecast day using the hike's meeting point coordinates, and failures or invalid responses return null so reminders still send without a weather warning.
- **Email and notifications:** The first line of email content is used as the subject (with a default fallback), and every hiker referenced by a sign-up or event is assumed to have a valid email address.
- **NCC trail data and hiking map:** Trails in `ncc-trails.json` are seeded idempotently by ID on startup, and route lines in `ncc-trail-routes.geojson` are GeoJSON LineString features keyed by `trailId` (defaulting to empty if absent).
- **Manual triggers:** Admin trigger endpoints run hike closure and reminder actions synchronously on demand and return processing counts plus any failed hike IDs.
- **Sign Up for Hike:** Hikers can sign up for open or full hikes (joining the waitlist when full) if their membership is active, the deadline has not passed, and the hike difficulty is at most one level above their skill level.

### Domain Changes

- **Notifications:** Updated `createHikeReminder` / `sendHikeReminder` to accept `Hike`, `Trail`, and `WeatherForecast` (optional/nullable) so reminder emails include the hike date, time, trail, coordinates, and weather warning.
- Added the `ViewHiker` use case to load a hiker's own profile or the admin's list of all hikers, and the `ManageHikes` use case to load an organizer's managed hikes, a hiker's signed-up hikes, and available trails. This is because these query use cases were needed to allow the REST controllers to fetch data strictly through application commands, without calling repositories or facades directly.

---

## 4. Architecture Justification

- **Authentication and authorization:** PathFinder uses Spring Security and JWT authentication to identify users and restrict access according to their roles. The backend validates tokens and enforces administrator permissions, organizer certification and hike ownership. Browsing hikes is available without signing in.
- **Confidentiality of hiker information:** Server-side access controls allow hikers to access their own profiles and administrators to perform authorized management. Passwords are stored as salted BCrypt hashes, and API responses exclude password hashes.
- **Unavailability of external services:** External services are accessed through interfaces and adapters. Weather requests use timeouts and error handling, allowing reminders to proceed without a forecast when Open-Meteo is unavailable. A local replication of NCC trail data avoids dependence on the live NCC service during normal operations. Creation and cancellation emails are stored in a persistent queue and retried when SMTP delivery fails; this retry mechanism does not cover every email operation.
- **Concurrency and deployment:** PathFinder uses an Angular single-page application that communicates with a Kotlin Spring Boot backend through a REST API, which supports responsive interface updates and independent requests from multiple users, and also centralizes business rules and authorization on the server.

Docker Compose runs four containers: Nginx serving the frontend, Spring Boot, PostgreSQL and Mailpit. Nginx forwards API requests to the backend, which accesses PostgreSQL and sends emails through Mailpit. A persistent volume retains database data, and a health check ensures the database is ready before the backend starts. The deployment diagram shows these connections and the external weather and map services.

![Deployment diagram: Docker Compose with frontend (Nginx + Angular), app (Spring Boot), PostgreSQL, Mailpit, and the external Open-Meteo API](images/d3/deployment-diagram.png)

*Figure: Deployment diagram.*

---

## 5. User Experience Design

### 5.a. Wireframes

#### 1. Browse Hikes (Visitor, Hiker, Organizer, Admin)

![Wireframe 1: Browse Hikes](images/d3/wf-1-browse-hikes.png)

#### 2. Sign In (Visitor)

![Wireframe 2: Sign In](images/d3/wf-2-sign-in.png)

#### 3. Register Hiker (Visitor)

![Wireframe 3: Register Hiker](images/d3/wf-3-register-hiker.png)

#### 4. My Hikes (Hiker, Organizer)

![Wireframe 4: My Hikes](images/d3/wf-4-my-hikes.png)

#### 5. Create Hike (Organizer)

![Wireframe 5: Create Hike](images/d3/wf-5-create-hike.png)

#### 6. Hiker Profile (Hiker/Organizer: own profile; Admin: any hiker)

![Wireframe 6: Hiker Profile](images/d3/wf-6-hiker-profile.png)

![Wireframe 6 (continued): Membership and certification, admin editable](images/d3/wf-6b-admin-membership.png)

#### 7. Admin: Users List (Administrator)

![Wireframe 7: Admin Users List](images/d3/wf-7-admin-users.png)

#### 8. Admin: Trail Usage Report (Administrator)

![Wireframe 8: Admin Trail Usage Report](images/d3/wf-8-trail-report.png)

#### Modals A, B, C

![Modals A (Sign Up / Join Waitlist), B (Cancel Sign-Up) and C (Cancel Hike)](images/d3/wf-modals.png)

### 5.b. Storyboards

#### Sign In

![Sign In storyboard](images/d3/sb-sign-in.png)

#### Sign Out

![Sign Out storyboard](images/d3/sb-sign-out.png)

#### Sign Up for Hike

![Sign Up for Hike storyboard](images/d3/sb-sign-up-for-hike.png)

#### Create Hike

![Create Hike storyboard](images/d3/sb-create-hike.png)

---

## 6. Generative AI Declaration

The team used GitHub Copilot through the Copilot SDK in Visual Studio Code as an AI-assisted software engineering tool. The specific model version was selected and managed by the Copilot platform for each session; all sessions made use of ChatGPT 5.6 Luna.

The tool was used during implementation and verification to:

- Translate design prompts into user interface wireframes and frontend code.
- Identify and explain Kotlin compilation errors.
- Suggest targeted code changes and test commands.
- Review the resulting implementation against the use case diagrams and executable contracts.
- Create test cases and test scripts (spec files) to validate and verify that the implementation of the code is healthy and correct.

All generated suggestions were reviewed, adapted, and executed by the team. The team retained responsibility for the requirements, design decisions, source-code changes, contract scenarios, and interpretation of test results. The tool was not used to generate empirical data, fabricate test results, or replace human review. The final implementation was validated with the repository's `./gradlew test` command.

---

## 7. Demonstration

Video link: <https://drive.google.com/file/d/1_hTYwf5snN8UfpPNnkSRZn18gQsmshPi/view?usp=sharing>

---

## Bonus Feature: Hiking Map

The map feature shows the trail route and hike meeting point in trail selection, hike browsing, organizer management, and signed-up hike views.

| Design change | Reason |
|---|---|
| Added optional `meetingLatitude` and `meetingLongitude` fields to `CreateHikeRequest` and `HikeCreateDto`; `CreateHikeImpl` defaults omitted coordinates to the trailhead. The `MeetingPoint` value object validates latitude and longitude ranges, and the request rejects a partial coordinate pair. | Allows organizers to select an exact meeting location while preserving the previous trailhead default and preventing invalid coordinates from being stored. |
| Added the `TrailMapService` application port and `NccGeoJsonTrailMapAdapter` infrastructure adapter, which reads and caches NCC route lines from a replaceable GeoJSON resource, with schematic fallback lines for demo trails not found in the published data. | Keeps the route-data provider outside the domain model and application use cases, so the data source can be changed without changing those layers. Some fallback geometry is approximate and no bundled line is intended for precise navigation. |
| Added route points to `TrailOption`, `HikeResultDto`, `ManagedHike`, and `SignedUpHike`, plus meeting-point coordinates to browse results. | Supplies the map UI with the route and selected meeting location wherever hikes and trails are presented. |
| Added a reusable Angular `HikeMapComponent` using Leaflet and OpenStreetMap tiles, including route, trailhead, meeting-point markers, and click/drag meeting-point selection. | Reuses the same map behavior across pages and avoids requiring a proprietary map key. OpenStreetMap tile attribution is displayed on the map. |

The GeoJSON route lines bundled for this implementation are schematic approximations around the supplied trailhead coordinates. Replace them with verified NCC or OpenStreetMap route geometry before presenting the maps as precise navigation.

---

## 8. References

1. SEG 3102, Fall 2026 Project. *The Cairn Hiking Event Management System (CAR-HMS): Initial requirements document* (Document id: CAR-Req-01). University of Ottawa.
2. SEG 3102, Fall 2026 Project. *Deliverable 1: initial domain*. University of Ottawa.
3. National Capital Commission. *NCC Open Data Hub: trail information dataset*. <https://ncc-hub-ncc-ccn.hub.arcgis.com/datasets/c0b7abc0c9a74a0285807ea257ae4e00_1/about>
4. National Capital Commission. <https://ncc-ccn.gc.ca/>
5. SEG3102-Fall2026. *auction-system-tutorials* (contracts branch). GitHub. <https://github.com/SEG3102-Fall2026/auction-system-tutorials>
6. SEG 3102, Fall 2026. *Online Auction System: Use Case Realizations* (example). University of Ottawa.
7. SEG 3102, Fall 2026. *Domain-Driven Design: Use case realization* (lecture notes). University of Ottawa.
8. SEG 3102, Fall 2026 Project. *Deliverable 2: Domain*. University of Ottawa.
9. SEG3102-Fall2026. *auction-system-spring-mvc* (master branch). GitHub. <https://github.com/SEG3102-Fall2026/auction-system-spring-mvc>
10. SEG 3102, Fall 2026. *(annotated) Infrastructure slides aggregated*. University of Ottawa.
11. SEG 3102, Fall 2026. *(annotated) Deployment view slides aggregated*. University of Ottawa.
12. SEG 3102, Fall 2026. *(annotated) Model view slides aggregated*. University of Ottawa.
13. llm-guidelines.org. *Declare usage*. <https://llm-guidelines.org/guidelines/declare-usage/>
