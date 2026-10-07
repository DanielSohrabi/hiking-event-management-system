# User Authentication Sub-Domain

- **Category**: Generic
- **Description**

  Concepts related to user account authentication and authorization. Provides support for determining the identity and role of the user.

- **Rationale**

  User authentication is a business activity that many systems perform in a similar way. Pre-established solutions already exist, and using them does not offer a competitive advantage. This domain mainly supports the use cases: Sign In, Sign Out. Additionally, it supports the following use cases through validation of the user's identity and role: Update Hiker, Sign Up for Hike, Cancel Sign-Up, Browse Hikes (partially supported, as visitors can still browse but only signed-in users see hikes matching their skill level), Create Hike, Cancel Hike, Generate Trail Usage Report.
