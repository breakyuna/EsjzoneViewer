# ESJ Zone 页面与动态接口清单

> 本文只记录实际观察到的 URL、表单、内联脚本和 DOM 配置。没有通过网络面板确认的请求，明确标为 Inferred 或 UNKNOWN / NOT VERIFIED。

应用自身的 GitHub 更新检查与 APK 下载协议另见 [APP_UPDATES.md](APP_UPDATES.md)，不属于 ESJ Zone 站点接口。

## 1. 访问与证据边界

站点主体是传统服务端渲染 HTML。首页、列表、搜索、详情、章节、会员页和论坛页均可从 DOM 直接读取内容；本次没有获得浏览器网络层的 XHR/fetch 列表，也没有读取静态 JS 文件正文。外部脚本 modifyDetail.js?v=204 在云浏览器中直接打开时被客户端拦截。收藏切换和云端观看记录删除另由项目维护者抓包确认，分别见第 6 节和第 3.1 节；其他动态写入仍不做未经证实的 API 猜测。

所有需要登录的请求都应复用对应域名的登录会话，不能把会话 Cookie 或授权值写入配置文件。Android 客户端的一次用户登录输入可以对两个镜像分别执行登录；切站只更改前台请求地址，后台已入队下载仍使用入队时的地址。

## 2. 页面 GET 路由

| 路由模板 | 方法 | 参数 | 返回形态 | 证据 |
|---|---|---|---|---|
| / | GET | 无 | HTML | Observed |
| /update/ | GET | 无 | HTML，六个日期面板 | Observed |
| /list-{route}/ | GET | route 如 01、31 | HTML，小说卡片 | Observed |
| /list-{route}/{page}.html | GET | page | HTML，列表分页 | Observed |
| /tags/{keyword}/ | GET | path keyword | HTML，标签结果 | Observed |
| /tags-{sort}/{keyword}/ | GET | sort、keyword | HTML，排序结果 | Observed |
| /tags-{sort}/{keyword}/{page}.html | GET | page | HTML，结果分页 | Observed |
| /detail/{novelId}.html | GET | novelId | HTML，小说详情与 TOC；下架或不存在时返回 HTTP 200 短脚本（`alert` + 跳 `/`） | Observed |
| /forum/ | GET | 无 | HTML，论坛分类 | Observed |
| /forum/{categoryId}/ | GET | categoryId | HTML，论坛主题矩阵 | Observed |
| /forum/{categoryId}/{boardId}/ | GET | categoryId、boardId | HTML，Bootstrap Table 壳；主题数据可动态加载 | Observed |
| /forum/{novelId}/{postId}.html | GET | novelId、postId | HTML，正文与评论；所属小说下架时同 `/detail/` 返回短脚本 | Observed |
| /guestbook/ | GET | 无 | HTML，留言板 | Observed |
| /faq/ | GET | 无 | HTML，FAQ | Observed |
| /my/login | GET | 无 | HTML，登录表单 | Observed |
| /my/profile | GET | 无 | HTML，当前用户资料 | Observed |
| /my/profile.html?uid={uid} | GET | uid | HTML，公开资料 | Observed |
| /my/book | GET | 无 | HTML，管理的小说 | Observed |
| /my/post | GET | 无 | HTML，我的贴文 | Observed |
| /my/favorite/{sort?}/{page?} | GET | sort、page | HTML，收藏表 | Observed |
| /my/reply | GET | 无 | HTML，回复分页容器 | Observed |
| /my/message | GET | 无 | HTML，私讯壳与联系人 | Observed |
| /my/view | GET | 无 | HTML，观看记录表 | Observed |
| /my/record | GET | 无 | HTML，Bootstrap Table 壳 | Observed |
| /my/fixed | GET | 无 | HTML，Bootstrap Table 壳 | Observed |
| /my/ticket | GET | 无 | HTML，问题建议 | Observed |
| /my/sys | GET | 无 | HTML，系统消息 | Observed |

## 3. 内联脚本直接暴露的动态接口

### 3.0 写入观看记录

