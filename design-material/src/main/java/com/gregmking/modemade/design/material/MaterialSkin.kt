package com.gregmking.modemade.design.material

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold as M3Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider as M3Slider
import androidx.compose.material3.Surface as M3Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text as M3Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import com.gregmking.modemade.design.api.ButtonKind
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.NavigationLayout
import com.gregmking.modemade.design.api.SeekRange
import com.gregmking.modemade.design.api.StatusKind
import com.gregmking.modemade.design.api.SurfaceTone
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.TextTone
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiSkin
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiTokens
import com.gregmking.modemade.design.api.normalizedProgress

/** Material 3 Expressive rendering, kept out of the neutral API. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
object MaterialSkin : UiSkin {
    @Composable
    override fun Theme(mode: ThemeMode, dynamicColor: Boolean, content: @Composable (UiTokens) -> Unit) {
        ExpressiveTheme(mode, dynamicColor, content)
    }

    @Composable
    override fun Scaffold(
        title: String, destinations: List<NavDestination>, selectedIndex: Int,
        onNavigate: (Int) -> Unit, modifier: Modifier, navigationLayout: NavigationLayout,
        actions: UiSlot?, accessory: UiSlot?, content: UiSlot,
    ) {
        val colors = Modemade.tokens.colors
        BoxWithConstraints(modifier.fillMaxSize()) {
            val rail = destinations.isNotEmpty() && when (navigationLayout) {
                NavigationLayout.Auto -> maxWidth >= 600.dp
                NavigationLayout.Bottom -> false
                NavigationLayout.Rail -> true
            }
            val bottom = destinations.isNotEmpty() && !rail
            M3Scaffold(
                containerColor = colors.page,
                contentColor = colors.onPage,
                topBar = {
                    TopAppBar(
                        title = { M3Text(title, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        actions = { actions?.invoke() },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.page, titleContentColor = colors.onPage),
                    )
                },
                bottomBar = {
                    if (accessory != null || bottom) Column {
                        if (accessory != null) Box(
                            Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                                .then(if (bottom) Modifier else Modifier.navigationBarsPadding()),
                        ) { accessory() }
                        if (bottom) {
                            NavigationBar {
                                destinations.forEachIndexed { index, destination ->
                                    NavigationBarItem(
                                        selected = index == selectedIndex,
                                        onClick = { onNavigate(index) },
                                        icon = destination.icon,
                                        label = { M3Text(destination.label) },
                                    )
                                }
                            }
                        }
                    }
                },
            ) { padding ->
                Row(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                    if (rail) {
                        NavigationRail(windowInsets = WindowInsets(0, 0, 0, 0)) {
                            destinations.forEachIndexed { index, destination ->
                                NavigationRailItem(
                                    selected = index == selectedIndex,
                                    onClick = { onNavigate(index) },
                                    icon = destination.icon,
                                    label = { M3Text(destination.label) },
                                )
                            }
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) { content() }
                }
            }
        }
    }

    @Composable
    override fun Surface(modifier: Modifier, tone: SurfaceTone, content: UiSlot) {
        val colors = Modemade.tokens.colors
        val (color, foreground) = when (tone) {
            SurfaceTone.Page -> colors.page to colors.onPage
            SurfaceTone.Surface -> colors.surface to colors.onSurface
            SurfaceTone.Raised -> colors.raised to colors.onRaised
            SurfaceTone.Selected -> colors.selected to colors.onSelected
        }
        M3Surface(
            modifier = modifier,
            color = color,
            contentColor = foreground,
            shape = if (tone == SurfaceTone.Page) androidx.compose.ui.graphics.RectangleShape else Modemade.tokens.shapes.surface,
            content = content,
        )
    }

    @Composable
    override fun Text(text: String, modifier: Modifier, role: TextRole, tone: TextTone, maxLines: Int) {
        val type = Modemade.tokens.typography
        val colors = Modemade.tokens.colors
        val style = when (role) {
            TextRole.Display -> type.display
            TextRole.Headline -> type.headline
            TextRole.Title -> type.title
            TextRole.Body -> type.body
            TextRole.Supporting -> type.supporting
            TextRole.Label -> type.label
        }
        val color = when (tone) {
            TextTone.Content -> LocalContentColor.current
            TextTone.Secondary -> colors.secondaryText
            TextTone.Accent -> colors.accent
            TextTone.Error -> colors.error
        }
        M3Text(text, modifier, color = color, style = style, maxLines = maxLines.coerceAtLeast(1),
            overflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis)
    }

    @Composable
    override fun Button(label: String, onClick: () -> Unit, modifier: Modifier, kind: ButtonKind, enabled: Boolean) {
        when (kind) {
            ButtonKind.Primary -> M3Button(onClick, modifier, enabled = enabled) { M3Text(label) }
            ButtonKind.Secondary -> OutlinedButton(onClick, modifier, enabled = enabled) { M3Text(label) }
            ButtonKind.Text -> TextButton(onClick, modifier, enabled = enabled) { M3Text(label) }
        }
    }

    @Composable
    override fun Toggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier,
        detail: String?, enabled: Boolean) {
        Row(
            modifier.fillMaxWidth().heightIn(min = 56.dp)
                .clip(Modemade.tokens.shapes.surface)
                .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                M3Text(label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.38f))
                detail?.let { M3Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
    }

    @Composable
    override fun ListRow(title: String, modifier: Modifier, subtitle: String?, leading: UiSlot?, trailing: UiSlot?,
        selected: Boolean?, stateDescription: String?, enabled: Boolean, onClick: (() -> Unit)?, onLongClick: (() -> Unit)?) {
        val colors = Modemade.tokens.colors
        var rowModifier = modifier.fillMaxWidth().clip(Modemade.tokens.shapes.surface)
        if (selected != null || stateDescription != null) {
            rowModifier = rowModifier.semantics {
                selected?.let { this.selected = it }
                stateDescription?.let { this.stateDescription = it }
            }
        }
        if (onClick != null) rowModifier = rowModifier.combinedClickable(
            enabled = enabled, role = Role.Button, onClick = onClick, onLongClick = onLongClick,
        )
        ListItem(
            headlineContent = { M3Text(title) },
            modifier = rowModifier,
            supportingContent = if (subtitle != null) { { M3Text(subtitle) } } else null,
            leadingContent = leading,
            trailingContent = trailing,
            colors = ListItemDefaults.colors(
                containerColor = if (selected == true) colors.selected else colors.surface,
                headlineColor = if (selected == true) colors.onSelected else colors.onSurface,
                supportingColor = if (selected == true) colors.onSelected else colors.secondaryText,
            ),
        )
    }

    @Composable
    override fun MediaTile(title: String, artwork: UiSlot, onClick: () -> Unit, modifier: Modifier, subtitle: String?, enabled: Boolean) {
        M3Surface(
            onClick = onClick, enabled = enabled, modifier = modifier.semantics { role = Role.Button },
            shape = Modemade.tokens.shapes.surface,
            color = Modemade.tokens.colors.surface,
            contentColor = Modemade.tokens.colors.onSurface,
        ) {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(Modemade.tokens.shapes.artwork)) { artwork() }
                M3Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                subtitle?.let { M3Text(it, style = MaterialTheme.typography.bodyMedium, color = Modemade.tokens.colors.secondaryText) }
            }
        }
    }

    @Composable
    override fun Dialog(title: String, message: String, confirmLabel: String, dismissLabel: String,
        onConfirm: () -> Unit, onDismiss: () -> Unit) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { M3Text(title) },
            text = { M3Text(message) },
            confirmButton = { TextButton(onConfirm) { M3Text(confirmLabel) } },
            dismissButton = { TextButton(onDismiss) { M3Text(dismissLabel) } },
        )
    }

    @Composable
    override fun Slider(value: Float, label: String, onValueChange: (Float) -> Unit, modifier: Modifier, enabled: Boolean) {
        val sanitized = normalizedProgress(value)
        M3Slider(
            value = sanitized ?: 0f,
            onValueChange = { normalizedProgress(it)?.let(onValueChange) },
            modifier = modifier.semantics { contentDescription = label },
            enabled = enabled && sanitized != null,
        )
    }

    @Composable
    override fun SeekBar(position: () -> Float?, label: String, onCommit: (Float) -> Unit, modifier: Modifier,
        enabled: Boolean, positionLabel: ((Float) -> String?)?, marks: List<Float>, highlights: List<SeekRange>,
        interactionKey: Any?, onPreviewChange: ((Float?) -> Unit)?) {
        MaterialSeekBar(position, label, onCommit, modifier, enabled, positionLabel, marks, highlights, interactionKey, onPreviewChange)
    }

    @Composable
    override fun Segmented(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
        if (labels.isEmpty()) return
        SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            labels.forEachIndexed { index, label ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index, labels.size),
                    onClick = { onSelect(index) },
                    selected = index == selectedIndex,
                    label = { M3Text(label) },
                )
            }
        }
    }

    @Composable
    override fun MiniPlayer(title: String, subtitle: String?, artwork: UiSlot, playing: Boolean, toggleLabel: String,
        openLabel: String, onToggle: () -> Unit, onOpen: () -> Unit, modifier: Modifier) {
        val shape = Modemade.tokens.shapes.surface
        M3Surface(modifier.padding(horizontal = 8.dp, vertical = 4.dp), shape = shape,
            color = Modemade.tokens.colors.raised, contentColor = Modemade.tokens.colors.onRaised) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.weight(1f).clip(shape).combinedClickable(role = Role.Button, onClick = onOpen)
                        .semantics { contentDescription = openLabel }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(Modifier.size(48.dp).clip(Modemade.tokens.shapes.artwork)) { artwork() }
                    Column(Modifier.weight(1f)) {
                        M3Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        subtitle?.let { M3Text(it, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
                IconButton(onClick = onToggle, modifier = Modifier.size(48.dp).semantics { contentDescription = toggleLabel }) {
                    TransportGlyph(if (playing) Glyph.Pause else Glyph.Play)
                }
            }
        }
    }

    @Composable
    override fun Transport(playing: Boolean, toggleLabel: String, onToggle: () -> Unit, modifier: Modifier,
        before: LabeledAction?, after: LabeledAction?, enabled: Boolean) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically) {
            before?.let {
                IconButton(onClick = it.onClick, enabled = enabled && it.enabled, modifier = Modifier.size(48.dp).semantics { contentDescription = it.label }) {
                    it.icon?.invoke() ?: TransportGlyph(Glyph.Previous)
                }
            }
            FilledIconButton(onClick = onToggle, enabled = enabled,
                modifier = Modifier.size(72.dp).semantics { contentDescription = toggleLabel }) {
                TransportGlyph(if (playing) Glyph.Pause else Glyph.Play, size = 32.dp)
            }
            after?.let {
                IconButton(onClick = it.onClick, enabled = enabled && it.enabled, modifier = Modifier.size(48.dp).semantics { contentDescription = it.label }) {
                    it.icon?.invoke() ?: TransportGlyph(Glyph.Next)
                }
            }
        }
    }

    @Composable
    override fun Status(kind: StatusKind, title: String, modifier: Modifier, detail: String?, action: LabeledAction?) {
        Column(modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (kind == StatusKind.Loading) CircularProgressIndicator()
            M3Text(title, style = MaterialTheme.typography.titleLarge,
                color = if (kind == StatusKind.Error) Modemade.tokens.colors.error else LocalContentColor.current,
                textAlign = TextAlign.Center)
            detail?.let { M3Text(it, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center) }
            action?.let { M3Button(it.onClick, enabled = it.enabled) { M3Text(it.label) } }
        }
    }
}

private enum class Glyph { Play, Pause, Previous, Next }

/** Simple original geometric transport glyphs. Button semantics carry the caller's labels. */
@Composable
private fun TransportGlyph(glyph: Glyph, size: androidx.compose.ui.unit.Dp = 24.dp) {
    val color = LocalContentColor.current
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        fun x(fraction: Float): Float = w * fraction
        fun y(fraction: Float): Float = h * fraction
        fun triangle(left: Float, right: Float) {
            val path = Path().apply {
                moveTo(x(left), y(0.16f)); lineTo(x(right), y(0.5f)); lineTo(x(left), y(0.84f)); close()
            }
            drawPath(path, color)
        }
        when (glyph) {
            Glyph.Play -> triangle(0.27f, 0.82f)
            Glyph.Pause -> {
                drawRect(color, Offset(x(0.24f), y(0.18f)), Size(x(0.18f), y(0.64f)))
                drawRect(color, Offset(x(0.58f), y(0.18f)), Size(x(0.18f), y(0.64f)))
            }
            Glyph.Previous, Glyph.Next -> {
                // Navigation chrome mirrors in RTL, so align the glyph with that direction.
                val preceding = (glyph == Glyph.Previous) != (layoutDirection == LayoutDirection.Rtl)
                if (preceding) {
                    triangle(0.76f, 0.28f)
                    drawRect(color, Offset(x(0.16f), y(0.16f)), Size(x(0.09f), y(0.68f)))
                } else {
                    triangle(0.24f, 0.72f)
                    drawRect(color, Offset(x(0.75f), y(0.16f)), Size(x(0.09f), y(0.68f)))
                }
            }
        }
    }
}
