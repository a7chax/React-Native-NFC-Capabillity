package com.nfccapabillityreactnative

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import android.util.Log

class MyHostApduService : HostApduService() {

    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        Log.d("MyHostApduService", "Command APDU received")
        if (commandApdu == null) {
            return hexStringToByteArray("9000")
        }
        
        val commandHex = byteArrayToHexString(commandApdu)
        Log.d("MyHostApduService", "APDU: $commandHex")
        
        if (commandHex.startsWith("00A40400")) {
            Log.d("MyHostApduService", "Select AID received")
            return hexStringToByteArray("9000")
        }

        return hexStringToByteArray("9000")
    }

    override fun onDeactivated(reason: Int) {
        Log.d("MyHostApduService", "Deactivated: $reason")
    }

    private fun byteArrayToHexString(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02X".format(it) }
    }

    private fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(s[i], 16) shl 4)
                    + Character.digit(s[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}
