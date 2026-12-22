
package com.example.buildingmanager.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri

object SmsManagerHelper {
    fun sendSms(context: Context, phoneNumber: String, amount: Int) {
        val unitNumber = "واحد" // Placeholder
        val message = "سلام، بدهی شما به مبلغ ${PersianNumberFormatter.formatCurrency(amount)} است."
        
        // Using Uri for standard SMS intent to avoid permission issues in some cases, 
        // or SmsManager for direct send.
        val smsUri: Uri = "sms:$phoneNumber".toUri()
        val intent = Intent(Intent.ACTION_SENDTO, smsUri)
        intent.putExtra("sms_body", message)
        
        context.startActivity(intent)
    }
}
