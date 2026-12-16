package com.kankoda.langlot.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.kankoda.langlot.Langlot
import com.kankoda.langlot.LanglotCandidate
import com.kankoda.langlot.LanglotLanguage

/** This screen lets you type text, and shows the Langlot candidates for it above the text editor. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(context: DemoContext) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        context.refreshDownloads()
        focusRequester.requestFocus()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().imePadding(),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { ClearButton(context) },
                actions = { LanguagePicker(context) },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Status(context)
            CandidateBar(context)
            HorizontalDivider()
            Editor(context, Modifier.weight(1f).focusRequester(focusRequester))
        }
    }
}

// Toolbar

@Composable
private fun ClearButton(context: DemoContext) {
    IconButton(onClick = context::clearText, enabled = context.text.text.isNotEmpty()) {
        Icon(Icons.Default.Delete, contentDescription = "Clear")
    }
}

@Composable
private fun LanguagePicker(context: DemoContext) {
    var isExpanded by remember { mutableStateOf(false) }
    val selected = context.selectedLanguage
    val languages = remember { Langlot.supportedLanguages.sortedBy { it.displayName.lowercase() } }

    Box {
        TextButton(onClick = { isExpanded = true }) {
            Text(selected.displayName)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = isExpanded, onDismissRequest = { isExpanded = false }) {
            if (selected in context.downloadedLanguages) {
                DropdownMenuItem(
                    text = { Text("Remove Download", color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    },
                    onClick = {
                        isExpanded = false
                        context.removeDownload(selected)
                    },
                )
                HorizontalDivider()
            }
            languages.forEach { language ->
                DropdownMenuItem(
                    text = {
                        Text(language.displayName, fontWeight = if (language == selected) FontWeight.Bold else null)
                    },
                    leadingIcon = {
                        // Downloaded languages have a check mark
                        if (language in context.downloadedLanguages) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Downloaded")
                        } else {
                            Spacer(Modifier.size(24.dp))
                        }
                    },
                    onClick = {
                        isExpanded = false
                        context.setLanguage(language)
                    },
                )
            }
        }
    }
}

// Status

@Composable
private fun Status(context: DemoContext) {
    val error = context.error
    val progress = context.downloadProgress
    val name = context.selectedLanguage.displayName
    when {
        error != null -> StatusRow {
            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(8.dp))
            Text(
                text = error.message ?: error.toString(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        progress != null -> StatusRow {
            Column {
                Text("Downloading $name…", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(progress = { progress.toFloat() }, modifier = Modifier.fillMaxWidth())
            }
        }
        context.isLoading -> StatusRow {
            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text("Loading $name…", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun StatusRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

// Candidates

@Composable
private fun CandidateBar(context: DemoContext) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(MaterialTheme.colorScheme.surfaceContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (context.candidates.isEmpty()) {
            Text(
                text = if (context.loadedLanguage == null) "No language loaded" else "No suggestions",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            context.candidates.forEach { candidate ->
                CandidateButton(candidate) { context.apply(candidate) }
            }
        }
    }
}

@Composable
private fun CandidateButton(candidate: LanglotCandidate, onClick: () -> Unit) {
    val background = if (candidate.isAutocorrect) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (candidate.isNonWord) "“${candidate.text}”" else candidate.text,
            fontWeight = if (candidate.isAutocorrect) FontWeight.Bold else FontWeight.Normal,
        )
        candidate.badge?.let {
            Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// Editor

@Composable
private fun Editor(context: DemoContext, modifier: Modifier = Modifier) {
    TextField(
        value = context.text,
        onValueChange = context::updateText,
        modifier = modifier.fillMaxWidth(),
        // Turn off the keyboard's own suggestions, to only see the ones from Langlot
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
        ),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

private val LanglotLanguage.displayName: String
    get() = locale.getDisplayName()

/** A short label that describes special candidates. */
private val LanglotCandidate.badge: String?
    get() = when {
        isAutocorrect -> "autocorrect"
        isNewCompound -> "compound"
        else -> null
    }
