package com.demobank.app.ui.testing

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId

/**
 * Automation hooks for BrowserStack / Appium.
 * Use [testHook] so tags export as resource-ids on Android.
 *
 * Feature map:
 *  - Biometrics → [BIOMETRIC_PROMPT], [BIOMETRIC_AUTHORIZE]
 *  - Camera / image injection → [CAMERA_PREVIEW], [CAMERA_CAPTURE]
 *  - Location / IP geo → [LOCATION_FETCH], [GEO_IP_STATUS]
 */
object TestTags {
    const val SPLASH_ROOT = "splash_root"
    const val DOMAIN_SELECTOR_ROOT = "domain_selector_root"
    const val DOMAIN_CARD_ECOMMERCE = "domain_card_ecommerce"
    const val DOMAIN_CARD_HEALTHCARE = "domain_card_healthcare"
    const val DOMAIN_CARD_BFSI = "domain_card_bfsi"
    const val DOMAIN_CARD_TRAVEL = "domain_card_travel"
    const val DOMAIN_CARD_STANDALONE = "domain_card_standalone"
    const val STANDALONE_HUB_ROOT = "standalone_hub_root"
    const val STANDALONE_ITEM_IMAGE = "standalone_item_image"
    const val STANDALONE_ITEM_BIOMETRIC = "standalone_item_biometric"
    const val STANDALONE_ITEM_VIDEO = "standalone_item_video"
    const val STANDALONE_ITEM_FILES = "standalone_item_files"
    const val STANDALONE_ITEM_AUDIO = "standalone_item_audio"
    const val STANDALONE_ITEM_BARCODE = "standalone_item_barcode"
    const val STANDALONE_ITEM_GEO = "standalone_item_geo"
    const val STANDALONE_ITEM_NETWORK = "standalone_item_network"
    const val STANDALONE_ITEM_GPS = "standalone_item_gps"
    const val STANDALONE_ITEM_OTP = "standalone_item_otp"
    const val STANDALONE_ITEM_DEEPLINK = "standalone_item_deeplink"
    const val DEEPLINK_OPEN = "hook_deeplink_open"
    const val DEEPLINK_INPUT = "hook_deeplink_input"
    const val DEEPLINK_STATUS = "hook_deeplink_status"

    const val REGISTER_NAME = "register_input_name"
    const val REGISTER_EMAIL = "register_input_email"
    const val REGISTER_PASSWORD = "register_input_password"
    const val REGISTER_SUBMIT = "register_btn_submit"

    const val CAMERA_PREVIEW = "hook_camera_preview"
    const val CAMERA_CAPTURE = "hook_camera_capture"
    const val VIDEO_OPEN_CAMERA = "hook_video_open_camera"
    const val VIDEO_FEED_STATUS = "hook_video_feed_status"
    const val VIDEO_RESTART_CAMERA = "hook_video_restart_camera"
    const val VIDEO_RECORD = "hook_video_record"
    const val VIDEO_SYSTEM_CAMERA = "hook_video_system_camera"
    const val VIDEO_PICK_GALLERY = "hook_video_pick_gallery"
    const val CAMERA_CAPTURE_HEALED = "btn_shutter_primary"
    const val DEPOSIT = "hook_deposit"
    const val DEPOSIT_HEALED = "btn_make_deposit"
    const val CONFIRM_DEPOSIT = "hook_confirm_deposit"
    const val CONFIRM_DEPOSIT_HEALED = "btn_confirm_credit"
    const val TOGGLE_VISUAL = "toggle_visual_diff"
    const val TOGGLE_SELF_HEAL = "toggle_self_heal"
    const val BIOMETRIC_AUTHORIZE = "hook_biometric_authorize"
    const val BIOMETRIC_PROMPT = "hook_biometric_prompt"
    const val LOCATION_FETCH = "hook_location_fetch"
    const val GEO_IP_STATUS = "hook_geo_ip_status"
    const val FILE_DOWNLOAD = "hook_file_download"
    const val FILE_UPLOAD = "hook_file_upload"
    const val BARCODE_VALUE = "hook_barcode_value"
    const val BARCODE_FORMAT = "hook_barcode_format"
    const val BARCODE_PAYLOAD = "hook_barcode_payload"
    const val BARCODE_OPEN = "hook_barcode_open"
    const val NETWORK_LOW_BANNER = "hook_network_low_banner"
    const val NETWORK_LOW_OK = "hook_network_low_ok"
    const val NETWORK_OFFLINE_DIALOG = "hook_network_offline_dialog"
    const val NETWORK_OFFLINE_OK = "hook_network_offline_ok"
}

@OptIn(ExperimentalComposeUiApi::class)
fun Modifier.testHook(tag: String): Modifier = this.semantics {
    testTag = tag
    testTagsAsResourceId = true
}
