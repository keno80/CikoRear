# ENGINE_PROTOCOL — 核实后的 Folia 背屏引擎接口契约

来源：`Folia背屏-0.7.2.apk`（`app/src/main/assets/engine/`，1992 个文件）。
以下每一条都从引擎实际代码读出，标注了 `file:line`，不确定的地方标为「未验证」。
所有时间单位统一为**秒（double / float）**，只有 `settings.offsetMs` 是毫秒。

---

## 0. 宿主形态

引擎是一个纯前端 SPA，Android 侧只需一个 `WebView` 加载入口页：

| 入口 | 说明 |
| --- | --- |
| `engine/index.html` | 正式入口（APK 内通过 `https://folia.local/index.html` 加载）。`body` 里只有 `<div id="root">` + `<script type="module" src="./rear.js">` |
| `engine/stage.html` | 与 `index.html` 内容一致的副本，供 `viewport.js` 包裹层用 |
| `engine/rear-lyrics.html` | 旧版 PWA 入口（`/assets/rearLyrics-*.js`，绝对路径），**不要用** |

页面结构约束：

- `index.html:12-13` 只有在没有 `?parameters` / `?background` 查询参数时才把
  `document.documentElement.dataset.foliaSurface` 设为 `rear-lyrics-panel`。
  **背屏必须走无参数 URL**，否则 `updateRearLayout()` 会直接 `return false`（`rear-typography.js:36`），
  所有字号 / 阅读框计算失效。
- CSP 已在 `index.html:6` 写死：`default-src 'self' data: blob:`，`img-src` 允许 `data:` / `blob:`。
  封面用 `data:` URL 或 `blob:` URL 都可以，`http(s):` 不行。
- `index.html:26` 会把 `window.devicePixelRatio` 覆写为常量 `1`，Canvas 像素 = 物理像素。
- 就绪信号：`rear.js:283` 在渲染根节点后回调 `FoliaBridge.boot(json)`；
  `rear.js:137` / `:239` 在首帧画完后回调 `FoliaBridge.ready(styles)`。
  宿主应等 `ready` 再显示 WebView（原生侧 `#Folia renderer did not become ready` 就是这个判据）。

---

## 1. `window.FoliaRender`

`rear.js:58-64`，共 4 个方法：

```js
window.FoliaRender = {
  accept(value) {},   // 推一帧完整状态（最重要的接口）
  power(value) {},    // true = 亮屏/活动，false = 息屏/空闲
  controls(value) {}, // 控制条玻璃层的位置/可见性
  registry() { return { styles: [...], backgrounds: [...] } },
  inspect() { /* 调试用，返回当前行/布局快照 */ },
};
```

### 1.1 `FoliaRender.accept(payload)`

`accept` = `snapshot = stableSnapshot(value)`（`rear.js:59`）。
`stableSnapshot` 展开方式是 **浅合并** `{...snapshot, ...value}`（`rear.js:50`），因此：

- 顶层字段可以增量推送，但 `track` / `settings` 是**整对象替换**，必须每次全量给。
- 首次调用**必须同时带 `track` 和 `settings`**：`rear.js:59` 无保护地读
  `snapshot.settings.fps` / `snapshot.settings.aod` / `snapshot.settings.offsetMs`，
  `settings` 缺失会直接抛异常。

```jsonc
{
  "revision": 1024,            // number|string，任意单调值；仅用于 React 去重（rear.js:99）
  "playing": true,             // boolean，必须
  "position": 42.317,          // number，秒，必须
  "speed": 1.0,                // number，倍速，缺省按 1（playback-clock.js:6）
  "sentAt": 1765000000123,     // number，毫秒时间戳（Date.now()），必须
  "clockRevision": 7,          // 任意值；变化即强制对齐时钟（playback-clock.js:9）
  "connected": true,           // boolean，仅用于空状态文案（rear.js:170）
  "demo": false,               // boolean，true 时右下角显示「演示歌词」（rear.js:172）
  "track":  { /* 见 1.2 */ },
  "settings": { /* 见 1.3 */ }
}
```

**`sentAt` 的作用（必须正确）**：`playback-clock.js:7` 用
`position + (Date.now() - sentAt) / 1000 * speed` 做墙钟外推，再和本地上次锚点比较，
差值 > 0.75s 就硬吸附。`sentAt` 传 0 或省略会按 `sentAt = wall` 处理（回退成不外推）。
建议：**采样播放位置的瞬间取 `Date.now()`**，不要复用上一帧的时间戳。

