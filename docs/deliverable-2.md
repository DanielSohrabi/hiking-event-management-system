<div align="center">

# PathFinder

## Deliverable 2: Domain Model and Use Case Realizations

**Hiking Event Management System for the Cairn Hiking Club (CAR-HMS)**

---

**Team Name:** DARRS
**Product Name:** PathFinder
**Course:** SEG 3102
**Professor:** Boqi Chen
**Deliverable Number:** 2
**Submission Date:** November 8th, 2026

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

## 1. Executive Summary

The purpose of this document is to outline the roles our team members played for Deliverable 2. Additionally, this document outlines additional assumptions made and the resulting design decisions. It also provides the domain model and use case realizations for our hiking event management system, PathFinder. The intended readers are the team members working on this project and the teaching assistants.

---

## 2. Description of Team and Roles

| Team Member  | Role        | Description                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| ------------ | ----------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Abdul        | Team Member | • Created the domain model for the Trail and Reporting subdomains.<br>• Created Level 1 and Level 2 use case realization diagrams for the Cancel Sign Up and Update Hiker use cases.<br>• Implemented the source code for the realization diagrams within the Profile and Hike subdomains.<br>• Implemented the executable contracts for the `cancel_signup`, `update_personal_information`, `update_membership_status`, and `record_leader_certification` feature files.                                                                                                                                   |
| Samarventhan | Team Member | • Created the domain model for the Notification System and Weather Forecast Retrieval subdomains.<br>• Created Level 1 and Level 2 use case realization diagrams for the Sign Up for Hike use case.<br>• Implemented code for the Notification System and Weather Forecast Retrieval subdomains, and code in other subdomains for method calls in the Sign Up for Hike use case realization diagrams.<br>• Implemented executable contracts for the Sign Up for Hike contract, including the necessary stubs required for those contracts.                                                                  |
| Daniel       | Team Member | • Created the domain model for the User Authentication subdomain.<br>• Created Level 1 and Level 2 use case realization diagrams for Browse Hikes and Register User.<br>• Implemented code for the User Authentication subdomain, and code in other subdomains for method calls in the Browse Hikes and Register User use case realization diagrams.<br>• Implemented executable contracts for the Register User contracts, including the necessary stubs required for those contracts.<br>• Worked on the first draft of the Gen AI declaration and References list.                                       |
| Rayhan       | Team Member | • Created the domain model for the Profile Management subdomain.<br>• Created Level 1 and Level 2 use case realization diagrams for the Send Hike Reminder and Close Hike use cases.<br>• Implemented code for the Profile Management subdomain, and code in other subdomains for method calls in the Send Hike Reminder and Close Hike use case realization diagrams.<br>• Implemented executable contracts for the Send Hike Reminder and Close Hike contracts, including the necessary stubs required for those contracts.<br>• Worked on the first draft of the Gen AI declaration and References list. |
| Ruqyyah      | Team Member | • Created the domain model for the Hike subdomain.<br>• Created the Level 1 and Level 2 use case realization diagrams for Create Hike and Cancel Hike.<br>• Implemented both use cases, including the Hike facade operations and domain events shown in the diagrams.<br>• Implemented code and tested the Cucumber step definitions and test stubs for all nine Create Hike and Cancel Hike scenarios.                                                                                                                                                                                                     |

---

## 3. Assumptions and Design Decisions

- The Invitation entity does not have an association with any other entity. It is only ever checked and verified against the system's repository of invitations when a hiker is registered.
- The weather service returns null data if a forecast is unobtainable.
- Once a hike is created, it keeps the trail difficulty and meeting point originally recorded at creation, even if the trail data changes later.
- When a visitor calls the Browse Hikes use case, the `userId` parameter is passed in as a null value. The behaviour past this point is the same as for a registered user, except that a skill level is not retrieved, as only signed-in users have this attribute. Instead, the skill level parameter is passed in as a null value.
- In the Register Hiker use case, the user interface requests a legal guardian name and signature if the entered date of birth determines that the user is under 18 years old. If that condition is true, the `legalGuardianName` is recorded in the DTO. If they are over 18, it is set to a null value. This is reflected in the `LiabilityWaiver` entity.
- Users and Profiles (Hiker) are separate concepts. Users are used for authentication and authorization through the storage of credentials and user roles.
- Profiles are exclusively for Hikers, as it is assumed that Administrators just need a normal account with the Administrator role to fulfill their functions.
- A hiker can only be registered/created if the waiver has been accepted. The UI will not allow a submission/registration if this has not been done. This means the waiver acceptance is implied by the hiker's existence.
- Within the trail domain model, `Trail.difficulty` and `OpenSeason.season` are enums taking on the values EASY, MODERATE, DIFFICULT, MOST DIFFICULT and YEAR, SUMMER, WINTER respectively.
- `UserAccount.role` can only take on the values: Administrator, Hiker.

