# Changelog

## Unreleased

- Added a rangefinder that shows the name and distance of the block or mob you look at while zoomed. It is off by default; turn it on with `rangefinder`.

## 1.2.0

- The zoom level now shows above the hotbar when you change it. Turn this off with `showZoomLevel`.
- Your hand and held item are now hidden while zoomed. Turn this off with `hideHand`.
- Added keys to zoom in and out without a mouse wheel. They work while zoomed and are not set by default.
- Mouse wheel zoom can be turned off with `scrollZoom`, so the wheel switches hotbar slots while zoomed.

## 1.1.1

- Renamed from Smooth Zoom to Zoomed. When updating, delete the old `zoommod` jar. Your settings and key binding are kept.
- `defaultZoom` is no longer limited by `minZoom` and `maxZoom`, which only apply to the mouse wheel.
- The log now says so if TaCZ aiming can't be detected.
- Removed `reduceSensitivity`. If you had it off, set `sensitivityStrength` to `0` instead.

## 1.1.0

- Zoom levels now match true magnification: 4x magnifies exactly four times at any FOV.
- View bobbing and damage tilt shrink with the zoom. Turn this off with `stabilizeView`.
- Added an in-game settings screen in English and German.
- Config comments are now in English. Existing settings are kept.

## 1.0.0

- First version: zoom key with a smooth fade, mouse wheel zoom, matching mouse
  slowdown, toggle mode, and pausing for the spyglass and TaCZ guns.
