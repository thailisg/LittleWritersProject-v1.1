# Overview

Little Writers is a writing application I designed for people who enjoy creating stories, especially novels. 
The goal is to provide a space where writers can organize their projects, manage chapters, and store notes and 
ideas related to their stories (with plans to add character profiles and map creation).

This is version 1.2 of the application. The previous versions works with local storage using JSON, but this version works with
Firebase as a cloud database. This allows the application to store and bring stories, chapters, and notes 
from the cloud instead of a local JSON file.

the first version can be found here ([first version](https://github.com/thailisg/LittleWritersProject)). 

When you enter to the application, you will see two options:
1. Start Writing: if you selected this option this will take you to a page where you can add a title and a description or 
synopsis for your story. You can also add chapters using the "+" symbol, that if you click it opens a modal window where you 
can name the chapter and provide a description. Each chapter includes an "X" option to delete it and an
"edit" option that takes you to a page where you can add or update the chapter's content.

2. My Stories: if you choose this option displays a list of all your stories. Each story has a "delete" button, that allow you 
to remove any story you wish. To access a specific story, simply click on the story. Doing so will take you to the same page as 
the "Start Writing" option, but with your story's existing information loaded and ready for editing.

I designed this application with writers in mind. I personally enjoy writing stories, and although I have used many 
different apps, I encountered certain limitations that I feel stop the creative process. That is why I decided to 
develop my own application to remove those barriers and address the aspects I wanted to improve.

Link for the video demonstration

[Software Demo Video](https://youtu.be/OeP7ZbZUynw)

# Cloud Database

Little Writers currently uses Firebase for cloud database storage. It is a NoSQL database.

It currently has three collections:
Projects: where the general project the stories themselves is stored.
Chapters: where the chapters associated with each project are stored.
Notes: where the notes associated with each project are also stored.

The chapters and notes collections use a projectId to associate each document with their story.
The file that communicate with Firestore is FirestoreProjectData, which contains 
the respective CRUD operations in addition to two new functions:

buildProject: retrieves the chapters and notes associated with a story and combines them with their main 
information to bring a complete StoryProject.

saveRelatedData: saves the chapters and notes associated with a project and deletes documents that are no more part of lists.

# Development Environment

To develop the second version of Little Writers, I used the following:

- IDE: Android Studio 
- Programming language: Kotlin
- UI toolkit: Jetpack Compose
- Build system: Gradle
- Cloud database: Firestore
- Library: Kotlin Coroutines

# Useful Websites

{Make a list of websites that you found helpful in this project}
* [Official Kotlin documentation](https://kotlinlang.org/docs/home.html)
* [Firebase Documentation](https://firebase.google.com/docs/firestore/quickstart?hl=es-419&authuser=0&_gl=1*157uqa7*_ga*MTIzODY4OTI4NC4xNzk1NzA1NTg1*_ga_CW55HF8NVT*czE3OTYyNDU1MzYkbzkkZzEkdDE3OTYyNDU4NDAkajE1JGwwJGgw#android)
* [Official Jetpack Compose documentation](https://developer.android.com/develop/ui/compose/side-effects?hl=es-419)

# Future Work

* Character cards: implement CRUD functionality to create, view, update, and delete character cards
* Customizable text: the text area where chapters are written should be customizable
* Add confirmation message when deleting stories or chapters, for example
* Add the possibility to create maps
