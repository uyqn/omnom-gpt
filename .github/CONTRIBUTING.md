# Contributing

OmnomGPT is a hobby and learning project. The owner writes the application code; contributions are welcome through pull requests.

## Setup

1. Clone the repository: `git clone git@github.com:uyqn/omnom-gpt.git`
2. Install the prerequisites listed under [Run locally](../README.md#run-locally) in the README: JDK 25 and a running Docker-compatible runtime. The frontend (`client/`) arrives in a later step.

## Running the checks locally

For the backend, run `./gradlew build` from the `server/` folder. It compiles, runs the tests and checks formatting, and it is the same command the pipeline runs. `./gradlew spotlessApply` fixes formatting violations.

## How work is organised

- Work is tracked as issues on the [project board](https://github.com/users/uyqn/projects/5). Each issue is one step.
- Pick an issue, create a branch for it, and open one pull request per issue.

## Branches

Name the branch after the issue: `<issue number>-<short description>`, for example `12-repository-ready-for-contributors`. The "Create a branch" link on an issue does this for you.

## Commits

Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/): `type(scope): summary`.

- Types: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `build`, `ci`, `perf`, `style`.
- Write the summary in the imperative and keep it under 72 characters.
- Make small commits, each one a single logical change.

## Pull requests

- Changes reach `main` only through a pull request. Do not push to `main` directly.
- **A red pull request is not merged.** Every check on the pull request must be green first.
- Fill in the pull request template: what changed, why, and how it was tested.
- Link the issue with `Closes #<number>`.
- A change that touches only Markdown files or `docs/` skips the code checks. That is expected.
- Never commit secrets such as tokens, passwords or keys. GitHub's secret scanning and push protection are not available on this repository's plan, so nothing stops a secret from being pushed.

## Reviews

Review findings are marked by severity:

- `BLOCK`: a correctness, security or data-loss problem. It must be fixed before merging.
- `WARN`: a real problem that should be fixed, now or in a follow-up issue.
- `NIT`: a small improvement. Optional.

## AI agents

Rules for AI agents working in this repository are in [AGENTS.md](../AGENTS.md).
