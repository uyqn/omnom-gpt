# OmnomGPT — product

## Principle

Make everyday food logging effortless without giving up transparency, user control or nutritional accuracy. A meal discussed with an AI assistant should not have to be entered again in a calorie tracker.

First users: the owner and his partner. It is a hobby and learning project; commercial use is a later option, not a goal of v0.

## Journeys

| | Journey | In v0 |
|---|---|---|
| A | **Conversation to diary.** Cook with an assistant, then "save this as a recipe and log one portion". Tomorrow: "log 350 g of yesterday's congee". | Yes, this is v0 |
| B | **Photo logging** in the app, with an editable estimate. | Last; assistants can already read a photo and log it |
| C | **Packaged groceries** by barcode, with label photo or manual entry as fallback. | Later |
| D | **Goals and feedback**: calorie and macro targets, remaining budget, weight trend. | Later |
| E | **Household meal planning**: shared plan, pantry and shopping list, private diaries. | Much later |

## v0: MCP-first

The AI assistant is the user interface. The backend exposes authenticated MCP tools for the diary, recipes and Norwegian foods, and the app adds one read-only day page. The PWA for logging by hand comes after that.

**Exit test:** the owner logs only in OmnomGPT for 14 consecutive days.

## Decisions

| Topic | Decision | Status |
|---|---|---|
| v0 shape | MCP-first, as above | Decided |
| Backend | Java + Quarkus, one deployable, REST and MCP as thin adapters over the same services | Decided |
| Database | PostgreSQL | Decided |
| Frontend | React + TypeScript PWA | Decided, built later |
| Who builds | The owner writes all code, tests and spikes | Decided |
| First MCP clients | Claude Code and Codex CLI locally, MCP Inspector for debugging, test data only | Decided |
| ChatGPT and Claude apps | Tested on personal accounts from February 2027; write access on personal ChatGPT plans is unconfirmed | Open |
| Identity provider | Decided by the first spike; leaning towards a hosted provider | Open |
| Hosting | Decided after the spike | Open |
| Food data | Matvaretabellen first, subject to a licence check; branded products later | Open |

## Order of work

1. **M0 Feasibility** — an OAuth-protected MCP tool works from real clients; identity provider chosen.
2. **M1 Diary over MCP** — log a meal, read the day, search Norwegian foods and log by weight.
3. Recipes (journey A complete) and a first deployment.
4. Read-only day page, then PWA logging and barcode.
5. Goals and weight.
6. In-app photo recognition.

Only the current and next milestone exist in GitHub. Later steps are refined when they become next.

## Nutrition rules

- Assistants identify foods and amounts; the backend does the arithmetic from stored values wherever it can.
- An unknown nutrient is unknown, never zero.
- Every diary entry keeps its own nutrition snapshot and says where its values came from: a food database, a label, values supplied by an assistant, or an estimate.
- History is stable: updating a food or recipe never changes an earlier day.

## Not in v0

Billing, household features, native mobile, Apple Health, adaptive targets, micronutrients, units beyond grams and servings, and more than one food data source.
