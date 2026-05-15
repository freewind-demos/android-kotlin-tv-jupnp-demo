# android-kotlin-tv-jupnp-demo

Android Kotlin Demo。把设备暴露成局域网内 `DLNA/UPnP MediaRenderer`，可接收控制端下发的媒体 URL，再用 Media3 播放。

## 能做

- 作为 `MediaRenderer` 被发现
- 支持 `SetAVTransportURI`
- 支持 `Play / Pause / Stop / Seek`
- 支持 `RenderingControl` 音量/静音
- 支持本机 `ACTION_VIEW` / `ACTION_SEND` 打开媒体 URL

## 不能做

- 不支持 AirPlay
- 不支持 Chromecast Cast 协议
- 不支持 屏幕镜像/投屏镜像
- 不保证所有私有 DLNA sender 兼容

## 运行

```bash
export ANDROID_HOME=/Users/peng.li/Library/Android/sdk
export ANDROID_SDK_ROOT=/Users/peng.li/Library/Android/sdk
./gradlew :app:assembleDebug
```

安装后，保持 App 前台、设备连同一 Wi‑Fi。

## 测试

可用任意支持 DLNA/UPnP 的控制端：

- BubbleUPnP
- VLC 某些版本
- foobar2000 UPnP 插件
- Windows/电视盒子上的 DLNA Controller

控制端看到设备名 `Freewind jUPnP Renderer` 后，选择媒体 URL 推送即可。

## 结构

- `domain/store`：内存态
- `domain/handler`：业务编排
- `infra/system/player`：Media3 播放器
- `infra/system/upnp`：jUPnP renderer service
- `MainActivity`：薄 UI / 入口

## 已知限制

- 依赖局域网组播；部分路由器/厂商 ROM 会拦 SSDP
- 当前未做前台通知保活，退后台后发现性可能下降
- 只处理单实例 `InstanceID=0`
