# ADHD self-check app: test and advice design

Source of truth: https://claude.ai/artifact/LLF7QRbecGaATSE6hZyibj (Claude Doc, 2026-11-30).

The app: a 2-minute quick check (optional), a 10-minute self-check of 32 traits in 4 areas, an optional lifestyle check, a scoring model that gives each area a level, and 34 strategies matched to the highest-scoring traits. Personal-use beta, English only, fully offline, all data stays on the phone.

## Screen flow

Welcome (states clearly: self-check, not a diagnosis) -> Quick check (optional, 6 questions) -> Full self-check (32 traits) -> Lifestyle check (optional, 4 questions) -> Results (a level for each area) -> Your strategies (top 6 first) -> History (saved results, monthly retake reminder, can be switched off).

A Support card (116 123 Hungarian emotional support line, free 24/7; 112 emergency) appears only when the safety trigger fires. The results screen footer always shows those numbers.

## Quick check (optional, about 2 minutes)

Based on the WHO adult screener (ASRS part A) reprinted in Newman's book. Answers: Never, Rarely, Sometimes, Often, Very often. Past 6 months.

| # | Question | Counts when |
|---|---|---|
| Q1 | How often do you have trouble wrapping up the final details of a task once the hard part is done? | Sometimes or more |
| Q2 | How often is it hard to get things in order when a task needs organizing? | Sometimes or more |
| Q3 | How often do you have trouble remembering appointments or things you need to do? | Sometimes or more |
| Q4 | When a task needs a lot of thought, how often do you put off or avoid starting it? | Often or more |
| Q5 | How often do you fidget or squirm with your hands or feet when you must sit for a long time? | Often or more |
| Q6 | How often do you feel overly active and driven, as if run by a motor? | Often or more |

4 or more counted: "Your answers match a common ADHD screening pattern". 3 or fewer: "Your answers don't match the screening pattern, but this screen misses about 3 in 10 people with ADHD". Both offer the full self-check next.

## Full self-check (32 traits, about 10 minutes)

One card per trait, three answers each:

- How often? Rarely (1), A few times a month (2), A few times a week (3), Every day (4)
- Where does it cause problems? (multi-select) Work or study, Home or family, Friends or hobbies, How I feel about myself. 1 point each, capped at 3.
- How long have you had it? Under 6 months (1), Over 6 months (2), Since childhood (3)

"Rarely" skips the other two questions (trait score = 1).