**`clockRevision`**：同一首歌里只要 seek / 恢复播放改变了位置，就必须递增，否则
0.75s 以内的漂移不会被纠正（引擎会追平但需要时间）。

### 1.2 `track`

```jsonc
{
  "id": "netease:1234567",   // string，必填。渲染器随机种子兼缓存 key（rear.js:162）
  "title": "曲名",            // string，必填
  "artist": "歌手",           // string|null
  "duration": 253.4,         // number，秒，**可选/仅供参考**。
                             // playback-clock.js:21 明确要求它不得用于截断进度流
  "cover": "data:image/jpeg;base64,...", // string|null，封面 URL（data:/blob:）
  "liveText": false,         // boolean，可选。true = 纯文本滚动字幕，words 全被丢弃
  "lines": [ /* 见 1.2.1 */ ]
}
```

`liveText: true` 时（`presentation.js:7-11`）引擎把所有字都保留、`words` 置空，
不做逐字时间轴；若 `lines` 为空且 `liveText` 为真，则直接把 `title` 当整句显示（`rear.js:148-150`）。

#### 1.2.1 `lines[]`（逐行歌词）

```jsonc
{
  "startTime": 12.34,        // number，秒，行开始
  "endTime": 18.02,          // number，秒，行结束（必须 >= startTime）
  "fullText": "整行文本",     // string，必填。所有渲染器都读这个字段
  "words": [ /* 见 1.2.2 */ ],
  "translation": "译文",      // string，可选（逐字/逐行翻译）
  "romanization": "romaji",  // string，可选
  "sentenceTimed": false,    // boolean，可选。true = 只有整行时间、没有逐字时间
  "metadata": false,         // boolean，可选。true = 引擎自己合成的标题/尾奏伪行
  "noLyrics": false,         // boolean，可选。纯音乐占位行
  "agentId": "..."           // string，可选，来源标记
}
```

硬校验（引擎自带的歌词校验器，`assets/bootstrap-i1KT7pw4.js` 内 `p0`/`f0`）：
`fullText` 为 string、`startTime`/`endTime` 为有限 number、`words` 必须是数组且每个元素
都是 `{text:string, startTime:number, endTime:number}`。**数组顺序必须是时间升序**，
`findLine()` 用二分查找（`rear.js:71`），乱序会直接错行。

`endTime` 缺失/为 0 的退化处理：`presentation.js:23` 用
`Math.max(last.endTime, last.words.at(-1).endTime)` 兜底；整轨末行之后超过 0.35s 判为 `outro`（`rear.js:76-77`）。

#### 1.2.2 `words[]`（逐字/逐词）

```jsonc
{ "text": "逐", "startTime": 12.34, "endTime": 12.51 }
```

- **字段只有这三个**：`text` / `startTime` / `endTime`。没有 `duration`、没有 `index`、没有 `highlight`。
  校验器 `f0` 就是按这三个字段判定，多写字段会被忽略，少写会判定整行不合法。
- **单位是秒**（与 `startTime`/`endTime` 一致），不是毫秒。
  证据：`presentation.js:15` 生成 `{startTime:0,endTime:.05}`；`:29` 用 `-.04`；
  `rear.js:218` 用 `Math.max(.04, end-start)` 做最小跨度。
- `text` 可以是一个字、一个词或一段（英文按单词、中文按字都行）。
  `diorama` 风格会再把每个 word 按字素拆开（`presentation.js:30`）。
- 若整行只有一个 word 且覆盖整行，即等价于「整行时间」；
  `sentenceTimed: true` 的 5 种风格（`claddagh` / `partita` / `tempera` / `hanabi` / `lumiere`）
  会忽略传入的逐字时间、按字素均分整行（`presentation.js:28`）。
- `fume` 风格会把整行压成一个 `words[0]`（`presentation.js:29`），这是引擎内部行为，不影响输入。

### 1.3 `settings`

