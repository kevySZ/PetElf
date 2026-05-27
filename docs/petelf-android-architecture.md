# PetElf 安卓模块架构与数据流设计

**版本**：0.1  
**日期**：2026-05-27  
**依据文档**：

- `docs/petelf-android-floating-pet-prd.md`
- `docs/petelf-ui-design.md`
- `docs/petelf-pet-naming-review.md`

---

## 一、架构目标

PetElf 当前是一个安卓原生单应用工程，包名为 `com.kevy.petelf`。第一阶段建议不急于拆成多个 Gradle 模块，而是在 `app` 模块内部按清晰架构分包：领域层、数据层、界面层、悬浮窗层、应用基础层。这样可以降低初期开发成本，同时保证后续可以平滑拆分为独立模块。

核心架构目标：

- 业务规则不依赖安卓界面。
- 数据库实体不直接暴露给界面。
- 页面状态由 ViewModel 统一组装。
- 悬浮窗和主应用共享同一套宠物状态来源。
- 闯江湖、捕捉、变异等规则可单元测试。
- 当前版本完全本地化，不设计网络层。
- 隐藏属性进入领域模型，但不进入界面展示模型。

---

## 二、推荐技术栈

当前工程已有 AppCompat 和 Material 依赖。第一阶段建议继续使用原生 View + Material Components，不引入 Compose，降低工程迁移成本。

建议新增：

- Room：本地结构化数据。
- DataStore：轻量配置，例如当前展示宠物、悬浮窗位置、权限提示状态。
- Lifecycle ViewModel：页面状态管理。
- Kotlin Coroutines / Flow：本地数据观察、倒计时、异步操作。
- WorkManager 或 AlarmManager：后续可用于闯江湖归来提醒；第一版可先用本地时间戳计算。

不建议第一阶段引入：

- 网络框架。
- 账号系统。
- 远程配置。
- 大型游戏引擎。
- 复杂依赖注入框架。如果开发节奏需要，可先手写轻量 `AppContainer`，后续再迁移 Hilt。

---

## 三、第一阶段包结构

建议先在 `app/src/main/java/com/kevy/petelf/` 下采用如下结构：

```text
com.kevy.petelf
├── app
│   ├── PetElfApplication.kt
│   └── AppContainer.kt
├── core
│   ├── clock
│   ├── error
│   ├── result
│   └── random
├── domain
│   ├── model
│   ├── repository
│   ├── usecase
│   └── rules
├── data
│   ├── local
│   │   ├── dao
│   │   ├── entity
│   │   ├── database
│   │   └── seed
│   ├── mapper
│   ├── repository
│   └── preferences
├── presentation
│   ├── home
│   ├── game
│   ├── pet
│   ├── inventory
│   ├── petlist
│   ├── discovery
│   ├── journey
│   ├── about
│   ├── guide
│   └── common
├── floating
│   ├── service
│   ├── controller
│   ├── view
│   └── model
└── ui
    ├── theme
    ├── widget
    └── animation
```

### 依赖方向

```text
presentation -> domain -> core
floating -> domain -> core
data -> domain -> core
app -> presentation / floating / data / domain / core
```

关键规则：

- `domain` 不依赖 Android View、Room、DataStore、Activity、Fragment、Service。
- `presentation` 不直接访问 Room DAO。
- `floating` 不直接访问 Room DAO。
- `data` 实现 `domain.repository` 中定义的接口。
- 数据库实体只存在于 `data.local.entity`。
- 界面只使用界面模型或领域模型，不直接使用数据库实体。

---

## 四、后续可拆分 Gradle 模块

当代码量明显增加后，可以从单模块分包升级为多模块：

```text
:app
:core
:domain
:data
:presentation
:floating
:design-system
```

拆分优先级：

1. 先拆 `domain`，保护业务规则。
2. 再拆 `data`，隔离 Room 和 DataStore。
3. 再拆 `floating`，隔离悬浮窗服务。
4. 最后拆 `presentation` 和 `design-system`。

第一阶段不建议一上来拆多模块，因为当前工程还很轻，PRD 仍在收敛，过早拆分会增加 Gradle 配置和开发成本。

---

## 五、领域模型设计

领域模型是 PetElf 的核心，不应绑定数据库或界面。

### 1. 宠物母本

