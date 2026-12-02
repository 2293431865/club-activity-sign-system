# 校园社团活动报名与签到系统

## 一、项目简介
面向校园社团活动的报名与签到管理系统，支持学生浏览活动、在线报名、取消报名、现场签到，管理员可发布/编辑/下架活动、审核报名、查看报名与签到统计。系统采用传统 JavaEE8 分层架构（Servlet + Service + DAO + JDBC），前端为静态 HTML/JS，通过 JSON 接口与后端交互，数据持久化到 MySQL 8。

## 二、技术栈（课程固定基线）
- **JavaEE 8**：`javax.servlet.*`、`javax.servlet.http.*`（**未使用 JakartaEE 9+，未使用 `jakarta.*` 包名**）
- **容器**：Apache Tomcat 9.0.x（**不使用 Tomcat 10+**）
- **JDK**：11（兼容 8/11/17/21 运行环境，编译目标 11）
- **构建**：Maven 3.8+，打包方式 `war`
- **数据库**：MySQL 8.0
- **持久层**：JDBC + `PreparedStatement`（未引入 ORM 框架）
- **依赖**：`javax.servlet-api 4.0.1`(provided)、`mysql-connector-j 8.0.33`、`org.json 20240303`

> 纪律说明：本项目严格停留在 JavaEE8 / `javax.*` 栈。任何关于升级到 `jakarta.*`、Tomcat 10+、Spring Boot 3 的建议均与本课程基线冲突，不予采用。

## 三、核心功能
- **登录 / 注销**：账号密码校验，登录成功写入 `HttpSession`；注销调用 `session.invalidate()` 销毁会话。
- **登录拦截**：`AuthFilter` 拦截除登录/注销外的 `/api/**` 接口，未登录返回 401 JSON。
- **活动管理（管理员）**：新建、编辑、上下架、删除活动；删除时级联清理报名与签到记录。
- **活动报名（学生）**：校验活动存在、已发布、未截止、名额未满、不可重复报名；新报名进入待审核（pending）。
- **报名审核（管理员）**：通过 / 驳回 / 取消，仅管理员可操作。
- **现场签到**：仅对已通过审核（approved）的报名签到，同一学生同一活动不可重复签到；已签到的报名不可取消。
- **数据查询**：一次性返回活动、报名、签到列表供前端展示。

## 四、目录结构
```
src/main/java/com/club
├── db/        DBUtil：数据库连接获取与配置加载
├── model/     实体：User / Activity / Registration / CheckIn
├── dao/       数据访问层：JDBC PreparedStatement，资源 try-with-resources 关闭
├── service/   业务层：业务规则校验与事务编排
├── servlet/   控制器层：接收请求、调用 Service、返回 JSON
├── exception/ BizException：业务异常
└── util/      TimeUtil：日期时间解析与校验
src/main/webapp
├── index.html / app.js / styles.css   前端页面与脚本
└── WEB-INF/web.xml                    过滤器注册与编码/拦截链顺序
src/main/resources/jdbc.properties      数据库连接配置
sql/club_system.sql                    建库建表与初始数据脚本
```

## 五、默认账号
| 角色   | 账号     | 密码     | 说明           |
|--------|----------|----------|----------------|
| 管理员 | admin    | admin123 | 活动管理、审核 |
| 学生   | student  | 123456   | 张小明         |

## 六、本地开发与启动
1. 准备 JDK 11+、Maven 3.8+、Tomcat 9.0.x、MySQL 8.0。
2. 执行 `sql/club_system.sql` 建库建表，按需修改 `src/main/resources/jdbc.properties` 中的库名、账号、密码。
3. 构建 WAR（命令行，可选）：
   ```bash
   mvn clean package
   ```
   产物为 `target/club-sign.war`。

