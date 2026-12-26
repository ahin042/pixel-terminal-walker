# Pixel Walker

**English** | [한국어](README.ko.md)

A JetBrains IDE plugin that lets you draw your own 16×16 pixel character and watch it walk along the top edge of your
IDE terminal (IntelliJ IDEA, WebStorm, and any IntelliJ-based IDE 2024.2 or newer).

<img width="494" alt="The Pixel Walker panel with the drawing board, the colors and the list of characters" src="docs/images/panel.png" />

The user interface is in Korean.

## Installation

### Install from a build artifact

```bash
./gradlew buildPlugin
```

Then in your IDE open **Settings → Plugins → ⚙ → Install Plugin from Disk…** and select
`build/distributions/pixel-walker-<version>.zip`.

### Try it in a sandbox IDE

```bash
./gradlew runIde
```

Requirements: JDK 21. The Gradle wrapper downloads everything else.

## Usage

Click the character icon in the upper part of the left sidebar to open the panel **내 캐릭터** (My character), and open
the Terminal to see the selected character walk on it.

| In the panel | What happens |
|--------------|---|
| Paint on the board | The walking character changes with every cell. Everything is saved automatically. |
| Tools below the board | Pen, eraser, eyedropper, undo, redo, clear. One drag is one undo. |
| **색상** (Colors) | 16 colors, the last three colors you used, and `+` for any other color. |
| **캐릭터** (Characters) | Click one to select it, `+` to draw a new one, `×` to delete it. A deletion can be undone for 5 seconds. |
| **터미널 위에서 걷기** (Walk on the terminal) | Turns walking on or off. |
| **⋮ → 기본 캐릭터 다시 불러오기** (Reload default characters) | Adds the sprout, the cat and the mug again without touching your own characters. |

The character keeps walking while the panel is closed and hides together with the terminal. It never takes mouse
clicks or keyboard input.

## Where the characters are saved

In `pixelWalker.xml` in the `options` folder of the IDE's settings, shared by all projects. Each IDE has its own file.

## Build

```bash
./gradlew build          # compile and run all tests
./gradlew buildPlugin    # build/distributions/*.zip
./gradlew verifyPlugin   # IntelliJ Plugin Verifier against IDEA 2024.2.6, IDEA 2026.3, WebStorm 2026.3
```

## License

MIT License, see [`LICENSE`](LICENSE).
