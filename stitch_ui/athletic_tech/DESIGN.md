---
name: Athletic Tech
colors:
  surface: '#131313'
  surface-dim: '#131313'
  surface-bright: '#393939'
  surface-container-lowest: '#0e0e0e'
  surface-container-low: '#1c1b1b'
  surface-container: '#201f1f'
  surface-container-high: '#2a2a2a'
  surface-container-highest: '#353534'
  on-surface: '#e5e2e1'
  on-surface-variant: '#c4c9ac'
  inverse-surface: '#e5e2e1'
  inverse-on-surface: '#313030'
  outline: '#8e9379'
  outline-variant: '#444933'
  surface-tint: '#abd600'
  primary: '#ffffff'
  on-primary: '#283500'
  primary-container: '#c3f400'
  on-primary-container: '#556d00'
  inverse-primary: '#506600'
  secondary: '#c8c6c5'
  on-secondary: '#303030'
  secondary-container: '#474746'
  on-secondary-container: '#b7b5b4'
  tertiary: '#ffffff'
  on-tertiary: '#00363d'
  tertiary-container: '#9cf0ff'
  on-tertiary-container: '#006f7c'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#c3f400'
  primary-fixed-dim: '#abd600'
  on-primary-fixed: '#161e00'
  on-primary-fixed-variant: '#3c4d00'
  secondary-fixed: '#e5e2e1'
  secondary-fixed-dim: '#c8c6c5'
  on-secondary-fixed: '#1b1c1c'
  on-secondary-fixed-variant: '#474746'
  tertiary-fixed: '#9cf0ff'
  tertiary-fixed-dim: '#00daf3'
  on-tertiary-fixed: '#001f24'
  on-tertiary-fixed-variant: '#004f58'
  background: '#131313'
  on-background: '#e5e2e1'
  surface-variant: '#353534'
typography:
  display-lg:
    fontFamily: Archivo Narrow
    fontSize: 48px
    fontWeight: '700'
    lineHeight: 52px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Archivo Narrow
    fontSize: 32px
    fontWeight: '600'
    lineHeight: 40px
    letterSpacing: 0.01em
  headline-lg-mobile:
    fontFamily: Archivo Narrow
    fontSize: 28px
    fontWeight: '600'
    lineHeight: 36px
  title-md:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  label-ts:
    fontFamily: Geist
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.05em
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  base: 8px
  gutter: 16px
  margin-mobile: 16px
  margin-desktop: 32px
  container-gap: 12px
---

## Brand & Style
The design system embodies "Athletic Tech"—a high-performance aesthetic tailored for serious athletes and data-driven fitness enthusiasts. It blends the precision of professional sports equipment with the sleek, technical feel of modern developer tools.

The UI is intentionally dark to minimize ocular strain during intense workouts and to leverage OLED power savings. The visual language is defined by high-contrast accents, technical precision, and a "HUD" (Heads-Up Display) feel that prioritizes real-time performance data over decorative elements. It draws from **Minimalism** for focus and **Modern/Corporate** structures for reliability, with a hint of **Technical/Monospaced** influence to signal AI-driven accuracy.

## Colors
The palette is built on a "Pitch Black" foundation to ensure maximum contrast and focus. 

- **Primary (Neon Volt):** A high-visibility neon green used exclusively for actionable elements, active states, and critical performance metrics. 
- **Secondary (Obsidian):** Deep grays used for surface containers to create subtle depth without breaking the dark-room immersion.
- **Tertiary (Electric Cyan):** Reserved for AI-tracking indicators, skeleton overlays, and secondary data visualizations (e.g., heart rate zones).
- **Status Colors:** Use standard semantic reds for "Stop" or "Error," but keep them desaturated to avoid clashing with the Primary Neon.

## Typography
The typography strategy emphasizes speed and readability.

- **Headlines (Archivo Narrow):** The condensed nature allows for longer exercise names to fit on a single line and conveys a sense of mechanical urgency.
- **Body (Inter):** Highly legible for instructional text and workout summaries.
- **Data Labels (Geist):** A technical, monospaced-adjacent font used for rep counts, timers, and weight measurements to ensure numerical alignment and a "pro-tool" aesthetic.
- **Scale:** Large display sizes are used for active workout stats (e.g., the "Rep Counter") to ensure they are readable from a distance when the phone is on the floor or a rack.

## Layout & Spacing
The layout follows a **Fluid Grid** model with an 8px base unit, optimized for touch-heavy interaction during physical exertion.

- **Safe Zones:** Generous margins (16px on mobile) ensure that sweat-slicked thumbs don't accidentally trigger edge gestures.
- **Workout Mode:** Transitions to a "Single-Task" layout. Content is centered or positioned in the lower two-thirds of the screen for easy one-handed reachability while holding equipment.
- **AI Viewport:** When the camera is active for rep tracking, UI elements become peripheral overlays (HUD-style), positioned at the edges to keep the athlete's body clear in the frame.

## Elevation & Depth
This design system avoids traditional soft shadows in favor of **Tonal Layers** and **Low-Contrast Outlines**.

- **Surfaces:** Depth is achieved by lightening the background hex. The primary background is `#000000`, level 1 containers are `#121212`, and level 2 (cards) are `#1A1A1A`.
- **Stroke-based Depth:** Active elements or cards use a 1px "Ghost Border" (`#FFFFFF1A`) to define their edges against the black background.
- **Interaction:** When a card is pressed, it does not "lift" with a shadow; instead, it gains a Primary color border or a subtle scale-down effect (98%) to feel tactile and responsive.

## Shapes
Shapes are **Soft (0.25rem)**, moving away from the playfulness of hyper-rounded corners to maintain a professional, "machined" look.

- **Primary Buttons:** Utilize the `rounded-lg` (0.5rem) setting for a distinct look.
- **Data Modules:** Use sharp or minimally rounded corners to maximize screen real estate and emphasize the grid-based data structure.
- **Progress Bars:** Use square ends for a more "industrial" and precise progress visualization.

## Components

- **Buttons:** Primary buttons are solid "Neon Volt" with black text. Secondary buttons use the "Ghost" style—transparent with a white or gray border.
- **Performance Cards:** Cards contain high-density info. Use `label-ts` for titles and `headline-lg` for the primary metric. No shadows; use background tints for grouping.
- **AI HUD Overlays:** Skeleton tracking lines should be 2px thick in `Tertiary Cyan` with a glow effect (blur) to remain visible over various gym backgrounds.
- **Input Fields:** Minimalist design—just a bottom border and a label. When focused, the border transforms into the Primary color.
- **Bottom Navigation:** Adhere to Material 3 standards but with a pure black background. Active icons use the Primary color with a subtle vertical bar indicator above or below.
- **Workout FAB:** The "Start Workout" or "Next Set" Floating Action Button should be oversized and use the Primary color to act as the clear focal point of the screen.