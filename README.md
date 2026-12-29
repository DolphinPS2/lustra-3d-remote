# Люстра Азкабана (Chandelier of Azkaban) — 3D IR Remote for Feron TM70 / AL5000

[🇷🇺 Русский](#-люстра-азкабана) | [🇬🇧 English](#-chandelier-of-azkaban)

<p align="center">
  <a href="https://github.com/DolphinPS2/lustra-azkabana-remote/releases/download/v2.2/lustra-3d-v2.2-release.apk"><img src="https://img.shields.io/badge/DOWNLOAD-APK_v2.2-0088FF?style=for-the-badge&logo=android&logoColor=white" alt="Download APK"></a>
  <a href="https://github.com/DolphinPS2/lustra-azkabana-remote/releases"><img src="https://img.shields.io/badge/ALL-RELEASES-00C853?style=for-the-badge&logo=github&logoColor=white" alt="Releases"></a>
  <img src="https://img.shields.io/badge/PROTOCOL-NECext_38kHz-FF9800?style=for-the-badge" alt="NECext">
  <img src="https://img.shields.io/badge/LICENSE-MIT-9C27B0?style=for-the-badge" alt="MIT">
</p>

<p align="center">
  <img src="docs/screenshots/screen_azkaban.png" width="320" alt="Люстра Азкабана — 3D ИК-пульт">
</p>

---

## 🇷🇺 Люстра Азкабана

Кастомный 3D ИК-пульт дистанционного управления для светодиодных светильников и люстр **Feron** (полная замена штатного пульта **Feron TM70**, арт. 23367) для смартфонов Android со встроенным ИК-передатчиком (POCO / Xiaomi / Redmi / Huawei / Honor). Вес APK — всего **~27 КБ** (чистый Java 8 + кастомный рендеринг на `Canvas` без внешних библиотек).

### Основные возможности
- **3D-клавиши и живой спектр HSV:** объёмные кнопки с металлическим переливом, виброоткликом и случайными оттенками 360° спектра при каждом нажатии.
- **Стеклянный VFD-дисплей 120 Гц:** радужный градиент статуса и рамки, диагональный блик и таймер обратного отсчёта.
- **🪄 Палочка Гарри и Карта Мародёров:** зажмите кнопку и произнесите заклинание (`Lumos`, `Lumos Maxima`, `Lumos Solem`, `Nox`, `Obscuro`, `Expelliarmus`, `Tempus`). Пароль **«Алохомора»** открывает переливающийся свиток с титрами заклинаний, а произнесение запретного имени запускает **Табу**.
- **⇄ Режим Левша / Правша:** мгновенное зеркальное переключение всех рядов кнопок в правом верхнем углу дисплея с запоминанием выбора.
- **🚨 Стробоскоп и умное встряхивание:** динамический диско-режим и смена тона встряхиванием с сохранением текущей яркости.

### Совместимость и ИК-коды (`NECext`, 38 кГц, адрес `0xA0 0xB7`, LSB first)
- **Модели:** Feron AL5000–AL5560, AL699 и аналоги с ИК-пультом TM70 *(кроме RF-моделей)*.
- **Коды:** `0xE9` Питание · `0xAB` Яркость + · `0xBC` Яркость − · `0xEF` Холодный + · `0xEB` Тёплый + · `0xF5` Ночник/Тон · `0xAC` Макс 100%/Тон · `0xA8` Таймер 30 мин.

---

## 🇬🇧 Chandelier of Azkaban

Custom 3D IR remote control for **Feron** LED ceiling lights and chandeliers (full replacement for the **Feron TM70** remote) on Android devices with an IR blaster (POCO / Xiaomi / Redmi / Huawei / Honor). Built in pure Java 8 + custom `Canvas` graphics with zero dependencies (**~27 KB APK**).

### Key Features
- **3D Metallic UI & Live HSV Spectrum:** tactile 3D buttons with specular sheen, haptic feedback, and dynamic 360° HSV color shifting.
- **120Hz Glass VFD Display:** seamless rainbow gradient border and status text, sapphire glass sweep, and live sleep countdown.
- **🪄 Harry Potter Wand & Marauder Map:** hold the wand button to cast voice spells (`Lumos`, `Lumos Maxima`, `Lumos Solem`, `Nox`, `Obscuro`, `Expelliarmus`, `Tempus`). Say **"Alohomora"** to reveal the rainbow credits scroll, or dare to speak **He-Who-Must-Not-Be-Named** to trigger the Taboo.
- **⇄ Left / Right Hand Mode:** tap the top-right badge on the VFD screen to mirror all button rows instantly for left- or right-handed use.
- **🚨 Stroboscope & Context Shake:** party strobe mode and smart shake-to-switch-tone that preserves brightness.

### Compatibility & IR Protocol (`NECext`, 38 kHz, address `0xA0 0xB7`, LSB first)
- **Supported Lights:** Feron AL5000–AL5560, AL699, and TM70-compatible IR fixtures *(excludes RF-only models)*.
- **Hex Codes:** `0xE9` Power · `0xAB` Brightness + · `0xBC` Brightness − · `0xEF` Cool + · `0xEB` Warm + · `0xF5` Night/Tone · `0xAC` Max 100%/Tone · `0xA8` 30m Timer.

### Build from Source
```bash
./build.sh
```