`PetSpecies`

字段建议：

- `speciesId`
- `speciesName`
- `sourceAnimal`
- `rarity`
- `defaultAttribute`
- `possibleLightAttributes`
- `possibleRareAttributes`
- `juvenileFormName`
- `subAdultFormName`
- `adultFormName`
- `baseHunger`
- `baseForce`
- `baseMagic`
- `baseFriendliness`
- `growthCurve`
- `mutationPool`
- `discoveryWeight`
- `captureDifficulty`
- `bestiaryDescription`

用途：

- 作为生成宠物实例的母本。
- 作为图鉴展示的数据来源。
- 作为成长、变异、发现入口和捕捉难度的基础配置。

### 2. 玩家拥有的宠物

`OwnedPet`

字段建议：

- `petId`
- `speciesId`
- `displayName`
- `stage`
- `level`
- `experience`
- `hunger`
- `force`
- `magic`
- `friendliness`
- `hiddenAttribute`
- `mutationType`
- `isDisplayPet`
- `journeyState`
- `obtainedFrom`
- `obtainedAt`
- `updatedAt`

注意：

- `hiddenAttribute` 必须进入模型，但当前不进入界面展示。
- `stage` 只允许幼年期、亚成期、完全期。
- `mutationType` 可区分正常、轻度变异、稀有变异。

### 3. 属性

`PetAttribute`

枚举建议：

- `NONE`
- `WATER`
- `FIRE`
- `METAL`
- `EARTH`
- `WIND`
- `DARK`
- `LIGHT`
- `THUNDER`
- `BLACK_GOLD`
- `NIRVANA`

界面映射：

- 当前版本不展示该字段。
- 只在成长、变异、发现入口权重和图鉴变体内部使用。

### 4. 物品

`ItemDefinition`

字段建议：

- `itemId`
- `name`
- `category`
- `description`
- `effectType`
- `effectValue`
- `maxDurability`
- `captureRank`

`InventoryItem`

字段建议：

- `inventoryItemId`
- `itemId`
- `quantity`
- `durability`
- `createdAt`
- `updatedAt`

分类：

- 全部由界面聚合。
- 食物。
- 道具。
- 秘籍。

### 5. 闯江湖

`Journey`

字段建议：

- `journeyId`
- `petId`
- `startedAt`
- `expectedReturnAt`
- `completedAt`
- `status`
- `resultType`
- `rewardSummary`

`JourneyResult`

结果类型：

- 一无所获。
- 外出进食。
- 带回食物。
- 带回道具。
- 遇到新宠物。

### 6. 发现事件

`DiscoveryEvent`

字段建议：

- `eventId`
- `openedAt`
- `expiresAt`
- `status`
- `targetSpeciesId`
- `resultType`
- `selectedToolId`
- `rewardSummary`

用途：

- 控制发现入口出现和过期。
- 控制捕捉结果。
- 防止短时间快速刷宠物。

---

## 六、仓库接口

仓库接口定义在 `domain.repository`，实现放在 `data.repository`。

### 1. 宠物仓库

`PetRepository`

职责：

- 观察当前展示宠物。
- 观察拥有宠物列表。
- 创建初始默认宠物。
- 切换展示宠物。
- 更新宠物状态。
- 放生宠物。
- 查询宠物母本。

关键接口方向：

- `observeDisplayPet()`
- `observeOwnedPets()`
- `getOwnedPet(petId)`
- `createDefaultPetIfNeeded()`
- `setDisplayPet(petId)`
- `releasePet(petId)`
- `updatePet(pet)`

### 2. 背包仓库

`InventoryRepository`

职责：

- 观察背包。
- 按分类观察物品。
- 使用物品。
- 增加奖励物品。
- 消耗捕捉工具耐久。

关键接口方向：

- `observeInventory()`
- `observeItemsByCategory(category)`
- `consumeItem(itemId, amount)`
- `decreaseDurability(inventoryItemId)`
- `addItems(rewards)`

### 3. 存档仓库

`SaveRepository`

职责：

- 判断是否已有存档。
- 初始化存档。
- 记录首次进入、权限提示等状态。

关键接口方向：

- `hasSave()`
- `initializeSave()`
- `observeSaveState()`

### 4. 发现仓库

`DiscoveryRepository`

职责：

