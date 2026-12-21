package com.seniorenlauncher.ui.screens.home

import com.seniorenlauncher.R
import com.seniorenlauncher.util.i18n
import android.content.Context
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.ContactsContract
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seniorenlauncher.data.model.AppSettings

/**
 * Home tiles that call one person. Stored like the "mapped_" app tiles: the id ("contact_…") sits in
 * visibleApps / appOrder, and appMappings[id] holds name, number and photo. No database change needed.
 * A tap always asks for confirmation and always places a normal phone call (never Telegram).
 */
object ContactTiles {
    const val PREFIX = "contact_"
    const val MAX = 10
    private const val SEP = "\u001F"

    data class Entry(val name: String, val number: String, val photoUri: String?)

    fun encode(e: Entry): String = listOf(e.name, e.number, e.photoUri ?: "").joinToString(SEP)

    fun decode(value: String?): Entry? {
        val parts = value?.split(SEP) ?: return null
        if (parts.size < 2 || parts[1].isBlank()) return null
        return Entry(parts[0], parts[1], parts.getOrNull(2)?.takeIf { it.isNotEmpty() })
    }

    fun isContactTile(id: String) = id.startsWith(PREFIX)

    fun count(settings: AppSettings) = settings.visibleApps.count { isContactTile(it) }

    fun newId() = "$PREFIX${System.currentTimeMillis()}"

    fun loadPhoto(context: Context, uri: String?): Drawable? = try {
        uri?.let { context.contentResolver.openInputStream(Uri.parse(it))?.use { s -> Drawable.createFromStream(s, null) } }
    } catch (e: Exception) { null }

    /** Reads the phone number row that the system contact picker returned. */
    fun readPicked(context: Context, dataUri: Uri): Entry? = try {
        context.contentResolver.query(
            dataUri,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI
            ),
            null, null, null
        )?.use { c ->
            if (!c.moveToFirst()) null
            else Entry(c.getString(0) ?: "", c.getString(1) ?: "", c.getString(2)).takeIf { it.number.isNotBlank() }
        }
    } catch (e: Exception) { null }
}

/** "Call Maria?" with two big buttons. */
@Composable
fun ContactCallConfirmDialog(name: String, onYes: () -> Unit, onNo: () -> Unit) {
    AlertDialog(
        onDismissRequest = onNo,
        containerColor = Color(0xFF1E293B),
        title = {
            Text(
                i18n(R.string.contact_call_confirm, name),
                fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onYes,
                    modifier = Modifier.fillMaxWidth().height(80.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) { Text(i18n(R.string.ja).uppercase(), fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White) }
                Button(
                    onClick = onNo,
                    modifier = Modifier.fillMaxWidth().height(80.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) { Text(i18n(R.string.nee).uppercase(), fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White) }
            }
        }
    )
}
