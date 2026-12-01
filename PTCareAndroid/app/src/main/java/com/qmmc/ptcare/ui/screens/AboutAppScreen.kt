package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.R
import com.qmmc.ptcare.ui.components.PtCareTopBar
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

/**
 * About App & Clinical Safety Disclaimer Screen (Pages 26 & 30).
 */
@Composable
fun AboutAppScreen(
    onBackClick: () -> Unit
) {
    val colors = PtCareTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        PtCareTopBar(
            title = "About App",
            trailingActionLabel = "Back",
            onTrailingActionClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(PtCareDimens.ScreenHorizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PtCareDimens.SectionSpacing)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_brand_ptcare_header),
                contentDescription = "QMMC Department of Physical Medicine and Rehabilitation, PT-CARE Mobile Physical Therapy Application, in partnership with T.I.P.",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .heightIn(max = 240.dp)
            )

            Surface(
                shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
                color = colors.surfaceCard,
                border = BorderStroke(
                    width = if (colors.isHighContrast) 2.dp else 1.dp,
                    color = colors.border
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(id = R.string.about_disclaimer),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }

            Text(
                text = "Version 1.0.0 · Frontend Preview (WCAG 2.2 Level AA)",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
