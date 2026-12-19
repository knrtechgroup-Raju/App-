package com.example.data

import java.text.NumberFormat
import java.util.Locale

sealed interface VoiceCommandAction {
    data class Navigate(val destination: AppDestination) : VoiceCommandAction
    data object StartWalkGps : VoiceCommandAction
    data object PauseWalkGps : VoiceCommandAction
    data object ResumeWalkGps : VoiceCommandAction
    data object StopWalkGps : VoiceCommandAction
    data class LogWater(val glasses: Int) : VoiceCommandAction
    data class AddSteps(val steps: Int) : VoiceCommandAction
    data object TriggerSos : VoiceCommandAction
    data object ShareLiveLocation : VoiceCommandAction
    data object ReadDailyStatus : VoiceCommandAction
    data class SwitchLanguage(val language: AppLanguage) : VoiceCommandAction
    data object GoBackHome : VoiceCommandAction
    data class AskGeminiAi(val prompt: String) : VoiceCommandAction
}

data class VoiceCommandResult(
    val action: VoiceCommandAction,
    val titleLabel: String,
    val spokenReply: String,
    val isNavigationOrInstant: Boolean
)

data class VoiceCommandHint(
    val spokenSample: String,
    val teluguLabel: String,
    val category: String
)

object VoiceCommandRouter {

    private val NUMBER_REGEX = Regex("\\b(\\d{1,5})\\b")

    val quickVoiceHints: List<VoiceCommandHint> = listOf(
        VoiceCommandHint("Start Walk", "వాక్ స్టార్ట్ చేయి", "Walk"),
        VoiceCommandHint("Add 1 Water", "నీరు యాడ్ చేయి", "Health"),
        VoiceCommandHint("Add 500 Steps", "500 అడుగులు యాడ్", "Walk"),
        VoiceCommandHint("My Status", "నా స్టేటస్ చెప్పు", "Status"),
        VoiceCommandHint("Medicine Reminder", "మందులు ఓపెన్ చేయి", "Health"),
        VoiceCommandHint("Insurance Plans", "బీమా ప్లాన్స్", "Plans"),
        VoiceCommandHint("Rewards", "రివార్డ్స్ ఓపెన్", "Rewards"),
        VoiceCommandHint("Health Tips", "ఆరోగ్య చిట్కాలు", "Health"),
        VoiceCommandHint("Family Safety", "కుటుంబ రక్షణ", "Safety"),
        VoiceCommandHint("Kids Guard", "పిల్లల రక్షణ", "Safety"),
        VoiceCommandHint("Share Location", "లొకేషన్ పంపు", "Safety"),
        VoiceCommandHint("Emergency SOS", "SOS అలర్ట్", "SOS")
    )

    val commandDirectory: List<Pair<String, List<String>>> = listOf(
        "Live Walk & Steps" to listOf(
            "\"Start walk\" / \"వాక్ స్టార్ట్ చేయి\"",
            "\"Pause walk\" / \"నడక ఆపు\"",
            "\"Resume walk\" / \"నడక కొనసాగించు\"",
            "\"Stop walk\" / \"వాక్ ఆపివేయి\"",
            "\"Add 500 steps\" / \"500 అడుగులు యాడ్ చేయి\""
        ),
        "Health & Wellness" to listOf(
            "\"Add water\" / \"నీరు యాడ్ చేయి\"",
            "\"Open medicine\" / \"మందులు ఓపెన్ చేయి\"",
            "\"Open water tracker\" / \"వాటర్ ట్రాకర్\"",
            "\"Open sleep tracker\" / \"నిద్ర ట్రాకర్\"",
            "\"Open BP sugar\" / \"బీపీ షుగర్\"",
            "\"Open BMI\" / \"బీఎంఐ\"",
            "\"Open breathing\" / \"శ్వాస / ధ్యానం\"",
            "\"Open food diet\" / \"ఆహారం / డైట్\"",
            "\"Open health tips\" / \"ఆరోగ్య చిట్కాలు\"",
            "\"Open daily quiz\" / \"క్విజ్\""
        ),
        "Safety & SOS" to listOf(
            "\"Emergency SOS\" / \"రక్షించండి\"",
            "\"Share location\" / \"లొకేషన్ పంపు\"",
            "\"Open family\" / \"కుటుంబం\"",
            "\"Open kids guard\" / \"పిల్లల రక్షణ\"",
            "\"Emergency contacts\" / \"కాంటాక్ట్స్\"",
            "\"Nearby police / hospital\" / \"పోలీస్ / ఆసుపత్రి\"",
            "\"Fall detection\" / \"ఫాల్ డిటెక్షన్\""
        ),
        "Insurance, Rewards & App" to listOf(
            "\"Open insurance\" / \"బీమా ప్లాన్స్\"",
            "\"Open rewards\" / \"రివార్డ్స్ / కాయిన్స్\"",
            "\"Open leaderboard\" / \"ర్యాంక్ / లీడర్‌బోర్డ్\"",
            "\"Open challenges\" / \"ఛాలెంజెస్\"",
            "\"Open smartwatch\" / \"స్మార్ట్ వాచ్\"",
            "\"Open profile\" / \"ప్రొఫైల్\"",
            "\"Open settings\" / \"సెట్టింగ్స్\"",
            "\"My status\" / \"నా స్టేటస్ చెప్పు\"",
            "\"Switch to Telugu / English\"",
            "\"Go home\" / \"హోమ్\""
        )
    )

