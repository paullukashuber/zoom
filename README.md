# Zoomed

A small client-side zoom mod for Minecraft 1.20.1 on Forge. Hold a key to zoom in, and scroll to zoom further.

| No zoom | 4x zoom |
| --- | --- |
| ![View without zoom](docs/no-zoom.png) | ![The same view at 4x](docs/zoom-4x.png) |

## Features

- **Smooth:** zooming fades in and out, and the mouse wheel zoom glides between levels.
- **True magnification:** 4x makes things exactly four times as large, whatever your FOV.
- **Steady aim:** mouse speed, view bobbing and damage tilt shrink to match the zoom.
- **Clear view:** your hand is hidden while zoomed, and the zoom level shows briefly when you change it.
- **Rangefinder:** optionally shows what you're looking at and how far away it is, such as "Cow, 48 m". It is off by default, because some servers may not allow it.
- **Hold or toggle:** hold the key, or press it once to switch zoom on and off.
- **Works with other scopes:** zoom pauses while you use the spyglass or aim a [TaCZ](https://github.com/MCModderAnchor/TACZ) gun. TaCZ is optional.

## Requirements

- Minecraft 1.20.1
- Forge 47 or newer for 1.20.1

Only the client needs the mod. You can use it on servers that don't have it.

## Install

1. Download the jar from the [latest release](https://github.com/paullukashuber/zoomed/releases/latest), or [build it yourself](#build).
2. Put it in the `mods` folder of your Minecraft instance.

## Use

| Action | Default control |
| --- | --- |
| Zoom | Hold `G` |
| Change the zoom level | Mouse wheel while zoomed |
| Zoom in / out by one step | Not set; works while zoomed, hold to repeat |

Change the keys under Options → Controls → Key Binds → Zoomed.

## Settings

Open Mods → Zoomed → Config. Changes are saved when you close the screen.

![Settings screen](docs/settings.png)

The same settings are in `config/zoommod-client.toml`:

| Setting | Default | What it does |
| --- | --- | --- |
| `defaultZoom` | `4.0` | Zoom level when you press the key |
| `minZoom` | `1.5` | Lowest level with the mouse wheel or keys |
| `maxZoom` | `50.0` | Highest level with the mouse wheel or keys |
| `scrollStep` | `1.25` | Zoom change per wheel notch or key press |
| `fadeDuration` | `0.25` | Fade time in seconds, `0` for instant |
| `scrollSmoothness` | `12.0` | How quickly zoom follows the wheel or keys; lower is softer |
| `resetOnRelease` | `true` | Return to the default level after zooming |
| `cinematicCamera` | `false` | Smooth camera movement while zoomed |
| `sensitivityStrength` | `1.0` | Mouse slowdown while zoomed; `1.0` matches the zoom, `0` turns it off |
| `toggleMode` | `false` | Press to switch zoom on and off |
| `pauseWhenAiming` | `true` | Pause zoom while aiming a TaCZ gun |
| `stabilizeView` | `true` | Reduce bobbing and damage tilt while zoomed |
| `showZoomLevel` | `true` | Show the zoom level above the hotbar when you change it |
| `hideHand` | `true` | Hide your hand and the held item while zoomed |
| `scrollZoom` | `true` | Change the zoom with the mouse wheel; `false` lets the wheel switch hotbar slots |
| `rangefinder` | `false` | Show the name and distance of the block or mob you look at while zoomed |

## Build

You need a Java 17 JDK.

```sh
./gradlew build
```

On Windows, run `gradlew.bat build`. The jar ends up in `build/libs`. To try the mod in a development client, run `./gradlew runClient`.

## Report a problem

Open an issue with your Forge version, your mod list and `logs/latest.log`.

Report security problems privately, as described in [SECURITY.md](SECURITY.md). To send a change, see [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[MIT](LICENSE)
