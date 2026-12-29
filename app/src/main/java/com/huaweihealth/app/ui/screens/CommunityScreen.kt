package com.huaweihealth.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.huaweihealth.app.data.CommunityPost
import com.huaweihealth.app.ui.components.HealthCard
import com.huaweihealth.app.ui.components.SubScreenHeader
import com.huaweihealth.app.ui.theme.Mint
import com.huaweihealth.app.ui.theme.Orange
import com.huaweihealth.app.ui.theme.Sky
import com.huaweihealth.app.ui.theme.TextMuted
import com.huaweihealth.app.ui.theme.TextPrimary
import com.huaweihealth.app.ui.theme.TextSecondary
import com.huaweihealth.app.viewmodel.HealthViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Project 2 — Screen 9: Community wellness board.
 * Pillar: Firebase Firestore community data + backup of local Room entries.
 * If google-services.json has not been added yet, a local demo board is shown
 * so the screen is still usable while the rest of the app runs offline.
 */
@Composable
fun CommunityScreen(
    viewModel: HealthViewModel,
    onBack: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.refreshCommunity()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(title = "Community", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HealthCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = Sky,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = null,
                            tint = Sky,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = "Community wellness board",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Share a small healthy habit with other students. " +
                            "Cloud data is stored in Firebase Firestore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = viewModel.cloudStatus,
                        style = MaterialTheme.typography.labelMedium,
                        color = Mint
                    )
                }
            }

            item {
                HealthCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = Orange,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "Share a pledge",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(60) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Habit title") },
                        placeholder = { Text("Walk 10 minutes after class") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(160) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Short note (optional)") },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                viewModel.shareCommunityPost(title, note)
                                title = ""
                                note = ""
                            }
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Orange,
                            contentColor = Color(0xFF1B0D05)
                        )
                    ) {
                        Text("Share to community")
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { viewModel.backupToCloud() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudUpload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Back up my check-ins to Firestore")
                }
            }

            if (viewModel.communityLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = Mint
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = "Loading community…",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            items(viewModel.communityPosts, key = { it.id.ifBlank { it.createdAt.toString() } }) { post ->
                CommunityPostCard(post)
            }

            if (viewModel.communityPosts.isEmpty() && !viewModel.communityLoading) {
                item {
                    Text(
                        text = "No community posts yet. Share the first healthy pledge.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun CommunityPostCard(post: CommunityPost) {
    HealthCard(
        modifier = Modifier.fillMaxWidth(),
        accent = Mint,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.CloudDone,
                contentDescription = null,
                tint = Mint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = post.author,
                style = MaterialTheme.typography.labelMedium,
                color = Mint
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = formatTime(post.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = post.title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary
        )
        if (post.note.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = post.note,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

private fun formatTime(createdAt: Long): String {
    if (createdAt <= 0L) return "—"
    return Instant.ofEpochMilli(createdAt)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("HH:mm"))
}
