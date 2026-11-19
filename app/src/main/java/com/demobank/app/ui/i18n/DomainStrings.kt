package com.demobank.app.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.demobank.app.R
import com.demobank.app.ui.theme.AppDomain
import com.demobank.app.util.PhoneNumberHelper

@Composable
fun AppDomain.displayTitle(): String = stringResource(
    when (this) {
        AppDomain.ECOMMERCE -> R.string.domain_ecommerce
        AppDomain.HEALTHCARE -> R.string.domain_healthcare
        AppDomain.BFSI -> R.string.domain_bfsi
        AppDomain.TRAVEL -> R.string.domain_travel
    }
)

@Composable
fun AppDomain.displaySubtitle(): String = stringResource(
    when (this) {
        AppDomain.ECOMMERCE -> R.string.domain_ecommerce_sub
        AppDomain.HEALTHCARE -> R.string.domain_healthcare_sub
        AppDomain.BFSI -> R.string.domain_bfsi_sub
        AppDomain.TRAVEL -> R.string.domain_travel_sub
    }
)

@Composable
fun AppDomain.registerSubtitle(): String = stringResource(
    when (this) {
        AppDomain.ECOMMERCE -> R.string.register_sub_ecommerce
        AppDomain.HEALTHCARE -> R.string.register_sub_healthcare
        AppDomain.BFSI -> R.string.register_sub_bfsi
        AppDomain.TRAVEL -> R.string.register_sub_travel
    }
)

@Composable
fun PhoneNumberHelper.SimRegion.displayLabel(): String = stringResource(
    when (this) {
        PhoneNumberHelper.SimRegion.AU -> R.string.region_australia
        PhoneNumberHelper.SimRegion.IN -> R.string.region_india
        PhoneNumberHelper.SimRegion.US -> R.string.region_usa
        PhoneNumberHelper.SimRegion.UK -> R.string.region_uk
        PhoneNumberHelper.SimRegion.DE -> R.string.region_germany
    }
)
