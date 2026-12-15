# miuki

Minecraft 1.8.9 ESP client with a modern ClickGUI, loaded into a running game by a small
injector. Works with Forge, Lunar and Badlion (the hooks and name tables come from InjectMyau).

* **Injector** – one window, one button. Press **INJECT**, a progress bar runs through
  *find game -> prepare -> inject -> client starts*, then the window fades out and closes by itself.
* **In game** – the ClickGUI opens right away. `Right Shift` opens/closes it later (rebindable).
* **ESP** – shapes, colours and effects are all settings (see below).

## What is in the box

```
miuki/
├── client/    the client (Java 8, Gradle, Forge 1.8.9 toolchain)
└── natives/   the injected DLL + the injector window (C++, CMake, Windows x64)
```

### ESP settings
| | |
|---|---|
| Targets | Players, Mobs, Animals, Invisibles, Range, Through walls |
| Shape | Box 3D, Box 2D, Corners, Ring, Cylinder |
| Color mode | Custom, Gradient (two colours), Rainbow, Health, Theme (follows the menu accent) |
| Colors | Color, Second color (full hue / saturation / brightness pickers), Color speed |
| Effects | Outline + line width, Fill + opacity, Fade fill (gradient), Glow + size, Pulse + speed, Health bar, Distance fade |

### Menu
Two draggable panels. **Modules** lists modules (click = open settings, switch = on/off, `Bind` row to
bind a key). **Settings** is a page-style panel with *General*, *GUI* and *Config*, and a pinned
**GUI Theme** block: *Custom color* (hue), *Saturation*, *Vibrance*, RESET and *Rebind GUI*.
*GUI* page: panel opacity, corner radius, glow, animated hue, background dim.
Settings are saved to `<.minecraft>/miuki/config.properties` when the menu closes.

## Building (Windows)

Requirements: JDK 17 (for Gradle), Visual Studio 2022 build tools, CMake 3.20+.

```bat
cd client
gradlew.bat build
cd ..\natives
cmake -S . -B build -G "Visual Studio 17 2022" -A x64 -DJAVA_INCLUDE="%JAVA_HOME%\include"
cmake --build build --config Release
```

Result: `natives\build\Release\miuki_injector.exe` – a single file (DLL and client jar are embedded).

## Using it

1. Start Minecraft 1.8.9 and wait for the main menu.
2. Run `miuki_injector.exe`, press **INJECT**.
3. The window closes when the client confirms it started; the menu is open in the game.

Log file: `%TEMP%\miuki-native.log` (every hook, every unresolved name).
Injecting twice into one game session does nothing – restart Minecraft to load a new build.

## Notes

* Using ESP on multiplayer servers breaks the rules of most of them and anti-cheats detect injected
  clients; use it where it is allowed (singleplayer, your own server, test worlds).
* The injection layer, the name tables and the native loader are derived from
  [InjectMyau](https://github.com/Dotoryy/InjectMyau) / OpenMyau and stay under **GPL-3.0** (see `LICENSE`).
