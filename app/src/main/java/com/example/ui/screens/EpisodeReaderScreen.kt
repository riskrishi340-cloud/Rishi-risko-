package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardSurface
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RichBlack
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.StoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EpisodeReaderScreen(viewModel: StoryViewModel) {
    val story by viewModel.currentStory.collectAsState()
    val episodes by viewModel.currentEpisodes.collectAsState()
    val selectedEpNum by viewModel.selectedEpisodeNumber.collectAsState()
    val context = LocalContext.current

    var fontSize by remember { mutableStateOf(16.sp) }

    val currentEpisode = episodes.find { it.episodeNumber == selectedEpNum } ?: episodes.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentEpisode?.title ?: "Story Reader", color = GoldPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.HOME_DASHBOARD) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        story?.let { s ->
                            val intent = viewModel.exportStoryAsTxt(context, s, episodes)
                            if (intent != null) context.startActivity(intent)
                        }
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Export Story", tint = GoldPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RichBlack)
            )
        },
        containerColor = RichBlack
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Controls row
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Episode ${currentEpisode?.episodeNumber ?: 1} of ${story?.totalEpisodes ?: 10}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { if (fontSize > 12.sp) fontSize = (fontSize.value - 2).sp }) {
                            Text("A-", color = GoldPrimary)
                        }
                        OutlinedButton(onClick = { if (fontSize < 24.sp) fontSize = (fontSize.value + 2).sp }) {
                            Text("A+", color = GoldPrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Reader Scrollable Content
            val scrollState = rememberScrollState()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(CardSurface, shape = RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.verticalScroll(scrollState)) {
                    Text(
                        text = currentEpisode?.content ?: "No content generated for this episode yet.",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = fontSize),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Bottom Bar for Episodes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = {
                        if (selectedEpNum > 1) viewModel.selectEpisode(selectedEpNum - 1)
                    },
                    enabled = selectedEpNum > 1,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RichBlack)
                ) {
                    Text("Previous Episode")
                }

                Text(
                    "${currentEpisode?.actualWords ?: 0} / ${currentEpisode?.targetWords ?: 0} words",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )

                Button(
                    onClick = {
                        if (selectedEpNum < episodes.size) viewModel.selectEpisode(selectedEpNum + 1)
                    },
                    enabled = selectedEpNum < episodes.size,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RichBlack)
                ) {
                    Text("Next Episode")
                }
            }
        }
    }
}
