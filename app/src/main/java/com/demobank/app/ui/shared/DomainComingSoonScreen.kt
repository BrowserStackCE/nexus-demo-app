package com.demobank.app.ui.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.theme.AppDomain
import com.demobank.app.ui.theme.LocalAppDomain

/**
 * Temporary hub shown after registration for domains whose screens
 * are not built yet. Lists the planned journey so routing can be verified.
 */
@Composable
fun DomainComingSoonScreen(
    title: String,
    plannedScreens: List<String>,
    onBackToDomains: () -> Unit
) {
    val domain = LocalAppDomain.current
    DemoBankScaffold(title = title, onBack = onBackToDomains) {
        Text(
            text = domainLabel(domain),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Routing is live. Domain screens will be generated after you approve this shell.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))
        plannedScreens.forEachIndexed { index, label ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Step ${index + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton(text = "Back to domains", onClick = onBackToDomains)
    }
}

private fun domainLabel(domain: AppDomain) = when (domain) {
    AppDomain.ECOMMERCE -> "E-commerce"
    AppDomain.HEALTHCARE -> "Healthcare"
    AppDomain.BFSI -> "BFSI"
    AppDomain.TRAVEL -> "Travel & Hospitality"
}
