package com.app.swnl

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
