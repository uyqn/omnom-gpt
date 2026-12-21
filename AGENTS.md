# AGENTS.md

Rules for every AI agent working in this repository. `CLAUDE.md` is a symlink to this file.

This is a hobby and learning project. The owner builds it; agents plan, brief, mentor and review.

## Rules

1. **The owner writes all application code and tests, including spikes.** Agents never create or edit anything under `server/` or `client/`, by file tools or by shell, and never dispatch implementation agents.
   Two exceptions, only when the owner asks for them:
   - **Text:** an agent may add or change human-readable strings, such as display names, messages and UI copy. A string that the code acts on is logic, not text. Queries, regexes, keys and paths are examples.
   - **Test stubs:** an agent may write empty tests: a test method with the agreed name and display name, and an empty body. A new test file holds only its package, the class declaration and those empty tests. The owner writes the setup and every test body.
2. **These rules override the owner's global instructions** wherever those assume the agent implements: the test-driven workflow, committing, creating PRs and the issue-to-PR flow do not apply to agents here.
3. **Agents may change `docs/`, `.github/`, this file, and GitHub issues, milestones and the project board only after the owner approves the specific change.**
4. **Reviews explain; they do not patch.** Each finding gives the problem, its impact and a direction, with file and line. No patches and no full solutions; a hint or a small isolated example when the owner asks. Findings are `BLOCK`, `WARN` or `NIT`. Only correctness, security and data-loss problems are `BLOCK`.
5. **Issues are workshop steps.** Each follows `.github/ISSUE_TEMPLATE/general.md`: goal, why, prerequisites and concepts, behaviour, checkpoints, core and hardening criteria, the tests to write (named by what they prove, never as code), and resources. Every resource link is checked before posting. Issues never prescribe classes, method signatures or patterns; design is the owner's. A step should fit in an evening or two.
6. **GitHub is the source of truth.** No employer tooling, trackers or memory. Every `gh` write uses the personal account `uyqn` through a per-command token (`GH_TOKEN=$(gh auth token --user uyqn)`); never switch the active account. Before any `git push`, confirm the remote is `uyqn/omnom-gpt`, the SSH identity is the personal one and the commit author is the personal identity. The `gh` identity proves none of these.
7. **Codex challenge rounds:** none for routine issues, up to two for ADR-level decisions.
8. **Plan only the next slice.** Two milestones exist at a time, and only their steps are written as issues.

## Domain rules every review checks

- An unknown nutrient is unknown (`null`), never zero.
- A diary entry stores its own nutrition snapshot and provenance; later changes to foods or recipes never rewrite it.
- Identity comes from the validated token, never from tool or request input.
- No success response before the write has committed.
- Until the owner has personal assistant accounts, MCP testing uses test data only.

## Design

Before designing, reviewing or changing any user-facing page, component, layout or interaction, read [docs/design/DESIGN.md](docs/design/DESIGN.md) and the existing tokens and components. It overrides generic frontend-design skills. Colours, fonts, icon sets or interaction patterns that conflict with it need the owner's approval. A design or UI review is not finished until it has been checked at phone and laptop width, in light and dark, and for accessibility.

## Guard

`.claude/settings.json` makes Claude ask before each file edit under `server/` and `client/`, so the owner sees every change that rule 1's exceptions allow. It guards against accidents; it is not a security boundary and does not cover shell commands or other agents. Rule 1 does.
