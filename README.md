# MailVela Platform

从一次真实的登录开始重写外贸函电平台。当前只实现了用户名密码登录、当前会话查询与退出。页面沿用原工程的 Vue 3、TypeScript、Vite 和品牌资源，登录成功后显示当前账号。一次调试只需要 MySQL、Java 和前端。Python 与 Nginx 可以分别验证。

## 从登录页打第一个断点

以下每个终端均从本项目根目录打开，命令为 PowerShell。数据库配置绑定本机回环地址，系统已有的 MySQL80 使用自己的数据目录。本项目的独立实例使用 `.local/mysql` 和 **13306** 端口。测试账号为 **demo**，密码为 **MailVela-demo-2026**。这是本机开发样例。

1. **启动开发数据库。** 在第一个终端运行下列命令并保留终端。当前桌面副本已经初始化这套实例、登录表和账号。

   ```powershell
   $dbConfig = (Resolve-Path .local/mysql/my.ini).Path
   mysqld "--defaults-file=$dbConfig" --console
   ```

2. **用 IDEA 调试 Java。** 打开 `mailvela-server/pom.xml` 作为 Maven 项目，SDK 选 JDK 21 或本机 JDK 25，运行工作目录可选项目根目录或 `mailvela-server`。用 Debug 运行 `MailVelaApplication.main`。Spring 会读取项目根目录 `.env` 中的 DB_PASSWORD。修改配置后重新运行 Debug 以加载新值。若只想从命令行启动，在第二个终端执行：

   ```powershell
   cd mailvela-server
   .\mvnw.cmd spring-boot:run
   ```

3. **选择前端入口。** 教程式联调可直接启动下文的 Windows Nginx，访问 http://localhost/login。需要前端热更新时可改用 Vite。 在第三个终端执行下列命令，打开 [本机登录页](http://127.0.0.1:5173/login)。本机副本已安装前端依赖；重新安装可使用 `npm.cmd ci`。

   ```powershell
   cd mailvela-web
   npm.cmd run dev -- --strictPort
   ```

4. **沿请求单步执行。** 在 AuthController.login 中调用 authenticate 的位置下断点，输入 demo 和密码并点击登录。进入 LoginService.authenticate，再进入 UserMapper.findByUsername。Mapper 是 MyBatis 代理接口，直接查看其 @Select 并在调用返回后检查 account。单步观察 BCrypt 比对、CurrentUser 返回值与会话写入。浏览器开发者工具的 Network 可对照 POST /api/v1/auth/login 的 JSON、状态码和 Set-Cookie。
5. **验证结果。** 错误密码得到 401；正确密码得到 200 并显示 demo；刷新后 GET /api/v1/auth/me 恢复身份；点退出后 /me 返回 401。服务端重启会清空内存会话。Java 健康检查在 [本地健康端点](http://127.0.0.1:18080/actuator/health)。

## 在数据库客户端查看登录表

在 IDEA 的 Database 工具窗口、DataGrip 或其他 MySQL 客户端中新建 MySQL 数据源。Host 填 127.0.0.1，Port 填 13306，Database 和 User 都填 mailvela。Password 填项目根目录 .env 中 DB_PASSWORD 的值。点击 Test Connection 后执行：

```sql
SELECT DATABASE(), @@port;
SELECT id, username FROM app_user;
```

本地初始化账号为 demo。网页密码和数据库密码用途不同。若客户端提示 Public Key Retrieval is not allowed，可在此本机数据源的驱动属性中设置 allowPublicKeyRetrieval=true 和 sslMode=DISABLED。

## 自行搭建环境时

- Java 编译目标为 21；项目自带 Maven Wrapper。前端使用 Node 24 与 npm 锁文件。
- 手工使用自己的 MySQL 时，新建 UTF-8 库 mailvela 和仅有该库权限的应用账号。在该库执行 `infra/mysql/001-login.sql`。在 IDEA 环境变量中配置 DB_HOST、DB_PORT、DB_USER、DB_PASSWORD。默认地址 127.0.0.1:13306，默认用户 mailvela。示例登录密码是网页用户密码；MySQL 应用密码见本机私有 `.env`。
- 测试完成后先停止前端、Java 和 AI。独立数据库可从另一个根目录终端用以下命令正常关闭，输入本机 `.env` 中的 DB_ROOT_PASSWORD。端口指定为本项目的 13306。

  ```powershell
  mysqladmin --no-defaults --protocol=TCP --host=127.0.0.1 --port=13306 --user=root --password shutdown
  ```

## 可选入口

**Nginx。** 从根目录运行以下命令。Nginx 读取 mailvela-web/dist，前端变更后重新运行 npm run build。入口为 [Nginx 登录页](http://localhost/login)，API 转发到同一个 Java 服务。

```powershell
cd mailvela-web
npm.cmd run build
cd ..
$prefix = (Get-Location).Path.Replace('\','/') + '/'
.\.local\tools\nginx-1.28.3\nginx.exe -p $prefix -c infra/nginx/windows.conf -e stderr
```

从另一个根目录终端用相同的 -p、-c 和 -e 参数并追加 `-s quit` 可正常退出。

**Python。** 进入 `mailvela-ai` 后运行 `.\.venv\Scripts\python.exe -m uvicorn app.main:app --port 18001`，访问 [AI 健康检查](http://127.0.0.1:18001/health)。在新机器可先用 Python 3.11 创建 .venv 并用该环境安装 requirements.txt。登录调试无需启动 AI。

**Docker Compose。** 有 Docker 的机器可在根目录执行 `docker compose up --build -d`，从端口 18000 访问页面。先关闭使用同一端口的本机实例。桌面副本已生成开发用 .env；移到新机器时可从 .env.example 复制并设置两个不同的数据库密码。Compose 的 MySQL 8.4 使用单独的卷，首次启动从 infra/mysql 初始化登录表。用 `docker compose down` 停止并保留数据。

## 设计文档

| 文档 | 适合何时阅读 |
| --- | --- |
| [需求分析报告](docs/01-需求分析报告.md) | 了解用户角色、主流程、首轮范围和待确认事项 |
| [系统设计](docs/02-系统设计.md) | 决定一个新功能属于 Java、前端还是 Python |
| [数据库设计](docs/03-数据库设计.md) | 查看已建登录表，以及后续实体、关系、索引与事务 |
| [接口设计](docs/04-接口设计.md) | 对照当前登录契约、旧版请求和未来 AI 边界 |
| [验收设计](docs/05-验收设计.md) | 调登录、权限、校对与采纳反馈时逐条检查 |

`infra` 放数据库与代理配置，`.local` 放本机工具及数据库文件，`mailvela-server/src/main/java/com/mailvela/platform` 放 Java 源码。后续业务均从设计文档开始，由你逐项实现。