```jsonc
{
  "style": "fume",              // string，15 种之一（见 §2）。缺省 'fume'（rear.js:122）
  "background": "common",       // string，6 种之一（见 §3）。缺省 'common'
  "backgroundVersion": "17",    // string|number，可选。自定义背景的缓存版本号
  "backgroundDataUrl": "data:image/jpeg;base64,...", // string，可选，仅 background='url' 用
  "fps": 30,                    // number，写入 window.foliaFrameRate，缺省 30（rear.js:59）
  "aod": false,                 // boolean，息屏模式：隐藏控制条、降低动效（rear.js:59/121）
  "offsetMs": 0,                // number，毫秒，歌词偏移。**必填**，见下方警告
  "textScale": 1.0,             // number，字号倍数。**必填**，见下方警告
  "reducedMotion": false,       // boolean，静态模式（渲染器与背景都停动效）
  "nativeControls": false,      // boolean，true = 隐藏引擎内置播放控制（由宿主自己画）
  "tunings": {                  // object，可选，按风格覆盖参数
    "fume": { /* 该风格的调参项 */ }
  },
  "readingBox": { "left": 0.06, "top": 0.18, "right": 1.0, "bottom": 0.86 } // 归一化 0..1
}
```

**两个必填陷阱**（这两处没有默认值，缺了会产生 `NaN`，界面整体错乱）：

- `offsetMs`：`rear.js:97` / `:109` 直接算 `raw + settings.offsetMs / 1000`。
  缺失 → `NaN` → 时钟变 `NaN` → 全部行判定失败。
- `textScale`：`rear.js:159` 直接透传给 `scaleFor(style, text, config.textScale)`
  （`rear-typography.js:187-193`），缺失 → 字号 `NaN`。
  （`lumiereHero` 内部有 `??1`（`rear-typography.js:235`），但这只是单点兜底。）

`readingBox` 语义（`rear-typography.js:42-49`）：

- 归一化到 `[0,1]`，基准是 **CSS viewport**（已被 `FoliaViewport.resize` 约束成物理面板宽度）。
- `left/right` 决定正文列宽；`left` 还会被 `*0.88` 内缩（`rear-typography.js:46`）。
- `top` 取 `max(safe.top*h, min(h*0.212, min(w,h)*0.212))`，`bottom` 取
  `min(safe.bottom*h, h - min(w,h)*0.154)` —— 即相机带区域的留白是强制的，
  `readingBox` 只能让它更大，不能更小。
- 缺省 `{left:0,top:0,right:1,bottom:1}`。

`tunings` 是 `{ [styleId]: { ...参数 } }`，与引擎内置默认值做**一层**浅合并
（`rear.js:124`），未知 key 会被渲染器忽略；改变 `tunings` 会让布局缓存失效并重新规划
（`rear-typography.js:58`）。背景 / 封面相关的 `backgroundVersion` 变化同样会重载背景图。

### 1.4 `FoliaRender.power(on)`

`rear.js:60`：

```js
power(value){ if(active===value) return; active=value; dispatchEvent('folia-power',{detail:value}) }
```

- `false` → 停止 RAF 循环、清空控制条、`aod` 样式生效（`rear.js:103/121`）。
- 初始值是 `true`（`rear.js:29`），**宿主息屏时必须显式 `power(false)`**，否则引擎持续空转。
- 幂等：重复传相同值不会重复派发事件。

### 1.5 `FoliaRender.controls(obj)`

`rear.js:231-235`（`ControlGlass`）：

```jsonc
{ "visible": true, "left": 0.12, "top": 0.70, "width": 0.76, "height": 0.18 }
```

四个几何字段是**归一化 0..1 的比例**，引擎内部乘 100 变成 `left/top/width/height` 百分比
（`rear.js:234`）。这是给「原生控制条」预留的玻璃底板，和 `settings.nativeControls` 配对使用：
`nativeControls = true` + `controls({visible, ...})` = 原生按钮画在引擎的背景板上。

### 1.6 `FoliaRender.registry()`

`rear.js:62` 返回 `{ styles: [...15], backgrounds: [...6] }`，同时 `rear.js:283` 在启动时以
`FoliaBridge.boot(JSON.stringify(...))` 主动上报一次。可用于宿主自检协议版本。

---

## 2. 15 种 style ID（不是 18 种）

引擎启动时会**硬校验**风格注册表完整性，缺一个或名字不符就 `throw Error('Folia engine registry is incomplete')`（`rear.js:19-21`）。
实际清单（与 `engine-manifest.json:4-20` 的 `modeIds` 完全一致）：

```
cadenza
claddagh
classic
diorama
fume
hanabi
lumiere
monet
nebbia
partita
pendolo
sonnet
still
tempera
tilt
```

