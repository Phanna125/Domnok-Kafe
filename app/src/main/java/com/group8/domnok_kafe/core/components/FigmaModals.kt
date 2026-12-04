package com.group8.domnok_kafe.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group8.domnok_kafe.ui.theme.DomNokColors

@Composable
fun FigmaModalButton(
    text: String,
    onClick: () -> Unit,
    outlined: Boolean = false
) {
    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, DomNokColors.BorderWarm)
        ) {
            Text(text, color = DomNokColors.EspressoDark, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    } else {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DomNokColors.EspressoDark,
                contentColor = DomNokColors.CreamBackground
            )
        ) {
            Text(text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
fun ContactCafeDialog(
    locationName: String,
    onDismiss: () -> Unit,
    onActionFeedback: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DomNokColors.PaperWhite,
        title = {
            Text("Contact the café", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = DomNokColors.EspressoDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "$locationName\nQuote your order number when getting in touch.",
                    fontSize = 13.sp,
                    color = DomNokColors.MutedTaupe
                )
                FigmaModalButton("Call café", onClick = {
                    onActionFeedback("Calling $locationName (+855 23 998 877)...")
                    onDismiss()
                })
                FigmaModalButton("Message café", onClick = {
                    onActionFeedback("Message sent to $locationName barista desk.")
                    onDismiss()
                })
                FigmaModalButton("Close", outlined = true, onClick = onDismiss)
            }
        },
        confirmButton = {}
    )
}

@Composable
fun PickupTimeDialog(
    onSelectTime: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DomNokColors.PaperWhite,
        title = {
            Text("Pickup time", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = DomNokColors.EspressoDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("As soon as possible", "In 20 minutes", "In 30 minutes").forEach { option ->
                    FigmaModalButton(option, onClick = {
                        onSelectTime(option)
                        onDismiss()
                    })
                }
                FigmaModalButton("Cancel", outlined = true, onClick = onDismiss)
            }
        },
        confirmButton = {}
    )
}

@Composable
fun HelpSupportDialog(
    locationName: String,
    onOpenContact: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DomNokColors.PaperWhite,
        title = {
            Text("Help & support", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = DomNokColors.EspressoDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Need a hand with your coffee? Visit $locationName and quote your order number.",
                    fontSize = 13.sp,
                    color = DomNokColors.MutedTaupe
                )
                FigmaModalButton("Contact the café", onClick = {
                    onDismiss()
                    onOpenContact()
                })
                FigmaModalButton("Close", outlined = true, onClick = onDismiss)
            }
        },
        confirmButton = {}
    )
}

@Composable
fun PasswordRecoveryDialog(
    onFillDemoAccount: () -> Unit,
    onFillAdminDemoAccount: () -> Unit,
    onSendResetEmail: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DomNokColors.PaperWhite,
        title = {
            Text("Forgot password?", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = DomNokColors.EspressoDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Customer demo: dara@domnok.cafe / Coffee123!\nStaff Admin demo: admin@domnok.cafe / Admin123!",
                    fontSize = 13.sp,
                    color = DomNokColors.MutedTaupe
                )
                FigmaModalButton("Use Dara's demo account", onClick = {
                    onFillDemoAccount()
                    onDismiss()
                })
                FigmaModalButton("Use Admin demo account", outlined = true, onClick = {
                    onFillAdminDemoAccount()
                    onDismiss()
                })
                FigmaModalButton("Send reset email", outlined = true, onClick = {
                    onSendResetEmail()
                    onDismiss()
                })
                FigmaModalButton("Back to sign in", outlined = true, onClick = onDismiss)
            }
        },
        confirmButton = {}
    )
}

@Composable
fun TermsPrivacyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DomNokColors.PaperWhite,
        title = {
            Text("Terms & privacy", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = DomNokColors.EspressoDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "DomNok kafe (RUPP Group 8 academic project). Your details stay private and are used only to manage your coffee orders and pickup experience.",
                    fontSize = 13.sp,
                    color = DomNokColors.MutedTaupe
                )
                FigmaModalButton("Done", onClick = onDismiss)
            }
        },
        confirmButton = {}
    )
}

@Composable
fun SearchSampleQueriesDialog(
    onPickQuery: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DomNokColors.PaperWhite,
        title = {
            Text("What are you craving?", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = DomNokColors.EspressoDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Latte", "Americano", "Cappuccino", "Tea", "Frappe", "All drinks").forEach { item ->
                    FigmaModalButton(item, onClick = {
                        onPickQuery(item)
                        onDismiss()
                    })
                }
                FigmaModalButton("Cancel", outlined = true, onClick = onDismiss)
            }
        },
        confirmButton = {}
    )
}
