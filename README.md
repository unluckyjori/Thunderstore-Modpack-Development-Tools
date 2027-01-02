<div align="center">

# Thunderstore Modpack Development Tools

**Balance gameplay in Google Sheets and manage five mod packages from a Java console.**

[![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://dev.java/)
[![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat-square&logo=gradle&logoColor=white)](https://gradle.org/)
[![Gson](https://img.shields.io/badge/Gson-3454A1?style=flat-square)](https://github.com/google/gson)
[![MIT License](https://img.shields.io/badge/License-MIT-238636?style=flat-square)](LICENSE)

[**View Example**](#a-balance-change-in-practice) · [Getting Started](#getting-started) · [Report a Bug](https://github.com/unluckyjori/Thunderstore-Modpack-Development-Tools/issues/new)

<br>
</div>

<div align="center">
  <img src="https://raw.githubusercontent.com/unluckyjori/Thunderstore-Modpack-Development-Tools/refs/heads/Java-Rewrite/Assets/democorner.gif" alt="Package Manager demonstration" width="800">
</div>

<br>

<details>
<summary><strong>Table of Contents</strong></summary>

1. [About the Project](#about-the-project)
2. [The Three Tools](#the-three-tools)
   - [A Balance Change in Practice](#a-balance-change-in-practice)
3. [Getting Started](#getting-started)
   - [Prerequisites](#prerequisites)
   - [Installation](#installation)
   - [Google Sheets Setup](#google-sheets-setup)
   - [Exporting Configuration Data](#exporting-configuration-data)
   - [Thunderstore Authentication](#thunderstore-authentication)
4. [Usage](#usage)
   - [Configuration Manager](#configuration-manager)
   - [Package Manager](#package-manager)
5. [Supported Integrations](#supported-integrations)
6. [Technologies Used](#technologies-used)
7. [Project Structure](#project-structure)
8. [Roadmap](#roadmap)
9. [Contributing](#contributing)
10. [Contributors](#contributors)
11. [License](#license)

</details>

## About the Project

I built this toolkit to maintain [Lethal Enhanced](https://thunderstore.io/c/lethal-company/p/lethal_coder/Lethal_Enhanced_Party_Edition/), a *Lethal Company* modpack with **300,000+ downloads** and **45+ likes** on Thunderstore. The pack ships in five parts, each with its own manifest listing the mods and versions players need.

Keeping these lists up to date required manually checking dependencies across five files, while balancing gameplay involved navigating lengthy configuration files and mentally tracking previously assigned values. To simplify this process, I developed a Java application alongside a centralized Google Sheets system that supports advanced tag-based content configuration, automated synchronization, and streamlined package publishing.

## The Three Tools

| Tool | What it does |
| --- | --- |
| **[Google Sheets System](https://docs.google.com/spreadsheets/d/1i4IFDg8eMr53LOaFw8gsh40l4-GBJ-McjStiVx8AAHo/edit?usp=sharing)** | Lets maintainers organize content by tag, compare gameplay values side by side, and export moon and weather settings as JSON through Google Apps Script. |
| **Configuration Manager** | Reads the JSON exports and updates Lunar Config and Weather Registry, skipping moons and weather types on the ignore list. |
| **Package Manager** | Checks for dependency updates, writes the five package manifests, builds ZIP archives, and uploads them to Thunderstore. |

### A Balance Change in Practice

In *Lethal Company*, each moon can have a different probability of experiencing certain weather conditions. Rather than manually assigning weather spawn weights to every moon, I developed a tag-based configuration system in Google Sheets that calculates these values using a combination of environmental tags.

<div align="center">
  <img src="Assets/weather-distribution.png"
       alt="Weather Spawn Probabilities by Environmental Tag"
       width="850">
</div>

For example, increasing the weight of **Flooded** weather for the **Marsh** tag influences every moon assigned that tag. Since moons can have multiple environmental tags, their final weather distributions reflect the combined influence of those tags.

## Getting Started

### Standalone Application (Recommended)

Requires Windows 10 or 11 (64-bit). The Java runtime is included.

1. Download the latest Windows ZIP from [Releases](https://github.com/unluckyjori/Thunderstore-Modpack-Development-Tools/releases).
2. Extract the archive and launch `ModpackTools.exe`.

### Building from Source

Install [JDK 25](https://www.oracle.com/java/technologies/downloads/) and [Git](https://git-scm.com/downloads), or download the source code as a ZIP if you prefer not to use Git.

Clone the repository and navigate to the project directory.

```bash
git clone https://github.com/unluckyjori/Thunderstore-Modpack-Development-Tools.git
cd Thunderstore-Modpack-Development-Tools
```

Run the application or build a standalone Windows distribution using the included Gradle Wrapper.

```powershell
.\gradlew.bat run --console=plain
```

```powershell
.\gradlew.bat buildRelease
```

The standalone distribution is generated in `build/release/ModpackTools/`.

### Main Menu

Enter your name when prompted and follow the interactive menus to navigate the application.

<div align="center">
  <img src="Assets/Main-Menu.png" alt="Main Menu" width="600">
</div>

### Google Sheets Setup

Make a copy of the [Configuration Spreadsheet](https://docs.google.com/spreadsheets/d/1i4IFDg8eMr53LOaFw8gsh40l4-GBJ-McjStiVx8AAHo/edit?usp=sharing) and navigate to **Extensions → Apps Script**.

Create two script files using the **+** button next to Files. Copy the contents of `Export Moons.gs` and `Export Weather.gs` from `src/Data/Configuration_Sync/Google Sheet Scripts/` into their respective files. Save the project and refresh the spreadsheet.

To add new moons, interiors, enemies, weather types, or scrap items, duplicate the corresponding row or column labeled `DUPLICATE ME` to preserve existing formulas and formatting.

<div align="center">
  <img src="Assets/duplicate-sheet.png"
       alt="Moon and enemy configuration with highlighted template rows and columns"
       width="850">
</div>

<br>

When modifying the spreadsheet structure, update any affected row numbers, column ranges, or sheet names in the configuration variables at the top of each Google Apps Script file.

<div align="center">
  <img src="Assets/google-script.png" alt="Spreadsheet Configuration" width="800">
</div>

### Exporting Configuration Data

Open **Extensions → Apps Script**, select the desired export from the dropdown menu, and click **Run**. Alternatively, use the **Export Lists** dropdown menu directly from the spreadsheet.

Authorize the script when prompted. Generated JSON files are automatically saved to Google Drive, with a link displayed in the Apps Script execution log.

Replace the corresponding files under `src/Data/Configuration_Sync/Sheet Data/`.

| Generated File | Destination |
| --- | --- |
| `moons.json` | `Lunar Sheet Data/moons.json` |
| `weathers.json` | `Weather Sheet Data/weather.json` |



### Thunderstore Authentication

1. Sign in to [Thunderstore](https://thunderstore.io/) and navigate to **Settings → Teams**.
2. Select or create a publishing team.
3. Navigate to **Service Accounts → Add service account**.
4. Enter a name and copy the generated API token.

Configure your publishing settings through **Package Manager → Settings**

<div align="center">
  <img src="Assets/settings-menu.png" alt="Package Manager Settings" width="600">
</div>

Alternatively, modify `src/Data/Updater/settings.json` directly.

| Setting | Description |
| --- | --- |
| `token` | Thunderstore service account API token. |
| `author` | Thunderstore publishing team name. |
| `game` | Thunderstore community identifier, such as `lethal-company`. |
| `server_delay` | Delay between server requests. |
| `name` | Display name used by the application. |

</details>

## Usage

### Configuration Manager

The Configuration Manager synchronizes exported spreadsheet data with Lunar Config and Weather Registry configuration files.

Select **Configuration Manager** from the main menu and follow the prompts to choose which settings to synchronize. Individual configuration categories can be updated independently, or multiple categories can be synchronized together.

Whenever changes are made to the spreadsheet, export the updated JSON files before synchronizing again.

<div align="center">
  <img src="Assets/Configuration-Manager.png"
       alt="Configuration Manager Menu"
       width="600">
</div>

### Package Manager

The Package Manager handles dependency updates, package distribution, and publishing.

Choose **Package Manager → Prepare and Publish** to automate the entire release workflow, including checking for dependency updates, updating package manifests, generating ZIP archives, and uploading packages to Thunderstore.

Each operation can also be performed independently through the interactive menu.

<div align="center">
  <img src="Assets/Package-Manager.png"
       alt="Package Manager Menu"
       width="600">
</div>

## Supported Integrations

<img src="Assets/lunar-config-nobackground.png" width="28" align="center"> **[Lunar Config](https://thunderstore.io/c/lethal-company/p/Crafty/LunarConfig/)**  
Manages enemy spawn weights, scrap distributions, and interior power levels.

<img src="Assets/weather-registry.png" width="28" align="center"> **[Weather Registry](https://thunderstore.io/c/lethal-company/p/mrov/WeatherRegistry/)**  
Manages weather spawn weights and scrap multipliers across moons.

## Technologies Used

| Technology | Purpose |
| --- | --- |
| Java | Core application logic, configuration management, and package publishing. |
| Gradle | Build automation and dependency management. |
| Gson | JSON parsing, serialization, and data manipulation. |
| Google Sheets | Centralized, tag-based content configuration and balancing. |
| Google Apps Script | Automated extraction and export of spreadsheet data. |
| Thunderstore REST API | Dependency version retrieval and package publishing. |
| Java HTTP Client | API communication and multipart file uploads. |
| Java ZIP API | Package compression and archive generation. |

## Project Structure

`Main.java` routes menu choices to `Package_Manager.java` and `Configuration_Manager.java`. The package files, spreadsheet exports, and game settings live under `src/Data/`.

<details>
<summary>View the directory tree</summary>

```python
├── build.gradle
├── LICENSE
├── README.md
└── src/
    ├── modpacktools/
    │   ├── Main.java
    │   ├── Configuration_Manager.java
    │   └── Package_Manager.java
    └── Data/
        ├── Configuration_Sync/
        │   ├── Game Configuration/
        │   │   ├── LunarConfigMoons.cfg
        │   │   └── mrov.WeatherRegistry.cfg
        │   ├── Google Sheet Scripts/
        │   │   ├── Export Moons.gs
        │   │   └── Export Weather.gs
        │   ├── Sheet Data/
        │   │   ├── Lunar Sheet Data/
        │   │   │   └── moons.json
        │   │   └── Weather Sheet Data/
        │   │       └── weather.json
        │   └── ignore.json
        └── Updater/
            ├── Core/
            ├── Cosmetics/
            ├── Cosmos/
            ├── Extra/
            ├── Main/
            │   ├── CHANGELOG.md
            │   ├── icon.png
            │   ├── manifest.json
            │   └── README.md
            ├── package_list.txt
            └── settings.json
```

</details>

## Roadmap

- [x] Implement spreadsheet validation for missing weights and invalid tags.
- [ ] Add configuration previews before applying changes.
- [ ] Introduce a dry-run mode to validate packages before publishing.
- [ ] Support custom modpack structures without modifying source code.
- [ ] Develop a graphical user interface (GUI) for both management tools.
- [ ] Support direct configuration synchronization with installed mod profiles.

## Contributing

Contributions are welcome! Feel free to open an issue to report bugs, suggest improvements, or propose new features.

When submitting a pull request, follow the existing code style and include tests for any new functionality.

## Contributors

### Thanks to everyone who has contributed to this project:

[**Unluckyjori**](https://github.com/unluckyjori)
- Conceptualized the project, designed the software architecture, created the spreadsheet-based configuration system, and developed the Java implementation.

[**SSSteveexe**](https://github.com/SSStevexe)
- Developed the original alpha version of the configuration and package management tools.

[**EasyIdle**](https://github.com/Easyidle123)
- Developed the Google Sheets formulas that calculate content distribution and spawn weights based on assigned tags.

## License

This project is licensed under the [MIT License](LICENSE).

<p align="right"><a href="#thunderstore-modpack-development-tools">Back to top ↑</a></p>
