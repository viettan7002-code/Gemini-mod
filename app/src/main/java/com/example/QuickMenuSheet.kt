package com.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CementBackground
import com.example.ui.theme.CementSurface
import com.example.ui.theme.CementSurfaceDeep
import com.example.ui.theme.CementSurfaceElevated
import com.example.ui.theme.CosmicCyan
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.LiquidOrange
import com.example.ui.theme.LiquidOrangeGlow
import com.example.ui.theme.LiquidOrangeSoft
import com.example.ui.theme.LiquidOrangeSubtle
import com.example.ui.theme.NeuHighlightLight
import com.example.ui.theme.NeuShadowDark
import com.example.ui.theme.OutlineCement
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryMuted
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickMenuSheet(
    uiState: AppUiState,
    onDismiss: () -> Unit,
    onNewChat: () -> Unit,
    onCaptureScreenshot: () -> Unit,
    onReloadPage: () -> Unit,
    onSelectPrompt: (PromptTemplate) -> Unit,
    onAddPrompt: (title: String, content: String) -> Unit,
    onDeletePrompt: (id: String) -> Unit,
    onSelectTheme: (AppVisualTheme) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onSelectAlias: (AppAliasOption) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAddPromptDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = Color(0xAA101216),
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                CementSurface.copy(alpha = 0.94f),
                                CementBackground.copy(alpha = 0.96f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                LiquidOrange.copy(alpha = 0.85f),
                                LiquidOrangeGlow.copy(alpha = 0.35f),
                                LiquidOrange.copy(alpha = 0.70f)
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Drag indicator bar
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(44.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(LiquidOrange.copy(alpha = 0.75f))
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(LiquidOrangeSubtle)
                                .border(1.dp, LiquidOrange, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = LiquidOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.menu_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimaryLight
                            )
                            Text(
                                text = stringResource(R.string.menu_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = LiquidOrangeSoft
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_quick_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = TextSecondaryMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Primary Actions Row: New Chat, Screenshot, Reload
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeumorphicActionTile(
                        title = stringResource(R.string.action_new_chat),
                        icon = Icons.Filled.AddComment,
                        accent = LiquidOrange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_chat_button"),
                        onClick = {
                            onDismiss()
                            onNewChat()
                        }
                    )
                    NeumorphicActionTile(
                        title = stringResource(R.string.action_screenshot_send),
                        icon = Icons.Filled.Screenshot,
                        accent = LiquidOrangeSoft,
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("capture_screenshot_button"),
                        onClick = onCaptureScreenshot
                    )
                    NeumorphicActionTile(
                        title = stringResource(R.string.action_reload),
                        icon = Icons.Filled.Refresh,
                        accent = TextSecondaryMuted,
                        modifier = Modifier
                            .weight(0.85f)
                            .testTag("reload_page_button"),
                        onClick = {
                            onDismiss()
                            onReloadPage()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))
                SectionDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Prompts & Gems Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionHeader(
                        icon = Icons.Filled.AutoAwesome,
                        title = stringResource(R.string.section_prompts),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { showAddPromptDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, LiquidOrange),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = LiquidOrangeSubtle,
                            contentColor = LiquidOrangeSoft
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("add_prompt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_add_prompt),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    uiState.prompts.forEach { prompt ->
                        PromptTemplateCard(
                            prompt = prompt,
                            onSelect = {
                                onDismiss()
                                onSelectPrompt(prompt)
                            },
                            onDelete = if (prompt.isCustom) {
                                { onDeletePrompt(prompt.id) }
                            } else {
                                null
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
                SectionDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Appearance Customization Section
                SectionHeader(
                    icon = Icons.Filled.Palette,
                    title = stringResource(R.string.section_appearance)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeChoiceRow(
                        label = stringResource(R.string.theme_cement_orange),
                        subtitle = "Nền #2B2E33 nổi khối & viền cam phát sáng",
                        swatchColor = CementBackground,
                        ringColor = LiquidOrange,
                        selected = uiState.selectedTheme == AppVisualTheme.CEMENT_ORANGE,
                        testTag = "theme_cement_orange_option",
                        onClick = { onSelectTheme(AppVisualTheme.CEMENT_ORANGE) }
                    )
                    ThemeChoiceRow(
                        label = stringResource(R.string.theme_cosmic_glass),
                        subtitle = "Kính lỏng tối vũ trụ kết hợp ánh xanh lam",
                        swatchColor = CosmicDeep,
                        ringColor = CosmicCyan,
                        selected = uiState.selectedTheme == AppVisualTheme.COSMIC_GLASS,
                        testTag = "theme_cosmic_glass_option",
                        onClick = { onSelectTheme(AppVisualTheme.COSMIC_GLASS) }
                    )
                    ThemeChoiceRow(
                        label = stringResource(R.string.theme_google_original),
                        subtitle = "Hiển thị nguyên bản không tiêm CSS tùy biến",
                        swatchColor = Color(0xFF1F1F1F),
                        ringColor = Color(0xFF9AA0A6),
                        selected = uiState.selectedTheme == AppVisualTheme.GOOGLE_ORIGINAL,
                        testTag = "theme_google_original_option",
                        onClick = { onSelectTheme(AppVisualTheme.GOOGLE_ORIGINAL) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Chat Surface Opacity Slider (50% - 95%)
                val opacityPercent = (uiState.chatOpacity * 100f).roundToInt()
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CementSurfaceDeep.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, LiquidOrange.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = null,
                                    tint = LiquidOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.opacity_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimaryLight
                                )
                            }
                            Text(
                                text = "$opacityPercent%",
                                style = MaterialTheme.typography.labelMedium,
                                color = LiquidOrangeSoft,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Slider(
                            value = uiState.chatOpacity,
                            onValueChange = onOpacityChange,
                            valueRange = PromptManager.MIN_OPACITY..PromptManager.MAX_OPACITY,
                            enabled = uiState.selectedTheme != AppVisualTheme.GOOGLE_ORIGINAL,
                            colors = SliderDefaults.colors(
                                thumbColor = LiquidOrange,
                                activeTrackColor = LiquidOrange,
                                inactiveTrackColor = CementSurfaceElevated
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_opacity_slider")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
                SectionDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // App Name & Icon Alias Switcher Section
                SectionHeader(
                    icon = Icons.Filled.Widgets,
                    title = stringResource(R.string.section_app_alias)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AliasOptionCard(
                        label = stringResource(R.string.alias_cement_name),
                        launcherName = stringResource(R.string.alias_cement_label),
                        iconRes = R.drawable.ic_app_orb_clean,
                        selected = uiState.selectedAlias == AppAliasOption.CEMENT_ORANGE,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alias_cement_option"),
                        onClick = { onSelectAlias(AppAliasOption.CEMENT_ORANGE) }
                    )
                    AliasOptionCard(
                        label = stringResource(R.string.alias_cosmic_name),
                        launcherName = stringResource(R.string.alias_cosmic_label),
                        iconRes = R.drawable.ic_launcher_cosmic,
                        selected = uiState.selectedAlias == AppAliasOption.COSMIC_GLASS,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alias_cosmic_option"),
                        onClick = { onSelectAlias(AppAliasOption.COSMIC_GLASS) }
                    )
                    AliasOptionCard(
                        label = stringResource(R.string.alias_minimal_name),
                        launcherName = stringResource(R.string.alias_minimal_label),
                        iconRes = R.drawable.ic_launcher_minimal,
                        selected = uiState.selectedAlias == AppAliasOption.MINIMAL,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alias_minimal_option"),
                        onClick = { onSelectAlias(AppAliasOption.MINIMAL) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showAddPromptDialog) {
        AddPromptDialog(
            onDismiss = { showAddPromptDialog = false },
            onSave = { title, content ->
                onAddPrompt(title, content)
                showAddPromptDialog = false
            }
        )
    }
}

@Composable
private fun NeumorphicActionTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = CementSurfaceElevated,
        border = BorderStroke(1.dp, LiquidOrange.copy(alpha = 0.55f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .drawBehind {
                drawRoundRect(
                    color = NeuHighlightLight,
                    topLeft = Offset(-2.dp.toPx(), -2.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(18.dp.toPx())
                )
                drawRoundRect(
                    color = NeuShadowDark,
                    topLeft = Offset(3.dp.toPx(), 4.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(18.dp.toPx())
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimaryLight,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PromptTemplateCard(
    prompt: PromptTemplate,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(16.dp),
        color = CementSurfaceElevated.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, LiquidOrange.copy(alpha = 0.42f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prompt_item_${prompt.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = prompt.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = prompt.content.trim(),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_prompt_${prompt.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.delete_prompt_cd),
                        tint = TextSecondaryMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun ThemeChoiceRow(
    label: String,
    subtitle: String,
    swatchColor: Color,
    ringColor: Color,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val borderColor = if (selected) LiquidOrange else OutlineCement
    val bgColor = if (selected) LiquidOrangeSubtle else CementSurfaceElevated.copy(alpha = 0.72f)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(2.dp, ringColor, CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimaryLight
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMuted
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = LiquidOrange,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun AliasOptionCard(
    label: String,
    launcherName: String,
    iconRes: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) LiquidOrangeSubtle else CementSurfaceElevated.copy(alpha = 0.78f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) LiquidOrange else OutlineCement
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, LiquidOrange.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) LiquidOrangeSoft else TextPrimaryLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = launcherName,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondaryMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = LiquidOrange,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimaryLight
        )
    }
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = OutlineCement.copy(alpha = 0.28f)
    )
}

@Composable
private fun AddPromptDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, content: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CementSurface,
        titleContentColor = TextPrimaryLight,
        textContentColor = TextPrimaryLight,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.dialog_add_prompt_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.dialog_prompt_title_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LiquidOrange,
                        unfocusedBorderColor = OutlineCement,
                        focusedLabelColor = LiquidOrangeSoft,
                        cursorColor = LiquidOrange
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_prompt_title_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(stringResource(R.string.dialog_prompt_content_label)) },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LiquidOrange,
                        unfocusedBorderColor = OutlineCement,
                        focusedLabelColor = LiquidOrangeSoft,
                        cursorColor = LiquidOrange
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_prompt_content_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, content) },
                enabled = title.isNotBlank() && content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LiquidOrange,
                    contentColor = CementSurfaceDeep
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("save_prompt_button")
            ) {
                Text(text = stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_prompt_button")
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = TextSecondaryMuted
                )
            }
        }
    )
}