### 方式 A：IntelliJ IDEA Community 内运行（已配置好运行配置 `ClubSign-Tomcat9`）
> Community 版不内置 Tomcat 集成，依赖已安装的 **SmartTomcat** 插件连接本地 Tomcat 9。
1. 用 IDEA Community 2025.2.4 打开本目录，等待 Maven 导入完成；`File → Project Structure` 中 Project SDK 选 JDK 11+（本工程用 Microsoft OpenJDK 21，语言级别 11）。
2. 顶部运行配置下拉选择 **ClubSign-Tomcat9**，其参数已持久化在 `.idea/workspace.xml`：
   - Tomcat server：`Apache Tomcat/9.0.124`（`D:/apache-tomcat-9.0.124`）
   - Deployment directory：`$PROJECT_DIR$/src/main/webapp`
   - Use classpath of module：`she-tuan-bao-ming`
   - Context path：`/club-sign`；Server port：`8080`
3. 点击绿色三角运行，前置"构建"任务会先编译，控制台出现 `服务器启动` 后即可访问。
4. 浏览器访问：
   ```
   http://localhost:8080/club-sign/
   ```
> 若需重新配置：`Run → Edit Configurations → + → Smart Tomcat`；Tomcat 家目录在 `Settings → 工具 → Tomcat Server` 中注册。

### 方式 B：外部 Tomcat 9 部署 WAR
将 `target/club-sign.war` 放入 Tomcat 9 的 `webapps` 目录，启动 `bin/startup.bat`（Windows）或 `bin/startup.sh`（Linux）。完整命令级步骤见 [DEPLOY.md](./DEPLOY.md)。

## 七、部署方式
从零复现部署（环境前提、数据库初始化、启动命令、验证方式、常见故障排查）详见 [DEPLOY.md](./DEPLOY.md)。

## 八、配对部署验证
> 配对搭档：**吉君豪**；搭档仓库：https://github.com/ShiYuSu01/campus-trade-admin
>
> 搭档侧部署记录（摘自搭档仓库 `docs/08-配对部署验证.md`，提交 `04b6a36`）：
> - 搭档在其本机（Windows 11 10.0.26200、JDK 25.0.4.1、Maven 3.9.16、Tomcat 11.0.22、MySQL 8.0.46）只读克隆本仓库，未修改本项目任何文件。
> - 将前端静态资源部署到其 Tomcat 11 的 `webapps/club/`，访问 `http://localhost:8080/club/index.html` 返回 200，登录页正常渲染。
> - 证据链接：https://github.com/ShiYuSu01/campus-trade-admin/blob/main/docs/08-配对部署验证.md
>
> 验证局限（如实说明）：该次仅覆盖前端登录页的静态渲染；后端 Servlet 接口、受保护接口与数据库落库尚未由搭档或教师独立验证，后端部署截图待补。
>
> 基线备注：搭档项目基于 Jakarta EE 9+ / Tomcat 11 / JDK 17+，与本项目课程基线 JavaEE8 / Tomcat 9 / `javax.*` 不兼容；本项目坚持 JavaEE8 / Tomcat 9 基线，不做包名迁移。

## 九、本人对搭档项目的独立部署验证（实验六实测）
> 2026-12-02 本机实测，证据见 `screenshots/partner/`。
> - 源码：从搭档仓库 main 分支（提交 `35529ee`）以 ZIP 包只读获取，未修改对方源码，也未并入本仓库。
> - 构建：JDK 21.0.11 + Maven（IDE 内置），`mvn clean package -DskipTests` → BUILD SUCCESS，产物 `campus-trade-admin.war`（约 28.6 MB）。
> - 容器：Tomcat 10.1.55（替代搭档原环境 Tomcat 11.0.22，同为 Jakarta EE 系），HTTP 端口 8081（避让本项目 Tomcat 9 的 8080）。
> - 数据库：本机 MySQL 8.0，库 `campus_trade`，root / 123456；`/health` 返回 `status=UP`、`database.ok=true`（MySQL 连接正常）。
> - 访问：`http://localhost:8081/campus-trade-admin/` 登录页 HTTP 200；admin / 123456 登录返回 302；数据看板 HTTP 200，含真实统计数据。
> - 证据：`screenshots/partner/partner-login.png`、`partner-dashboard.png`、`deploy-evidence.txt`（Maven 构建、Tomcat 部署启动与健康检查的命令日志摘录）。
> - 边界：以上仅为本人对搭档项目的独立部署验证；本项目自身仍固定 JavaEE8 / Tomcat 9 / `javax.*` 基线，未引入 `jakarta.*` 或 Tomcat 10+。
