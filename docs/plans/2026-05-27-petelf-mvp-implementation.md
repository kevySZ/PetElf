# PetElf MVP Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Build the first local-only Android MVP for PetElf: start/continue flow, default pet, pet raising, inventory, pet list, journey, discovery/capture, and desktop floating pet.

**Architecture:** Keep the current single `:app` Gradle module, but implement clean internal packages under `com.kevy.petelf`: `core`, `domain`, `data`, `presentation`, `floating`, and `ui`. Domain rules stay pure Kotlin and test-first; Room/DataStore live only in `data`; Activity/Fragment/ViewModel and the floating service consume use cases instead of DAOs.

**Tech Stack:** Android native View system, Kotlin, AppCompat, Material Components, Room, DataStore, Lifecycle ViewModel, Kotlin Coroutines/Flow, JUnit local tests, Espresso instrumentation tests for key screens.

---

## Source Documents

- `D:\Android\Projects\PetElf\docs\petelf-android-floating-pet-prd.md`
- `D:\Android\Projects\PetElf\docs\petelf-ui-design.md`
- `D:\Android\Projects\PetElf\docs\petelf-android-architecture.md`
- `D:\Android\Projects\PetElf\docs\petelf-pet-naming-review.md`

## Global Rules

- Use TDD for domain rules and use cases.
- Do not add account, network, cloud sync, store, battle, skill, or visible attribute UI.
- Do not expose hidden pet attributes in screen state.
- Keep Chinese UI strings in `res/values/strings.xml`.
- Keep first implementation in one Gradle module; do not split modules yet.
- Run `.\gradlew.bat :app:testDebugUnitTest` after each domain/data task.
- Run `.\gradlew.bat :app:assembleDebug` after each UI or manifest task.
- If this folder is later initialized as git, commit after each task.

---

## Task 1: Build Configuration And Kotlin Baseline

**Files:**
- Modify: `D:\Android\Projects\PetElf\gradle\libs.versions.toml`
- Modify: `D:\Android\Projects\PetElf\build.gradle.kts`
- Modify: `D:\Android\Projects\PetElf\app\build.gradle.kts`
- Modify: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\ExampleUnitTest.kt`

**Step 1: Add dependency aliases**

Add version catalog entries for:

- Kotlin Android plugin.
- KSP plugin.
- Room runtime, KTX, compiler, testing.
- DataStore preferences.
- Lifecycle ViewModel KTX and runtime KTX.
- Coroutines Android and test.
- Fragment KTX.
- ConstraintLayout if XML layouts use constraints.

Keep versions centralized in `libs.versions.toml`. Use versions compatible with AGP `9.1.0` and Gradle `9.3.1`; verify in Android Studio/Gradle sync before coding.

**Step 2: Enable Kotlin and KSP**

Apply Kotlin Android and KSP plugins in `app/build.gradle.kts`.

Enable:

- `buildFeatures.viewBinding = true`
- Java 11 compatibility already exists.
- Kotlin JVM target 11 if the Kotlin DSL requires it.

**Step 3: Add app dependencies**

Add implementation dependencies for Room, DataStore, Lifecycle, Coroutines, Fragment KTX, and Material. Add KSP compiler dependency for Room.

**Step 4: Replace placeholder test**

Change `ExampleUnitTest.kt` into a simple environment test named `BuildEnvironmentTest` or create a new test and delete the placeholder later. Keep one passing test to confirm Kotlin/JUnit wiring.

**Step 5: Verify**

Run:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Expected:

- Gradle syncs dependencies.
- Kotlin tests compile.
- Unit tests pass.

**Step 6: Commit**

If git is initialized:

```powershell
git add gradle/libs.versions.toml build.gradle.kts app/build.gradle.kts app/src/test/java/com/kevy/petelf
git commit -m "chore: configure kotlin android dependencies"
```

---

## Task 2: Core Package And Shared Result Types

**Files:**
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\core\result\AppResult.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\core\error\AppError.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\core\clock\AppClock.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\core\random\RandomSource.kt`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\core\result\AppResultTest.kt`

**Step 1: Write failing tests**

Test that:

- `AppResult.Success` exposes value.
- `AppResult.Failure` exposes error.
- `RandomSource` can be faked with deterministic integer output.

**Step 2: Run RED**

Run:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*AppResultTest"
```

