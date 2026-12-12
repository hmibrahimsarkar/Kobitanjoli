package com.example.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.Poem
import com.example.data.database.PoemRepository
import com.example.ui.components.GlassCard
import com.example.ui.components.KobitanjoliToast
import kotlinx.coroutines.launch

@Composable
fun AddEditPoemScreen(
    poemId: String?,
    repository: PoemRepository,
    onBackClick: () -> Unit,
    onSavedOrDeleted: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var poemText by remember { mutableStateOf("") }
    var fontStyle by remember { mutableStateOf("Serif") }

    var isLoading by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var toastMessage by remember { mutableStateOf("") }
    var toastVisible by remember { mutableStateOf(false) }

    fun showToast(msg: String) {
        toastMessage = msg
        toastVisible = true
        coroutineScope.launch {
            kotlinx.coroutines.delay(2000)
            toastVisible = false
        }
    }

    LaunchedEffect(poemId) {
        if (!poemId.isNullOrEmpty()) {
            isLoading = true
            val existing = repository.getPoemById(poemId)
            if (existing != null) {
                title = existing.title
                author = existing.author
                date = existing.date
                poemText = existing.poem
                fontStyle = existing.fontStyle
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = if (poemId.isNullOrEmpty()) "নতুন কবিতা পোস্ট করুন" else "কবিতা সম্পাদনা করুন",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (!poemId.isNullOrEmpty()) {
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(48.dp))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                        .verticalScroll(scrollState)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        showLeftAccent = true
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            // Title
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("কবিতার শিরোনাম *") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Author
                            OutlinedTextField(
                                value = author,
                                onValueChange = { author = it },
                                label = { Text("লেখকের নাম *") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Date
                            OutlinedTextField(
                                value = date,
                                onValueChange = { date = it },
                                label = { Text("তারিখ / রচনাকাল (ঐচ্ছিক)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Poem Multiline Content
                            OutlinedTextField(
                                value = poemText,
                                onValueChange = { poemText = it },
                                label = { Text("সম্পূর্ণ কবিতা লিখুন *") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                )
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Save Action Button
                            Button(
                                onClick = {
                                    if (title.isBlank() || author.isBlank() || poemText.isBlank()) {
                                        showToast("দয়া করে শিরোনাম, লেখক ও কবিতার বিষয়বস্তু লিখুন")
                                        return@Button
                                    }
                                    coroutineScope.launch {
                                        isLoading = true
                                        val newPoem = Poem(
                                            id = poemId ?: "",
                                            title = title.trim(),
                                            poem = poemText.trim(),
                                            author = author.trim(),
                                            date = date.trim(),
                                            fontStyle = fontStyle
                                        )
                                        repository.addOrUpdatePoem(newPoem)
                                        isLoading = false
                                        showToast("কবিতাটি সফলভাবে সংরক্ষিত হয়েছে ✓")
                                        kotlinx.coroutines.delay(1000)
                                        onSavedOrDeleted()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(imageVector = Icons.Default.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (poemId.isNullOrEmpty()) "পোস্ট প্রকাশ করুন" else "আপডেট সংরক্ষণ করুন",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }

            // Delete Dialog Confirmation
            if (showDeleteDialog && !poemId.isNullOrEmpty()) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("কবিতা মুছে ফেলবেন?") },
                    text = { Text("এই কবিতাটি মুছে ফেললে সাধারণ পাঠকরাও এটি আর দেখতে পাবেন না।") },
                    confirmButton = {
                        Button(
                            onClick = {
                                showDeleteDialog = false
                                coroutineScope.launch {
                                    isLoading = true
                                    repository.deletePoem(poemId)
                                    isLoading = false
                                    onSavedOrDeleted()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("হ্যাঁ, মুছুন")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("বাতিল")
                        }
                    }
                )
            }

            // Glassmorphism Toast
            KobitanjoliToast(
                message = toastMessage,
                visible = toastVisible,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
