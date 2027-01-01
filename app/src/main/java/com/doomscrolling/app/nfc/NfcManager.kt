package com.doomscrolling.app.nfc

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefDiscovery
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.os.Parcelable
import android.app.PendingIntent
import com.doomscrolling.app.models.AppMode
import com.doomscrolling.app.models.NfcTag
import org.json.JSONObject
import java.net.URLDecoder

/**
 * Manages NFC tag programming and reading
 */
class NfcManager(private val activity: Activity) {
    private val nfcAdapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(activity)
    
    val isNfcAvailable: Boolean
        get() = nfcAdapter != null
    
    val isNfcEnabled: Boolean
        get() = nfcAdapter?.isEnabled == true
    
    /**
     * Write a mode configuration to an NFC tag
     */
    fun writeTag(tag: Tag, nfcTag: NfcTag): Boolean {
        return try {
            val ndef = Ndef.get(tag) ?: return false
            
            // Create JSON payload with mode configuration
            val payload = JSONObject().apply {
                put("version", 1)
                put("tagId", nfcTag.tagId)
                put("name", nfcTag.name)
                put("mode", nfcTag.mode.name)
                put("config", nfcTag.configJson)
            }.toString()
            
            val record = NdefRecord.createUri("doomscrolling://mode?data=${android.net.Uri.encode(payload)}")
            val message = NdefMessage(arrayOf(record))
            
            ndef.connect()
            val size = message.toByteArray().size
            if (ndef.maxSize < size) {
                ndef.close()
                return false
            }
            ndef.writeNdefMessage(message)
            ndef.close()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Read data from a scanned NFC tag
     */
    fun readTag(tag: Tag): NfcTag? {
        return try {
            val ndef = Ndef.get(tag) ?: return null
            ndef.connect()
            val message = ndef.ndefMessage
            ndef.close()
            
            if (message.records.isEmpty()) return null
            
            val record = message.records[0]
            val uri = record.toUri() ?: return null
            val query = uri.getQueryParameter("data") ?: return null
            
            val json = JSONObject(URLDecoder.decode(query, "UTF-8"))
            
            NfcTag(
                tagId = json.getString("tagId"),
                name = json.getString("name"),
                mode = AppMode.valueOf(json.getString("mode")),
                configJson = json.getString("config")
            )
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Enable foreground dispatch to capture NFC intents
     */
    fun enableForegroundDispatch() {
        val intent = Intent(activity, activity.javaClass).addFlags(
            Intent.FLAG_ACTIVITY_SINGLE_TOP
        )
        val pendingIntent = PendingIntent.getActivity(
            activity, 0, intent, PendingIntent.FLAG_MUTABLE
        )
        
        val ndefFilter = IntentFilter(
            NdefDiscovery.ACTION_NDEF_DISCOVERED
        )
        ndefFilter.addDataType("*/*")
        
        val filters = arrayOf(ndefFilter)
        nfcAdapter?.enableForegroundDispatch(activity, pendingIntent, filters, null)
    }
    
    fun disableForegroundDispatch() {
        nfcAdapter?.disableForegroundDispatch(activity)
    }
}
