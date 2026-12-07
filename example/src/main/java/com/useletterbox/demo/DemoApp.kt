package com.useletterbox.demo

import android.app.Application
import android.content.Context
import androidx.compose.ui.text.font.FontFamily
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.useletterbox.Letterbox
import com.useletterbox.LetterboxTheme

class DemoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val theme = if (DemoTheme.isOn(this)) DemoTheme.app else LetterboxTheme()
        Letterbox.configure(this, BuildConfig.LETTERBOX_APP_KEY, Letterbox.Options(baseUrl = BuildConfig.LETTERBOX_BASE_URL, theme = theme))
        // Firebase is set up only when google-services.json was there at build time.
        if (FirebaseApp.getApps(this).isNotEmpty()) {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { Letterbox.setPushToken(it) }
        }
    }
}

object DemoTheme {
    /** This app's color (with its dark mode version), font and logo. */
    val app = LetterboxTheme(
        accentColor = 0xFFD44F24.toInt(),
        accentColorDark = 0xFFFF946B.toInt(),
        fontFamily = FontFamily.Serif,
        logo = R.drawable.demo_logo,
        bubbles = LetterboxTheme.Bubbles.Rounded,
    )

    private fun prefs(context: Context) = context.getSharedPreferences("demo", Context.MODE_PRIVATE)

    fun isOn(context: Context) = prefs(context).getBoolean("appTheme", false)

    fun set(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean("appTheme", on).apply()
        Letterbox.theme = if (on) app else LetterboxTheme()
    }
}
