# Development Guide

**👉👉👉[迷路了？点击这里切换到中文版。](DEVELOPMENT_zh.md)**

## The overall compilation and build process is very simple, as follows:
1. Open **cmd** or **PowerShell (Terminal)**, enter `git clone https://github.com/Jade-Cyan/Enhanced_original_items.git` (or download the source code zip directly from the [GitHub repository homepage](https://github.com/Jade-Cyan/Enhanced_original_items)).
2. Wait for the pull to complete, then in **cmd** or **PowerShell (Terminal)**, enter `java -version` and `javac -version` to ensure the Java version is **17.x.x**.
3. Close **cmd** or **PowerShell (Terminal)**, open the project root directory using **File Explorer**, find the **buildAndRun.bat** file, and double-click it to compile and build.

## Below is some important information

1. **The Gradle configuration file** is located at `gradle\wrapper\gradle-wrapper.properties`, and the Gradle download URL used is `https://mirrors.cloud.tencent.com/gradle/gradle-8.10-bin.zip` (Tencent mirror). If this mirror URL is unavailable, please modify it yourself.

2. **The source code logic file** is located at `src\main\kotlin\com\JadeCyan\Enhanced_original_items\Enhanced_original_items.kt`

3. **The Gradle project configuration file** is located at `gradle.properties`

4. **The mixins configuration** is located at `src\main\resources\enhanced_original_items.mixins.json`

5. **The mod information configuration** is located at `src\main\resources\fabric.mod.json`