---

## 4. Domain Model

### 4.1. Hike - Core (Ruqyyah)

![Hike aggregate](images/d2/domain-hike.png)

### 4.2. User Authentication - Generic (Daniel)

![UserAccount aggregate](images/d2/domain-useraccount.png)

### 4.3. Notification System - Generic (Sam)

![Notification aggregate](images/d2/domain-notification.png)

### 4.4. Report Generation System - Supporting (Abdul)

![Report aggregate](images/d2/domain-report.png)

References between aggregates: `UsageReport.trailId` → `Trail`

### 4.5. Profile Management - Supporting (Rayhan)

![Hiker aggregate](images/d2/domain-profile.png)

### 4.6. Trail Information Management - Supporting (Abdul)

![Trail aggregate](images/d2/domain-trail.png)

### 4.7. Weather Forecast Retrieval - Generic (Sam)

![Weather Forecast aggregate](images/d2/domain-weather.png)

---

## 5. Use Case Realizations

### 5.1. Create Hike

#### Level 1

![Create Hike, Level 1](images/d2/ur-create-hike-l1.png)

#### Level 2

![Create Hike, Level 2](images/d2/ur-create-hike-l2.png)

### 5.2. Cancel Hike

#### Level 1

![Cancel Hike, Level 1](images/d2/ur-cancel-hike-l1.png)

#### Level 2

![Cancel Hike, Level 2](images/d2/ur-cancel-hike-l2.png)

### 5.3. Cancel Sign-Up

#### Level 1

![Cancel Sign-Up, Level 1](images/d2/ur-cancel-signup-l1.png)

#### Level 2.1

![Cancel Sign-Up, Level 2.1](images/d2/ur-cancel-signup-l2-1.png)

#### Level 2.2

![Cancel Sign-Up, Level 2.2](images/d2/ur-cancel-signup-l2-2.png)

#### Level 2.3

![Cancel Sign-Up, Level 2.3](images/d2/ur-cancel-signup-l2-3.png)

#### Level 2.4

![Cancel Sign-Up, Level 2.4](images/d2/ur-cancel-signup-l2-4.png)

### 5.4. Close Hike

#### Level 1

![Close Hike, Level 1](images/d2/ur-close-hike-l1.png)

#### Level 2

![Close Hike, Level 2](images/d2/ur-close-hike-l2.png)

### 5.5. Send Hike Reminder

#### Level 1

![Send Hike Reminder, Level 1](images/d2/ur-send-reminder-l1.png)

#### Level 2.1

![Send Hike Reminder, Level 2.1](images/d2/ur-send-reminder-l2-1.png)

#### Level 2.2

![Send Hike Reminder, Level 2.2](images/d2/ur-send-reminder-l2-2.png)

#### Level 2.3

![Send Hike Reminder, Level 2.3](images/d2/ur-send-reminder-l2-3.png)

#### Level 2.4

![Send Hike Reminder, Level 2.4](images/d2/ur-send-reminder-l2-4.png)

#### Level 2.5

![Send Hike Reminder, Level 2.5](images/d2/ur-send-reminder-l2-5.png)

### 5.6. Browse Hikes

#### Level 1

![Browse Hikes, Level 1](images/d2/ur-browse-hikes-l1.png)

> **Note:** This use case can be initiated by a Visitor, in addition to a Registered User. In this case, `hikerId` will be passed in as a null value. If `hikerId` is null, the hiker skill level will also be passed in as null.

#### Level 2.1

![Browse Hikes, Level 2.1](images/d2/ur-browse-hikes-l2-1.png)

#### Level 2.2

![Browse Hikes, Level 2.2](images/d2/ur-browse-hikes-l2-2.png)

### 5.7. Register Hiker

#### Level 1

![Register Hiker, Level 1](images/d2/ur-register-hiker-l1.png)

#### Level 2.1

![Register Hiker, Level 2.1](images/d2/ur-register-hiker-l2-1.png)

#### Level 2.2

![Register Hiker, Level 2.2](images/d2/ur-register-hiker-l2-2.png)

