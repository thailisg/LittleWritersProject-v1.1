package com.thai.littlewritters.data

import com.google.firebase.firestore.FirebaseFirestore
import com.thai.littlewritters.model.Chapter
import com.thai.littlewritters.model.Note
import com.thai.littlewritters.model.StateOfChapter
import com.thai.littlewritters.model.StoryProject
import kotlinx.coroutines.tasks.await

class FirestoreProjectData(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ProjectData {

    val projectsCollection = db.collection("projects")
    val chaptersCollection = db.collection("chapters")
    val notesCollection = db.collection("notes")

    /*Create a New project/story */
    override suspend fun createProject(project: StoryProject) {
        val projectData = mapOf(
            "id" to project.id,
            "title" to project.title,
            "description" to project.description
        )
        projectsCollection
            .document(project.id.toString())
            .set(projectData)
            .await()

        saveRelatedData(project)
    }

    /*Bring All projects/stories */
    override suspend fun getAllProjects(): List<StoryProject> {
        val getProjects = projectsCollection.get().await()
        val projects = mutableListOf<StoryProject>()

        for (document in getProjects.documents) {

            val id = document.getLong("id")?.toInt() ?: continue
            val title = document.getString("title") ?: ""
            val description = document.getString("description") ?: ""

            val project = buildProject(id, title, description)

            projects.add(project)
        }
        return projects
    }

    /*Bring a single project/storie by id */
    override suspend fun getProjectById(id: Int): StoryProject? {
        val document = projectsCollection
            .document(id.toString())
            .get()
            .await()

        if (!document.exists()) return null

        val title = document.getString("title") ?: ""
        val description = document.getString("description") ?: ""

        return buildProject(id, title, description)
    }

    /*Update title and description of a project/story*/
    override suspend fun updateProject(project: StoryProject) {
        val projectData = mapOf(
            "id" to project.id,
            "title" to project.title,
            "description" to project.description
        )

        projectsCollection
            .document(project.id.toString())
            .set(projectData)
            .await()

        saveRelatedData(project)
    }

    /*Delete a single project */
    override suspend fun deleteProject(id: Int) {

        val chapters = chaptersCollection
            .whereEqualTo("projectId", id)
            .get()
            .await()

        val notes = notesCollection
            .whereEqualTo("projectId", id)
            .get()
            .await()

        val batch = db.batch()

        chapters.documents.forEach { batch.delete(it.reference) }
        notes.documents.forEach { batch.delete(it.reference) }
        batch.delete(projectsCollection.document(id.toString()))
        batch.commit().await()
    }

    /* ==================Chapter Functions========================= */

    /*Create a New chapter for a project using the id of the project to connect chapter and project */
    override suspend fun addChapter(projectId: Int, chapter: Chapter) {
        val chapterData = mapOf(
            "id" to chapter.id,
            "projectId" to projectId,
            "title" to chapter.title,
            "number" to chapter.number,
            "content" to chapter.content,
            "stateOfChapter" to chapter.stateOfChapter.name
        )

        chaptersCollection
            .document("${projectId}_${chapter.id}")
            .set(chapterData)
            .await()
    }

    /*Bring all chapters from a project using his id */
    override suspend fun getChapters(projectId: Int): List<Chapter> {
        val snapshot = chaptersCollection
            .whereEqualTo("projectId", projectId)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            val id = document.getLong("id")?.toInt()
                ?: return@mapNotNull null

            val state = document.getString("stateOfChapter")
                ?.let {
                    runCatching { StateOfChapter.valueOf(it) }.getOrNull()
                } ?: StateOfChapter.DRAFT

            Chapter(
                id = id,
                title = document.getString("title") ?: "",
                number = document.getLong("number")?.toInt() ?: 0,
                content = document.getString("content") ?: "",
                stateOfChapter = state
            )
        }
    }

    /*Bring a single chapter from a project using his id */
    override suspend fun getChapterById(
        projectId: Int,
        chapterId: Int
    ): Chapter? {
        val document = chaptersCollection
            .document("${projectId}_${chapterId}")
            .get()
            .await()

        if (!document.exists()) return null

        val state = document.getString("stateOfChapter")
            ?.let {
                runCatching { StateOfChapter.valueOf(it) }.getOrNull()
            } ?: StateOfChapter.DRAFT

        return Chapter(
            id = document.getLong("id")?.toInt() ?: chapterId,
            title = document.getString("title") ?: "",
            number = document.getLong("number")?.toInt() ?: 0,
            content = document.getString("content") ?: "",
            stateOfChapter = state
        )
    }

    /*Update a single chapter from a project using his id */
    override suspend fun updateChapter(
        projectId: Int,
        chapter: Chapter
    ) {
        val chapterData = mapOf(
            "id" to chapter.id,
            "projectId" to projectId,
            "title" to chapter.title,
            "number" to chapter.number,
            "content" to chapter.content,
            "stateOfChapter" to chapter.stateOfChapter.name
        )

        chaptersCollection
            .document("${projectId}_${chapter.id}")
            .set(chapterData)
            .await()
    }

    /*Delete a single chapter from a project using his id */
    override suspend fun deleteChapter(projectId: Int, chapterId: Int) {
        chaptersCollection
            .document("${projectId}_${chapterId}")
            .delete()
            .await()
    }

    /* ================== Note Functions ================== */

    /*Create a new note for a project with his id*/
    override suspend fun addNote(projectId: Int, note: Note) {
        val noteData = mapOf(
            "id" to note.id,
            "projectId" to projectId,
            "title" to note.title,
            "content" to note.content
        )

        notesCollection
            .document("${projectId}_${note.id}")
            .set(noteData)
            .await()
    }

    /*Bring all notes for a project with his id*/
    override suspend fun getNotes(projectId: Int): List<Note> {
        val snapshot = notesCollection
            .whereEqualTo("projectId", projectId)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            val id = document.getLong("id")?.toInt()
                ?: return@mapNotNull null

            Note(
                id = id,
                title = document.getString("title") ?: "",
                content = document.getString("content") ?: ""
            )
        }
    }

    /*Bring a single note for a project with his id*/
    override suspend fun getNoteById(
        projectId: Int,
        noteId: Int
    ): Note? {
        val document = notesCollection
            .document("${projectId}_${noteId}")
            .get()
            .await()

        if (!document.exists()) return null

        return Note(
            id = document.getLong("id")?.toInt() ?: noteId,
            title = document.getString("title") ?: "",
            content = document.getString("content") ?: ""
        )
    }

    /*Update a single note for a project with his id*/
    override suspend fun updateNote(projectId: Int, note: Note) {
        val noteData = mapOf(
            "id" to note.id,
            "projectId" to projectId,
            "title" to note.title,
            "content" to note.content
        )

        notesCollection
            .document("${projectId}_${note.id}")
            .set(noteData)
            .await()
    }

    /*Delete a single note for a project with his id*/
    override suspend fun deleteNote(projectId: Int, noteId: Int) {
        notesCollection
            .document("${projectId}_${noteId}")
            .delete()
            .await()
    }

    /*Build a complete project with its chapters and notes*/
    suspend fun buildProject(
        id: Int,
        title: String,
        description: String
    ): StoryProject {

        val chapters = getChapters(id)
        val notes = getNotes(id)

        return StoryProject(
            id = id,
            title = title,
            description = description,
            chapters = chapters.toMutableList(),
            notes = notes.toMutableList()
        )
    }

    /*Save the chapters and notes related to a project*/
    suspend fun saveRelatedData(project: StoryProject) {

        //Remove chapters that are not more in the project
        val existingChapters = getChapters(project.id)

        for (existing in existingChapters) {
            if (project.chapters.none { it.id == existing.id }) {
                deleteChapter(project.id, existing.id)
            }
        }

        //Save current chapters
        for (chapter in project.chapters) {
            addChapter(project.id, chapter)
        }

        //Remove notes that are not more in the project
        val existingNotes = getNotes(project.id)

        for (existing in existingNotes) {
            if (project.notes.none { it.id == existing.id }) {
                deleteNote(project.id, existing.id)
            }
        }

        //Save notes
        for (note in project.notes) {
            addNote(project.id, note)
        }
    }

}