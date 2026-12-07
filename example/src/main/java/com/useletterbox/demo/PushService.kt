package com.useletterbox.demo

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.useletterbox.Letterbox

/** Firebase's messages: Letterbox shows its own, the rest are the app's. */
class PushService : FirebaseMessagingService() {
    override fun onNewToken(token: String) = Letterbox.setPushToken(token)

    override fun onMessageReceived(message: RemoteMessage) {
        if (Letterbox.handleMessage(this, message.data)) return
    }
}
