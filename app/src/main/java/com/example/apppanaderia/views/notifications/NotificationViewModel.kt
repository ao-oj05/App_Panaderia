package com.example.apppanaderia.views.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppanaderia.data.model.Notification
import com.example.apppanaderia.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val repository: AppRepository,
    private val currentUserId: String // Passed from UI or SessionManager logic
) : ViewModel() {

    // Notifications for specific user + ALL
    val notifications: StateFlow<List<Notification>> = repository.observeNotifications(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadCount: StateFlow<Int> = repository.observeUnreadCount(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun markAsRead(notificationId: Long) = viewModelScope.launch {
        repository.markNotificationAsRead(notificationId)
    }

    fun markAllAsRead() = viewModelScope.launch {
        repository.markAllNotificationsAsRead(currentUserId)
    }
}
