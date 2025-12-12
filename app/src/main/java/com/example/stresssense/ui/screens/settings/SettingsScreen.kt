package com.example.stresssense.ui.screens.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.stresssense.service.phenotyping.NotificationTrackerService
import com.example.stresssense.service.phenotyping.TypingAnalyzerService
import com.example.stresssense.ui.theme.StressCritical

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Text(
                text = "Configuración",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Permissions Section
        item {
            SettingsSection(title = "Permisos") {
                PermissionItem(
                    icon = Icons.Default.PhoneAndroid,
                    title = "Estadísticas de uso",
                    description = "Acceder a datos de uso de apps",
                    onClick = {
                        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                        context.startActivity(intent)
                    }
                )

                PermissionItem(
                    icon = Icons.Default.Notifications,
                    title = "Acceso a notificaciones",
                    description = "Escuchar notificaciones",
                    isEnabled = NotificationTrackerService.isNotificationAccessEnabled(context),
                    onClick = {
                        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        context.startActivity(intent)
                    }
                )

                PermissionItem(
                    icon = Icons.Default.AccessibilityNew,
                    title = "Accesibilidad",
                    description = "Análisis de tipeo",
                    isEnabled = TypingAnalyzerService.isAccessibilityEnabled(context),
                    onClick = {
                        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                        context.startActivity(intent)
                    }
                )
            }
        }

        // Data Collection Section
        item {
            SettingsSection(title = "Recolección de datos") {
                var screenUsageEnabled by remember { mutableStateOf(true) }
                var notificationsEnabled by remember { mutableStateOf(true) }
                var typingEnabled by remember { mutableStateOf(true) }
                var nightMonitorEnabled by remember { mutableStateOf(true) }

                SettingsToggle(
                    title = "Uso de pantalla",
                    description = "Tiempo y desbloqueos",
                    isChecked = screenUsageEnabled,
                    onCheckedChange = { screenUsageEnabled = it }
                )

                SettingsToggle(
                    title = "Notificaciones",
                    description = "Cantidad y respuestas",
                    isChecked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it }
                )

                SettingsToggle(
                    title = "Análisis de tipeo",
                    description = "Velocidad y errores",
                    isChecked = typingEnabled,
                    onCheckedChange = { typingEnabled = it }
                )

                SettingsToggle(
                    title = "Monitor nocturno",
                    description = "Uso entre 12-6 AM",
                    isChecked = nightMonitorEnabled,
                    onCheckedChange = { nightMonitorEnabled = it }
                )
            }
        }

        // Privacy Section
        item {
            SettingsSection(title = "Privacidad") {
                SettingsItem(
                    icon = Icons.Default.Security,
                    title = "Política de privacidad",
                    onClick = { /* Open privacy policy */ }
                )

                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "Cómo usamos tus datos",
                    onClick = { /* Open data usage info */ }
                )

                SettingsItem(
                    icon = Icons.Default.Delete,
                    title = "Eliminar todos los datos",
                    titleColor = StressCritical,
                    onClick = { showDeleteDialog = true }
                )
            }
        }

        // About Section
        item {
            SettingsSection(title = "Acerca de") {
                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "Versión",
                    subtitle = "1.0.0",
                    onClick = { }
                )
            }
        }

        // Spacer
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = StressCritical
                )
            },
            title = {
                Text("¿Eliminar todos los datos?")
            },
            text = {
                Text("Esta acción no se puede deshacer. Se eliminarán todas las métricas, historial de estrés y conversaciones.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Delete all data
                        showDeleteDialog = false
                    }
                ) {
                    Text("Eliminar", color = StressCritical)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(8.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    titleColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun PermissionItem(
    icon: ImageVector,
    title: String,
    description: String,
    isEnabled: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isEnabled) MaterialTheme.colorScheme.primary 
                   else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = if (isEnabled) "Activo" else "Configurar",
            style = MaterialTheme.typography.labelMedium,
            color = if (isEnabled) MaterialTheme.colorScheme.primary 
                    else MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun SettingsToggle(
    title: String,
    description: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange
        )
    }
}
