package com.breakyuna.esjzone.ui.page

import com.breakyuna.esjzone.ui.designsystem.contentArrival
import com.breakyuna.esjzone.ui.designsystem.AppDialog
import androidx.compose.foundation.background
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.Context
import android.content.Intent
import com.breakyuna.esjzone.ui.designsystem.GlobalToast as Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.designsystem.accountContentWidth
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.AppDestination
import com.breakyuna.esjzone.util.AppLogger
import com.breakyuna.esjzone.util.LogEntry
import com.breakyuna.esjzone.util.LogLevel

/** Diagnostics surface. AppLogger remains the sole owner of redaction and persistence. */
object LogsPage : AppDestination {
    private fun readResolve(): Any = LogsPage

    // Keep the persisted Navigation 3 route independent of Kotlin's generated
    // object class name so Settings -> System Logs can always be restored.
    override val key: String = "LogsPage"

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(navigator: AppNavigator) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val failed = stringResource(R.string.logs_export_failed)
        val clearedToast = stringResource(R.string.logs_cleared_toast)
        val shareLabel = stringResource(R.string.logs_share)
        val logs by AppLogger.logsFlow.collectAsStateWithLifecycle()
        val crashReport by AppLogger.crashReportFlow.collectAsStateWithLifecycle()
        var filter by remember { mutableStateOf<LogLevel?>(null) }
        var query by remember { mutableStateOf("") }
        var clearDialog by remember { mutableStateOf(false) }
        var crashDialog by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { AppLogger.refreshCrashReport() }

        val visible = remember(logs, filter, query) {
            logs.asReversed().filter { entry ->
                (filter == null || entry.level == filter) &&
                    (query.isBlank() || entry.tag.contains(query, true) || entry.message.contains(query, true) || entry.stackTrace.orEmpty().contains(query, true))
            }.distinctBy { it.id }
        }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.system_logs), style = AppTypography.titleLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                    navigationIcon = { BackIconButton { navigator.pop() } },
                    actions = {
                        if (crashReport != null) IconButton(onClick = { crashDialog = true }) { Icon(Icons.Filled.BugReport, stringResource(R.string.logs_crash_report_btn), tint = logCrashErrorColor()) }
                        IconButton(onClick = {
                            scope.launch {
                                val text = withContext(Dispatchers.Default) { AppLogger.exportLogsText() }
                                copyText(context, text, preferEnd = true)
                            }
                        }) { Icon(Icons.Filled.ContentCopy, stringResource(R.string.logs_copy_all)) }
                        IconButton(onClick = {
                            scope.launch {
                                try {
                                    val uri = withContext(Dispatchers.IO) {
                                        val directory = File(context.cacheDir, "shared_logs")
                                        check(directory.isDirectory || directory.mkdirs())
                                        val expiry = System.currentTimeMillis() - 86_400_000L
                                        directory.listFiles()?.filter { it.lastModified() < expiry }?.forEach { it.delete() }
                                        val file = File.createTempFile("esjzone-", ".txt", directory)
                                        file.writeText(AppLogger.exportLogsText())
                                        FileProvider.getUriForFile(context, "${context.packageName}.log-share", file)
                                    }
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        clipData = ClipData.newRawUri(shareLabel, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    val chooser = Intent.createChooser(intent, shareLabel).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(chooser)
                                } catch (error: CancellationException) {
                                    throw error
                                } catch (_: Exception) {
                                    Toast.makeText(context, failed, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }) { Icon(Icons.Filled.Share, shareLabel) }
                        IconButton(onClick = { clearDialog = true }) { Icon(Icons.Filled.Delete, stringResource(R.string.logs_clear)) }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).accountContentWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.lg, vertical = AppSpacing.sm),
                    singleLine = true,
                    shape = AppShapes.pill,
                    textStyle = AppTypography.bodyMedium,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    placeholder = { Text(stringResource(R.string.logs_search_placeholder)) },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = { if (query.isNotBlank()) IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, null) } }
                )
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = AppSpacing.lg), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    LogFilter(null, stringResource(R.string.logs_filter_all), logs.size, filter == null) { filter = null }
                    LogFilter(LogLevel.CRASH, stringResource(R.string.logs_filter_crash), logs.count { it.level == LogLevel.CRASH }, filter == LogLevel.CRASH) { filter = if (filter == LogLevel.CRASH) null else LogLevel.CRASH }
                    LogFilter(LogLevel.ERROR, stringResource(R.string.logs_filter_error), logs.count { it.level == LogLevel.ERROR }, filter == LogLevel.ERROR) { filter = if (filter == LogLevel.ERROR) null else LogLevel.ERROR }
                    LogFilter(LogLevel.WARN, stringResource(R.string.logs_filter_warning), logs.count { it.level == LogLevel.WARN }, filter == LogLevel.WARN) { filter = if (filter == LogLevel.WARN) null else LogLevel.WARN }
                    LogFilter(LogLevel.INFO, stringResource(R.string.logs_filter_info), logs.count { it.level == LogLevel.INFO }, filter == LogLevel.INFO) { filter = if (filter == LogLevel.INFO) null else LogLevel.INFO }
                    LogFilter(LogLevel.DEBUG, stringResource(R.string.logs_filter_debug), logs.count { it.level == LogLevel.DEBUG }, filter == LogLevel.DEBUG) { filter = if (filter == LogLevel.DEBUG) null else LogLevel.DEBUG }
                }
                if (visible.isEmpty()) {
                    Column(Modifier.fillMaxSize().padding(AppSpacing.xxxl), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Filled.BugReport, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(if (logs.isEmpty()) R.string.logs_empty else R.string.logs_no_matches), style = AppTypography.labelLarge, modifier = Modifier.padding(top = AppSpacing.md))
                        Text(stringResource(if (logs.isEmpty()) R.string.logs_empty_guidance else R.string.logs_search_empty_guidance), style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(Modifier.fillMaxSize(), state = rememberLazyListState(), contentPadding = PaddingValues(AppSpacing.lg), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        items(visible, key = { it.id }, contentType = { "log" }) { LogItem(entry = it, context = context) }
                    }
                }
            }
        }

        AppDialog(
            visible = clearDialog,
            onDismissRequest = { clearDialog = false },
            title = stringResource(R.string.logs_clear_title),
            message = stringResource(R.string.logs_clear_message),
            confirmLabel = stringResource(R.string.logs_clear),
            dismissLabel = stringResource(android.R.string.cancel),
            destructive = true,
            onConfirm = {
                AppLogger.clearLogs()
                clearDialog = false
                Toast.makeText(context, clearedToast, Toast.LENGTH_SHORT).show()
            }
        )
        if (crashDialog && crashReport != null) AlertDialog(
            modifier = Modifier.contentArrival(),
            onDismissRequest = { crashDialog = false },
            title = { Text(stringResource(R.string.logs_last_crash_title)) },
            text = { Text(crashReport.orEmpty(), fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) },
            confirmButton = { TextButton(onClick = { copyText(context, crashReport.orEmpty()) }) { Text(stringResource(R.string.logs_copy_report)) } },
            dismissButton = { TextButton(onClick = { crashDialog = false }) { Text(stringResource(android.R.string.ok)) } }
        )
    }
}

