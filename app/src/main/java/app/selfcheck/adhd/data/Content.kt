package app.selfcheck.adhd.data

/*
 * ALL WORDING LIVES HERE.
 * Every question, answer label, trait, strategy and result phrase shown in the app
 * comes from this file, so the text can be edited in one place.
 * Source of truth: design-spec.md (Claude Doc 2026-11-30).
 */

enum class Area(val code: Char, val title: String, val traitCount: Int) {
    A('A', "Attention and organization", 9),
    B('B', "Hyperactivity and impulsivity", 9),
    C('C', "Emotions and social life", 6),
    D('D', "Time, energy and daily life", 8),
}

data class Trait(
    val id: String,
    val name: String,
    val question: String,
    val strategyIds: List<String>,
) {
    val area: Area get() = Area.entries.first { it.code == id[0] }
}

data class Strategy(
    val id: String,
    val name: String,
    val howToStart: String,
    val source: String,
)

data class QuickQuestion(
    val id: String,
    val text: String,
    /** Index into [Content.quickAnswers] from which the answer counts. */
    val countsFrom: Int,
)

data class LifestyleQuestion(val id: String, val text: String)

object Content {

    // ---------- Welcome ----------
    const val welcomeTitle = "A calm look at how your mind works"
    const val welcomeBody =
        "This is a self-check, not a diagnosis. It helps you notice ADHD-like traits, " +
            "see how much they get in your way, and find strategies to try. " +
            "Everything stays on this phone."
    const val welcomeQuick = "Start with the 2-minute quick check"
    const val welcomeFull = "Go straight to the full self-check"
    const val welcomeHistory = "See my past results"

    // ---------- Quick check (ASRS part A, as reprinted in Newman) ----------
    const val quickIntro =
        "Six questions about the past 6 months. Based on the WHO adult screener (ASRS part A)."
    val quickAnswers = listOf("Never", "Rarely", "Sometimes", "Often", "Very often")
    private const val SOMETIMES = 2
    private const val OFTEN = 3
    val quickQuestions = listOf(
        QuickQuestion("Q1", "How often do you have trouble wrapping up the final details of a task once the hard part is done?", SOMETIMES),
        QuickQuestion("Q2", "How often is it hard to get things in order when a task needs organizing?", SOMETIMES),
        QuickQuestion("Q3", "How often do you have trouble remembering appointments or things you need to do?", SOMETIMES),
        QuickQuestion("Q4", "When a task needs a lot of thought, how often do you put off or avoid starting it?", OFTEN),
        QuickQuestion("Q5", "How often do you fidget or squirm with your hands or feet when you must sit for a long time?", OFTEN),
        QuickQuestion("Q6", "How often do you feel overly active and driven, as if run by a motor?", OFTEN),
    )
    const val quickPositive = "Your answers match a common ADHD screening pattern"
    const val quickNegative =
        "Your answers don't match the screening pattern, but this screen misses about 3 in 10 people with ADHD"
    const val quickNext = "Continue to the full self-check"

    // ---------- Full self-check ----------
    const val fullIntro = "32 short cards, about 10 minutes. Think about how things usually are for you."
    const val frequencyQuestion = "How often?"
    val frequencyAnswers = listOf("Rarely", "A few times a month", "A few times a week", "Every day")
    const val problemQuestion = "Where does it cause problems?"
    const val problemHint = "Pick all that apply, or none."
    val problemAnswers = listOf("Work or study", "Home or family", "Friends or hobbies", "How I feel about myself")
    const val durationQuestion = "How long have you had it?"
    val durationAnswers = listOf("Under 6 months", "Over 6 months", "Since childhood")