Expected: FAIL because classes do not exist.

**Step 3: Implement minimal core classes**

Create:

- `sealed interface AppResult<out T>`
- `sealed interface AppError`
- `interface AppClock { fun nowMillis(): Long }`
- `interface RandomSource { fun nextInt(bound: Int): Int; fun nextDouble(): Double }`

Add basic errors:

- `SaveNotFound`
- `PetNotFound`
- `InventoryItemNotFound`
- `InventoryItemNotUsable`
- `NotEnoughItem`
- `PetIsOnJourney`
- `PetLimitReached`
- `CannotReleaseDisplayPet`
- `DiscoveryExpired`
- `FloatingPermissionMissing`
- `DatabaseError`

**Step 4: Run GREEN**

Run the same test command. Expected: PASS.

**Step 5: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/core app/src/test/java/com/kevy/petelf/core
git commit -m "feat: add core result and error types"
```

---

## Task 3: Domain Models

**Files:**
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\PetAttribute.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\PetStage.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\MutationType.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\PetSpecies.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\OwnedPet.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\ItemCategory.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\ItemDefinition.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\InventoryItem.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\Journey.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\DiscoveryEvent.kt`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\domain\model\PetAttributeTest.kt`

**Step 1: Write failing tests**

Test that:

- Basic attributes are exactly `WATER`, `FIRE`, `METAL`, `EARTH`, `WIND`.
- Rare attributes are exactly `DARK`, `LIGHT`, `THUNDER`, `BLACK_GOLD`, `NIRVANA`.
- `NONE` is available as default.

**Step 2: Run RED**

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*PetAttributeTest"
```

Expected: FAIL.

**Step 3: Implement domain models**

Create pure Kotlin data classes and enums. Do not import Android, Room, or UI classes.

**Step 4: Run GREEN**

Run all domain model tests. Expected: PASS.

**Step 5: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/domain/model app/src/test/java/com/kevy/petelf/domain/model
git commit -m "feat: add petelf domain models"
```

---

## Task 4: Growth And Mutation Rules

**Files:**
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\rules\GrowthRule.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\rules\MutationRule.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\rules\MutationResult.kt`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\domain\rules\GrowthRuleTest.kt`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\domain\rules\MutationRuleTest.kt`

**Step 1: Write failing tests**

Test:

- Level thresholds map to juvenile, sub-adult, adult.
- Normal roll returns normal mutation.
- Light mutation only picks water/fire/metal/earth/wind.
- Rare mutation only picks dark/light/thunder/black-gold/nirvana.
- Boundary rolls enforce 88/10/2 distribution bands.

**Step 2: Run RED**

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*GrowthRuleTest" --tests "*MutationRuleTest"
```

Expected: FAIL.

**Step 3: Implement rules**

Use injected `RandomSource`, not `kotlin.random.Random` directly inside rules.

**Step 4: Run GREEN**

Run rule tests. Expected: PASS.

**Step 5: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/domain/rules app/src/test/java/com/kevy/petelf/domain/rules
git commit -m "feat: add growth and mutation rules"
```

---

## Task 5: Inventory, Capture, Discovery, And Journey Rules

**Files:**
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\rules\CaptureRule.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\rules\DiscoveryEntranceRule.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\rules\JourneyRule.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\model\CaptureToolRank.kt`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\domain\rules\CaptureRuleTest.kt`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\domain\rules\DiscoveryEntranceRuleTest.kt`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\domain\rules\JourneyRuleTest.kt`

**Step 1: Write failing tests**

Test:

- Basic capture tool has unlimited durability.
- Normal/advanced/rare capture tools have 10/5/3 durability.
- Discovery does not open when hunger is too low.
- Discovery respects minimum interval.
- Journey cannot start when already active.
- Journey result bands match 10/50/25/10/5.

