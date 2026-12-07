# Letterbox for Android

Support chat inside your Android app. People write to you from your app, and the chats land in your [Letterbox](https://www.useletterbox.com) inbox next to your email and live chat.

The chat is Jetpack Compose with Material 3 and looks at home on Android: grouped message bubbles, edge to edge, haptics and dark mode. You can give it your app's colors, font and logo.

Full guide: [useletterbox.com/docs/guides/in-app-chat](https://www.useletterbox.com/docs/guides/in-app-chat)

## Install

Android 7 (API 24) or newer. Add Letterbox's Maven repository, then the library:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
  repositories {
    google()
    mavenCentral()
    maven("https://www.useletterbox.com/maven") { content { includeGroup("com.useletterbox") } }
  }
}

// app/build.gradle.kts
dependencies { implementation("com.useletterbox:letterbox:1.1.0") }
```

## Show the chat

```kotlin
// Application.onCreate(). Nothing is sent until someone opens the chat.
Letterbox.configure(this, appKey = "YOUR_APP_KEY")

// Your Help button
Letterbox.show(context)
```

Use any button you like, anywhere in your app: a row in Settings, a toolbar icon, a menu item, with your own text and look. Letterbox draws no button of its own. `show()` opens straight into the person's latest chat with its full history, or a new chat with your greeting if they haven't written before. Their earlier chats are a tap away at the top of the chat.

Your app key is in Settings > Live chat > Mobile app. To put the chat in your own screen instead of its own activity, use the `LetterboxChat(onClose = …)` composable.

## Your signed-in users

```kotlin
Letterbox.identify(id = user.id, hash = user.letterboxHash, name = user.name, email = user.email)
Letterbox.setAttributes(mapOf("plan" to "Pro", "seats" to 5))

// When they sign out
Letterbox.logout()

// When they delete their account (in a coroutine): their chats are deleted too
Letterbox.deleteData()
```

Make `hash` on your server: an HMAC-SHA256 of the user's id with your identity secret.

## Your look

```kotlin
Letterbox.configure(this, appKey = "YOUR_APP_KEY", options = Letterbox.Options(
  theme = LetterboxTheme(
    accentColor = 0xFFD44F24.toInt(),
    accentColorDark = 0xFFFF946B.toInt(),
    fontFamily = FontFamily(Font(R.font.inter)),
    logo = R.drawable.logo,
  ),
))
```

Anything you leave out follows Settings > Live chat > Mobile app. Change it any time with `Letterbox.theme = …`.

## Notifications

Upload your Firebase service account key in Settings > Live chat > Mobile app, then:

```kotlin
class PushService : FirebaseMessagingService() {
  override fun onNewToken(token: String) = Letterbox.setPushToken(token)
  override fun onMessageReceived(message: RemoteMessage) {
    if (Letterbox.handleMessage(this, message.data)) return
  }
}

// In your main activity's onCreate and onNewIntent
Letterbox.handleIntent(this, intent)
```

Alerts arrive on their own "Support replies" channel. The chat asks for notification permission only after someone has written, never at launch.

## Try it

`example/` is a small app with a Help button. Build it with your app key:

```bash
./gradlew :example:installDebug -PletterboxAppKey=YOUR_APP_KEY
```

## Privacy

No tracking, no ads, no analytics, and no permissions asked at launch. Photos come from the system photo picker. The guide lists what to declare in Google Play's Data safety form.

## License

Free to use in your own apps, paid or free, with your Letterbox account. It isn't open source: you can't use it with other services, share or resell it on its own, or build a competing product from it. See [LICENSE](LICENSE).
