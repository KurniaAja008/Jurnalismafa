package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ScholasticViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitStoryScreen(
    viewModel: ScholasticViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var authorName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Student Life") }
    val categories = listOf("Student Life", "School Events", "Academics", "Sports")

    var isSubmitting by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }
    var successType by remember { mutableStateOf("") } // "Draft" or "Published"

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Submit Your Story") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (isSuccess) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (successType == "Draft") "Draft Saved Successfully!" else "Story Published Successfully!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (successType == "Draft") {
                        "Your draft has been securely saved. You can find it and continue editing in the Student Journalist workspace."
                    } else {
                        "Your article has been published live to the homepage of The Scholastic Post! Thank you for your contribution."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        isSuccess = false
                        onNavigateBack()
                    },
                    modifier = Modifier.testTag("success_continue_button")
                ) {
                    Text("Return to Portal")
                }
            }
        } else {
            // Main Input Canvas
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Kirim Berita / Pitch Story",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Add your story to Scholastic Post's active editorial feed. Fields marked with * are mandatory.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Input card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Title
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Headline / Article Title *") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_title_input"),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Category Dropdown/Selector
                        Text(
                            text = "Article Category *",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { category ->
                                val isSelected = selectedCategory == category
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedCategory = category }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Author name
                        OutlinedTextField(
                            value = authorName,
                            onValueChange = { authorName = it },
                            label = { Text("Student Journalist Name *") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_author_input"),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Summary
                        OutlinedTextField(
                            value = summary,
                            onValueChange = { summary = it },
                            label = { Text("Brief Summary (1-2 sentences) *") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_summary_input"),
                            minLines = 2,
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Rich Text Editor (Multi-line editor)
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text("Article Content *") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .testTag("submit_content_input"),
                            minLines = 10
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Submit Actions Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (title.isNotBlank() && authorName.isNotBlank() && content.isNotBlank()) {
                                        viewModel.submitStory(
                                            title = title,
                                            summary = summary,
                                            content = content,
                                            category = selectedCategory,
                                            author = authorName,
                                            isDraft = true
                                        )
                                        successType = "Draft"
                                        isSuccess = true
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("submit_draft_button")
                            ) {
                                Text("Save as Draft")
                            }

                            Button(
                                onClick = {
                                    if (title.isNotBlank() && authorName.isNotBlank() && content.isNotBlank()) {
                                        viewModel.submitStory(
                                            title = title,
                                            summary = summary,
                                            content = content,
                                            category = selectedCategory,
                                            author = authorName,
                                            isDraft = false
                                        )
                                        successType = "Published"
                                        isSuccess = true
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("submit_publish_button")
                            ) {
                                Text("Publish Story")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Sidebar Editorial instructions
                JournalismTipsSection()
            }
        }
    }
}

@Composable
fun JournalismTipsSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "Journalism Tips & Process",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val guidelines = listOf(
                "Fact-Check First" to "Ensure all statistics, names, and event details are accurate before submitting. Verify quotes with source interview recordings.",
                "Seek Dual Perspectives" to "Include at least two distinct perspectives on any controversial issue to ensure objective and balanced student reporting.",
                "Writing the Lead" to "Your opening paragraph should outline the Who, What, Where, When, and Why. Keep paragraphs short (3-4 sentences max) for better scanning.",
                "Review Process" to "All submissions undergo review by Eleanor Vance (Editor-in-Chief) and Ms. Gable (Faculty Sponsor) before being marked as live published stories."
            )

            guidelines.forEach { (title, detail) ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "• $title",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier.padding(start = 12.dp, top = 2.dp, bottom = 4.dp)
                    )
                }
            }
        }
    }
}
