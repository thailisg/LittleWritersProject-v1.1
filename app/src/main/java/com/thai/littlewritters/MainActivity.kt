package com.thai.littlewritters

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.thai.littlewritters.controller.ProjectController
import com.thai.littlewritters.model.Chapter
import com.thai.littlewritters.ui.theme.LittleWrittersTheme
import com.thai.littlewritters.view.Index
import com.thai.littlewritters.view.MyStories
import com.thai.littlewritters.view.StartWriting
import com.thai.littlewritters.view.ChapterEditor
import com.thai.littlewritters.model.Note
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.thai.littlewritters.data.FirestoreProjectData
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val projectData = FirestoreProjectData()
        val controller = ProjectController(projectData)

        setContent {
            LittleWrittersTheme {
                var currentView by remember { mutableStateOf("index") }
                var selectedProjectId by remember { mutableStateOf<Int?>(null) }

                var chapterToEdit by remember { mutableStateOf<Chapter?>(null) }

                //This is for avoid lose the progress if you out of the page
                var draftTitle by remember { mutableStateOf("") }
                var draftDescription by remember { mutableStateOf("") }
                var draftChapters by remember { mutableStateOf<List<Chapter>>(emptyList()) }
                var draftNotes by remember { mutableStateOf<List<Note>>(emptyList()) }
                var isDraftLoaded by remember { mutableStateOf(false) }
                var existingNotes by remember { mutableStateOf<List<Note>>(emptyList()) }

                val scope = rememberCoroutineScope()

                LaunchedEffect(selectedProjectId, currentView) {
                    if (currentView == "edit_chapter" && selectedProjectId != null) {
                        existingNotes = controller.getNotes(selectedProjectId!!)
                    } else {
                        existingNotes = emptyList()
                    }
                }

                when (currentView) {
                    "index" -> Index(
                        startWriting = {
                            selectedProjectId = null
                            draftTitle = ""
                            draftDescription = ""
                            draftChapters = emptyList()
                            draftNotes = emptyList()
                            isDraftLoaded = true
                            currentView = "start_writing"
                        },
                        myStories = {
                            currentView = "my_stories"
                        }
                    )

                    "start_writing" -> StartWriting(
                        controller = controller,
                        projectId = selectedProjectId,
                        title = draftTitle,
                        description = draftDescription,
                        chapters = draftChapters,
                        notes = draftNotes,
                        isDraftLoaded = isDraftLoaded,
                        onDraftLoaded = { loadedTitle, loadedDescription, loadedChapters ->
                            draftTitle = loadedTitle
                            draftDescription = loadedDescription
                            draftChapters = loadedChapters
                            isDraftLoaded = true
                        },
                        titleChange = { draftTitle = it },
                        descriptionChange = { draftDescription = it },
                        chaptersChange = { draftChapters = it },
                        backClick = {
                            selectedProjectId = null
                            isDraftLoaded = false
                            currentView = "my_stories"
                        },
                        storySaved = {
                            selectedProjectId = null
                            draftNotes = emptyList()
                            isDraftLoaded = false
                            currentView = "my_stories"
                        },
                        editChapter = { chapter ->
                            chapterToEdit = chapter
                            currentView = "edit_chapter"
                        }
                    )

                    "edit_chapter" -> {
                        val currentChapter = chapterToEdit
                        if (currentChapter != null) {
                            val allCurrentNotes = existingNotes + draftNotes
                            val nextNoteId =
                                ((existingNotes + draftNotes).maxOfOrNull { it.id } ?: 0) + 1
                            ChapterEditor(
                                chapter = currentChapter,
                                nextNoteId = nextNoteId,
                                notes = allCurrentNotes,
                                backClick = {
                                    chapterToEdit = null
                                    currentView = "start_writing"
                                },
                                saveChapter = { updatedChapter ->
                                    draftChapters = draftChapters.map { item ->
                                        if (item.id == updatedChapter.id) updatedChapter else item
                                    }
                                    chapterToEdit = null
                                    currentView = "start_writing"
                                },
                                addNote = { newNote ->
                                    val activeProjectId = selectedProjectId

                                    if (activeProjectId != null) {
                                        scope.launch {
                                            controller.addNote(activeProjectId, newNote)
                                            existingNotes = controller.getNotes(activeProjectId)
                                        }
                                    } else {
                                        draftNotes = draftNotes + newNote
                                    }
                                },
                                deleteNote = { noteId ->
                                    val activeProjectId = selectedProjectId

                                    if (activeProjectId != null) {
                                        scope.launch {
                                            controller.deleteNote(activeProjectId, noteId)
                                            existingNotes = controller.getNotes(activeProjectId)
                                        }
                                    } else {
                                        draftNotes = draftNotes.filterNot { it.id == noteId }
                                    }
                                }
                            )
                        }
                    }

                    "my_stories" -> MyStories(
                        controller = controller,
                        backClick = {
                            currentView = "index"
                        },
                        storyClick = { projectId ->
                            selectedProjectId = projectId
                            draftNotes = emptyList()
                            isDraftLoaded = false
                            currentView = "start_writing"
                        },
                        deleteProject = { projectId ->
                            controller.deleteProject(projectId)
                            if (selectedProjectId == projectId) {
                                selectedProjectId = null
                            }
                        }
                    )

                }
            }
        }
    }
}
