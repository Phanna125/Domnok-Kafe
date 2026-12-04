package com.group8.domnok_kafe.ui.checkout

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.annotation.DrawableRes
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.group8.domnok_kafe.R
import java.util.Locale
import kotlin.math.roundToInt

enum class PaymentBankApp(
    val title: String,
    @DrawableRes val logoRes: Int,
    val brandColor: Long,
    val accountId: String,
    val packageName: String,
    val deepLinkScheme: String
) {
    ABA(
        title = "ABA Pay",
        logoRes = R.drawable.logo_aba,
        brandColor = 0xFF005D7B,
        accountId = "domnok_kafe@abaa",
        packageName = "com.paygo24.ibank",
        deepLinkScheme = "abamobilebank://"
    ),
    ACLEDA(
        title = "ACLEDA",
        logoRes = R.drawable.logo_acleda,
        brandColor = 0xFF1B365D,
        accountId = "domnok_kafe@aclb",
        packageName = "com.domain.acledabankqr",
        deepLinkScheme = "acledamobile://"
    ),
    BAKONG(
        title = "Bakong",
        logoRes = R.drawable.logo_bakong,
        brandColor = 0xFFE1232E,
        accountId = "domnok_kafe@aclb",
        packageName = "kh.gov.nbc.bakong",
        deepLinkScheme = "bakong://"
    )
}

object DynamicKhqrHelper {

    fun convertUsdToKhr(amountUsd: Double): Int {
        return ((amountUsd * 4100.0) / 100.0).roundToInt() * 100
    }

    fun generateDynamicQrBitmap(
        bank: PaymentBankApp,
        orderCode: String,
        amountUsd: Double
    ): Bitmap {
        val formattedAmount = String.format(Locale.US, "%.2f", amountUsd)
        val payloadWithoutCrc = buildString {
            append("000201")
            append("010212")
            append(tlv("29", tlv("00", bank.accountId)))
            append("52045814")
            append("5303840")
            append(tlv("54", formattedAmount))
            append("5802KH")
            append(tlv("59", "DomNok Kafe BKK1"))
            append(tlv("60", "Phnom Penh"))
            append(tlv("62", tlv("01", orderCode)))
            append("6304")
        }
        val fullPayload = payloadWithoutCrc + calculateCrc16(payloadWithoutCrc)
        return encodeToBitmap(fullPayload, 650)
    }

    // Copies the exact payment amount to clipboard and opens ACLEDA/Bakong
    fun payDirectlyWithBankApp(
        context: Context,
        bitmap: Bitmap,
        bank: PaymentBankApp,
        orderCode: String,
        amountUsd: Double
    ) {
        val formattedAmount = String.format(Locale.US, "%.2f", amountUsd)

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("DomNok Kafe Payment", formattedAmount)
        clipboard.setPrimaryClip(clip)

        val launchIntent = context.packageManager.getLaunchIntentForPackage(bank.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (launchIntent != null) {
            Toast.makeText(
                context,
                "Copied $$formattedAmount • Opening ${bank.title}...",
                Toast.LENGTH_SHORT
            ).show()
            context.startActivity(launchIntent)
        } else {
            try {
                val deepLinkIntent = Intent(Intent.ACTION_VIEW, Uri.parse(bank.deepLinkScheme)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(deepLinkIntent)
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "${bank.title} is not installed on this device.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Used only when the user explicitly taps the "Save QR" button
    fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String): Boolean {
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/DomNokKafe")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun tlv(tag: String, value: String): String {
        return "$tag${value.length.toString().padStart(2, '0')}$value"
    }

    private fun calculateCrc16(data: String): String {
        var crc = 0xFFFF
        for (byte in data.toByteArray(Charsets.UTF_8)) {
            crc = crc xor ((byte.toInt() and 0xFF) shl 8)
            for (i in 0 until 8) {
                crc = if ((crc and 0x8000) != 0) (crc shl 1) xor 0x1021 else crc shl 1
            }
        }
        return (crc and 0xFFFF).toString(16).uppercase(Locale.US).padStart(4, '0')
    }

    private fun encodeToBitmap(content: String, size: Int): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 1
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        return bmp
    }
}