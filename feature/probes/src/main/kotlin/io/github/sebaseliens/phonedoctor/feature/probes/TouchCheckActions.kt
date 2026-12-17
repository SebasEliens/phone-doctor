package io.github.sebaseliens.phonedoctor.feature.probes

/** Callbacks of the touch check-up, bundled so the content keeps a short signature. */
internal data class TouchCheckActions(
    val onClose: () -> Unit = {},
    val onStart: () -> Unit = {},
    val onTap: () -> Unit = {},
    val onSkipStep: () -> Unit = {},
    val onDragCell: (Int) -> Unit = {},
    val onDragDone: () -> Unit = {},
    val onSaveBaseline: () -> Unit = {},
    val onOpenReport: () -> Unit = {},
)
