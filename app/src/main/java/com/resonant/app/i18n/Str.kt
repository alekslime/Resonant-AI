package com.resonant.app.i18n

import java.util.Locale

/**
 * Every interface text that has both languages, written side by side so a missing translation cannot compile.
 * Placeholders are plain %s, filled in order. The Albanian texts are a first draft and need a native speaker's review.
 * Lesson and quiz content is not in here: it stays English until there are Albanian lessons.
 */
enum class Str(val en: String, val sq: String) {
    LANGUAGE_ROW("Language, Gjuha", "Language, Gjuha"),
    LANGUAGE_CHANGED("Language set to %s.", "Gjuha u vendos: %s."),
    ALBANIAN_VOICE_MISSING(
        "The Albanian voice is not installed on this phone, so the language stays English. Install Albanian in the Google Text-to-speech settings.",
        "Zëri shqip nuk është i instaluar në këtë telefon, prandaj gjuha mbetet anglisht. Instalo shqipen te cilësimet e Google Text-to-speech."
    ),

    HOME_CHAT("Chat", "Biseda"),
    HOME_LESSONS("Lessons", "Mësimet"),
    HOME_QUIZ("Quiz", "Kuizi"),
    HOME_PROFILE("Profile", "Profili"),
    HOME_SETTINGS("Settings", "Cilësimet"),
    HOME_QUIT("Quit", "Dil"),
    HOME_EXITING("Exiting Resonant.", "Po dal nga Resonant."),
    HOME_ALREADY("You are already on the Home screen.", "Je tashmë në ekranin kryesor."),
    HOME_WHERE("You are on the Home screen. Currently focused: %s.", "Je në ekranin kryesor. Zgjedhja tani: %s."),
    OPENING("Opening %s.", "Po hap %s."),
    FOCUSED_SUFFIX(", focused", ", e zgjedhur"),

    LESSONS("Lessons", "Mësimet"),
    BACK_HOME("Back to Home.", "Mbrapa te ekrani kryesor."),
    BACK_LESSONS("Back to lessons.", "Mbrapa te mësimet."),
    GRADE("Grade %s", "Klasa %s"),
    MORE_LESSONS("More lessons", "Mësime të tjera"),
    MY_MATERIAL("My material", "Materialet e mia"),
    FROM_YOUR_TEACHER("From your teacher", "Nga mësuesi"),
    COUNT_LESSON_ONE("1 lesson", "1 mësim"),
    COUNT_LESSON_MANY("%s lessons", "%s mësime"),
    COUNT_SUBJECT_ONE("1 subject", "1 lëndë"),
    COUNT_SUBJECT_MANY("%s subjects", "%s lëndë"),
    COUNT_ITEM_ONE("1 item", "1 material"),
    COUNT_ITEM_MANY("%s items", "%s materiale"),
    COUNT_IN("%s in %s", "%s në %s"),
    SHOW_LESSONS("Show lessons", "Shfaq mësimet"),
    SHOW_MATERIAL("Show material", "Shfaq materialet"),
    CONTINUE_LESSON("Continue lesson", "Vazhdo mësimin"),
    PICKER_WHERE("Lessons. Choose a grade. Currently focused: %s", "Mësimet. Zgjidh një klasë. Zgjedhja tani: %s"),
    GROUP_WHERE("%s. Currently focused: %s.", "%s. Zgjedhja tani: %s."),
    NOTHING("nothing", "asgjë"),
    DELETE_BUILT_IN("%s is built in and cannot be deleted.", "%s është e integruar dhe nuk mund të fshihet."),
    DELETE_ASK(
        "Delete %s? Hold the middle again to confirm. Any other touch cancels.",
        "Të fshihet %s? Mbaj shtypur përsëri mesin për ta konfirmuar. Çdo prekje tjetër e anulon."
    ),
    DELETED("Deleted %s.", "U fshi: %s."),
    DELETED_LAST("Deleted %s. No material left. Back to lessons.", "U fshi: %s. Nuk ka më materiale. Mbrapa te mësimet."),
    DELETE_FAILED("I could not delete %s.", "Nuk munda ta fshij: %s."),

    SUBJECT_ENGLISH("English", "Anglisht"),
    SUBJECT_MATH("Math", "Matematikë"),
    SUBJECT_BIOLOGY("Biology", "Biologji"),
    SUBJECT_PHYSICS("Physics", "Fizikë"),
    SUBJECT_CHEMISTRY("Chemistry", "Kimi"),
    SUBJECT_HISTORY("History", "Histori"),
    SUBJECT_GEOGRAPHY("Geography", "Gjeografi"),
    SUBJECT_CIVICS("Civics", "Edukatë qytetare"),
    SUBJECT_MUSIC("Music", "Muzikë"),
    SUBJECT_COMPUTER_SCIENCE("Computer science", "Informatikë"),

