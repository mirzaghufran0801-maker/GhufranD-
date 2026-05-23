package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.widget.RenderWidget
import com.example.viewmodel.WidgetMakerViewModel
import com.example.viewmodel.WidgetState
import com.example.widget.WidgetStorage
import com.example.widget.DynamicGlanceWidget
import androidx.glance.appwidget.updateAll
import com.example.gemini.RetrofitClient
import com.example.model.WidgetSchema

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetMakerScreen(viewModel: WidgetMakerViewModel = viewModel()) {
    var promptText by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()
    val defaultPrompt = "A modern smart home dashboard showing living room temperature"
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    LaunchedEffect(uiState) {
        if (uiState is WidgetState.Success) {
            val state = uiState as WidgetState.Success
            val adapter = RetrofitClient.moshi.adapter(WidgetSchema::class.java)
            val json = adapter.toJson(state.rootWidget)
            WidgetStorage.saveWidgetSchema(context, json)
            try {
                DynamicGlanceWidget().updateAll(context)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Widget Studio", fontWeight = FontWeight.Medium) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { expanded = true }) {
                            Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(text = { Text("Library") }, onClick = { expanded = false })
                            DropdownMenuItem(text = { Text("Settings") }, onClick = { expanded = false })
                        }
                    }
                },
                actions = {
                    var expandedProfile by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.padding(end = 16.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                                .clip(CircleShape)
                                .clickable { expandedProfile = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = "Profile", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        DropdownMenu(expanded = expandedProfile, onDismissRequest = { expandedProfile = false }) {
                            DropdownMenuItem(text = { Text("Profile") }, onClick = { expandedProfile = false })
                            DropdownMenuItem(text = { Text("Sign Out") }, onClick = { expandedProfile = false })
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Preview area (flex-1)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Outer styled widget frame
                Box(
                    modifier = Modifier
                        .fillMaxSize() // Takes up remaining space
                        .background(Color.White, RoundedCornerShape(32.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (val state = uiState) {
                        is WidgetState.Idle -> {
                            Text(
                                "Your generated widget will appear here.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        is WidgetState.Loading -> {
                            // Box is enough
                        }
                        is WidgetState.Success -> {
                            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                RenderWidget(widget = state.rootWidget)
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Button(
                                    onClick = {
                                        val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(context)
                                        val myProvider = android.content.ComponentName(context, com.example.widget.DynamicWidgetReceiver::class.java)
                                        if (appWidgetManager.isRequestPinAppWidgetSupported) {
                                            appWidgetManager.requestPinAppWidget(myProvider, null, null)
                                        } else {
                                            android.widget.Toast.makeText(context, "Pinning not supported on this launcher", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                                ) {
                                    Text("Pin to Home Screen")
                                }
                            }
                        }
                        is WidgetState.Error -> {
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Badge top right
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "LIVE PREVIEW",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(percent = 50))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Bottom prompt area
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Chips
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { promptText = "Modern dark theme widget" }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Modern Dark", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { promptText = "Glassmorphism profile" }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Glassmorphism", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { promptText = "Minimalist layout" }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Minimalist", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }

                // Input box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(24.dp))
                        .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp))
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = promptText,
                        onValueChange = { promptText = it },
                        placeholder = { Text("Create a smart home hub with...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                keyboardController?.hide()
                                val textToUse = promptText.ifBlank { defaultPrompt }
                                viewModel.generateWidget(textToUse)
                            }
                        ),
                        maxLines = 3
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                            .clickable(enabled = uiState !is WidgetState.Loading) {
                                keyboardController?.hide()
                                val textToUse = promptText.ifBlank { defaultPrompt }
                                viewModel.generateWidget(textToUse)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState is WidgetState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = "Generate",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
