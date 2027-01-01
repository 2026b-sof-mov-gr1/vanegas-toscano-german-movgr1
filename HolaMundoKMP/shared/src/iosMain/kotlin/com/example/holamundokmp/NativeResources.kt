package com.example.holamundokmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
actual fun getNativeGreetingText(): String = "iOS Text"

@Composable
actual fun getNativeTextColor(): Color = Color.Black

@Composable
actual fun getNativeBackgroundColor(): Color = Color.White