- 判断发现入口是否可开放。
- 创建发现事件。
- 执行捕捉。
- 保存捕捉结果。

关键接口方向：

- `observeActiveDiscovery()`
- `tryOpenDiscovery(now)`
- `attemptCapture(eventId, toolId)`
- `dismissDiscovery(eventId)`

### 5. 闯江湖仓库

`JourneyRepository`

职责：

- 观察当前宠物闯江湖状态。
- 开始闯江湖。
- 根据时间判断是否可归来。
- 结算结果。

关键接口方向：

- `observeJourneyForPet(petId)`
- `startJourney(petId, now)`
- `completeJourney(journeyId, now)`
- `getPendingReturnJourneys(now)`

### 6. 悬浮窗偏好仓库

`FloatingPreferenceRepository`

职责：

- 保存悬浮窗坐标。
- 保存悬浮窗开关状态。
- 保存权限引导是否展示过。

关键接口方向：

- `observeFloatingState()`
- `saveFloatingPosition(x, y)`
- `setFloatingEnabled(enabled)`
- `markPermissionGuideShown()`

---

## 七、用例层设计

用例放在 `domain.usecase`。每个用例只做一件业务动作，方便测试。

### 首页与存档

- `ObserveHomeStateUseCase`
- `StartNewGameUseCase`
- `ContinueGameUseCase`

### 宠物养成

- `ObserveDisplayPetUseCase`
- `FeedPetUseCase`
- `InteractWithPetUseCase`
- `GainExperienceUseCase`
- `TryGrowPetUseCase`
- `ApplyMutationUseCase`
- `SetDisplayPetUseCase`
- `ReleasePetUseCase`

### 背包

- `ObserveInventoryUseCase`
- `UseFoodItemUseCase`
- `UseManualItemUseCase`
- `UseCaptureToolUseCase`
- `AddRewardItemsUseCase`

### 发现与捕捉

- `ObserveDiscoveryEntranceUseCase`
- `TryOpenDiscoveryUseCase`
- `AttemptCaptureUseCase`
- `ResolveCaptureRewardUseCase`

### 闯江湖

- `ObserveJourneyStateUseCase`
- `StartJourneyUseCase`
- `CompleteJourneyUseCase`
- `ResolveJourneyResultUseCase`

### 悬浮窗

- `ObserveFloatingPetStateUseCase`
- `UpdateFloatingPositionUseCase`
- `SetFloatingEnabledUseCase`

---

## 八、规则层设计

规则层放在 `domain.rules`，由用例调用。

### 1. 成长规则

`GrowthRule`

职责：

- 根据经验计算等级。
- 判断是否达到成长阶段阈值。
- 判断是否触发变异。
- 计算成长后的武力、法力、友好度变化。

### 2. 变异规则

`MutationRule`

职责：

- 正常成长、轻度变异、稀有变异概率计算。
- 轻度变异属性从水、火、金、土、风中选择。
- 稀有变异属性从黑暗、光明、雷电、黑金、涅槃中选择。
- 输出 `MutationResult`。

推荐默认概率：

- 正常成长：88%。
- 轻度变异：10%。
- 稀有变异：2%。

### 3. 捕捉规则

`CaptureRule`

职责：

- 根据捕捉工具、目标捕捉难度、宠物友好度、发现事件类型计算结果。
- 基础捕捉工具永久可用。
- 普通捕捉工具耐久 10。
- 高级捕捉工具耐久 5。
- 稀有捕捉工具耐久 3。

### 4. 发现入口规则

`DiscoveryEntranceRule`

职责：

- 判断每日次数。
- 判断最小间隔。
- 判断当前宠物饥饿值是否过低。
- 根据友好度、隐藏属性和宠物阶段调整开放权重。
- 控制入口过期。

### 5. 闯江湖规则

`JourneyRule`

职责：

- 根据宠物阶段决定外出时长。
- 计算随机事件结果。
- 输出奖励。

默认事件权重：

- 10%：一无所获。
- 50%：外出进食。
- 25%：带回 1-3 个食物。
- 10%：带回 1-2 个道具。
- 5%：遇到随机宠物。

---

## 九、本地数据层设计

### 1. Room 数据库

建议数据库名：

- `petelf.db`

建议实体：