    val traits = listOf(
        Trait("A1", "Easily distracted", "How often do sounds, movement or your own thoughts pull you away from what you're doing?", listOf("S10", "S18", "S4")),
        Trait("A2", "Zoning out", "How often do you realise you've lost track of what someone was saying to you?", listOf("S9", "S24", "S1")),
        Trait("A3", "Holding attention", "How often is it hard to keep your attention on a long or boring task, like reading or a lecture?", listOf("S4", "S5", "S18")),
        Trait("A4", "Careless mistakes", "How often do you make small mistakes because you missed a detail?", listOf("S7", "S9", "S4")),
        Trait("A5", "Following instructions", "How often do you lose track of instructions or skip steps partway through?", listOf("S9", "S7", "S1")),
        Trait("A6", "Organization", "How often do your tasks, papers or plans get out of order?", listOf("S8", "S30", "S6")),
        Trait("A7", "Avoiding hard tasks", "How often do you put off starting something that needs a lot of thinking?", listOf("S3", "S5", "S32")),
        Trait("A8", "Losing things", "How often do you misplace things like keys, phone or wallet?", listOf("S6", "S13", "S34")),
        Trait("A9", "Forgetfulness", "How often do you forget appointments, tasks or things you promised?", listOf("S12", "S11", "S1")),
        Trait("B1", "Fidgeting", "How often do you fidget, tap or squirm when you have to sit still?", listOf("S17", "S16")),
        Trait("B2", "Leaving your seat", "How often do you get up or shift around when you're expected to stay seated?", listOf("S16", "S17", "S4")),
        Trait("B3", "Restless inside", "How often do you feel restless or \"wired\" inside, even while sitting still?", listOf("S16", "S18", "S2")),
        Trait("B4", "Hard to relax", "How often is it hard to unwind and simply relax?", listOf("S16", "S18", "S27")),
        Trait("B5", "Always on the go", "How often do you feel you must keep busy, as if a motor won't switch off?", listOf("S31", "S16")),
        Trait("B6", "Talking a lot", "How often do you talk more than you meant to, or overshare?", listOf("S19", "S24")),
        Trait("B7", "Blurting out", "How often do you answer or comment before the other person has finished?", listOf("S19", "S24")),
        Trait("B8", "Interrupting", "How often do you cut into other people's conversations or activities?", listOf("S19", "S24")),
        Trait("B9", "Hard to wait", "How often do you get impatient or irritated when you have to wait your turn?", listOf("S21", "S18")),
        Trait("C1", "Strong emotions", "How often do feelings like anger or frustration rise fast and take long to settle?", listOf("S21", "S22", "S25")),
        Trait("C2", "Rejection sensitivity", "How often does criticism or being left out hurt much more than it seems to hurt others?", listOf("S23", "S24", "S25")),
        Trait("C3", "Social awkwardness", "How often do you feel awkward, \"too much\" or out of step with people?", listOf("S24", "S25")),
        Trait("C4", "Anxiety", "How often do you feel worried or anxious without a clear reason?", listOf("S2", "S31", "S25")),
        Trait("C5", "Self-criticism", "How often do you call yourself lazy, careless or a failure?", listOf("S23", "S32", "S25")),
        Trait("C6", "Overwhelm", "How often do you feel so overwhelmed that you shut down or break down?", listOf("S21", "S2", "S31")),
        Trait("D1", "Time blindness", "How often are you late, or misjudge how long something will take?", listOf("S15", "S11", "S12")),
        Trait("D2", "Deadlines", "How often do you miss deadlines or finish at the very last minute?", listOf("S15", "S3", "S33")),
        Trait("D3", "Hyperfocus", "How often do you get so absorbed that you forget the time, meals or other plans?", listOf("S26", "S11", "S28")),
        Trait("D4", "Sleep", "How often do you struggle to fall asleep or keep a regular sleep schedule?", listOf("S27", "S26")),
        Trait("D5", "Sensory sensitivity", "How often do noise, light, textures or smells bother you more than they bother others?", listOf("S29", "S18")),
        Trait("D6", "Screen pull", "How often does your phone or computer pull you away from what you meant to do?", listOf("S10", "S26")),
        Trait("D7", "Money", "How often do you buy on impulse or pay bills late?", listOf("S14", "S20")),
        Trait("D8", "Eating", "How often do you forget to eat, or eat at chaotic times?", listOf("S28", "S13")),
    )

    // ---------- Strategy library ----------
    val strategies = listOf(
        Strategy("S1", "Thought container", "Keep a notebook or notes app within reach and write every idea or task down at once.", "Paul"),
        Strategy("S2", "Brain dump", "When your head feels full, write out everything on your mind, then pick the next action.", "Gendron"),
        Strategy("S3", "Tiny first step", "Shrink the task to one small start, such as writing only an email's subject line.", "Gendron"),
        Strategy("S4", "Pomodoro", "Work 25 minutes on one task, break 5; after 4 rounds take 30. Adjust the times to suit you.", "Gendron"),
        Strategy("S5", "Body doubling", "Work next to someone, in person or with a \"study with me\" video.", "Gendron"),
        Strategy("S6", "A home for everything", "Give each item one fixed spot, labelled or colour-coded; search room by room.", "Gendron, Paul"),
        Strategy("S7", "Checklists", "Make a reusable checklist for routines like leaving the house or checking work.", "Gendron"),
        Strategy("S8", "Empty your inbox", "Keep few inboxes; take items out one at a time and do anything under 2 minutes at once.", "Paul"),
        Strategy("S9", "Written instructions", "Ask for instructions in writing, or repeat them back and note them down.", "Gendron"),
        Strategy("S10", "Contain distractions", "Put the phone in another room or a basket; use a focus app during work blocks.", "Paul"),
        Strategy("S11", "Loud reminders", "Set reminders that are hard to ignore, or tied to a place; change the sound often.", "Gendron"),
        Strategy("S12", "Calendar everything", "Put every commitment others expect from you on the calendar; assume you'll forget otherwise.", "Paul"),
        Strategy("S13", "Habit stacking", "Attach a new habit to an existing one, like keys on the hook as you walk in.", "Gendron"),
        Strategy("S14", "Automate", "Set bills, savings and regular orders to happen automatically.", "Gendron"),
        Strategy("S15", "See time", "Time your routines once; track deadline progress on a visible chart.", "Gendron"),
        Strategy("S16", "Move on purpose", "Plan movement breaks and choose exercise you enjoy, switching when bored.", "Gendron"),
        Strategy("S17", "Allowed movement", "Use a standing desk or a quiet object to fiddle with so you can stay put.", "Gendron"),
        Strategy("S18", "Music and noise", "Use favourite music or white or brown noise to focus or settle.", "Gendron"),
        Strategy("S19", "Park your point", "Jot down what you want to say so you can wait for your turn.", "Paul (thought containers)"),
        Strategy("S20", "Spending brakes", "Set a fun budget and wait a day before non-essential buys.", "Gendron"),
        Strategy("S21", "Know your triggers", "Learn your early warning signs and step away to rest before you boil over.", "Gendron"),
        Strategy("S22", "Picture tomorrow", "When stuck in a strong feeling, picture an ordinary moment later today in detail.", "Paul"),
        Strategy("S23", "Fix the system, not yourself", "When something fails, ask \"what went wrong?\" instead of \"what's wrong with me?\"", "Paul"),
        Strategy("S24", "Say it plainly", "Explain a trait honestly, such as \"I struggle with time awareness\".", "Gendron"),
        Strategy("S25", "Get support", "Join an ADHD community; consider CBT or a talk with a professional.", "All books"),
        Strategy("S26", "Hyperfocus limits", "Set rules in advance, such as no screens after a set time and no hyperfocus traps in the bedroom.", "Paul"),
        Strategy("S27", "Wind-down routine", "Swap the last hour of screens for reading, drawing or a bath.", "Gendron"),
        Strategy("S28", "Fuel reminders", "Set a \"time to eat\" reminder; keep simple meals in; less caffeine after lunch.", "Gendron"),
        Strategy("S29", "Calm your senses", "Reduce noise, light and smells where you work; use headphones or a quiet room.", "Gendron"),
        Strategy("S30", "Weekly review", "Once a week, clear loose ends, check the calendar and plan; keep it short.", "Paul"),
        Strategy("S31", "Do less", "Drop one commitment you keep only because you \"should\".", "Paul"),
        Strategy("S32", "Find your Why", "Write down why a habit matters to you; use rewards only for one-off tasks.", "Paul"),
        Strategy("S33", "Accountability buddy", "Tell a friend your goal and send them a quick update each time.", "Gendron"),
        Strategy("S34", "Declutter", "Once a month, give away or sell things you don't use.", "Gendron, Paul"),
    )

