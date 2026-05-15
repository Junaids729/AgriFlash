package com.example.agriflash.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agriflash.data.HomeViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyFarmScreen(viewModel: HomeViewModel, modifier: Modifier = Modifier) {
    // Observe profile from Room - this is the "Source of Truth"
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    
    // UI State for Editing
    var isEditMode by remember { mutableStateOf(false) }
    var farmerName by remember { mutableStateOf("") }
    var taluk by remember { mutableStateOf("") }
    val cropOptions = listOf("Paddy", "Areca nut", "Coconut", "Tomato", "Coffee", "Ragi")
    val selectedCrops = remember { mutableStateListOf<String>() }

    // Sync input fields whenever the database profile changes OR we enter Edit mode
    LaunchedEffect(userProfile, isEditMode) {
        userProfile?.let {
            if (it.farmerName.isNotEmpty() || it.selectedCrops.isNotEmpty()) {
                farmerName = it.farmerName
                taluk = it.location
                selectedCrops.clear()
                if (it.selectedCrops.isNotEmpty()) {
                    selectedCrops.addAll(it.selectedCrops.split(","))
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "My Farm Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        // Toggle between Viewing (Card) and Editing (Form)
        if (!isEditMode && userProfile != null && userProfile?.farmerName?.isNotEmpty() == true) {
            // VIEW MODE: Show saved info
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Saved Profile", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        IconButton(onClick = { isEditMode = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }
                    
                    Text(text = userProfile?.farmerName ?: "", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(text = "📍 ${userProfile?.location}", style = MaterialTheme.typography.bodyLarge)
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text("Growing Crops:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        userProfile?.selectedCrops?.split(",")?.filter { it.isNotBlank() }?.forEach { crop ->
                            AssistChip(
                                onClick = { },
                                label = { Text(crop) },
                                leadingIcon = { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
            }
        } else {
            // EDIT MODE: Show Form
            Text(
                text = if (userProfile?.farmerName?.isEmpty() == true) "Setup Your Farm" else "Edit Farm Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = farmerName,
                onValueChange = { farmerName = it },
                label = { Text("Farmer Name") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Person, null) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = taluk,
                onValueChange = { taluk = it },
                label = { Text("Location (Taluk)") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.LocationOn, null) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Main Crops", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            
            cropOptions.forEach { crop ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = selectedCrops.contains(crop),
                        onCheckedChange = { checked ->
                            if (checked) selectedCrops.add(crop) else selectedCrops.remove(crop)
                        }
                    )
                    Text(text = crop)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { 
                    viewModel.saveUserProfile(farmerName, taluk, selectedCrops.toList())
                    isEditMode = false 
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = if (userProfile?.farmerName?.isEmpty() == true) "Save Details" else "Update Farm Details",
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (isEditMode) {
                TextButton(
                    onClick = { isEditMode = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}
