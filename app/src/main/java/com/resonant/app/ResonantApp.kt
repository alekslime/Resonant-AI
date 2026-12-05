package com.resonant.app

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.resonant.app.content.TeacherSync
import com.resonant.app.content.TeacherWork
import com.resonant.app.core.ResonantContainer
import com.resonant.app.livekit.LiveKitManager

class ResonantApp : Application() {
    lateinit var container: ResonantContainer
        private set

    lateinit var liveKitManager: LiveKitManager
        private set

    override fun onCreate() {
        super.onCreate()

        container = ResonantContainer(this)
        liveKitManager = LiveKitManager(this)

        // The background lesson check skips while the app is open (Home already does it).
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            private var started = 0
            override fun onActivityStarted(activity: Activity) { started++; inForeground = true }
            override fun onActivityStopped(activity: Activity) { started--; inForeground = started > 0 }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
        // A phone restart or an app update forgets nothing, but make sure a joined class is being watched.
        if (TeacherSync.membership(this) != null) TeacherWork.schedule(this)
    }

    companion object {
        /** True while any screen of the app is visible. */
        @Volatile
        var inForeground = false
            private set
    }
}
