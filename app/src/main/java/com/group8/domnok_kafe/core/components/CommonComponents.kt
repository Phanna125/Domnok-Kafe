package com.group8.domnok_kafe.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group8.domnok_kafe.data.model.OrderStatuses
import com.group8.domnok_kafe.ui.theme.DomNokColors
import java.text.NumberFormat
import java.util.Locale

fun formatUsd(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    return format.format(amount)
}

enum class BottomTab { MENU, ORDERS, ACCOUNT }

@Composable
fun DomNokTopBar(
    title: String,
    onBack: () -> Unit,
    initials: String? = null,
    onAvatarClick: (() -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = DomNokColors.EspressoDark,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = DomNokColors.EspressoDark,
            modifier = Modifier.weight(1f)
        )
        if (trailingAction != null) {
            trailingAction()
        } else if (initials != null) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(DomNokColors.WarmSand)
                    .then(if (onAvatarClick != null) Modifier.clickable(onClick = onAvatarClick) else Modifier),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DomNokColors.RoastBrown
                )
            }
        }
    }
}

@Composable
fun DomNokBottomNavBar(
    activeTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit
) {
    Surface(
        color = DomNokColors.PaperWhite,
        border = BorderStroke(1.dp, DomNokColors.BorderWarm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = Icons.Outlined.LocalCafe,
                label = "Menu",
                selected = activeTab == BottomTab.MENU,
                onClick = { onSelectTab(BottomTab.MENU) },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                label = "Orders",
                selected = activeTab == BottomTab.ORDERS,
                onClick = { onSelectTab(BottomTab.ORDERS) },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                icon = Icons.Rounded.PersonOutline,
                label = "Account",
                selected = activeTab == BottomTab.ACCOUNT,
                onClick = { onSelectTab(BottomTab.ACCOUNT) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) DomNokColors.EspressoDark else DomNokColors.MutedTaupe
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = tint
        )
        if (selected) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .width(16.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(DomNokColors.RoastBrown)
            )
        }
    }
}

@Composable
fun DomNokPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DomNokColors.EspressoDark,
            contentColor = DomNokColors.CreamBackground,
            disabledContainerColor = DomNokColors.EspressoDark.copy(alpha = 0.45f),
            disabledContentColor = DomNokColors.CreamBackground.copy(alpha = 0.8f)
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = DomNokColors.CreamBackground,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun DomNokTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = DomNokColors.EspressoDark,
            modifier = Modifier.padding(bottom = 7.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(placeholder, color = DomNokColors.MutedTaupe, fontSize = 14.sp)
            },
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DomNokColors.PaperWhite,
                unfocusedContainerColor = DomNokColors.PaperWhite,
                focusedBorderColor = DomNokColors.EspressoDark,
                unfocusedBorderColor = DomNokColors.BorderWarm,
                focusedTextColor = DomNokColors.EspressoDark,
                unfocusedTextColor = DomNokColors.EspressoDark
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun OrderStatusBadge(
    status: String,
    modifier: Modifier = Modifier,
    label: String = OrderStatuses.labelOf(status)
) {
    val (bg, fg) = when (status) {
        OrderStatuses.PICKED_UP -> DomNokColors.CompletedBg to DomNokColors.CompletedText
        OrderStatuses.CANCELLED -> DomNokColors.ErrorRed.copy(alpha = 0.12f) to DomNokColors.ErrorRed
        else -> DomNokColors.WarmSand to DomNokColors.RoastBrown
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = fg
        )
    }
}

@Composable
fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subLabel: String? = null
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) DomNokColors.EspressoDark else DomNokColors.PaperWhite,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) DomNokColors.EspressoDark else DomNokColors.BorderWarm
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = if (selected) DomNokColors.CreamBackground else DomNokColors.RoastBrown
            )
            if (subLabel != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subLabel,
                    fontSize = 12.sp,
                    color = if (selected) DomNokColors.CreamBackground else DomNokColors.RoastBrown
                )
            }
        }
    }
}
