package io.github.sebaseliens.phonedoctor.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart

@get:StringRes
val ReplaceablePart.nameRes: Int
    get() =
        when (this) {
            ReplaceablePart.BATTERY -> R.string.part_battery
            ReplaceablePart.DISPLAY -> R.string.part_display
            ReplaceablePart.USB_C_AND_LOUDSPEAKER -> R.string.part_usb_c_and_loudspeaker
            ReplaceablePart.CAMERAS_AND_EARPIECE -> R.string.part_cameras_and_earpiece
            ReplaceablePart.TOP_UNIT -> R.string.part_top_unit
        }

@Composable
fun partName(part: ReplaceablePart): String = stringResource(part.nameRes)
