package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Subscriber
import com.example.ui.ScholasticViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriberScreen(
    viewModel: ScholasticViewModel,
    modifier: Modifier = Modifier
) {
    val subscribers by viewModel.allSubscribers.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    // Pagination State
    var currentPage by remember { mutableStateOf(0) }
    val pageSize = 5

    // Add subscriber form state
    var newName by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var isFormExpanded by remember { mutableStateOf(false) }

    val filteredSubscribers = remember(subscribers, searchQuery) {
        subscribers.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.email.contains(searchQuery, ignoreCase = true)
        }
    }

    val paginatedSubscribers = remember(filteredSubscribers, currentPage, pageSize) {
        val startIdx = currentPage * pageSize
        if (startIdx >= filteredSubscribers.size) {
            currentPage = 0
            filteredSubscribers.take(pageSize)
        } else {
            filteredSubscribers.drop(startIdx).take(pageSize)
        }
    }

    val totalPages = remember(filteredSubscribers, pageSize) {
        val total = filteredSubscribers.size
        if (total == 0) 1 else (total + pageSize - 1) / pageSize
    }

    Scaffold(
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Header Title
            item {
                Text(
                    text = "Subscriber Management",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Manage registered readers of Scholastic Weekly Briefing. Click to toggle statuses or remove subscriber profiles.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Expandable Add Subscriber Action Card
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isFormExpanded = !isFormExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.PersonAdd,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Add New Subscriber",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = if (isFormExpanded) "Hide" else "Show",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        AnimatedVisibility(visible = isFormExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                            ) {
                                OutlinedTextField(
                                    value = newName,
                                    onValueChange = { newName = it },
                                    label = { Text("Name") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_subscriber_name"),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = newEmail,
                                    onValueChange = { newEmail = it },
                                    label = { Text("Email Address") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_subscriber_email"),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        if (newName.isNotBlank() && newEmail.isNotBlank()) {
                                            viewModel.addSubscriber(newName, newEmail)
                                            newName = ""
                                            newEmail = ""
                                            isFormExpanded = false
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("submit_new_subscriber_button")
                                ) {
                                    Text("Subscribe")
                                }
                            }
                        }
                    }
                }
            }

            // Search Filter Row
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search subscribers by name or email...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("subscriber_search_field"),
                    singleLine = true
                )
            }

            // Tabular List Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column {
                        // Headers
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                .padding(vertical = 12.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SUBSCRIBER INFO",
                                modifier = Modifier.weight(1.5f),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "STATUS",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "ACTIONS",
                                modifier = Modifier.weight(1.2f),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Subscriber rows
                        if (filteredSubscribers.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No subscribers found.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        } else {
                            paginatedSubscribers.forEach { subscriber ->
                                SubscriberRow(
                                    subscriber = subscriber,
                                    onToggleStatus = { viewModel.toggleSubscriberStatus(subscriber) },
                                    onDelete = { viewModel.deleteSubscriber(subscriber) }
                                )
                                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }

                        // Table Pagination Footer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val startIdx = currentPage * pageSize + 1
                            val endIdx = minOf((currentPage + 1) * pageSize, filteredSubscribers.size)
                            Text(
                                text = if (filteredSubscribers.isEmpty()) "Showing 0 of 0" else "Showing $startIdx-$endIdx of ${filteredSubscribers.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { if (currentPage > 0) currentPage-- },
                                    enabled = currentPage > 0,
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("prev_page_button")
                                ) {
                                    Text("Previous", fontSize = 12.sp)
                                }

                                OutlinedButton(
                                    onClick = { if (currentPage < totalPages - 1) currentPage++ },
                                    enabled = currentPage < totalPages - 1,
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("next_page_button")
                                ) {
                                    Text("Next", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriberRow(
    subscriber: Subscriber,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Name & Email Column
        Column(
            modifier = Modifier.weight(1.5f)
        ) {
            Text(
                text = subscriber.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subscriber.email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = "Joined ${subscriber.subscriptionDate}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // Status Badge Column
        Box(
            modifier = Modifier.weight(1f)
        ) {
            val (bgColor, textColor) = when (subscriber.status) {
                "Active" -> Color(0xFFDCFCE7) to Color(0xFF166534)
                "Pending" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
                else -> Color(0xFFF1F5F9) to Color(0xFF475569)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = subscriber.status.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }

        // Interactive Actions Column
        Row(
            modifier = Modifier.weight(1.2f),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleStatus,
                modifier = Modifier.testTag("toggle_status_btn_${subscriber.id}")
            ) {
                Icon(
                    Icons.Default.SwapHoriz,
                    contentDescription = "Toggle Status",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_subscriber_btn_${subscriber.id}")
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete Subscriber",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