**Step 2: Run RED**

Run:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*CaptureRuleTest" --tests "*DiscoveryEntranceRuleTest" --tests "*JourneyRuleTest"
```

Expected: FAIL.

**Step 3: Implement rules**

Keep probabilities configurable constants in rule classes. Do not surface exact probabilities in UI models.

**Step 4: Run GREEN**

Run all rule tests. Expected: PASS.

**Step 5: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/domain/rules app/src/main/java/com/kevy/petelf/domain/model app/src/test/java/com/kevy/petelf/domain/rules
git commit -m "feat: add capture discovery and journey rules"
```

---

## Task 6: Repository Interfaces And Use Cases

**Files:**
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\repository`
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\domain\usecase`
- Test package: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\domain\usecase`

**Step 1: Create repository interfaces**

Create:

- `PetRepository`
- `InventoryRepository`
- `SaveRepository`
- `DiscoveryRepository`
- `JourneyRepository`
- `FloatingPreferenceRepository`

Use `Flow` for observed state and `AppResult` for operations that can fail.

**Step 2: Write fake repositories in tests**

Create fakes under test sources for use case tests.

**Step 3: Write failing use case tests**

Minimum tests:

- `StartNewGameUseCase` creates save, default pet, initial inventory.
- `FeedPetUseCase` consumes food and increases hunger.
- `ReleasePetUseCase` fails when releasing display pet.
- `StartJourneyUseCase` fails when pet is already out.
- `AttemptCaptureUseCase` handles pet limit reached.

**Step 4: Run RED**

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*UseCaseTest"
```

Expected: FAIL.

**Step 5: Implement use cases**

Create use cases listed in `petelf-android-architecture.md`, starting with only those needed by MVP screens.

**Step 6: Run GREEN**

Run use case tests. Expected: PASS.

**Step 7: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/domain/repository app/src/main/java/com/kevy/petelf/domain/usecase app/src/test/java/com/kevy/petelf/domain/usecase
git commit -m "feat: add domain repositories and use cases"
```

---

## Task 7: Room Entities, DAO, Database, And Seed Data

**Files:**
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\data\local\entity`
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\data\local\dao`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\data\local\database\PetElfDatabase.kt`
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\data\mapper`
- Create folder: `D:\Android\Projects\PetElf\app\src\main\assets\seed`
- Create: `D:\Android\Projects\PetElf\app\src\main\assets\seed\pet_species.json`
- Create: `D:\Android\Projects\PetElf\app\src\main\assets\seed\items_food.json`
- Create: `D:\Android\Projects\PetElf\app\src\main\assets\seed\items_tools.json`
- Create: `D:\Android\Projects\PetElf\app\src\main\assets\seed\items_manuals.json`
- Test: `D:\Android\Projects\PetElf\app\src\androidTest\java\com\kevy\petelf\data\local\PetElfDatabaseTest.kt`

**Step 1: Create entities**

Create:

- `PetSpeciesEntity`
- `OwnedPetEntity`
- `ItemDefinitionEntity`
- `InventoryItemEntity`
- `JourneyEntity`
- `DiscoveryEventEntity`
- `GameSaveEntity`

**Step 2: Create DAOs**

Create DAO operations for observing pets, inventory, active journey, active discovery, and save state.

**Step 3: Create mappers**

Map entity to domain and domain to entity. Keep mapping functions in `data.mapper`.

**Step 4: Add seed JSON**

Start with 12 species from the naming document and initial food/tool/manual definitions. Include capture tools with durability:

- Basic: permanent.
- Normal: 10.
- Advanced: 5.
- Rare: 3.

**Step 5: Write instrumentation database test**

Test insert/read for:

- Pet species.
- Owned pet.
- Inventory item.

**Step 6: Run test**

Run:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Expected: PASS on connected emulator/device. If no device is available, run `.\gradlew.bat :app:assembleDebug` and defer instrumentation run.

**Step 7: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/data app/src/main/assets/seed app/src/androidTest/java/com/kevy/petelf/data
git commit -m "feat: add room database and seed data"
```

