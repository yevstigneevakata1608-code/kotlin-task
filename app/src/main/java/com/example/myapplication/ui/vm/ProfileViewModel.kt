package com.example.myapplication.ui.vm

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.NotificationReceiver
import com.example.myapplication.di.AppDI
import com.example.myapplication.domain.model.Profile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class ProfileState(
    val profile: Profile = Profile(),
    val isLoading: Boolean = false
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppDI.profileRepository

    private val _uiState = MutableStateFlow(ProfileState())
    val uiState: StateFlow<ProfileState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            repository.profile.collect { profile ->
                _uiState.value = ProfileState(profile = profile)
            }
        }
    }

    fun updateProfile(profile: Profile) {
        viewModelScope.launch {
            repository.updateProfile(profile)
            
            // Schedule notification if time is set
            if (profile.favoritePairTime.isNotEmpty()) {
                scheduleNotification(profile.favoritePairTime, profile.fullName)
            } else {
                cancelNotification()
            }
        }
    }
    
    private fun scheduleNotification(timeString: String, fullName: String) {
        try {
            val parts = timeString.split(":")
            if (parts.size != 2) return
            
            val hour = parts[0].toIntOrNull() ?: return
            val minute = parts[1].toIntOrNull() ?: return
            
            val calendar = Calendar.getInstance().apply {
                val now = Calendar.getInstance()
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                
                // If time has passed today, schedule for tomorrow
                if (before(now)) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            
            val alarmManager = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(getApplication(), NotificationReceiver::class.java).apply {
                putExtra(NotificationReceiver.EXTRA_FULL_NAME, fullName)
            }
            
            val pendingIntent = PendingIntent.getBroadcast(
                getApplication(),
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // Cancel previous alarm
            alarmManager.cancel(pendingIntent)
            
            // Schedule new alarm
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun cancelNotification() {
        val alarmManager = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(getApplication(), NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
    
    // Test function to show notification immediately
    fun testNotification() {
        val profile = _uiState.value.profile
        val fullName = if (profile.fullName.isNotEmpty()) profile.fullName else "Пользователь"
        
        // Schedule notification for 5 seconds from now
        val calendar = Calendar.getInstance().apply {
            add(Calendar.SECOND, 5)
        }
        
        val alarmManager = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(getApplication(), NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_FULL_NAME, fullName)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            1, // Different request code for test
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }
}

