# Chompmunk — Brand & Logo Guidelines

## 1. The logo
- **Idea:** **The Chompmunk Mark** — a minimal geometric chipmunk face with plump chomping cheeks, a signature forehead stripe, a crisp buck-tooth, and a leafy Forest Green accent tucked beside the right ear. Built from pure circles, ellipses, and clean curves on a 256×256 grid so it stays sharp from a 16 px favicon to an Android adaptive icon.
- **Versions:**
  - **Symbol (primary app mark):** `branding/svg/chompmunk-symbol-color.svg` (light), `chompmunk-symbol-on-dark.svg` (dark), `chompmunk-symbol-on-tile.svg` (on Toasted Acorn `#9A3412`), `chompmunk-symbol-small.svg` (16–24 px).
  - **Lockups:** `chompmunk-lockup-horizontal-color.svg`, `chompmunk-lockup-horizontal-dark.svg`, `chompmunk-lockup-stacked-color.svg`.
  - **One-colour & web/app exports:** `branding/exports/symbol/` and `branding/exports/lockup/`.
  - **Android app resources:** `app/src/main/res/drawable/ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `ic_launcher_monochrome.xml`, `ic_chompmunk_mark.xml`, and `mipmap-anydpi-v26/ic_launcher.xml`.

## 2. Clear space
Keep a clear zone of **12% of the mark width** (30 units on the 256×256 grid) around the symbol or lockup on all sides. Inside Android adaptive icons, keep the symbol inside the central 66 dp safe zone of the 108 dp viewport.

## 3. Minimum size
| Version | Screen | Print |
|---|---|---|
| Horizontal lockup | 112 px wide | 28 mm wide |
| Stacked lockup | 72 px wide | 20 mm wide |
| Symbol | 16 px (use `chompmunk-symbol-small.svg`) | 6 mm |

## 4. Colour — Warm Acorn & Forest
| Name | HEX | RGB | Approved use |
|---|---|---|---|
| **Acorn Primary** | `#B45309` | `180, 83, 9` | Primary brand accent, light-mode symbol body, interactive highlights |
| **Toasted Acorn** | `#9A3412` | `154, 52, 18` | App-icon tile background, forehead stripe accent |
| **Acorn Bright** | `#F59E0B` | `245, 158, 11` | Dark-mode primary accent & dark-surface symbol body |
| **Warm Cream** | `#FEF3C7` | `254, 243, 199` | Inner ears, puffed cheek highlights, light primary containers |
| **Forest Leaf** | `#15803D` | `21, 128, 61` | Leaf accent on light surfaces, goal-met & healthy balance indicators |
| **Forest Bright** | `#4ADE80` | `74, 222, 128` | Leaf accent on dark surfaces and Toasted Acorn tile |
| **Deep Espresso** | `#27170C` | `39, 23, 12` | Wordmark on light surfaces, eyes & nose on color symbol |

**Approved pairs:**
- Full colour (`#B45309` + `#15803D` + `#FEF3C7`) on white `#FFFFFF` or Warm Cream surface `#FAF7F2`.
- Tile mark (`#FFFFFF` + `#4ADE80` + `#F59E0B`) on Toasted Acorn `#9A3412`.
- Dark mark (`#F59E0B` + `#4ADE80` + `#FEF3C7`) on Espresso Slate `#12100E` / `#1D1916`.
- Monochrome black (`#111111`) on light, or white (`#FFFFFF`) on dark / photography.

## 5. Typography
- **Wordmark:** `Chomp` in Deep Espresso (`#27170C` / `#FFFFFF` on dark) + `munk` in Acorn Primary (`#B45309` / `#F59E0B` on dark), ExtraBold geometric sans (`Inter` / Android system sans).
- **Note:** Lockup SVGs use live `<text>` with `Inter, 'Segoe UI', system-ui, sans-serif`; convert text to outlines in Inkscape/Figma before sending lockups to print vendors. All symbol SVGs and Android vector drawables are 100% pure paths.

## 6. Don'ts
Don't stretch or squash · don't remove the puffed cheeks or leaf accent in full-size marks · don't add drop shadows, outer glows, or gradients · don't place the color mark directly on busy photography without a solid container.

## 7. Legal note
No formal trademark search has been performed. Run a trademark database and reverse-image check before public Play Store launch.
