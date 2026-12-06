# 开发说明

**👉👉👉[Are you lost? Click here to switch to English.](DEVELOPMENT.md)**

## 总的编译构建十分简单，具体如下
1. 打开**cmd**或**PowerShell（终端）**，输入 `git clone https://github.com/Jade-Cyan/Enhanced_original_items.git`（或从 [GitHub仓库主页](https://github.com/Jade-Cyan/Enhanced_original_items) 直接下载源码压缩包）
2. 等待拉取完成后，在 **cmd** 或 **PowerShell（终端）** 输入`java -version` 和 `javac -version` 以确保java版本为**17.x.x**
3. 关闭 **cmd** 或 **PowerShell（终端）** 用**资源管理器**打开项目根目录，找到文件 **buildAndRun.bat** ，双击运行以编译构建

## 以下是部分重要信息

1. **gradle配置文件** 在 `gradle\wrapper\gradle-wrapper.properties` 中，且使用的gradle下载网址是 `https://mirrors.cloud.tencent.com/gradle/gradle-8.10-bin.zip` 腾讯镜像，若无法使用该镜像网址，请自行修改

2. **源码逻辑文件** 在`src\main\kotlin\com\JadeCyan\Enhanced_original_items\Enhanced_original_items.kt`

3. **gradle项目配置文件** 在`gradle.properties`

4. **mixins配置** 在`src\main\resources\enhanced_original_items.mixins.json`

5. **模组信息配置** 在`src\main\resources\fabric.mod.json`
