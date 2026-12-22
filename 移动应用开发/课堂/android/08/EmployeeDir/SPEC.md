# 员工通讯录 EmployeeDir · 设计说明书（v0.2）

> 状态：**v0.2 已拍板并实施中**（2026-10-30）。相对 v0.1 的四处改动：①落位改到 `课堂\08\EmployeeDir`；②服务端复用课堂08 的便携 Tomcat（8080，war 部署为 `/employeedir` 上下文）；③列表视觉取「M3 卡片行 + 内嵌分隔线 + 16dp 圆角」；④CRUD 的 C/D 全做。按 §9 里程碑增量开发。
> 日期：2026-10-30 ｜ 目标机：本机 Win11 + AVD（emulator，API 36）+ JDK 17 + 便携 Tomcat 9

---

## 0. 一句话

Android 原生客户端（A–Z 分组 + 右侧字母索引的通讯录列表，点卡片进详情，详情里是**可直接编辑回写**的员工信息表格 + Glide 头像）
＋ SSM 后端（Spring MVC + MyBatis + H2 文件库，REST CRUD）
＋ 复用 `课堂\08\unpacked` 的便携 Tomcat 9（8080，war 部署为 `/employeedir` 上下文，与 ROOT 的课堂08 服务共存）。

## 1. 范围

**做**

| # | 能力 |
|---|---|
| 1 | 列表页：员工按首字母分组成卡片行，右侧字母索引条（点/拖跳转、当前分组高亮、跟手气泡） |
| 2 | 详情页：Glide 圆形头像（无图显示姓氏首字）＋ 可编辑信息表格（失焦 / 回车即回写服务端） |
| 3 | 新增（列表页 FAB → 详情页「新增模式」→ POST） |
| 4 | 删除（长按卡片 / 详情页顶栏垃圾桶 → 二次确认 → DELETE） |
| 5 | 服务端 5 个 REST 接口 + 建表灌种子 + H2 文件持久化（重启不丢改动） |
| 6 | 一键启动/停止脚本（幂等：已在跑就跳过；窗口不关方便看日志） |

**不做（非目标）**

- 登录 / 鉴权 / 多租户；后台管理 Web 页
- 图片上传（先由 URL 指向服务端 `/avatars/**`，占位图先顶着；上传留作后续增量）
- 搜索框、下拉刷新、下拉分页（全量一次拉，通讯录场景 20~100 条足够）
- 拼音全拼排序（组内用 `Collator(CHINA)` 拼音序，够用；不做拼音库）

## 2. 架构

