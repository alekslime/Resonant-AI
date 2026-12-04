package com.resonant.app.ui.nav

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import com.resonant.app.core.LocalAudioManager
import com.resonant.app.i18n.ActiveLanguage
import com.resonant.app.i18n.UiLanguage
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.resonant.app.content.LessonData
import com.resonant.app.content.LessonLibrary
import com.resonant.app.content.MaterialStore
import com.resonant.app.content.GeneratedQuizStore
import com.resonant.app.content.QuizData
import com.resonant.app.content.QuizProgressStore
import com.resonant.app.content.QuizQuestion
import com.resonant.app.content.QuizSet
import com.resonant.app.ui.chat.ChatScreen
import com.resonant.app.ResonantApp
import com.resonant.app.ui.home.HomeScreen
import com.resonant.app.ui.home.ROUTE_EXIT
import com.resonant.app.ui.onboarding.OnboardingScreen
import com.resonant.app.ui.onboarding.SetupScreen
import com.resonant.app.ui.profile.ProfileScreen
import com.resonant.app.ui.lessons.LessonGroupsScreen
import com.resonant.app.ui.lessons.LessonModeScreen
import com.resonant.app.ui.lessons.LessonScreen
import com.resonant.app.ui.lessons.LessonsScreen
import com.resonant.app.ui.quiz.QuizBrowserScreen
import com.resonant.app.ui.quiz.QuizResultsScreen
import com.resonant.app.ui.quiz.QuizScreen
import com.resonant.app.ui.settings.DebugScreen
import com.resonant.app.ui.settings.NameSetupScreen
import com.resonant.app.ui.settings.ClassSetupScreen
import com.resonant.app.content.TeacherLessons
import com.resonant.app.content.TeacherSync
import com.resonant.app.ui.settings.ServerSetupScreen
import com.resonant.app.ui.settings.SettingsScreen
import com.resonant.app.ui.theme.ActiveMotion

object Routes {
    const val HOME = "home"
    const val LESSONS = "lessons"
    const val LESSON_GROUP = "lessons/{group}"
    const val LESSON_MODE = "lesson_mode/{lessonId}"
    const val LESSON = "lesson/{lessonId}?auto={auto}"
    const val QUIZ_BROWSER = "quiz_browser"
    // Item 2: a second quiz destination, played out with whatever QuizSet the
    // results screen just built from the missed questions. A route of its own
    // rather than a param on QUIZ, so the Home > Quiz entry point never has to
    // know or care that retries exist.
    const val QUIZ_REVIEW = "quiz_review"
    // Carries only correct/total, same as before. The missed QuizQuestion list
    // itself can't ride along in a route string, so it's kept as plain
    // in-memory state in ResonantNavHost instead (see lastMissed below) — the
    // same pattern the QUIZ route already uses to hand a whole QuizSet to
    // QuizScreen without threading it through arguments.
    const val QUIZ_RESULTS = "quiz_results/{correct}/{total}"
    const val CHAT = "chat"
    const val SETTINGS = "settings"
    const val DEBUG = "debug"
    const val SERVER_SETUP = "server_setup"
    const val NAME_SETUP = "name_setup"
    const val CLASS_SETUP = "class_setup"
    const val ONBOARDING = "onboarding"
    const val SETUP = "setup"
    const val PROFILE = "profile"

    fun lessonGroup(group: String) = "lessons/$group"
    fun lessonMode(id: String) = "lesson_mode/$id"
    fun lesson(id: String, auto: Boolean) = "lesson/$id?auto=$auto"
    fun quizResults(correct: Int, total: Int) = "quiz_results/$correct/$total"
}

private const val SCREEN_FADE_MS = 250

