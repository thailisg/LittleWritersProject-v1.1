package com.thai.littlewritters.controller

import com.thai.littlewritters.model.StoryProject
import com.thai.littlewritters.data.ProjectData
import com.thai.littlewritters.model.Chapter
import com.thai.littlewritters.model.Note

class ProjectController(
    val projectData: ProjectData
)
{
    /*Add a new project/story */
    suspend fun createProject(project: StoryProject) {
        projectData.createProject(project)
    }

    /*Bring All projects/stories in console*/
    suspend fun getAllProjects(): List<StoryProject> {
        return projectData.getAllProjects()
    }

    /*Bring a single project/story by id in console*/
    suspend fun getProjectById(id: Int): StoryProject? {
        return projectData.getProjectById(id)
    }

    /*Update a project*/
    suspend fun updateProject(project: StoryProject) {
        projectData.updateProject(project)
    }

    /*Delete a project*/
    suspend fun deleteProject(id: Int){
        projectData.deleteProject(id)
    }

    /*Add a chapter to a project*/
    suspend fun addChapter(projectId: Int, chapter: Chapter) {
        projectData.addChapter(projectId, chapter)
    }

    /*Bring All chapters from a project*/
    suspend fun getChapters(projectId: Int): List<Chapter> {
        return projectData.getChapters(projectId)
    }

    /*Bring a single chapter from a project*/
    suspend fun getChapterById(projectId: Int, chapterId: Int): Chapter? {
        return projectData.getChapterById(projectId, chapterId)
    }

    /*Update a chapter*/
    suspend fun updateChapter(projectId: Int, chapter: Chapter) {
        projectData.updateChapter(projectId, chapter)
    }

    /*Delete a chapter*/
    suspend fun deleteChapter(projectId: Int, chapterId: Int){
        projectData.deleteChapter(projectId, chapterId)
    }

    /*Add a note to a project*/
    suspend fun addNote(projectId: Int, note: Note) {
        projectData.addNote(projectId, note)
    }

    /*Bring All notes from a project*/
    suspend fun getNotes(projectId: Int): List<Note> {
        return projectData.getNotes(projectId)
    }

    /*Bring a single note from a project*/
    suspend fun getNoteById(projectId: Int, noteId: Int): Note? {
        return projectData.getNoteById(projectId, noteId)
    }

    /*Update a note*/
    suspend fun updateNote(projectId: Int, note: Note) {
        projectData.updateNote(projectId, note)
    }

    /*Delete a note*/
    suspend fun deleteNote(projectId: Int, noteId: Int) {
        projectData.deleteNote(projectId, noteId)
    }

}