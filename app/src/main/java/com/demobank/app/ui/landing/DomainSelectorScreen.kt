package com.demobank.app.ui.landing

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.R
import com.demobank.app.ui.i18n.displaySubtitle
import com.demobank.app.ui.i18n.displayTitle
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import com.demobank.app.ui.theme.AppDomain
import com.demobank.app.viewmodel.DemoBankViewModel

private data class DomainCardModel(
    val domain: AppDomain,
    val icon: ImageVector,
    val testTag: String,
    val gradient: List<Color>
)

@Composable
fun DomainSelectorScreen(
    viewModel: DemoBankViewModel,
    onDomainSelected: (AppDomain) -> Unit,
    onOpenStandalone: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cards = listOf(
        DomainCardModel(
            domain = AppDomain.ECOMMERCE,
            icon = Icons.Default.ShoppingBag,
            testTag = TestTags.DOMAIN_CARD_ECOMMERCE,
            gradient = listOf(Color(0xFFE85D04), Color(0xFF7B2CBF))
        ),
        DomainCardModel(
            domain = AppDomain.HEALTHCARE,
            icon = Icons.Default.LocalHospital,
            testTag = TestTags.DOMAIN_CARD_HEALTHCARE,
            gradient = listOf(Color(0xFF0D9488), Color(0xFF38BDF8))
        ),
        DomainCardModel(
            domain = AppDomain.BFSI,
            icon = Icons.Default.AccountBalance,
            testTag = TestTags.DOMAIN_CARD_BFSI,
            gradient = listOf(Color(0xFF0B3D91), Color(0xFFC9A227))
        ),
        DomainCardModel(
            domain = AppDomain.TRAVEL,
            icon = Icons.Default.FlightTakeoff,
            testTag = TestTags.DOMAIN_CARD_TRAVEL,
            gradient = listOf(Color(0xFFE85A4F), Color(0xFF14B8A6))
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testHook(TestTags.DOMAIN_SELECTOR_ROOT)
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.choose_domain),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.choose_domain_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))

        DemoToggleRow(
            title = stringResource(R.string.toggle_visual_title),
            subtitle = stringResource(R.string.toggle_visual_sub),
            checked = uiState.visualDiffEnabled,
            testTag = TestTags.TOGGLE_VISUAL,
            onCheckedChange = { viewModel.setVisualDiffEnabled(it) }
        )
        Spacer(Modifier.height(10.dp))
        DemoToggleRow(
            title = stringResource(R.string.toggle_self_heal_title),
            subtitle = stringResource(R.string.toggle_self_heal_sub),
            checked = uiState.selfHealEnabled,
            testTag = TestTags.TOGGLE_SELF_HEAL,
            onCheckedChange = { viewModel.setSelfHealEnabled(it) }
        )
        Spacer(Modifier.height(24.dp))

        cards.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                row.forEach { card ->
                    DomainCard(
                        model = card,
                        modifier = Modifier.weight(1f),
                        onClick = { onDomainSelected(card.domain) }
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
        }

        StandaloneDemoCard(onClick = onOpenStandalone)
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DemoToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .testHook(testTag)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun DomainCard(
    model: DomainCardModel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val title = model.domain.displayTitle()
    Box(
        modifier = modifier
            .height(180.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(model.gradient))
            .testHook(model.testTag)
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = model.icon,
                    contentDescription = title,
                    tint = Color.White
                )
            }
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = model.domain.displaySubtitle(),
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun StandaloneDemoCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1F2937), Color(0xFF4F46E5))))
            .testHook(TestTags.DOMAIN_CARD_STANDALONE)
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = stringResource(R.string.standalone_tile_title),
                    tint = Color.White
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.standalone_tile_title),
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.standalone_tile_sub),
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
