# 结构健康监测系统后端

本项目是 BIM 结构健康监测大屏的 Spring Boot 后端，提供温度、振动、应力、位移、气象和风数据查询，以及用户登录等基础功能。可与 `Large visual screen` 前端配合使用。

当前公开版本来自 `sringboot_new` 非副本目录，包含后续增加的 BIM 构件属性查询、报警归并、处置建议、工单和现场反馈功能。

- 公开后端：https://github.com/taotaowulong123/springboot
- 配套前端：https://github.com/taotaowulong123/Large-visual-screen

## 运行环境

- Java 17：已在本机验证运行；源码编译目标为 Java 8。
- Maven。
- MySQL，数据库名为 `honey2024`。
- 后端端口为 `9091`；前端应配置接口地址 `http://127.0.0.1:9091`。

请提前准备 `honey2024` 数据库及原有业务表和数据。本仓库尚未提供数据库初始化 SQL，也不包含本机数据库备份或真实数据库密码。

## 本地私密配置

公开的 `src/main/resources/application.yml` 只保存默认值、环境变量和可选的本地配置导入。真实密码可以保存在你自己的 `application-local.yml` 中，该文件已被 `.gitignore` 排除，不会随普通 Git 提交上传。

首次使用时，在后端仓库根目录的 PowerShell 中执行：

```powershell
if (-not (Test-Path -LiteralPath 'application-local.yml')) {
    Copy-Item -LiteralPath 'application-local.example.yml' -Destination 'application-local.yml'
}
```

然后用本机编辑器打开 `application-local.yml`，填写 MySQL 用户名、密码和主机。示例文件中的空密码仅是占位，不是可用的登录凭据。你可以在本机随时查看和修改私密文件；GitHub 上公开的是 `application-local.example.yml`，其中没有真实密码。

Spring Boot 会按工作目录可选导入 `./application-local.yml` 和 `./springboot/application-local.yml`，兼容直接打开后端目录和打开外层 `sringboot_new` 目录的运行方式。导入的本地配置会覆盖公开配置中的对应项，不需要启用额外的 Spring profile。

不要用 `git add -f` 强行加入私密文件。可以检查忽略规则：

```powershell
git check-ignore application-local.yml
```

## 环境变量配置

也可以通过环境变量提供数据库配置：

| 环境变量 | 用途 | 默认值 |
| --- | --- | --- |
| `DB_HOST` | MySQL 主机 | `localhost` |
| `DB_USERNAME` | MySQL 用户名 | `root` |
| `DB_PASSWORD` | MySQL 密码 | 空字符串 |

例如，在 PowerShell 中设置：

```powershell
$env:DB_HOST = 'localhost'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = '在本机填写数据库密码'
```

这些环境变量只作用于当前终端及其子进程。若从已经打开的 IntelliJ IDEA 启动，请在运行配置的 **Environment variables** 中设置相同变量。若使用环境变量方案，请不要同时在本地配置文件中填写覆盖这些变量的项。

## 启动

推荐用 IntelliJ IDEA 打开仓库根目录或 `pom.xml`，导入 Maven 项目后运行：

```text
com.example.springboot.SpringbootApplication
```

当前 `pom.xml` 的 Spring Boot Maven 插件保留了原项目的 `<skip>true</skip>` 配置。因此，直接执行 `mvn spring-boot:run` 会跳过实际启动，即使显示 `BUILD SUCCESS` 也不代表服务已运行。

也可以在准备好本地配置或数据库环境变量的 PowerShell 终端中，通过主类启动：

```powershell
mvn compile dependency:build-classpath '-Dmdep.outputFile=target/classpath.txt'
$bimClasspath = 'target/classes;' + (Get-Content -LiteralPath 'target/classpath.txt' -Raw).Trim()
java '-Dfile.encoding=UTF-8' -cp $bimClasspath com.example.springboot.SpringbootApplication
```

启动成功后，日志应出现 Tomcat 在 `9091` 端口启动的提示。新增报警总览接口为 `GET /alarm/dashboard`；BIM 构件属性接口位于 `/bim/property`。

## 查看监测数据

温度、振动、应力和位移接口需要先登录，前端会通过 `token` 请求头携带登录凭证。没有登录时，接口会返回业务状态码 `401`，前端会跳转到登录页。

本机已核实的主要传感器历史数据集中在 `2025-04-07` 和 `2025-04-08`。大屏默认选择当天日期，查看这份历史数据时应手动选择上述日期；新部署时请以实际导入的数据日期为准。

## 公开历史与私有备份

公开的 `springboot` 仓库使用新的、没有真实密码的 Git 历史。原仓库的历史保存在私有的 `springboot-private-backup` 仓库中，只有拥有该私有仓库访问权限的账号能够查看。

公开仓库只跟踪示例配置，实际用户名、密码和本机地址请保存在被忽略的本地配置中。构建产物、IDE 配置、归档文件、日志和后续运行产生的上传文件也通过 `.gitignore` 排除；原来已经跟踪的图片资源继续保留。
