package com.ium.app

import android.app.Activity
import android.content.Intent
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import java.nio.charset.Charset
import java.util.Locale

private val nfcReaderFlags = NfcAdapter.FLAG_READER_NFC_A or
    NfcAdapter.FLAG_READER_NFC_B or
    NfcAdapter.FLAG_READER_NFC_F or
    NfcAdapter.FLAG_READER_NFC_V

fun Activity.enableArtworkNfcReader(onArtworkTag: (String) -> Unit) {
    val adapter = NfcAdapter.getDefaultAdapter(this) ?: return
    adapter.enableReaderMode(
        this,
        { tag ->
            tag.extractArtworkId()?.let { artworkId ->
                runOnUiThread { onArtworkTag(artworkId) }
            }
        },
        nfcReaderFlags,
        null,
    )
}

fun Activity.disableArtworkNfcReader() {
    NfcAdapter.getDefaultAdapter(this)?.disableReaderMode(this)
}

fun Intent.extractNfcArtworkId(): String? {
    extractArtworkId()?.let { return it }
    return ndefMessages().firstNotNullOfOrNull { it.extractArtworkId() }
}

private fun Tag.extractArtworkId(): String? {
    val ndef = Ndef.get(this) ?: return null
    return runCatching {
        ndef.connect()
        val message = ndef.cachedNdefMessage ?: ndef.ndefMessage
        message.extractArtworkId()
    }.getOrNull().also {
        runCatching { ndef.close() }
    }
}

private fun NdefMessage.extractArtworkId(): String? {
    return records.firstNotNullOfOrNull { it.extractArtworkId() }
}

private fun NdefRecord.extractArtworkId(): String? {
    toUri()?.extractArtworkId()?.let { return it }
    return textPayload()
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?.let { value ->
            runCatching { android.net.Uri.parse(value).extractArtworkId() }
                .getOrNull()
                ?: value.takeIf { it.lowercase(Locale.US).startsWith("kcisa-") }
        }
}

private fun NdefRecord.textPayload(): String? {
    if (tnf != NdefRecord.TNF_WELL_KNOWN || !type.contentEquals(NdefRecord.RTD_TEXT)) return null
    if (payload.isEmpty()) return null

    val status = payload[0].toInt()
    val languageCodeLength = status and 0x3F
    val textStart = 1 + languageCodeLength
    if (textStart >= payload.size) return null

    val charset = if ((status and 0x80) == 0) Charsets.UTF_8 else Charset.forName("UTF-16")
    return String(payload, textStart, payload.size - textStart, charset)
}

@Suppress("DEPRECATION")
private fun Intent.ndefMessages(): List<NdefMessage> {
    val rawMessages = getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES) ?: return emptyList()
    return rawMessages.filterIsInstance<NdefMessage>()
}