    MODE_MANUAL_LABEL("MANUAL", "MANUAL"),
    MODE_AUTO_LABEL("AUTO", "AUTOMATIK"),
    MODE_MANUAL_SPOKEN(
        "Manual. You tap the center of the screen to hear each sentence.",
        "Manual. Prek mesin e ekranit për të dëgjuar çdo fjali."
    ),
    MODE_AUTO_SPOKEN(
        "Auto. The lesson plays straight through on its own.",
        "Automatik. Mësimi luhet vetë nga fillimi në fund."
    ),
    MODE_ASK(
        "How do you want to go through this lesson? Swipe up or down to choose, then tap the center.",
        "Si dëshiron ta ndjekësh këtë mësim? Rrëshqit lart ose poshtë për të zgjedhur, pastaj prek mesin."
    ),
    MODE_WHERE("Choose Manual or Auto. Currently focused: %s.", "Zgjidh manual ose automatik. Zgjedhja tani: %s."),
    MODE_WORD_MANUAL("Manual", "manual"),
    MODE_WORD_AUTO("Auto", "automatik"),

    LESSON_HINT(
        "Tap the left edge to pause, double-tap it to repeat, swipe right for the next section, pinch with two fingers to change the text size, or hold three fingers to hear where you are.",
        "Prek skajin e majtë për pauzë, prek dy herë për të përsëritur, rrëshqit djathtas për seksionin tjetër, bashko dy gishtat për të ndryshuar madhësinë e tekstit, ose mbaj tre gishta shtypur për të dëgjuar ku je."
    ),
    LESSON_FINISHED_SAY(
        "Lesson finished. Long press the right edge to go back.",
        "Mësimi mbaroi. Mbaj shtypur skajin e djathtë për t'u kthyer mbrapa."
    ),
    LESSON_RETURN("Back to the lesson.", "Po kthehesh te mësimi."),
    LESSON_AUTO_SAY("Auto. The lesson will play on its own.", "Automatik. Mësimi do të luhet vetë."),
    LESSON_MANUAL_SAY(
        "Manual. Tap the center of the screen to hear the next sentence.",
        "Manual. Prek mesin e ekranit për të dëgjuar fjalinë tjetër."
    ),
    LESSON_END(
        "End of the lesson. Long press the right edge to go back.",
        "Fundi i mësimit. Mbaj shtypur skajin e djathtë për t'u kthyer mbrapa."
    ),
    LESSON_WHERE(
        "You are in %s, section %s of %s. %s mode. Audio is %s at %s. Text size %s percent.",
        "Je te %s, seksioni %s nga %s. Modaliteti: %s. Zëri: %s, shpejtësia %s. Madhësia e tekstit: %s përqind."
    ),
    AUDIO_PAUSED("paused", "në pauzë"),
    AUDIO_PLAYING("playing", "duke luajtur"),
    LESSON_DONE_TITLE("Lesson finished", "Mësimi mbaroi"),
    LESSON_DONE_HINT("Long press the right edge to go back.", "Mbaj shtypur skajin e djathtë për t'u kthyer mbrapa."),

    OFFLINE_PREFACE(
        "I can't reach the AI server, so this is from the lesson.",
        "Nuk arrij serverin e inteligjencës artificiale, ndaj kjo është nga mësimi."
    ),
    OFFLINE_NO_LESSON(
        "I can't reach the AI server, and I don't have a lesson on that.",
        "Nuk arrij serverin e inteligjencës artificiale dhe nuk kam mësim për këtë."
    ),
    OFFLINE_TRY_NONE("There are no lessons to answer from yet.", "Ende nuk ka mësime nga të cilat të përgjigjem."),
    OFFLINE_TRY_ONE("Try asking about %s.", "Provo të pyesësh për %s."),
    OFFLINE_TRY_LIST("Try asking about %s or %s.", "Provo të pyesësh për %s ose %s."),
    OFFLINE_TRY_MANY(
        "Try asking about %s, or any other lesson in the list.",
        "Provo të pyesësh për %s, ose për çdo mësim tjetër në listë."
    ),

