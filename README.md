# Movies 🎬

A modern Android movie discovery application powered by the **TMDB API**, built with **Jetpack Compose**, **Material 3**, **Clean Architecture**, and **Paging 3**.

## ✨ Features

* **Genre Discovery:** Browse movie genres in a responsive Material 3 grid with custom visual styling.

* **Infinite Scrolling Movie List:** Smooth paginated movie lists per genre using Paging 3 (`MoviesPagingSource`).

* **Debounced Real-Time Search:** Search movies by title with a `400ms` debounce and whitespace trimming (`SearchMoviesPagingSource`).

* **Rich Movie Details:** View movie synopsis, release date, runtime, rating, genres, and backdrop/poster artwork.

*  **YouTube Trailer Playback:** Watch official movie trailers directly inside the detail screen via `YouTubePlayerView`.

* **Paginated User Reviews:** Read user reviews with infinite scrolling (`ReviewsPagingSource`).

* **Offline & Error Handling:** Graceful error states and retry actions across network failures.

## 🏗️ Architecture

The project follows **MVVM + Clean Architecture**, separating concerns across three layers:

```
com.fara.movies
├── common/          
├── core/          
├── data/
│   ├── mapper/      # DTO-to-Domain mappers
│   ├── paging/      # PagingSources (Movies, SearchMovies, Reviews)
│   ├── remote/      # Retrofit TmdbApi service & Moshi DTOs
│   └── repository/  # Repository implementations
├── domain/
│   ├── model/       # Clean Kotlin domain models (Genre, Movie, MovieDetail, Review)
│   ├── repository/  # Repository interfaces
│   └── usecase/     # Single-responsibility business use cases
└── presentation/
    ├── genre/       # Genre grid screen & GenreViewModel
    ├── movies/      # Movie list/search screen & MovieListViewModel
    ├── detail/      # Movie detail, trailer & reviews screen + MovieDetailViewModel
    └── theme/       # Material 3 color schemes & typography

```

## 🛠️ Tech Stack

| Category | Libraries & Tools | 
| ----- | ----- | 
| **Language** | Kotlin | 
| **UI & Design** | Jetpack Compose, Material 3, Material Icons Extended, Coil | 
| **Architecture** | MVVM, Navigation Compose, StateFlow, Coroutines & Flow | 
| **Dependency Injection** | Hilt (`hilt-android`, `hilt-navigation-compose`) | 
| **Networking** | Retrofit, OkHttp, Moshi (Codegen), Chucker (Debug HTTP Inspector) | 
| **Pagination & Media** | AndroidX Paging 3, Android YouTube Player (`core`) | 
| **Testing** | JUnit 4, MockK, `kotlinx-coroutines-test`, `androidx.paging:paging-testing`, Compose UI Test | 

## 🚀 Setup & Installation

### 1. Prerequisites

* **Android Studio** (Ladybug / Meerkat or newer)

* **JDK 17+**

* A free API key / Read Access Token from [The Movie Database (TMDB)](https://www.themoviedb.org/settings/api)

### 2. Configure API Key

Add your TMDB API credentials to your `local.properties` file in the root project directory:

```
TMDB_API_KEY=your_tmdb_api_key_here
```

### 3. Build & Run

1. Clone the repository:

   ```
   git clone https://github.com/fararahe/mandiri_movies.git
   ```

2. Open the project in Android Studio and let Gradle sync dependencies.

3. Run the `app` configuration on an emulator or physical Android device (API 24+).

## 🧪 Testing

The project includes unit tests for **ViewModels** and **PagingSources** as well as **Compose UI tests**:

* **Unit Tests (`app/src/test`):**

    * `GenreViewModelTest`& `MovieDetailViewModelTest`

    * `MoviesPagingSourceTest`, `SearchMoviesPagingSourceTest`, `ReviewsPagingSourceTest`

* **Instrumented UI Tests (`app/src/androidTest`):**

    * `GenreScreenTest`

## 📄 Acknowledgments

* Movie data, images, and reviews provided by [TMDB](https://www.themoviedb.org/). This product uses the TMDB API but is not endorsed or certified by TMDB.
