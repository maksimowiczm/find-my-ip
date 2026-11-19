package com.maksimowiczm.findmyip

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
