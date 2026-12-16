![ClickGUI](clickgui.jpg)

# Forge Client Rebuild

Reconstructed and rebuilt Minecraft client source code targeting **Minecraft Forge**.

## Origin & Reconstruction Process

* **Original Source:** The original [clown.dll](../blob/dll-source/original_clown_files/clown.dll) library was obtained from [yougame.biz (thread #161681)](https://yougame.biz/threads/161681/).
* **Reverse Engineering:** The embedded Java payload was extracted from the native `.dll` binary.
* **Code Preparation:** The extracted classes were deobfuscated, remapped to readable identifiers, and rewritten/rebuilt from the ground up into a clean, ready-to-build Forge project.

## Modules

### COMBAT
* Hitbox
* Reach
* Velocity
* BetterBow
* TriggerBot

### RENDER
* GUI
* ESP
* Hud
* Bright+
* Tracers
* NameTags
* StorageEsp
* XrayBypass

### PLAYER
* AntiAfk
* AntiVoid
* FastPlace
* AutoTotem
* SelfDestruct

### MOVEMENT
* Fly
* Timer
* Jesus
* Speed
* BoatFly
* Parkour
* ElytraFly
* AutoSprint

## Building

1. Clone the repository.
2. Run the build command in the project root directory:
   ```bash
   gradlew build
