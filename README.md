# Fish Example Mod

面向 **MITE-196 / FishLoader 4.0.0** 的 Java 25 示例。使用 Fish Loom、Gradle 9.9.0 和 Yarn `MITE-196+build.1`。客户端使用 LWJGL 3 和 SDL3，独立服务端无须图形库。

## 准备开发环境

当前模板使用源码版工具链。最初发布到 Maven 的 FishLoader 4.0.0 缺少 named 启动支持和 LWJGL 3 兼容包。请使用 [CI 固定的三个源码版本](.github/workflows/build.yml)，按下面的目录名放在同一父目录下。

```text
workspace/
├── fish-example-mod/
├── fish-loom/
├── FishModLoader/     # FishMITE/FishLoader 的本地目录名
└── mite-mappings/
```

安装 JDK 25 和 JDK 21。以下命令从 `fish-example-mod` 执行，默认使用 JDK 25，将 `JAVA21_HOME` 设为本机 JDK 21 的目录。先构建 Loader，映射生成器会读取它生成的两份游戏 JAR。

```sh
(cd ../FishModLoader && sh gradlew -Dmaven.repo.local="$PWD/build/test-maven" publishToMavenLocal)
(cd ../mite-mappings && JAVA_HOME="$JAVA21_HOME" ./gradlew build publishAllPublicationsToTestRepository)
./gradlew build verifyExampleRuntime
```

Fish Loom 通过 Gradle 组合构建加载。若已准备好本地产物，可在用户级 `gradle.properties` 中用 `fishLoomDir` 指定插件源码目录，用 `fishLoaderRepo` 和 `fishMappingsRepo` 指定两个 Maven 仓库根目录。更新上游源码后重新执行对应的准备命令。无需手动下载游戏 JAR、安装资源包或配置原生库。

## 运行与调试

| 命令 | 用途 |
| --- | --- |
| `./gradlew genSources` | 生成 Yarn 命名的游戏源码，完成后刷新 Gradle 工程 |
| `./gradlew runClient` | 在 `run/` 中启动客户端，首次运行自动准备音频和 MITE 资源包 |
| `./gradlew runServer` | 在 `run-server/` 中启动独立服务端 |
| `./gradlew validateAccessWidener` | 检查访问规则中的目标成员 |
| `./gradlew build` | 生成正式 Mod 和源码 JAR |
| `./gradlew verifyExampleRuntime` | 将原始模板的双端运行库文件名与 Loader 清单逐项核对 |

Windows 可用 `gradlew.bat`。在 IntelliJ IDEA 中将 Gradle JVM 设为 JDK 25，导入工程后使用 **MITE Client** 和 **MITE Server**。可用 `./gradlew ideaSyncTask` 重新生成配置。仅在本机调试服务端时，可预先在 `run-server/server.properties` 写入 `server-ip=127.0.0.1`。

已有旧版音频时可传入 `-PlegacyAssetsDir=/path/to/assets/virtual/legacy`，该目录应包含 `sound/random/click.ogg`。离线开发前先联网运行 `./gradlew prepareFishServerRuntime prepareFishClientRuntime prepareFishAssets prepareFishResourcePack`，后续运行可加 `--offline`。

## 看懂示例

- [fish.mod.json](src/main/resources/fish.mod.json) 声明三个入口。公共入口先运行，客户端和独立服务端分别执行自己的入口。Gradle 用 `MITE-196` 选择游戏，Loader 依赖检查使用 `minecraft` 的 `1.6.4-mite` 和 `mite` 的 `196`。
- [客户端 Mixin](src/main/java/com/example/mixin/client/MinecraftClientMixin.java) 在游戏初始化完成后调用 [客户端示例](src/main/java/com/example/ExampleModClient.java)。它通过 [Access Widener](src/main/resources/examplemod.accesswidener) 读取默认资源包数量，按游戏语言输出中文或英文日志。
- [公共 Mixin](src/main/java/com/example/mixin/MinecraftServerMixin.java) 在单人世界和独立服务端完成世界准备后输出 `World is ready!`。
- 用 Yarn 名称编写代码和访问规则。Loom 自动读取 `fish.mod.json`，静态转换 Mixin 和 AW。正式 JAR 使用 `intermediary` 命名空间，对应 FishLoader 的 MCP 名称。此模板的 AW 头需要支持 `intermediary` 的新版 Loader。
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
