package com.example.roomnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.roomnote.data.AppDatabase
import com.example.roomnote.data.Note
import com.example.roomnote.data.NoteRepository
import com.example.roomnote.ui.theme.RoomNoteTheme
import com.example.roomnote.ui.theme.*
import com.example.roomnote.viewmodel.NoteViewModel
import com.example.roomnote.viewmodel.NoteViewModelFactory

class MainActivity : ComponentActivity() {
   override fun onCreate(savedInstanceState: Bundle?) {
       super.onCreate(savedInstanceState)
       
       setContent {
           RoomNoteTheme {
               val db = AppDatabase.getDatabase(applicationContext)
               val repo = NoteRepository(db.noteDao())
               val factory = NoteViewModelFactory(repo)
               val vm: NoteViewModel = viewModel(factory = factory)
               
               Surface(modifier = Modifier.fillMaxSize()) {
                   NoteScreen(vm)
               }
           }
       }
   }
}

@Composable
fun NoteScreen(vm: NoteViewModel) {
   val notes by vm.notes.collectAsState()
   var title by remember { mutableStateOf("") }
   var desc by remember { mutableStateOf("") }
   var editingId by remember { mutableStateOf<Long?>(null) }
   val isDarkTheme = isSystemInDarkTheme()

   Scaffold(
       backgroundColor = MaterialTheme.colors.background,
       topBar = {
           TopAppBar(
               title = { 
                   Text(
                       "Ridho's Note",
                       style = MaterialTheme.typography.h6,
                       fontWeight = FontWeight.Bold
                   )
               },
               backgroundColor = MaterialTheme.colors.primary,
               contentColor = MaterialTheme.colors.onPrimary,
               elevation = 8.dp
           )
       }
   ) { paddingValues ->
       LazyColumn(
           modifier = Modifier
               .fillMaxSize()
               .padding(paddingValues),
           contentPadding = PaddingValues(16.dp),
           verticalArrangement = Arrangement.spacedBy(12.dp)
       ) {
           // Form Section
           item {
               Card(
                   modifier = Modifier
                       .fillMaxWidth()
                       .shadow(4.dp, RoundedCornerShape(16.dp)),
                   shape = RoundedCornerShape(16.dp),
                   backgroundColor = if (isDarkTheme) DarkCardBackground else CardBackground,
                   elevation = 0.dp
               ) {
                   Column(
                       modifier = Modifier.padding(20.dp),
                       verticalArrangement = Arrangement.spacedBy(16.dp)
                   ) {
                       Row(
                           modifier = Modifier.fillMaxWidth(),
                           horizontalArrangement = Arrangement.SpaceBetween,
                           verticalAlignment = Alignment.CenterVertically
                       ) {
                           Text(
                               text = if (editingId == null) "✍️ Add New Note" else "✏️ Edit Note",
                               style = MaterialTheme.typography.h6,
                               fontWeight = FontWeight.Bold,
                               color = MaterialTheme.colors.primary
                           )
                           
                           if (editingId != null) {
                               IconButton(
                                   onClick = { 
                                       editingId = null
                                       title = ""
                                       desc = ""
                                   }
                               ) {
                                   Icon(
                                       Icons.Filled.Close,
                                       contentDescription = "Cancel",
                                       tint = MaterialTheme.colors.error
                                   )
                               }
                           }
                       }
                       
                       OutlinedTextField(
                           value = title,
                           onValueChange = { title = it },
                           label = { Text("Title") },
                           modifier = Modifier.fillMaxWidth(),
                           shape = RoundedCornerShape(12.dp),
                           colors = TextFieldDefaults.outlinedTextFieldColors(
                               focusedBorderColor = MaterialTheme.colors.primary,
                               unfocusedBorderColor = if (isDarkTheme) DarkDivider else Divider,
                               backgroundColor = MaterialTheme.colors.surface
                           ),
                           leadingIcon = {
                               Icon(
                                   Icons.Filled.Person,
                                   contentDescription = "Title",
                                   tint = MaterialTheme.colors.primary
                               )
                           }
                       )
                       
                       OutlinedTextField(
                           value = desc,
                           onValueChange = { desc = it },
                           label = { Text("Description") },
                           modifier = Modifier.fillMaxWidth(),
                           minLines = 3,
                           maxLines = 5,
                           shape = RoundedCornerShape(12.dp),
                           colors = TextFieldDefaults.outlinedTextFieldColors(
                               focusedBorderColor = MaterialTheme.colors.primary,
                               unfocusedBorderColor = if (isDarkTheme) DarkDivider else Divider,
                               backgroundColor = MaterialTheme.colors.surface
                           ),
                           leadingIcon = {
                               Icon(
                                   Icons.Filled.Info,
                                   contentDescription = "Description",
                                   tint = MaterialTheme.colors.primary
                               )
                           }
                       )
                       
                       Button(
                           onClick = {
                               if (editingId == null) {
                                   vm.insert(title, desc)
                               } else {
                                   vm.update(editingId ?: 0L, title, desc)
                                   editingId = null
                               }
                               title = ""
                               desc = ""
                           },
                           modifier = Modifier.fillMaxWidth(),
                           shape = RoundedCornerShape(12.dp),
                           colors = ButtonDefaults.buttonColors(
                               backgroundColor = MaterialTheme.colors.primary,
                               contentColor = MaterialTheme.colors.onPrimary
                           ),
                           enabled = title.isNotBlank() || desc.isNotBlank()
                       ) {
                           Row(
                               horizontalArrangement = Arrangement.Center,
                               verticalAlignment = Alignment.CenterVertically
                           ) {
                               Icon(
                                   Icons.Filled.Done,
                                   contentDescription = null,
                                   modifier = Modifier.size(18.dp)
                               )
                               Spacer(modifier = Modifier.width(8.dp))
                               Text(
                                   if (editingId == null) "Save Note" else "Update Note",
                                   fontWeight = FontWeight.Medium
                               )
                           }
                       }
                   }
               }
           }
           
           // Notes List Header
           item {
               Row(
                   modifier = Modifier
                       .fillMaxWidth()
                       .padding(vertical = 8.dp),
                   horizontalArrangement = Arrangement.SpaceBetween,
                   verticalAlignment = Alignment.CenterVertically
               ) {
                   Text(
                       "📝 Ridho's Notes (${notes.size})",
                       style = MaterialTheme.typography.h6,
                       fontWeight = FontWeight.Bold,
                       color = MaterialTheme.colors.onBackground
                   )
                   
                   if (notes.isNotEmpty()) {
                       Text(
                           "Tap to edit",
                           style = MaterialTheme.typography.caption,
                           color = MaterialTheme.colors.onBackground.copy(alpha = 0.6f)
                       )
                   }
               }
           }
           
           // Notes List
           if (notes.isEmpty()) {
               item {
                   EmptyState()
               }
           } else {
               items(notes) { note ->
                   NoteItem(
                       note = note,
                       onClick = {
                           editingId = note.id
                           title = note.title
                           desc = note.description
                       },
                       onDelete = { vm.delete(note) }
                   )
               }
           }
       }
   }
}

