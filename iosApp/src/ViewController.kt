package com.app.swnl

import androidx.compose.ui.window.ComposeUIViewController

fun ViewController() = ComposeUIViewController { App() }

fun handleAuthUrl(url: String) { com.app.swnl.core.auth.AuthLinks.receive(url) }
