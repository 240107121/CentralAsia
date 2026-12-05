# 中亚易行 · CENTRAL ASIA

> 让中亚出行与商务服务更简单

中亚易行是一个连接中国用户与中亚本地优质服务资源的 Android 应用。第一阶段重点服务哈萨克斯坦的阿拉木图和阿斯塔纳，提供四大业务：

| 业务 | 内容 |
|---|---|
| 专业翻译 | 商务陪同、会议、谈判、展会、生活及出行翻译（中文 / 俄语 / 哈萨克语） |
| 品牌车队 | 机场接送、商务接待、专车、包车、市内用车、跨城咨询 |
| 精选房产 | 高品质公寓、房屋租赁、商业地产、房产咨询、实地看房 |
| 本地服务 | 本地生活、商务考察、资源对接、出行咨询 |

> ⚠️ 第一阶段使用**演示数据**：翻译员、车辆、房源均标注“示例”，价格仅供参考，没有编造真实评价。

## 小组成员

| 姓名 | 负责内容 |
|---|---|
| 240107121 | 全部功能：架构、界面、导航、网络请求、本地存储、WorkManager 后台任务 |

## 主要功能

- **首页**：品牌标识、城市切换、搜索、四大业务入口、实时天气与汇率、各业务推荐、热门城市、本地服务、客服入口
- **服务**：四大业务卡片，每个业务进入独立列表
- **列表**：关键词搜索、城市筛选、类型筛选、排序（排序方式会被记住）
- **详情**：大图、服务信息、价格、收藏、预约 / 咨询入口
- **预约与咨询**：服务类型、城市、日期、时间、地点、需求、联系方式，带表单校验，提交后生成记录
- **我的预约 / 我的咨询**：查看、修改、取消、删除记录
- **收藏**：在任何列表或详情页一键收藏，按业务分类查看
- **登录**：纯白页面，昵称登录，同意用户协议和隐私政策
- **后台任务**（我的 → 后台任务）：WorkManager 每 6 小时同步天气与汇率（离线时首页显示缓存），每天 9:00 检查今明两天的预约并发送通知，可手动“立即同步 / 立即检查”
- **中亚五国概览**：从世界银行 API 获取国家信息和人口，用 Coil 加载国旗

## 技术栈

- Kotlin + Jetpack Compose + Material 3
- MVVM（ViewModel + StateFlow）
- Navigation Compose（底部 4 个 Tab + 二级页面，路由传参）
- Retrofit + Gson + OkHttp + Kotlin Coroutines（要求 8）
- Coil（网络图片）
- Room（收藏、预约记录的增删改查）+ DataStore（城市、排序、登录昵称、提醒开关、离线缓存）（要求 9）
- WorkManager（CoroutineWorker、周期任务、网络约束、重试退避、通知）（要求 10）

## 项目结构

```
app/src/main/java/com/centralasia/app/
├── CentralAsiaApp.kt          Application，创建 AppContainer，配置 Coil
├── AppContainer.kt            手动依赖注入：数据库、DataStore、Retrofit、Repository
├── MainActivity.kt
├── data/
│   ├── model/                 领域模型：ServiceItem、City、ServiceCategory、TravelInfo、Country…
│   ├── mock/MockData.kt       第一阶段演示数据
│   ├── local/                 Room：Entity、DAO、AppDatabase
│   ├── prefs/                 DataStore：UserPreferencesRepository、BackgroundSyncStore（后台同步结果）
│   ├── remote/                Retrofit 接口、DTO、NetworkModule
│   └── repository/            ServiceRepository、BookingRepository、TravelInfoRepository
├── work/                      WorkManager：两个 Worker、BackgroundWorkScheduler、Notifications
└── ui/
    ├── theme/                 设计规范：颜色、字体、间距、圆角、图片比例
    ├── components/            可复用组件：按钮、卡片、输入框、状态视图、Logo…
    ├── navigation/Routes.kt   所有路由与参数
    ├── common/                UiState、格式化工具
    ├── screens/               每个页面 = Screen + ViewModel
    ├── AppViewModelProvider.kt
    └── CentralAsiaRoot.kt     底部导航 + NavHost
```

## 要求 8：REST API（Retrofit）

| API | 用途 | 页面 |
|---|---|---|
| Open-Meteo `api.open-meteo.com/v1/forecast` | 当前城市实时天气 | 首页“实时出行信息” |
| ExchangeRate-API `open.er-api.com/v6/latest/CNY` | 人民币 → 坚戈汇率 | 首页“实时出行信息” |
| World Bank `api.worldbank.org/v2/country/...` | 中亚五国信息与人口 | 中亚五国概览 |

数据流向：

```
Retrofit 接口 (data/remote/Apis.kt)
   ↓ suspend 函数，在协程中执行
TravelInfoRepository        把 DTO 转成领域模型，两个请求用 async 并行
   ↓
HomeViewModel / CountriesViewModel
   ↓ StateFlow<UiState<T>>   Loading / Success / Error / Empty
Compose 页面               collectAsStateWithLifecycle()，每种状态一个界面，Error 带“重试”按钮
```

