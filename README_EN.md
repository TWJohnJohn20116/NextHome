<p align="center">
  <img src="assets/icon.png" alt="NextHome Logo" width="220" />
</p>

<h1 align="center">NextHome</h1>

<p align="center">
  <b>Next-Generation Dual-Platform Visual Home Plugin for Paper / Folia 1.21.4+ / 26.2 (Java 21+)</b><br>
  Featuring Minecraft Official Native Dialog Screens, Bedrock Cumulus Native Forms, Folia Regionized Multithreading, HuskHomes Seamless Database Migration, and Smart Auto-detect i18n
</p>

<p align="center">
  <a href="README.md">繁體中文</a> •
  <a href="README_zh_CN.md">简体中文</a> •
  <a href="README_EN.md"><b>English</b></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Paper%20%7C%20Folia-brightgreen.svg" alt="Platform" />
  <img src="https://img.shields.io/badge/Minecraft-1.21.4+%20%7C%2026.2+-orange.svg" alt="Minecraft Version" />
  <img src="https://img.shields.io/badge/Bedrock-Geyser%20%26%20Floodgate-blue.svg" alt="Bedrock Support" />
  <img src="https://img.shields.io/badge/Java-21+%20%7C%2025-red.svg" alt="Java Version" />
  <img src="https://img.shields.io/badge/License-MIT-green.svg" alt="License" />
</p>

---

## ✨ Features

- 🖥️ **Dual-Platform Native UI**:
  - **Java Edition (Paper / Folia 26.2+)**:
    - **Native Dialog Screens**: Modern client dialog screens featuring home list, management buttons, and confirmation dialogs.
    - **54-Slot Visual Chest GUI**: Smooth fallback on older versions with left-click teleport, right-click manage, Shift-click/Q quick delete, custom icon picker.
  - **Bedrock Edition (Geyser / Floodgate)**:
    - Native Cumulus forms (`SimpleForm`, `CustomForm`, `ModalForm`) for seamless mobile/console experiences.
- ⚡ **Folia Native Regionized Multithreading**:
  - Full compatibility using `player.teleportAsync(location)` and `player.getScheduler()`.
- 💾 **Async SQLite Storage**:
  - High performance WAL mode with thread-safe in-memory caching.
- 🔄 **HuskHomes Database Migrator**:
  - Instant one-click migration from `HuskHomesData.db` via `/nexthome import huskhomes`.
- 🛡️ **Warmup & Safe Landing Algorithm**:
  - 3-second warmup countdown with particle rings and movement/damage cancellation.
  - Spiral search algorithm for safe landing spots to avoid lava, void, and suffocation.
- 👑 **Flexible Limits (0 = Unlimited)**:
  - LuckPerms and permission node limits (`nexthome.max.<number>`, `nexthome.max.0`, `nexthome.max.unlimited`).
- 🌐 **Smart Auto-detect i18n**:
  - MiniMessage formatting with automatic client locale detection (`zh_TW`, `zh_CN`, `en_US`).

---

## 🎮 Commands & Permissions

| Command | Description | Default Permission |
| :--- | :--- | :--- |
| `/home [name]` | Open home GUI or teleport to home | `nexthome.use` (Player default) |
| `/sethome [name]` | Create/update home at current position | `nexthome.use` (Player default) |
| `/delhome [name]` | Delete a home | `nexthome.use` (Player default) |
| `/homes` | Alias for `/home` | `nexthome.use` (Player default) |
| `/nexthome import huskhomes [path]` | Import data from HuskHomes database | `nexthome.admin` (OP) |
| `/nexthome reload` | Reload configuration, languages, and cache | `nexthome.admin` (OP) |
| `/nexthome list <player>` | List player homes | `nexthome.admin` (OP) |
| `/nexthome delete <player> <home>` | Force delete a player home | `nexthome.admin` (OP) |
| `/nexthome tp <player> <home>` | Force teleport to a player home | `nexthome.admin` (OP) |

---

## 📄 License

This project is open-sourced under the [MIT License](LICENSE).
