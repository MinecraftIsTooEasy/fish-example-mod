# Fish Example Mod

面向 **MITE 195、196 / FishLoader 4.0.1** 的 Java 25 示例。使用 Fish Loom 1.0.1、Gradle 9.9.0 和 Yarn `196+build.1`。客户端使用 LWJGL 3 和 SDL3，独立服务端无须图形库。

## 准备开发环境

安装 JDK 25，确认 `./gradlew --version` 使用该 JDK。在项目根目录执行以下命令。Windows 使用 `gradlew.bat`。

```sh
./gradlew build verifyExampleRuntime
```

此版本使用小写坐标 `org.moddedmite:fishloader:4.0.1`。当前公共 Maven 上的旧版坐标为 `org.moddedmite:FishLoader:4.0.1`，两者的主包和兼容包须配套使用。首次构建需要联网。**工具链发布前，请先按下面的说明指定本地仓库。** 如果使用随附 `fish-maven/` 的预览包，仓库路径已经配置好，可以直接运行上面的命令。

构建成功后，正式 Mod 位于 `build/libs/examplemod-1.0.0.jar`。`verifyExampleRuntime` 会将实际运行库与 Loader 的 `runtime.json` 核对。原始模板的服务端应有 12 个运行库，客户端应有 21 个。

[gradle.properties](gradle.properties) 统一指定插件、游戏、Yarn 和 Loader 版本。[settings.gradle](settings.gradle) 只解析插件及其依赖。Fish Loom 按游戏版本获取 intermediary 和安装包，自动选择同版本的 Loader 兼容包及当前平台的 LWJGL 3 原生库。

### 选择映射

默认版本为 `196`。切换到 195 时，将 `gradle.properties` 中的 `minecraft_version` 和 `yarn_mappings` 分别设为 `195` 和 `195+build.1`。Gradle 自动写入 Mod 的 MITE 依赖。195 的客户端和服务端分别使用 `run-195/`、`run-server-195/`。使用本地工具链时，将下方的映射仓库路径换为 `../mite-mappings/build/195/distributions`。

示例源码使用 Yarn `196+build.1`。编写 MCP 模组时，将映射依赖改为 `mappings "org.moddedmite:intermediary:196:v2"`，并将源码、Mixin 和访问规则改用 MCP 名称。切换映射不会自动改写源码。

旧项目可继续使用 `MITE-196` 和 `MITE-196+build.1`。请配套选择游戏和映射版本。

### 使用本地工具链

已有 Maven 产物时，可以用 `-P` 指定仓库根目录或 HTTPS 地址。以下命令使用三个项目各自的暂存结果，Gradle 无需编译上游源码。

```sh
./gradlew build verifyExampleRuntime \
  -PfishLoomRepo=../fish-loom/build/fish-publication \
  -PfishLoaderRepo=../FishModLoader/build/test-maven-lowercase \
  -PfishMappingsRepo=../mite-mappings/build/distributions
```

要在 IDE 中复用设置，可将这三项写入本机 Gradle 用户目录的 `gradle.properties`，去掉 `-P` 并使用绝对路径。每个仓库只解析对应的组件。切换到公共 Maven 时删除这些覆盖项。

| 属性 | 仓库需要提供的产物 |
| --- | --- |
| `fishLoomRepo` | `fish-loom` 插件标记和 `org.moddedmite:fish-loom` 实现 |
| `fishLoaderRepo` | `fishloader` 主包、POM 和同版本的 `lwjgl3` 兼容包 |
| `fishMappingsRepo` | 对应 MITE 版本的 `intermediary` 和 `yarn` 两个 v2 产物及 POM |

<details>
<summary>维护工具链时如何准备本地产物</summary>

以下命令假定三个源码项目与示例放在同一个父目录，默认使用 JDK 25，`JAVA21_HOME` 指向映射生成器使用的 JDK 21。

```sh
(cd ../fish-loom && ./gradlew stageFishPublication)
(cd ../FishModLoader && sh gradlew -Dmaven.repo.local="$PWD/build/test-maven-lowercase" publishToMavenLocal)
(cd ../mite-mappings && JAVA_HOME="$JAVA21_HOME" ./gradlew build stageMappingsPublication)
```

调试 Loom 源码时，把上面的 `-PfishLoomRepo=...` 换成 `-PfishLoomDir=../fish-loom`，保留 Loader 与映射仓库参数。两个 Loom 参数互斥。

</details>

## 运行与调试

| 命令 | 用途 |
| --- | --- |
| `./gradlew genSources` | 生成 Yarn 命名的游戏源码，完成后刷新 Gradle 工程 |
| `./gradlew runClient` | 在 `run/` 中启动客户端，首次运行自动准备音频和 MITE 资源包 |
| `./gradlew runServer` | 在 `run-server/` 中启动独立服务端 |
| `./gradlew validateAccessWidener` | 检查访问规则中的目标成员 |
| `./gradlew build` | 生成正式 Mod 和源码 JAR |
| `./gradlew verifyExampleRuntime` | 将原始模板的双端运行库文件名与 Loader 清单逐项核对 |

