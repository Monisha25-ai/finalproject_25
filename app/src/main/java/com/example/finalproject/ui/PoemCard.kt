package com.example.finalproject.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.data.Poem
import com.example.finalproject.ui.theme.Saffron

@Composable
fun PoemCard(poem: Poem, onWordClick: (String) -> Unit) {
    var showBhavartha by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = poem.title,
                style = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Saffron
                )
            )
            Text(
                text = "By ${poem.poet} | ${poem.era}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            val annotatedVerse = buildAnnotatedString {
                val words = poem.verse.split(Regex("(?<=\\s)|(?=\\s)"))
                words.forEach { word ->
                    if (word.isNotBlank()) {
                        pushStringAnnotation(tag = "WORD", annotation = word.trim())
                        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.onSurface)) {
                            append(word)
                        }
                        pop()
                    } else {
                        append(word)
                    }
                }
            }

            ClickableText(
                text = annotatedVerse,
                style = TextStyle(
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                onClick = { offset ->
                    annotatedVerse.getStringAnnotations(tag = "WORD", start = offset, end = offset)
                        .firstOrNull()?.let { annotation ->
                            onWordClick(annotation.item)
                        }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Tip: Tap any word for AI explanation",
                style = MaterialTheme.typography.labelSmall,
                color = Saffron
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { showBhavartha = !showBhavartha }) {
                Text(if (showBhavartha) "Hide Meaning" else "Show Meaning", color = Saffron)
            }

            if (showBhavartha) {
                Text(
                    text = poem.bhavartha,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
