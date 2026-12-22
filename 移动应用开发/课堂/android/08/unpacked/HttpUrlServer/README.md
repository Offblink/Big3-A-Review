# HttpUrlServer（SSM 版）

Android 课程第 07/08 章的配套服务端。原来是一组 Servlet，已改为 **SSM（Spring + Spring MVC + MyBatis）**，
接口统一返回 JSON。

## 技术栈
| 层 | 实现 |
|---|---|
| 控制器 | Spring MVC `@RestController`（`controller/HelloController`、`MovieController`） |
| 容器 | Spring 5.3 根容器 `applicationContext.xml` + MVC 子容器 `spring-mvc.xml`（`WEB-INF/web.xml` 装配） |
| 持久层 | MyBatis `MovieMapper` + `resources/mapper/MovieMapper.xml` |
| 数据库 | H2 **文件库**：`${catalina.base}/data/httpurl.mv.db`（即 `课堂\08\unpacked\apache-tomcat-9.0.123\data\httpurl.mv.db`），首次启动灌 8 条电影数据，之后保留修改 |
| JSON | Jackson（`<mvc:annotation-driven/>` 自动启用） |
| 运行容器 | Tomcat 9（便携版，解压在 `../apache-tomcat-9.0.123`，WAR 部署为 ROOT 上下文） |

## 接口
| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/hello-servlet?name=张三&age=25` | 返回 `{"code":200,"message":"success","data":[{name,age,greeting}]}` |
| POST | `/hello-servlet`，body `{"name":"张三","age":25}` | 同上 |
| GET | `/list-servlet` | 返回电影列表（MyBatis 查 H2） |
| POST | `/update-movie`，body `{"id":1,"title":"…","year":"1994","rating":"9.7","genre":"…"}` | 整行回写，返回更新后的那一行；id 不存在 → `code=404`，缺 id → `code=400` |

参数缺失时返回 `{"code":400,"message":"请传递 name 和 age 参数","data":[]}`。

`data` 恒为数组：Android 端的 `parseJsonToTable()` 直接按数组取表头与行。

## 构建 / 部署
```bat
mvnw.cmd -B -o package -DskipTests
copy target\HttpUrlServer.war ..\apache-tomcat-9.0.123\webapps\ROOT.war
```
启动：双击 `..\..\启动服务器.cmd`（等价于 `catalina.bat run`），监听 8080。

- 模拟器访问：`http://10.0.2.2:8080/...`
- 真机访问：`http://<电脑局域网 IP>:8080/...`（改 `HttpUrlActivity` 里的两个常量）

## 与旧 Servlet 版的差异
- 三个 Servlet 与 `EncodingFilter` 已删除；编码由 Spring 的 `CharacterEncodingFilter` 统一处理。
- `hello-servlet` 由纯文本改为 JSON（客户端表格可渲染）；POST 以前解析表单，现在用 `@RequestBody` 直接吃 JSON。
- 电影数据从写死的 `String[][]` 移到数据库（H2 文件库），经 MyBatis 查询，并新增 `/update-movie` 供 App 表格回写。
- Android 端解析与请求体都用 Gson（`JsonParser` / `JsonObject`），表格数据行可编辑，失焦（回车/点空白）即回写。
  - `list-servlet` 行：`title/year/rating/genre` 可改 → `POST /update-movie` 写库；`id` 只读（主键）。
  - `hello-servlet` 行：没有 id，`name/age` 可改 → 用新参数重新 GET `hello-servlet`，`greeting` 由服务端重算（只读）。
  - 可编辑单元格在界面里是淡黄底，只读是白底。

## 数据库位置
- `课堂\08\unpacked\apache-tomcat-9.0.123\data\httpurl.mv.db`（H2 文件库，`jdbc:h2:file:${catalina.base}/data/httpurl`）
- 首次启动建表并灌 8 条电影；之后**只补不覆盖**，你在 App 里改的值重启后仍在。
- 想恢复初始数据：停服务 → 删掉该 `.mv.db` → 再启动。
- 用 H2 Console / DBeaver 打开时 URL 填 `jdbc:h2:file:<上面路径去掉 .mv.db>`，用户 `sa`，密码空。