> 任务书里写的「18 种 style」与实测不符：0.7.2 实际是 **15 种**。
> 上游 16 种里 `cappella` 被显式过滤掉（`rear.js:18`），`machi` 被移除
> （`engine-manifest.json:56-58`），`nebbia` 是额外加入的（`engine-manifest.json:50-55`）。

布局策略映射（`rear-typography.js:15-20`，可用于判断哪些风格自己排字号）：

| style | 策略 |
| --- | --- |
| `classic` | `word-flow` |
| `cadenza` | `composition` |
| `partita` | `composed-rows` |
| `fume` / `diorama` / `sonnet` / `lumiere` / `hanabi` / `nebbia` | `original-motion`（沿用上游原动效） |
| `claddagh` | `orbit` |
| `tilt` | `tilted-rows` |
| `monet` | `lyric-rail` |
| `pendolo` | `clockwork` |
| `tempera` | `painting` |
| `still` | `reading` |

## 3. 6 种 background ID

`assets/registry-B9L3VfMo.js`（注册表导出 `entries`，按 `order` 排序）：

| background | order | 说明 |
| --- | --- | --- |
| `common` | 10 | 纯色背景（`theme.backgroundColor`） |
| `monet` | 20 | 封面取色流体背景（`rear.js:247` 特殊分支） |
| `nomand` | 30 | 上游动态背景 |
| `latent` | 35 | 上游动态背景（`backgroundFor` 的兜底项） |
| `url` | 40 | 自定义图片；优先 `settings.backgroundDataUrl`，其次 `folia-music-bg` 注入的 data URL（`rear.js:248-252`） |
| `sora` | 50 | 上游动态背景 |

特殊行为：`style === 'nebbia'` 且 `tunings.nebbia.behind !== 'backdrop'` 时整个背景层被跳过（`rear.js:246`）。

---

## 4. `window.FoliaViewport.resize(w, h)`

`index.html:16-21`：

```js
window.FoliaViewport = {
  resize(width, height) {
    // 设置 meta viewport content = `width=<round(w)>,user-scalable=no`
    // 并记录 window.__foliaPhysicalPanel = {width, height}
  }
};
```

- 参数是**物理面板像素**（背屏真实分辨率），不是 dp。
- 启动时自动调用一次：`native = JSON.parse(FoliaBridge.viewport())`，取不到就回退到
  `innerWidth * visualViewport.scale * devicePixelRatio`（`index.html:15-24`）。
- 之所以要这样：引擎以 Canvas 像素 == 物理像素工作，并强制 `devicePixelRatio = 1`。
  宿主旋转屏幕 / 改变 WebView 尺寸时必须主动调 `resize(w, h)`，否则排版按旧尺寸渲染。
- 带 `?parameters` 查询参数时 `resize` 是空操作。

---

## 5. `window.FoliaBridge`（宿主必须注入的回调）

引擎侧调用点：`rear.js:22`

```js
const notify = (method, ...args) =>
  (window.FoliaBridge ?? window.parent.FoliaBridge)?.[method]?.(...args);
```

宿主注入时机：**必须在 `rear.js` 执行前**（`addJavascriptInterface` 或
`WebView.evaluateJavascript` 前置脚本都行）。`rear.js` 是 ES module，会把 `boot` 推迟到首帧
之后，但只要 `ready` 之前注入成功即可。

| 方法 | 参数 | 触发时机 | 引擎位置 |
| --- | --- | --- | --- |
| `viewport()` | 无 | 页面初始化时同步调用 | `index.html:15` |
| `boot(json)` | JSON 字符串：`{"styles":[...],"backgrounds":[...]}` | 渲染根节点后 | `rear.js:283` |
| `ready(styles)` | 逗号分隔风格串，如 `"cadenza,claddagh,..."` | 首帧真正画出内容 | `rear.js:137`、`:239` |
| `error(message)` | 字符串（含 stack） | 渲染异常 / 600 帧内没画出 | `rear.js:23-24`、`:141`、`:82` |
| `control(action, value)` | `action ∈ {previous, play, pause, next}`，`value` 缺省 0 | 用户点击引擎内置按钮 | `rear.js:70`、`:174-176` |
| `tuning(json)` | JSON 字符串：完整 `tunings` 映射 | 参数面板调参 | `rear.js:268`、`:271` |
| `parameters()` | 无 | 引擎内的可选宿主钩子 | `folia-de1V1jjd.js` 等引用 |

