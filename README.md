# ✈️ SkyFlyer

Fly a plane over Google's photorealistic 3D Earth on Android (CesiumJS in a WebView + native tilt sensing).

- Main menu with a spinning globe: pick New York, Beijing, Tokyo, Paris, London, Dubai, Sydney, San Francisco, Rome or Rio
- **Free flight** or **Hoop levels** (more/smaller hoops and a timer each level; progress is saved per city)
- Tilt controls are relative to how you hold the phone when the countdown ends (⟲ Recenter to reset)
  - rotate / tilt left-right to bank and turn · tip the top edge toward you to climb, away to dive
- Boost button, pause menu, loading screen, adaptive launcher icon

## Setup
1. Get a token at [cesium.com/ion](https://cesium.com/ion/tokens).
2. In ion → **Asset Depot**, add **Google Photorealistic 3D Tiles** to *My Assets*.
3. Local: copy `local.properties.example` → `local.properties` and set `CESIUM_ION_TOKEN`.
   GitHub: add repo secret `CESIUM_ION_TOKEN`; the **Build APK** workflow uploads the APK.
4. Open in Android Studio and Run.

> The token is compiled into the APK – use a scoped token and don't share builds publicly.


Tuning knobs are at the top of `index.html` (`BASE`, `BOOST`, `LOCS`) and in `buildHoops()` (hoop count, radius, spacing, time limit).
Google 3D Tiles are subject to Google Maps Platform and Cesium ion terms; keep attribution visible. Code: MIT.

## Planes & 3D buildings
- Tap the plane button in the menu to switch: **Cesium Air** (detailed glTF), **Fighter Jet** (built in code), **Paper Dart**, **Drone** (glTF), **Classic**.
  glTF models are downloaded from the CesiumJS repo at runtime; to bundle your own, put `air.glb`, `jet.glb` or `drone.glb` in `app/src/main/assets/models/` (they take priority). If a model can't load, the Classic plane is used.
- Buildings come from Google Photorealistic 3D Tiles (real 3D meshes). The **Quality** button trades sharpness for speed. If the Google tiles asset isn't in your ion account, the game falls back to Cesium OSM Buildings (extruded 3D buildings) and says so on the loading screen.
- Cesium Air model: CC-BY, from the CesiumJS sample data.

## Flight model
- Full 3D attitude (quaternion): no pitch/roll limits – loops, barrel rolls, inverted flight and any heading all work.
- **Controls: Assist** (menu): upright flight self-levels and tilt sets bank/climb angle; tilt further (or switch to **Free**) for pure rate control.
- No invisible floor: you can fly right down to the ground. Touch down gently (level, slow, low sink rate – use **BRAKE**) on any flat surface (roads, runways, parking lots, roofs) to land; **BOOST** taxis, pull up above ~250 km/h to take off. Hard hits crash and respawn you at the last safe spot (+5 s in hoop levels).
- Ground height comes from `scene.sampleHeight` (needs WebGL depth textures); tune `GEAR`, `SLOW` and the touchdown limits in `airStep()`.

## v3 additions
- **Throttle slider** (left): 0–100 % sets cruise speed (30–300 m/s); BOOST is an afterburner. Land at low throttle; on the ground throttle drives taxi/take-off.
- **Custom start:** search an address (OpenStreetMap Nominatim) or tap the globe to drop a pin; custom locations start on the ground. The **Start: Air/Ground** toggle works for every city.
- **Cargo missions:** land on the yellow pad to load, take off, land on the green pad to deliver before time runs out. Earnings are saved.
- Buildings are solid: flying into one crashes you (explosion, fire and smoke), then respawn.
- 9 planes: Cesium Air, Fighter Jet, Paper Dart, Drone, Classic, Airliner, Stealth Bomber, Biplane, UFO.
- Performance: MSAA off, lower render resolution and coarser tile detail by default (Quality button), distance-based collision sampling, bounded tile cache.
- Givat Shmuel added.

## v4
- Fixed reversed steering on the ground.
- Menu globe no longer auto-spins; drag to rotate, pinch to zoom (no inertia, no tilt).
- Synthesised sound (engine, wind, boost, hoops, pickup, landing, crash). Needs no asset files.
- ⚙ Settings in the menu: sound/volume, render resolution, tile detail, tilt sensitivity, camera distance, invert pitch, FPS counter (saved on device).

## v5
- Israel presets removed (any place, including Israel, can still be found with the search bar).
- On-screen D-pad flight controls (Settings → Flight controls: Tilt / Buttons / Both).
- Menu panels fade away while you pinch the globe and return afterwards.
- 🌍 Countries panel: drop-downs of countries with one or two landmark names each. Only names are stored; tapping one fills the search bar and runs the search (geocoded at runtime, so no coordinates are stored).
- Settings → Buildings: **Photoreal** (Google 3D tiles – real 3D only where Google has mesh coverage, mostly big cities) or **OSM 3D** (extruded buildings from OpenStreetMap wherever map data exists).

## v6
- Israel presets back (Jerusalem, Tel Aviv, Haifa, Masada, Givat Shmuel) + Israel in the Countries list.
- New planes: **Sufganiyah**, **Latke**, **Choc. Coin** (procedural meshes).
- Reworked sound: per-plane engines (prop / jet with turbine whine / drone / hum), wind, ground rumble, reverb, compressor, bell-style chimes, layered explosion + fire crackle.
- 👁 First-person cockpit view (also key V): canopy frame, artificial horizon, plane model hidden.

## v7
- First-person cockpit and all keyboard handling removed (phone-only game).
- Auto resolution (drops render scale when FPS falls below ~24, recovers when smooth), vibration feedback, pause-menu Settings, Reset-to-defaults.
- HUD heading + PULL UP ground warning, loading-screen tips, saved best stars per level, cash shown in the menu.