在 IntelliJ IDEA 中将 Gradle JVM 设为 JDK 25，导入工程后使用 **MITE Client** 和 **MITE Server**。可用 `./gradlew ideaSyncTask` 重新生成配置。仅在本机调试服务端时，可预先在 `run-server/server.properties` 写入 `server-ip=127.0.0.1`。

### 准备离线开发

首次构建会下载 Gradle、游戏和运行库。还需要单独准备客户端资源、IDEA 配置和反编译器。保持联网，执行以下命令。

```sh
./gradlew build verifyExampleRuntime prepareFishServerRuntime prepareFishClientRuntime
./gradlew ideaSyncTask prepareFishAssets prepareFishResourcePack genSources
```

已有旧版音频时，第二条命令可加 `-PlegacyAssetsDir=/path/to/assets/virtual/legacy`，该目录应包含 `sound/random/click.ogg`。后续离线启动时使用相同参数。

准备完成后可用 `./gradlew --offline runClient` 或 `./gradlew --offline runServer` 验证。Gradle 的离线模式只控制构建依赖解析，游戏仍可能尝试连接在线服务。

[CI](.github/workflows/build.yml) 会清理构建输出，禁用构建缓存并离线重建，核对正式包、源码包和 `build/reports/fish-loom/` 下两份运行库清单的 SHA-256。

## 看懂示例

- [fish.mod.json](src/main/resources/fish.mod.json) 声明三个入口。公共入口先运行，客户端和独立服务端分别执行自己的入口。Loader 依赖检查使用 `minecraft` 的 `1.6.4-mite` 和 `mite` 的实际版本号。
- [客户端 Mixin](src/main/java/com/example/mixin/client/MinecraftClientMixin.java) 在游戏初始化完成后调用 [客户端示例](src/main/java/com/example/ExampleModClient.java)。它通过 [Access Widener](src/main/resources/examplemod.accesswidener) 读取默认资源包数量，按游戏语言输出中文或英文日志。
- [公共 Mixin](src/main/java/com/example/mixin/MinecraftServerMixin.java) 在单人世界和独立服务端完成世界准备后输出 `World is ready!`。
- 用 Yarn 名称编写代码和访问规则。Loom 自动读取 `fish.mod.json`，静态转换 Mixin 和 AW。正式 JAR 使用 `intermediary` 命名空间，对应 FishLoader 的 MCP 名称。Fish Loom 从 4.0.1 的运行时描述读取 AW 能力，自动写入 `intermediary` 头。
- 将 `build/libs/examplemod-1.0.0.jar` 放入游戏的 `mods/`。源码包和 `build/devlibs/` 中的开发包不用于游戏运行。

## 改成自己的 Mod

1. 修改 [gradle.properties](gradle.properties) 中的 Mod ID、名称、版本、Maven 组和文件名。保留小写的 Mod ID。
2. 用 IDE 重命名 `com.example` 及示例类，更新描述文件的入口、Mixin 包名和作者。同步替换 `examplemod`，包括 Java 常量、资源目录、翻译键、Mixin 文件和 AW 文件。
3. 如需删除资源包示例，同时删除客户端 Mixin、对应方法和 AW 声明。保留客户端代码的环境隔离。
4. 普通 Java 库用 `implementation`，生产命名的 Mod 用 `modImplementation`。Gson、Guava、Log4j 等由 Loader 内置。添加自己的库后可调整或删除 [原始模板检查](gradle/verify-runtime.gradle) 和对应 CI 步骤。
5. 使用 `./gradlew publishToMavenLocal` 测试 Maven 发布。发布到 ModdedMITE 时，将 `nexusUsername` 和 `nexusPassword` 保存在用户级 Gradle 配置中。

## 按需使用 RustedIronCore

基础模板可以独立运行。若要接入 RIC 1.6.2.1，将它的正式 JAR 放到本机，在用户级 Gradle 配置中设置 `ricJar` 为其绝对路径，再将以下声明加入 `dependencies`。

```groovy
modImplementation files(providers.gradleProperty('ricJar').get())
```

使用 RIC API 时，在 `fish.mod.json` 的 `depends` 中加入 `"rusted_iron_core": ">=1.6.2.1"`。开发时由 Loom 映射 RIC，正式运行时还需在 `mods/` 中安装它。以下示例可放入 `ExampleModClient.onInitializeClient()`，导入 `moddedmite.rustedironcore.api.event.Handlers` 和 `moddedmite.rustedironcore.api.event.listener.IInitializationListener`。

```java
Handlers.Initialization.register(new IInitializationListener() {
    @Override
    public void onClientStarted(MinecraftClient client) {
        ExampleMod.LOGGER.info("RIC client started");
    }
});
```

使用 Glacier 注册内容时，实现 `huix.glacier.api.entrypoint.IGameRegistry`，在 `entrypoints` 下用 `"registry": ["com.example.ExampleRegistryInit"]` 指向实现类。在 `onGameRegistry()` 中可用 `new MinecraftRegistry(ExampleMod.MOD_ID).initAutoItemRegister()` 创建注册器，通过 `registerItem` 和 `registerBlock` 注册自己的物品和方块。

## 许可

模板使用 [CC0-1.0](LICENSE)，部分内容参考 Fabric Example Mod。
