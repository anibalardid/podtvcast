package com.podtvcast.app.data

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT;

    fun resolvesToDark(isSystemDark: Boolean): Boolean = when (this) {
        SYSTEM -> isSystemDark
        DARK -> true
        LIGHT -> false
    }
}
