# Spear Swap (Fabric, Minecraft 1.21.11)

Client-side mod that does the spear attribute swaps for you.

## What it does
- **Spear -> Mace swap (automatic):** when you left-click an entity while holding a
  spear, the mod selects the mace in your hotbar in the same tick, so the hit
  keeps the spear's reach but lands as a mace hit. Two ticks later it goes
  back to the spear, so you can keep doing it.
  Toggle on/off with **G**.
- **Lunge swap (R):** press R while holding anything (e.g. sword). It switches
  to your Lunge spear, attacks in the same tick, then returns to the slot you
  were on.

Keys can be changed in Options > Controls > Key Binds > "Spear Swap".
Items are found automatically anywhere in your hotbar.

## Build it
You need Java 21 (JDK) installed (e.g. Adoptium Temurin 21).

Windows: open a terminal in this folder and run
    gradlew.bat build
Mac/Linux:
    ./gradlew build

The first build downloads Minecraft and Fabric (a few minutes). The mod
appears at `build/libs/spearswap-1.0.0.jar`. Put it in your
`.minecraft/mods` folder with Fabric Loader and Fabric API for 1.21.11.

## Settings
Timing values are at the top of `SpearSwapClient.java`
(`RETURN_TO_SPEAR_TICKS`, `LUNGE_RETURN_TICKS`). Rebuild after changing.

Note: many servers ban combat-assist mods. Use it where it's allowed.

## Build on GitHub
Upload everything in this folder to a GitHub repo (including the hidden
`.github` folder). GitHub Actions builds it automatically on every push.
Go to the **Actions** tab > latest "Build" run > download **spearswap-mod**
at the bottom. Unzip it to get the .jar.