**演示加载和错误**：打开飞行模式后进入“中亚五国概览”，会显示错误页；关闭飞行模式后点“重试”即可恢复。在搜索框里输入不存在的国家名，会显示 Empty 状态。

## 要求 9：本地存储（Room + DataStore）

| 存储 | 内容 | CRUD |
|---|---|---|
| Room `favorites` 表 | 收藏的服务 | 新建（收藏）、读取（收藏页）、删除（取消收藏） |
| Room `bookings` 表 | 预约 / 咨询记录 | 新建（提交表单）、读取（我的预约）、更新（修改、取消）、删除 |
| DataStore | 当前城市、列表排序方式、登录昵称 | 关闭 App 再打开后仍然保留 |

DAO 返回 `Flow`，ViewModel 用 `stateIn` 转成 `StateFlow`，数据库一变化，界面就自动刷新。

## 要求 10：WorkManager 后台任务

入口：**我的 → 后台任务**。页面实时显示每个任务的 `WorkInfo` 状态（已排队 / 运行中 / 已完成 / 失败 / 等待重试）和下次运行时间。

| Worker | 类型 | 约束与策略 | 作用 |
|---|---|---|---|
| `TravelInfoSyncWorker` | `PeriodicWorkRequest`，每 6 小时 | 需联网；失败后指数退避重试，最多 3 次 | 下载当前城市天气和人民币→坚戈汇率，存入 DataStore。没网时首页显示这份缓存并标注“离线缓存” |
| `BookingReminderWorker` | `PeriodicWorkRequest`，每天 9:00 | 可在页面上开关（开关状态存 DataStore） | 查询 Room 中今天和明天未取消的预约，逐条发送通知，点击通知打开 App |

- 两个 Worker 都继承 `CoroutineWorker`，`doWork()` 是 `suspend` 函数，直接调用 Repository 的挂起函数（Retrofit / Room / DataStore），没有回调和手动线程
- 所有任务都用 `enqueueUniqueWork` / `enqueueUniquePeriodicWork` 注册，每次启动 App 都不会重复创建
- `BackgroundWorkScheduler` 是唯一调用 WorkManager 的类；`BackgroundTasksViewModel` 用 `getWorkInfosForUniqueWorkFlow` + `combine` 把任务状态、DataStore 结果合并成一个 `StateFlow`
- Android 13+ 运行时申请 `POST_NOTIFICATIONS` 权限

**答辩演示步骤**

1. 我的 → 后台任务 → 点“立即同步”，状态从“正在运行”变为“已完成”，“上次同步”显示时间和缓存内容
2. 打开飞行模式回到首页，天气卡片显示“离线缓存”和同步时间
3. 提交一个服务日期为明天的预约 → 后台任务 → 点“立即检查”，通知栏出现预约提醒
4. 用 `adb shell dumpsys jobscheduler | grep centralasia` 可以看到系统里排队的周期任务

## 要求 11：最终集成

| 要求 | 实现位置 |
|---|---|
| MVVM | 每个页面 = Composable Screen + ViewModel（`StateFlow`），数据只从 Repository 获取 |
| Navigation | `ui/navigation/Routes.kt` + `CentralAsiaRoot.kt`：底部 4 个 Tab + 11 个二级页面，路由传参 |
| API | Open-Meteo、ExchangeRate-API、World Bank（要求 8） |
| Room | 收藏、预约 / 咨询记录的增删改查（要求 9），预约提醒 Worker 也读取它 |
| DataStore | 城市、排序、昵称、提醒开关、离线天气缓存 |
| 高级功能 | WorkManager（要求 10） |

## 截图

截图放在 `docs/screenshots/`。

| 首页 | 服务列表 | 详情 | 预约表单 |
|---|---|---|---|
| ![首页](docs/screenshots/home.png) | ![列表](docs/screenshots/listing.png) | ![详情](docs/screenshots/detail.png) | ![预约](docs/screenshots/booking.png) |

| 我的预约 | 中亚五国 | 我的 | 后台任务 |
|---|---|---|---|
| ![我的预约](docs/screenshots/records.png) | ![中亚五国](docs/screenshots/countries.png) | ![我的](docs/screenshots/profile.png) | ![后台任务](docs/screenshots/background_tasks.png) |

## 设计规范

- 纯白背景，品牌红 `#C8102E` 只作为强调色，文字用黑色和深灰
- 统一的间距（4dp 网格，页面边距 20dp）、圆角（8 / 12 / 16dp）和图片比例（16:9、4:3、2:1）
- 统一使用 Material Outlined 图标，卡片带浅阴影和细边框
- 所有设计 Token 在 `ui/theme/`，修改一处即可全局生效

## 多语言

默认语言为简体中文。`res/values-en`、`values-ru`、`values-kk` 已预留英文、俄文和哈萨克文资源，`locales_config.xml` 已声明。后续把界面文字迁移到 `strings.xml` 即可支持切换。

## 运行

1. 用 Android Studio（Ladybug 或更新版本）打开本文件夹
2. 等待 Gradle 同步完成
3. 选择模拟器或真机（Android 8.0 / API 26 及以上），点击 Run

## 图片来源

- 车辆、房产、服务配图：Unsplash（仅作版式演示）
- 城市照片：Wikimedia Commons
- 国旗：flagcdn.com