    fun parse(
        rawTranscript: String,
        todaySteps: Int,
        stepGoal: Int,
        waterGlasses: Int,
        waterGoal: Int,
        coins: Int
    ): VoiceCommandResult {
        val original = rawTranscript.trim()
        val text = original.lowercase(Locale.ROOT)
        val numFmt = NumberFormat.getIntegerInstance(Locale("en", "IN"))

        fun matchesAny(vararg keywords: String): Boolean =
            keywords.any { kw -> text.contains(kw) }

        fun isQuestionLike(): Boolean =
            matchesAny(
                "what should", "why ", "how ", "explain", "suggest", "plan for",
                "em cheyali", "ela ", "enduku", "ఏమి", "ఎలా", "ఎందుకు", "చెప్పండి"
            ) && !matchesAny("my status", "my steps", "steps entha", "status cheppu", "అడుగులు ఎన్ని", "నీరు ఎన్ని", "కాయిన్స్ ఎన్ని")

        // 1. Emergency SOS (highest priority)
        if (matchesAny("sos", "emergency alert", "help me", "bachao", "danger", "రక్షించండి", "అత్యవసర", "ఎస్ఓఎస్", "కాపాడండి")) {
            return VoiceCommandResult(
                action = VoiceCommandAction.TriggerSos,
                titleLabel = "Triggering Emergency SOS",
                spokenReply = "Emergency SOS trigger చేస్తున్నాను. మీ కుటుంబానికి అలర్ట్ పంపుతున్నాను.",
                isNavigationOrInstant = true
            )
        }

        // 2. Live status readout
        if (matchesAny(
                "my status", "daily status", "status cheppu", "how many steps", "my steps",
                "steps entha", "step count", "my coins", "coins entha", "how many coins",
                "na steps", "na status", "నా స్టేటస్", "అడుగులు ఎన్ని", "కాయిన్స్ ఎన్ని", "నీరు ఎన్ని"
            )
        ) {
            val statusReply = "ఈరోజు మీరు ${numFmt.format(todaySteps)} అడుగులు నడిచారు (లక్ష్యం ${numFmt.format(stepGoal)}). " +
                "నీరు $waterGlasses బై $waterGoal గ్లాసులు. మీ దగ్గర ${numFmt.format(coins)} కాయిన్స్ ఉన్నాయి."
            return VoiceCommandResult(
                action = VoiceCommandAction.ReadDailyStatus,
                titleLabel = "${numFmt.format(todaySteps)} Steps • $waterGlasses/$waterGoal Water • ${numFmt.format(coins)} Coins",
                spokenReply = statusReply,
                isNavigationOrInstant = true
            )
        }

        // 3. Share Live Location
        if (matchesAny("share location", "send location", "location pampu", "location share", "లొకేషన్ పంపు", "లొకేషన్ షేర్")) {
            return VoiceCommandResult(
                action = VoiceCommandAction.ShareLiveLocation,
                titleLabel = "Sharing Live Location",
                spokenReply = "మీ లైవ్ లొకేషన్ షేర్ చేస్తున్నాను.",
                isNavigationOrInstant = true
            )
        }

        // 4. Water Logging (instant +N glasses)
        val wantsWaterAction = matchesAny("add water", "log water", "drink water", "drank water", "glass water", "neellu add", "neeru add", "neellu taga", "నీరు యాడ్", "నీళ్లు యాడ్", "నీళ్లు తాగాను", "నీరు తాగాను", "గ్లాస్ నీరు")
        if (wantsWaterAction && !matchesAny("open", "show", "tracker", "ఓపెన్", "చూపించు")) {
            val amount = NUMBER_REGEX.find(text)?.groupValues?.get(1)?.toIntOrNull()?.coerceIn(1, 5) ?: 1
            return VoiceCommandResult(
                action = VoiceCommandAction.LogWater(amount),
                titleLabel = "+$amount Glass${if (amount > 1) "es" else ""} Water Logged",
                spokenReply = "$amount గ్లాస్ నీరు యాడ్ చేశాను. ఆరోగ్యంగా ఉండండి!",
                isNavigationOrInstant = true
            )
        }

        // 5. Add Steps directly
        val wantsStepsAction = matchesAny("add step", "steps add", "log step", "అడుగులు యాడ్", "స్టెప్స్ యాడ్")
        if (wantsStepsAction) {
            val amount = NUMBER_REGEX.find(text)?.groupValues?.get(1)?.toIntOrNull()?.coerceIn(50, 10000) ?: 500
            return VoiceCommandResult(
                action = VoiceCommandAction.AddSteps(amount),
                titleLabel = "+${numFmt.format(amount)} Steps Added",
                spokenReply = "$amount అడుగులు యాడ్ చేశాను. సూపర్!",
                isNavigationOrInstant = true
            )
        }

        // 6. Live Walk GPS Controls
        if (matchesAny("pause walk", "pause run", "pause gps", "నడక ఆపు", "పాజ్")) {
            return VoiceCommandResult(
                action = VoiceCommandAction.PauseWalkGps,
                titleLabel = "Pausing Walk Session",
                spokenReply = "మీ వాక్ సెషన్ పాజ్ చేశాను.",
                isNavigationOrInstant = true
            )
        }
        if (matchesAny("resume walk", "continue walk", "resume run", "నడక కొనసాగించు", "రిజ్యూమ్")) {
            return VoiceCommandResult(
                action = VoiceCommandAction.ResumeWalkGps,
                titleLabel = "Resuming Walk Session",
                spokenReply = "మీ వాక్ సెషన్ మళ్లీ మొదలైంది.",
                isNavigationOrInstant = true
            )
        }
        if (matchesAny("stop walk", "end walk", "stop run", "stop gps", "finish walk", "వాక్ ఆపు", "వాక్ ఆపివేయి", "ఆపివేయి")) {
            return VoiceCommandResult(
                action = VoiceCommandAction.StopWalkGps,
                titleLabel = "Stopping Walk Session",
                spokenReply = "మీ వాక్ సెషన్ పూర్తి అయింది. సేవ్ చేస్తున్నాను.",
                isNavigationOrInstant = true
            )
        }
        if (matchesAny("start walk", "start run", "begin walk", "go for a walk", "walk start", "nadaka start", "nadaka prarambhinchu", "వాక్ స్టార్ట్", "నడక స్టార్ట్", "నడక మొదలు", "నడవాలి")) {
            return VoiceCommandResult(
                action = VoiceCommandAction.StartWalkGps,
                titleLabel = "Starting Live GPS Walk",
                spokenReply = "లైవ్ జీపీఎస్ వాక్ స్టార్ట్ చేస్తున్నాను. సురక్షితంగా నడవండి!",
                isNavigationOrInstant = true
            )
        }

        // 7. Language Switching
        if (matchesAny("switch to telugu", "telugu mode", "telugu language", "తెలుగులో", "తెలుగు భాష")) {
            return VoiceCommandResult(
                action = VoiceCommandAction.SwitchLanguage(AppLanguage.TELUGU),
                titleLabel = "Language: Telugu (తెలుగు)",
                spokenReply = "భాషను తెలుగుకు మార్చాను.",
                isNavigationOrInstant = true
            )
        }
        if (matchesAny("switch to english", "english mode", "english language", "ఇంగ్లీష్")) {
            return VoiceCommandResult(
                action = VoiceCommandAction.SwitchLanguage(AppLanguage.ENGLISH),
                titleLabel = "Language: English",
                spokenReply = "App language switched to English.",
                isNavigationOrInstant = true
            )
        }
        if (matchesAny("switch to mix", "mix mode", "tenglish")) {
            return VoiceCommandResult(
                action = VoiceCommandAction.SwitchLanguage(AppLanguage.MIX),
                titleLabel = "Language: Telugu + English Mix",
                spokenReply = "Telugu plus English mix mode set chesanu.",
                isNavigationOrInstant = true
            )
        }

        // 8. Pure navigation commands (skip if clearly a question for Gemini AI)
        if (!isQuestionLike()) {
            val navMatch: Pair<AppDestination, Pair<String, String>>? = when {
                matchesAny("go back", "previous screen", "venakki", "వెనక్కి", "home", "హోమ్", "ఇంటికి", "dashboard") ->
                    AppDestination.WalkAndRun to ("Opening Home" to "హోమ్ స్క్రీన్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("live gps", "gps tracker", "walk tracker", "track walk", "map", "వాక్ ట్రాకర్", "మ్యాప్", "జీపీఎస్") ->
                    AppDestination.LiveGpsTracker to ("Opening Live Walk Tracker" to "లైవ్ వాక్ ట్రాకర్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("medicine", "medication", "tablet", "pill", "dose", "mandulu", "మందులు", "టాబ్లెట్", "మెడిసిన్") ->
                    AppDestination.MedicationReminder to ("Opening Medicine Reminder" to "మందుల రిమైండర్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("water tracker", "water", "hydration", "neellu", "neeru", "వాటర్", "నీరు", "నీళ్లు") ->
                    AppDestination.WaterTracker to ("Opening Water Tracker" to "వాటర్ ట్రాకర్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("sleep", "nidra", "నిద్ర") ->
                    AppDestination.SleepTracker to ("Opening Sleep Tracker" to "స్లీప్ ట్రాకర్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("bp", "sugar", "blood pressure", "diabetes", "బీపీ", "షుగర్") ->
                    AppDestination.BpSugarTracker to ("Opening BP & Sugar Tracker" to "బీపీ మరియు షుగర్ ట్రాకర్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("bmi", "body mass", "weight check", "బీఎంఐ", "బరువు") ->
                    AppDestination.BmiCalculator to ("Opening BMI Calculator" to "బీఎంఐ కాలిక్యులేటర్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("breath", "meditat", "calm", "stress", "pranayam", "శ్వాస", "ధ్యానం") ->
                    AppDestination.Breathing to ("Opening Breathing & Calm" to "శ్వాస మరియు ధ్యానం స్క్రీన్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("food", "diet", "nutrition", "meal", "calorie", "ఆహారం", "డైట్", "భోజనం") ->
                    AppDestination.FoodDiet to ("Opening Food & Diet" to "ఆహారం మరియు డైట్ ప్లాన్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("health tip", "tips", "wellness tip", "చిట్కాలు", "ఆరోగ్య చిట్కాలు") ->
                    AppDestination.HealthTips to ("Opening Health Tips" to "ఆరోగ్య చిట్కాలు ఓపెన్ చేస్తున్నాను.")

                matchesAny("quiz", "daily quiz", "క్విజ్") ->
                    AppDestination.DailyQuiz to ("Opening Daily Quiz" to "రోజువారీ క్విజ్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("insurance", "tata aia", "policy", "term plan", "beema", "bima", "బీమా", "ఇన్సూరెన్స్") ->
                    AppDestination.InsurancePlans to ("Opening TATA AIA Insurance" to "టాటా AIA బీమా ప్లాన్స్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("reward", "coin", "voucher", "redeem", "gift", "రివార్డ్స్", "కాయిన్స్", "బహుమతి") ->
                    AppDestination.Reward to ("Opening Rewards" to "రివార్డ్స్ స్క్రీన్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("leaderboard", "rank", "top walk", "ర్యాంక్", "లీడర్") ->
                    AppDestination.Leaderboard to ("Opening Leaderboard" to "లీడర్‌బోర్డ్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("event", "marathon", "challenge", "ఛాలెంజ్", "ఈవెంట్") ->
                    AppDestination.ChallengeEvents to ("Opening Challenge Events" to "ఛాలెంజ్ ఈవెంట్స్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("refer", "invite", "రిఫర్", "ఆహ్వానించు") ->
                    AppDestination.ReferEarn to ("Opening Refer & Earn" to "రిఫర్ అండ్ ఎర్న్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("chat check", "whatsapp check", "message check", "చాట్ చెక్") ->
                    AppDestination.KidsGuardChatCheck to ("Opening Kids Chat Guard" to "కిడ్స్ చాట్ గార్డ్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("parental", "kids guard", "child", "apps control", "kid", "పిల్లల", "పేరెంటల్") ->
                    AppDestination.ParentalControl to ("Opening Kids Guard" to "పిల్లల రక్షణ కంట్రోల్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("fall", "crash", "accident", "ఫాల్", "ప్రమాదం") ->
                    AppDestination.FallCrashDetection to ("Opening Fall & Crash Safety" to "ఫాల్ మరియు క్రాష్ డిటెక్షన్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("police", "ambulance", "hospital", "nearby help", "helpline", "ts", "ap", "పోలీస్", "అంబులెన్స్", "ఆసుపత్రి") ->
                    AppDestination.TsApEmergencyDirectory to ("Opening TS & AP Emergency Help" to "పోలీస్, అంబులెన్స్ మరియు ఆసుపత్రి సహాయం ఓపెన్ చేస్తున్నాను.")

                matchesAny("emergency contact", "contacts", "కాంటాక్ట్స్", "నెంబర్లు") ->
                    AppDestination.EmergencyContacts to ("Opening Emergency Contacts" to "ఎమర్జెన్సీ కాంటాక్ట్స్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("family", "group", "kutumbam", "కుటుంబం", "కుటుంబ రక్షణ", "ఫ్యామిలీ") ->
                    AppDestination.FamilyGroup to ("Opening Family Safety Group" to "కుటుంబ రక్షణ గ్రూప్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("watch", "smartwatch", "bluetooth", "boat", "noise", "fitbit", "వాచ్", "స్మార్ట్ వాచ్") ->
                    AppDestination.SmartWatchConnect to ("Opening Smart Watch Connect" to "స్మార్ట్ వాచ్ కనెక్ట్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("premium", "upgrade", "subscription", "ప్రీమియం", "అప్‌గ్రేడ్") ->
                    AppDestination.Upgrade to ("Opening Premium Upgrade" to "ప్రీమియం ప్లాన్స్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("settings", "setting", "సెట్టింగ్స్") ->
                    AppDestination.Settings to ("Opening Settings" to "సెట్టింగ్స్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("profile", "account", "my account", "ప్రొఫైల్", "అకౌంట్") ->
                    AppDestination.Account to ("Opening Profile" to "మీ ప్రొఫైల్ ఓపెన్ చేస్తున్నాను.")

                matchesAny("gemini", "ai agent", "assistant", "voice screen", "ఏఐ", "అసిస్టెంట్") ->
                    AppDestination.VoiceControl to ("Opening Gemini AI Agent" to "జెమినీ ఏఐ అసిస్టెంట్ ఓపెన్ చేస్తున్నాను.")

                else -> null
            }

            if (navMatch != null) {
                return VoiceCommandResult(
                    action = VoiceCommandAction.Navigate(navMatch.first),
                    titleLabel = navMatch.second.first,
                    spokenReply = navMatch.second.second,
                    isNavigationOrInstant = true
                )
            }
        }

        // 9. Conversational fallback -> Ask Gemini AI
        return VoiceCommandResult(
            action = VoiceCommandAction.AskGeminiAi(original),
            titleLabel = "Asking Gemini AI...",
            spokenReply = "మీ ప్రశ్నను జెమినీ ఏఐని అడుగుతున్నాను.",
            isNavigationOrInstant = false
        )
    }
}
