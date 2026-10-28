<div align="center">

# PathFinder

## Deliverable 1: Initial Domain Analysis

**Hiking Event Management System for the Cairn Hiking Club (CAR-HMS)**

---

**Team Name:** DARRS
**|**
**Product Name:** PathFinder
**|**
**Course:** SEG 3102
**|**
**Professor:** Boqi Chen
**|**
**Deliverable Number:** 1
**|**
**Submission Date:** October 11, 2026

</div>

### Team Members

| Team Member            | GitHub Username | Student Number |
| ---------------------- | --------------- | -------------- |
| Abdul Rasool           | abdulrasool05   | 300363106      |
| Samarventhan Surendran | SS-SSUMO21      | 300376981      |
| Daniel Sohrabi         | DanielSohrabi   | 300351607      |
| Rayhan Karim           | RayhanKarim1342 | 300377828      |
| Ruqyyah Hassan         | ruqyyah1        | 300383524      |

---

## 2. Executive Summary

The purpose of this document is to introduce the team members and their roles, and to present the assumptions, system context diagram, sub-domain identification and analysis, and use case analysis for our hiking management system, PathFinder. The intended readers are the team members working on this project and the teaching assistants.

---

## 3. Description of Team and Roles

| Team Member  | Role        | Description                                                                                                                                                                                                                                                                                             |
| ------------ | ----------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Abdul        | Team Member | • System context diagram<br>• Use case analysis, application commands, DTOs, and feature file contracts for the **Cancel Sign-Up** and **Update Hiker** use cases<br>• Created packages and README for the **Report Generation** and **Trail Information Management** subdomains                        |
| Samarventhan | Team Member | • Bonus: Requirements analysis<br>• Assumptions<br>• Use case analysis, application commands, and feature file contracts for the **Sign Out** and **Sign Up for Hike** use cases<br>• Created README for the **Notification System** and **Weather Forecast Retrieval** subdomains                      |
| Daniel       | Team Member | • Bonus: Requirements analysis<br>• Use case analysis and assumptions, application commands, DTOs, and feature file contracts for the **Browse Hikes**, **Register Hiker**, and **Sign In** use cases<br>• Created packages and README for the **User Authentication** subdomain                        |
| Rayhan       | Team Member | • Bonus: Requirements analysis<br>• Setting up Spring Boot with Kotlin in the repository<br>• Use case analysis, application commands, and feature file contracts for the **Close Hike** and **Send Hike Reminder** use cases<br>• Created packages and README for the **Profile Management** subdomain |
| Ruqyyah      | Team Member | • Use case analysis, application commands, DTOs, and feature file contracts for the **Create Hike**, **Cancel Hike**, and **Generate Trail Usage Report** use cases<br>• Created README and packages for the **Hiker Event Management System** subdomain                                                |

---

## 4. Assumptions

The following assumptions apply to the system use cases (including Create Hike, Cancel Hike, Register Hiker, Cancel Sign-Up, Browse Hikes, and Generate Trail Usage Report):

- NCC outages use cached trail data where sufficient for validation.
- Failed cancellation emails are retained for retry without reversing the cancellation.
- Reports use scheduled hike dates and include both boundary dates.
- Total hikes include cancelled hikes, which are also counted separately. Participants are confirmed sign-ups on non-cancelled hikes, not verified attendance; the same person on two hikes counts twice.
- Waitlisted hikers are automatically promoted to confirmed status immediately when a spot opens, without requiring an explicit confirmation response.
- When a user browses hikes with no search criteria, the matching open hikes are returned sorted by date.
- The trail information published by the NCC is stored in the system and updated periodically so that the system doesn’t query NCC every time when a use case runs. 
- The system contains the invitation codes that the club issues and they can only be used once.
- A hiker can have at most one confirmed or waitlisted sign-up for a hike
- Map hiker skill level to NCC provided difficulties. Beginner is easy, intermediate is moderate, advanced is difficult, and expert is most difficult.
- A hiker chooses their own password when registering for the system.
- Administrator accounts are set up outside the use cases.
- Steps that no user performs themselves like closing the deadline are triggered by the system with an event.
- Each change to a hike’s status causes a domain event that notes down who performed it
- Completed comes from the hike date.
- When a hike is cancelled, there is no reminder sent for that hike.


