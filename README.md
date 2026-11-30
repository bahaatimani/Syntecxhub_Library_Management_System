# SyntecxHub Library Management System

A Java command-line application for managing a library catalogue.

## Features

- Add books with a required title and author
- Remove books from the catalogue
- Search by title, author, or ISBN
- View all saved books
- Save books between program runs
- Validate required fields and ISBN format
- Prevent duplicate ISBN entries

## Requirements

- Java 17
- Android Studio with Gradle support

## Run in Android Studio

Open the project folder in Android Studio, wait for Gradle sync to complete, then run `LibraryManagementSystem`.

## Data storage

The catalogue is stored in `library.properties` in the program’s working directory. The file is created when the first book is added.

## Menu

- `1` Add a book
- `2` Remove a book
- `3` Search books
- `4` View all books
- `0` Exit