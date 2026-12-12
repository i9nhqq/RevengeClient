RevengeClient (Fabric, Minecraft 1.21.11)
==========================================

HOW TO BUILD (no programs needed)
1. Unzip this file. Open the folder "revengeclient".
2. On github.com make a repository, click Add file > Upload files, and drag in EVERYTHING
   inside the folder (src, build.gradle, gradle.properties, settings.gradle, .github, README.txt).
   Commit changes.
   (If the hidden ".github" folder did not upload, create the file ".github/workflows/build.yml"
   by hand with Add file > Create new file, copying the content of the one in this zip.)
3. Open the Actions tab, wait 2-3 minutes for a green check.
4. Open the run, download "RevengeClient-jar" at the bottom, unzip it.
5. Put the .jar in .minecraft/mods together with Fabric API (1.21.11) and Fabric Loader.

IN GAME
- Right Shift = open the menu (again = close).
- Menu > "Edit HUD" = drag any HUD element, click it to change color, gradient, opacity, scale...
- Menu > Client > Client Settings = theme, blur, sounds, music, cursor glow.

CUSTOM THEMES
- Folder: .minecraft/config/revengeclient/themes/  (example.json is created on first start)
- Colors are "#AARRGGBB". Restart the game after editing.

SOUNDS
- Menu music and click sound are original files in src/main/resources/assets/revenge/sounds/
  (ambient.ogg, click.ogg). To use your own, replace those two files with .ogg (mono) of the same name.
