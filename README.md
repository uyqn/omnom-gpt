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

## Contributing

Contributions are welcome through pull requests. Read the [contributor guide](.github/CONTRIBUTING.md) for branch names, commit conventions and how reviews work.

## Licence

There is no licence for now, so all rights are reserved. You may read the code, but not copy, change or distribute it.

## Documentation

- [Product overview](docs/product.md): journeys, the first MVP, decisions and scope.
- [Decision records](docs/adr/README.md): when and how architecture decisions are written down.
- [Rules for AI agents](AGENTS.md): how AI assistants may work in this repository.