维护者于 2026-11-07 确认：登录会话下，站点把该账号每本书的观看记录更新为最后一次实际请求到的章节页。没有单独的进度上报接口。正文请求（包括阅读器预取）一律带登录 Cookie，因此原“更新网站观看记录”开关已删除，旧设置值启动时清掉，旧备份里的该键被忽略。客户端阅读已保存或仅从本地缓存打开的章节时，若当前账号已登录，会在该章停留后用本次授权站点补一次章节 GET。请求结果不进入阅读器，也不改写下载文件。待补记录按登录账号分开保存，换账号后不会用新会话提交上一个账号的章节。同一本书只保留最新一章。只有这次阅读确实从网站取回章节页时，才把该章记成已请求；再次翻回先前加载的章节时，若记录已经停在别的章节，会再请求一次。离线期间记下待补章节，恢复联网后只请求仍是本地最新章的记录。请求失败则保持待补，下次回到前台再试。补报在真正发出前会再核对是否仍是这本书的当前章；若这次请求落地时记录已经换成更新的章节，会把那一章重新加入待补。

后台下载和批量解锁同样带 Cookie 请求章节页。开始前强制刷新读取一次 `/my/view`（该页无分页，只有一张表，观察到 30 行，疑似只保留最近 30 本书，未确认）；在发出该历史请求前记录保护起始时间，读取历史响应期间和后续下载期间读者自己上报过的章节均优先；否则下载前表里有这本书，则恢复原记录；表里没有这本书（含被挤出列表的旧书，和站点自身记忆一致），则请求目录顺序中第一个本站章节，让记录停在第一章；读取 `/my/view` 失败或页面里没有 `table.table`（无法判断）时，不重置到第一章，只记日志，有旧的本机上报才恢复它。

待补记录保存在应用私有目录的 `cloud_view_reports.json`（JSON 数组）。读写都只经过 `StoredCloudView`，字段名用 `@SerializedName` 固定为 `site`、`novelKey`、`novelId`、`novelUrl`、`chapterKey`、`chapterUrl`、`reported`、`updatedAt`、`account`，并有对应的 R8 保留规则，Release 与 Debug 包写出的文件一致。修复前的 Release 包（versionName 0.2.5）直接序列化 `CloudViewRecord`，字段按声明顺序被混淆为 `a`…`j`；这些名字作为 `alternate` 读取，`j`（进程内代数）不持久化。缺少账号、站点、小说键或章节键的条目逐条丢弃；整个文件无法解析（非 JSON、非数组、空文件）时只记录一次警告，以空列表重新开始。两种情况都会先把原文件复制为 `cloud_view_reports.json.bak` 再写回。

### 3.1 删除观看记录

2026-10-02 项目维护者提供登录会话下的实际抓包，确认以下协议。客户端维护期间未执行真实账户删除。

1. 使用目标站点已有登录 Cookie，向 `/my/view` 发出 POST：`plxf=getAuthToken`。
   Content-Type 为 `application/x-www-form-urlencoded`，Accept 为 `text/javascript, text/html, application/xml, text/xml, */*`。
2. 从响应 `<JinJing>[AUTH_TOKEN]</JinJing>` 提取运行时 Token，不持久化或记录其值。
3. 向同一站点 `/inc/mem_view_del.php` 发出 POST，表单字段为 `vid={viewRecordId}`。

