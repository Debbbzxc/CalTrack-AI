# CalTrack AI — Logo Guidelines

## 1. The logo
- **Idea:** **Track C** — two concentric, equal-weight open arcs: an Emerald `C` (daily calorie goal) cradling a Citrus Amber progress arc (daily intake), uniting the brand initial with the app's signature `CalorieRing`.
- **Versions:**
  - **Symbol (primary app mark):** `branding/svg/caltrack-symbol-color.svg` (light), `caltrack-symbol-on-dark.svg` (dark), `caltrack-symbol-on-tile.svg` (on Emerald `#047857`), `caltrack-symbol-small.svg` (16–24 px).
  - **Lockups:** `caltrack-lockup-horizontal-color.svg`, `caltrack-lockup-horizontal-dark.svg`, `caltrack-lockup-stacked-color.svg`.
  - **One-colour & web/app exports:** `branding/exports/symbol/` and `branding/exports/lockup/`.
  - **Android app resources:** `app/src/main/res/drawable/ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `ic_launcher_monochrome.xml`, `ic_caltrack_mark.xml`, and `mipmap-anydpi-v26/ic_launcher.xml`.

## 2. Clear space
Keep a clear zone of **1 × stroke width** (32 units on the 256×256 grid — the thickness of the outer `C` arc) around the symbol or lockup on all sides. Inside Android adaptive icons, keep the symbol inside the central 66 dp safe zone of the 108 dp viewport.

## 3. Minimum size
| Version | Screen | Print |
|---|---|---|
| Horizontal lockup | 112 px wide | 28 mm wide |
| Stacked lockup | 72 px wide | 20 mm wide |
| Symbol | 16 px (use `caltrack-symbol-small.svg`) | 6 mm |

## 4. Colour
| Name | HEX | RGB | CMYK (approx.) | Approved use |
|---|---|---|---|---|
| **Emerald Primary** | `#047857` | `4, 120, 87` | `97, 0, 28, 53` | Outer `C` on light; app-icon tile background (5.48:1 vs white) |
| **Citrus Amber** | `#D97706` | `217, 119, 6` | `0, 45, 97, 15` | Inner arc on light surfaces (3.19:1 vs white) |
| **Emerald Bright** | `#34D399` | `52, 211, 153` | `75, 0, 27, 17` | Outer `C` on dark `#0B1318` (9.75:1) |
| **Citrus Glow** | `#FBBF24` | `251, 191, 36` | `0, 24, 86, 2` | Inner arc on dark `#0B1318` (11.23:1) and Emerald tile (3.29:1) |
| **Deep Ink** | `#0F172A` | `15, 23, 42` | `64, 45, 0, 84` | Wordmark on light surfaces (17.85:1) |

**Approved pairs:**
- Full colour (`#047857` + `#D97706`) on white `#FFFFFF` or Mint Surface `#F4F9F6`.
- Tile mark (`#FFFFFF` + `#FBBF24`) on Emerald `#047857`.
- Dark mark (`#34D399` + `#FBBF24`) on Deep Slate `#0B1318` / `#132028`.
- Monochrome black (`#111111`) on light, or white (`#FFFFFF`) on dark / photos.

## 5. Typography
- **Wordmark:** `CalTrack` Bold + `AI` SemiBold in geometric sans (`Inter` / Android system sans; Roboto/Material 3 in-app).
- **Note:** Lockup SVGs currently use live `<text>` with `Inter, 'Segoe UI', system-ui, sans-serif`; convert text to outlines in Inkscape/Figma before sending lockups to print vendors. All symbol SVGs and Android vector drawables are 100% pure paths.

## 6. Don'ts
Don't stretch or squash · don't rotate the `C` opening · don't use `#FBBF24` Citrus Glow on white (fails 3:1 contrast — use `#D97706`) · don't add drop shadows, outer glows, or gradients · don't alter the concentric gap between arcs · don't place on busy photography without a solid container.

## 7. Legal note
No formal trademark search has been performed. Run a trademark database and reverse-image check before public Play Store launch.
