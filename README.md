# vivo 相机 4K 动态照片 Hook（实验性）

> ⚠️ **这是一个“可能没什么用”的实验项目。**
> 目的不是提供一个可用的 4K LIVE 功能，而是把分析过程和实现思路留个参考：
> 如果你也想研究 vivo 相机的能力判定，这里有一条完整的链路可以照着走。

## 背景

vivo 相机有"动态照片"（Live Photo），本机最高只有 **2K**，想试试能不能开到 **4K**。

通过分析相机应用（`VivoCamera.apk`）的字节码，找到判定链：

```java
// LivePhotoAddition.isLivePhoto4KOn()
boolean on = FeatureConfig.instance
        .isSupportLiveSpecs(moduleId, isFront)   // 返回 List，必须包含 "2"
        .contains("2")
        && "2".equals(setting("pre_camera_live_photo_ui_state"));
```

- 能力闸门：`FeatureConfig_meat_<代号>.isSupportLiveSpecs()`
  扫描全部 205 个机型配置，**只有 `PD2454` 声明了 `["1","2"]`**（"1"=2K，"2"=4K）
- 用户状态：设置键 `pre_camera_live_photo_ui_state`，`1`=2K、`2`=4K
- 兜底：代码里存在 `downgradeLivePhoto4KTo2KOverride`（"4K -> 2K (persistent)"），
  运行时会检测实际能力并把 4K 主动降级成 2K 并持久化

实测：切换到 `PD2454` 并把状态改成 `2` 后，界面仍显示 2K，prefs 里的值被自动改回 `1`
——说明 App 自己否决了 4K，不是 UI 没刷新。

## 本模块做了什么

LSPosed 模块，hook 两处：

1. `com.android.camera.setting.SettingDependManager.isLive4kOn()` → 强制返回 `true`
2. `com.android.camera.setting.SettingManager.getSettingValueFromKey(...)`
   读取 `pre_camera_live_photo_ui_state` 时 → 强制返回 `"2"`

## 状态

- 模块能编译、能安装、能被 LSPosed 加载
- **未验证有效**：按分析，即使 hook 成功，底层大概率没有 4K 动态照片的采集/编码通路，
  结果可能是黑屏、拍摄失败，或者仍被降级回 2K
- 如果你只是想"能用"，这个项目帮不上忙；如果想研究类似的能力开关，可以参考这里的做法

## 构建

需要 Android SDK（`android.jar`）与 build-tools（`d8`、`apksigner`）。

```bash
ANDROID_JAR=/path/to/android.jar \
BUILD_TOOLS=/path/to/build-tools \
bash build.sh
# 产物: build/cam4k.apk
```

## 安装

1. 安装 APK（需要 LSPosed）
2. LSPosed 管理器里启用「Cam4K Hook」，作用域勾选 **相机**（com.android.camera）
3. 强制停止相机后重新打开

## 免责声明

本项目仅供个人学习与技术研究，属于实验性代码，**不保证任何效果**。
修改系统属性、Hook 相机应用可能导致相机异常、黑屏或功能失效，请自行承担风险；
发现问题可通过禁用模块并重启相机恢复。本项目与 vivo 官方无关，
未包含或分发任何厂商私有代码或资源。

## 许可

GPL-3.0
