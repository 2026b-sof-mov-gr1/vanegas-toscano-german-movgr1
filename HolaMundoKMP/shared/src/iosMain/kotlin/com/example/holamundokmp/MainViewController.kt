package com.example.holamundokmp

import androidx.compose.ui.window.ComposeUIViewController

private val dependencies by lazy { inMemoryDependencies() }

fun MainViewController() = ComposeUIViewController { App(dependencies) }