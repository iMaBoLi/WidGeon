package com.imaboli.widgeon.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imaboli.widgeon.core.localizeDigits
import com.imaboli.widgeon.fonts.FontCatalog
import com.imaboli.widgeon.fonts.FontGroup

@Composable
fun FontsScreen(settings: AppSettings) {
    val context = LocalContext.current
    var group by rememberSaveable { mutableStateOf(FontGroup.PERSIAN_MODERN) }

    Column(Modifier.fillMaxSize()) {
        Text(
            "${FontCatalog.all.size.toString().localizeDigits(true)} فونت",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        Text(
            "روی هر فونت بزنید تا پیش‌فرض ویجت‌های جدید شود.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(FontGroup.values().toList()) {
                FilterChip(selected = it == group, onClick = { group = it }, label = { Text(it.title) })
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(FontCatalog.all.filter { it.group == group }, key = { it.id }) { font ->
                val isDefault = settings.defaultFont == font.id
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isDefault) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyClick { settings.defaultFont = if (isDefault) "" else font.id }
                        .semantics { selected = isDefault },
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            if (font.group.persian) "پرنده بر آب آرام گرفت ۱۲:۳۴" else "Still water, 12:34",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = rememberFontFamily(context, font.id),
                                fontSize = 26.sp,
                                lineHeight = 44.sp,
                            ),
                        )
                        Text(
                            if (isDefault) "${font.label}، پیش‌فرض" else font.label,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}
