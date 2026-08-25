<p align="center">
  <img src="assets/icon.png" alt="NextHome Logo" width="220" />
</p>

<h1 align="center">NextHome</h1>

<p align="center">
  <b>专为 Paper / Folia 1.21.4+ / 26.2 (Java 21+) 设计的下一代双端可视化家园插件</b><br>
  结合 Minecraft 官方原生对话框 (Paper Native Dialog)、基岩版 (Geyser-Floodgate) 原生表单、Folia 多线程分区调度、HuskHomes 一键数据迁移与客户端语系智能自动匹配
</p>

<p align="center">
  <a href="README.md">繁體中文</a> •
  <a href="README_zh_CN.md"><b>简体中文</b></a> •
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

- 🖥️ **双端原生界面分流 (Dual-Platform Native UI)**：
  - **Java 版 (Paper / Folia 26.2+)**：
    - **Native Dialog Screens**：支持 Minecraft 官方最新原生 Dialog 窗口，提供直观的按钮清单（传送、管理、删除）与二次确认对话框。
    - **54 格箱子 GUI**：旧版或传统模式下无缝回退至箱子 GUI，支持左键立即传送、右键管理、Shift+左键/按 Q 快速删除、自定义图标选择器。
  - **基岩版 (Bedrock Edition / Geyser / Floodgate)**：
    - 原生 Cumulus 表单（清单表单、设置输入表单、二次删除确认表单），操作流畅无违和感。
- ⚡ **Folia 多线程原生兼容 (Regionized Multithreading)**：
  - 严格遵循 Folia 异步调度规范，使用 `player.teleportAsync(location)` 与实体调度器 (`player.getScheduler()`)，避免任何主线程阻塞。
- 💾 **高效异步 SQLite 存储**：
  - 启用 SQLite WAL 高性能模式与索引优化，数据读写全异步并具备内存缓存。
- 🔄 **HuskHomes 一键无缝迁移**：
  - 内置专用迁移器，一键将 `HuskHomesData.db` 数据库数据自动转换为 NextHome 格式并导入。
- 🛡️ **安全传送与咏唱防护机制**：
  - 3 秒咏唱倒计时（ActionBar 实时显示），移动超过 0.5 格或受到伤害自动取消。
  - 智能螺旋安全着陆算法（防止窒息、岩浆、掉落虚空，自动寻找安全地面）。
- 👑 **灵活家园上限 (支持 0 = 无限)**：
  - 支持 LuckPerms 动态权限节点 `nexthome.max.<数量>`（例如 `nexthome.max.5`、`nexthome.max.0` 或 `nexthome.max.unlimited` 享有无限家园）。
- 🌐 **MiniMessage 多语系智能适配 (i18n)**：
  - 内置 `zh_TW`（繁体中文）、`zh_CN`（简体中文）、`en_US`（英文）。
  - `language: auto` 模式下自动识别客户端语言并实时切换。

---

## 🎮 指令与权限

| 指令 | 说明 | 默认权限 |
| :--- | :--- | :--- |
| `/home [名称]` | 开启可视化家园菜单或传送至指定家园 | `nexthome.use` (玩家默认) |
| `/sethome [名称]` | 在当前位置创建或更新家园 (基岩版无参数弹出表单) | `nexthome.use` (玩家默认) |
| `/delhome [名称]` | 删除指定家园 (无参数开启界面) | `nexthome.use` (玩家默认) |
| `/homes` | `/home` 的快捷别名，开启家园清单 | `nexthome.use` (玩家默认) |
| `/nexthome import huskhomes [路径]` | 从 HuskHomes (`HuskHomesData.db`) 一键导入所有玩家家园数据 | `nexthome.admin` (OP) |
| `/nexthome reload` | 重新载入配置文件、语言文件与缓存 | `nexthome.admin` (OP) |
| `/nexthome list <玩家>` | 查询指定玩家的家园列表 | `nexthome.admin` (OP) |
| `/nexthome delete <玩家> <家园>` | 强制删除指定玩家的家园 | `nexthome.admin` (OP) |
| `/nexthome tp <玩家> <家园>` | 强制传送至指定玩家的家园 | `nexthome.admin` (OP) |

---

## 📄 授权协议

本项目采用 [MIT License](LICENSE) 授权开源。
