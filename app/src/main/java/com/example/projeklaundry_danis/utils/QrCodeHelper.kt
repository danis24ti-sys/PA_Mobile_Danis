package com.example.projeklaundry_danis.utils

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.journeyapps.barcodescanner.BarcodeEncoder

object QrCodeHelper {
    @Throws(WriterException::class)
    fun generateQrCode(text: String): Bitmap {
        return BarcodeEncoder().encodeBitmap(text, BarcodeFormat.QR_CODE, 512, 512)
    }
}
