package com.group8.domnok_kafe.ui.checkout

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.group8.domnok_kafe.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object AbaPayWaySandboxHelper {

    val MERCHANT_ID: String = BuildConfig.PAYWAY_MERCHANT_ID
    private val PUBLIC_KEY: String = BuildConfig.PAYWAY_PUBLIC_KEY
    private const val PURCHASE_URL = "https://checkout-sandbox.payway.com.kh/api/payment-gateway/v1/payments/purchase"
    private const val CHECK_TRAN_URL = "https://checkout-sandbox.payway.com.kh/api/payment-gateway/v1/payments/check-transaction"

    data class PayWayCheckoutSession(
        val success: Boolean,
        val tranId: String,
        val qrString: String = "",
        val checkoutUrl: String = "",
        val qrBitmap: Bitmap? = null,
        val rawJson: String = ""
    )

    suspend fun createCheckoutSession(
        orderCode: String,
        amountUsd: Double,
        firstName: String = "Customer",
        lastName: String = "DomNok",
        email: String = "customer@domnokkafe.com",
        phone: String = "012345678",
        paymentOption: String = "abapay_khqr"
    ): PayWayCheckoutSession = withContext(Dispatchers.IO) {
        // Fallback cleanly when local.properties credentials are not configured
        if (MERCHANT_ID.isBlank() || PUBLIC_KEY.isBlank()) {
            return@withContext PayWayCheckoutSession(
                success = false,
                tranId = "",
                rawJson = "Missing local PayWay credentials"
            )
        }

        try {
            val reqTime = getUtcReqTime()
            val cleanTranId = "${orderCode.filter { it.isLetterOrDigit() }}${System.currentTimeMillis() % 100000}".take(20)
            val formattedAmount = String.format(Locale.US, "%.2f", amountUsd)
            val currency = "USD"
            val returnUrlBase64 = Base64.encodeToString(
                "https://checkout-sandbox.payway.com.kh/".toByteArray(Charsets.UTF_8),
                Base64.NO_WRAP
            )

            val dataToSign = reqTime +
                    MERCHANT_ID +
                    cleanTranId +
                    formattedAmount +
                    firstName +
                    lastName +
                    email +
                    phone +
                    paymentOption +
                    returnUrlBase64 +
                    currency

            val hash = hmacSha512Base64(dataToSign, PUBLIC_KEY)

            val boundary = "----PayWayBoundary${System.currentTimeMillis()}"
            val conn = (URL(PURCHASE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                instanceFollowRedirects = true
                connectTimeout = 12000
                readTimeout = 12000
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            }

            val fields = linkedMapOf(
                "req_time" to reqTime,
                "merchant_id" to MERCHANT_ID,
                "tran_id" to cleanTranId,
                "amount" to formattedAmount,
                "firstname" to firstName,
                "lastname" to lastName,
                "email" to email,
                "phone" to phone,
                "payment_option" to paymentOption,
                "return_url" to returnUrlBase64,
                "currency" to currency,
                "hash" to hash
            )

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                for ((key, value) in fields) {
                    writer.append("--$boundary\r\n")
                    writer.append("Content-Disposition: form-data; name=\"$key\"\r\n\r\n")
                    writer.append("$value\r\n")
                }
                writer.append("--$boundary--\r\n")
                writer.flush()
            }

            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
            val responseText = stream?.bufferedReader()?.readText().orEmpty()

            if (responseText.trimStart().startsWith("{")) {
                val json = JSONObject(responseText)
                val statusObj = json.optJSONObject("status")
                val code = statusObj?.optString("code").orEmpty()
                val returnedTranId = statusObj?.optString("tran_id").orEmpty().ifBlank { cleanTranId }
                val qrString = json.optString("qrString", "")
                val checkoutUrl = json.optString("checkout_qr_url", "")
                    .ifBlank { json.optString("abapay_deeplink", "") }
                    .ifBlank { json.optString("payment_link", "") }
                    .ifBlank { json.optString("redirect_url", "") }

                val base64Qr = json.optString("qrImage", "")
                    .substringAfter("base64,", json.optString("qrImage", ""))
                val decodedBytes = if (base64Qr.isNotBlank()) {
                    runCatching { Base64.decode(base64Qr, Base64.DEFAULT) }.getOrNull()
                } else null
                val bitmap = decodedBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }

                PayWayCheckoutSession(
                    success = code == "00" || qrString.isNotBlank() || bitmap != null,
                    tranId = returnedTranId,
                    qrString = qrString,
                    checkoutUrl = checkoutUrl,
                    qrBitmap = bitmap,
                    rawJson = responseText
                )
            } else {
                PayWayCheckoutSession(
                    success = conn.responseCode in 200..299,
                    tranId = cleanTranId,
                    checkoutUrl = conn.url.toString(),
                    rawJson = responseText
                )
            }
        } catch (e: Exception) {
            PayWayCheckoutSession(
                success = false,
                tranId = "",
                rawJson = e.message ?: "Network Error"
            )
        }
    }

    suspend fun checkTransactionPaid(tranId: String): Boolean = withContext(Dispatchers.IO) {
        if (tranId.isBlank() || MERCHANT_ID.isBlank() || PUBLIC_KEY.isBlank()) {
            return@withContext false
        }
        try {
            val reqTime = getUtcReqTime()
            val hash = hmacSha512Base64(reqTime + MERCHANT_ID + tranId, PUBLIC_KEY)

            val payload = JSONObject().apply {
                put("req_time", reqTime)
                put("merchant_id", MERCHANT_ID)
                put("tran_id", tranId)
                put("hash", hash)
            }

            val conn = (URL(CHECK_TRAN_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Content-Type", "application/json")
            }

            OutputStreamWriter(conn.outputStream).use { it.write(payload.toString()) }

            val responseText = conn.inputStream.bufferedReader().readText()
            val json = JSONObject(responseText)
            val dataObj = json.optJSONObject("data")
            val paymentStatusCode = dataObj?.optInt("payment_status_code", -1) ?: -1
            paymentStatusCode == 0
        } catch (_: Exception) {
            false
        }
    }

    private fun getUtcReqTime(): String {
        val sdf = SimpleDateFormat("yyyyMMddHHmmss", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    private fun hmacSha512Base64(data: String, key: String): String {
        val secretKeySpec = SecretKeySpec(key.toByteArray(Charsets.UTF_8), "HmacSHA512")
        val mac = Mac.getInstance("HmacSHA512")
        mac.init(secretKeySpec)
        val rawHmac = mac.doFinal(data.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(rawHmac, Base64.NO_WRAP)
    }
}