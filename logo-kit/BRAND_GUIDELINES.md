# Chompmunk — Brand & Logo Guidelines (Chomp Ring)

## 1. The Mark

**Chomp Ring** combines Chompmunk's initial **C**, the app's signature `CalorieRing` progress gauge, and a friendly chipmunk silhouette chomping a fresh green calorie morsel.

- **Symbol masters (`logo-kit/masters/`):** Pure geometric SVG paths (`viewBox="0 0 256 256"`, 19 anchors, `fill-rule="evenodd"`, zero filters/rasters/live text, `svg_audit.py` score **100/100**).
- **Small-size cut:** Use `chompmunk-symbol-small.svg` at **16–24 px** (favicons, browser tabs, Android status/notification icons). Its eye (`r=13`) and morsel (`r=20`) are optically enlarged to stay crisp at tiny sizes.

## 2. Colour Palette

Directly aligned with Chompmunk's Material 3 theme (`app/src/main/java/com/chompmunk/app/ui/theme/Theme.kt`):

| Role | Name | Light Surface HEX | Dark Surface HEX | RGB (Light) |
|---|---|---|---|---|
| **Primary (Ring Body)** | LogoCaramel / LogoHoneyGold | `#D48814` | `#F2B441` | `212, 136, 20` |
| **Accent (Morsel Dot)** | LogoLettuce / LogoLettuceBright | `#4B9634` | `#7CD957` | `75, 150, 52` |
| **Wordmark / Dark Ink** | LogoPlumInk / Off-White | `#2B1422` | `#F7F5FA` | `43, 20, 34` |
| **App Icon Tile** | LogoCaramel (White Mark) | `#D48814` | `#2B1422` (with Gold/Lettuce mark) | `212, 136, 20` |

## 3. Clear Space & Minimum Sizes

- **Clear space:** Maintain a minimum clear space equal to **1× the morsel diameter (`36` units on the 256-unit canvas, ~14% of symbol height)** on all four sides of the symbol or lockup.
- **Minimum digital size:**
  - Symbol (standard): `24 px`
  - Symbol (small-size cut): `16 px`
  - Horizontal lockup: `120 px` wide
- **Minimum print size:** `12 mm` height (symbol), `30 mm` width (horizontal lockup).

## 4. Approved Backgrounds & Variants

- **Light backgrounds (`#FFFFFF`, `#F4F3F8`, `#FEF1CC`):** Use `chompmunk-symbol-color.svg` or `chompmunk-horizontal-color.svg`.
- **Dark backgrounds (`#15141E`, `#1F1D2B`, `#2B1422`):** Use `chompmunk-symbol-dark.svg` or `chompmunk-horizontal-dark.svg`.
- **Single-colour / Android Monochrome / Print:** Use `-black.svg`, `-white.svg`, or `-mono-d48814.svg`.

## 5. Do Not

- Do not stretch, skew, or rotate the Chomp Ring.
- Do not change the gap or angle between the C mouth and the floating morsel.
- Do not place the light-mode Caramel/Lettuce mark directly on mid-tone orange or green backgrounds without a contrasting container.
- Do not add drop shadows, outer glows, or bevels to the flat mark.

## 6. File Inventory & Handover Notes

- `masters/` — Master SVGs (`chompmunk-symbol-color.svg`, `chompmunk-symbol-dark.svg`, `chompmunk-symbol-small.svg`, `chompmunk-horizontal-color.svg`, `chompmunk-horizontal-dark.svg`, `chompmunk-stacked-color.svg`).
- `variants/symbol/` — Black, white, brand-mono (`#D48814`), square, favicon, app-icon SVGs + 512/1024 px PNGs + full web-icon set (`favicon.ico`, `favicon.svg`, `apple-touch-icon.png`, `icon-192.png`, `icon-512.png`, `maskable-512.png`, `site.webmanifest`, `head-snippet.html`).
- `variants/horizontal/` — Black, white, and mono horizontal lockup SVGs + 1200 px PNGs.
- `presentation-board.html` & `slides/` — 5-slide visual presentation board with app-icon, GitHub README, website, social, browser-tab, and sticker mockups.

### Production Notes
1. **Wordmark outlining:** The symbol masters are 100% pure outlined paths. The horizontal and stacked lockups currently set `"Chompmunk"` as live `<text>` (`'Nunito', 'Quicksand', 'Segoe UI', 'Arial Rounded MT Bold', sans-serif`) for easy iteration; convert text to outlines in Inkscape, Figma, or Illustrator before commercial print production, and verify font licensing for your distribution.
2. **Trademark clearance:** Automated design checks cannot guarantee trademark clearance. Before commercial registration, run a trademark search and reverse-image search in your target regions.