---

## 5. System Context Diagram

![System context diagram of PathFinder](images/system-context-diagram.png)

_Figure 1: System context diagram of PathFinder._

---

## 6. Sub-domains

| Sub-domain                    | Classification | Implemented by: |
| ----------------------------- | -------------- | --------------- |
| Hiker Event Management System | Core           | Ruqyyah         |
| User Authentication           | Generic        | Daniel          |
| Notification System           | Generic        | Samarventhan    |
| Report Generation System      | Supporting     | Abdul           |
| Profile Management            | Supporting     | Rayhan          |
| Trail Information Management  | Supporting     | Abdul           |
| Weather Forecast Retrieval    | Generic        | Samarventhan    |

### 6.1. Hiker Event Management System (Ruqyyah)

**Classification:** Core

**Rationale:** An event management system offering event matching for members based on their skill level and schedule. This feature is the system's key differentiator compared to pre-existing solutions and provides a competitive advantage, hence making it a core subdomain.

### 6.2. User Authentication (Daniel)

**Classification:** Generic

**Rationale:** User authentication is a standardized procedure for all systems that are user-based. The system will make use of a pre-existing, widely used solution. It is high complexity and low volatility, and is usually outsourced.

### 6.3. Notification System (Samarventhan)

**Classification:** Generic

**Rationale:** Setting up a notification system for the user is a standardized procedure for all systems. The system will make use of a pre-existing, widely used solution. It is high complexity and low volatility, and is usually outsourced.

### 6.4. Report Generation System (Abdul)

**Classification:** Supporting

**Rationale:** The report generation system is a low-complexity task that is unique to the system; however, pre-existing solutions are not tailored to the hiking management system's need for the report. A system needs to be developed in-house.

### 6.5. Profile Management (Rayhan)

**Classification:** Supporting

**Rationale:** Profile Management is a supporting subdomain responsible for managing all user identities, personal details, membership statuses, and skill/leadership qualifications throughout a user's lifecycle in the club.

### 6.6. Trail Information Management (Abdul)

**Classification:** Supporting

**Rationale:** The club organizes events based on paths managed by the NCC. Since the information on the trails and their relevant data is reliant on the NCC, this subdomain is a supporting subdomain, as it would have to be developed in-house with custom data.

### 6.7. Weather Forecast Retrieval (Samarventhan)

**Classification:** Generic

**Rationale:** Weather forecast retrieval requires complex scientific equipment, so it has high complexity and low volatility. Therefore it is better to outsource a pre-existing solution and consider this a generic subdomain.

---

## 7. Use Case Analysis

### 7.1. Browse Hikes (Daniel)

| Use Case          | Browse Hikes                                                                                                                                                                                                                                                                                                  |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Primary Actor** | Registered User or Visitor                                                                                                                                                                                                                                                                                    |
| **Precondition**  | N/A                                                                                                                                                                                                                                                                                                           |
| **Steps**         | 1. The user chooses to browse hikes by searching by hike trail name, date, and difficulty, or chooses to list all open hikes sorted by date.<br>2. The system retrieves and displays the open hikes that match the user's search, showing hike information, the organizer, and the number of remaining spots. |
| **Extension**     | 2a. The user is signed in: the system retrieves and displays the open hikes that match the user's search, showing hike information, the organizer, and the number of remaining spots, for hikes matching their skill level.                                                                                   |
| **Postcondition** | A list of open hikes matching the search of the user is shown.                                                                                                                                                                                                                                                |

### 7.2. Create Hike (Ruqyyah)

