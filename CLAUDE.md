# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 重要！！！
所有回复都需要使用中文回复，包括技术回复和子任务回复
在创建完成文件或者文件夹的时候，需要在readme中更新项目的目录结构

## Build & Development

```bash
./gradlew assembleDebug                    # Debug build
./gradlew assembleRelease                  # Release build
./gradlew test                             # Unit tests
./gradlew test --tests "*.ExampleUnitTest" # Single test class
./gradlew connectedAndroidTest             # Instrumented tests
./gradlew lint                             # Lint check
./gradlew clean assembleDebug              # Clean + build
```

- Min SDK 21 / Target SDK 36 / Compile SDK 36
- Java 21, Kotlin 2.3.0, AGP 8.11.2

## Architecture: MVI + Compose Multiplatform

Strict unidirectional data flow. View NEVER modifies state directly.

```
User Action → Intent → ViewModel.handleIntent() → reduce State → Compose UI
                                ↓
                           UiEffect → Navigation / Toast / Snackbar (one-shot)
```

Each feature defines a `Contract.kt` with three sealed types:
- **UiState** — immutable `data class`, exposed as `StateFlow`
- **UiIntent** — `sealed interface`, View sends to ViewModel
- **UiEffect** — `sealed interface`, one-shot via `Channel`, consumed as `Flow`

All ViewModels extend `BaseViewModel<State, Intent, Effect>` which enforces this pattern.

## Package Structure (Feature-first)

```
prac.tanken.pixtagged/
├── core/
│   ├── mvi/              # BaseViewModel, UiState/UiIntent/UiEffect marker interfaces
│   ├── di/               # Koin classes
│   ├── database/         # Room DB, DAOs, DataStore (future)
│   └── util/             # Extensions, constants
├── feature/
│   ├── album/            # Browsing photos and their parent folders in app's media library
│   │   ├── data/         # AlbumRepository
│   │   └── presentation/ # AlbumContract, AlbumViewModel, AlbumScreen
│   ├── tag/              # Manage tags for photos and folders
│   ├── connect/          # Connection between desktop and mobile software
│   └── settings/         # Settings, user profile
├── navigation/           # AppRoute sealed class, AppNavGraph composable, NavTransitions
└── ui/theme/             # Material3 theme, colors, typography
```

## Tech Stack

| Layer         | Choice                                    |
|---------------|-------------------------------------------|
| UI            | Compose Multiplatform + Material Design 3 |
| Architecture  | MVI + Navigation Compose                  |
| Async         | Coroutines + StateFlow/Channel            |
| DI            | Koin                                      |
| Local Storage | DataStore + Room                          |

## Git Workflow

- **Never push directly to `main`** — all changes via PR
- Branch naming: `feature/xxx`, `fix/xxx`, `refactor/xxx`
- PR template: `.github/pull_request_template.md`
- UI strings → `strings.xml` (i18n ready)

## i18n (Internationalization)

Default language is English (`values/strings.xml`). 
Chinese translation in `values-zh/strings.xml`.
Japanese translation in `values-ja/strings.xml`

### Adding new strings

1. Add English string in `composeApp/src/commonMain/composeResources/values/strings.xml`
2. Add Chinese translation in `composeApp/src/commonMain/composeResources/values-zh/strings.xml`
3. Add Japanese translation in `composeApp/src/commonMain/composeResources/values-ja/strings.xml`
4. Reference in Compose via `stringResource(Res.strings.xxx)`

### Naming convention

```
{feature}_{element}_{description}
```

Examples:
- `tags_desc_label` — Tag management feature, tag description field label
- `welcome_get_started` — Welcome feature, get started button text
- `album_error_file_non_existent` — Album feature, error message for the photo file does not exist
- `action_back` — Common action, back button

### Rules
- **Never hardcode UI text** in Composable functions — always use `stringResource()`
- Keep `values/strings.xml`, `values-zh/strings.xml` and `values-ja/strings.xml` in sync
- Escape apostrophes: `Let\'s` not `Let's`
- App name (PixTagged) stay in English in all locales

### Documentations

- `docs/product_spec.md` - product specifications

### Milestones

- M0 Initial phase: Basic feature + Material Design 3 UI
- M1: Back-up feature + sync through USB connection