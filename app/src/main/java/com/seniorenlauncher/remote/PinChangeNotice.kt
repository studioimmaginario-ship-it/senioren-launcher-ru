package com.seniorenlauncher.remote

import android.content.Context
import android.util.Log
import com.seniorenlauncher.LauncherApp
import com.seniorenlauncher.R
import com.seniorenlauncher.data.telegram.TelegramClient
import com.seniorenlauncher.util.SimUtil
import com.seniorenlauncher.util.i18n
import kotlinx.coroutines.flow.first

/**
 * After the PIN was changed in Settings on the phone, every SOS contact gets a short notice: the Nanny app keeps
 * the PIN to put in front of its commands, so its copy is now out of date, and a caregiver also notices a change
 * they didn't make. The new PIN is never sent.
 *
 * The notice starts like a command reply ("Sionro Remote:", which the Nanny reads on Telegram too) and its line
 * starts with [MARKER]. Not 🔑: the Nanny takes a 🔑 line as the reply to its own #PIN command and would store
 * the PIN it sent then.
 */
object PinChangeNotice {
    private const val TAG = "PinChangeNotice"
    const val MARKER = "🔐"

    suspend fun send(context: Context) {
        val contacts = LauncherApp.instance.database.contactDao().getSosContacts().first()
        if (contacts.isEmpty()) return
        val text = "Sionro Remote:\n" + i18n(R.string.rc_pin_changed_on_phone)
        if (SimUtil.hasUsableSim(context)) {
            contacts.forEach { RemoteCommands.reply(context, CommandSource.Sms(it.phoneNumber), text) }
            Log.i(TAG, "sent by SMS to ${contacts.size} SOS contacts")
            return
        }
        if (!TelegramClient.awaitReady(context)) {
            Log.w(TAG, "no SIM and Telegram not ready: notice not sent")
            return
        }
        var sent = 0
        for (contact in contacts) {
            val chatId = TelegramClient.chatForPhone(contact.phoneNumber) ?: continue
            TelegramClient.sendText(chatId, text)
            sent++
        }
        Log.i(TAG, "sent by Telegram to $sent of ${contacts.size} SOS contacts")
    }
}