| Use Case          | Create Hike                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Primary Actor** | Hiking Organizer                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| **Precondition**  | The user is signed in and approved as a hiking organizer.                                                                                                                                                                                                                                                                                                                                                                                         |
| **Steps**         | 1. The organizer selects an NCC trail and enters the hike's title, description, start date/time, duration, registration deadline, and capacity.<br>2. The system checks that hiking is permitted, the date is within the trail's season, the deadline is no more than two weeks before the hike, and the organizer's certification and level qualify them.<br>3. The system assigns a unique ID, records the creator, and saves the hike as open. |
| **Extensions**    | 1a. If the NCC is unavailable, cached trail data is used where sufficient for validation; otherwise creation is deferred.<br>2a. Invalid or incomplete information: the system explains the error and does not create the hike.                                                                                                                                                                                                           |
| **Postcondition** | The hike is open for sign-ups. Its difficulty and meeting point come from the NCC trail.                                                                                                                                                                                                                                                                                                                                                          |

### 7.3. Register Hiker (Daniel)

| Use Case          | Register Hiker                                                                                                                                                                                                                                                                                     |
| ----------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Primary Actor** | Visitor                                                                                                                                                                                                                                                                                            |
| **Precondition**  | The visitor is not registered and is not signed in.                                                                                                                                                                                                                                                |
| **Steps**         | 1. The hiker enters an invitation code received from club administrators and their personal information, and accepts a liability waiver.<br>2. The system verifies the invitation code, processes the registration, adds the new hiker with an active membership into the club, and signs them in. |
| **Extension**     | 1a. The hiker is under 18: the hiker enters their personal information and the system requests a legal guardian to enter their name and sign a waiver.<br>2a. The system verifies that the invitation code is incorrect and prompts the user to enter a valid invitation code.                     |
| **Postcondition** | The hiker has an active membership, is signed in, and has the ability to sign up for hikes.                                                                                                                                                                                                        |

### 7.4. Sign In (Daniel)

| Use Case          | Sign In                                                                                                                                     |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------- |
| **Primary Actor** | Registered User                                                                                                                             |
| **Precondition**  | The user is not currently signed in to the system.                                                                                          |
| **Steps**         | 1. The user enters their email and password into the system and selects sign in.<br>2. The system authenticates the user and signs them in. |
| **Extension**     | 2a. The system verifies that the credentials are incorrect and prompts the user to enter valid credentials.                                 |
| **Postcondition** | The user is signed in and is allowed to use the functionality of the system in accordance with their role.                                  |

### 7.5. Sign Out (Samarventhan)

| Use Case          | Sign Out                                                                |
| ----------------- | ----------------------------------------------------------------------- |
| **Primary Actor** | Registered User                                                         |
| **Precondition**  | The user is currently signed in to the system.                          |
| **Steps**         | 1. The user requests to log out.<br>2. The system processes the logout. |
| **Extension**     | N/A                                                                     |
| **Postcondition** | The user is logged out of the system.                                   |

### 7.6. Sign Up for Hike (Samarventhan)

| Use Case          | Sign Up for Hike                                                                                                                                                               |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Primary Actor** | Hiker                                                                                                                                                                          |
| **Precondition**  | The user is a signed-in hiker with an active membership. The selected hike is open, and its difficulty is no more than one level above the hiker's skill level.                |
| **Steps**         | 1. The hiker selects an eligible open hike and confirms the sign-up.<br>2. The system processes the registration and emails the hiker their confirmation or waitlist position. |
| **Extension**     | 2a. If this registration takes the final available spot, the hike status changes to full.                                                                                      |
| **Postcondition** | A sign-up record is created and associated with the hiker. The sign-up status is set to confirmed if a spot was available, or waitlisted if the hike was full.                 |

### 7.7. Cancel Sign-Up (Abdul)

| Use Case          | Cancel Sign-Up                                                                                                                                                                                                                                                                       |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Primary Actor** | Hiker                                                                                                                                                                                                                                                                                |
| **Precondition**  | Hiker is signed up for the hike. The hike is open or full.                                                                                                                                                                                                                           |
| **Steps**         | 1. The hiker selects a confirmed or waitlisted sign-up.<br>2. The system asks for cancel confirmation.<br>3. The hiker confirms the cancellation.<br>4. The system removes the hiker from the hike.<br>5. The system signs up the first waitlisted hiker and notifies them by email. |
| **Extension**     | 5a. There is no waitlisted hiker: the hike is marked as open.                                                                                                                                                                                                                        |
| **Postcondition** | The hiker's sign-up is cancelled, and a waitlisted hiker fills the available spot.                                                                                                                                                                                                   |

