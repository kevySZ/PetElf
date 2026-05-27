# PetElf 实现进度与验证记录

**日期**：2026-05-27  
**范围**：框架搭建、核心领域规则、Room/DataStore 数据层、主界面骨架、核心页面骨架、悬浮窗服务占位。

---

## 已完成

- Gradle 依赖配置：
  - KSP。
  - Room。
  - DataStore Preferences。
  - Lifecycle ViewModel/Runtime。
  - Coroutines Android/Test。
  - Fragment/Activity KTX。
  - ConstraintLayout。
- 领域层：
  - 宠物属性、阶段、变异类型、捕捉工具等级。
  - 宠物母本、拥有宠物、背包物品、闯江湖、发现事件模型。
  - 仓库接口。
  - 开局、观察首页、观察宠物、观察背包、观察伙伴、喂食、互动、切换展示、放生用例。
- 核心规则：
  - 成长阶段规则。
  - 变异概率规则。
  - 发现入口规则。
  - 闯江湖事件区间规则。
  - 捕捉工具耐久定义。
- 数据层：
  - Room 实体。
  - DAO。
  - `PetElfDatabase`。
  - Entity/Domain 映射。
  - 初始种子数据。
  - Room 仓库实现。
  - DataStore 悬浮窗偏好仓库。
  - `AppContainer` 和 `PetElfApplication`。
- UI 骨架：
  - `MainActivity`。
  - 首页：开始/继续游戏。
  - 游戏主页：宠物、背包、伙伴三个分页。
  - 宠物页：展示状态、喂食、互动。
  - 背包页：展示初始物品。
  - 伙伴页：展示拥有宠物。
  - 悬浮窗服务类占位。
- 资源：
  - 中文字符串。
  - PetElf 视觉色彩。
  - NoActionBar 主题。
  - Manifest 启动 Activity、Application、悬浮窗权限、悬浮窗服务声明。

---

## 已验证

### 单元测试

命令：

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

结果：

- 通过。

覆盖：

- 属性分组。
- 成长阶段。
- 变异概率区间。
- 捕捉工具耐久。
- 发现入口饥饿值和间隔规则。
- 闯江湖事件区间。
- 首次开局用例。

### Debug 构建

命令：

```powershell
.\gradlew.bat :app:assembleDebug
```

结果：

- 通过。

说明：

- 本次验证使用本地 Gradle/Android 环境。
- 构建期间出现 `android.disallowKotlinSourceSets=false` 实验性配置警告，这是 AGP 9 内置 Kotlin 与 KSP 配合时按 Gradle 提示加入的兼容配置。
- `stripDebugDebugSymbols` 对 `libdatastore_shared_counter.so` 提示无法 strip，但 APK 构建成功，当前不影响调试包。

---

## 尚未完成

- 真正的桌面悬浮窗 WindowManager 展示、拖动、快捷菜单。
- 闯江湖完整开始/倒计时/归来结算 UI。
- 发现入口与捕捉 UI。
- 捕捉成功后的 10 只上限替换/放生流程。
- Room instrumentation 测试。
- Espresso 页面冒烟测试。
- 原创宠物美术资源。
- 背包分类分页与格子化视觉。
- 放生确认弹窗。
- 关于、玩法介绍页面。

---

## 下一步建议

1. 完成悬浮窗 `WindowManager` 展示与权限引导。
2. 完成闯江湖 UseCase 和 UI。
3. 完成发现入口、捕捉工具选择、捕捉结果。
4. 把当前程序化 UI 逐步替换为 XML/ViewBinding 或稳定自定义 View。
5. 增加 Room instrumentation 测试和基本页面冒烟测试。