    val sourceNames = mapOf(
        "Gendron" to "Alice Gendron, The Mini ADHD Coach (2023)",
        "Paul" to "Jaclyn Paul, Order from Chaos (2018)",
        "Newman" to "Jason Newman, ADHD in Adults",
    )

    // ---------- Lifestyle check ----------
    const val lifestyleIntro =
        "Optional, about 1 minute. These answers don't change your results; they only add a note if it may help."
    val lifestyleAnswers = listOf("Never", "Rarely", "Sometimes", "Often", "Always")
    /** "Often" or "Always" adds the gentle note plus S25. */
    const val LIFESTYLE_FLAG_FROM = 3
    val lifestyleQuestions = listOf(
        LifestyleQuestion("L1", "How often do you do risky things for the thrill, such as fast driving or risky bets?"),
        LifestyleQuestion("L2", "How often do you use alcohol or other substances to calm down or cope?"),
        LifestyleQuestion("L3", "How often is it hard to stop a habit like gaming, scrolling or snacking once you start?"),
        LifestyleQuestion("L4", "How often do you skip the physical activity you meant to do?"),
    )
    const val lifestyleNote =
        "Some of your lifestyle answers point to habits that can be hard to steer. That's common alongside ADHD traits, " +
            "and you don't have to sort it out alone. Talking it through with someone you trust or a professional can help."

    // ---------- Results ----------
    val levelWords = listOf("low", "borderline", "mild", "moderate", "marked")
    fun levelSentence(level: Int) = "Your answers suggest ${levelWords[level]} difficulties"
    const val patternInattentive = "Pattern: mostly inattentive"
    const val patternHyperactive = "Pattern: mostly hyperactive-impulsive"
    const val patternCombined = "Pattern: combined"
    const val professionalSuggestion =
        "It could be worth talking to a doctor or psychologist about these results. " +
            "Only a professional can tell you whether this is ADHD."
    const val childhoodNote =
        "ADHD usually starts early in life. Since many of these traits began later for you, " +
            "other causes are worth checking too: stress, anxiety, sleep or thyroid."
    const val resultsDisclaimer = "This is a self-check, not a diagnosis."

    // ---------- Support (safety) ----------
    const val supportTitle = "You don't have to handle this alone"
    const val supportBody =
        "Some of your answers show you're carrying a lot every day. Talking to someone can help, right now if you need it."
    const val supportLineName = "116 123: emotional support line, free, 24/7"
    const val supportLineNumber = "116123"
    const val emergencyName = "112: emergency"
    const val emergencyNumber = "112"
    const val resultsFooter = "Need to talk? 116 123 (free, 24/7). Emergency: 112."

    // ---------- Strategies ----------
    const val strategiesIntro = "Matched to the traits that affect you most. Try one at a time."
    const val startHere = "Start here"

    // ---------- History / reminders ----------
    const val reminderTitle = "Time for your monthly self-check"
    const val reminderBody = "A few minutes to see how things have changed. You can switch this off in Settings."
}