---

## Task 8: DataStore And Repository Implementations

**Files:**
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\data\preferences`
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\data\repository`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\app\AppContainer.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\app\PetElfApplication.kt`
- Modify: `D:\Android\Projects\PetElf\app\src\main\AndroidManifest.xml`

**Step 1: Implement DataStore preferences**

Store:

- Display pet ID.
- Floating enabled.
- Floating position.
- Permission guide shown.

**Step 2: Implement repository classes**

Implement all domain repository interfaces in `data.repository`.

**Step 3: Implement AppContainer**

Create database, DAOs, preferences, repositories, rules, and use cases in one place. Keep this simple; do not add Hilt yet.

**Step 4: Register Application**

Add `android:name=".app.PetElfApplication"` to the manifest.

**Step 5: Verify**

Run:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Expected: PASS.

**Step 6: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/data app/src/main/java/com/kevy/petelf/app app/src/main/AndroidManifest.xml
git commit -m "feat: add local repositories and app container"
```

---

## Task 9: Main Activity, Navigation Shell, Theme, And Strings

**Files:**
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\MainActivity.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\activity_main.xml`
- Modify: `D:\Android\Projects\PetElf\app\src\main\AndroidManifest.xml`
- Modify: `D:\Android\Projects\PetElf\app\src\main\res\values\strings.xml`
- Modify: `D:\Android\Projects\PetElf\app\src\main\res\values\colors.xml`
- Modify: `D:\Android\Projects\PetElf\app\src\main\res\values\themes.xml`
- Modify: `D:\Android\Projects\PetElf\app\src\main\res\values-night\themes.xml`

**Step 1: Add design tokens**

Add colors from `petelf-ui-design.md`:

- 草芽绿.
- 暖杏色.
- 湖水蓝.
- 晨雾白.
- 文本色.
- 警示橙.
- 删除红.

**Step 2: Add strings**

Add strings for:

- `开始`
- `继续游戏`
- `玩法介绍`
- `关于`
- `宠物`
- `背包`
- `伙伴`
- `喂食`
- `互动`
- `江湖`
- `主页`
- Permission guide strings.

**Step 3: Create activity layout**

Use a single container for fragments. Keep navigation manual or use FragmentManager directly; do not introduce Navigation Component unless needed.

**Step 4: Register activity**

Manifest must declare `MainActivity` with launcher intent.

**Step 5: Verify**

Run:

```powershell
.\gradlew.bat :app:assembleDebug
```

Expected: Debug APK builds.

**Step 6: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/MainActivity.kt app/src/main/res app/src/main/AndroidManifest.xml
git commit -m "feat: add main activity shell and theme"
```

---

## Task 10: Home Screen

**Files:**
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\home\HomeFragment.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\home\HomeViewModel.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\home\HomeUiState.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\fragment_home.xml`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\presentation\home\HomeViewModelTest.kt`

**Step 1: Write failing ViewModel tests**

Test:

- No save shows `开始`.
- Existing save shows `继续游戏`.
- Start calls `StartNewGameUseCase`.

**Step 2: Run RED**

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*HomeViewModelTest"
```

Expected: FAIL.

**Step 3: Implement HomeViewModel**

Expose `HomeUiState` as `StateFlow`.

**Step 4: Implement HomeFragment**

Follow UI design:

- App name.
- Pet placeholder.
- Primary button.
- About and guide buttons.

**Step 5: Wire navigation**

Start/continue navigates to game shell.

**Step 6: Verify**

Run unit tests and assemble:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

**Step 7: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/presentation/home app/src/main/res/layout/fragment_home.xml app/src/main/res/values/strings.xml
git commit -m "feat: add home screen"
```

---

## Task 11: Game Shell With Three Tabs

**Files:**
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\game\GameFragment.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\game\GameViewModel.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\game\GameUiState.kt`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\fragment_game.xml`
- Create: menu resource for bottom navigation if using `BottomNavigationView`

**Step 1: Write ViewModel test**

Test floating state mapping:

- Enabled shows enabled status.
- Permission missing maps to orange/warning state.

