package com.example.myapplication.ui.screens.profile

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.myapplication.ui.vm.ProfileViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onDone: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile
    val context = LocalContext.current
    
    // Check permissions on entry - if user denies, exit screen
    var hasCheckedPermissions by remember { mutableStateOf(false) }
    val entryPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        val storageGranted = permissions[Manifest.permission.READ_EXTERNAL_STORAGE] ?: false ||
                permissions[Manifest.permission.READ_MEDIA_IMAGES] ?: false
        
        if (!cameraGranted && !storageGranted) {
            // User denied all permissions, exit screen
            onDone()
        }
        hasCheckedPermissions = true
    }
    
    LaunchedEffect(Unit) {
        if (!hasCheckedPermissions) {
            val hasCameraPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
            
            val hasStoragePermission = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            }
            
            if (!hasCameraPermission || !hasStoragePermission) {
                val permissionsToRequest = mutableListOf<String>()
                if (!hasCameraPermission) {
                    permissionsToRequest.add(Manifest.permission.CAMERA)
                }
                if (!hasStoragePermission) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        permissionsToRequest.add(Manifest.permission.READ_MEDIA_IMAGES)
                    } else {
                        permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                }
                entryPermissionLauncher.launch(permissionsToRequest.toTypedArray())
            } else {
                hasCheckedPermissions = true
            }
        }
    }
    
    if (!hasCheckedPermissions) {
        // Show loading while checking permissions
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    var fullName by remember(profile.fullName) { mutableStateOf(TextFieldValue(profile.fullName)) }
    var position by remember(profile.position) { mutableStateOf(TextFieldValue(profile.position)) }
    var resumeUrl by remember(profile.resumeUrl) { mutableStateOf(TextFieldValue(profile.resumeUrl)) }
    var favoritePairTime by remember(profile.favoritePairTime) { mutableStateOf(TextFieldValue(profile.favoritePairTime)) }
    var avatarUri by remember(profile.avatarUri) { mutableStateOf(profile.avatarUri) }
    var timeError by remember { mutableStateOf<String?>(null) }
    var showTimePicker by remember { mutableStateOf(false) }

    val photoFile = remember { File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg") }
    val photoUri = remember {
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            avatarUri = it.toString()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            avatarUri = photoUri.toString()
        }
    }

    var pendingImageSource by remember { mutableStateOf<String?>(null) }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        val storageGranted = permissions[Manifest.permission.READ_EXTERNAL_STORAGE] ?: false ||
                permissions[Manifest.permission.READ_MEDIA_IMAGES] ?: false

        when (pendingImageSource) {
            "gallery" -> {
                if (storageGranted) {
                    galleryLauncher.launch("image/*")
                }
                pendingImageSource = null
            }
            "camera" -> {
                if (cameraGranted) {
                    cameraLauncher.launch(photoUri)
                }
                pendingImageSource = null
            }
        }
    }

    fun validateTime(time: String): Boolean {
        if (time.isBlank()) return true // Empty is valid (optional)
        return try {
            val format = SimpleDateFormat("HH:mm", Locale.getDefault())
            format.isLenient = false
            format.parse(time) != null
        } catch (e: Exception) {
            false
        }
    }

    var showImageSourceSelection by remember { mutableStateOf(false) }

    fun saveProfile() {
        if (timeError == null && (favoritePairTime.text.isBlank() || validateTime(favoritePairTime.text))) {
            viewModel.updateProfile(
                com.example.myapplication.domain.model.Profile(
                    fullName = fullName.text,
                    avatarUri = avatarUri,
                    resumeUrl = resumeUrl.text,
                    position = position.text,
                    favoritePairTime = favoritePairTime.text
                )
            )
            onDone()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактирование профиля") },
                actions = {
                    TextButton(onClick = { saveProfile() }) {
                        Text("Готово")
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
            // Avatar with click
            Box {
                if (avatarUri.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(model = Uri.parse(avatarUri)),
                        contentDescription = "Аватар",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .clickable {
                                showImageSourceSelection = true
                            },
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .size(120.dp)
                            .clickable {
                                showImageSourceSelection = true
                            },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Photo,
                                contentDescription = "Добавить фото",
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                }
            }

            // Full Name
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("ФИО") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Position
            OutlinedTextField(
                value = position,
                onValueChange = { position = it },
                label = { Text("Должность") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Resume URL
            OutlinedTextField(
                value = resumeUrl,
                onValueChange = { resumeUrl = it },
                label = { Text("Ссылка на резюме/портфолио") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Favorite Pair Time
            OutlinedTextField(
                value = favoritePairTime,
                onValueChange = {
                    favoritePairTime = it
                    timeError = if (it.text.isNotBlank() && !validateTime(it.text)) {
                        "Неверный формат времени. Используйте HH:mm"
                    } else {
                        null
                    }
                },
                label = { Text("Время любимой пары") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { showTimePicker = true }) {
                        Icon(Icons.Default.AccessTime, contentDescription = "Выбрать время")
                    }
                },
                isError = timeError != null,
                supportingText = {
                    if (timeError != null) {
                        Text(timeError!!, color = MaterialTheme.colorScheme.error)
                    }
                }
            )

            if (showTimePicker) {
                TimePickerDialog(
                    initialTime = favoritePairTime.text,
                    onTimeSelected = { time ->
                        favoritePairTime = TextFieldValue(time)
                        timeError = null
                        showTimePicker = false
                    },
                    onDismiss = { showTimePicker = false }
                )
            }

            // Image Source Selection Dialog
            if (showImageSourceSelection) {
                AlertDialog(
                    onDismissRequest = { showImageSourceSelection = false },
                    title = { Text("Выберите источник") },
                    text = {
                        Column {
                            TextButton(
                                onClick = {
                                    showImageSourceSelection = false
                                    val hasStoragePermission = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.READ_MEDIA_IMAGES
                                        ) == PackageManager.PERMISSION_GRANTED
                                    } else {
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.READ_EXTERNAL_STORAGE
                                        ) == PackageManager.PERMISSION_GRANTED
                                    }
                                    
                                    if (hasStoragePermission) {
                                        galleryLauncher.launch("image/*")
                                    } else {
                                        pendingImageSource = "gallery"
                                        val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
                                        } else {
                                            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                                        }
                                        permissionLauncher.launch(permissions)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Photo, contentDescription = null)
                                    Text("Галерея")
                                }
                            }
                            TextButton(
                                onClick = {
                                    showImageSourceSelection = false
                                    if (ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        cameraLauncher.launch(photoUri)
                                    } else {
                                        pendingImageSource = "camera"
                                        permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                                    Text("Камера")
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showImageSourceSelection = false }) {
                            Text("Отмена")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun TimePickerDialog(
    initialTime: String,
    onTimeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val calendar = remember { Calendar.getInstance() }
    
    if (initialTime.isNotEmpty()) {
        try {
            val date = timeFormat.parse(initialTime)
            if (date != null) {
                calendar.time = date
            }
        } catch (e: Exception) {
            // Use current time
        }
    }

    var selectedHour by remember { mutableStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableStateOf(calendar.get(Calendar.MINUTE)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выберите время") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Hour
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Час")
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { 
                                selectedHour = (selectedHour - 1 + 24) % 24 
                            }) {
                                Text("−")
                            }
                            Text(
                                text = String.format("%02d", selectedHour),
                                style = MaterialTheme.typography.headlineMedium
                            )
                            IconButton(onClick = { 
                                selectedHour = (selectedHour + 1) % 24 
                            }) {
                                Text("+")
                            }
                        }
                    }
                    
                    Text(":", style = MaterialTheme.typography.headlineMedium)
                    
                    // Minute
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Минута")
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { 
                                selectedMinute = (selectedMinute - 1 + 60) % 60 
                            }) {
                                Text("−")
                            }
                            Text(
                                text = String.format("%02d", selectedMinute),
                                style = MaterialTheme.typography.headlineMedium
                            )
                            IconButton(onClick = { 
                                selectedMinute = (selectedMinute + 1) % 60 
                            }) {
                                Text("+")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val timeString = String.format("%02d:%02d", selectedHour, selectedMinute)
                onTimeSelected(timeString)
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

