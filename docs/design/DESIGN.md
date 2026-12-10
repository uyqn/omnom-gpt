# Design

The single source of truth for how OmnomGPT looks and behaves. Every page, component, layout and interaction follows it. Where it conflicts with a generic frontend-design skill or habit, this file wins. Changing it needs the owner's approval.

Product context lives in [product.md](../product.md).

## Philosophy

**Playful brand, premium interface.** The logo and small moments carry the personality. The interface itself is calm, minimal and trustworthy, like a finished commercial product.

- Usability over novelty. Never trade a working interaction for a better screenshot.
- No generic AI look: no decorative gradients, glows, emoji headings, or cards inside cards.
- Neutral surfaces do most of the work. Colour means something when it appears.

## Language and locale

- Norwegian bokmål (`nb-NO`) is the default and, for now, the only application language. Every user-facing text is Norwegian, including button labels, error messages, empty states, screen-reader text and `aria-label`s. The document sets `<html lang="nb">`.
- Dates, times, numbers and decimals are formatted with `Intl` and the `nb-NO` locale, never by hand: «6. desember 2026», «12,5 g», «1 250 kcal».
- Weeks start on Monday, in calendars, week views and weekly summaries.
- A standalone weekday or month that starts a heading or label gets a capital first letter («Søndag»). Inside a sentence it stays lowercase, as `Intl` returns it.
- Tests assert the Norwegian text and formats the user sees.
- Source code, identifiers, technical documentation, commit messages and GitHub issues stay in English.

Ready for more languages, without building for them yet:

- The locale (`nb-NO`) is one constant that all `Intl` formatting reads. No component hard-codes it.
- User-facing strings sit together, near the feature that uses them, not scattered through logic, so they can move into message files later.
- No i18n library, language switcher or translation files until a second language is actually planned.
- Text ownership: the frontend owns all interface text. The API returns facts (ISO dates, numbers, error codes listed in its API description), never user-facing sentences; weekday and month names come from `Intl`. The backend keeps its own small `ResourceBundle` only for text it sends without a screen in between (email, push, exports). AI replies get the user's language with the request.

## Colour

Palette: **Minimal & Premium**.

| Name | Hex | Role |
|---|---|---|
| Charcoal | `#18181B` | Primary brand colour; text and primary buttons in light mode |
| Zinc | `#71717A` | Secondary neutral |
| Lime | `#A3E635` | Brand accent |
| Off-white | `#FAFAFA` | Light-mode background |
| Dark | `#121212` | Dark-mode background |

Components never use hex values. They use the theme's semantic tokens (`bg-background`, `text-muted-foreground`, `bg-primary` …). The tokens live in `client/src/index.css`: light values in `:root`, dark values in `.dark`, and every token is mapped to a Tailwind colour in `@theme inline` (`--color-<token>: var(--<token>)`). This is the full list; a token not listed keeps shadcn's default.

| Token | Light | Dark | Used for |
|---|---|---|---|
| `background` / `foreground` | `#FAFAFA` / `#18181B` | `#121212` / `#FAFAFA` | The page and its text |
| `card` / `card-foreground` | `#FFFFFF` / `#18181B` | `#1C1C1F` / `#FAFAFA` | Cards |
| `popover` / `popover-foreground` | `#FFFFFF` / `#18181B` | `#1C1C1F` / `#FAFAFA` | Menus, dropdowns, tooltips |
| `primary` / `primary-foreground` | `#18181B` / `#FAFAFA` | `#A3E635` / `#18181B` | The main action on a screen |
| `secondary` / `secondary-foreground` | `#F4F4F5` / `#18181B` | `#27272A` / `#FAFAFA` | Secondary buttons |
| `accent` / `accent-foreground` | `#F4F4F5` / `#18181B` | `#27272A` / `#FAFAFA` | Hover and selected states in lists and menus |
| `muted` | `#F7F7F8` | `#27272A` | Quiet surfaces such as tab bars |
| `muted-foreground` | `#71717A` | `#A1A1AA` | Secondary text: hints, captions, timestamps |
| `destructive` | `#DC2626` | `#F87171` | Errors and actions that delete |
| `border` | `#E4E4E7` | `rgb(255 255 255 / 10%)` | Dividers, card edges and skeletons (`muted` is too close to the page to see) |
| `input` | `#71717A` | `#71717A` | The border of form fields |
| `ring` | `#18181B` | `#A3E635` | Focus outline (shadcn draws it at 50 %) |
| `brand` / `brand-foreground` | `#A3E635` / `#18181B` | `#A3E635` / `#18181B` | Lime fills: badges, highlights, progress |
| `brand-strong` | `#527C13` | `#A3E635` | Lime as text or lines on light backgrounds |
| `sidebar` / `sidebar-foreground` | `#FFFFFF` / `#18181B` | `#1C1C1F` / `#FAFAFA` | A sidebar, if one is added |
| `sidebar-primary` / `sidebar-primary-foreground` | same as `primary` | same as `primary` | |
| `sidebar-accent` / `sidebar-accent-foreground` | same as `accent` | same as `accent` | |
| `sidebar-border` / `sidebar-ring` | same as `border` / `ring` | same as `border` / `ring` | |

`chart-1` to `chart-5` keep shadcn's greys until the first chart is designed; charts get their own palette then, checked against the 3:1 rule below. `--radius` stays `0.625rem`.

Contrast rules, measured against WCAG 2.2 AA:

- Lime on off-white is 1.4:1. It fails for text **and** for meaningful graphics such as a progress bar (3:1). On light backgrounds use lime only as a fill under charcoal text (11.8:1), or use `brand-strong` (4.7:1, the chewing marks in the light symbol).
- Zinc on the dark background is 3.9:1, too low for body text. Dark mode uses `#A1A1AA` (7.3:1) for muted text.
- Muted text stays at 4.5:1 on every surface it appears on: `#71717A` is 4.6:1 on the page, 4.8:1 on cards and 4.5:1 on `muted`, which is why `muted` is `#F7F7F8` and not zinc-100 (`#F4F4F5`, 4.4:1). In dark mode `#A1A1AA` is at least 5.8:1 on every surface.
- Form-field borders identify the field, so they need 3:1 (WCAG 1.4.11). The pale `border` colour (1.2:1) is for dividers only; `input` is zinc (4.6:1 on light, 3.9:1 on dark). The focus ring at 50 % is 3.4:1 on light and 3.9:1 on dark.
- `destructive` passes 4.5:1 both as text and as a fill: on light 4.6:1 as text and 4.8:1 under white text; on dark 6.8:1 as text and 6.4:1 under charcoal text.
- No orange, purple or other decorative colours. Semantic success, warning, error and info colours are allowed where they carry meaning, and never as the only signal.

## Logo

Approved direction: **Concept 18, "Leafy Omnom"**. A minimal, rounded face happily chewing, with small leaves and subtle chewing marks, in charcoal and lime. No orange, no bite marks, no robot mascot.

Wordmark: bold lowercase `omnom` followed by a lighter uppercase `GPT`, with no pill behind it.

It must work as the app icon, a horizontal logo with the wordmark, the favicon, the PWA icons, and on both light and dark backgrounds.

The official files are in `docs/design/brand/` (see Assets). Use them as they are; never redraw or recolour the symbol. The concept images in `docs/design/references/` are background only, not sources.

The horizontal logo follows `docs/design/references/approved-wordmark.png`. The wordmark is Geist, drawn as paths: `omnom` in Bold, in the face's ink, and `GPT` right after it in Regular uppercase, in lime (`#527C13` on light, `#A3E635` on dark). The x-height of `omnom` is about 0.29 of the logo's height, and the text is centred on the face. In the app header, the logo is 28 px high.

## Typography and icons

- Font: Geist (Inter as the fallback).
- Tabular numerals (`tabular-nums`) wherever nutrition values line up or change.
- Sizes come from Tailwind's type scale (`text-xs` … `text-6xl`), never arbitrary values. Where a mockup uses an off-scale size, round it to the nearest step.
- Few weights: regular, medium, semibold.
- Headings stay modest on phones; screen space belongs to the content.
- Icons: Lucide, 16 px inline and 18–20 px in buttons, stroke 2.
- The scaffold came with Figtree and hugeicons. They are replaced by Geist and Lucide before more screens are built.

## Layout

- Phone first, designed at 390 px wide. Thumb-reachable primary actions, touch targets at least 44 × 44 px.
- From 768 px (`md:`), header and footer span the page and the content sits in a centred column at most 480 px wide, unless a screen has a real use for more width.
- Every design shows phone and laptop (1280 × 800), light and dark.

## UX principles

- Logging food takes as few steps as possible.
- Calories and macros are understandable at a glance.
- Personal nutrition and household planning are clearly separate.
- Progressive disclosure over dense screens.
- Every action gives feedback.
- Every screen designs its loading, empty, error, offline and success states.
- No modal or confirmation step unless something cannot be undone.
- Navigation and interaction patterns stay consistent across screens.

## Accessibility

WCAG 2.2 AA:

- Semantic HTML.
- Full keyboard use with visible focus.
- Accessible names on icon-only buttons.
- Contrast as above.
- Meaning never carried by colour alone.
- `prefers-reduced-motion` respected.
- Layouts survive 200 % text size.

## Dark mode

Light and dark are equal. `client/src/components/theme-provider.tsx` follows the system setting and sets the `.dark` class, and the dark tokens live in `client/src/index.css`. Using tokens, never hex, is what makes a component work in both.

## Done for a UI change

1. Read this file and the existing components and tokens.
2. Understand the user journey the change serves.
3. Build it from existing components and tokens.
4. Look at the rendered page in a browser: phone and laptop width, light and dark.
5. Check keyboard use, focus, contrast and the states listed above.
6. Fix inconsistencies before calling it done.

## Assets

`docs/design/brand/` holds the source of truth:

| File | Use |
|---|---|
| `leafy-omnom-light.svg`, `leafy-omnom-dark.svg` | The symbol, on light and dark backgrounds |
| `omnom-logo-light.svg`, `omnom-logo-dark.svg` | Horizontal logo: symbol and wordmark, text as paths |
| `icons/icon.svg` | SVG favicon, transparent: charcoal symbol in light mode, light symbol in dark mode (follows the browser's colour scheme via `prefers-color-scheme`) |
| `icons/favicon.ico` | 32 px fallback favicon |
| `icons/icon-192.png`, `icons/icon-512.png` | Web app manifest icons, purpose `any` |
| `icons/icon-maskable-512.png` | Manifest icon, purpose `maskable`: full bleed, the symbol inside the central 80 % |
| `icons/apple-touch-icon.png` | 180 px, opaque, for iOS home screens |

The app serves copies of the icons from `client/public/`. When the logo changes, the files here change first and the copies follow.

The manifest's `theme_color` and `background_color` are charcoal `#18181B`.

`docs/design/references/` holds the concept images the brand came from and the approved wordmark reference.