@Composable
fun ResonantNavHost(startDestination: String = Routes.HOME) {
    val navController = rememberNavController()
    val container = (LocalContext.current.applicationContext as ResonantApp).container
    val prefs = container.prefs
    val audio = LocalAudioManager.current

    // One second of listening counts whenever speech is actually playing (not paused, unless it is an announcement).
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            val announcing = audio.isAnnouncing.value
            if ((audio.isSpeaking.value || announcing) && (!audio.isPaused.value || announcing)) container.activity.tick()
        }
    }

    // Item 2: which questions were missed on the last quiz round (QUIZ or
    // QUIZ_REVIEW), read by QUIZ_RESULTS to decide whether to offer a retry,
    // and by QUIZ_REVIEW to know what to play. Nav-host-scoped state, the same
    // way QUIZ already hands QuizScreen a whole QuizSet without a route arg —
    // a list of QuizQuestion has nowhere to go in a route string.
    var lastMissed by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }

    // Single definition of "back". Pops one entry; if this is the root there is
    // nothing to pop, so we land on Home rather than dropping out of the app.
    val goBack: () -> Unit = {
        if (!navController.popBackStack()) {
            navController.navigate(Routes.HOME) {
                popUpTo(Routes.HOME) { inclusive = true }
            }
        }
    }

    // Short fade, no sliding. The screen that arrives fades in over the old one, and a screen that
    // is left by Back fades out over the one under it, so the window behind never shows through.
    // Read at each navigation, so Reduce motion applies at once (0 ms = a plain cut).
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            fadeIn(tween(ActiveMotion.ms(SCREEN_FADE_MS))) +
                scaleIn(
                    animationSpec = tween(ActiveMotion.ms(SCREEN_FADE_MS), easing = FastOutSlowInEasing),
                    initialScale = if (ActiveMotion.reduce) 1f else 0.96f
                )
        },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = {
            fadeOut(tween(ActiveMotion.ms(SCREEN_FADE_MS))) +
                scaleOut(
                    animationSpec = tween(ActiveMotion.ms(SCREEN_FADE_MS), easing = FastOutSlowInEasing),
                    targetScale = if (ActiveMotion.reduce) 1f else 0.96f
                )
        }
    ) {
        composable(Routes.SETUP) {
            SetupScreen(onFinished = {
                prefs.setupComplete = true
                // Replace the setup, so nothing can go Back into it.
                navController.navigate(Routes.ONBOARDING) {
                    popUpTo(Routes.SETUP) { inclusive = true }
                }
            })
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onFinished = {
                prefs.onboardingComplete = true
                // Clear the whole stack, not just this entry. On first launch the tutorial
                // is the only thing on it; when replayed from Settings, popping only the
                // tutorial would leave Home -> Settings -> Home behind.
                navController.navigate(Routes.HOME) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            })
        }
        composable(Routes.HOME) {
            // "Exit" is a menu item, not a destination — it closes the activity.
            // The spoken confirmation is already playing when we get here, so the
            // finish is deferred by a beat to let it land.
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            HomeScreen(onNavigate = { route ->
                if (route == ROUTE_EXIT) {
                    scope.launch {
                        delay(900)
                        context.findActivity()?.finish()
                    }
                } else if (route == "quiz") {
                    navController.navigate(Routes.QUIZ_BROWSER)
                } else {
                    navController.navigate(route)
                }
            })
        }
        composable(Routes.LESSONS) {
            LessonGroupsScreen(
                onOpenGroup = { group -> navController.navigate(Routes.lessonGroup(group)) },
                onBack = goBack,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(
            Routes.LESSON_GROUP,
            arguments = listOf(navArgument("group") { type = NavType.StringType })
        ) { backStackEntry ->
            LessonsScreen(
                group = backStackEntry.arguments?.getString("group") ?: "",
                onOpenLesson = { id -> navController.navigate(Routes.lessonMode(id)) },
                onBack = goBack,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(
            Routes.LESSON_MODE,
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("lessonId") ?: ""
            LessonModeScreen(
                onPick = { auto ->
                    // Replace the picker, so Back from the lesson lands on the Lessons list.
                    navController.navigate(Routes.lesson(id, auto)) {
                        popUpTo(Routes.LESSON_MODE) { inclusive = true }
                    }
                },
                onBack = goBack,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(
            Routes.LESSON,
            arguments = listOf(
                navArgument("lessonId") { type = NavType.StringType },
                navArgument("auto") { type = NavType.BoolType; defaultValue = true }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("lessonId")
            val auto = backStackEntry.arguments?.getBoolean("auto") ?: true
            val context = LocalContext.current
            val lesson = remember(id) {
                LessonLibrary.find(MaterialStore.forContext(context), id) ?: LessonData.binarySearchLesson
            }
            // A teacher lesson knows its language: speak it in that voice, then go back to the app language.
            val lessonLanguage = remember(lesson.id) {
                MaterialStore.forContext(context).list().firstOrNull { it.id == lesson.id }?.language.orEmpty()
            }
            DisposableEffect(lesson.id) {
                val own = UiLanguage.entries.firstOrNull { it.id == lessonLanguage }
                if (own != null) audio.setSpeechLocale(own.locale)
                onDispose { audio.setSpeechLocale(ActiveLanguage.current.locale) }
            }
            // Chat answers from the own material opened last; a built-in lesson clears it.
            LaunchedEffect(lesson.id) {
                prefs.activeMaterialId = if (LessonData.allLessons.any { it.id == lesson.id }) null else lesson.id
                TeacherSync.reportOpened(context, lesson.id)
            }
            LessonScreen(
                lesson = lesson,
                autoAdvance = auto,
                onExit = goBack,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.QUIZ_BROWSER) {
            val context = LocalContext.current
            QuizBrowserScreen(
                onOpenQuiz = { quizId -> navController.navigate("quiz/$quizId") },
                onBack = goBack,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(
            "quiz/{quizId}",
            arguments = listOf(navArgument("quizId") { type = NavType.StringType })
        ) { backStackEntry ->
            val context = LocalContext.current
            val quizId = backStackEntry.arguments?.getString("quizId") ?: QuizData.sampleQuiz.id
            // Built-in quizzes first; otherwise one the assistant made in Chat.
            val quiz = remember(quizId) {
                QuizData.allQuizSets.firstOrNull { it.id == quizId }
                    ?: GeneratedQuizStore.find(context, quizId)
                    ?: QuizData.sampleQuiz
            }
            val scope = rememberCoroutineScope()
            QuizScreen(
                quiz = quiz,
                onFinished = { correct, total, missed ->
                    lastMissed = missed
                    container.activity.quizFinished()
                    scope.launch { QuizProgressStore.markCompleted(context, quiz.id, correct, total) }
                    scope.launch { TeacherSync.reportQuiz(context, quiz.id, correct, total, TeacherLessons.missedIndices(quiz, missed)) }
                    navController.navigate(Routes.quizResults(correct, total)) {
                        popUpTo("quiz/$quizId") { inclusive = true }
                    }
                },
                onBack = {
                    navController.navigate(Routes.QUIZ_BROWSER) {
                        popUpTo("quiz/$quizId") { inclusive = true }
                    }
                },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.QUIZ_REVIEW) {
            val questions = lastMissed
            if (questions.isEmpty()) {
                // Reached with nothing to review — e.g. process death restored
                // this route without the in-memory missed list. Bounce to
                // Lessons rather than hand QuizScreen an empty question list.
                LaunchedEffect(Unit) {
                    navController.navigate(Routes.LESSONS) {
                        popUpTo(Routes.QUIZ_REVIEW) { inclusive = true }
                    }
                }
            } else {
                val reviewQuiz = QuizSet(
                    id = "quiz_review",
                    title = "Review: Missed Questions",
                    questions = questions
                )
                val scope = rememberCoroutineScope()
                val context = LocalContext.current
                QuizScreen(
                    quiz = reviewQuiz,
                    onFinished = { correct, total, missed ->
                        lastMissed = missed
                        navController.navigate(Routes.quizResults(correct, total)) {
                            popUpTo(Routes.QUIZ_REVIEW) { inclusive = true }
                        }
                    },
                    onBack = {
                        navController.navigate(Routes.QUIZ_BROWSER) {
                            popUpTo(Routes.QUIZ_REVIEW) { inclusive = true }
                        }
                    },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }
        }
        composable(
            Routes.QUIZ_RESULTS,
            arguments = listOf(
                navArgument("correct") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val correct = backStackEntry.arguments?.getInt("correct") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0
            QuizResultsScreen(
                correct = correct,
                total = total,
                missedCount = lastMissed.size,
                onRetryMissed = {
                    navController.navigate(Routes.QUIZ_REVIEW) {
                        popUpTo(Routes.QUIZ_RESULTS) { inclusive = true }
                    }
                },
                onDone = {
                    lastMissed = emptyList()
                    navController.navigate(Routes.QUIZ_BROWSER) {
                        popUpTo(Routes.QUIZ_BROWSER) { inclusive = false }
                    }
                }
            )
        }
        composable(Routes.CHAT) {
            ChatScreen(
                onBack = goBack,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenQuiz = { quizId -> navController.navigate("quiz/$quizId") },
                onVoiceCommand = { cmd ->
                    when (cmd.action) {
                        "back" -> navController.popBackStack()
                        "open" -> when (cmd.target) {
                            "home" -> navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = false } }
                            "lessons" -> navController.navigate(Routes.LESSONS)
                            "quizzes" -> navController.navigate(Routes.QUIZ_BROWSER)
                            "profile" -> navController.navigate(Routes.PROFILE)
                            "settings" -> navController.navigate(Routes.SETTINGS)
                            "lesson" -> navController.navigate(Routes.lessonMode(cmd.id))
                            "quiz" -> navController.navigate("quiz/${cmd.id}")
                            else -> Unit
                        }
                        else -> Unit
                    }
                },
                liveMode = true
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onOpenDebug = { navController.navigate(Routes.DEBUG) },
                onReplayTutorial = { navController.navigate(Routes.ONBOARDING) },
                onOpenName = { navController.navigate(Routes.NAME_SETUP) },
                onOpenClass = { navController.navigate(Routes.CLASS_SETUP) },
                onBack = goBack
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onOpenName = { navController.navigate(Routes.NAME_SETUP) },
                onBack = goBack
            )
        }
        composable(Routes.DEBUG) {
            DebugScreen(
                onOpenServerSetup = { navController.navigate(Routes.SERVER_SETUP) },
                onBack = goBack
            )
        }
        composable(Routes.NAME_SETUP) {
            NameSetupScreen(onDone = goBack)
        }
        composable(Routes.CLASS_SETUP) {
            ClassSetupScreen(onDone = goBack)
        }
        composable(Routes.SERVER_SETUP) {
            ServerSetupScreen(onDone = goBack)
        }
    }
}

/** Walks the ContextWrapper chain — Compose's LocalContext is not always the Activity. */
private fun android.content.Context.findActivity(): Activity? {
    var ctx: android.content.Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
