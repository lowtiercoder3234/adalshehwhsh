package com.cleary.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cleary.app.ui.theme.ClearyColors
import com.cleary.app.ui.theme.ClearyPillShape
import com.cleary.app.ui.theme.ClearyRadius
import com.cleary.app.ui.theme.LocalClearyDark
import com.cleary.app.ui.theme.LocalClearyGlass

/*
 * Shared building blocks for the Apple-style look:
 *  - a big left-aligned title that collapses into a small centered title in a translucent bar
 *  - "inset grouped" lists: white rounded groups on the parchment background, hairline dividers
 *  - full-pill buttons, soft icon tiles, bottom-sheet menus
 * Screens are built from these so spacing and shape stay consistent everywhere.
 */

/** Secondary text color: readable but quiet, in both light and dark. */
@Composable
fun clearyMuted(): Color =
    if (LocalClearyDark.current) ClearyColors.BodyMutedOnDark else ClearyColors.InkMuted48

// ---------------------------------------------------------------------------------------------
// Frosted glass
// ---------------------------------------------------------------------------------------------

/** Translucent fill only (used for rows inside a group, where borders would double up). */
@Composable
fun Modifier.glassFill(shape: Shape): Modifier {
    val dark = LocalClearyDark.current
    return if (LocalClearyGlass.current) {
        clip(shape).background(if (dark) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.66f))
    } else {
        clip(shape).background(MaterialTheme.colorScheme.surface)
    }
}

/** Frosted-glass card: translucent fill plus a thin light-catching border. */
@Composable
fun Modifier.glassSurface(shape: Shape): Modifier {
    val dark = LocalClearyDark.current
    return if (LocalClearyGlass.current) {
        val border = if (dark) {
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.06f)))
        } else {
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.07f)))
        }
        glassFill(shape).border(1.dp, border, shape)
    } else {
        clip(shape).background(MaterialTheme.colorScheme.surface)
    }
}

/** Bar color for the top/bottom bars: translucent glass when enabled, solid otherwise. */
@Composable
private fun barColor(): Color {
    val background = MaterialTheme.colorScheme.background
    return if (LocalClearyGlass.current) background.copy(alpha = 0.72f) else background
}

// ---------------------------------------------------------------------------------------------
// Top bar + screen scaffolds
// ---------------------------------------------------------------------------------------------

/**
 * Transparent while the large title is on screen; once it scrolls away, the small title fades in
 * over a near-opaque bar with a hairline underneath (the "translucent bar" look).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClearyTopBar(
    title: String,
    collapsed: Boolean,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val solid = barColor()
    val container by animateColorAsState(
        targetValue = if (collapsed) solid else Color.Transparent,
        label = "topBarContainer"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        label = "topBarTitleAlpha"
    )
    Column {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.alpha(titleAlpha)
                )
            },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = container,
                scrolledContainerColor = container,
                navigationIconContentColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onBackground,
                actionIconContentColor = MaterialTheme.colorScheme.primary
            )
        )
        HorizontalDivider(
            color = if (collapsed) MaterialTheme.colorScheme.outlineVariant else Color.Transparent
        )
    }
}

/** A scrolling screen with a large title. Add content with LazyColumn-style item/groupedItems calls. */
@Composable
fun ClearyListScreen(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: LazyListScope.() -> Unit
) {
    val listState = rememberLazyListState()
    val collapsed by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 60 }
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = { ClearyTopBar(title = title, collapsed = collapsed, onBack = onBack, actions = actions) },
        bottomBar = bottomBar
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item(key = "__large_title") { LargeTitle(title = title, subtitle = subtitle) }
            content()
        }
    }
}

/** A non-scrolling screen (forms, review, quiz) with a small centered title. */
@Composable
fun ClearyPlainScreen(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = { ClearyTopBar(title = title, collapsed = true, onBack = onBack, actions = actions) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp),
            content = content
        )
    }
}

/** Bottom bar that holds a single primary action (e.g. "Start review"). */
@Composable
fun ClearyActionBar(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(barColor())
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        content = content
    )
}

@Composable
private fun LargeTitle(title: String, subtitle: String?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 16.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (subtitle != null) {
            Spacer(Modifier.size(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = clearyMuted())
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Grouped lists
// ---------------------------------------------------------------------------------------------

/** Small caption above a group. */
@Composable
fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = clearyMuted(),
        modifier = Modifier.fillMaxWidth().padding(start = 32.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
    )
}

/** Small explanation under a group. */
@Composable
fun SectionFooter(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = clearyMuted(),
        modifier = Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 8.dp)
    )
}

/** One rounded white group; put ClearyRow / dividers inside. */
@Composable
fun GroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .glassSurface(RoundedCornerShape(ClearyRadius.lg)),
        content = content
    )
}

/** Inset hairline between rows inside a GroupCard. */
@Composable
fun GroupDivider(start: Dp = 16.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = start),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

/**
 * A list of rows drawn as one rounded group: first row rounds the top corners, last row the
 * bottom corners, with an inset divider between rows. Works inside a LazyColumn.
 */
