# TZ Switch · 时区快切

一个无需 root 也可用的 Android 系统时区快速切换工具。

[English](#tz-switch--time-zone-switcher) · 简体中文 · [繁體中文](README.md)

## 功能

- **自动切换**：多源并发多数决投票检测出口 IP 归属地，自动切换系统时区（抗广播 IP 单库误判，支持 IP 缓存降频防限流）
- **手动切换**：主页卡片一键切换；通知栏「上一个 / 下一个」；桌面 QS 快捷磁贴
- **定时检测**：后台按设定间隔检测网络变化并自动切换
- **通知栏常驻**：显示当前时区与时间，图标随主题色变化
- **多地区管理**：保存常用地区，拖动排序，支持相对时差标签
- **临时切换**：设定倒计时，到期自动切回指定地区
- **时间换算滑块**：拖动时间轴同步预览所有地区对应时刻
- **运行模式**：Shizuku / Root / 自动回退，写入系统时区（等价于系统设置手动改时区）
- **界面**：自绘 UI，深色/浅色/跟随系统，8 种主题色 + 自定义颜色，6 种界面语言
- **机型自适应**：按屏幕短边自动缩放布局；字体跟随系统设置

## 构建

本项目不依赖 Gradle，用系统工具链即可出包（已验证于 Android 15/17 设备）。

需要：

- JDK 17+（`javac`）
- Android SDK：`aapt2`、`d8`、`apksigner`（build-tools 34/35）
- `android.jar`（platforms/android-35）
- `python3`（资源对齐脚本）
- `keytool`（签名）

步骤：

```bash
# 1. 生成/更新图标（可选，已生成）
python3 scripts/make_icon.py

# 2. 一键构建并签名
bash scripts/build_local.sh

# 产物：dist/tz-switch-1.4.2.apk
```

`scripts/build_local.sh` 内的路径请按本机环境修改：
`BT`（build-tools）、`AJ`（android.jar）、`KEYSTORE`。

首次运行会自动生成签名密钥库 `scripts/tzswitch-fix.jks`（alias `tzswitch`）。

## 版本

- versionName：1.4.2
- versionCode：175
- minSdk 24 / targetSdk 35

## 说明

- 修改系统时区属于系统级操作，等价于系统设置中手动改时区；
- Shizuku 通道需要用户主动授权；Root 通道需要用户主动允许 su；
- 应用不会修改任何未授权的系统设置。

## 许可证

[MIT](LICENSE)

---

## TZ Switch · Time Zone Switcher

Quickly switch the Android system time zone — no root required.

- Auto switch by network IP location
- Manual switch via home cards, persistent notification actions, or QS tile
- Timed detection / countdown auto-restore
- Custom theme colors, 6 UI languages, adaptive icon with 8 accent variants
- Pure Java, self-drawn UI, no Gradle required

Build with `bash scripts/build_local.sh` (see above).
