package com.matherror.autosilent

import android.app.NotificationManager
import android.app.TimePickerDialog
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Info
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.matherror.autosilent.R
import com.matherror.autosilent.model.AppTheme
import com.matherror.autosilent.model.PrayerPeriod
import com.matherror.autosilent.repository.PrayerPeriodRepository
import com.matherror.autosilent.repository.ThemeManager
import com.matherror.autosilent.ui.theme.*
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display
        enableEdgeToEdge()

        // Configure window for edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val themeManager = remember { ThemeManager(this) }
            var currentTheme by remember { mutableStateOf(themeManager.getTheme()) }
            var showPermissionDialog by remember { mutableStateOf(false) }

            // Check Do Not Disturb permission on app start
            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                    if (!notificationManager.isNotificationPolicyAccessGranted) {
                        showPermissionDialog = true
                    }
                }
            }

            AutoSilentTheme(appTheme = currentTheme) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = ScaffoldDefaults.contentWindowInsets
                ) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        currentTheme = currentTheme,
                        onThemeChanged = { newTheme ->
                            currentTheme = newTheme
                            themeManager.saveTheme(newTheme)
                        },
                        showPermissionDialog = showPermissionDialog,
                        onPermissionDialogDismiss = { showPermissionDialog = false }
                    )
                }
            }
        }
    }
}

@Composable
fun TimePickerButton(
    time: LocalTime,
    label: String,
    themeColors: ThemeColors,
    onTimeSelected: (LocalTime) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    OutlinedButton(
        onClick = {
            TimePickerDialog(
                context,
                { _, hourOfDay, minute ->
                    onTimeSelected(LocalTime.of(hourOfDay, minute))
                },
                time.hour,
                time.minute,
                true
            ).show()
        },
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = themeColors.primary
        ),
        border = ButtonDefaults.outlinedButtonBorder
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Time",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = themeColors.textSecondary
                )
                Text(
                    text = time.format(timeFormatter),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.primary
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    currentTheme: AppTheme,
    onThemeChanged: (AppTheme) -> Unit,
    showPermissionDialog: Boolean,
    onPermissionDialogDismiss: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { PrayerPeriodRepository(context) }
    val alarmScheduler = remember { AlarmScheduler(context) }
    var prayerPeriods by remember {
        val loadedPeriods = repository.loadPrayerPeriods()
        android.util.Log.d("MainActivity", "Loaded ${loadedPeriods.size} prayer periods on startup")
        mutableStateOf(loadedPeriods)
    }
    var editingPeriod by remember { mutableStateOf<PrayerPeriod?>(null) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    // Reschedule alarms when the app starts
    LaunchedEffect(Unit) {
        android.util.Log.d("MainActivity", "Rescheduling alarms on app startup")
        alarmScheduler.scheduleAllPrayerPeriods(prayerPeriods)
    }

    if (editingPeriod != null) {
        EditPrayerPeriodScreen(
            period = editingPeriod!!,
            currentTheme = currentTheme,
            onSave = { updatedPeriod ->
                val updatedPeriods = prayerPeriods.map {
                    if (it.id == updatedPeriod.id) updatedPeriod else it
                }
                prayerPeriods = updatedPeriods
                android.util.Log.d("MainActivity", "Saving prayer periods after edit: ${updatedPeriods.size} periods")
                repository.savePrayerPeriods(updatedPeriods)
                alarmScheduler.scheduleAllPrayerPeriods(updatedPeriods)
                editingPeriod = null
            },
            onCancel = { editingPeriod = null }
        )
    } else {
        val themeColors = getThemeColors(currentTheme)

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(themeColors.backgroundGradientStart, themeColors.backgroundGradientEnd)
                    )
                )
        ) {
            // Islamic texture overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        color = themeColors.primary.copy(alpha = 0.02f)
                    )
            ) {
                // Islamic pattern background
                Image(
                    painter = painterResource(id = R.drawable.islamic_pattern_background),
                    contentDescription = "Islamic Pattern Background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    alpha = 0.25f
                )
            }
            Column(modifier = Modifier.fillMaxSize()) {
                // Header with gradient background and rosette pattern
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    // Rosette pattern background
                    Image(
                        painter = painterResource(id = R.drawable.repetitive_rosette_banner),
                        contentDescription = "Rosette Banner Pattern",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds,
                        alpha = 0.15f
                    )

                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        getThemeColors(currentTheme).primary.copy(alpha = 0.9f),
                                        getThemeColors(currentTheme).primaryLight.copy(alpha = 0.9f)
                                    )
                                )
                            )
                    )

                    // Content
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { showAboutDialog = true },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "About",
                                    tint = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "🕌",
                                    style = MaterialTheme.typography.displayMedium
                                )
                                Text(
                                    text = "Auto Silent",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Prayer Time Silent Mode",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.9f),
                                    textAlign = TextAlign.Center
                                )
                            }
                            IconButton(
                                onClick = { showThemeDialog = true },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Change Theme",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(prayerPeriods) { period ->
                        PrayerPeriodItem(
                            period = period,
                            onToggleEnabled = { enabled ->
                                val updatedPeriods = prayerPeriods.map {
                                    if (it.id == period.id) it.copy(enabled = enabled) else it
                                }
                                prayerPeriods = updatedPeriods
                                android.util.Log.d("MainActivity", "Saving prayer periods after toggle: ${updatedPeriods.size} periods")
                                repository.savePrayerPeriods(updatedPeriods)
                                alarmScheduler.scheduleAllPrayerPeriods(updatedPeriods)
                            },
                            onEdit = { editingPeriod = period },
                            currentTheme = currentTheme
                        )
                    }
                }
            }
        }

        // Theme Selection Dialog
        if (showThemeDialog) {
            ThemeSelectionDialog(
                currentTheme = currentTheme,
                onThemeSelected = { selectedTheme ->
                    onThemeChanged(selectedTheme)
                    showThemeDialog = false
                },
                onDismiss = { showThemeDialog = false }
            )
        }

        // About Dialog
        if (showAboutDialog) {
            AboutDialog(onDismiss = { showAboutDialog = false })
        }

        // Do Not Disturb Permission Dialog
        if (showPermissionDialog) {
            DoNotDisturbPermissionDialog(
                onGrantPermission = {
                    val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                    context.startActivity(intent)
                    onPermissionDialogDismiss()
                },
                onDismiss = onPermissionDialogDismiss
            )
        }
    }
}

