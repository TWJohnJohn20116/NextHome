<p align="center">
  <img src="assets/icon.png" alt="NextHome Logo" width="220" />
</p>

<h1 align="center">NextHome</h1>

<p align="center">
  <b>專為 Paper / Folia 1.21.4+ / 26.2 (Java 21+) 設計的下一代雙端視覺化家園插件</b><br>
  結合 Minecraft 官方原生對話框 (Paper Native Dialog)、基岩版 (Geyser-Floodgate) 原生表單、Folia 多線程分區調度、HuskHomes 一鍵數據遷移與客戶端語系智慧自動匹配
</p>

<p align="center">
  <a href="README.md"><b>繁體中文</b></a> •
  <a href="README_zh_CN.md">简体中文</a> •
  <a href="README_EN.md">English</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Paper%20%7C%20Folia-brightgreen.svg" alt="Platform" />
  <img src="https://img.shields.io/badge/Minecraft-1.21.4+%20%7C%2026.2+-orange.svg" alt="Minecraft Version" />
  <img src="https://img.shields.io/badge/Bedrock-Geyser%20%26%20Floodgate-blue.svg" alt="Bedrock Support" />
  <img src="https://img.shields.io/badge/Java-21+%20%7C%2025-red.svg" alt="Java Version" />
  <img src="https://img.shields.io/badge/License-MIT-green.svg" alt="License" />
</p>

---

## ✨ 核心特性

- 🖥️ **雙端原生介面分流 (Dual-Platform Native UI)**：
  - **Java 版 (Paper / Folia 26.2+)**：
    - **Native Dialog Screens**：支援 Minecraft 官方最新原生 Dialog 視窗，提供直覺的按鈕清單（傳送、管理、刪除）與二次確認對話框。
    - **54 格箱子 GUI**：舊版或傳統模式下無縫回退至箱子 GUI，支援左鍵立即傳送、右鍵管理、Shift+左鍵/按 Q 快速刪除、自訂圖標選擇器。
  - **基岩版 (Bedrock Edition / Geyser / Floodgate)**：
    - 原生 Cumulus 表單（清單表單、設定輸入表單、二次刪除確認表單），操作流暢無違和感。
- ⚡ **Folia 多線程原生相容 (Regionized Multithreading)**：
  - 嚴格遵循 Folia 異步調度規範，使用 `player.teleportAsync(location)` 與實體排程器 (`player.getScheduler()`)，避免任何主線程阻塞。
- 💾 **高效非同步 SQLite 儲存**：
  - 啟用 SQLite WAL 高性能模式與索引優化，數據讀寫全非同步並具備記憶體快取。
- 🔄 **HuskHomes 一鍵無縫遷移**：
  - 內建專用遷移器，一鍵將 `HuskHomesData.db` 資料庫數據自動轉換為 NextHome 格式並匯入。
- 🛡️ **安全傳送與詠唱防護機制**：
  - 3 秒詠唱倒數（ActionBar 即時顯示），移動超過 0.5 格或受到傷害自動取消。
  - 智能螺旋安全著陸演算法（防止窒息、岩漿、掉落虛空，自動尋找安全地面）。
- 👑 **靈活家園上限 (支援 0 = 無限)**：
  - 支援 LuckPerms 動態權限節點 `nexthome.max.<數量>`（例如 `nexthome.max.5`、`nexthome.max.0` 或 `nexthome.max.unlimited` 享有無限家園）。
- 🌐 **MiniMessage 多語系智慧適配 (i18n)**：
  - 內建 `zh_TW`（繁體中文）、`zh_CN`（簡體中文）、`en_US`（英文）。
  - `language: auto` 模式下自動識別客戶端語言並即時切換。

---

## 🎮 指令與權限

| 指令 | 說明 | 預設權限 |
| :--- | :--- | :--- |
| `/home [名稱]` | 開啟視覺化家園選單或傳送至指定家園 | `nexthome.use` (玩家預設) |
| `/sethome [名稱]` | 在當前位置建立或更新家園 (基岩版無參數彈出表單) | `nexthome.use` (玩家預設) |
| `/delhome [名稱]` | 刪除指定家園 (無參數開啟介面) | `nexthome.use` (玩家預設) |
| `/homes` | `/home` 的快捷別名，開啟家園清單 | `nexthome.use` (玩家預設) |
| `/nexthome import huskhomes [路徑]` | 從 HuskHomes (`HuskHomesData.db`) 一鍵匯入所有玩家家園數據 | `nexthome.admin` (OP) |
| `/nexthome reload` | 重新載入設定檔、語言檔與快取 | `nexthome.admin` (OP) |
| `/nexthome list <玩家>` | 查詢指定玩家的家園列表 | `nexthome.admin` (OP) |
| `/nexthome delete <玩家> <家園>` | 強制刪除指定玩家的家園 | `nexthome.admin` (OP) |
| `/nexthome tp <玩家> <家園>` | 強制傳送至指定玩家的家園 | `nexthome.admin` (OP) |

### 權限節點列表

| 權限節點 | 說明 | 預設擁有者 |
| :--- | :--- | :--- |
| `nexthome.use` | 允許使用基礎家園指令與介面 | 所有玩家 |
| `nexthome.admin` | 允許使用管理員指令與管理他人數據 | OP |
| `nexthome.bypass.cooldown` | 略過傳送冷卻時間 | OP |
| `nexthome.bypass.warmup` | 略過傳送詠唱時間（立即傳送） | OP |
| `nexthome.bypass.limit` | 略過家園數量上限（無限家園） | OP |
| `nexthome.max.<數量>` | 自訂該玩家的最大家園數量 (`0` 代表無限) | 無 |

---

## 📦 安裝與配置

1. 將編譯出的 `NextHome-1.0.0.jar` 放入伺服器的 `plugins/` 目錄。
2. （選用）若需基岩版原生表單支援，請安裝 `Geyser-Spigot` 與 `Floodgate`。
3. （選用）若需動態權限上限，請安裝 `LuckPerms`。
4. 啟動伺服器，插件會自動產生 `config.yml` 與語言檔。

### 從 HuskHomes 遷移數據

只需在伺服器後台或遊戲中執行：
```bash
/nexthome import huskhomes [檔案路徑]
```
若已將 `HuskHomesData.db` 放至 `plugins/NextHome/` 目錄下，直接執行 `/nexthome import huskhomes` 即可一鍵自動轉換。

---

## 🔨 建置原始碼

本專案採用 **Gradle** 與 **Java 21+ / 25** 進行建置：

```bash
# 複製儲存庫
git clone https://github.com/TWJohnJohn20116/NextHome.git
cd NextHome

# 執行測試與編譯
./gradlew build
```
產出的 Jar 檔案將位於 `build/libs/NextHome-1.0.0.jar`。

---

## 📄 授權條款

本專案採用 [MIT License](LICENSE) 授權開源。
