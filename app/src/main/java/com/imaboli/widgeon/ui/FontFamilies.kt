package com.imaboli.widgeon.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import com.imaboli.widgeon.fonts.Typefaces

@Composable
fun rememberFontFamily(context: Context, id: String): FontFamily =
    remember(id) { FontFamily(Typefaces.get(context, id)) }
