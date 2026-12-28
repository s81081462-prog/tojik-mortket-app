package com.tajikmarket.tojikmorket.core.model

data class UserSession(
    val isAuthenticated: Boolean,
    val keeperProfile: KeeperProfile?,
    val themeMode: ThemeMode,
    val cachedDailyStorageFee: Double?,
    val cachedCurrency: String?,
    val appLanguage: AppLanguage = AppLanguage.TAJIK,
)
