package com.monitracker.app.data.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val fullBody = messages.joinToString("") { it.messageBody ?: "" }
        val address = messages.firstOrNull()?.originatingAddress
        val smsDate = messages.firstOrNull()?.timestampMillis

        // goAsync() gives us extra time so the process isn't killed mid-write
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                SmsProcessor(context).process(fullBody, address, smsDate)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
