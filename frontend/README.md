# PathFinder frontend

Standalone Angular app shell using Angular Material. The shell follows the uploaded auction example's structure: the root component owns the shared navigation and router outlet, while `app.routes.ts` maps feature pages.

## Run locally

```powershell
cd frontend
npm install
npm start
```

The app runs at `http://localhost:4200`.

## Current routes

- `/hikes` — public browse view with preview hike cards and local filtering
- `/hikes/:id` — hike details with sign-up and cancellation actions
- `/sign-in`, `/sign-out`, `/register` — authentication views
- `/profile` — hiker profile form and membership/upcoming-hikes section

Apollo is configured to send GraphQL requests to `/graphql`. These views currently use preview content and do not submit or persist data. JWT storage, request authentication, role-aware guards/navigation, and backend operations are intentionally left for integration after the authentication backend is ready.