**Step 2: Run RED**

Run GameViewModel test. Expected: FAIL.

**Step 3: Implement GameViewModel**

Observe current display pet summary and floating state.

**Step 4: Implement GameFragment**

Use bottom tabs:

- 宠物.
- 背包.
- 伙伴.

**Step 5: Add placeholder child fragments**

Temporarily mount placeholder `PetFragment`, `InventoryFragment`, `PetListFragment` containers if their full implementation is not ready.

**Step 6: Verify**

Run:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

**Step 7: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/presentation/game app/src/main/res/layout/fragment_game.xml app/src/main/res/menu
git commit -m "feat: add game tab shell"
```

---

## Task 12: Pet Screen

**Files:**
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\pet`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\fragment_pet.xml`
- Create shared widgets if needed under `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\ui\widget`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\presentation\pet\PetViewModelTest.kt`

**Step 1: Write failing tests**

Test:

- `PetUiState` includes hunger/force/magic/experience/level/friendliness.
- `PetUiState` does not expose hidden attribute text.
- Journey button disabled when pet is out.
- Discovery entrance visible only when active.

**Step 2: Run RED**

Run PetViewModel test. Expected: FAIL.

**Step 3: Implement ViewModel and UI state**

Map domain `OwnedPet` to visible UI fields only.

**Step 4: Implement layout**

Include:

- Pet image placeholder.
- Stage and level tags.
- Status bars.
- Feed/interact/journey buttons.
- Discovery entrance indicator.

**Step 5: Wire actions**

Connect buttons to use cases:

- Feed opens inventory food picker or uses selected default food if design chooses shortcut.
- Interact directly calls interaction use case.
- Journey opens journey dialog.

**Step 6: Verify**

Run:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

**Step 7: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/presentation/pet app/src/main/res/layout/fragment_pet.xml
git commit -m "feat: add pet screen"
```

---

## Task 13: Inventory Screen

**Files:**
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\inventory`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\fragment_inventory.xml`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\item_inventory_grid.xml`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\presentation\inventory\InventoryViewModelTest.kt`

**Step 1: Write failing tests**

Test:

- Category filter returns all/food/tools/manuals.
- Item durability text is shown for tools.
- Use food calls correct use case.
- Unusable item produces disabled use action.

**Step 2: Run RED**

Run InventoryViewModel test. Expected: FAIL.

**Step 3: Implement RecyclerView adapter**

Use fixed square grid item layout with 4 columns.

**Step 4: Implement ViewModel**

Expose selected category, item grid, selected item details, and use state.

**Step 5: Implement Fragment**

Add category tabs and bottom detail panel.

**Step 6: Verify**

Run tests and assemble.

**Step 7: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/presentation/inventory app/src/main/res/layout/fragment_inventory.xml app/src/main/res/layout/item_inventory_grid.xml
git commit -m "feat: add inventory screen"
```

---

## Task 14: Pet List And Release Flow

**Files:**
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\petlist`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\fragment_pet_list.xml`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\item_owned_pet.xml`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\presentation\petlist\PetListViewModelTest.kt`

**Step 1: Write failing tests**

Test:

- Count text shows `伙伴 n/10`.
- Display pet is marked.
- Release current display pet is disabled or fails.
- Set display pet calls `SetDisplayPetUseCase`.

**Step 2: Run RED**

Run PetListViewModel test. Expected: FAIL.

**Step 3: Implement ViewModel**

Expose list and selected pet state.

**Step 4: Implement Fragment and adapter**

List items include avatar placeholder, name, stage, level, status, display marker.

**Step 5: Implement release confirmation**

Use Material dialog:

- `确认放生`
- `放生后，这只伙伴会离开当前存档。`
- `确认放生`
- `再想想`

**Step 6: Verify**

Run tests and assemble.

**Step 7: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/presentation/petlist app/src/main/res/layout/fragment_pet_list.xml app/src/main/res/layout/item_owned_pet.xml
git commit -m "feat: add pet list and release flow"
```

---

## Task 15: Journey Flow

**Files:**
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\journey`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\dialog_journey.xml`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\presentation\journey\JourneyViewModelTest.kt`

