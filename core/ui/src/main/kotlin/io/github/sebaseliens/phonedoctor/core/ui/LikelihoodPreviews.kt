package io.github.sebaseliens.phonedoctor.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.sebaseliens.phonedoctor.core.model.Likelihood

@Preview(showBackground = true, widthDp = 320)
@Composable
private fun LikelihoodBarPreview() {
    MaterialTheme { LikelihoodBar(Likelihood(0.65, 0.9)) }
}
