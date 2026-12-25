# Fieldnotes frontend

React and TypeScript interface for User Story 4 in `../backendusecase.pdf`. It lets readers search by category, optionally narrow results to a date range, see author and publication details, and open the full article.

## Local development

Requires Node.js 22.12 or newer.

```sh
npm ci
npm run dev
```

The default API base is `http://localhost:8080/api/v1.0/blogsite`. To point at a different backend, copy `.env.example` to `.env.local` and set `VITE_API_BASE_URL` to the backend base URL, including `/api/v1.0/blogsite`.

## Checks

```sh
npm test
npm run build
```

## Cloud configuration

The frontend is a static Vite build. Build it with `VITE_API_BASE_URL` set to the deployed HTTPS API base. Configure the backend’s `APP_CORS_ALLOWED_ORIGINS` with the frontend’s exact HTTPS origin. See [AWS deployment notes](deploy/AWS.md).

The current backend uses an in-memory H2 database, so its data disappears whenever the backend restarts. Choose persistent storage before treating a public deployment as production ready.
