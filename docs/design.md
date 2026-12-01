# Design

## Principles

- Readable first: the main number (signal, speed, latency) is always the largest element; technical
  details sit behind small "i" buttons.
- Same interface on every device: bottom navigation bar on phones, side rail from 600 dp wide, two-pane
  layouts from 840 dp.
- Light on resources: no animation runs while nothing changes, scanning pauses in the background.

## Material 3 Expressive

- Colours: the system palette when available (Material You on Android, accent colour on Windows, macOS,
  GNOME and KDE), otherwise an accent chosen in Settings, turned into a full scheme by MaterialKolor.
- Themes: light, dark and pure black.
- Shapes: buttons and cards morph when pressed, "cookie" shapes for icons, connected button groups for
  view switchers.
- Motion: spatial and effect springs from `ui/theme/Motion.kt`; "Reduce motion" turns transitions off.
- Fonts: system font by default, Inter, Google Sans Flex or Maple Mono.

## Signal colours

Strength goes from red (weak, around -95 dBm) through amber to green (strong, -45 dBm and above), from
`signalColor()`. The same scale grades latency and comparisons, so green always means "good".

## Desktop window

The window is undecorated and draws its own title bar so that it follows the app theme:
- native buttons only: minimize, maximize / restore, close on Windows and Linux; traffic lights on macOS;
- the connected network is shown live in the title bar;
- dragging to the top edge maximizes, to a side edge snaps to half the screen; dragging a maximized
  window restores it under the cursor;
- F11 toggles fullscreen, Esc leaves it; the bar slides in when the pointer touches the top edge;
- resize borders only exist while the window floats;
- the bar is dimmed while the window is not focused.

## Website

`site/` uses the same brand colours (blue `#3086FF`, green `#10B75B`, yellow `#FFD010`), the Maple Mono
font and ASCII art made of letters, digits and punctuation. Animations pause off-screen and respect
"prefers-reduced-motion".
