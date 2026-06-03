package com.example.budgettrackplus.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.entities.Badge
import com.example.budgettrackplus.utils.BadgeManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BadgesViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val badgeDao = database.badgeDao()
    private val _badges = MutableLiveData<List<Badge>>()
    val badges: LiveData<List<Badge>> = _badges

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private var currentUserId: String = ""

    fun setUserId(userId: String) {
        currentUserId = userId
        loadBadges()
    }

    fun loadBadges() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // First check for any new badges that might have been earned
                BadgeManager.checkAndAwardBadges(getApplication(), currentUserId)

                // Then load all badges
                val badgesList = badgeDao.getBadgesByUser(currentUserId).first()
                _badges.value = badgesList
            } catch (e: Exception) {
                e.printStackTrace()
                _badges.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