| ID | Trait | Question | Strategies |
|---|---|---|---|
| A1 | Easily distracted | How often do sounds, movement or your own thoughts pull you away from what you're doing? | S10, S18, S4 |
| A2 | Zoning out | How often do you realise you've lost track of what someone was saying to you? | S9, S24, S1 |
| A3 | Holding attention | How often is it hard to keep your attention on a long or boring task, like reading or a lecture? | S4, S5, S18 |
| A4 | Careless mistakes | How often do you make small mistakes because you missed a detail? | S7, S9, S4 |
| A5 | Following instructions | How often do you lose track of instructions or skip steps partway through? | S9, S7, S1 |
| A6 | Organization | How often do your tasks, papers or plans get out of order? | S8, S30, S6 |
| A7 | Avoiding hard tasks | How often do you put off starting something that needs a lot of thinking? | S3, S5, S32 |
| A8 | Losing things | How often do you misplace things like keys, phone or wallet? | S6, S13, S34 |
| A9 | Forgetfulness | How often do you forget appointments, tasks or things you promised? | S12, S11, S1 |
| B1 | Fidgeting | How often do you fidget, tap or squirm when you have to sit still? | S17, S16 |
| B2 | Leaving your seat | How often do you get up or shift around when you're expected to stay seated? | S16, S17, S4 |
| B3 | Restless inside | How often do you feel restless or "wired" inside, even while sitting still? | S16, S18, S2 |
| B4 | Hard to relax | How often is it hard to unwind and simply relax? | S16, S18, S27 |
| B5 | Always on the go | How often do you feel you must keep busy, as if a motor won't switch off? | S31, S16 |
| B6 | Talking a lot | How often do you talk more than you meant to, or overshare? | S19, S24 |
| B7 | Blurting out | How often do you answer or comment before the other person has finished? | S19, S24 |
| B8 | Interrupting | How often do you cut into other people's conversations or activities? | S19, S24 |
| B9 | Hard to wait | How often do you get impatient or irritated when you have to wait your turn? | S21, S18 |
| C1 | Strong emotions | How often do feelings like anger or frustration rise fast and take long to settle? | S21, S22, S25 |
| C2 | Rejection sensitivity | How often does criticism or being left out hurt much more than it seems to hurt others? | S23, S24, S25 |
| C3 | Social awkwardness | How often do you feel awkward, "too much" or out of step with people? | S24, S25 |
| C4 | Anxiety | How often do you feel worried or anxious without a clear reason? | S2, S31, S25 |
| C5 | Self-criticism | How often do you call yourself lazy, careless or a failure? | S23, S32, S25 |
| C6 | Overwhelm | How often do you feel so overwhelmed that you shut down or break down? | S21, S2, S31 |
| D1 | Time blindness | How often are you late, or misjudge how long something will take? | S15, S11, S12 |
| D2 | Deadlines | How often do you miss deadlines or finish at the very last minute? | S15, S3, S33 |
| D3 | Hyperfocus | How often do you get so absorbed that you forget the time, meals or other plans? | S26, S11, S28 |
| D4 | Sleep | How often do you struggle to fall asleep or keep a regular sleep schedule? | S27, S26 |
| D5 | Sensory sensitivity | How often do noise, light, textures or smells bother you more than they bother others? | S29, S18 |
| D6 | Screen pull | How often does your phone or computer pull you away from what you meant to do? | S10, S26 |
| D7 | Money | How often do you buy on impulse or pay bills late? | S14, S20 |
| D8 | Eating | How often do you forget to eat, or eat at chaotic times? | S28, S13 |

Areas: A = Attention and organization, B = Hyperactivity and impulsivity, C = Emotions and social life, D = Time, energy and daily life.

## Scoring

1. Trait score = frequency (1-4) + problem areas (0-3) + duration (1-3): 2 to 10. "Rarely" = 1.
2. Strong trait = frequency >= 3 AND problem areas >= 1 AND duration >= 2.
3. Area level from the number of strong traits:

| Area | Low | Borderline | Mild | Moderate | Marked |
|---|---|---|---|---|---|
| A (9 traits) | 0-3 | 4 | 5-6 | 7-8 | 9 |
| B (9 traits) | 0-3 | 4 | 5-6 | 7-8 | 9 |
| C (6 traits) | 0-1 | 2 | 3 | 4-5 | 6 |
| D (8 traits) | 0-2 | 3 | 4-5 | 6-7 | 8 |

4. Impact bump: if at least half of an area's strong traits have problem areas = 3, the area moves up one level (max Marked).
5. Pattern label: A >= Mild -> mostly inattentive; B >= Mild -> mostly hyperactive-impulsive; both -> combined.
6. Area bar: 0-100% = (sum of trait scores - n) / (9n), n = traits in the area. Used for history charts.
7. Professional suggestion shown when A or B >= Mild, or C >= Moderate. If fewer than half of the strong A and B traits are "Since childhood", add a note that ADHD usually starts early and other causes are worth checking (stress, anxiety, sleep, thyroid).
8. Safety trigger: C1, C4, C5 or C6 answered "Every day" with problem areas >= 2 -> show the Support card (116 123, 112).
9. Strategies: take the 5 highest-scoring strong traits, collect their strategy IDs in listed order, de-duplicate; first 6 = "Start here", the rest grouped by area. If no strong traits, show the strategies of the 3 highest-scoring traits.

Wording rules: always "self-check", never "diagnosis". Results say "your answers suggest low / borderline / mild / moderate / marked difficulties", never "you have ADHD". No medication advice.

## Strategy library