@Composable
fun PrayerPeriodItem(
    period: PrayerPeriod,
    onToggleEnabled: (Boolean) -> Unit,
    onEdit: () -> Unit,
    currentTheme: AppTheme
) {
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val themeColors = getThemeColors(currentTheme)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium),
        onClick = onEdit,
        colors = CardDefaults.cardColors(
            containerColor = themeColors.surfaceCard
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (period.enabled) 8.dp else 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = period.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (period.enabled) themeColors.primary else themeColors.textSecondary
                    )
                    if (period.enabled) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = themeColors.activeModeIndicator,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.padding(vertical = 2.dp, horizontal = 6.dp)
                        ) {
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Time",
                        tint = themeColors.textHint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${period.startTime.format(timeFormatter)} - ${period.endTime.format(timeFormatter)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = themeColors.textSecondary
                    )
                }
            }
            Switch(
                checked = period.enabled,
                onCheckedChange = onToggleEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = themeColors.primary,
                    checkedTrackColor = themeColors.primaryLight,
                    uncheckedThumbColor = themeColors.textHint,
                    uncheckedTrackColor = themeColors.borderLight
                )
            )
        }
    }
}

@Composable
fun EditPrayerPeriodScreen(
    period: PrayerPeriod,
    currentTheme: AppTheme,
    onSave: (PrayerPeriod) -> Unit,
    onCancel: () -> Unit
) {
    val themeColors = getThemeColors(currentTheme)
    var name by remember { mutableStateOf(period.name) }
    var startTime by remember { mutableStateOf(period.startTime) }
    var endTime by remember { mutableStateOf(period.endTime) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(themeColors.backgroundGradientStart, themeColors.backgroundGradientEnd)
                )
            )
    ) {
        // Islamic texture overlay for edit screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = themeColors.primary.copy(alpha = 0.02f)
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.islamic_pattern_background),
                contentDescription = "Islamic Pattern Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
                alpha = 0.22f
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = themeColors.surfaceCard
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🕌",
                        style = MaterialTheme.typography.displayMedium
                    )
                    Text(
                        text = "Edit Prayer Period",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.primary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Name Input
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = themeColors.surfaceCard
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Prayer Name",
                        style = MaterialTheme.typography.titleMedium,
                        color = themeColors.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Enter prayer name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeColors.primary,
                            focusedLabelColor = themeColors.primary
                        ),
                        singleLine = true
                    )
                }
            }

            // Time Pickers
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = themeColors.surfaceCard
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Time Settings",
                        style = MaterialTheme.typography.titleMedium,
                        color = themeColors.primary,
                        fontWeight = FontWeight.Bold
                    )

                    TimePickerButton(
                        time = startTime,
                        label = "Start Time",
                        themeColors = themeColors,
                        onTimeSelected = { startTime = it }
                    )

                    TimePickerButton(
                        time = endTime,
                        label = "End Time",
                        themeColors = themeColors,
                        onTimeSelected = { endTime = it }
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = themeColors.textSecondary
                    )
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        val updatedPeriod = period.copy(
                            name = name,
                            startTime = startTime,
                            endTime = endTime
                        )
                        onSave(updatedPeriod)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themeColors.primary
                    )
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ThemeSelectionDialog(
    currentTheme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Choose Theme",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ThemeOption(
                    theme = AppTheme.LIGHT,
                    themeName = "Light",
                    description = "Clean and bright theme",
                    isSelected = currentTheme == AppTheme.LIGHT,
                    onClick = { onThemeSelected(AppTheme.LIGHT) }
                )


                ThemeOption(
                    theme = AppTheme.LEAF_GREEN,
                    themeName = "Leaf Green",
                    description = "Natural and calming",
                    isSelected = currentTheme == AppTheme.LEAF_GREEN,
                    onClick = { onThemeSelected(AppTheme.LEAF_GREEN) }
                )

                ThemeOption(
                    theme = AppTheme.ORANGE,
                    themeName = "Orange",
                    description = "Warm and energetic",
                    isSelected = currentTheme == AppTheme.ORANGE,
                    onClick = { onThemeSelected(AppTheme.ORANGE) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun ThemeOption(
    theme: AppTheme,
    themeName: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val themeColors = getThemeColors(theme)

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                themeColors.primary.copy(alpha = 0.1f)
            else
                MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) BorderStroke(2.dp, themeColors.primary) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Theme color preview
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(themeColors.primary, themeColors.secondary)
                        ),
                        shape = MaterialTheme.shapes.small
                    )
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = themeName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) themeColors.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Selected",
                    tint = themeColors.primary
                )
            }
        }
    }
}

@Composable
fun DoNotDisturbPermissionDialog(
    onGrantPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🔔 Permission Required",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Auto Silent needs access to Do Not Disturb settings to automatically silence your phone during prayer times.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Please grant the permission in the next screen to enable automatic silent mode functionality.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onGrantPermission) {
                Text("Grant Permission", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later")
            }
        }
    )
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "About",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = stringResource(id = R.string.about_text),
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    AutoSilentTheme {
        MainScreen(
            currentTheme = AppTheme.LIGHT,
            onThemeChanged = {},
            showPermissionDialog = false,
            onPermissionDialogDismiss = {}
        )
    }
}