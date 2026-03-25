package com.nfccapabillityreactnative

import com.facebook.react.ReactActivity
import com.facebook.react.ReactActivityDelegate
import com.facebook.react.defaults.DefaultNewArchitectureEntryPoint.fabricEnabled
import com.facebook.react.defaults.DefaultReactActivityDelegate
import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.util.Log

class MainActivity : ReactActivity(), NfcAdapter.ReaderCallback {

  private var nfcAdapter: NfcAdapter? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    nfcAdapter = NfcAdapter.getDefaultAdapter(this)
    handleIntent(intent)
  }

  override fun onNewIntent(intent: Intent?) {
    super.onNewIntent(intent)
    handleIntent(intent)
  }

  private fun handleIntent(intent: Intent?) {
    if (NfcAdapter.ACTION_TECH_DISCOVERED == intent?.action) {
      val tag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)
      Log.d("MainActivity", "NFC Tag discovered via Intent! ID: ${tag?.id?.joinToString("") { "%02X".format(it) }}")
    }
  }

  override fun onResume() {
    super.onResume()
    nfcAdapter?.enableReaderMode(
      this,
      this,
      NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V or NfcAdapter.FLAG_READER_NFC_BARCODE,
      null
    )
  }

  override fun onPause() {
    super.onPause()
    nfcAdapter?.disableReaderMode(this)
  }

  override fun onTagDiscovered(tag: Tag?) {
    Log.d("MainActivity", "NFC Tag discovered via Reader Mode! ID: ${tag?.id?.joinToString("") { "%02X".format(it) }}")
  }


  /**
   * Returns the name of the main component registered from JavaScript. This is used to schedule
   * rendering of the component.
   */
  override fun getMainComponentName(): String = "NFCCapabillityReactNative"

  /**
   * Returns the instance of the [ReactActivityDelegate]. We use [DefaultReactActivityDelegate]
   * which allows you to enable New Architecture with a single boolean flags [fabricEnabled]
   */
  override fun createReactActivityDelegate(): ReactActivityDelegate =
      DefaultReactActivityDelegate(this, mainComponentName, fabricEnabled)
}