#### Level 2.3

![Register Hiker, Level 2.3](images/d2/ur-register-hiker-l2-3.png)

#### Level 2.4

![Register Hiker, Level 2.4](images/d2/ur-register-hiker-l2-4.png)

### 5.8. Sign Up for Hike

#### Level 1

![Sign Up for Hike, Level 1](images/d2/ur-signup-l1.png)

#### Level 2.1

![Sign Up for Hike, Level 2.1](images/d2/ur-signup-l2-1.png)

#### Level 2.2

![Sign Up for Hike, Level 2.2](images/d2/ur-signup-l2-2.png)

#### Level 2.3

![Sign Up for Hike, Level 2.3](images/d2/ur-signup-l2-3.png)

### 5.9. Update Hiker

> **Note:** The `getUser` command of the `HikerFacade` is used throughout the first two use case realizations, and its expansion is presented at Level 2.1 of the `updateHiker` application command. The `getUserById` command of the `UserAccountFacade` is used in the last two realizations, and its implementation is present at Level 2.2 of the `updateMembershipStatus` command.

#### `updateHiker(hikerId, hikerInfo)`

##### Level 1

![updateHiker, Level 1](images/d2/ur-update-hiker-l1.png)

##### Level 2.1

![updateHiker, Level 2.1](images/d2/ur-update-hiker-l2-1.png)

##### Level 2.2

![updateHiker, Level 2.2](images/d2/ur-update-hiker-l2-2.png)

#### `updateMembershipStatus(adminId, hikerId, statusInfo)`

##### Level 1

![updateMembershipStatus, Level 1](images/d2/ur-membership-l1.png)

##### Level 2.1

![updateMembershipStatus, Level 2.1](images/d2/ur-membership-l2-1.png)

##### Level 2.2

![updateMembershipStatus, Level 2.2](images/d2/ur-membership-l2-2.png)

#### `recordLeaderCertification(adminId, hikerId, certificationInfo)`

##### Level 1

![recordLeaderCertification, Level 1](images/d2/ur-leadercert-l1.png)

##### Level 2.1

![recordLeaderCertification, Level 2.1](images/d2/ur-leadercert-l2-1.png)

---

## 6. Gen AI Declarations

The team used GitHub Copilot through the Copilot SDK in Visual Studio Code as an AI-assisted software engineering tool. The specific model version was selected and managed by the Copilot platform for each session; all sessions made use of ChatGPT 5.6 Luna.

The tool was used during implementation and verification to:

- Translate the domain model diagrams into Kotlin application entity and value object code.
- Translate the documented use case realizations into Kotlin application, domain, facade, repository, factory, and service code.
- Draft and refactor Cucumber contract step definitions and their test stubs.
- Identify and explain Kotlin compilation errors.
- Suggest targeted code changes and test commands.
- Review the resulting implementation against the use case diagrams and executable contracts.

All generated suggestions were reviewed, adapted, and executed by the team. The team retained responsibility for the requirements, design decisions, source-code changes, contract scenarios, and interpretation of test results. The tool was not used to generate empirical data, fabricate test results, or replace human review. The final implementation was validated with the repository's `./gradlew test` command.

---

## 7. References

1. SEG 3102, Fall 2026 Project. _The Cairn Hiking Event Management System (CAR-HMS): Initial requirements document_ (Document id: CAR-Req-01). University of Ottawa.
2. SEG 3102, Fall 2026 Project. _Deliverable 1: initial domain_. University of Ottawa.
3. National Capital Commission. _NCC Open Data Hub: trail information dataset_. <https://ncc-hub-ncc-ccn.hub.arcgis.com/datasets/c0b7abc0c9a74a0285807ea257ae4e00_1/about>
4. National Capital Commission. <https://ncc-ccn.gc.ca/>
5. SEG3102-Fall2026. _auction-system-tutorials_ (contracts branch). GitHub. <https://github.com/SEG3102-Fall2026/auction-system-tutorials>
6. SEG 3102, Fall 2026. _Online Auction System: Use Case Realizations_ (example). University of Ottawa.
7. SEG 3102, Fall 2026. _Domain-Driven Design: Use case realization_ (lecture notes). University of Ottawa.
8. SEG 3102, Fall 2026 Project. _Deliverable 2: Domain_. University of Ottawa.
9. llm-guidelines.org. _Declare usage_. <https://llm-guidelines.org/guidelines/declare-usage/>
