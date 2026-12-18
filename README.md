<div align="center">

# OmnomGPT

**A personal, Norwegian-first nutrition tracker.**
A mobile web app first, with tools for AI assistants to follow.

[![Build](https://github.com/uyqn/omnom-gpt/actions/workflows/build.yml/badge.svg)](https://github.com/uyqn/omnom-gpt/actions/workflows/build.yml)
[![Deploy](https://github.com/uyqn/omnom-gpt/actions/workflows/deploy.yml/badge.svg)](https://github.com/uyqn/omnom-gpt/actions/workflows/deploy.yml)
[![Coverage](https://codecov.io/gh/uyqn/omnom-gpt/graph/badge.svg)](https://codecov.io/gh/uyqn/omnom-gpt)
![Status](https://img.shields.io/badge/status-in%20development-blue)
![Commits](https://img.shields.io/badge/commits-conventional-fe5196?logo=conventionalcommits&logoColor=white)

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=white)
![Quarkus](https://img.shields.io/badge/Quarkus-4695EB?logo=quarkus&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?logo=react&logoColor=61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?logo=typescript&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-646CFF?logo=vite&logoColor=white)

</div>

## What it is

OmnomGPT makes everyday food logging effortless without giving up transparency, control or accuracy. A meal you discussed with an AI assistant should not have to be typed in again in a calorie tracker.

It is a hobby and learning project. The first users are the owner and partner, and the first goal is concrete: replace Cal AI for daily logging.

## What it will do

| Feature | Description |
|---|---|
| **Manual diary** | Add, edit and delete meals, with day totals against your targets. |
| **Photo and text logging** | An AI drafts the estimate; you correct it and save. |
| **Barcode scanning** | Scan packaged groceries, with manual entry as fallback. |
| **Norwegian food search** | Generic foods from Matvaretabellen, logged by weight. |
| **Goals and weight** | Calorie and macro targets, remaining budget and weight trend. |
| **AI assistant tools** | Later: cook with an assistant, then "save this as a recipe and log one portion". |

## Roadmap

The first MVP is built as six slices. Each one is usable on a phone before the next begins.

| # | Slice | Status |
|---|---|---|
| 1 | Walking skeleton: backend, database, login, empty day page | In progress |
| 2 | Manual diary | Planned |
| 3 | Photo and text estimate | Planned |
| 4 | Barcode | Planned |
| 5 | Food search | Planned |
| 6 | Weight log and calculated goals | Planned |

**Exit test:** after switching from Cal AI, the owner logs only in OmnomGPT for 14 consecutive days.

Tools for AI assistants over MCP, and recipes, come after the switch. Progress is tracked on the [project board](https://github.com/users/uyqn/projects/5).

## Repository layout

The repository is a monorepo. The two applications arrive with slice 1:

```
omnom-gpt/
├── server/    Quarkus backend
├── client/    React frontend
├── docs/      Product overview and decision records
└── .github/   Workflows, templates and contributor guide
```

## Nutrition rules

These hold everywhere in the application:

- **Unknown is not zero.** A nutrient without a value is unknown, never `0`.
- **Entries keep their own values.** Every diary entry stores a snapshot of its nutrition and where the values came from.
- **History is stable.** Updating a food or recipe never changes an earlier day.
- **The backend does the arithmetic.** Assistants identify foods and amounts; totals are calculated from stored values.

## Run locally

The backend lives in `server/` and the frontend in `client/`. Run each in its own terminal.

### Backend

**Prerequisites**

- JDK 25. [Eclipse Temurin](https://adoptium.net/) is what the pipeline uses.
- Docker, or a compatible runtime such as Colima or Podman, running. Quarkus starts a throwaway PostgreSQL container for development and for tests, so no database needs to be installed or configured.

**Commands**

Run these from the `server/` folder.

| Command | What it does |
|---|---|
| `./gradlew quarkusDev` | Starts the backend in dev mode on `http://localhost:8080`, with live reload and its own PostgreSQL. |
| `./gradlew build` | Compiles, runs the tests and checks formatting. This is what the pipeline runs. |
| `./gradlew test` | Runs only the tests. |
| `./gradlew spotlessApply` | Fixes formatting. |

To check that the backend is up and can reach its database, open `http://localhost:8080/q/health/ready`. It answers `UP` with a database check, or `DOWN` with HTTP 503 when the database is unreachable.

### Frontend

**Prerequisites**

- Node.js, a current release.
- pnpm, any recent version. It switches itself to the version pinned in `packageManager` in `client/package.json`.

**Commands**

Run these from the `client/` folder. Run `pnpm install` once first, and again when dependencies change.

| Command | What it does |
|---|---|
| `pnpm dev` | Starts the frontend on `http://localhost:5173`, with live reload. |
| `pnpm build` | Type-checks and builds the production bundle into `dist/`. |
| `pnpm lint` | Runs ESLint. |
| `pnpm format` | Fixes formatting with Prettier. |

## Deployment

The app runs at <https://omnom-14581334682.europe-west1.run.app>. One container serves both the API and the frontend. It runs on [Cloud Run](https://cloud.google.com/run) in `europe-west1` (Belgium), and its database is a [Neon](https://neon.com) PostgreSQL in Frankfurt. [ADR-0001](docs/adr/0001-hosting.md) explains the choice.

### How a change goes live

1. A pull request is merged into `main`.
2. The **Build** workflow runs the tests.
3. If Build passes, the **Deploy** workflow (`.github/workflows/deploy.yml`) does the rest:
   1. It builds the `Dockerfile` at the commit Build tested.
   2. It pushes the image to Artifact Registry, tagged with that commit.
   3. It deploys the image as a new revision of the Cloud Run service `omnom`.
4. Cloud Run checks `/q/health/ready` on the new revision and moves traffic to it only when the check reports `UP`. A broken revision, for example one with a wrong database password, never goes live. The previous revision keeps serving. Database migrations run when the app starts, before that check, so a failed migration also stops the new revision from going live; PostgreSQL rolls the failed migration back, and the old revision keeps serving on the unchanged database.

GitHub Actions signs in to Google Cloud through Workload Identity Federation, so no Google Cloud key is stored in GitHub. Only workflow runs from `uyqn/omnom-gpt` on `main` are trusted. They act as the `github-deployer` service account, which can deploy revisions but cannot change who may open the app.

### Configuration

| Setting | Where it lives |
|---|---|
| `QUARKUS_DATASOURCE_JDBC_URL`, `QUARKUS_DATASOURCE_USERNAME` | Plain environment variables, set by the deploy command |
| `QUARKUS_DATASOURCE_PASSWORD` | Secret Manager secret `omnom-db-password`, read when an instance starts |
| `QUARKUS_OIDC_AUTH_SERVER_URL` | Plain environment variable, set by the deploy command: the Auth0 issuer `https://omnom-gpt.eu.auth0.com/` |
| `INVITED_USERS` | GitHub Actions repository variable, passed on by the deploy command: a comma-separated list of the Auth0 user ids (`auth0\|…`) that may use the app |
| `VITE_OIDC_AUTHORITY`, `VITE_OIDC_CLIENT_ID`, `VITE_OIDC_AUDIENCE` | `client/.env.production`, built into the frontend bundle. None of them are secret. |

To change the database password:

1. Add the new value as a new version of the secret: `gcloud secrets versions add omnom-db-password --data-file=-`.
2. Deploy again, so every instance starts with it.

To let someone in:

1. Create the user in Auth0 under **User Management → Users** and copy their `user_id`.
2. Add it to the `INVITED_USERS` repository variable: `gh variable set INVITED_USERS --repo uyqn/omnom-gpt --body 'auth0|a,auth0|b'`.
3. Deploy again. If the variable is empty, the app does not start, so nobody gets in by mistake.

### Login

People sign in through Auth0 (EU tenant `omnom-gpt`, see [ADR-0002](docs/adr/0002-login-provider.md)). Sign-up and Google sign-in are off; accounts are created by hand. Locally, Keycloak from Quarkus Dev Services stands in for Auth0.

The backend checks every `/api` request itself: the token must be signed by the issuer and meant for the audience `https://omnom-api`, or the answer is 401. A valid token for someone who is not in `INVITED_USERS` gets 403. Who is calling comes only from the token's `sub`, never from the request.

**Where tokens are kept, and why.** The frontend keeps its tokens in the browser's `localStorage`, so closing and reopening the installed app on the iPhone keeps you signed in. When the app starts with an expired access token, it uses the refresh token to get a new one, without a redirect or a password. Auth0 rotates refresh tokens: each one works once, and reusing an old one revokes them all. A refresh token stops working after 15 days without use and 30 days at most; then you sign in again. Logging out revokes the refresh token at Auth0, so a copied one stops working.

The trade-off is that a script running on the page could read `localStorage`. Rotation and the short-lived access token limit what a stolen token is worth. Keeping tokens out of the browser altogether would need a backend session with cookies, which is more than a two-person app needs for now. The token is never sent as a cookie, so another site cannot call the API on the user's behalf.

### What it costs

The expected cost is 0 kr a month. A budget alert at 100 kr emails the owner, and `--max-instances=1` caps how much Cloud Run can run. Google Cloud has no hard spending stop, so the cap is the real limit.

| Service | Free allowance | What uses it |
|---|---|---|
| Cloud Run | 2 million requests, 180,000 vCPU-seconds and 360,000 GiB-seconds a month | The app. It scales to zero when idle, so the first request after a pause waits a few seconds. |
| Artifact Registry | 0.5 GB of storage | The images. Images share their unchanged layers, so a deploy adds far less than the full 125 MB. A cleanup policy keeps the newest 15 versions, which is 5 deploys since each push stores three, and deletes the rest. |
| Secret Manager | 6 secret versions and 10,000 reads a month | The database password |
| Neon Free | 100 compute hours a month, 1 GB of storage | The database. It sleeps when idle and wakes on the first query. |

### Backups

Neon Free can restore the database to any moment in the last **6 hours**, with a limit of 1 GB of changes. Anything older is gone. The plan also includes one manual snapshot. Take one before a risky migration.

### Deploy by hand

Use this when the Deploy workflow is down. Run it from the repository root, signed in with `gcloud auth login` as the project owner:

```sh
gcloud config set project omnom-gpt
gcloud auth configure-docker europe-west1-docker.pkg.dev
IMAGE=europe-west1-docker.pkg.dev/omnom-gpt/omnom/omnom:$(git rev-parse --short HEAD)
docker buildx build --platform linux/amd64 -t "$IMAGE" --push .
gcloud run deploy omnom \
  --image="$IMAGE" \
  --region=europe-west1 \
  --max-instances=1 \
  --set-env-vars='QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://ep-broad-field-bh84xanr.c-10.eu-central-1.aws.neon.tech/neondb?sslmode=require&channelBinding=require,QUARKUS_DATASOURCE_USERNAME=neondb_owner' \
  --set-secrets=QUARKUS_DATASOURCE_PASSWORD=omnom-db-password:latest \
  --startup-probe=httpGet.path=/q/health/ready,timeoutSeconds=3,periodSeconds=5,failureThreshold=12
```

`--platform linux/amd64` is needed on an Apple Silicon Mac, because Cloud Run runs on `amd64`. Check the result with `/q/health/ready` on the app's address.

## Contributing

Contributions are welcome through pull requests. Read the [contributor guide](.github/CONTRIBUTING.md) for branch names, commit conventions and how reviews work.

## Licence

There is no licence for now, so all rights are reserved. You may read the code, but not copy, change or distribute it.

## Documentation

- [Product overview](docs/product.md): journeys, the first MVP, decisions and scope.
- [Decision records](docs/adr/README.md): when and how architecture decisions are written down.
- [Rules for AI agents](AGENTS.md): how AI assistants may work in this repository.
