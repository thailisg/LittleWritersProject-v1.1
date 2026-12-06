package com.thai.littlewritters.data

import com.thai.littlewritters.model.StoryProject
import com.thai.littlewritters.model.Chapter
import com.thai.littlewritters.model.Note

interface ProjectData {
    /*=======General functions for projects=========*/
    suspend fun createProject(project: StoryProject)
    suspend fun getAllProjects(): List<StoryProject>
    suspend fun getProjectById(id: Int): StoryProject?
    suspend fun updateProject(project: StoryProject)
    suspend fun deleteProject(id: Int)

    /*=======Functions for chapters in projects=======*/
    suspend fun addChapter(projectId: Int, chapter: Chapter)
    suspend fun getChapters(projectId: Int): List<Chapter>
    suspend fun getChapterById(projectId: Int, chapterId: Int): Chapter?
    suspend fun updateChapter(projectId: Int, chapter: Chapter)
    suspend fun deleteChapter(projectId: Int, chapterId: Int)

    /* ===============Note Functions================= */

    suspend fun addNote(projectId: Int, note: Note)
    suspend fun getNotes(projectId: Int): List<Note>
    suspend fun getNoteById(projectId: Int, noteId: Int): Note?
    suspend fun updateNote(projectId: Int, note: Note)
    suspend fun deleteNote(projectId: Int, noteId: Int)
}