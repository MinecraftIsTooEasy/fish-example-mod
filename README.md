# Fish Example Mod

面向 **MITE 195、196 / FishLoader 4.0.1** 的 Java 25 示例。使用 Fish Loom 1.0.3、Gradle 9.9.0，默认使用 MCP 名称。客户端使用 LWJGL 3 和 SDL3，独立服务端无须图形库。

## 准备开发环境

安装 JDK 25，确认 `./gradlew --version` 使用该 JDK。在项目根目录执行以下命令。Windows 使用 `gradlew.bat`。

```sh
./gradlew build
```

首次构建需要联网。构建成功后，正式 Mod 位于 `build/libs/examplemod-1.0.0.jar`。

[gradle.properties](gradle.properties) 统一指定插件、游戏、映射和 Loader 版本。[settings.gradle](settings.gradle) 只解析插件及其依赖。Fish Loom 按游戏版本获取 intermediary 和安装包，自动选择同版本的 Loader 兼容包及当前平台的 LWJGL 3 原生库。

### 选择映射

默认使用 MITE 196 和分包 MCP。切换到 195 时，同时设置 `minecraft_version=195` 和 `mcp_mappings=195+build.1`。客户端和服务端分别使用 `run-195/` 和 `run-server-195/`。

在 build.gradle 中只保留一条映射依赖。切换命名时需要同步修改 src/main 下的源码、Mixin 和访问规则。

```groovy
mappings "org.moddedmite:mcp:${project.mcp_mappings}:v2"
// mappings "org.moddedmite:yarn:${project.yarn_mappings}:v2"
// mappings "org.moddedmite:intermediary:${project.minecraft_version}:v2"
// mappings files("mappings/custom.tiny")
```

切换到 Yarn 时，在 `gradle.properties` 中添加与游戏版本对应的 `yarn_mappings`，例如 `yarn_mappings=196+build.1`。

## 运行与调试

| 命令 | 用途 |
| --- | --- |
| `./gradlew genSources` | 生成所选映射命名的游戏源码，完成后刷新 Gradle 工程 |
| `./gradlew runClient` | 在 `run/` 中启动客户端，首次运行自动准备音频和 MITE 资源包 |
| `./gradlew runServer` | 在 `run-server/` 中启动独立服务端 |
| `./gradlew validateAccessWidener` | 检查访问规则中的目标成员 |
| `./gradlew build` | 生成正式 Mod 和源码 JAR |

在 IntelliJ IDEA 中将 Gradle JVM 设为 JDK 25，导入工程后使用 **MITE Client** 和 **MITE Server**。可用 `./gradlew ideaSyncTask` 重新生成配置。仅在本机调试服务端时，可预先在 `run-server/server.properties` 写入 `server-ip=127.0.0.1`。

### 准备离线开发

首次构建会下载 Gradle、游戏和运行库。还需要单独准备客户端资源、IDEA 配置和反编译器。保持联网，执行以下命令。

```sh
./gradlew build prepareFishServerRuntime prepareFishClientRuntime
./gradlew ideaSyncTask downloadAssets prepareFishResourcePack genSources
```

已有旧版音频时，第二条命令可加 `-PlegacyAssetsDir=/path/to/assets/virtual/legacy`，该目录应包含 `sound/random/click.ogg`。后续离线启动时使用相同参数。

准备完成后可用 `./gradlew --offline runClient` 或 `./gradlew --offline runServer` 验证。Gradle 的离线模式只控制构建依赖解析，游戏仍可能尝试连接在线服务。

[CI](.github/workflows/build.yml) 会清理构建输出，禁用构建缓存并离线重建，核对正式包、源码包和 `build/reports/fish-loom/` 下两份运行库清单的 SHA-256。

## 看懂示例

- [fish.mod.json](src/main/resources/fish.mod.json) 声明三个入口。公共入口先运行，客户端和独立服务端分别执行自己的入口。Loader 依赖检查使用 `minecraft` 的 `1.6.4-mite` 和 `mite` 的实际版本号。
- [客户端 Mixin](src/main/java/com/example/mixin/client/MinecraftClientMixin.java) 在游戏初始化完成后调用 [客户端示例](src/main/java/com/example/ExampleModClient.java)。它通过 [Access Widener](src/main/resources/examplemod.accesswidener) 读取默认资源包数量，按游戏语言输出中文或英文日志。
- [公共 Mixin](src/main/java/com/example/mixin/MinecraftServerMixin.java) 在单人世界和独立服务端完成世界准备后输出 `World is ready!`。
- 用所选映射的名称编写代码和访问规则。Loom 自动读取 `fish.mod.json`，静态转换 Mixin 和 AW。正式 JAR 使用 `intermediary` 命名空间，对应 FishLoader 的 MCP 名称。Fish Loom 从 4.0.1 的运行时描述读取 AW 能力，自动写入 `intermediary` 头。
- 将 `build/libs/examplemod-1.0.0.jar` 放入游戏的 `mods/`。源码包和 `build/devlibs/` 中的开发包不用于游戏运行。

## 改成自己的 Mod

1. 修改 [gradle.properties](gradle.properties) 中的 Mod ID、名称、版本、Maven 组和文件名。保留小写的 Mod ID。
2. 用 IDE 重命名 `com.example` 及示例类，更新描述文件的入口、Mixin 包名和作者。同步替换 `examplemod`，包括 Java 常量、资源目录、翻译键、Mixin 文件和 AW 文件。
3. 如需删除资源包示例，同时删除客户端 Mixin、对应方法和 AW 声明。保留客户端代码的环境隔离。
4. 普通 Java 库用 `implementation`，生产命名的 Mod 用 `modImplementation`。Gson、Guava、Log4j 等由 Loader 内置。
5. 使用 `./gradlew publishToMavenLocal` 测试 Maven 发布。

## 按需使用 RustedIronCore

基础模板可以独立运行。若要接入 RIC 1.6.2.1，将它的正式 JAR 放到本机，在用户级 Gradle 配置中设置 `ricJar` 为其绝对路径，再将以下声明加入 `dependencies`。

```groovy
modImplementation files(providers.gradleProperty('ricJar').get())
```

使用 RIC API 时，在 `fish.mod.json` 的 `depends` 中加入 `"rusted_iron_core": ">=1.6.2.1"`。开发时由 Loom 映射 RIC，正式运行时还需在 `mods/` 中安装它。以下示例可放入 `ExampleModClient.onInitializeClient()`，导入 `moddedmite.rustedironcore.api.event.Handlers` 和 `moddedmite.rustedironcore.api.event.listener.IInitializationListener`。

```java
Handlers.Initialization.register(new IInitializationListener() {
    @Override
    public void onClientStarted(Minecraft client) {
        ExampleMod.LOGGER.info("RIC client started");
    }
});
```

使用 Glacier 注册内容时，实现 `huix.glacier.api.entrypoint.IGameRegistry`，在 `entrypoints` 下用 `"registry": ["com.example.ExampleRegistryInit"]` 指向实现类。在 `onGameRegistry()` 中可用 `new MinecraftRegistry(ExampleMod.MOD_ID).initAutoItemRegister()` 创建注册器，通过 `registerItem` 和 `registerBlock` 注册自己的物品和方块。

## 许可

模板使用 [CC0-1.0](LICENSE)，部分内容参考 Fabric Example Mod。
