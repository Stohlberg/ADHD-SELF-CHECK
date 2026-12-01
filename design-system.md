# Design system: ADHD self-check (Android, Jetpack Compose)

Made with the Hallmark plugin. Hallmark dealt three themes for "calm ADHD self-check app, one question per screen, light and dark" (seed `calm-adhd-self-check-app-3736`). I picked **Refract** (dealt 1/3): sunlit white plaster, deep pool-blue ink, one water-blue signal. It "feels like a cool room on a hot afternoon", which is the calm this app needs. Manifesto (poster type, fighting red) and Loom (paper and serif) were too loud or too editorial for a tool someone uses when stressed.

Hallmark is a web design skill, so its Floor rules are translated to Compose below. Where the theme and ADHD needs disagree, ADHD needs win; each deviation is named.

## Principles

1. **One idea per screen.** One question, one card, one main button. Nothing else competes.
2. **Always know where you are.** Every question screen shows a progress bar and "12 of 32". Back is always available and never loses an answer.
3. **Big, forgiving targets.** Every tappable thing is at least 56 dp tall (Android minimum is 48). Answers are full-width rows, not small radio dots.
4. **Quiet by default.** No animated backgrounds, no confetti, no badges, no streaks. Motion only confirms a tap.
5. **Plain words.** About 80 words per screen at most. Sentence case everywhere. Never "diagnosis", never "you have ADHD".
6. **No alarm colours.** Levels are shown by a label and a one-hue bar, not red/amber/green. The only urgent element is the Support card, and it is calm, not red.

## Colour tokens

All colours live in `ui/theme/Color.kt` and are reached through `MaterialTheme.colorScheme` or `AppColors`. No literal colour in a screen (Hallmark Floor 1).

| Token | Light | Dark | Use |
|---|---|---|---|
| paper | `#FAF9F5` | `#0F1A24` | screen background |
| paper2 | `#F3F1EC` | `#152230` | bands, answer rows at rest |
| surface | `#FFFFFF` | `#1A2938` | cards (the "clear surface") |
| ink | `#16283A` | `#E8EEF2` | headings, question text |
| ink2 | `#2F4255` | `#C6D2DB` | body text |
| muted | `#566878` | `#93A4B3` | helper text, captions |
| rule | `#DADFE3` | `#2A3B4B` | hairlines, card borders, empty bar track |
| accent | `#16699A` | `#7DBBE3` | primary button, selected answer, progress, focus |
| accentHi | `#0E5A87` | `#A3D0EE` | pressed primary |
| onAccent | `#FFFFFF` | `#0B1620` | text on accent |
| accentSoft | `#E0EEF3` | `#1D3A4E` | selected answer background, chips |
| shade | `#B4DCE4` | `#2C5A70` | the "water" tint: bar fills for low levels, chart lines |
| support | `#2E5D4F` | `#9FD3C1` | Support card accent (deep sea-green, calm, not red) |
| supportSoft | `#E3F0EA` | `#16342C` | Support card background |

Contrast: ink on paper 14:1, ink2 on paper 10:1, muted on paper 5.6:1, onAccent on accent 6.1:1 (light). Dark values meet 4.5:1 for all text.

**Level ramp** (one hue, light to deep, always paired with the word): Low `shade 40%`, Borderline `shade`, Mild `#5E9FC2` / dark `#5E9FC2`, Moderate `accent`, Marked `accentHi` / dark `#CFE6F5`.

The app follows the system light/dark setting; Settings can force Light or Dark. Dynamic colour (Material You) is off so the palette stays calm and consistent.

## Type

Refract calls for Funnel Display over Funnel Sans. To keep the APK fully offline with no font download step in the build, the beta uses the system sans (Roboto / device default) with Refract's voice: light-weight, tight display heads and roomy body. Funnel can be bundled later as `res/font` without changing any screen.

| Style | Size / line height | Weight | Use |
|---|---|---|---|
| display | 34 / 40 sp, tracking -0.5 | Light 300 | Welcome title, result headline |
| headline | 26 / 32 sp, tracking -0.3 | Normal 400 | the question on each card |
| title | 20 / 26 sp | Medium 500 | card titles, section heads |
| body | 17 / 26 sp | Normal 400 | body, answers |
| label | 15 / 20 sp | Medium 500 | buttons, chips, captions (sentence case, never tracked capitals) |
| small | 14 / 20 sp | Normal 400 | footers, sources |

All sizes are `sp` so they follow the phone's font-size setting. Figures use tabular numerals.

## Spacing and shape

- Spacing scale (dp): 4, 8, 12, 16, 24, 32, 48. Screen side gutter 20 dp; content max width 560 dp (tablets centre it).
- Radius: cards 22 dp, inner elements and answer rows 14 dp, buttons fully round (pill).
- Elevation: none. Cards use a 1 dp `rule` border and a soft tinted shadow is replaced by the border (Compose shadows are grey; Refract forbids grey shadows).
- Hairlines: horizontal only, 1 dp `rule`.

## Motion

- Tap feedback: Material ripple tinted with accent.
- Moving between questions: a 180 ms cross-fade plus 16 dp slide (opacity and translation only).
- Progress bar animates its fill over 250 ms.
- If the system "Remove animations" setting is on (animator duration scale 0), all transitions are instant.
- No looping motion anywhere. (Refract's moving water light is dropped: a moving background distracts the people this app is for.)

## Components

- **Primary button:** pill, 56 dp tall, full width on question screens, accent fill, label style. One per screen.
- **Secondary button:** pill, 56 dp, 1 dp rule border, ink text. Used for "Skip", "Back".
- **Answer row (single choice):** full-width, 56 dp minimum, radius 14, paper2 at rest; selected = accentSoft fill, 2 dp accent border and a check icon. Whole row is the target.
- **Answer chip (multi-select, "Where does it cause problems?"):** same as answer row, with a checkbox icon.
- **Progress header:** thin 6 dp rounded bar (rule track, accent fill), "Question 12 of 32" in label style, the area name in muted.
- **Trait card:** one card per trait; the three questions appear one after another on the same card as you answer (How often? then Where? then How long?). "Rarely" goes straight to the next trait.
- **Area result card:** area name (title), level word in the level colour, one-line "Your answers suggest mild difficulties", a 10 dp bar with the area percentage.
- **Strategy card:** strategy name (title), "How to start today" (body), source (small, muted). Tap opens the detail sheet with the traits it helps and the full text.
- **Support card:** supportSoft background, support accent border, heading "You don't have to handle this alone", two big call buttons: "Call 116 123" (free, 24/7, emotional support) and "Call 112" (emergency). Opens the phone dialer; the app itself never calls.
- **Results footer:** always present, small text: "Need to talk? 116 123 (free, 24/7). Emergency: 112."
- **History chart:** one small line chart per area, x = date, y = 0 to 100%, line in accent, points as 6 dp dots, the latest value labelled. No gridlines except a hairline at 0 and 100.

## Accessibility

- Every icon has a content description; decorative icons are `null`.
- Answer rows use `Modifier.selectable` / `toggleable` with roles so TalkBack reads "selected, 2 of 4".
- Focus order follows reading order; the main button is last.
- Everything works at 200% font size: question screens scroll vertically, buttons stay pinned at the bottom.
