# Recipe Manager — Android Room Database Assignment

A native Android application built with **Java** that lets users create, view, edit, and delete their own recipes. All recipe data is stored locally on the device using **Room**, Android's official persistence library over SQLite — no internet connection or backend server is required.

This project was built as **Assignment 1** for the Mobile Application Development course.

---

## What the app does

The app is a small recipe manager with a clean card-based UI:

- **Recipe grid** — all saved recipes are displayed in a two-column grid of cards, each showing the meal image, name, price, description, and preparation time.
- **Add a recipe** — tap the floating **+** button, pick a meal image from the device gallery, and fill in the name, price, description, and preparation time. All fields are validated before saving.
- **Edit a recipe** — tap the edit icon on any card to update its details or choose a different image. The image preview is blurred while editing.
- **Delete a recipe** — tap the delete icon and confirm in a dialog. The recipe is removed from the database immediately.
- **Persistent storage** — recipes survive app restarts and remain available offline because everything is saved in a local Room database.
- **Newest first** — recipes are loaded from the database ordered by ID, so the most recently added items appear first.

---

## Screens

| Screen | Purpose |
| --- | --- |
| `MainActivity` | Home screen with the recipe grid and the add button |
| `AddNewRecipe` | Form for creating and saving a new recipe |
| `EditCard` | Form for editing an existing recipe |
| `item_card` | Standalone activity that displays the recipe card layout |

---

## Tech stack

| Layer | Technology |
| --- | --- |
| Language | Java 11 |
| Platform | Android (min SDK 24, target SDK 37) |
| UI | XML layouts, Material Components, ConstraintLayout, RecyclerView, View Binding |
| Local database | Room (SQLite) with DAO, Entity, and singleton database class |
| Image handling | Android Storage Access Framework (`ACTION_OPEN_DOCUMENT`) with persistable URI permissions |
| Build system | Gradle (Kotlin DSL version catalog) |

---

## Database

The Room database is named `recipe_db` and contains a single table, `recipes`, backed by the `Recipe` entity:

| Column | Type | Notes |
| --- | --- | --- |
| `id` | `INTEGER` | Primary key, auto-generated |
| `name` | `TEXT` | Recipe name |
| `price` | `TEXT` | Price entered by the user |
| `description` | `TEXT` | Short recipe description |
| `prepTime` | `TEXT` | Preparation time |
| `imageUri` | `TEXT` | Persisted content URI of the meal image |

`RecipeDao` exposes the following operations:

- `insert(Recipe)` — add a new recipe
- `update(Recipe)` — save changes to an existing recipe
- `delete(Recipe)` / `deleteById(int)` — remove a recipe
- `getAllRecipes()` — fetch all recipes ordered by `id DESC`

`AppDatabase` is a thread-safe singleton that builds the database once per application context.

> Note: the database is configured with `allowMainThreadQueries()` for assignment simplicity. In a production app, database calls should run off the main thread (for example with coroutines, `ExecutorService`, or `LiveData`/`Flow`).

---

## Project structure

```
Assignment_1/
├── app/
│   └── src/main/
│       ├── java/com/example/assignment_1/
│       │   ├── MainActivity.java          # Recipe list screen
│       │   ├── AddNewRecipe.java          # Add recipe screen
│       │   ├── EditCard.java              # Edit recipe screen
│       │   ├── RecipeAdapter.java         # RecyclerView adapter
│       │   ├── item_card.java             # Card activity
│       │   └── db/
│       │       ├── Recipe.java            # Room entity
│       │       ├── RecipeDao.java         # Database access object
│       │       └── AppDatabase.java       # Room database singleton
│       ├── res/
│       │   ├── layout/                    # Screen and card layouts
│       │   ├── drawable/                  # Icons and backgrounds
│       │   └── values/                    # Strings, colors, themes
│       └── AndroidManifest.xml
├── build.gradle
├── settings.gradle
└── gradle/
```

---

## Getting started

### Requirements

- Android Studio (latest stable version recommended)
- JDK 11 or newer
- An Android device or emulator running Android 7.0 (API 24) or higher

### Run the app

1. Clone the repository:

   ```bash
   git clone <repository-url>
   cd Assignment_1
   ```

2. Open the project in Android Studio and let Gradle sync.
3. Select a device or start an emulator.
4. Click **Run ▶** to build and launch the app.

Alternatively, build from the command line:

```bash
./gradlew assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Author

**Suhaib Obaid** — 120232807

Mobile Application Development — Assignment 1

Reference: [Room-Database-Assignment](https://github.com/SuhaibOmar-source/Room-Database-Assignment)
