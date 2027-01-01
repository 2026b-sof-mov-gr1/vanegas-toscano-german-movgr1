package com.example.holamundokmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
expect fun getNativeGreetingText(): String

@Composable
expect fun getNativeTextColor(): Color

@Composable
expect fun getNativeBackgroundColor(): Color