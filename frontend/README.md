# PathFinder frontend

Standalone Angular app shell using Angular Material. The shell follows the uploaded auction example's structure: the root component owns the shared navigation and router outlet, while `app.routes.ts` maps feature pages.

## Run locally

```powershell
cd frontend
npm install
npm start
```

The app runs at `http://localhost:4200`. The Angular development server proxies `/api` requests to `http://localhost:8080`; start the Spring backend on its default port before using authentication.

## Current routes

- `/hikes` — public browse view with preview hike cards and local filtering
- `/hikes/:id` — hike details with sign-up and cancellation actions
- `/sign-in`, `/sign-out`, `/register` — authentication views
- `/profile` — hiker profile form and membership/upcoming-hikes section

Authentication uses the REST endpoints `/api/auth/login`, `/api/auth/register`, and `/api/auth/me`. Login and registration responses are stored in `sessionStorage` for the current browser tab, and the HTTP interceptor adds their JWT as a Bearer token to `/api` requests. The profile route requires an authenticated hiker. Hike/profile operations that do not yet have connected endpoints remain preview content.

Administrators can use the System Actions panel on `/my-hikes` to manually close all eligible future open/full hikes or send reminders to confirmed participants of upcoming non-cancelled hikes. Each hike card also has individual close and reminder actions. Actions require confirmation and report their results; reminder runs may send duplicate emails.

For local registration testing, the backend seeds the invitation code `DEV-HIKER-INVITE` from `src/main/resources/data.sql` when it starts. Register through the app to create a test hiker; the seed does not create a test account.
