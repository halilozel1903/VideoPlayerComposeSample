# Video Player Compose Sample

[![CI](https://github.com/halilozel1903/VideoPlayerComposeSample/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/VideoPlayerComposeSample/actions/workflows/ci.yml)
![Kotlin 2.4](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Media3 1.11](https://img.shields.io/badge/Media3-1.11-34A853)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)

Plays the videos on your phone with [Jetpack Media3](https://developer.android.com/media/media3) and a user interface written entirely in Jetpack Compose. There is no `PlayerView` in an `AndroidView`: the player and its controls are composables too.

| Empty playlist | Playing | After a restart |
| :---: | :---: | :---: |
| <img src="docs/screenshots/empty.png" width="220" alt="Empty playlist"> | <img src="docs/screenshots/playing.png" width="220" alt="Playing"> | <img src="docs/screenshots/restored.png" width="220" alt="After a restart"> |

The videos are parts of [Big Buck Bunny](https://peach.blender.org/) and [Sintel](https://durian.blender.org/), open movies by the Blender Foundation (CC BY 3.0).

## Features

- Add videos with the system's file picker, so the app needs no storage permission
- The playlist is kept when the app is closed or the phone restarts
- Videos play one after another, with buttons for the previous and the next one
- Full screen when you turn the phone
- Pauses in the background, for a phone call and when headphones are unplugged
- A video that can't be played says so, and the others still work

## How it works

```mermaid
flowchart LR
    Screen[VideoPlayerScreen] -->|add, play, remove| VM[VideoPlayerViewModel]
    VM -->|UI state| Screen
    VM --> Player[ExoPlayer]
    VM --> Library[VideoLibrary]
```

| File | What to look at |
| --- | --- |
| [`VideoPlayerScreen`](app/src/main/java/com/halil/ozel/videoplayercomposesample/ui/VideoPlayerScreen.kt) | The `Player` composable of `media3-ui-compose-material3`, the playlist and the file picker |
| [`VideoPlayerViewModel`](app/src/main/java/com/halil/ozel/videoplayercomposesample/ui/VideoPlayerViewModel.kt) | Keeps the list on the screen and the player's own playlist the same, and releases the player |
| [`VideoLibrary`](app/src/main/java/com/halil/ozel/videoplayercomposesample/data/VideoLibrary.kt) | Remembers the videos without a database |
| [`VideoPlayerModule`](app/src/main/java/com/halil/ozel/videoplayercomposesample/di/VideoPlayerModule.kt) | Hilt creates one ExoPlayer per view model, with audio focus |

The playlist has no storage of its own. When you pick a file, the app calls `takePersistableUriPermission`, and Android remembers that permission until the app gives it back. `contentResolver.persistedUriPermissions` is therefore already the list of videos, and removing a video gives its permission back.

This player works in the foreground. To go on playing in the background it would need a `MediaSessionService`.

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/VideoPlayerComposeSample.git
cd VideoPlayerComposeSample
./gradlew installDebug
```

The tests run on your computer with Robolectric: `./gradlew testDebugUnitTest`.

Hilt's compiler does not read Kotlin 2.5 yet, so the project stays on Kotlin 2.4.

## License

MIT, see [LICENSE](LICENSE).