**Step 1: Write failing tests**

Test:

- Ready state shows `出发`.
- Active state shows remaining time.
- Complete state shows result.
- Encountered pet result exposes invite/reject actions.

**Step 2: Run RED**

Run JourneyViewModel test. Expected: FAIL.

**Step 3: Implement JourneyViewModel**

Use `ObserveJourneyStateUseCase`, `StartJourneyUseCase`, `CompleteJourneyUseCase`.

**Step 4: Implement dialog**

Support:

- Before departure.
- Out.
- Return result.
- Encounter confirmation.

**Step 5: Wire Pet screen and floating menu**

Both should use the same journey use cases.

**Step 6: Verify**

Run tests and assemble.

**Step 7: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/presentation/journey app/src/main/res/layout/dialog_journey.xml
git commit -m "feat: add journey flow"
```

---

## Task 16: Discovery And Capture Flow

**Files:**
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\discovery`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\fragment_discovery.xml`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\item_capture_tool.xml`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\presentation\discovery\DiscoveryViewModelTest.kt`

**Step 1: Write failing tests**

Test:

- Active event shows `附近有动静`.
- Tool list includes permanent basic tool and durability tools.
- Capture success shows pet result.
- Capture item result shows item reward.
- Expired event maps to short message.

**Step 2: Run RED**

Run DiscoveryViewModel test. Expected: FAIL.

**Step 3: Implement ViewModel**

Expose event state, capture tools, selected tool, and result state.

**Step 4: Implement Fragment**

Follow UI design:

- Event title.
- Scene placeholder.
- Horizontal capture tool selector.
- Action button.

**Step 5: Wire Pet screen entrance**

Clicking `附近有动静` opens discovery flow.

**Step 6: Verify**

Run tests and assemble.

**Step 7: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/presentation/discovery app/src/main/res/layout/fragment_discovery.xml app/src/main/res/layout/item_capture_tool.xml
git commit -m "feat: add discovery and capture flow"
```

---

## Task 17: About And How-To-Play Screens

**Files:**
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\about`
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\presentation\guide`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\fragment_about.xml`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\fragment_guide.xml`
- Modify: `D:\Android\Projects\PetElf\app\src\main\res\values\strings.xml`

**Step 1: Add strings**

Add concise local-only/privacy/how-to-play strings.

**Step 2: Implement static screens**

About:

- Local-only.
- No account.
- No network.
- Version.

Guide:

- Feeding.
- Interaction.
- Journey.
- Discovery/capture.
- Growth/mutation.

**Step 3: Wire from Home**

Home buttons navigate to these screens.

**Step 4: Verify**

Run:

```powershell
.\gradlew.bat :app:assembleDebug
```

Expected: PASS.

**Step 5: Commit**

```powershell
git add app/src/main/java/com/kevy/petelf/presentation/about app/src/main/java/com/kevy/petelf/presentation/guide app/src/main/res/layout/fragment_about.xml app/src/main/res/layout/fragment_guide.xml app/src/main/res/values/strings.xml
git commit -m "feat: add about and guide screens"
```

---

## Task 18: Floating Window Permission And Service