- `PetSpeciesEntity`
- `OwnedPetEntity`
- `ItemDefinitionEntity`
- `InventoryItemEntity`
- `JourneyEntity`
- `DiscoveryEventEntity`
- `GameSaveEntity`

建议 DAO：

- `PetSpeciesDao`
- `OwnedPetDao`
- `ItemDefinitionDao`
- `InventoryDao`
- `JourneyDao`
- `DiscoveryDao`
- `GameSaveDao`

### 2. 种子数据

种子数据放在：

```text
app/src/main/assets/seed/
├── pet_species.json
├── items_food.json
├── items_tools.json
└── items_manuals.json
```

初始化策略：

- 首次启动时检查数据库版本和种子版本。
- 若无母本数据，则导入宠物母本和物品母本。
- 首次开始游戏时创建玩家存档、默认宠物和基础背包。

### 3. DataStore

建议保存：

- 当前展示宠物 ID。
- 悬浮窗开关状态。
- 悬浮窗坐标。
- 权限引导是否展示过。
- 最近一次发现入口展示时间。
- 本地设置项。

### 4. 映射规则

需要保持三类模型分离：

- Entity：数据库结构。
- Domain Model：业务结构。
- Ui Model：界面展示结构。

禁止：

- Fragment 或 Activity 直接使用 Entity。
- ViewModel 直接调用 DAO。
- 悬浮窗 Service 直接调用 DAO。

---

## 十、界面层结构

界面层放在 `presentation`，采用 Activity + Fragment + ViewModel。

### 1. Activity

建议：

- `MainActivity`

职责：

- 承载首页和游戏主页。
- 处理导航。
- 发起悬浮窗权限跳转。
- 不写业务规则。

### 2. 首页

包：

- `presentation.home`

类：

- `HomeFragment`
- `HomeViewModel`
- `HomeUiState`

状态：

- 是否已有存档。
- 当前展示宠物摘要。
- 主按钮文案。
- 错误提示。

### 3. 游戏主页

包：

- `presentation.game`

类：

- `GameFragment`
- `GameViewModel`
- `GameTab`

职责：

- 承载底部三个分页。
- 显示悬浮窗状态。
- 汇总当前展示宠物状态短句。

### 4. 宠物界面

包：

- `presentation.pet`

类：

- `PetFragment`
- `PetViewModel`
- `PetUiState`
- `PetStatUiModel`

状态：

- 当前宠物展示信息。
- 可见数值。
- 喂食按钮状态。
- 互动按钮状态。
- 闯江湖按钮状态。
- 发现入口状态。

### 5. 背包系统

包：

- `presentation.inventory`

类：

- `InventoryFragment`
- `InventoryViewModel`
- `InventoryUiState`
- `InventoryItemUiModel`

状态：

- 当前分类。
- 物品格列表。
- 当前选中物品。
- 使用按钮状态。

### 6. 伙伴列表

包：

- `presentation.petlist`

类：

- `PetListFragment`
- `PetListViewModel`
- `PetListUiState`
- `OwnedPetUiModel`

状态：

- 宠物数量。
- 宠物列表。
- 当前展示宠物 ID。
- 放生确认状态。

### 7. 发现事件

包：

- `presentation.discovery`

类：

- `DiscoveryFragment`
- `DiscoveryViewModel`
- `DiscoveryUiState`
- `CaptureToolUiModel`

状态：

- 当前发现事件。
- 可用捕捉工具。
- 捕捉中状态。
- 捕捉结果。

### 8. 闯江湖

包：

- `presentation.journey`

类：

- `JourneyDialogFragment` 或 `JourneyFragment`
- `JourneyViewModel`
- `JourneyUiState`

状态：

- 可出发。
- 外出中。
- 可结算。
- 归来结果。

---

## 十一、悬浮窗层结构

悬浮窗层放在 `floating`，和主界面共享领域用例。

### 1. 服务

`FloatingPetService`

职责：

- 管理前台服务生命周期。
- 创建和移除 WindowManager 悬浮视图。
- 观察当前展示宠物状态。
- 处理拖动、点击、菜单展开。

注意：

- 服务不直接访问 DAO。
- 服务通过 `ObserveFloatingPetStateUseCase` 获取状态。
- 服务通过 `FeedPetUseCase`、`InteractWithPetUseCase`、`StartJourneyUseCase` 执行动作。