fun <T> LazyListScope.groupedItems(
    items: List<T>,
    key: (T) -> Any,
    dividerStart: Dp = 16.dp,
    row: @Composable (T) -> Unit
) {
    itemsIndexed(items, key = { _, item -> key(item) }) { index, item ->
        val first = index == 0
        val last = index == items.lastIndex
        val radius = ClearyRadius.lg
        val shape = RoundedCornerShape(
            topStart = if (first) radius else 0.dp,
            topEnd = if (first) radius else 0.dp,
            bottomStart = if (last) radius else 0.dp,
            bottomEnd = if (last) radius else 0.dp
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .glassFill(shape)
        ) {
            row(item)
            if (!last) GroupDivider(start = dividerStart)
        }
    }
}

/** A single list row: optional leading tile, title + subtitle, optional trailing content. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ClearyRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    titleColor: Color = Color.Unspecified,
    maxLines: Int = 2,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    val clickModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(onClick = { onClick?.invoke() }, onLongClick = onLongClick)
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(clickModifier)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (titleColor == Color.Unspecified) MaterialTheme.colorScheme.onSurface else titleColor,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = clearyMuted(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

/** The small ">" shown at the end of rows that open something. */
@Composable
fun Chevron() {
    Icon(
        Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = clearyMuted()
    )
}

/** Blue pill with a number, e.g. cards due. */
@Composable
fun CountBadge(count: Int) {
    Box(
        modifier = Modifier
            .clip(ClearyPillShape)
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 9.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            count.toString(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Icon tiles
// ---------------------------------------------------------------------------------------------

/** Soft rounded tile with an icon, tinted with [tint]. */
@Composable
fun IconTile(icon: ImageVector, modifier: Modifier = Modifier, tint: Color = MaterialTheme.colorScheme.primary) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(ClearyRadius.md))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

/** Soft rounded tile with one letter, tinted with [tint]. */
@Composable
fun LetterTile(text: String, modifier: Modifier = Modifier, tint: Color = MaterialTheme.colorScheme.primary) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(ClearyRadius.md))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = tint)
    }
}

/** Simple folder glyph (not in the core icon set, so drawn here). */
val FolderIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Folder",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).path(fill = SolidColor(Color.Black)) {
        moveTo(2f, 5f)
        lineTo(10f, 5f)
        lineTo(12.5f, 7.5f)
        lineTo(22f, 7.5f)
        lineTo(22f, 19f)
        lineTo(2f, 19f)
        close()
    }.build()
}

/** Orange used for quiz decks, to tell them apart from card decks at a glance. */
val QuizTint = Color(0xFFFF9500)

// ---------------------------------------------------------------------------------------------
// Buttons + fields
// ---------------------------------------------------------------------------------------------

enum class PillKind { Primary, Tonal, Destructive }

/** The app's button: a full pill, flat, 50dp tall. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    kind: PillKind = PillKind.Primary
) {
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (kind) {
        PillKind.Primary -> scheme.primary to scheme.onPrimary
        PillKind.Tonal -> scheme.secondaryContainer to scheme.primary
        PillKind.Destructive -> scheme.errorContainer to scheme.error
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = ClearyPillShape,
        modifier = modifier.fillMaxWidth().heightIn(min = 50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = scheme.onSurface.copy(alpha = 0.10f),
            disabledContentColor = scheme.onSurface.copy(alpha = 0.38f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
            disabledElevation = 0.dp
        )
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

/** Rounded, hairline-bordered text field that matches the grouped cards. */
@Composable
fun ClearyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = false,
    isError: Boolean = false,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    minLines: Int = 1
) {
    val scheme = MaterialTheme.colorScheme
    val fieldFill = if (!LocalClearyGlass.current) {
        scheme.surface
    } else if (LocalClearyDark.current) {
        Color.White.copy(alpha = 0.07f)
    } else {
        Color.White.copy(alpha = 0.60f)
    }
    val placeholderSlot: (@Composable () -> Unit)? =
        if (placeholder != null) {
            { Text(placeholder) }
        } else {
            null
        }
    val supportingSlot: (@Composable () -> Unit)? =
        if (supportingText != null) {
            { Text(supportingText) }
        } else {
            null
        }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        placeholder = placeholderSlot,
        supportingText = supportingSlot,
        isError = isError,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else minLines,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(ClearyRadius.md),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = scheme.primary,
            unfocusedBorderColor = scheme.outline,
            focusedContainerColor = fieldFill,
            unfocusedContainerColor = fieldFill
        )
    )
}

/** iOS-style segmented control: a pill track with a raised pill under the selected option. */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ClearyPillShape)
            .background(scheme.onSurface.copy(alpha = 0.08f))
            .padding(3.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(ClearyPillShape)
                    .background(if (selected) scheme.surface else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) scheme.onSurface else clearyMuted()
                )
            }
        }
    }
}

/** Borderless text field meant to sit inside a GroupCard (like a Settings "Name" row). */
@Composable
fun GroupTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(placeholder) },
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        )
    )
}

/** Thin pill-shaped progress bar used at the top of review and quiz sessions. */
@Composable
fun ClearyProgressBar(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(ClearyPillShape)
            .background(MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Empty state
// ---------------------------------------------------------------------------------------------

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 40.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = clearyMuted(),
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.size(8.dp))
            PillButton(text = actionLabel, onClick = onAction, modifier = Modifier.width(200.dp))
        }
    }
}
