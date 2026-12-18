# LowEndBoost (Phase 0 + 1)

Client-side Fabric mod for Minecraft 1.21.11. This first version only **measures**: it logs what
your GPU supports and runs a repeatable benchmark. Optimizations come after we have numbers.

## Build it on GitHub (no installs needed)

1. Create a free GitHub account and a new repository (Public or Private).
2. Upload everything in this folder to the repository, including the hidden `.github` folder.
   (If the web upload skips `.github`: Add file > Create new file, type the name
   `.github/workflows/build.yml`, and paste the contents of that file.)
3. Open the repository's **Actions** tab. The `build` workflow starts by itself after the upload.
4. When it shows a green check, open the run and download `lowendboost-jar` under **Artifacts**.
   Unzip it to get `lowendboost-0.1.0.jar`.
5. A red X means the build failed: open the run, click the failed step, copy the error text
   and send it to me.

## Build it on your own PC (alternative)

1. Install JDK 21 and IntelliJ IDEA Community.
2. Open this folder in IntelliJ (File > Open > select the `lowendboost` folder).
3. If the folder has no `gradlew` / `gradle/wrapper` yet, generate the wrapper files once:
   go to https://fabricmc.net/develop/template, make a template with
   Mojang mappings and Java 21, and copy its `gradlew`, `gradlew.bat` and `gradle/` folder
   into this folder. (Keep this folder's `build.gradle`, `gradle.properties`, `settings.gradle` and `src/`.)
4. Let Gradle import, then run in a terminal in this folder:
   - Windows: `gradlew.bat build`
   - The mod jar appears in `build/libs/lowendboost-0.1.0.jar` (not the `-sources` one).
5. Copy the jar into your Prism instance's `mods` folder.

If Gradle says a version does not exist, open `gradle.properties` and use the versions listed
at https://fabricmc.net/develop for 1.21.11.

## Use it

1. Remove VulkanMod from the instance first (it crashes on your GPU).
2. Launch the game, join a world, **stand still** at a spot with a good view.
3. After 15 seconds the camera spins for 60 seconds. Do not touch the mouse or keyboard.
4. Results show in chat and are saved to `.minecraft/lowendboost/benchmarks.csv`.
5. GPU info is saved to `.minecraft/lowendboost/glinfo.txt`. Send it to me.

To run again, set `autoBenchmark=true` in `.minecraft/config/lowendboost.properties`.
Change `label=` there before each run (vanilla, sodium, ...) so the CSV rows are labeled.

## Fair testing

Same world, same spot, same render distance, same window size. Change one thing per run.