### 2. 控制器

`FloatingPetController`

职责：

- 封装 WindowManager add/update/remove。
- 保存悬浮窗坐标。
- 处理边界吸附和安全区域。
- 控制快捷菜单展开收起。

### 3. 悬浮状态模型

`FloatingPetUiState`

字段建议：

- `petId`
- `displayName`
- `stage`
- `level`
- `mood`
- `bubbleText`
- `isHungry`
- `isOnJourney`
- `journeyRemainingText`
- `assetKey`
- `position`

不包含：

- 隐藏属性。
- 变异概率。
- 内部发现权重。

---

## 十二、关键数据流

### 1. 首次开始游戏

```mermaid
sequenceDiagram
    participant UI as HomeFragment
    participant VM as HomeViewModel
    participant UC as StartNewGameUseCase
    participant Save as SaveRepository
    participant Pet as PetRepository
    participant Inv as InventoryRepository
    participant DB as Room

    UI->>VM: 点击开始
    VM->>UC: start()
    UC->>Save: initializeSave()
    Save->>DB: 创建存档
    UC->>Pet: createDefaultPetIfNeeded()
    Pet->>DB: 插入默认宠物
    UC->>Inv: addInitialItems()
    Inv->>DB: 插入基础捕捉工具和初始物品
    VM->>UI: 导航到游戏主页
```

### 2. 首页继续游戏

```mermaid
flowchart LR
    A["HomeViewModel"] --> B["ObserveHomeStateUseCase"]
    B --> C["SaveRepository.hasSave"]
    B --> D["PetRepository.observeDisplayPet"]
    C --> E["HomeUiState"]
    D --> E
    E --> F["首页显示开始或继续游戏"]
```

### 3. 喂食

```mermaid
sequenceDiagram
    participant UI as PetFragment/FloatingMenu
    participant VM as ViewModel或Service
    participant UC as FeedPetUseCase
    participant Inv as InventoryRepository
    participant Pet as PetRepository
    participant DB as Room

    UI->>VM: 选择食物并点击喂食
    VM->>UC: feed(petId, itemId)
    UC->>Inv: consumeItem(itemId)
    Inv->>DB: 扣减物品数量
    UC->>Pet: update hunger/friendliness
    Pet->>DB: 更新宠物
    DB-->>VM: Flow 推送新状态
    VM-->>UI: 刷新饥饿值和反馈动画
```

### 4. 闯江湖

```mermaid
sequenceDiagram
    participant UI as PetFragment/FloatingMenu
    participant VM as PetViewModel或FloatingPetService
    participant UC as StartJourneyUseCase
    participant Rule as JourneyRule
    participant Repo as JourneyRepository
    participant DB as Room

    UI->>VM: 点击闯江湖
    VM->>UC: startJourney(petId)
    UC->>Repo: 查询是否已有外出中记录
    UC->>Rule: 计算外出时长
    UC->>Repo: 创建 Journey
    Repo->>DB: 保存 startedAt/expectedReturnAt
    DB-->>VM: Flow 推送外出中状态
    VM-->>UI: 按钮置灰并显示剩余时间
```

归来结算：

```mermaid
sequenceDiagram
    participant VM as JourneyViewModel
    participant UC as CompleteJourneyUseCase
    participant Rule as JourneyRule
    participant Pet as PetRepository
    participant Inv as InventoryRepository
    participant Journey as JourneyRepository

    VM->>UC: completeJourney(journeyId)
    UC->>Rule: rollResult()
    alt 外出进食
        UC->>Pet: 恢复饥饿值
    else 带回物品
        UC->>Inv: 增加食物或道具
    else 遇到新宠物
        UC->>Pet: 生成待确认宠物
    end
    UC->>Journey: 标记已完成
    VM-->>VM: 更新归来结果状态
```

### 5. 发现入口与捕捉

```mermaid
flowchart TD
    A["PetViewModel 定时或刷新时请求"] --> B["ObserveDiscoveryEntranceUseCase"]
    B --> C["DiscoveryEntranceRule"]
    C --> D{"是否满足策略"}
    D -- 否 --> E["PetUiState: 无入口"]
    D -- 是 --> F["DiscoveryRepository 创建入口"]
    F --> G["PetUiState: 显示附近有动静"]
    G --> H["用户进入发现事件页"]
    H --> I["选择捕捉工具"]
    I --> J["AttemptCaptureUseCase"]
    J --> K["CaptureRule 计算结果"]
    K --> L["保存宠物/物品/补偿结果"]
```