### 7.8. Cancel Hike (Ruqyyah)

| Use Case          | Cancel Hike                                                                                                                                                                                                                                |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Primary Actor** | Hike organizer or an Administrator                                                                                                                                                                                                         |
| **Precondition**  | The user is signed in and authorized to cancel the hike. The hike has not started and is not already cancelled; it may be open, full, or closed.                                                                                           |
| **Steps**         | 1. The user selects the hike, gives a reason, and confirms cancellation.<br>2. The system cancels the hike and all confirmed or waitlisted sign-ups and records who cancelled it.<br>3. The system emails affected hikers with the reason. |
| **Extensions**    | 2a. The system rejects unauthorized requests or cancellation after the hike starts.<br>3a. If email delivery fails, the cancellation remains effective and notifications are retried.                        |
| **Postcondition** | The hike and its sign-ups are cancelled, and affected hikers are notified. The cancelling user and reason are recorded.                                                                                                                    |

### 7.9. Update Hiker (Abdul)

| Use Case          | Update Hiker                                                                                                                                                                                                                                                                              |
| ----------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Primary Actor** | Hiker or Administrator                                                                                                                                                                                                                                                                    |
| **Precondition**  | The user is signed in.                                                                                                                                                                                                                                                                    |
| **Steps**         | 1. The user selects to update hiker information.<br>2. The system presents a form with current hiker information.<br>3. The user modifies the desired form fields and submits.<br>4. The system updates the hiker's information.                                                          |
| **Extensions**    | 3a. The administrator updates the membership status and submits. The system updates the hiker's membership status.<br>3b. The administrator enters a certificate number, issue and expiry dates, and an organizer level, and submits. The system updates the hiker to a hiking organizer. |
| **Postcondition** | The hiker's information has been updated.                                                                                                                                                                                                                                                 |

### 7.10. Close Hike (Rayhan)

| Use Case          | Close Hike                                                                                                                                                                                |
| ----------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Primary Actor** | Hiker                                                                                                                                                                                     |
| **Precondition**  | A scheduled hike exists, and its registration deadline has been reached.                                                                                                                  |
| **Steps**         | 1. The system identifies a hike that is expired.<br>2. The system sets the hike status to "closed".                                                                                       |
| **Extension**     | N/A                                                                                                                                                                                       |
| **Postcondition** | The hike is displayed as "closed" within the system. Hikers are unable to sign up for this hike. Hikers who are signed up for this hike are unable to cancel their sign-up for this hike. |

### 7.11. Send Hike Reminder (Rayhan)

| Use Case          | Send Hike Reminder                                                                                                                                                                                                |
| ----------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Primary Actor** | Hiker                                                                                                                                                                                                             |
| **Precondition**  | A scheduled hike exists and the current time is within the day before a scheduled hike is set to take place. At least one hiker is signed up for the scheduled hike.                                              |
| **Steps**         | 1. The system obtains the weather forecast for the hike's day.<br>2. The system sends an email to every hiker who is signed up for the hike that includes the hike's date, start time, trail, and starting point. |
| **Extensions**    | 2a. If rain or snow is found in the weather forecast, the email includes a warning.<br>2b. If the forecast cannot be obtained, all hikers still receive the email.                                                |
| **Postcondition** | All hikers who have a confirmed sign-up for the hike receive an email.                                                                                                                                            |

### 7.12. Generate Trail Usage Report (Ruqyyah)

| Use Case          | Generate Trail Usage Report                                                                                                                                                                                                                  |
| ----------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Primary Actor** | Administrator                                                                                                                                                                                                                                |
| **Precondition**  | The user is signed in as an administrator.                                                                                                                                                                                                   |
| **Steps**         | 1. The administrator selects a trail and enters a start and end date.<br>2. The system validates the request and retrieves matching hikes.<br>3. The system displays the number of hikes, participants, and cancelled hikes for that period. |
| **Extensions**    | 2a. Invalid trail or dates: the system requests corrections. No matching hikes: the report shows zero totals.<br>3a. If records cannot be retrieved, the system displays an error instead of an incomplete report.                                |
| **Postcondition** | The requested trail usage report is displayed. No existing records are changed.                                                                                                                                                              |