| 项目 | 抓包确认 |
|---|---|
| Content-Type | application/x-www-form-urlencoded; charset=UTF-8 |
| Accept | application/json, text/javascript, */*; q=0.01 |
| authorization | 上一步返回的运行时 Token |
| X-Requested-With | XMLHttpRequest |
| 成功响应 | `{"status":200,"msg":"","url":"","id":"","swal":""}` |
| 成功条件 | HTTP 成功且 JSON 数值 `status == 200`；仅 HTTP 2xx 不足以确认 |
| View ID 来源 | 优先 `.view-del[data-id]`，缺失时取行 ID `view_` 后缀 |

`vid` 是观看记录自身的 ID，不是小说 ID 或章节 ID；不从 `novel-` 行 ID 推导。批量删除先获取一次 Token，再串行删除多个 View ID；遇到未确认结果停止，不自动重试写请求。界面只移除已确认成功的项，并提示刷新核对其余记录。仅更新云端历史列表及缓存，不删除本地阅读历史。

请求基址固定为本次授权对象的站点。旧云端快照的 `vid` 曾存储小说 ID，现改存 `viewRecordId`；旧记录仍可显示，但必须刷新得到真实 View ID 后才能删除。

### 3.2 加载私讯

| 项目 | 观察结果 |
|---|---|
| URL | /inc/load_msg.php |
| 方法 | POST |
| 请求体 | 表单字段 uid={targetUserId} |
| 请求头 | authorization: <getAuthToken 回调返回值> |
| 响应 | dataType: 'json' |
| 成功条件 | result.status == 200 |
| 成功字段 | room、uid、html |
| 失败行为 | location.href = result.url |
| 证据 | /my/message 内联脚本 Observed |
| 是否执行 | 未点击联系人，实际请求未发出 |

### 3.3 经验值记录 Bootstrap Table

| 项目 | 观察结果 |
|---|---|
| URL | /inc/mem_record_data.php |
| 页面 | /my/record |
| DOM 配置 | data-toggle="table"、data-side-pagination="server"、data-pagination="true"、data-search="true" |
| page size | 30 |
| page list | [10, 20, 50, 100] |
| sort order | desc |
| 实际请求方法与参数 | 2026-11-11 由 Esjzone bot 只读观察页面自身 XHR：`GET /inc/mem_record_data.php?search=type%3A{n}&order=desc&offset={o}&limit=30`；`select#type` 切换类别，1 发文、2 留言、3 评论，以 `search=type:{n}` 发出 |
| 请求认证 | 站点通用 `assets/js/bootstrap-table.js?t=101` 的 `initServer` 在每次表格请求前调用 `getAuthToken`，并将结果放入 `authorization` 请求头。客户端以同一登录会话向当前站点的 `/my/record` POST `plxf=getAuthToken`，解析 `<JinJing>` 后随数据请求发送；令牌获取失败则停止，不记录或保存令牌。该流程来自通用表格脚本，经验记录的登录态请求头尚需真机验证 |
| 其他请求头 | 数据请求发送 `X-Requested-With: XMLHttpRequest` 和当前站点的 `Referer: {base}/my/record`；数据请求不跟随 HTTP 重定向，3xx 或登录页视为会话失效 |
| 返回 JSON 结构 | `application/json`：`{"status":200,"total":"0","rows":[]}`，Observed（空账号）。`total` 可能是字符串或数字；直接在地址栏访问返回 `{"status":301,"total":0,"rows":[]}`。此处 301 是 JSON 业务状态，不是 HTTP 重定向；客户端只接受 `status` 为 200，其余视为失败而非空列表。数据请求返回 `status: 301` 时重新获取一次令牌并重试一次（与论坛主题表相同），再次 301 即失败 |
| 响应耗时与超时 | 2026-11-11 由 Esjzone bot 在登录状态下用网站自身 `/my/record` 实测：留言 `type=2` 约 22–28 秒才开始返回，发文 `type=1` 约 7 秒，评论 `type=3` 约 3.3 秒；响应体几毫秒传完，延迟全在服务器开始回应之前。未登录或无令牌时约 0.2 秒返回 301。数据请求因此使用独立的客户端配置：从共享客户端派生（复用连接池），连接 5 秒、读取 60 秒、单次请求总超时 90 秒、不跟随重定向；令牌请求和其他页面仍使用共享的连接 5 秒、读取 15 秒、总超时 30 秒。超时单独提示「网站响应较慢」并保留重试，不自动重试；切换类别会取消上一个仍在进行的请求（同时取消 OkHttp Call），旧响应不会覆盖新类别 |
| 客户端缓存 | 每个登录账号与类别分别缓存已加载的记录和分页状态，重新打开或切换类别时先展示缓存并刷新第一页；刷新失败保留缓存并提供重试。缓存复用页面缓存的存储配额与清理机制，不缓存令牌或会话凭据 |
| 行字段 | NOT VERIFIED：测试账号三类均无记录。表头 `data-field` 为 `cdate`（时间）、`exp`（经验值）、`non`（空表头）；客户端宽松解析，未知非空字段按 `key: value` 原样显示 |
| 空状态 DOM | `tr.no-records-found > td[colspan=3]`「目前尚無任何資料」 |
| 证据 | table#dataTable[data-url] Observed；XHR 与 JSON Observed |

### 3.4 错漏字回报 Bootstrap Table

| 项目 | 观察结果 |
|---|---|
| URL | /inc/mem_fixed_data.php |
| 页面 | /my/fixed |
| DOM 配置 | 与经验值表相同，服务端分页、搜索、page size 30 |
| 返回 JSON 结构 | UNKNOWN / NOT VERIFIED |
| 实际请求方法与参数 | UNKNOWN / NOT VERIFIED |
| 证据 | table#dataTable[data-url] Observed |

### 3.5 论坛子板块主题 Bootstrap Table

| 项目 | 观察结果 |
|---|---|
| 页面 | `/forum/{categoryId}/{boardId}/` |
| DOM 壳 | `#dataTable[data-url]`、`data-side-pagination="server"`、`data-page-size="20"`、`data-sort-name="last_reply"`、`data-sort-order="desc"` |
| data-url 样例 | `/inc/forum_list_data.php?totalRows=3`、`/inc/forum_list_data.php?totalRows=142` |
| 客户端请求 | 先向当前板块页 POST `plxf=getAuthToken`，再使用 data-url 作为端点并补充 `limit=20&offset=0&sort=last_reply&order=desc`；GET 请求携带响应令牌到 `Authorization` 请求头；业务状态 `301` 时重新获取令牌并最多重试一次 |
| 返回形态 | JSON；观察到 Bootstrap Table 的 `total` 与 `rows` 字段，主题链接位于 `rows[].subject` HTML 中 |
| 初始占位 | HTML 首次解析可见 `no-records-found`，但脚本加载后非空板块会填充主题行 |
| 空板块判定 | 仅当 `totalRows=0` 或动态 JSON 确认总数为 0 时返回空列表 |
| 证据 | ESJ 作品板与天空大公國讨论板均在云浏览器中观察到；直接把接口 URL 当作顶层页面打开可能被浏览器客户端拦截，不能据此判定正常板页脚本请求失败 |

## 4. 表单端点

表单的 action 与 method 可以从 DOM 读取，但未提交，因此“页面表单目标”不等于“已确认网络请求”。

| 页面/表单 | action | method | 字段 | 状态 |
|---|---|---:|---|---|
| 登录框 .login-box | /my/login | POST 为高可信推断 | email、pwd、记住我复选框 | 页面控件 Observed；实际提交方法 Inferred |
| 资料编辑 .form-edit | 当前 /my/profile | POST | nickname、old_nick、pwd、pwd2、age、open_msg、display_post、blacklist、rmlist、content | action/method Observed，未提交 |
| 头像 .user-info | 当前 /my/profile | GET | upfile | 表单属性 Observed；实际上传流程 UNKNOWN |
| 章节举报 #forumReport | 当前章节 URL | GET | category、rid、data、memo | 表单属性 Observed，未提交 |
| 留言举报 #forumReport | /guestbook/ | GET | category、rid、memo | 表单属性 Observed，未提交 |
| 论坛主题 / 章节评论 .commentEditor | `/inc/forum_reply.php` | POST | `content`、`data=forum`、`forum_id=主题/章节 post id`；回复增加 `reply={commentId}-{authorUserId}` | Network confirmed；提交前必须先向当前页面 POST `plxf=getAuthToken`，将 `<JinJing>` token 写入 `authorization` Header |
| 详情评论 .commentEditor | 当前详情 URL | POST | content、data=books、forum_id=0 | 表单与页面脚本 Observed；客户端实现，未提交 |
| 留言板 .gbEditor | /guestbook/ | POST | content | 表单属性 Observed；客户端实现，未提交 |
| 新建小说 #createBook | 当前页面 | POST | 仅看到按钮；其余控件可能由模态内容提供 | 表单属性 Observed，未提交 |
| 新建工单 #newReport | 当前 /my/ticket | GET | subject、category、content、modal | 表单属性 Observed，未提交 |
| 回复工单 .form-reply-ticket | 当前 /my/ticket | POST | code、id、modal | 表单属性 Observed，未提交 |
| 私讯模态 #newMessage | 当前 /my/message 或公开资料页 | GET | room、uid、content | 页面表单属性 Observed；发送动作 UNKNOWN |

## 5. 通用请求头、Cookie 与 CSRF

| 项目 | 结论 |
|---|---|
| Cookie | 必须保留浏览器会话 Cookie；具体名称和值未读取，UNKNOWN / NOT VERIFIED |
| authorization | 由当前页面 `plxf=getAuthToken` 返回的 `<JinJing>` token 提供；论坛/章节评论每次提交前重新获取，并立即用于 `/inc/forum_reply.php` |
| CSRF hidden field | 在已检查的登录、资料、评论、留言表单中没有观察到明确 CSRF 字段；是否由 Cookie/脚本承担，UNKNOWN / NOT VERIFIED |
| Referer、Origin、User-Agent | 浏览器会自动管理，但本次未从网络层确认是否由服务端校验 |
| Content-Type | 表单提交大概率为 URL-encoded；动态 JSON 结果由 dataType:'json' 指定，实际请求头未确认 |

## 6. 收藏写入与未观察到的接口

- 收藏新增/取消：维护者在 `www.esjzone.one` 的小说详情页抓包确认两次操作使用同一个 Toggle 接口。先向目标 `/detail/{novelId}.html` POST 表单 `plxf=getAuthToken`，请求头 `Accept: text/javascript, text/html, application/xml, text/xml, */*`，从 `<JinJing>...</JinJing>` 提取标签内的 token；再以同一登录会话向 `/inc/mem_favorite.php` POST 空 Body，设置 `Authorization: {token}`、`Accept: application/json, text/javascript, */*; q=0.01`、`X-Requested-With: XMLHttpRequest`。业务请求没有小说 ID 或增删动作字段。响应的 Content-Type 实测为 `text/html; charset=utf-8`，Body 实际为 JSON；成功样本为 `{"status":200,"msg":"","url":"","id":"","swal":"","favorite":3714}`，其中 `favorite` 是收藏人数，不能据此推断当前用户是否收藏。失败响应形态尚未实测。客户端先读取完整远端收藏列表，与本地意图比较后决定是否 Toggle；只有 HTTP 成功且 JSON `status` 为数值 200 才确认写入，否则保留待同步状态，并在下次同步时重新读取远端列表核对。
- 留言提交、举报提交、资料更新、工单创建、工单回复：只有表单目标被观察，真实服务端响应未验证。
- 其他会员页面 Bootstrap Table 的实际请求参数和返回字段仍未逐项通过网络面板确认，不应与论坛子板块端点混用。
- 章节正文、评论、TOC：当前均直接出现在 HTML 中，没有证据表明需要额外 JSON API。

## 7. 客户端实现约束

1. 只把第 3 节中有内联脚本或 data-url 证据的路径实现为动态接口。
2. 未验证的写操作默认不启用；已由项目维护者验证的收藏切换可以执行，失败时保留本地待同步意图。
3. API 错误解析不能假定固定 HTTP 状态码或 JSON 字段，遇到未验证响应应保留原始响应摘要并返回 UNKNOWN。
4. 不在日志中输出 Cookie、授权值、密码或完整私讯 HTML。

### 7.1 论坛与章节评论响应

- 先 POST 当前论坛主题或章节页面，Body 为 `plxf=getAuthToken`；从 `<JinJing>...</JinJing>` 提取动态 token。
- 再 POST `/inc/forum_reply.php`，携带同一 CookieJar、`authorization: {token}`、`X-Requested-With: XMLHttpRequest`、`Origin: https://www.esjzone.cc` 与 URL-encoded form。
- 客户端获取动态 token、提交评论/回复及留言板提交使用连接超时 5 秒、读取超时 12 秒、单次请求总超时 16 秒；读取和总超时各延长 4 秒。此限制不覆盖发送前的经验值获取、评论页读取或并发的经验值校对。
- HTTP 2xx 不代表写入成功；解析 JSON `status`。`status=200` 成功，其他状态直接展示非空 `msg`。实测 `status=214`、`msg=每日留言次數已超過限制！` 为当日次数上限。
- 成功响应可带 `anchor="#comment-{commentId}"`，用于定位新评论。业务失败不得刷新或假装评论已发送。
- 客户端先取得发送前经验值基线，在实际发起评论 POST 时并发启动经验值校对，不在获取动态 token 时启动。校对强制刷新资料并独立发起请求，不复用发送前的在途资料请求。发送后经验值增加视为可靠确认：直接追加本地评论、定位新评论并清空草稿、回复和错误状态，无须等待提交响应或页面再次显示评论。若列表已包含此次评论则直接使用，避免重复追加；否则使用本地临时评论 ID，真实 ID 由后续页面刷新取得。这是客户端确认策略，不代表本次已观察到网页中的新评论。
- 并发经验值校对最多检查 3 次，首次立即读取，后续读取前间隔 6 秒；缺失、持平或下降只表示尚未确认。提交响应超时或页面未核验到评论时，等待剩余校对，再补一次独立资料读取；超时分支同时保留 3 秒后读取评论页的核验。未确认期间保持发送状态，核验全部结束仍未确认时才显示超时或未核验提示。接口成功、经验值增加或页面核验任一路完成后只更新一次；迟到的提交结果不得覆盖成功或较新发送的状态。接口明确拒绝且当前发送尚未确认时停止校对并展示业务错误，不自动重发。确认前启动的页面刷新不能覆盖本地成功状态。
- 发起评论 POST 时记录设备本地时间（`yyyy-MM-dd HH:mm:ss`），接口成功和经验值确认路径均以该请求发起时间填写本地增量评论的 `createdAt`；校对完成时间不用于评论时间。该时间没有加入请求参数，后续刷新以网页中的服务器评论时间替换。

### 7.2 客户端评论流程计时日志

- 日志标签为 `CommentTiming`，现有应用日志导出会包含这些记录。`trace` 是进程内递增的本地编号，`operation=load` 表示评论区加载，`operation=submit` 表示一次发送；同一次发送的后台恢复使用相同编号。
- 每个阶段仅在结束时记录一次结果及耗时，取消逐阶段的 `started` 日志以减少重复输出；保留流程开始/结束和下述明确时间节点。`elapsed_ms` 为该阶段耗时，`total_ms` 为距离流程开始的累计耗时。使用单调时钟，不受系统时间调整影响；异常只记录类型，不记录异常消息、评论正文、请求 URL、响应正文、Cookie 或认证字段。
- 加载阶段包括 `experience_prefetch`（与评论加载并行）、`initial_comments_read`、`comments_refresh_parse` 和 `comments_publish`。`initial_comments_read` 只读取本地页面缓存，允许先展示过期评论；缓存缺失时不发请求。随后 `comments_refresh_parse` 执行一次可取消的强制刷新，避免无缓存首次打开时连续请求同一页面两次。发送阶段包括经验值预取等待/复用/重新获取、页面读取或预取复用、`auth_token`、`comment_post`、`response_headers`（从执行 POST 到收到响应头）、`response_body`、`response_parse`、缓存失效、本地评论构造和 `ui_state_update`。
- 留言板还记录 `guestbook_post`、`guestbook_refresh` 和 `guestbook_verify`。并发校对记录 `experience_confirmation_including_delays`、`experience_confirmation_delay` 和 `experience_confirmation_fetch`；页面恢复另记录固定延时与页面请求；发送成功后的资料刷新记录为 `profile_refresh_after_success`。
- 明确时间节点包括 `before_send_experience_started` / `before_send_experience_ready`（发送前经验值获取或预取复用）、`after_send_experience_started` / `after_send_experience_ready`（发送后资料请求，完成节点在缓存写入之前）、`comment_response_accepted`（评论接口确认接受）、`comment_post_started`（发起评论 POST，同时记录本地显示时间并启动并发校对）和 `new_comment_added_to_list`（新评论写入页面列表状态）。恢复路径另有 `new_comment_added_to_list_after_recovery` / `new_comment_verified_after_refresh`；发送后经验值重查会再次记录同名节点。节点的绝对时间由日志前缀提供，精确到毫秒，`total_ms` 表示距流程开始的相对时间；`available` / `unavailable` 区分是否取得经验值，不记录数值。
- 经验值确认成功另记录 `comment_experience_confirmed`，紧接 `ui_state_update` 和 `new_comment_added_to_list_after_experience`；资料缓存写入在界面状态更新后进行。个人资料页订阅当前账户的经验值缓存，直接显示此次确认得到的经验值，无须为此再请求资料接口。
- `stage=flow` 的结束记录表示发送协程结束；经验值先确认时界面可提前结束发送状态，而提交请求仍等待响应，故该结束记录不一定等于界面等待时长。后续后台记录不计入该协程耗时。`completed` 只表示该阶段正常返回，发送成功可由流程结果 `accepted` 或后续的 `comment_experience_confirmed`、评论页面核验成功节点确认。嵌套阶段和并行阶段不能直接相加；`ui_state_update` 测量状态写入，不代表屏幕已经完成绘制。

## 小说详情客户端入口边界

通知与外部 Intent 只接受可信镜像主机、HTTPS 默认端口、无 userinfo/query/fragment 的 `/detail/{数字ID}.html`。详情 API 在发请求前再次校验并按本次基址选择镜像。其他会员路径不得通过详情页入口发出请求；正常登录及章节请求协议不变。
