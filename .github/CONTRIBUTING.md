# Contributing

OmnomGPT is a hobby and learning project. The owner writes the application code; contributions are welcome through pull requests.

## Setup

1. Clone the repository: `git clone git@github.com:uyqn/omnom-gpt.git`
2. There is nothing to install yet. The backend (`server/`) and the frontend (`client/`) arrive in later steps, and this section will list their tools then.

## Running the checks locally

There are no local checks yet. When the backend and frontend exist, the commands to build, test and lint each of them will be listed here. They are the same commands the pipeline runs.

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
- **A red pull request is not merged.** The `build` check must be green first.
- Fill in the pull request template: what changed, why, and how it was tested.
- Link the issue with `Closes #<number>`.
- A change that touches only Markdown files or `docs/` skips the code checks. That is expected.

## Reviews

Review findings are marked by severity:

- `BLOCK`: a correctness, security or data-loss problem. It must be fixed before merging.
- `WARN`: a real problem that should be fixed, now or in a follow-up issue.
- `NIT`: a small improvement. Optional.

## AI agents

Rules for AI agents working in this repository are in [AGENTS.md](../AGENTS.md).
