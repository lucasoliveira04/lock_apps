package com.lockapps.pages

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lockapps.getMostUsedApps

data class AppItem(
    val name: String,
    val isBlocked: Boolean = false
)

@Composable
fun HomeScreen() {

    var showOtherDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppItem>>(emptyList()) }

    LaunchedEffect(Unit) {
        val mostUsed = getMostUsedApps(context)
        apps = mostUsed.map { AppItem(it) }
    }

    val blockedApps = apps.filter { it.isBlocked }

    val lifecycleOwner = LocalLifecycleOwner.current

    var hasPermission by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        hasPermission = hasUsageStatsPermission(context)

        if (hasPermission) {
            val mostUsed = getMostUsedApps(context)
            apps = mostUsed.map { AppItem(it) }
        }
    }

    DisposableEffect(Unit) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                hasPermission = hasUsageStatsPermission(context)

                if (hasPermission) {
                    val mostUsed = getMostUsedApps(context)
                    apps = mostUsed.map { AppItem(it) }
                }
            }
        }


        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        Text(
            text = "LockApps",
            style = MaterialTheme.typography.headlineMedium
        )

        if (!hasPermission) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Permissão necessária",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Para listar os apps mais usados, ative o acesso de uso.")

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            openUsageAccessSettings(context)
                        }
                    ) {
                        Text("Ativar permissão")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Selecione os aplicativos que deseja bloquear para manter o foco.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Aplicativos mais usados",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {

            items(apps) { app ->
                AppSelectionRow(
                    app = app,
                    onToggle = {
                        apps = apps.map {
                            if (it.name == app.name)
                                it.copy(isBlocked = !it.isBlocked)
                            else it
                        }
                    }
                )
            }

            item {
                OutrasOpcaoRow {
                    showOtherDialog = true
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Apps bloqueados",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (blockedApps.isEmpty()) {
            Text("Nenhum app bloqueado.")
        } else {
            blockedApps.forEach {
                Text("• ${it.name}")
            }
        }
    }

    if (showOtherDialog) {
        AlertDialog(
            onDismissRequest = { showOtherDialog = false },
            confirmButton = {
                TextButton(onClick = { showOtherDialog = false }) {
                    Text("Fechar")
                }
            },
            title = { Text("Selecionar outros apps") },
            text = { Text("Aqui futuramente abrirá a lista completa de apps instalados.") }
        )
    }
}

@Composable
fun OutrasOpcaoRow(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Outros")
    }
}

@Composable
fun AppSelectionRow(
    app: AppItem,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = app.name)

        Checkbox(
            checked = app.isBlocked,
            onCheckedChange = { onToggle() }
        )
    }
}

fun hasUsageStatsPermission(context: Context): Boolean {
    val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager

    val time = System.currentTimeMillis()

    val stats = usageStatsManager.queryUsageStats(
        android.app.usage.UsageStatsManager.INTERVAL_DAILY,
        time - 1000 * 60,
        time
    )

    return stats != null && stats.isNotEmpty()
}

fun openUsageAccessSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    )
}