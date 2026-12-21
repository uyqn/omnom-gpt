# OmnomGPT — product

## Principle

Make everyday food logging effortless without giving up transparency, user control or nutritional accuracy. A dish discussed with an AI assistant should not have to be entered again in a calorie tracker.

First users: the owner and his partner. It is a hobby and learning project; commercial use is a later option, not a goal of the first MVP.

## Journeys

| | Journey | When |
|---|---|---|
| B | **Photo and text logging** in the app, with an editable estimate. | First MVP, slice 3 |
| C | **Packaged groceries** by barcode, with manual entry as fallback. | First MVP, slice 4 |
| D | **Goals and feedback**: calorie and macro targets, remaining budget, weight trend. | First MVP, slices 2 and 6 |
| A | **Conversation to diary.** Cook with an assistant, then "save this as a recipe and log one portion". Tomorrow: "log 350 g of yesterday's congee". | After the switch from Cal AI |
| E | **Household meal planning**: shared plan, pantry and shopping list, private diaries. | Much later |

## First MVP: replace Cal AI

A mobile-first PWA the owner and his partner can use instead of Cal AI. It is built as six slices, each deployed and usable on a phone:

1. **Walking skeleton** — deployed backend, database, login for two invited adults, empty day page.
2. **Manual diary** — add, edit and delete diary entries with explicit values; day totals against typed-in targets.
3. **Photo and text estimate** — an AI draft the user corrects and saves.
4. **Barcode** — scan, product lookup, amount, log; manual fallback.
5. **Food search** — Matvaretabellen.
6. **Weight log and calculated goals.**

The owner switches from Cal AI when all six are done.

**Exit test:** after the switch, the owner logs only in OmnomGPT for 14 consecutive days.

## After the switch

MCP tools for AI assistants (journey A), starting with the feasibility spike in issue #1, then recipes. This starts after the switch and no earlier than February 2027, when the owner has personal assistant accounts.

## Decisions

| Topic | Decision | Status |
|---|---|---|
| First MVP | Cal AI replacement as a PWA; MCP after the switch | Decided 2026-12-02, replacing the earlier MCP-first plan |
| Switch point | After all six slices | Decided |
| Backend | Java 25 + Quarkus 4.0, built with Gradle, one deployable; REST now, MCP later as a second thin adapter over the same services | Decided |
| Database | PostgreSQL | Decided |
| Frontend | React + TypeScript PWA | Decided |
| Who builds | The owner writes all code, tests and spikes | Decided |
| Hosting | Google Cloud Run with a Neon PostgreSQL database; applied at the first deployment ([ADR-0001](adr/0001-hosting.md)) | Decided 2026-12-04 |
| Login provider | Auth0, with Keycloak for local development ([ADR-0002](adr/0002-login-provider.md)) | Decided 2026-12-04 |
| Licence | No licence; all rights reserved for now | Decided 2026-12-04 |
| AI model for estimates | Decided in slice 3, after measuring against weighed meals | Open |
| Food data | Matvaretabellen for generic foods and one branded-product source for barcodes, each subject to a licence check | Open |
| ChatGPT and Claude apps | Write access on personal ChatGPT plans is unconfirmed; tested after the switch | Open |

Only the current and next milestone exist in GitHub. Later slices are refined when they become next.

## Words

| Word | Meaning | Arrives |
|---|---|---|
| **Entry** | One thing eaten, with its own stored values and source. | Slice 2 |
| **Meal** | The slot an entry goes in: breakfast, lunch, dinner or snack. Not stored on its own. | Slice 2 |
| **Day** | A date's entries, grouped by meal, with totals. | Slice 2 |
| **Weight** | How much of an entry was eaten, always in grams. It is optional. A serving is chosen in the form and saved as its weight in grams. Not the user's body weight, which the weight log holds. | Slice 2 |
| **Component** | One part of an entry's dish, with its own amount and values. It belongs to the entry, is edited with it, and can be entered by hand or filled from a source. | Slice 3 |
| **Recipe** | A dish that can be made again, with its ingredients and number of portions. Logging it copies its values into an entry. | After the switch |
| **Ingredient** | One part of a recipe, with its own amount and values. Entered by hand or filled from a source. | After the switch |

A dish in the diary is an entry with components; a dish to cook again is a recipe. Editing a recipe or an ingredient never changes an entry or its components.

## Nutrition rules

- Assistants identify foods and amounts; the backend does the arithmetic from stored values wherever it can.
- An unknown nutrient is unknown, never zero.
- Every diary entry keeps its own nutrition snapshot and says where its values came from: a food database, a label, values supplied by an assistant, or an estimate.
- History is stable: updating a food or recipe never changes an earlier day.

## Not in the first MVP

MCP, recipes, billing, household features, native mobile, Apple Health, adaptive targets, micronutrients, offline support, and units beyond grams and servings.
