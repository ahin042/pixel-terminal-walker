# Pixel Walker

English | [Korean](README.ko.md)

[![Build](https://github.com/ahin042/pixel-terminal-walker/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/ahin042/pixel-terminal-walker/actions/workflows/build.yml)

Draw a pixel character, and it takes a walk along the top of your terminal.

![A pixel character walking along the top edge of the terminal](docs/images/walking.png)

Pixel Walker is a plugin for IntelliJ-based IDEs. You draw a 16x16 character in a side panel, and it walks back and forth on the top edge of the Terminal while you work.

- Works in IntelliJ-based IDEs 2024.2 and later.
- Every cell you paint shows up on the walking character right away and is saved automatically.
- Click the character and it jumps. Everywhere else, your mouse and keyboard work as usual.
- Speaks English and Korean: Korean if your IDE is in Korean, English otherwise.

## Install

The plugin isn't on JetBrains Marketplace yet, so you build it yourself. You need JDK 21.

1. Build the plugin.

   ```bash
   ./gradlew buildPlugin
   ```

2. In your IDE, open `Settings > Plugins`, click the gear icon and choose `Install Plugin from Disk...`.
3. Select the zip file in `build/distributions`.

## Draw

Click the character icon in the upper part of the left sidebar to open the `My Character` panel.

<img width="304" alt="The drawing board with its tools" src="docs/images/drawing.png" />

The tools below the board, from left to right:

| Tool | What it does |
|---|---|
| Pen | Paints with the selected color |
| Eraser | Makes cells transparent again |
| Eyedropper | Picks a color from the board, then switches back to the pen |
| Undo, Redo | One drag counts as one step |
| Clear | Empties the board (you can undo it) |

There are 16 basic colors. Next to your three most recent colors, `+` lets you choose any other color.

## Characters

A sprout, a cat and a mug come with the plugin. The list of characters is at the bottom of the panel.

| Action | Result |
|---|---|
| Click a character | Selects it for drawing and walking |
| Click `+` | Starts a new character |
| Hover and click `×` | Deletes the character (you can undo it for 5 seconds) |
| `⋮` > `Reload Default Characters` | Brings the sprout, the cat and the mug back without touching your own characters |

## Walk

Open the Terminal and the selected character starts walking. It turns around at both ends, keeps going while the panel is closed, and hides together with the Terminal. The `Walk on the terminal` switch at the bottom of the panel turns walking on or off.

Click the character to make it jump, and click it again in the air for a double jump.

## Where your characters are saved

They are in `options/pixelWalker.xml` in the settings folder of your IDE. All projects share them, and each IDE has its own file.

## Privacy

The plugin collects no data and makes no network connections.

## Development

| Command | What it does |
|---|---|
| `./gradlew runIde` | Starts an IDE with the plugin installed |
| `./gradlew build` | Builds and runs the tests |
| `./gradlew verifyPlugin` | Checks compatibility with IntelliJ IDEA 2024.2.6, IntelliJ IDEA 2026.3 and WebStorm 2026.3 |

The first `verifyPlugin` run downloads the IDEs, which takes a while.

The code is in `src/main/kotlin/io/github/ahin042/pixelwalker`.

| Folder | Contents |
|---|---|
| `model` | Characters, the default ones, and saving |
| `draw` | The drawing board, tools and colors |
| `panel` | The side panel and the list of characters |
| `walk` | Walking on top of the Terminal |

## License

[MIT](LICENSE)
