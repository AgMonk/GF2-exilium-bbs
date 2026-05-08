# GF2-exilium-bbs

#### 介绍

少前2官方社区的第三方客户端，使用Jetpack Compose框架开发

#### 技术栈

- Kotlin
- Android：ViewModel，LiveData，navigation3，Room，Paging，Coil，MMKV，jsoup
- Jetpack Compose

#### 功能介绍

- 首页

    - 日常：`开发中`，含道具兑换，积分历史查询

    - 社区：

        - 版面列表

        - 热门话题

        - 关注推荐：`开发中`

        - 攻略推荐：`开发中`

    - 设置：

        - 偏好：主题和回复的默认排序方式，图片显示策略

        - 版本更新（启动时自动检查）

    - 侧边栏：

        - 账号管理，登录状态保持
        - 跳转个人中心

- 版面主题列表
    - 选择排序方式
    - 发布新帖：`开发中`
    - 图片预览：`开发中`

- 主题详情页
    - 对主题操作：分享，回复，`开发中`: 赞、踩、举报、删除、收藏、编辑
    - 对回复操作：赞、踩、举报、删除、回复楼中楼
    - 图片预览：`开发中`
- 草稿：`开发中`
- 搜索：`开发中`

- 其他：
    - 提醒消息，含自动定时查询
    - 打开站内链接：从剪贴板获取站内链接并在APP内打开

- 用户个人中心：`开发中`
- 话题中心：`开发中`

#### 素材

Loading动画来自Seseren老师：https://t.bilibili.com/1188878283676057638

![](./app/src/main/res/drawable/loading.gif)

APP-ICON来自游戏截图：

![](./app/src/main/res/mipmap-xxxhdpi/ic_launcher_robella.webp)

其余表情包、正文图片等素材均来自官方论坛，通过网络请求显示，版权归上海散爆网络科技有限公司所有
