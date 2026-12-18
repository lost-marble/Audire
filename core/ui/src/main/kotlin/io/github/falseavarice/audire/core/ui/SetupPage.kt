package io.github.falseavarice.audire.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.falseavarice.audire.core.strings.R
import io.github.falseavarice.audire.core.ui.icons.AudireIcons

enum class SetupStep {
  Welcome,
  Library,
  Playback,
  Complete,
}

@Composable
fun SetupPage(
  modifier: Modifier = Modifier,
  step: SetupStep? = null,
  onBack: (() -> Unit)? = null,
  actions: (@Composable ColumnScope.() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  BoxWithConstraints(
    modifier = modifier.fillMaxSize().safeDrawingPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    // On short windows let the actions scroll with the page instead of covering its content.
    val inlineActions = maxHeight < 420.dp
    Column(
      modifier = Modifier.widthIn(max = 520.dp).fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (onBack != null) SetupNavigation(onBack, step)
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
      ) {
        content()
        if (inlineActions && actions != null) actions()
      }
      if (!inlineActions && actions != null) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
          content = actions,
        )
      }
    }
  }
}

@Composable
fun SetupNavigation(
  onBack: () -> Unit,
  step: SetupStep?,
  modifier: Modifier = Modifier,
) {
  Box(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
    IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
      Icon(AudireIcons.ArrowBack, contentDescription = stringResource(R.string.common_action_back))
    }
    if (step != null) {
      Row(
        modifier = Modifier.progressSemantics((step.ordinal + 1f) / SetupStep.entries.size),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        for (segment in SetupStep.entries) {
          val color = if (segment <= step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
          Spacer(Modifier.size(width = 20.dp, height = 4.dp).background(color, CircleShape))
        }
      }
    }
  }
}

@Composable
fun SetupHeading(
  icon: ImageVector,
  title: String,
  description: String,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    GlassFeatureIcon(icon, modifier = Modifier.padding(bottom = 8.dp))
    Text(
      text = title,
      modifier = Modifier.semantics { heading() },
      style = MaterialTheme.typography.headlineMedium,
      textAlign = TextAlign.Center,
    )
    Text(
      text = description,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}
