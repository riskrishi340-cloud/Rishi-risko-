package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun CreateStoryScreen(viewModel: StoryViewModel) {
    var title by remember { mutableStateOf("The Shadow of Mumbai Syndicate") }
    var description by remember { mutableStateOf("An undercover officer infiltrates a ruthless international crime syndicate operating across the Arabian Sea.") }
    var mainCharacterName by remember { mutableStateOf("Inspector Vikram Rathore") }
    var mainCharacterPersonality by remember { mutableStateOf("Stoic, highly analytical, relentless, haunted by past betrayal.") }
    var characterBackground by remember { mutableStateOf("Former elite commando turned CBI investigator.") }
    var supportingCharacters by remember { mutableStateOf("Maya Sharma (Tech hacker), ACP Kulkarni (Mentor).") }
    var antagonist by remember { mutableStateOf("Zack Alvarez (Smuggling kingpin).") }
    var location by remember { mutableStateOf("Mumbai Port & Goa Coastline") }
    var storyWorld by remember { mutableStateOf("Modern high-stakes neo-noir underworld.") }
    var setting by remember { mutableStateOf("Modern 2026") }
    var genres by remember { mutableStateOf("Action, Crime, Thriller") }
    var language by remember { mutableStateOf("Hindi & English (Hinglish / Literary Hindi)") }
    var writingTone by remember { mutableStateOf("Cinematic, Gritty, Suspenseful") }
    var perspective by remember { mutableStateOf("Third-Person Immersive") }
    var dialogueStyle by remember { mutableStateOf("Sharp, realistic, tactical") }
    var actionIntensity by remember { mutableStateOf("High Octane") }
    var emotionalIntensity by remember { mutableStateOf("Deep & Dramatic") }
    var suspenseLevel by remember { mutableStateOf("Maximum") }
    var totalEpisodesText by remember { mutableStateOf("10") }
    var wordsPerEpisodeText by remember { mutableStateOf("2500") }
    var endingType by remember { mutableStateOf("Epic Twist & Cliffhanger") }
    var customInstructions by remember { mutableStateOf("Focus on deep character motivation, high tactical realism, and breathless pacing.") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create New Story Studio", color = GoldPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.HOME_DASHBOARD) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RichBlack)
            )
        },
        containerColor = RichBlack
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Story Universe Configuration", style = MaterialTheme.typography.titleLarge, color = GoldPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Provide detailed instructions once. The AI will autonomously generate your complete multi-episode original story.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Story Title") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                )
            }

            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Story Synopsis & Description") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                )
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = mainCharacterName,
                        onValueChange = { mainCharacterName = it },
                        label = { Text("Main Character") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                    )
                    OutlinedTextField(
                        value = antagonist,
                        onValueChange = { antagonist = it },
                        label = { Text("Antagonist") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = mainCharacterPersonality,
                    onValueChange = { mainCharacterPersonality = it },
                    label = { Text("Character Personality & Background") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                )
            }

            item {
                OutlinedTextField(
                    value = supportingCharacters,
                    onValueChange = { supportingCharacters = it },
                    label = { Text("Supporting Characters") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                )
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = storyWorld,
                        onValueChange = { storyWorld = it },
                        label = { Text("Story World / Universe") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Main Location") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                    )
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = genres,
                        onValueChange = { genres = it },
                        label = { Text("Genres (Action, Crime, Thriller...)") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                    )
                    OutlinedTextField(
                        value = language,
                        onValueChange = { language = it },
                        label = { Text("Language / Script") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                    )
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = writingTone,
                        onValueChange = { writingTone = it },
                        label = { Text("Writing Tone") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                    )
                    OutlinedTextField(
                        value = perspective,
                        onValueChange = { perspective = it },
                        label = { Text("Perspective") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                    )
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = totalEpisodesText,
                        onValueChange = { totalEpisodesText = it },
                        label = { Text("Total Episodes") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                    )
                    OutlinedTextField(
                        value = wordsPerEpisodeText,
                        onValueChange = { wordsPerEpisodeText = it },
                        label = { Text("Target Words / Episode") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = endingType,
                    onValueChange = { endingType = it },
                    label = { Text("Story Ending Type") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                )
            }

            item {
                OutlinedTextField(
                    value = customInstructions,
                    onValueChange = { customInstructions = it },
                    label = { Text("Custom Author Instructions") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        val totalEp = totalEpisodesText.toIntOrNull() ?: 10
                        val wordsEp = wordsPerEpisodeText.toIntOrNull() ?: 2500
                        viewModel.createAndStartStory(
                            title = title,
                            description = description,
                            mainCharacterName = mainCharacterName,
                            mainCharacterPersonality = mainCharacterPersonality,
                            characterBackground = characterBackground,
                            supportingCharacters = supportingCharacters,
                            antagonist = antagonist,
                            location = location,
                            storyWorld = storyWorld,
                            setting = setting,
                            genres = genres,
                            language = language,
                            writingTone = writingTone,
                            perspective = perspective,
                            dialogueStyle = dialogueStyle,
                            actionIntensity = actionIntensity,
                            emotionalIntensity = emotionalIntensity,
                            suspenseLevel = suspenseLevel,
                            totalEpisodes = totalEp,
                            wordsPerEpisode = wordsEp,
                            endingType = endingType,
                            customInstructions = customInstructions
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = RichBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("START STORY GENERATION STUDIO", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
