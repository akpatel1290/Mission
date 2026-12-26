package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.localization.stringsFor
import com.example.data.model.PaymentRecord
import com.example.data.model.PricingConfig
import com.example.data.model.UserProfile
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SteelMuted

@Composable
fun SubscriptionScreen(
    profile: UserProfile?,
    pricing: PricingConfig,
    payments: List<PaymentRecord>,
    language: String,
    onSandboxCheckout: (String, Int) -> Unit,
    onCancelSubscription: (String?) -> Unit,
    onRequestRefund: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val s = stringsFor(language)
    val activeTier = profile?.subscriptionTier ?: "FREE"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
            }
            Text(s.subTitle, style = MaterialTheme.typography.headlineMedium, color = GoldAccent, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TacticalCard(borderColor = AlertAmber.copy(alpha = 0.65f)) {
                    Text(
                        text = s.sandboxBanner,
                        style = MaterialTheme.typography.bodySmall,
                        color = AlertAmber,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            item {
                TacticalCard(borderColor = OlivePrimary) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(s.activePlanLabel, style = MaterialTheme.typography.labelSmall, color = SteelMuted)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = GoldAccent)
                            Text(
                                text = "$activeTier (${profile?.subscriptionMode ?: "FREE"})",
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (activeTier != "FREE") {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = { onCancelSubscription(payments.firstOrNull()?.id) }) {
                                    Text(s.cancelSubscription)
                                }
                                payments.firstOrNull { it.status == "SANDBOX_COMPLETED" }?.let { latest ->
                                    OutlinedButton(onClick = { onRequestRefund(latest.id) }) {
                                        Text(s.requestRefund)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Free plan
            item {
                TacticalCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${s.freePlan} — ₹0", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        val features = if (s.isHindi) listOf(
                            "बेसिक डैशबोर्ड और दैनिक मिशन",
                            "GPS और मैनुअल रनिंग ट्रैकर",
                            "सीमित व्यायाम और चयनित क्विज़"
                        ) else listOf(
                            "Basic dashboard & daily missions",
                            "GPS & manual running tracker",
                            "Core exercises & selected quizzes"
                        )
                        features.forEach { f ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = OlivePrimary)
                                Text(f, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // Pro plans (prices loaded from Firestore config/pricing)
            items(
                listOf(
                    Triple("PRO_MONTHLY", s.monthlyPlan, pricing.monthlyInr),
                    Triple("PRO_SIX_MONTH", s.sixMonthPlan, pricing.sixMonthInr),
                    Triple("PRO_YEARLY", s.yearlyPlan, pricing.yearlyInr)
                )
            ) { (planId, title, price) ->
                TacticalCard(borderColor = GoldAccent.copy(alpha = 0.6f)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${s.proPlan} • $title", style = MaterialTheme.typography.titleMedium, color = GoldAccent, fontWeight = FontWeight.Bold)
                            Text("₹$price", style = MaterialTheme.typography.headlineMedium, color = OlivePrimary, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = if (s.isHindi)
                                "पूर्ण 180-दिन प्लान • AI पर्सनल ट्रेनर • पूर्ण मॉक टेस्ट • PDF रिपोर्ट"
                            else
                                "Full 180-day program • AI personal trainer • Full mock tests • PDF reports",
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelMuted
                        )
                        Button(
                            onClick = { onSandboxCheckout(planId, price) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("${s.startSandboxCheckout} (₹$price)", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            if (payments.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    SectionHeader(title = s.paymentHistoryTitle, accentColor = GoldAccent)
                }
                items(payments, key = { it.id }) { pay ->
                    TacticalCard {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${pay.planId} • ₹${pay.amountInr}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${pay.gatewayRef} (${pay.mode})", style = MaterialTheme.typography.bodySmall, color = SteelMuted)
                            }
                            Text(pay.status, style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                        }
                    }
                }
            }
        }
    }
}