| 层 | 技术 | 落位 |
|---|---|---|
| 客户端 | Java + AppCompat + Material3 + RecyclerView + ViewBinding 关闭（findViewById）+ Gson + Glide | `EmployeeDir/android/`，`com.employeedir`，minSdk 24 / target 36 |
| 传输 | 明文 HTTP（`usesCleartextTraffic` + `network_security_config`），JSON `{code,message,data}` | `http://10.0.2.2:8080/employeedir`（模拟器→宿主） |
| 服务端 | Spring 5.3.39 + Spring MVC（非 Boot）+ MyBatis 3.5.16 + mybatis-spring 2.1.2 + Jackson 2.17.2 + H2 2.2.224 | `EmployeeDir/server/`，war 包 → `unpacked\apache-tomcat-9.0.123\webapps\employeedir.war` |
| 容器 | 便携 Tomcat 9.0.123（与课堂08 共用一个实例，8080 热部署） | `课堂\08\unpacked\apache-tomcat-9.0.123\` |
| 数据库 | H2 文件库 `jdbc:h2:file:${catalina.base}/data/employeedir;MODE=MySQL` | `unpacked\apache-tomcat-9.0.123\data\employeedir.mv.db` |
| 头像 | Spring `<mvc:resources>` 把 `${catalina.base}/data/avatars/` 暴露成 `/employeedir/avatars/**`；24 张 320×320 透明 PNG（MC 生物渲染图） | `...\data\avatars\` |

```
android/  ──HTTP/JSON──▶  tomcat:8080/employeedir/api/*  ──MyBatis──▶  H2 文件库
                                └─ /employeedir/avatars/** ──▶  tomcat/data/avatars/
```

## 3. 页面与交互

```svg
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 760 680" width="760" height="680" font-family="system-ui,-apple-system,'Segoe UI',sans-serif">
  <!-- 左：列表页 -->
  <rect x="16" y="16" width="320" height="576" rx="26" fill="none" stroke="var(--border)"/>
  <text x="38" y="56" font-size="18" font-weight="700" fill="currentColor">员工通讯录</text>
  <text x="38" y="76" font-size="11" fill="currentColor" opacity=".55">22 位员工 · 18 个分组</text>

  <text x="38" y="104" font-size="11" fill="currentColor" opacity=".6">A</text>
  <circle cx="54" cy="136" r="13" fill="none" stroke="var(--border)"/>
  <text x="54" y="140" font-size="11" text-anchor="middle" fill="currentColor" opacity=".6">安</text>
  <text x="74" y="132" font-size="15" fill="currentColor">安然</text>
  <text x="74" y="149" font-size="11" fill="currentColor" opacity=".55">架构部 · 后端工程师</text>
  <line x1="38" y1="162" x2="300" y2="162" stroke="var(--border)"/>

  <text x="38" y="184" font-size="11" fill="currentColor" opacity=".6">C</text>
  <circle cx="54" cy="216" r="13" fill="none" stroke="var(--accent)"/>
  <text x="54" y="220" font-size="11" text-anchor="middle" fill="var(--accent)">陈</text>
  <text x="74" y="212" font-size="15" fill="currentColor">陈晓</text>
  <text x="74" y="229" font-size="11" fill="currentColor" opacity=".55">产品部 · 产品经理</text>
  <line x1="38" y1="242" x2="300" y2="242" stroke="var(--border)"/>
  <circle cx="54" cy="268" r="13" fill="none" stroke="var(--border)"/>
  <text x="74" y="264" font-size="15" fill="currentColor">程宇</text>
  <text x="74" y="281" font-size="11" fill="currentColor" opacity=".55">研发部 · 前端工程师</text>
  <line x1="38" y1="294" x2="300" y2="294" stroke="var(--border)"/>

  <text x="38" y="316" font-size="11" fill="currentColor" opacity=".6">L</text>
  <circle cx="54" cy="348" r="13" fill="none" stroke="var(--border)"/>
  <text x="74" y="344" font-size="15" fill="currentColor">李强</text>
  <text x="74" y="361" font-size="11" fill="currentColor" opacity=".55">测试部 · 测试工程师</text>
  <line x1="38" y1="374" x2="300" y2="374" stroke="var(--border)"/>
  <circle cx="54" cy="400" r="13" fill="none" stroke="var(--border)"/>
  <text x="74" y="396" font-size="15" fill="currentColor">刘洋</text>
  <text x="74" y="413" font-size="11" fill="currentColor" opacity=".55">运营部 · 运营专员</text>
  <line x1="38" y1="426" x2="300" y2="426" stroke="var(--border)"/>
  <g opacity=".35">
    <circle cx="54" cy="452" r="13" fill="none" stroke="var(--border)"/>
    <line x1="74" y1="447" x2="150" y2="447" stroke="currentColor" stroke-width="6"/>
    <line x1="74" y1="461" x2="200" y2="461" stroke="currentColor" stroke-width="4"/>
  </g>

  <!-- 右侧字母索引条 -->
  <g font-size="10" text-anchor="end" fill="currentColor" opacity=".45">
    <text x="326" y="100">A</text><text x="326" y="115">B</text>
  </g>
  <text x="326" y="130" font-size="11" font-weight="700" text-anchor="end" fill="var(--accent)">C</text>
  <g font-size="10" text-anchor="end" fill="currentColor" opacity=".45">
    <text x="326" y="145">D</text><text x="326" y="160">E</text><text x="326" y="175">F</text>
    <text x="326" y="190">G</text><text x="326" y="205">H</text><text x="326" y="220">I</text>
    <text x="326" y="235">J</text><text x="326" y="250">K</text>
    <text x="326" y="280">M</text><text x="326" y="295">N</text><text x="326" y="310">O</text>
    <text x="326" y="325">P</text><text x="326" y="340">Q</text><text x="326" y="355">R</text>
    <text x="326" y="370">S</text><text x="326" y="385">T</text><text x="326" y="400">U</text>
    <text x="326" y="415">V</text><text x="326" y="430">W</text><text x="326" y="445">X</text>
    <text x="326" y="460">Y</text><text x="326" y="475">Z</text><text x="326" y="490">#</text>
  </g>
  <text x="326" y="265" font-size="10" text-anchor="end" fill="currentColor" opacity=".28">L</text>

  <!-- FAB -->
  <circle cx="298" cy="540" r="24" fill="none" stroke="var(--accent)" stroke-width="1.5"/>
  <path d="M298 530 v20 M288 540 h20" stroke="var(--accent)" stroke-width="2" stroke-linecap="round"/>

  <!-- 右：详情页 -->
  <rect x="392" y="16" width="320" height="576" rx="26" fill="none" stroke="var(--border)"/>
  <path d="M414 44 l-9 8 l9 8" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>
  <text x="432" y="57" font-size="14" font-weight="700" fill="currentColor">张三</text>
  <path d="M680 44 h16 M683 44 v-3 h10 v3 M682.5 44 l1.4 13 h11.2 l1.4 -13" fill="none" stroke="currentColor" opacity=".6" stroke-width="1.4" stroke-linecap="round"/>
  <line x1="412" y1="70" x2="692" y2="70" stroke="var(--border)"/>

  <circle cx="432" cy="112" r="30" fill="none" stroke="var(--accent)" stroke-width="1.5"/>
  <text x="432" y="120" font-size="22" text-anchor="middle" fill="var(--accent)">张</text>
  <text x="478" y="106" font-size="19" font-weight="700" fill="currentColor">张三</text>
  <text x="478" y="127" font-size="11.5" fill="currentColor" opacity=".55">研发部 · Android 工程师</text>

  <!-- 表格 -->
  <rect x="412" y="160" width="88" height="238" fill="currentColor" opacity=".06"/>
  <rect x="412" y="160" width="280" height="238" fill="none" stroke="var(--border)"/>
  <line x1="500" y1="160" x2="500" y2="398" stroke="var(--border)"/>
  <g stroke="var(--border)">
    <line x1="412" y1="194" x2="692" y2="194"/><line x1="412" y1="228" x2="692" y2="228"/>
    <line x1="412" y1="262" x2="692" y2="262"/><line x1="412" y1="296" x2="692" y2="296"/>
    <line x1="412" y1="330" x2="692" y2="330"/><line x1="412" y1="364" x2="692" y2="364"/>
  </g>
  <g font-size="12" fill="currentColor" opacity=".7">
    <text x="422" y="181">姓名</text><text x="422" y="215">工号</text><text x="422" y="249">部门</text>
    <text x="422" y="283">职位</text><text x="422" y="317">手机</text><text x="422" y="351">邮箱</text>
    <text x="422" y="385">入职日期</text>
  </g>
  <g font-size="12" fill="currentColor">
    <text x="510" y="181">张三</text><text x="510" y="215">E1001</text><text x="510" y="249">研发部</text>
    <text x="510" y="283">Android 工程师</text><text x="510" y="317">13800000001</text>
    <text x="510" y="351">zhangsan@corp.com</text><text x="510" y="385">2021-03-01</text>
  </g>
  <rect x="412" y="414" width="10" height="10" fill="currentColor" opacity=".06" stroke="var(--border)"/>
  <text x="430" y="423" font-size="11" fill="currentColor" opacity=".6">浅底列 = 可写；失焦 / 回车即回写服务端</text>
  <text x="412" y="452" font-size="11" fill="currentColor" opacity=".45">新增模式：顶部换成「保存」按钮，校验后 POST</text>

  <!-- 注记 -->
  <g font-size="11.5" fill="currentColor" opacity=".75">
    <text x="16" y="624">① 字母条：点 / 拖 → 滚到该分组首行（无明显分组时该字母灰）</text>
    <text x="16" y="644">② 点卡片 → 详情（进：右滑入；返回：右滑出，反向平移 280ms）</text>
    <text x="16" y="664">③ 右下 FAB → 新增员工</text>
    <text x="392" y="624">④ 头像 Glide 圆裁；无 URL / 加载失败 → 姓氏首字圆底</text>
    <text x="392" y="644">⑤ 7 行字段全部可写；写成功后用服务端返回的整行回填</text>
    <text x="392" y="664">⑥ 长按卡片 或 顶栏垃圾桶 → 删除（二次确认）</text>
  </g>
</svg>
```

### 3.1 列表页 `MainActivity`

- 顶部：大标题「员工通讯录」+ 副标题「N 位员工 · M 个分组」（N/M 由数据算）。
- 列表：`RecyclerView`（LinearLayoutManager 纵向）。扁平化数据 = `Header(letter)` + `Employee` 两种 viewType。
- **吸顶分组头**：`ItemDecoration.onDrawOver` 画当前分组字母条（不叠 View，避免与滚动手感打架）。
- **字母索引条** `LetterIndexBar`：右缘 24dp，A–Z + `#`（共 27 槽），槽高 = 可用高/27。
  - 触摸 DOWN/MOVE：`idx = (int)(y/slotH)` → 若该字母有分组 → `scrollToPositionWithOffset(首行位置, 0)`（跟手连续跳）。
  - 触摸时中央浮出 44dp 圆形气泡（`colorPrimaryContainer` + 字母），UP/CANCEL 后 300ms 淡出。
  - 当前分组字母：`colorPrimary` + 加粗；无数据分组：`onSurfaceVariant` 40% 透明且不响应。
  - 滚动联动：`OnScrollListener` 取第一个可见 item 的 section 高亮。
  - 索引条底部预留 96dp（避开 FAB）。
- 卡片行：高 72dp，`?attr/colorSurface` 底；左 44dp 圆头像（Glide）；姓名 17sp；副行「部门 · 职位」13sp `onSurfaceVariant`；最右 chevron 8dp。按压 `?attr/selectableItemBackground` ripple。
- 点卡片 → 详情；**长按卡片 → 删除确认**（`MaterialAlertDialogBuilder`）。
- FAB：`FloatingActionButton` 56dp，`colorPrimaryContainer`，`+` 图标，右下 16dp。
- 空态：居中「暂无员工，点右下角 + 新增」。
- 错误态：`Snackbar`（「连接被拒绝：先跑 启动服务器.cmd」/ HTTP 非 2xx / envelope code≠200）。

### 3.2 详情页 `EmployeeDetailActivity`

两种模式，同一布局：

| 模式 | 触发 | 顶栏 | 行为 |
|---|---|---|---|
| 编辑 | 点卡片（`EXTRA_ID>0`） | ← / 姓名 / 🗑 | 表格失焦或回车 → 立即 PUT |
| 新增 | FAB（`EXTRA_ID=-1`） | ← / 「新增员工」/ 保存 | 表格可写但不自动提交，点保存 → 校验 → POST |

- 头像：`FrameLayout`（96dp）= 底层 TextView「姓氏首字」（`colorPrimaryContainer` 圆底 32sp）+ 上层 `ImageView`（Glide `circleCrop()`，`placeholder`/`error` 为空透明 → 露出首字）。`avatarUrl` 空串 → 直接不加载。
- 头部：姓名 22sp bold；「部门 · 职位」13sp `onSurfaceVariant`。
- 表格：见 §8。
- 保存/回写成功：`Snackbar` 一行「已保存」；失败：`Snackbar` 带错误、值回滚为上次成功快照。
- 退出前若有未提交改动（焦点内值 ≠ 快照）→ 先提交再 finish（或提示）。**实现口径：finish 前调用 `binder.commitPending()`**。
- 返回列表：`setResult(RESULT_OK)` → 列表 `onActivityResult` 静默重拉（避免全页重建闪烁）。

### 3.3 动效（`page-transition-spec` 规则 1）

- 主题里统一接管：`android:windowAnimationStyle` → 4 个 `res/anim/*`（280ms，`fast_out_slow_in`）：进页右滑入 + 旧页左让 30%，返回为其反动作。
- 不写 `overridePendingTransition`（本项目无缩放切页）。
- 字母高亮 = 颜色直切（不做动画）；气泡 = `alpha` 动画（不参与位移）。

## 4. 视觉规格（取材 mobile-design + M3）

- **主题**：`Theme.Material3.DayNight.NoActionBar`（与 And01 同）；颜色全部走角色属性，**不硬编码色值** → 深色模式自动成立。
  - 关键角色：`colorSurface`（页底/卡片）、`colorSurfaceContainerHigh`（表头/字段名列）、`colorPrimary`（高亮/选中）、`colorPrimaryContainer`（气泡/FAB/首字底）、`colorOnSurfaceVariant`（次要文字）、`colorOutlineVariant`（网格线）。
  - 紫罗兰方案（`shared/tokens.css` 取值，写进 `values/colors.xml` 作为 `colorPrimary` 覆盖）：`#6750A4` / `#EADDFF` / `#1D1B20` / `#49454F` / `#CAC4D0`。
- **字号阶**：11 / 12.5 / 13 / 15 / 17 / 22 sp（不引入自定义字体）。
- **间距**：页边 16dp；行内 16dp；卡片间距 0（靠分隔线内嵌 57dp，同 iOS `inset-grouped-list`）；圆角：卡片 16dp、头像全圆、FAB 全圆。
- **分隔线**：1px（`<1dp` 用 0.5dp → 2x 屏 1px）`colorOutlineVariant`，左起 57dp 内嵌，不通栏。

## 5. 数据模型

```sql
CREATE TABLE IF NOT EXISTS employee (
    id         INT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name       VARCHAR(32)  NOT NULL,
    initial    VARCHAR(1)   NOT NULL,           -- 分组字母：A-Z 或 #
    emp_no     VARCHAR(16)  NOT NULL,
    dept       VARCHAR(32)  NOT NULL,
    title      VARCHAR(32)  NOT NULL,
    phone      VARCHAR(20)  NOT NULL,
    email      VARCHAR(64)  NOT NULL,
    hire_date  VARCHAR(10)  NOT NULL,           -- yyyy-MM-dd 字符串，课程口径不做 Date 类型
    avatar_url VARCHAR(255) NOT NULL DEFAULT '' -- 相对路径 avatars/xxx.png；空 = 占位
);
CREATE INDEX IF NOT EXISTS idx_employee_sort ON employee(initial, name);
```

| 字段 | JSON 键 | 表格里显示 | 说明 |
|---|---|---|---|
| id | `id` | ✗ | 只读，行主键 |
| name | `name` | ✓ 姓名 | 非空；改动后重算 `initial` |
| initial | `initial` | ✗ | 由 name 派生（§8.5），不进表格 |
| emp_no | `empNo` | ✓ 工号 | |
| dept | `dept` | ✓ 部门 | |
| title | `title` | ✓ 职位 | |
| phone | `phone` | ✓ 手机 | |
| email | `email` | ✓ 邮箱 | |
| hire_date | `hireDate` | ✓ 入职日期 | |
| avatar_url | `avatarUrl` | ✗ | 详情页头像 |

- 服务端 MyBatis 开 `mapUnderscoreToCamelCase=true`；`hire_date→hireDate`、`emp_no→empNo` 自动映射；`avatar_url→avatarUrl` 同理。
- 种子：`DatabaseInitializer` 用 `CREATE TABLE IF NOT EXISTS` + `COUNT(*)=0` 才灌（**绝不 DROP**）。现为 **24 只 MC 常见生物**（苦力怕/僵尸/骷髅/蜘蛛/末影人/史莱姆/恶魂/猪/牛/羊/鸡/村民/狼/猫/熊猫/海龟/羊驼/烈焰人/女巫/北极熊/铁傀儡/凋灵/狐狸/潜影贝），覆盖 B/C/D/E/H/J/K/L/M/N/Q/S/T/X/Y/Z 共 16 个分组；`dept` = 生成维度（主世界/下界/末地），`title` = 生物类型（敌对/中立/被动/Boss 生物）；`avatar_url` 全部指向 `avatars/<mob>.png`（文件在 `${catalina.base}/data/avatars/`）。`#` 组只在出现非 A-Z 开头的姓名时才出现。
- 排序：服务端 `ORDER BY initial, name`（稳定即可）；**客户端分组内用 `Collator.getInstance(Locale.CHINA)` 重排**（中文按拼音序，服务端二进制序不作为最终展示顺序）。

## 6. 接口契约

统一封装（与 `课堂\08` 一致，客户端只判 envelope）：

```json
{"code":200,"message":"success","data":<array|object>}
```

业务错误一律 HTTP 200 + `code` 非 200（`400` 参数错 / `404` 不存在 / `500` 服务异常），`data` 仍为数组或 `{}`，客户端按 `code` 判。

| 方法 | 路径 | 请求体 | 成功 data | 失败 |
|---|---|---|---|---|
| GET | `/api/emps` | — | `[Employee]`（22 条） | — |
| GET | `/api/emp/{id}` | — | `Employee` | 404 |
| POST | `/api/emp` | `Employee`（无 id） | 新建后的 `Employee`（含 id） | 400（name 空） |
| PUT | `/api/emp/{id}` | `Employee` | 更新后的 `Employee` | 400 / 404（0 行） |
| DELETE | `/api/emp/{id}` | — | `{"id":N}` | 404（0 行） |

`Employee` 形状（键序固定，服务端用 `LinkedHashMap` 输出）：

```json
{"id":1,"name":"张三","initial":"Z","empNo":"E1001","dept":"研发部",
 "title":"Android 工程师","phone":"13800000001","email":"zhangsan@corp.com",
 "hireDate":"2021-03-01","avatarUrl":""}
```

- `initial`：客户端提交时重算；服务端兜底规则 = 首字符 `A-Za-z` 取大写，否则 `#`；非法（空/长度>1）一律 `#`。
- 头像：`avatarUrl` 是**相对路径**（`avatars/zhang.png`），客户端拼 `BASE + "/" + avatarUrl`；这样同一份数据换主机/换模拟器都不用改库。
- `/avatars/**` 由 Spring `<mvc:resources location="file:${catalina.base}/data/avatars/"/>` 直出静态文件（无控制器代码）。

## 7. 服务端实现清单

```
server/
├─ pom.xml                     (复制 课堂\08 的依赖清单，改 artifactId/finalName)
├─ mvnw, mvnw.cmd, .mvn/       (复制，wrapper 已就绪，-o 离线可编)
└─ src/main/
   ├─ java/com/employeedir/
   │  ├─ entity/Employee.java          POJO（10 字段 + getter/setter）
   │  ├─ mapper/EmployeeMapper.java    selectAll / selectById / insert / update / deleteById
   │  ├─ controller/EmployeeController.java  @RestController，5 个方法 + toMap() 固定键序 + 参数校验
   │  └─ config/DatabaseInitializer.java     InitializingBean：建表 + 索引 + 条件灌种子
   ├─ resources/
   │  ├─ applicationContext.xml   DataSource + SqlSessionFactory(含 mapUnderscoreToCamelCase) + MapperScanner + property-placeholder + scan(config)
   │  ├─ spring-mvc.xml           scan(controller) + <mvc:annotation-driven/> + <mvc:resources mapping="/avatars/**" .../>
   │  └─ mapper/EmployeeMapper.xml  必须带 DOCTYPE；insert 用 useGeneratedKeys
   └─ webapp/WEB-INF/web.xml      CharacterEncodingFilter + ContextLoaderListener + DispatcherServlet("/")
```

要点（均为本机实测过的坑，务必照做）：

1. `maven-compiler-plugin` **显式 3.11.0 + `<release>17</release>`**（默认插件 3.1 会报「不支持源选项 5」）。
2. 每份 mapper XML 带 `<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">`，缺了启动即炸。
3. H2 文件库路径含 `${catalina.base}` → 两个容器都要 `<context:property-placeholder/>`；H2 **不自建目录** → 启动脚本先 `New-Item -ItemType Directory -Force data`。
4. 部署形态：`mvnw -B -o -llr package` → 覆盖 `unpacked\apache-tomcat-9.0.123\webapps\employeedir.war` 并删掉同名解包目录，Tomcat 自动热部署（首次约 20~30 秒）。上下文是 `/employeedir`，教室08 的 ROOT 不受影响。
5. 端口不动（仍 8080 / shutdown 8005），与课堂08 共用同一个 Tomcat；`-o -llr` 是离线 + 忽略 `_remote.repositories` 的仓库来源校验（否则 H2 报 "has not been downloaded from it before"）。
6. `insert` 用 `<selectKey>`/`useGeneratedKeys="true" keyProperty="id"`，返回新建 id。
7. 日志：每个接口 `System.out.println` 一行「收到 /api/emp/{id} PUT name=... 受影响行数=N」（课程演示 + 排障用）。

启动脚本（`EmployeeDir/启动服务器.cmd` → `启动服务器.ps1`）：

1. `.cmd` 必须 **CRLF**；`.ps1` 必须 **UTF-8 BOM**（否则中文乱码/命令被切碎）。
2. 探 8080：已通 → 只做热部署（覆盖 war）并轮询 `/employeedir/api/emps` ≤120s；否则 `Start-Process bin\catalina.bat run -WindowStyle Minimized`，同样轮询。
3. 起前 `New-Item -Force tomcat\data`、`tomcat\data\avatars`（H2 不自建目录）。
4. 打印可点 URL：`http://127.0.0.1:8080/employeedir/api/emps`、`http://10.0.2.2:8080/employeedir/api/emps`、H2 文件路径。
5. 与课堂08 共用 Tomcat：本脚本只覆盖 `employeedir.war`，不动 ROOT；共用实例意味着停止脚本停的是同一个 Tomcat（课堂08 也一起停）。

## 8. 客户端实现清单

```
android/app/src/main/
├─ AndroidManifest.xml        INTERNET + usesCleartextTraffic + networkSecurityConfig；两个 Activity（Main 为 LAUNCHER，Detail exported=false）
├─ java/com/employeedir/
│  ├─ MainActivity.java              列表 + 索引条 + FAB + 删除 + 静默刷新
│  ├─ EmployeeDetailActivity.java    详情/新增双模式 + 头像 + 表格提交
│  ├─ data/Api.java                  HttpURLConnection 封装：Executor(3) + 主线程 Handler，5 个方法，8s 超时；回调接口 Api.Cb<T>
│  ├─ data/Employee.java             10 字段 POJO（Gson 直接反射）
│  ├─ data/InitialUtil.java          ICU Han-Latin 音译取拼音首字母（§8.5）
│  ├─ ui/LetterIndexBar.java         27 槽自绘索引条（§8.2）
│  ├─ ui/ContactAdapter.java         两 viewType + letterPosition 映射 + Collator 排序
│  ├─ ui/ContactDecoration.java      onDraw 画分组圆角卡片 + onDrawOver 吸顶字母条（§8.3）
│  ├─ ui/InfoTableBinder.java        详情表格构建 + 快照去重（§8.4）
│  └─ ui/Ui.java                     dp/sp/主题色解析/snackbar/圆形头像加载
└─ res/
   ├─ layout/activity_main.xml, item_contact.xml, item_contact_header.xml, activity_employee_detail.xml
   ├─ drawable/ bg_cell_value.xml, bg_cell_label.xml, bg_avatar_letter.xml, bg_row_ripple.xml, ic_add/ic_chevron/ic_delete/ic_back.xml
   ├─ anim/ slide_in_right.xml, slide_out_left.xml, slide_in_left.xml, slide_out_right.xml
   ├─ values/ strings.xml, themes.xml（不覆盖色值：直接用 M3 默认角色，深色自动成立）
   └─ xml/network_security_config.xml（localhost / 10.0.2.2 / 局域网段 允许明文）
```

工具链与依赖（**照抄 And01 已验证的组合**，不另起炉灶）：AGP 9.3.3 / Gradle 9.4.1 / JDK 17 / `compileSdk 36 (minorApiLevel 1)` / minSdk 24 / Java 11 源级。
依赖：`appcompat 1.6.1`、`material 1.10.0`、`constraintlayout 2.1.4`、`recyclerview 1.3.2`（**必须显式声明**）、`glide 4.16.0`、`gson 2.10.1`。

### 8.1 数据流

```
onCreate → Api.list() → 主线程回填 → sortRows():
   rows = [] ; for each letter in 27: 若有该组 → rows.add(Header) + rows.addAll(组内按 Collator 排序)
   letterToPosition[letter] = header 在 rows 中的下标
→ adapter.submit(rows) → indexBar.setAvailable(有数据的字母)
```

### 8.2 `LetterIndexBar` 关键算法

```java
private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ#";   // 27 槽
float slotH = getHeight() / 27f;                                       // onSizeChanged 里算一次
int hit(float y){ return Math.max(0, Math.min(26, (int)(y / slotH))); } // DOWN/MOVE 共用
// 触摸 DOWN/MOVE：idx=hit(y); if (hasLetter) { showBubble(LETTERS.charAt(idx)); listener.onLetter(idx); }
// UP/CANCEL：bubble.animate().alpha(0).setDuration(300).withEndAction(hide)
// setActive(letter) 由 OnScrollListener 调用 → invalidate()（颜色直切，不做动画）
```
- 绘制：`paint.setTextAlign(CENTER)`，逐槽 `drawText`；`activeIndex` 用 `colorPrimary`+`FakeBoldText`，其余 `onSurfaceVariant`，缺失分组 `alpha 0.28`。
- 气泡：不是单独 View，直接在本 View 的 `onDraw` 里画在左侧（`x = -56dp`）圆 + 字母，`alpha` 字段驱动；避免额外层级。

### 8.3 吸顶分组头 + 索引条联动

`ItemDecoration.onDrawOver`：
- 取 `findFirstVisibleItemPosition()` → 该行的 `letter`。下一个分组字母条进到 `bandHeight`（30dp）以内时，把当前字母条整体上移（`top = next.getTop() - bandHeight`），做出「被顶走」的效果。
- **索引条高亮不自己算**：装饰器把「视觉顶部的分组字母」通过 `OnSectionChangedListener` 回调节点，`MainActivity` 直接转给 `LetterIndexBar.setActiveLetter()`。这样右侧高亮与吸顶字母永远同一个字母，不会出现「字母条写 W、右侧亮 T」。
- 边界：滑到列表末尾时第一个可见行可能只露出一条缝（上一组最后一行），此时字母条已被下一个字母顶出屏幕 —— 高亮跟着**顶进来的那个字母**走（`top < 0 → letterAt(nextHeader)`），否则右侧会亮一个用户看不见的分组。
- 字母条样式：高 30dp、`colorSurface` 底、字母 12sp `colorOnSurfaceVariant`、左内边距 20dp。

### 8.4 详情表格（可直接参照 `HttpUrlActivity.renderTable/commitRow`）

- 结构：`TableLayout`（`background=?attr/colorOutlineVariant` 当网格线），7 行 `TableRow`：
  - 列 0：字段名 `TextView`（88dp，`bg_table_label_cell`，13sp，`onSurfaceVariant`，居中）
  - 列 1：值 `EditText`（`MATCH_PARENT` 宽，`bg_table_cell`，13sp，`colorOnSurface`，左内边距 10dp，`singleLine`，`IME_ACTION_DONE`，无下划线）
  - 每格 `setMargins(c==0?1:0, header?1:0, 1, 1)`（**只留右/下，首列补左、首行补上**）→ 内线外框恒 1dp，不出现「有粗有细」
  - 单元格高用 `MATCH_PARENT`（TableRow 会按行高重测）→ 不出「行间灰带」
- 提交三条路（与 ch07 同口径）：
  1. `OnFocusChangeListener(!hasFocus)` → `commit()`；
  2. `OnEditorAction(IME_ACTION_DONE)` → `hideKeyboard()` + `clearFocus()`（进而走 1）；
  3. 点空白 → 重写 `dispatchTouchEvent(ACTION_DOWN)`：当前焦点是 EditText 且 `getGlobalVisibleRect` 不含触点 → `clearFocus()`。
- `commit()`：把 7 个 EditText 的 trim 值收进 `LinkedHashMap`，与 `saved` 快照 `equals` → 相同则 return（**去重**，否则失焦一次发一次请求）；不同 → `PUT /api/emp/{id}` 全量提交（含 `initial=InitialUtil.of(name)`、`avatarUrl` 原值）。
- 成功：用返回整行回填 EditText + `saved` 更新 + `Snackbar「已保存」`；失败：回填 `saved` 旧值 + `Snackbar` 错误文案。
- 新增模式：`saved` 为空 → `commit()` 只更新内存；顶栏「保存」→ 校验 `name` 非空 → `POST` → 成功后 `setResult(RESULT_OK)` + `finish()`。
- 姓名改动 → 头部姓名、`initial` 同步刷新（不重拉列表）。

### 8.5 `InitialUtil`

- 规则（顺序）：首字符 `A-Za-z` → 大写；汉字 → `android.icu.text.Transliterator` 的 `Han-Latin` 音译取拼音首字母；其余（数字/符号/空）→ `#`。
- **坑（实测）**：Han-Latin 输出带声调（`ān` / `zhāng`），`ā` 不是 ASCII 字母，直接扫首字母会漏掉元音、取到后面的辅音 —— 「安然」曾被判成 `N`。必须先 `Normalizer.normalize(NFD).replaceAll("\\p{M}+","")` 剥掉声调再取首字母。
- 只在**姓名真的变了**时才重算 `initial`；否则音译失败（老 ROM 无 Han-Latin）会把员工挪到 `#` 组。
- 验证：`app/src/androidTest/.../InitialUtilTest.java`（必须跑在设备上，桌面 JVM 没有 android.icu），断言 `张三→Z`、`安然→A`、`陈晓→C`、`徐磊→X`、`Tom→T`、`3M→#`。

### 8.6 `Api`

```java
static final String BASE = "http://10.0.2.2:8080/employeedir";   // 换真机改局域网 IP
list(cb)            GET  /api/emps
get(id, cb)         GET  /api/emp/{id}
create(emp, cb)     POST /api/emp        (body = emp JSON，无 id)
update(emp, cb)     PUT  /api/emp/{id}
delete(id, cb)      DELETE /api/emp/{id}
```
- `ExecutorService(3)` + `Handler(Looper.getMainLooper())`；连接/读取超时 8s；`readResponse` 按状态码分流 `getInputStream`/`getErrorStream`；Gson `JsonParser` 解析 envelope，`code!=200` → `onError(message)`。
- 错误文案要能定位：`ConnectException` → 「服务未启动（先跑 启动服务器.cmd）」；`SocketTimeoutException` → 「请求超时」；其他 → `e.getClass().getSimpleName()+": "+msg`。

## 9. 里程碑（确认后按此顺序增量开发，每步都可验收）

| 阶段 | 内容 | 验收（可复现命令） |
|---|---|---|
| **P0** 服务端骨架 | pom / 配置 / mapper / entity / 5 接口 / 建表灌种子 / 启动脚本 / 复用课堂08 Tomcat | `curl -s http://127.0.0.1:8080/employeedir/api/emps` 返回 22 条；`curl -X POST ... /api/emp -d '{"name":"测试员","empNo":"E9999",...}'` 拿到 id=23；PUT 改一条后 GET 复核；DELETE 后 GET 该 id 得 `code 404`；**停/起服务后改动仍在**（H2 文件库） |
| **P1** 列表页 | 分组 + 卡行 + 吸顶 + 索引条 + FAB 占位 + 切页动画 | `gradlew -I ..\aliyun-init.gradle assembleDebug` → `adb install -r` → `am start -W -n com.employeedir/.MainActivity` → 截图（分组头/索引条/卡片）+ dump 断言行数 |
| **P2** 详情页 | Glide 头像（占位兜底）+ 只读表格 7 行 | `input tap` 卡片 → 截图；dump 断言标签文字 7 项、EditText 数量 7 |
| **P3** 表格可写 | 失焦/回车回写 + 去重 + 空白点清焦点 + 失败回滚 | dump 取 EditText bounds → `input tap` + `input keyevent 123` + `input text 13700000009` + `keyevent 66` → `curl /api/emp/{id}` 该字段已变；再点空白不产生重复请求（服务端日志只 1 行） |
| **P4** CRUD 补全 | FAB 新增（POST，校验 name 非空）+ 长按/顶栏删除（DELETE + 确认） | 新增后 `curl` 见新 id；删除后 `curl` 得 404；列表条数随之变化 |
| **P5** 打磨交付 | 真实头像替换（你给我图片后）、空/错态文案、README（三步跑起来）+ 截图 | README 步骤从零复跑一遍；`logcat -b crash` 无 `com.employeedir` |

## 10. 本机已知坑（都是实测过的，直接规避）

| 现象 | 真因 | 对策 |
|---|---|---|
| AGP 报 `path contains non-ASCII` | 工程在中文目录（`课设\`） | `gradle.properties` 加 `android.overridePathCheck=true`（课堂08 实测可编过） |
| Gradle 卡在 `dl.google.com` | 直连不通 | `-I aliyun-init.gradle`（从课堂08 复制） |
| Maven 报「不支持源选项 5」 | 默认 compiler 插件 3.1 忽略 release 属性 | 钉 `maven-compiler-plugin 3.11.0` + `<release>17</release>` |
| 启动即报 `文档根元素 "mapper" 必须匹配 DOCTYPE 根 "null"` | mapper XML 缺 DOCTYPE | 每份 mapper 补 DOCTYPE |
| H2 报目录不存在 | H2 不自建目录 | 启动脚本 `New-Item -Force data` |
| `启动服务器.cmd` 报 `'01' 不是内部或外部命令` | .cmd 被存成 LF | 强制 CRLF |
| .ps1 中文乱码 | PowerShell 5.1 按 ANSI 读无 BOM | 存 UTF-8 **BOM** |
| `assembleDebug` 报 `Unable to delete .../apk/debug` `os error 32` | APK 被 Defender/索引瞬时占用 | 等几秒重跑，不要改配置 |
| `uiautomator dump` 拿到旧界面 | dump 失败仍留下陈旧的 `ui.xml` | 判输出含 `UI hierarch`，失败重试 3 次 |
| 表格边框有粗有细 / 行间灰带 | 相邻格 1dp 叠加；矮格未拉高 | 只留右/下 1dp + 单元格 `MATCH_PARENT` |
| 点空白不回写 | Android 不会自动让 EditText 失焦 | `dispatchTouchEvent` + `getGlobalVisibleRect` |
| 回车后连发两次请求 | IME DONE 与失焦都会触发 | 快照 `equals` 去重 |
| `RecyclerView` 编译找不到 | material 不传递该依赖 | 显式 `androidx.recyclerview:recyclerview:1.3.2` |

## 11. 待确认（拍板后开工）

1. **落位**：默认 `C:\Users\Blinvo\Desktop\mobile\课设\EmployeeDir\`（与 `SPEC.md` 同级建 `android/`、`server/`、`tomcat/`）。是否改到 `Desktop\myProject\`（纯 ASCII 路径，省掉 AGP 覆盖开关）？
2. **列表视觉**：默认「M3 卡片行 + 16dp 圆角 + 内嵌分隔线」（Material 原生感）。是否改成更 iOS 的「白色分组大卡 + 无分隔圆角块」（`inset-grouped-list` 原样）？
3. **CRUD 的 C/D 要不要 UI**：默认做（FAB 新增 + 长按/顶栏删除）。若只要「列表 + 详情可写」，P4 可砍。
4. **字段**：默认 7 项（姓名/工号/部门/职位/手机/邮箱/入职日期）。要不要加「备注」「工位」？
5. **真图**：等你给图片后放 `tomcat/data/avatars/` 并在种子里把 `avatar_url` 指向它；在此之前占位（姓氏首字圆底）。

## 12. 实施记录（2026-10-30）

验收口径：每条都是本机跑出来的，命令与输出可复现。

| 阶段 | 结果 |
|---|---|
| P0 服务端 | war 部署到共享 Tomcat 的 `/employeedir` 上下文（首次热部署 27.7s）。`GET /api/emps` 22 条、`POST` → id=23、`PUT`/`GET` 回填、`DELETE` → 再 `GET` 得 `code 404`、`PUT` 到不存在的 id 得 `code 404`；`/employeedir/avatars/probe.png` → 200 `image/png`；课堂08 的 `/list-servlet` 仍 200 |
| P0 持久化 | `PUT /api/emp/2` 改手机号 → `catalina stop` → 起 Tomcat → `GET /api/emp/2` 值仍是 `13711112222`（H2 文件库生效） |
| P1 列表 | 22 人 / 16 组；索引条点/拖跳转（tap `Z` 槽 → 列表滚到 W/X/Z 尾部）、当前字母紫色加粗、无该组字母 alpha 64；吸顶字母条随滚动切换（B 组时顶部显示 B），右侧高亮与它一致 |
| P2 详情 | `GET /api/emp/1` → 头像（Glide 无图 → 姓氏首字圆底）+ 姓名 + 「部门 · 职位」+ 7 行表格；`uiautomator dump` 断言 7 个 `EditText`、7 个字段名 |
| P3 回写 | 点「手机」格 → `keyevent 123` → `input text 9` → `keyevent 66` → `PUT /api/emp/1` 200，`curl` 复核 `138000000019`；快照去重生效（一次提交只发一条请求） |
| P4 新增 | FAB → 新增页（顶栏变「保存」）→ 填 姓名/工号/部门 → `POST /api/emp` 200 得 id=24、`initial=Z`（拉丁名取首字母）；列表刷新 23 人 |
| P4 删除 | 长按卡片 → 确认框 → `DELETE /api/emp/24` 200 → 列表回到 22 人；详情页顶栏垃圾桶删另一条 → `GET /api/emp/25` 得 `code 404` |
| 设备端单测 | `connectedDebugAndroidTest`：`InitialUtilTest` 3 个用例全过（`张三→Z`、`安然→A`、`陈晓→C`、`徐磊→X`、`马超→M`、`Tom→T`、`3M→#`） |
| 只改非姓名字段 | 改 `工号` → `PUT` 200，`empNo=E10019`、`initial` 仍是 `A`（「姓名没变就不重算分组」这条守卫生效） |
| 失败态可重试 | 停 Tomcat → 起 App → 显示「加载失败：请求超时（服务端在跑吗？）点这里重试」；起 Tomcat 后点这段文字 → `GET /api/emps` 200 → 列表恢复 22 人 / 16 组 |
| 启动脚本 | `start-server.ps1` 实跑：`[1/4] 打包` → `[2/4] 部署` → `[3/4] Tomcat 已在运行，等待热部署` → `[4/4] 等接口` → 打印 PC/模拟器地址与 H2、头像目录 |

### 踩坑（都已修）

| 现象 | 真因 | 修法 |
|---|---|---|
| `mvnw -o` 报 H2 "has not been downloaded from it before" | 本地仓库 `_remote.repositories` 的来源与 settings 里的镜像 id 不一致 | 构建加 `-llr`（忽略来源校验），仍离线 |
| 每次 PUT 都把「安然」从 A 组挪到 N 组 | `InitialUtil` 直接扫 Han-Latin 输出，`ā` 不是 ASCII 字母 → 跳过元音取到 `n`；且改名逻辑无条件重算 `initial` | 先 `Normalizer` 剥声调再取首字母；只有姓名真变了才重算 |
| 首行整卡变灰 | 行根布局可聚焦 → 吃到系统**默认焦点高亮** | `focusable=false` + `defaultFocusHighlightEnabled=false` |
| 卡片右沿压在索引条下面 | 列表没给右侧留白 | RecyclerView `paddingEnd=18dp` |
| 字母条写 W、右侧却亮 T | 索引高亮原来自算（`onScrolled` + `findFirstVisibleItemPosition`），滑到末尾时首个可见行是上一组的一条缝 | 高亮改由吸顶字母条回调统一驱动（§8.3） |
| 截图看起来整屏发灰 | AVD 显示屏自动变暗，`screencap` 把变暗层一起拍进去 | `svc power stayon true` + `settings put system screen_off_timeout 1800000` 后再取证 |
| App 报「加载失败」但服务端明明在跑 | 热部署窗口里 Tomcat 回的是 404/503 的 **HTML** 错误页，Gson 直接当 JSON 解 → `MalformedJsonException` | `Api` 先判响应能否解析成 JSON，不行就报「服务端返回非 JSON（HTTP xxx），可能正在重启」；同时列表加「点这里重试」 |

### 与 spec 的偏差

- `#` 组没有种子数据（只在出现非 A-Z 开头的姓名时才出现），`avatar_url` 全为空（等真实图片）。
- 索引条高亮 = 视觉顶部的分组字母（不是「最后点的那个字母」）：列表滑到末尾时 Z 组顶不到屏幕顶部，这时高亮显示 W，和吸顶字母一致。
- 客户端 `Api.Cb<T>`（内部接口）取代了 spec 里的独立 `Callback.java`。

## 13. 头像换成 MC 生物（2026-10-30 追加）

- 名单改成 24 只常见生物，头像用等轴渲染图（`LoneDev6/mc-entities-icons` 的 `icons/*.gif` 首帧）。
- 处理链路：`Pillow` 取 `getbbox()` 裁掉透明边 → 等比缩到画布 **86%** → 居中贴到 320×320 透明 PNG。
  - 为什么是 86%：Glide `circleCrop` 会把方图裁成内切圆，内容占到 92% 时四角被切掉（北极熊的脑袋一开始就贴边了）；86% 保证整只生物落在圆内。
- 落盘 `unpacked\apache-tomcat-9.0.123\data\avatars\<mob>.png`，`avatar_url` 存相对路径 `avatars/<mob>.png`。
- 生效方式：文件是静态映射，**不用重启**；DB 里 22 行用 `PUT` 更新、另外 2 只（狐狸、潜影贝）用 `POST` 新增，客户端 `pm clear` 清掉 Glide 磁盘缓存后重进即见新图。

### 又一个部署坑（已修进启动脚本）

| 现象 | 真因 | 修法 |
|---|---|---|
| 重新部署后 `/employeedir/api/emps` 恒 404，日志里 `NoSuchFileException: WEB-INF/lib/h2-2.2.224.jar` | 脚本在 Tomcat **正在跑**时 `Remove-Item webapps\employeedir`（解包目录）——里面的 jar 被 JVM 占着，只删掉一半 | 运行中只覆盖 war，交给 Tomcat 自己热部署；只有在服务没起来时才清解包目录，且带重试（等 JVM 真正释放文件句柄） |
