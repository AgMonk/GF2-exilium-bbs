# API 接口使用情况

> 本文档统计本项目（`GF2-exilium-bbs`，安卓 App）对网络请求模块 `api-gf2bbs-exilium` 所提供接口的调用情况。
>
> - **接口来源**：`E:\source_code\kotlin\retrofit-api\api-gf2bbs-exilium`
> - **App 引入方式**：`app/build.gradle` 中 `implementation "kot.gin.retrofit:api-gf2bbs-exilium:0.0.1"`
> - **入口封装**：`kot.gin.retrofit.repository.GF2BbsApiRepository`，由本项目的 `app/.../network/Repo.kt` 通过 `Repo.get()` / `Repo.anon1()` 获取实例
> - **官方 HOST**：`https://gf2-bbs-api.exiliumgf.com`
> - **统计日期**：2026-06-18

## 汇总

| 接口 | 文件 | 方法总数 | 已使用 | 未使用 |
| --- | --- | ---: | ---: | ---: |
| [LoginApi](#loginapi登录) | `api/LoginApi.kt` | 3 | 3 | 0 |
| [IndexApi](#indexapi首页信息) | `api/IndexApi.kt` | 2 | 2 | 0 |
| [TaskApi](#taskapi任务) | `api/TaskApi.kt` | 5 | 5 | 0 |
| [MessageApi](#messageapi提醒消息) | `api/MessageApi.kt` | 4 | 4 | 0 |
| [SearchApi](#searchapi搜索) | `api/SearchApi.kt` | 4 | 3 | 1 |
| [StrategyApi](#strategyapi攻略) | `api/StrategyApi.kt` | 2 | 2 | 0 |
| [ThemeApi](#themeapi话题) | `api/ThemeApi.kt` | 4 | 4 | 0 |
| [CommentApi](#commentapi回复) | `api/CommentApi.kt` | 8 | 7 | 1 |
| [TopicApi](#topicapi主题) | `api/TopicApi.kt` | 14 | 14 | 0 |
| [UserApi](#userapi用户) | `api/UserApi.kt` | 8 | 8 | 0 |
| [GameDataApi](#gamedataapi游戏数据) | `api/GameDataApi.kt` | 4 | 4 | 0 |
| [PublishApi](#publishapi发布相关) | `api/PublishApi.kt` | 11 | 11 | 0 |
| [ConfigApi](#configapi个人配置) | `api/ConfigApi.kt` | 5 | 5 | 0 |
| [ExchangeableItemApi](#exchangeableitemapi可兑换道具) | `api/ExchangeableItemApi.kt` | 2 | 2 | 0 |
| **合计** | | **76** | **74** | **2** |

### 未使用接口清单

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `SearchApi` | `hotWord` | 获取搜索热词。`SearchViewModel` 仅按用户输入关键词搜索，未展示热词 |
| `CommentApi` | `detail` | 查询单个回复详情。App 使用 `CommentApi.floorInfo` 替代，本方法被注释标注为与 `floorInfo` 重复 |

> 调用位置以 `app/src/main/java/...` 为根，下文路径均省略该前缀。

---

## LoginApi（登录）

文件：`api/LoginApi.kt` ｜ 字段：`repo.loginApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `loginPwd` | `POST /login/account` | 账号密码登录 | `viewModel/AccountViewModel.kt:95`（刷新 Token）<br>`viewModel/LaunchViewModel.kt:238`（启动时自动续期） |
| `fetchCode` | `POST /login/send_msg` | 发送短信验证码 | `viewModel/LoginViewModel.kt:46`（验证码登录页发送验证码） |
| `loginCode` | `POST /login/sms` | 验证码登录 | `viewModel/LoginViewModel.kt:75`（验证码登录页登录） |

---

## IndexApi（首页信息）

文件：`api/IndexApi.kt` ｜ 字段：`repo.indexApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `banner` | `GET /community/banner` | 获取 banner 信息 | `viewModel/LaunchViewModel.kt:391` |
| `categoryList` | `GET /community/category_list` | 获取版面分类列表 | `viewModel/CategoryViewModel.kt:52` |

---

## TaskApi（任务）

文件：`api/TaskApi.kt` ｜ 字段：`repo.taskApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `signIn` | `POST /community/task/sign_in` | 签到 | `viewModel/SignInViewModel.kt:124` |
| `getCurrentSignInStatus` | `GET /community/task/get_current_sign_in_status` | 查询当前签到状态 | `viewModel/SignInViewModel.kt:89, 115` |
| `getCurrentTaskList` | `GET /community/task/get_current_task_list` | 查询当前任务列表 | `viewModel/TaskViewModel.kt:67` |
| `getMonthSignInStatus` | `GET /community/task/get_month_sign_in_status` | 查询本月签到状态 | `viewModel/SignInViewModel.kt:54` |
| `scoreLog` | `GET /community/member/score_log` | 查询积分日志（分页） | `paging/source/ScoreLogPagingSource.kt:31` |

---

## MessageApi（提醒消息）

文件：`api/MessageApi.kt` ｜ 字段：`repo.messageApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `unreadNum` | `GET /community/message/unread_num` | 获取未读消息数量 | `viewModel/MessageViewModel.kt:145` |
| `list` | `GET /community/message/list` | 获取提醒消息（分页） | `paging/source/MessageListPagingSource.kt:22` |
| `read` | `POST /community/message/read` | 设置单条消息已读 | `viewModel/MessageViewModel.kt:85` |
| `readAll` | `POST /community/message/read_all` | 全部已读 | `viewModel/MessageViewModel.kt:116` |

---

## SearchApi（搜索）

文件：`api/SearchApi.kt` ｜ 字段：`repo.searchApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `hotWord` | `GET /community/search/hot_word` | 获取搜索热词 | ❌ 未使用 |
| `searchTopic` | `POST /community/search/info` | 搜索主题（分页） | `paging/source/SearchTopicPagingSource.kt:50` |
| `searchUser` | `POST /community/search/info` | 搜索用户（分页） | `paging/source/SearchUserPagingSource.kt:41` |
| `searchTheme` | `POST /community/search/info` | 搜索话题（分页） | `paging/source/SearchThemePagingSource.kt:41` |

> 三个 `search*` 方法对应同一个后端路径，通过请求体 `SearchParam` 类型区分。

---

## StrategyApi（攻略）

文件：`api/StrategyApi.kt` ｜ 字段：`repo.strategyApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `strategyCollection` | `GET /community/strategy_collection` | 查询攻略分组列表 | `viewModel/StrategyCollectionViewModel.kt:34` |
| `strategy` | `GET /community/strategy` | 查询攻略主题列表 | `viewModel/LaunchViewModel.kt:439` |

---

## ThemeApi（话题）

文件：`api/ThemeApi.kt` ｜ 字段：`repo.themeApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `hotTheme` | `POST /community/hot_theme` | 获取热门话题 | `viewModel/LaunchViewModel.kt:415` |
| `themeList` | `POST /community/theme_list` | 话题列表（分页） | `paging/source/ThemeCenterPagingSource.kt:27` |
| `themeDetail` | `POST /community/theme_detail` | 话题详情 | `viewModel/ThemeViewModel.kt:48` |
| `themeSearch` | `POST /community/search_theme` | 搜索话题（用于发布时选择话题） | `viewModel/PublishViewModel.kt:275` |

---

## CommentApi（回复）

文件：`api/CommentApi.kt` ｜ 字段：`repo.commentApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `list` | `POST /community/comment/list` | 查询回复列表（主题详情页分页） | `paging/source/TopicPagingSource.kt:42` |
| `floorInfo` | `POST /community/comment/floor_info` | 查询单个楼层 | `paging/source/CommentPagingSource.kt:23` |
| `detail` | `POST /community/comment/detail` | 查询单个楼层（与 `floorInfo` 重复） | ❌ 未使用 |
| `userComments` | `POST /community/comment/user_own_list` | 用户发布的回复（分页） | `paging/source/UserCommentPagingSource.kt:31` |
| `like` | `POST /community/comment/like` | 点赞回复 | `utils/CommentOps.kt:15` |
| `bad` | `POST /community/comment/bad` | 点踩回复 | `utils/CommentOps.kt:16` |
| `complaint` | `POST /community/comment/complaint` | 举报回复 | `utils/CommentOps.kt:18` |
| `remove` | `GET /community/comment/remove` | 删除回复 | `utils/CommentOps.kt:17` |

---

## TopicApi（主题）

文件：`api/TopicApi.kt` ｜ 字段：`repo.topicApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `top` | `GET /community/top` | 获取置顶主题 | `paging/source/CategoryPagingSource.kt:35` |
| `listByFollow` | `GET /community/topic/list` (`query_type=3`) | 关注用户发布的主题 | `paging/source/CategoryPagingSource.kt:42` |
| `listByCategory` | `GET /community/topic/list` (`query_type=1`) | 版面下的主题 | `paging/source/CategoryPagingSource.kt:56` |
| `listUserFavor` | `GET /community/topic/list` (`query_type=2`) | 用户收藏的主题（分页） | `paging/source/UserFavorPagingSource.kt:31` |
| `listByUser` | `GET /community/topic/list` (`query_type=4`) | 用户发布的主题 | `paging/source/UserTopicPagingSource.kt:30`<br>`viewModel/PublishViewModel.kt:254` |
| `listByTheme` | `GET /community/topic/list` (`query_type=5`) | 话题下的主题 | `paging/source/ThemeTopicPagingSource.kt:28` |
| `detail` | `GET /community/topic/{id}` | 查询主题详情 | `paging/source/TopicPagingSource.kt:33`<br>`viewModel/PublishViewModel.kt:173`<br>`viewModel/CommentViewModel.kt:28` |
| `share` | `GET /community/topic/share/{id}` | 分享主题（用于日常任务） | `viewModel/TopicViewModel.kt:48` |
| `like` | `GET /community/topic/like/{id}` | 点赞主题 | `utils/TopicOps.kt:15` |
| `bad` | `GET /community/topic/bad/{id}` | 点踩主题 | `utils/TopicOps.kt:16` |
| `favor` | `GET /community/topic/favor/{id}` | 收藏主题 | `utils/TopicOps.kt:21` |
| `complaint` | `POST /community/topic/complaint` | 举报主题 | `utils/TopicOps.kt:18` |
| `remove` | `GET /community/topic/remove/{id}` | 删除主题 | `utils/TopicOps.kt:17` |
| `voteSubmit` | `POST /community/topic/vote_submit` | 提交投票 | `utils/TopicOps.kt:22` |

> 5 个 `list*` 方法复用同一个后端路径 `/community/topic/list`，通过 `@SQuery("query_type")` 区分。

---

## UserApi（用户）

文件：`api/UserApi.kt` ｜ 字段：`repo.userApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `detail` | `POST /community/member/info` | 用户详情（用户中心） | `viewModel/AccountViewModel.kt:27, 67`<br>`viewModel/ProfileViewModel.kt:87`<br>`viewModel/UserCenterViewModel.kt:73` |
| `follow` | `GET /community/member/follow/{id}` | 关注用户 | `routes/UserCenter.kt:436`<br>`routes/home/Community.kt:305` |
| `follows` | `GET /community/member/follows` | 关注列表（分页） | `paging/source/UserFollowPagingSource.kt:36` |
| `fans` | `GET /community/member/fans` | 粉丝列表（分页） | `paging/source/UserFansPagingSource.kt:36` |
| `recommend` | `GET /community/user_recommend` | 可能感兴趣的人 | `datasource/UserRecommendDataSource.kt:16` |
| `block` | `POST /community/member/block` | 屏蔽用户 | `routes/UserCenter.kt:281` |
| `complaint` | `POST /community/member/complaint` | 举报用户 | `routes/UserCenter.kt:231` |
| `black` | `POST /community/member/black` | 拉黑/解黑用户 | `routes/UserCenter.kt:303` |

---

## GameDataApi（游戏数据）

文件：`api/GameDataApi.kt` ｜ 字段：`repo.gameDataApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `gameInfo` | `POST /community/game/info` | 查询游戏数据 | `viewModel/GameDataViewModel.kt:55`<br>`paging/source/GameDataPrivacyPagingSource.kt:38` |
| `setDisplay` | `POST /community/game/set_display` | 修改游戏数据公开状态 | `viewModel/PrivacyViewModel.kt:82` |
| `heroList` | `POST /community/game/hero_list` | 查询角色列表 | `viewModel/GameDataViewModel.kt:77` |
| `setHeroSeq` | `POST /community/game/set_hero_seq` | 设置公开角色及顺序 | `viewModel/GameDataViewModel.kt:101` |

---

## PublishApi（发布相关）

文件：`api/PublishApi.kt` ｜ 字段：`repo.publishApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `draftList` | `POST /community/draft/list` | 获取草稿列表 | `viewModel/PublishViewModel.kt:472` |
| `draftDetail` | `POST /community/draft/detail` | 获取草稿详情 | `viewModel/PublishViewModel.kt:490` |
| `draftSave` | `POST /community/draft/edit` | 新增或修改草稿 | `viewModel/PublishViewModel.kt:522` |
| `draftRemove` | `POST /community/draft/remove` | 删除草稿 | `viewModel/PublishViewModel.kt:559` |
| `topicPublish` | `POST /community/topic/publish` | 发布主题 | `viewModel/PublishViewModel.kt:150` |
| `topicUpdate` | `POST /community/topic/update` | 修改主题 | `viewModel/PublishViewModel.kt:203` |
| `commentReply` | `POST /community/comment/reply` | 发表回复 | `viewModel/PublishViewModel.kt:233` |
| `emojiList` | `GET /community/emoji` | 获取表情列表 | `viewModel/EmojiViewModel.kt:67` |
| `publishCategory` | `GET /community/publish_category` | 查询可发布版面 | `viewModel/CategoryViewModel.kt:59` |
| `uploadSignature` | `POST /community/signature` | 获取图片上传签名 | `viewModel/PublishViewModel.kt:293` |
| `upload` | `POST`（动态 `@Url`） | 上传图片 | `viewModel/PublishViewModel.kt:317` |

---

## ConfigApi（个人配置）

文件：`api/ConfigApi.kt` ｜ 字段：`repo.configApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `privacy` | `POST /community/member/privacy` | 查询隐私设置 | `paging/source/UserPrivacyPagingSource.kt:38` |
| `setPrivacy` | `POST /community/member/set_privacy` | 修改隐私设置 | `viewModel/PrivacyViewModel.kt:63` |
| `modify` | `POST /community/member/modify` | 修改个人资料 | `viewModel/ProfileViewModel.kt:171` |
| `avatarList` | `GET /community/avatar_list` | 备选头像列表 | `viewModel/ProfileViewModel.kt:114` |
| `avatarFrameList` | `GET /community/avatar_frame_list` | 备选头像框列表 | `viewModel/ProfileViewModel.kt:130` |

---

## ExchangeableItemApi（可兑换道具）

文件：`api/ExchangeableItemApi.kt` ｜ 字段：`repo.itemApi`

| 方法 | HTTP | 说明 | 调用位置 |
| --- | --- | --- | --- |
| `exchangeList` | `GET /community/item/exchange_list` | 可兑换道具列表 | `viewModel/ExchangeViewModel.kt:50` |
| `exchange` | `POST /community/item/exchange` | 兑换道具 | `viewModel/ExchangeViewModel.kt:77` |

---

## 附：调用架构说明

```
api-gf2bbs-exilium (模块)                GF2-exilium-bbs (App)
┌──────────────────────────────┐    ┌─────────────────────────────────────┐
│ GF2BbsApiRepository          │◄───│ network/Repo.kt                     │
│  ├ loginApi  ├ itemApi ...   │    │  Repo.get(account?)  // 带 Token    │
│  └ create(Api::class)        │    │  Repo.anon1()        // 匿名        │
└──────────────────────────────┘    └─────────────────────────────────────┘
                                                │
                          ┌─────────────────────┼──────────────────────┐
                          ▼                     ▼                      ▼
                   viewModel/*.kt       paging/source/*.kt        routes/*.kt
                   utils/TopicOps        utils/CommentOps         datasource/*.kt
```

- **带 Token 访问**：`Repo.get()` 从本地数据库读取启用账号的 Token，校验有效性后构造 `GF2BbsApiRepository(token=...)`；无账号或 Token 失效时回退为匿名仓库。
- **统一异步**：调用方统一使用扩展 `awaitSuspend()`（封装自模块的 `await()` / `handleResponse`），返回数据体或 `null`，失败抛 `GF2Exception`。
- **列表/分页**：分页接口集中在 `paging/source/*PagingSource.kt`，由各 ViewModel 通过 `androidx.paging.Pager` 暴露 `Flow<PagingData>`。