返回值契约：

- `viewport()` **返回 JSON 字符串**，不是对象：`{"width":976,"height":596}`。
  解析失败（异常 / `null`）会静默回退到视觉视口计算。
- 其余方法返回值被忽略，宿主可以返回 `undefined`。

参考实现（0.7.2 里自带的 Web 兜底版，见 dex 中 `Folia Theme Host` 的注入脚本）：

```js
window.FoliaBridge = {
  viewport() { return JSON.stringify({width: Math.round(innerWidth), height: Math.round(innerHeight)}); },
  ready() {},
  control(a, v) { parent.postMessage({type:'folia-control', action:a, value:v}, origin); },
  error(m) { console.error('[CikoRear]', m); },
  parameters() {}
};
```

---

## 6. postMessage 协议（无 JS 接口时的备选通道）

如果宿主更愿意用 `postMessage` 而不是 JS 接口，`rear.js:65` 接受这几种消息：

```js
window.addEventListener('message', e => {
  if (e.origin !== location.origin || e.source !== window.parent) return;  // 双重校验
  e.data.type === 'folia-state'    -> FoliaRender.accept(e.data.value)
  e.data.type === 'folia-active'   -> FoliaRender.power(e.data.value)
  e.data.type === 'folia-controls' -> FoliaRender.controls(e.data.value)
  e.data.type === 'folia-music-bg' -> window.__foliaMusicBgData = e.data.value (string)
});
```

约束：**必须真的有父 frame**，且 `e.origin === location.origin`、`e.source === window.parent`。
直接加载 `index.html` 时没有父 frame，这条通道不可用 —— 所以主路径应该是
`evaluateJavascript("window.FoliaRender.accept(...)")`。

引擎 → 宿主方向还有一条独立消息：`rear.js:66`
`window.parent.postMessage({type:'folia-boot'}, location.origin)`，用于通知父层「可以开始推状态了」。

`window.__foliaMusicBgData` / `folia-music-bg` 是自定义背景图的旁路通道，
给 `background: 'url'` 的图源用（`rear.js:65`、`:244-245`）。

---

## 7. 实现检查清单（下一阶段直接照抄）

1. `settings` 每次都给全，`offsetMs` / `textScale` 必须显式给数字。
2. `track.lines` 按 `startTime` 升序；每行 `words` 是 `{text,startTime,endTime}`（秒）。
3. 每次 `accept` 都带新的 `sentAt = Date.now()`；seek 时递增 `clockRevision`。
4. 封面 / 背景用 `data:` 或 `blob:` URL；CSP 不允许 `http(s):`。
5. URL 里不要加 `?parameters` / `?background`，否则 `rear-lyrics-panel` 布局不生效。
6. 息屏发 `power(false)`，亮屏发 `power(true)`；播放暂停只改 `playing`，不要改 `power`。
7. 原生按钮用 `settings.nativeControls = true` + `controls({visible,...})` 预留底板。
8. 设备转向 / 面板尺寸变化时调 `FoliaViewport.resize(w, h)`（物理像素）。
9. 载入后等 `FoliaBridge.ready(styles)` 再显示，超时用 `error` 里给的信息定位。

---

## 8. 证据索引

| 主题 | 位置 |
| --- | --- |
| `FoliaRender` 全量定义 | `app/src/main/assets/engine/rear.js:58-64` |
| `accept` 内部（fps/aod/offset） | `rear.js:59`、`:97`、`:109` |
| `power` / `controls` | `rear.js:60-61`、`:231-235` |
| `registry` / `inspect` | `rear.js:62-63` |
| 15 种风格硬校验 | `rear.js:18-21` |
| 注册表清单 | `engine-manifest.json:4-20` |
| 行/字字段校验器 | `assets/bootstrap-i1KT7pw4.js`（`f0` / `p0`） |
| 行变形（sentenceTimed/fume/diorama） | `presentation.js:13-31` |
| 时钟外推（sentAt/speed/clockRevision） | `playback-clock.js:4-13` |
| 阅读框与字号 | `rear-typography.js:34-62`、`:187-193` |
| `FoliaViewport.resize` | `index.html:12-27` |
| `postMessage` 入口 | `rear.js:65-66` |
| 6 种背景注册表 | `assets/registry-B9L3VfMo.js`（`mode` + `order`） |
