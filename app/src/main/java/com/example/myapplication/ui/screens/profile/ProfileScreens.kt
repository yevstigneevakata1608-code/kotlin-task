package com.example.myapplication.ui.screens.profile

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.myapplication.ui.vm.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onEditClick: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль") },
                actions = {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar
            if (profile.avatarUri.isNotEmpty()) {
                Image(
                    painter = rememberAsyncImagePainter(model = Uri.parse(profile.avatarUri)),
                    contentDescription = "Аватар",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    modifier = Modifier.size(120.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (profile.fullName.isNotEmpty()) {
                                profile.fullName.take(1).uppercase()
                            } else {
                                "?"
                            },
                            style = MaterialTheme.typography.headlineLarge
                        )
                    }
                }
            }

            // Full Name
            if (profile.fullName.isNotEmpty()) {
                Text(
                    text = profile.fullName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Position
            if (profile.position.isNotEmpty()) {
                Text(
                    text = profile.position,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Resume Button
            if (profile.resumeUrl.isNotEmpty()) {
                Button(
                    onClick = {
                        try {
                            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                            val uri = Uri.parse(profile.resumeUrl)
                            val request = DownloadManager.Request(uri)
                            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "resume.pdf")
                            
                            val downloadId = downloadManager.enqueue(request)
                            
                            // Register receiver to open file when download completes
                            val receiver = object : BroadcastReceiver() {
                                override fun onReceive(context: Context, intent: Intent) {
                                    val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
                                    if (id == downloadId) {
                                        val downloadedUri = downloadManager.getUriForDownloadedFile(id)
                                        if (downloadedUri != null) {
                                            val openIntent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(downloadedUri, "application/pdf")
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            try {
                                                context.startActivity(openIntent)
                                            } catch (e: Exception) {
                                                // Fallback to viewing URL
                                                val viewIntent = Intent(Intent.ACTION_VIEW, uri)
                                                context.startActivity(viewIntent)
                                            }
                                        }
                                        context.unregisterReceiver(this)
                                    }
                                }
                            }
                            context.registerReceiver(receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
                            
                            // Also try to open directly if it's already a local file or viewable URL
                            val viewIntent = Intent(Intent.ACTION_VIEW, uri)
                            if (viewIntent.resolveActivity(context.packageManager) != null) {
                                try {
                                    context.startActivity(viewIntent)
                                } catch (e: Exception) {
                                    // Ignore, download will handle it
                                }
                            }
                        } catch (e: Exception) {
                            // Handle error - try to open URL directly
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(profile.resumeUrl))
                                context.startActivity(intent)
                            } catch (ex: Exception) {
                                // Show error
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Резюме")
                }
            }

            // Favorite Pair Time
            if (profile.favoritePairTime.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Время любимой пары",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = profile.favoritePairTime,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        // Test notification button
                        OutlinedButton(
                            onClick = { viewModel.testNotification() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Тест уведомления (через 5 сек)")
                        }
                    }
                }
            }
        }
    }
}