@Composable
fun NoteItem(note: Note, onClick: () -> Unit, onDelete: () -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    val isDarkTheme = isSystemInDarkTheme()
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        backgroundColor = if (isDarkTheme) DarkCardBackground else CardBackground,
        elevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = note.title.ifBlank { "Untitled Note" },
                        style = MaterialTheme.typography.h6,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colors.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val displayText = if (note.description.length > 100 && !isExpanded) {
                        note.description.take(100) + "..."
                    } else {
                        note.description.ifBlank { "No description" }
                    }
                    
                    Text(
                        text = displayText,
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
                    )
                    
                    if (note.description.length > 100) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isExpanded) "Show less" else "Show more",
                            style = MaterialTheme.typography.caption,
                            color = MaterialTheme.colors.primary,
                            modifier = Modifier.clickable { isExpanded = !isExpanded }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                IconButton(
                    onClick = onDelete
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colors.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.List,
            contentDescription = "No notes",
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colors.onBackground.copy(alpha = 0.3f)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            "No notes yet",
            style = MaterialTheme.typography.h6,
            color = MaterialTheme.colors.onBackground.copy(alpha = 0.6f),
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            "Create your first note to get started",
            style = MaterialTheme.typography.body2,
            color = MaterialTheme.colors.onBackground.copy(alpha = 0.5f)
        )
    }
}