---

## 8. References

1. SEG 3102, Fall 2026 Project. _The Cairn Hiking Event Management System (CAR-HMS): Initial requirements document_ (Document id: CAR-Req-01). University of Ottawa.
2. SEG 3102, Fall 2026 Project. _Deliverable 1: initial domain_. University of Ottawa.
3. National Capital Commission. _NCC Open Data Hub: trail information dataset_. <https://ncc-hub-ncc-ccn.hub.arcgis.com/datasets/c0b7abc0c9a74a0285807ea257ae4e00_1/about>
4. National Capital Commission. <https://ncc-ccn.gc.ca/>
5. SEG3102-Fall2026. _auction-system-tutorials_ (contracts branch). GitHub. <https://github.com/SEG3102-Fall2026/auction-system-tutorials>

---

## 9. Bonus: Requirements Analysis

### 9.1. NCC Data Availability and System Uptime Requirements

- **Quote:** "The trail information must be obtained from the NCC's published data" and "The unavailability of the external service(s) shall not prevent the system from functioning properly."
- **Design/Contract Change:** There is an inconsistency between simply querying the external NCC database for hike creation and ensuring the system functions properly during external outages. This gap leads to the structural design decision to cache NCC trail data locally. It changes the **Create Hike** contract to use locally cached data for validation, to fulfill the uptime requirement.
- **Future Meeting Resolution:** Ask the club how often the local trail cache should be synchronized with the NCC hub (e.g., nightly, weekly) and what should be done if a hike is created on a trail that the NCC suddenly closes before the sync occurs.

### 9.2. Handling Email Delivery Failures

- **Quote:** "The system sets the hike status to cancelled, sets every confirmed and waitlisted sign-ups to cancelled, and notifies those hikers by email with the reason."
- **Design/Contract Change:** The requirement treats email notification as a direct step in the cancellation process, but does not address what happens if the external email server is down. It changes the **Cancel Hike** contract to have a postcondition ensuring the cancellation state is still reflected in the system and that the emails are retried.
- **Future Meeting Resolution:** Clarify with the club whether administrators need a visible alert or dashboard notification if emails still fail to send after a certain number of retries, and discuss how many times, and how often, an email should be re-sent.

### 9.3. Ambiguity in Trail Usage Statistics

- **Quote:** "The report presents statistics on the hikes on that trail in the indicated period (number of hikes, number of participants, number of cancelled hikes)."
- **Design/Contract Change:** The exact definitions for these statistics are ambiguous. It is unclear whether "number of hikes" includes the cancelled ones, and whether "participants" includes waitlisted users or just confirmed users. It changes the **Generate Trail Usage Report** contract to explicitly count only confirmed sign-ups as "participants" and to separate cancelled hikes from completed ones.
- **Future Meeting Resolution:** Ask the club administrators for more specific inclusion criteria. Specifically, confirm whether a single user attending two different hikes counts as two "participants" in the report's metrics, and whether "number of hikes" should display a combined total or distinct active vs. cancelled metrics.

### 9.4. Waitlist Promotion Automation

- **Quote:** "If a confirmed spot opens on a full hike, the first waitlisted hiker is signed up automatically and notified by email."
- **Design/Contract Change:** When automatic enrollment occurs, it is assumed that the first hiker on the waitlist is still looking to take part in the hike. Hikers may no longer be available or want to attend, or may miss the email regarding the update, which results in no-shows for reserved spots. This changes the **Cancel Sign-Up** contract so that the first waitlisted hiker's status is changed to "confirmed" automatically, without their confirmation.
- **Future Meeting Resolution:** Ask the club administrators whether waitlisted hikers should instead be sent an invitation email rather than being automatically confirmed for the hike. The email would include a limited time window for the hiker to accept the invitation. If the hiker does not respond within the time window, the system notifies them that the invitation has expired and sends an invitation to the next person on the waitlist.