@Composable
private fun LogFilter(level: LogLevel?, label: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, shape = AppShapes.compact, border = null,
        colors = FilterChipDefaults.filterChipColors(containerColor = MaterialTheme.colorScheme.surface),
        label = { Text("$label ($count)", style = AppTypography.labelMedium) })
}

@Composable
private fun LogItem(entry: LogEntry, context: Context) {
    var expanded by remember { mutableStateOf(false) }
    val label = when (entry.level) {
        LogLevel.CRASH -> stringResource(R.string.logs_filter_crash)
        LogLevel.ERROR -> stringResource(R.string.logs_filter_error)
        LogLevel.WARN -> stringResource(R.string.logs_filter_warning)
        LogLevel.INFO -> stringResource(R.string.logs_filter_info)
        LogLevel.DEBUG -> stringResource(R.string.logs_filter_debug)
    }
    val accent = when (entry.level) {
        LogLevel.CRASH, LogLevel.ERROR -> logCrashErrorColor()
        LogLevel.WARN -> logWarnColor()
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(shape = AppShapes.standard, color = if (entry.level == LogLevel.CRASH) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(AppSpacing.lg), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = AppTypography.labelMedium, color = accent, fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(accent.copy(alpha = .12f), AppShapes.compact)
                        .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs))
                Text(entry.tag, style = AppTypography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f).padding(start = AppSpacing.sm), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(entry.formattedTime().substringAfter(' '), style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(entry.message, style = AppTypography.bodyMedium)
            Text(stringResource(R.string.logs_thread, entry.threadName), style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            entry.stackTrace?.takeIf(String::isNotBlank)?.let { stack ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = { expanded = !expanded }) {
                        Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
                        Text(if (expanded) stringResource(R.string.logs_hide_stacktrace) else stringResource(R.string.logs_show_stacktrace))
                    }
                    IconButton(onClick = { copyText(context, stack) }) { Icon(Icons.Filled.ContentCopy, stringResource(R.string.logs_copy_stacktrace)) }
                }
                AnimatedVisibility(expanded) {
                    Surface(shape = AppShapes.compact, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                        Text(stack, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(AppSpacing.sm))
                    }
                }
            }
        }
    }
}

@Composable
private fun logCrashErrorColor(): Color {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return if (dark) Color(0xFFFF8A80) else Color(0xFFC62828)
}

@Composable
private fun logWarnColor(): Color {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return if (dark) Color(0xFFFFA726) else Color(0xFF7A4800)
}

private fun copyText(context: Context, text: String, preferEnd: Boolean = false) {
    val limit = 128 * 1024
    val clip = if (preferEnd) text.takeLast(limit) else text.take(limit)
    val message = try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Esjzone Logs", clip))
        if (text.length > limit) R.string.logs_copy_truncated else R.string.logs_copied_toast
    } catch (_: RuntimeException) {
        R.string.logs_export_failed
    }
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