### 6. 悬浮窗状态同步

```mermaid
flowchart LR
    A["Room: OwnedPetEntity"] --> B["PetRepository.observeDisplayPet"]
    B --> C["ObserveFloatingPetStateUseCase"]
    C --> D["FloatingPetService"]
    D --> E["FloatingPetView"]
    F["PetFragment"] --> G["FeedPetUseCase/InteractWithPetUseCase"]
    G --> A
    A --> H["PetViewModel"]
```

说明：

- 主界面和悬浮窗都通过同一套用例修改宠物。
- 数据变化进入 Room 后，通过 Flow 同步到页面和悬浮窗。
- 避免主界面和悬浮窗各自维护一份状态导致不一致。

---

## 十三、界面状态模型

### 1. HomeUiState

字段建议：

- `hasSave`
- `primaryButtonText`
- `displayPetName`
- `displayPetLevelText`
- `displayPetStatusText`
- `isLoading`
- `message`

### 2. PetUiState

字段建议：

- `petId`
- `name`
- `stageText`
- `levelText`
- `assetKey`
- `hunger`
- `force`
- `magic`
- `experience`
- `friendliness`
- `statusText`
- `canFeed`
- `canInteract`
- `canStartJourney`
- `journeyRemainingText`
- `discoveryEntrance`
- `message`

不允许加入：

- `hiddenAttributeText`
- `mutationRateText`
- `captureWeightText`

### 3. InventoryUiState

字段建议：

- `selectedCategory`
- `items`
- `selectedItem`
- `canUseSelectedItem`
- `emptyText`
- `message`

### 4. PetListUiState

字段建议：

- `countText`
- `pets`
- `selectedPetId`
- `displayPetId`
- `canReleaseSelectedPet`
- `confirmReleaseDialog`
- `message`

### 5. FloatingPetUiState

字段建议：

- `isVisible`
- `petId`
- `assetKey`
- `bubbleText`
- `menuExpanded`
- `canFeed`
- `canInteract`
- `canStartJourney`
- `positionX`
- `positionY`

---

## 十四、错误与结果处理

建议定义统一结果：

- `AppResult.Success<T>`
- `AppResult.Failure`

建议错误类型：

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

界面层负责把错误映射为短文案：

- `宠物正在外出`
- `这个物品现在不能使用`
- `伙伴数量已满`
- `请先切换展示宠物`
- `需要开启悬浮窗权限`

---

## 十五、测试重点

优先给领域规则和用例写单元测试。

### 规则测试

- 成长阶段计算。
- 变异概率区间。
- 轻度变异属性只来自水、火、金、土、风。
- 稀有变异属性只来自黑暗、光明、雷电、黑金、涅槃。
- 捕捉工具耐久：永久、10、5、3。
- 闯江湖事件权重。
- 发现入口最小间隔和每日次数。

### 用例测试

- 首次开始创建默认宠物。
- 已有存档时不重复创建默认宠物。
- 喂食会扣背包并更新饥饿值。
- 放生当前展示宠物会失败。
- 宠物达到 10 只时捕捉成功需要进入替换/放生流程。
- 外出中不能再次闯江湖。

### 界面测试

- 无存档显示 `开始`。
- 有存档显示 `继续游戏`。
- 宠物界面不展示隐藏属性。
- 背包分类正确。
- 悬浮窗权限拒绝时主应用仍可游玩。

---

## 十六、实施建议

建议开发顺序：

1. 建立领域模型、规则和仓库接口。
2. 写成长、变异、捕捉、闯江湖规则测试。
3. 接入 Room 和种子数据。
4. 实现存档初始化和默认宠物。
5. 实现首页和游戏主页骨架。
6. 实现宠物界面和背包。
7. 实现伙伴列表和放生规则。
8. 实现闯江湖事件。
9. 实现发现入口和捕捉。
10. 实现悬浮窗服务和快捷菜单。
11. 做端到端手动验收。

当前阶段先不要实现战斗、技能、属性展示和联网能力。