| ID | Strategy | How to start today | Source |
|---|---|---|---|
| S1 | Thought container | Keep a notebook or notes app within reach and write every idea or task down at once. | Paul |
| S2 | Brain dump | When your head feels full, write out everything on your mind, then pick the next action. | Gendron |
| S3 | Tiny first step | Shrink the task to one small start, such as writing only an email's subject line. | Gendron |
| S4 | Pomodoro | Work 25 minutes on one task, break 5; after 4 rounds take 30. Adjust the times to suit you. | Gendron |
| S5 | Body doubling | Work next to someone, in person or with a "study with me" video. | Gendron |
| S6 | A home for everything | Give each item one fixed spot, labelled or colour-coded; search room by room. | Gendron, Paul |
| S7 | Checklists | Make a reusable checklist for routines like leaving the house or checking work. | Gendron |
| S8 | Empty your inbox | Keep few inboxes; take items out one at a time and do anything under 2 minutes at once. | Paul |
| S9 | Written instructions | Ask for instructions in writing, or repeat them back and note them down. | Gendron |
| S10 | Contain distractions | Put the phone in another room or a basket; use a focus app during work blocks. | Paul |
| S11 | Loud reminders | Set reminders that are hard to ignore, or tied to a place; change the sound often. | Gendron |
| S12 | Calendar everything | Put every commitment others expect from you on the calendar; assume you'll forget otherwise. | Paul |
| S13 | Habit stacking | Attach a new habit to an existing one, like keys on the hook as you walk in. | Gendron |
| S14 | Automate | Set bills, savings and regular orders to happen automatically. | Gendron |
| S15 | See time | Time your routines once; track deadline progress on a visible chart. | Gendron |
| S16 | Move on purpose | Plan movement breaks and choose exercise you enjoy, switching when bored. | Gendron |
| S17 | Allowed movement | Use a standing desk or a quiet object to fiddle with so you can stay put. | Gendron |
| S18 | Music and noise | Use favourite music or white or brown noise to focus or settle. | Gendron |
| S19 | Park your point | Jot down what you want to say so you can wait for your turn. | Paul (thought containers) |
| S20 | Spending brakes | Set a fun budget and wait a day before non-essential buys. | Gendron |
| S21 | Know your triggers | Learn your early warning signs and step away to rest before you boil over. | Gendron |
| S22 | Picture tomorrow | When stuck in a strong feeling, picture an ordinary moment later today in detail. | Paul |
| S23 | Fix the system, not yourself | When something fails, ask "what went wrong?" instead of "what's wrong with me?" | Paul |
| S24 | Say it plainly | Explain a trait honestly, such as "I struggle with time awareness". | Gendron |
| S25 | Get support | Join an ADHD community; consider CBT or a talk with a professional. | All books |
| S26 | Hyperfocus limits | Set rules in advance, such as no screens after a set time and no hyperfocus traps in the bedroom. | Paul |
| S27 | Wind-down routine | Swap the last hour of screens for reading, drawing or a bath. | Gendron |
| S28 | Fuel reminders | Set a "time to eat" reminder; keep simple meals in; less caffeine after lunch. | Gendron |
| S29 | Calm your senses | Reduce noise, light and smells where you work; use headphones or a quiet room. | Gendron |
| S30 | Weekly review | Once a week, clear loose ends, check the calendar and plan; keep it short. | Paul |
| S31 | Do less | Drop one commitment you keep only because you "should". | Paul |
| S32 | Find your Why | Write down why a habit matters to you; use rewards only for one-off tasks. | Paul |
| S33 | Accountability buddy | Tell a friend your goal and send them a quick update each time. | Gendron |
| S34 | Declutter | Once a month, give away or sell things you don't use. | Gendron, Paul |

Sources: Gendron = Alice Gendron, The Mini ADHD Coach (2023). Paul = Jaclyn Paul, Order from Chaos (2018). Newman = Jason Newman, ADHD in Adults.

## Lifestyle check (optional, about 1 minute)

5-step scale Never .. Always. Does not change levels. "Often" or "Always" adds a gentle note plus S25.

| # | Question |
|---|---|
| L1 | How often do you do risky things for the thrill, such as fast driving or risky bets? |
| L2 | How often do you use alcohol or other substances to calm down or cope? |
| L3 | How often is it hard to stop a habit like gaming, scrolling or snacking once you start? |
| L4 | How often do you skip the physical activity you meant to do? |

## Retakes and history

Every result is saved locally with its date. Monthly retake reminder (local notification, can be switched off). History screen shows each area's bar over time.
