package com.group8.domnok_kafe.ui.checkout

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group8.domnok_kafe.R
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

private val KhqrCream = Color(0xFFF8F4ED)
private val KhqrEspresso = Color(0xFF39251D)
private val KhqrRoast = Color(0xFF704A35)
private val KhqrRed = Color(0xFFE1232E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhqrPaymentScreen(
    customerName: String = "Seth",
    orderCode: String = "APL-1024",
    totalUsd: Double = 8.00,
    onNavigateBack: () -> Unit = {},
    onPaymentConfirmed: (providerName: String, orderCode: String, totalUsd: Double) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var selectedBank by remember { mutableStateOf(PaymentBankApp.ABA) }
    var isVerifying by remember { mutableStateOf(false) }
    var secondsRemaining by remember { mutableIntStateOf(298) }
    var payWayTranId by remember { mutableStateOf("") }
    var livePayWayQrBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Create live sandbox transaction in ABA PayWay Portal on screen load
    LaunchedEffect(orderCode, totalUsd) {
        val parts = customerName.trim().split(" ", limit = 2)
        val firstName = parts.getOrElse(0) { "Customer" }.ifBlank { "Customer" }
        val lastName = parts.getOrElse(1) { "DomNok" }.ifBlank { "DomNok" }

        val session = AbaPayWaySandboxHelper.createCheckoutSession(
            orderCode = orderCode,
            amountUsd = totalUsd,
            firstName = firstName,
            lastName = lastName,
            paymentOption = "abapay_khqr"
        )
        if (session.tranId.isNotBlank()) {
            payWayTranId = session.tranId
        }
        if (session.qrBitmap != null) {
            livePayWayQrBitmap = session.qrBitmap
        }
    }

    LaunchedEffect(Unit) {
        while (secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining--
        }
    }

    LaunchedEffect(isVerifying) {
        if (isVerifying) {
            if (payWayTranId.isNotBlank()) {
                AbaPayWaySandboxHelper.checkTransactionPaid(payWayTranId)
            }
            delay(1200L)
            onPaymentConfirmed(selectedBank.title, orderCode, totalUsd)
        }
    }

    val fallbackQrBitmap = remember(selectedBank) {
        val resId = when (selectedBank) {
            PaymentBankApp.ABA -> R.drawable.qr_aba
            PaymentBankApp.ACLEDA -> R.drawable.qr_acleda
            PaymentBankApp.BAKONG -> R.drawable.qr_aba
        }
        val fullBitmap = BitmapFactory.decodeResource(context.resources, resId)
        cropQrSquareOnly(fullBitmap, selectedBank)
    }

    val activeQrBitmap = if (selectedBank == PaymentBankApp.ABA && livePayWayQrBitmap != null) {
        livePayWayQrBitmap!!
    } else {
        fallbackQrBitmap
    }

    val totalKhr = remember(totalUsd) { DynamicKhqrHelper.convertUsdToKhr(totalUsd) }
    val formattedKhr = remember(totalKhr) {
        NumberFormat.getNumberInstance(Locale.US).format(totalKhr)
    }
    val formattedUsd = String.format(Locale.US, "%.2f", totalUsd)
    val formattedTimer = String.format(Locale.US, "%02d:%02d", secondsRemaining / 60, secondsRemaining % 60)

    Scaffold(
        containerColor = KhqrCream,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = KhqrCream),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !isVerifying) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = KhqrEspresso
                        )
                    }
                },
                title = {
                    Text(
                        text = "KHQR Payment",
                        fontWeight = FontWeight.SemiBold,
                        color = KhqrEspresso
                    )
                },
                actions = {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.padding(end = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(KhqrRed)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formattedTimer,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = KhqrEspresso
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isVerifying) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = KhqrEspresso, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Confirming ${selectedBank.title} Payment...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = KhqrEspresso
                    )
                    Text(
                        text = "Order $orderCode • $$formattedUsd USD",
                        style = MaterialTheme.typography.bodySmall,
                        color = KhqrRoast
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PaymentBankApp.entries.forEach { bank ->
                        val isSelected = selectedBank == bank
                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedBank = bank },
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) KhqrEspresso else Color(0xFFE2D9CC)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.White,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = bank.logoRes),
                                            contentDescription = bank.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer {
                                                    if (bank == PaymentBankApp.ACLEDA) {
                                                        scaleX = 1.65f
                                                        scaleY = 1.65f
                                                    }
                                                }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (bank == PaymentBankApp.ABA) "ABA Pay" else bank.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = KhqrEspresso
                                    )
                                }
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = (-4).dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(KhqrEspresso),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(KhqrEspresso)
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "DOMNOK KAFE • KHQR",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Amount to Pay",
                            style = MaterialTheme.typography.labelMedium,
                            color = KhqrRoast
                        )

                        Text(
                            text = "$$formattedUsd",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = KhqrEspresso
                        )

                        Text(
                            text = "≈ $formattedKhr ៛ (KHR)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = KhqrRoast
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            modifier = Modifier
                                .shadow(6.dp, RoundedCornerShape(18.dp))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(210.dp)
                                        .background(KhqrRed)
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "KHQR",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.5.sp,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(210.dp)
                                        .background(Color.White)
                                        .padding(14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        bitmap = activeQrBitmap.asImageBitmap(),
                                        contentDescription = "KHQR Code",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .height(1.dp)
                            ) {
                                drawLine(
                                    color = Color(0xFFDCD3C6),
                                    start = Offset(0f, 0f),
                                    end = Offset(size.width, 0f),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                                    strokeWidth = 3f
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .offset(x = (-10).dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(KhqrCream)
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .offset(x = 10.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(KhqrCream)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Order Code", color = KhqrRoast, style = MaterialTheme.typography.bodySmall)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable {
                                        clipboardManager.setText(AnnotatedString(orderCode))
                                        Toast.makeText(context, "Copied $orderCode", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Text(
                                        text = orderCode,
                                        fontWeight = FontWeight.Bold,
                                        color = KhqrEspresso,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = "Copy",
                                        modifier = Modifier.size(14.dp),
                                        tint = KhqrRoast
                                    )
                                }
                            }

                            if (payWayTranId.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("PayWay ID", color = KhqrRoast, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = payWayTranId,
                                        fontWeight = FontWeight.SemiBold,
                                        color = KhqrEspresso,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Recipient", color = KhqrRoast, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = if (selectedBank == PaymentBankApp.ACLEDA) "NIM CHEYSETH" else "DOMNOK KAFE",
                                    fontWeight = FontWeight.Bold,
                                    color = KhqrEspresso,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Status", color = KhqrRoast, style = MaterialTheme.typography.bodySmall)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE69D00))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Awaiting Payment",
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFC78400),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val saved = DynamicKhqrHelper.saveBitmapToGallery(
                                context,
                                activeQrBitmap,
                                "DomNok_KHQR_${selectedBank.name}_$orderCode.png"
                            )
                            Toast.makeText(
                                context,
                                if (saved) "QR saved to Gallery!" else "Save failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, KhqrEspresso)
                    ) {
                        Icon(
                            Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            tint = KhqrEspresso,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save QR", color = KhqrEspresso, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = {
                            DynamicKhqrHelper.payDirectlyWithBankApp(
                                context = context,
                                bitmap = activeQrBitmap,
                                bank = selectedBank,
                                orderCode = orderCode,
                                amountUsd = totalUsd
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, KhqrEspresso)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = KhqrEspresso,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Open ${selectedBank.name}",
                            color = KhqrEspresso,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Button(
                    onClick = { isVerifying = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = KhqrEspresso)
                ) {
                    Text(
                        text = "I Have Paid • $$formattedUsd",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

private fun cropQrSquareOnly(source: Bitmap, bank: PaymentBankApp): Bitmap {
    val w = source.width
    val h = source.height

    val (leftRatio, topRatio, sizeRatio) = when (bank) {
        PaymentBankApp.ACLEDA -> Triple(0.21f, 0.358f, 0.58f)
        PaymentBankApp.ABA,
        PaymentBankApp.BAKONG -> Triple(0.245f, 0.378f, 0.51f)
    }

    val cropX = (w * leftRatio).toInt().coerceIn(0, w - 1)
    val cropY = (h * topRatio).toInt().coerceIn(0, h - 1)
    val cropSize = (w * sizeRatio).toInt().coerceAtMost(minOf(w - cropX, h - cropY))

    return if (cropSize > 0) {
        Bitmap.createBitmap(source, cropX, cropY, cropSize, cropSize)
    } else {
        source
    }
}