    QUIZZES("Quizzes", "Kuizet"),
    QUIZ_HEADLINE("Test what you know.", "Provo çfarë di."),
    QUIZ_NOT_STARTED("Not started", "Nuk ka filluar"),
    QUIZ_READY("Ready to continue", "Gati për të vazhduar"),
    QUIZ_COMPLETED("Completed", "Përfunduar"),
    QUIZ_BTN_START("Start quiz", "Fillo kuizin"),
    QUIZ_BTN_CONTINUE("Continue quiz", "Vazhdo kuizin"),
    QUIZ_BTN_REVIEW("Review answers", "Rishiko përgjigjet"),
    QUIZ_CARD(
        "%s. %s. %s questions. %s. %s percent complete.",
        "%s. %s. %s pyetje. %s. %s përqind e përfunduar."
    ),
    QUIZ_FOCUSED(" Focused.", " E zgjedhur."),
    QUIZ_BROWSER_WHERE(
        "Quizzes. %s of %s completed. Currently focused: %s. %s.",
        "Kuizet. %s nga %s të përfunduara. Zgjedhja tani: %s. %s."
    ),
    QUIZ_OPTION("Option %s. %s.", "Opsioni %s. %s."),
    QUIZ_BACK("Back to the quiz.", "Kthehesh te kuizi."),
    QUIZ_NONE_SELECTED(
        "No option selected. Swipe up or down to browse, then tap to select.",
        "Nuk është zgjedhur asnjë opsion. Rrëshqit lart ose poshtë për të shfletuar, pastaj prek për të zgjedhur."
    ),
    QUIZ_CORRECT_SAY("Correct. %s", "Saktë. %s"),
    QUIZ_INCORRECT_SAY("Incorrect. %s", "Gabim. %s"),
    QUIZ_HINT(
        "Swipe down to hear the next answer, tap the middle to choose it, swipe right to submit, or hold three fingers to hear where you are.",
        "Rrëshqit poshtë për të dëgjuar përgjigjen tjetër, prek mesin për ta zgjedhur, rrëshqit djathtas për ta dërguar, ose mbaj tre gishta shtypur për të dëgjuar ku je."
    ),
    QUIZ_OPTION_SELECTED("Option %s selected. Swipe right to submit.", "U zgjodh opsioni %s. Rrëshqit djathtas për ta dërguar."),
    QUIZ_LEAVING("Leaving the quiz. Back to Quizzes.", "Po del nga kuizi. Mbrapa te kuizet."),
    QUIZ_SUBMITTED_CORRECT("Submitted. Correct. Swipe up to continue.", "U dërgua. Saktë. Rrëshqit lart për të vazhduar."),
    QUIZ_SUBMITTED_INCORRECT("Submitted. Incorrect. Swipe up to continue.", "U dërgua. Gabim. Rrëshqit lart për të vazhduar."),
    QUIZ_STATUS_NONE(
        "No option selected. Swipe up or down to browse, tap to select, swipe right to submit.",
        "Nuk është zgjedhur asnjë opsion. Rrëshqit lart ose poshtë për të shfletuar, prek për të zgjedhur, rrëshqit djathtas për ta dërguar."
    ),
    QUIZ_WHERE("Quiz, question %s of %s. %s", "Kuiz, pyetja %s nga %s. %s"),
    QUIZ_WORD_CORRECT("Correct", "Saktë"),
    QUIZ_WORD_INCORRECT("Incorrect", "Gabim"),
    QUIZ_SWIPE_UP("Swipe up to see options", "Rrëshqit lart për të parë opsionet"),

    RES_MISSED_INSTR(
        "%s missed. Tap the right edge to retry those, or tap center to return home.",
        "%s të gabuara. Prek skajin e djathtë për t'i provuar përsëri, ose prek mesin për t'u kthyer në fillim."
    ),
    RES_RETURN("Tap to return home.", "Prek për t'u kthyer në fillim."),
    RES_SCORED("You scored %s out of %s. %s", "Ke marrë %s nga %s. %s"),
    RES_PERFECT("Perfect score!", "Rezultat i përsosur!"),
    RES_GREAT("Great work.", "Punë e shkëlqyer."),
    RES_GOOD("Good effort.", "Përpjekje e mirë."),
    RES_KEEP("Keep practicing.", "Vazhdo të ushtrohesh."),
    RES_RETRYING_ONE("Retrying 1 missed question.", "Po provohet përsëri 1 pyetje e gabuar."),
    RES_RETRYING_MANY("Retrying %s missed questions.", "Po provohen përsëri %s pyetje të gabuara."),
    RES_TITLE("Results", "Rezultatet"),
    RES_SUBTITLE("%s of %s correct", "%s nga %s saktë"),
    RES_BACK_QUIZZES("Back to quizzes.", "Mbrapa te kuizet."),
    RES_RETRY_BTN("Retry %s missed", "Provo përsëri %s të gabuara"),
    RES_BACK_BTN("Back to quizzes", "Mbrapa te kuizet"),
    RES_WHERE("Quiz Results. You scored %s out of %s. %s", "Rezultatet e kuizit. Ke marrë %s nga %s. %s"),
    RES_HINT_RETRY(
        "Tap the right edge to retry the %s missed, or the center to go back.",
        "Prek skajin e djathtë për të provuar përsëri %s e gabuara, ose mesin për t'u kthyer."
    ),
    RES_HINT_BACK("Tap anywhere to go back.", "Prek kudo për t'u kthyer.");

    fun text(language: UiLanguage): String = if (language == UiLanguage.SQ) sq else en

    fun format(language: UiLanguage, vararg args: Any): String =
        if (args.isEmpty()) text(language) else String.format(Locale.ROOT, text(language), *args)
}
