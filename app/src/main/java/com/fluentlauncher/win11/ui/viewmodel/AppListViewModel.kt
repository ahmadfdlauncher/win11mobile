package com.fluentlauncher.win11.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fluentlauncher.win11.data.model.AppCategory
import com.fluentlauncher.win11.data.model.AppInfo
import com.fluentlauncher.win11.data.model.PinnedShortcutType
import com.fluentlauncher.win11.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppListUiState(
    val isLoading: Boolean = true,
    val allApps: List<AppInfo> = emptyList(),
    val systemApps: List<AppInfo> = emptyList(),
    val coreUtilityApps: List<AppInfo> = emptyList(),
    val socialApps: List<AppInfo> = emptyList(),
    val chatApps: List<AppInfo> = emptyList(),
    val searchQuery: String = "",
    val activeDrawerFilter: AppCategory = AppCategory.ALL,
    val filteredDrawerApps: List<AppInfo> = emptyList()
)

class AppListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application.applicationContext)

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _searchQuery = MutableStateFlow("")
    private val _activeDrawerFilter = MutableStateFlow(AppCategory.ALL)

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<AppListUiState> = combine(
        _isLoading,
        _allApps,
        _searchQuery,
        _activeDrawerFilter
    ) { loading, apps, query, filter ->
        val coreUtilities = apps.filter { it.isCoreUtility }
        val systemApps = apps.filter { it.isSystemApp }
        val socialApps = apps.filter { it.isSocialApp }
        val chatApps = apps.filter { it.isChatApp }

        val baseList = when (filter) {
            AppCategory.ALL -> apps
            AppCategory.SYSTEM -> coreUtilities.ifEmpty { systemApps }
            AppCategory.SOCIAL -> socialApps
            AppCategory.CHAT -> chatApps
        }

        val q = query.trim()
        val filtered = if (q.isEmpty()) {
            baseList
        } else {
            baseList.filter {
                it.label.contains(q, ignoreCase = true) ||
                    it.packageName.contains(q, ignoreCase = true)
            }
        }

        AppListUiState(
            isLoading = loading,
            allApps = apps,
            systemApps = systemApps,
            coreUtilityApps = coreUtilities.ifEmpty { systemApps },
            socialApps = socialApps,
            chatApps = chatApps,
            searchQuery = query,
            activeDrawerFilter = filter,
            filteredDrawerApps = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppListUiState()
    )

    init {
        refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch {
            _isLoading.value = true
            _allApps.value = repository.loadInstalledApps()
            _isLoading.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDrawerFilter(category: AppCategory) {
        _activeDrawerFilter.value = category
    }

    fun resetDrawerFilters() {
        _searchQuery.value = ""
        _activeDrawerFilter.value = AppCategory.ALL
    }

    fun launchApp(app: AppInfo) {
        repository.launchApp(app)
    }

    fun launchPinnedShortcut(type: PinnedShortcutType) {
        repository.launchPinnedShortcut(type, _allApps.value)
    }

    fun openAppInfo(app: AppInfo) {
        repository.openAppInfo(app.packageName)
    }

    fun uninstallApp(app: AppInfo) {
        repository.uninstallApp(app.packageName)
    }

    fun openAndroidSettings() {
        repository.openAndroidSettings()
    }
}