**Files:**
- Modify: `D:\Android\Projects\PetElf\app\src\main\AndroidManifest.xml`
- Create package: `D:\Android\Projects\PetElf\app\src\main\java\com\kevy\petelf\floating`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\view_floating_pet.xml`
- Create: `D:\Android\Projects\PetElf\app\src\main\res\layout\view_floating_pet_menu.xml`
- Test: `D:\Android\Projects\PetElf\app\src\test\java\com\kevy\petelf\floating\FloatingPetStateMapperTest.kt`

**Step 1: Add permissions and service declaration**

Add:

- `android.permission.SYSTEM_ALERT_WINDOW`
- Foreground service permission if target SDK requires it.
- `FloatingPetService` declaration.

**Step 2: Write mapper test**

Test that:

- Hungry pet maps to `有点饿`.
- Active journey maps to `出门啦`.
- Returned journey maps to `回来了`.
- Hidden attribute is not present in floating UI state.

**Step 3: Implement service and controller**

Create:

- `FloatingPetService`
- `FloatingPetController`
- `FloatingPetUiState`
- `FloatingPetStateMapper`

**Step 4: Implement permission guide**

From game shell floating status button:

- Show dialog `开启桌面伙伴`.
- `去开启` opens system overlay permission settings.
- `暂不开启` dismisses.

**Step 5: Implement floating view**

Support:

- Drag.
- Tap.
- Menu with feed/interact/journey/home.
- Position persistence.

**Step 6: Verify**

Run:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Manual check on device:

- Permission request opens correct settings.
- Denying permission keeps main app playable.
- Granting permission shows floating pet.

**Step 7: Commit**

```powershell
git add app/src/main/AndroidManifest.xml app/src/main/java/com/kevy/petelf/floating app/src/main/res/layout/view_floating_pet.xml app/src/main/res/layout/view_floating_pet_menu.xml
git commit -m "feat: add floating pet service"
```

---

## Task 19: Visual Polish And Placeholder Assets

**Files:**
- Create folder: `D:\Android\Projects\PetElf\app\src\main\res\drawable`
- Add placeholder drawables for pet silhouettes, item icons, status backgrounds.
- Modify layouts from previous tasks.

**Step 1: Add drawable placeholders**

Create simple original placeholder resources:

- Pet default juvenile.
- Food icon.
- Tool icon.
- Manual icon.
- Journey icon.
- Discovery scene placeholder.

**Step 2: Apply UI design tokens**

Ensure:

- Main containers use max 8dp corner radius.
- Buttons are 48dp/40dp according to design.
- Inventory grid is stable 4 columns.
- Floating pet is 72dp to 96dp.

**Step 3: Check text fit**

Manually inspect Chinese strings on 360dp-width emulator.

**Step 4: Verify**

Run:

```powershell
.\gradlew.bat :app:assembleDebug
```

Expected: PASS.

**Step 5: Commit**

```powershell
git add app/src/main/res
git commit -m "style: apply petelf visual system"
```

---

## Task 20: End-To-End MVP Verification

**Files:**
- Create: `D:\Android\Projects\PetElf\docs\verification\2026-05-27-mvp-checklist.md`
- Optional Test: `D:\Android\Projects\PetElf\app\src\androidTest\java\com\kevy\petelf\MvpSmokeTest.kt`

**Step 1: Run unit tests**

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Expected: PASS.

**Step 2: Build debug APK**

```powershell
.\gradlew.bat :app:assembleDebug
```

Expected: PASS.

**Step 3: Run instrumentation if device is connected**

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Expected: PASS or record no-device blocker.

**Step 4: Manual acceptance checklist**

Verify:

- No save shows `开始`.
- First start creates default juvenile pet.
- Existing save shows `继续游戏`.
- Game shell shows 宠物/背包/伙伴.
- Pet screen does not show hidden attribute.
- Feeding changes hunger and consumes food.
- Interaction changes friendliness.
- Journey cannot start twice.
- Journey returns one configured event result.
- Discovery entrance can open under rule-controlled conditions.
- Capture tools show permanent/10/5/3 durability.
- Pet list caps at 10.
- Display pet cannot be released directly.
- Floating permission denial keeps app usable.
- Floating pet can show, drag, tap, and open menu after permission.

**Step 5: Record results**

Create verification note with:

- Commands run.
- Pass/fail result.
- Device/emulator used.
- Known issues.
- Deferred items.

**Step 6: Commit**

```powershell
git add docs/verification app/src/androidTest/java/com/kevy/petelf
git commit -m "test: add mvp verification checklist"
```

---

## Deferred Work

- Real original pet artwork.
- More than 12 species.
- More mutation variants.
- WorkManager-based return notifications.
- Accessibility polish.
- Multi-module Gradle split.
- Hilt migration.
- Pet detail illustrated bestiary.
- Attribute expansion.
- Combat and skills remain intentionally excluded.

