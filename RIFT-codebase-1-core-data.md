# RIFT — Codebase Snapshot (Volume 1: Core, Config, Data & Resources • Build #236 • v1.0.236 • CI Run #182)

## 0. Latest Gradle Build Output (Tail)
```text
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.3.1/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
Calculating task graph as no cached configuration is available for tasks: assembleDebug bundleRelease
> Task :app:generateDebugAssets UP-TO-DATE
> Task :app:preBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :app:mergeDebugNativeDebugMetadata NO-SOURCE
> Task :app:generateDebugResources UP-TO-DATE
> Task :app:processDebugGoogleServices UP-TO-DATE
> Task :app:processReleaseGoogleServices FROM-CACHE
> Task :app:javaPreCompileDebug UP-TO-DATE
> Task :app:packageDebugResources UP-TO-DATE
> Task :app:generateDebugBuildConfig
> Task :app:desugarDebugFileDependencies FROM-CACHE
> Task :app:checkDebugAarMetadata UP-TO-DATE
> Task :app:mapDebugSourceSetPaths UP-TO-DATE
> Task :app:mergeDebugAssets UP-TO-DATE
> Task :app:processDebugNavigationResources UP-TO-DATE
> Task :app:compressDebugAssets FROM-CACHE
> Task :app:parseDebugLocalResources UP-TO-DATE
> Task :app:compileDebugNavigationResources UP-TO-DATE
> Task :app:generateDebugRFile UP-TO-DATE
> Task :app:createDebugCompatibleScreenManifests UP-TO-DATE
> Task :app:extractDeepLinksDebug UP-TO-DATE
> Task :app:checkDebugDuplicateClasses
> Task :app:processDebugMainManifest UP-TO-DATE
> Task :app:mergeLibDexDebug FROM-CACHE
> Task :app:processDebugManifest UP-TO-DATE
> Task :app:processDebugManifestForPackage UP-TO-DATE
> Task :app:mergeDebugResources UP-TO-DATE
> Task :app:mergeDebugJniLibFolders
> Task :app:processDebugResources UP-TO-DATE
> Task :app:validateSigningDebug
> Task :app:writeDebugAppMetadata
> Task :app:writeDebugSigningConfigVersions
> Task :app:preReleaseBuild UP-TO-DATE
> Task :app:mergeDebugNativeLibs
> Task :app:mapReleaseSourceSetPaths
> Task :app:processReleaseNavigationResources FROM-CACHE
> Task :app:compileReleaseNavigationResources FROM-CACHE
> Task :app:generateReleaseResources FROM-CACHE

> Task :app:stripDebugDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so, libdatastore_shared_counter.so. Run with --info option to learn more.

> Task :app:createReleaseCompatibleScreenManifests
> Task :app:extractDeepLinksRelease FROM-CACHE
> Task :app:mergeExtDexDebug FROM-CACHE
> Task :app:checkReleaseAarMetadata
> Task :app:mergeReleaseResources FROM-CACHE
> Task :app:processReleaseMainManifest
> Task :app:packageReleaseResources FROM-CACHE
> Task :app:parseReleaseLocalResources FROM-CACHE
> Task :app:extractReleaseVersionControlInfo
> Task :app:generateReleaseBuildConfig
> Task :app:generateReleaseRFile FROM-CACHE
> Task :app:checkReleaseDuplicateClasses
> Task :app:javaPreCompileRelease FROM-CACHE
> Task :app:desugarReleaseFileDependencies FROM-CACHE
> Task :app:mergeReleaseStartupProfile
> Task :app:processReleaseManifest
> Task :app:processApplicationManifestReleaseForBundle
> Task :app:processReleaseManifestForPackage
> Task :app:mergeExtDexRelease FROM-CACHE
> Task :app:generateReleaseAssets UP-TO-DATE
> Task :app:mergeReleaseAssets
> Task :app:mergeReleaseJniLibFolders
> Task :app:mergeReleaseNativeLibs

> Task :app:stripReleaseDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so, libdatastore_shared_counter.so. Run with --info option to learn more.

> Task :app:writeReleaseAppMetadata
> Task :app:mergeReleaseArtProfile
> Task :app:collectReleaseDependencies
> Task :app:configureReleaseDependencies
> Task :app:extractReleaseNativeSymbolTables FROM-CACHE
> Task :app:parseReleaseIntegrityConfig FROM-CACHE
> Task :app:validateSigningRelease
> Task :app:processReleaseResources
> Task :app:bundleReleaseResources
> Task :app:compileDebugKotlin
> Task :app:compileReleaseKotlin
> Task :app:processDebugJavaRes UP-TO-DATE
> Task :app:processReleaseJavaRes
> Task :app:compileDebugJavaWithJavac
> Task :app:compileReleaseJavaWithJavac
> Task :app:mergeDebugJavaResource
> Task :app:mergeReleaseJavaResource
> Task :app:dexBuilderDebug
> Task :app:dexBuilderRelease
> Task :app:mergeReleaseGlobalSynthetics FROM-CACHE
> Task :app:mergeDexRelease
> Task :app:mergeProjectDexDebug
> Task :app:buildReleasePreBundle
> Task :app:packageDebug
> Task :app:assembleDebug
> Task :app:createDebugApkListingFileRedirect
> Task :app:compileReleaseArtProfile
> Task :app:packageReleaseBundle
> Task :app:signReleaseBundle
> Task :app:bundleRelease
> Task :app:produceReleaseBundleIdeListingFile
> Task :app:createReleaseBundleListingFileRedirect
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_5-1796502006065.json

BUILD SUCCESSFUL in 3m 10s
87 actionable tasks: 49 executed, 19 from cache, 19 up-to-date
Configuration cache entry stored.
```

## 1. Full Repository Manifest
```text
.github/workflows/build-apk.yml                                          |   1196 lines | RIFT-codebase-1-core-data
app/build.gradle.kts                                                     |    171 lines | RIFT-codebase-1-core-data
app/proguard-rules.pro                                                   |     21 lines | RIFT-codebase-1-core-data
app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt          |     22 lines | RIFT-codebase-1-core-data
app/src/main/AndroidManifest.xml                                         |     41 lines | RIFT-codebase-1-core-data
app/src/main/assets/index.html                                           |      1 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/AppCheckConfig.kt                          |     73 lines | RIFT-codebase-1-core-data
app/src/main/java/com/example/MainActivity.kt                            |   5507 lines | RIFT-codebase-1-core-data
app/src/main/java/com/example/RiftApplication.kt                         |    172 lines | RIFT-codebase-1-core-data
app/src/main/java/com/example/data/FirestoreErrorHandler.kt              |     57 lines | RIFT-codebase-1-core-data
app/src/main/java/com/example/data/LocalPilotPrefs.kt                    |   4843 lines | RIFT-codebase-1-core-data
app/src/main/java/com/example/data/RiftBillingManager.kt                 |    236 lines | RIFT-codebase-1-core-data
app/src/main/java/com/example/data/RiftModels.kt                         |   1039 lines | RIFT-codebase-1-core-data
app/src/main/java/com/example/data/RiftRepository.kt                     |   2437 lines | RIFT-codebase-1-core-data
app/src/main/java/com/example/data/RiftUpdateManager.kt                  |    240 lines | RIFT-codebase-1-core-data
app/src/main/java/com/example/data/UgcModeration.kt                      |     65 lines | RIFT-codebase-1-core-data
app/src/main/java/com/example/engine/RiftArenaView.kt                    |   7445 lines | RIFT-codebase-2-engine
app/src/main/java/com/example/engine/RiftCalibrationState.kt             |   2322 lines | RIFT-codebase-2-engine
app/src/main/java/com/example/engine/RiftGameEngine.kt                   |  17574 lines | RIFT-codebase-2-engine
app/src/main/java/com/example/engine/RiftNexusKnowledge.kt               |    182 lines | RIFT-codebase-2-engine
app/src/main/java/com/example/engine/RiftPlayfieldEntityRenderer.kt      |   1349 lines | RIFT-codebase-2-engine
app/src/main/java/com/example/engine/RiftSoundSynthesizer.kt             |   1561 lines | RIFT-codebase-2-engine
app/src/main/java/com/example/engine/RiftSpriteBaker.kt                  |  11648 lines | RIFT-codebase-2-engine
app/src/main/java/com/example/engine/RiftVisualForgeState.kt             |    878 lines | RIFT-codebase-2-engine
app/src/main/java/com/example/engine/ShipSpecs.kt                        |   2720 lines | RIFT-codebase-2-engine
app/src/main/java/com/example/ui/AuthScreen.kt                           |   1163 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/CodexModal.kt                           |      7 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/DossierModal.kt                         |      7 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/HangarModal.kt                          |      8 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/MatchmakingQueueViewModel.kt            |    487 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/NexusAiConsoleModal.kt                  |  17392 lines | RIFT-codebase-3-ui-hub
app/src/main/java/com/example/ui/NexusAiViewModel.kt                     |    675 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/NexusForgeModal.kt                      |      8 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/NexusSpaceGlView.kt                     |   2934 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/RiftCalibrationDialog.kt                |    187 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/RiftChangelogModal.kt                   |   2934 lines | RIFT-codebase-3-ui-hub
app/src/main/java/com/example/ui/RiftHubCardsAndStoreBays.kt             |   2952 lines | RIFT-codebase-3-ui-hub
app/src/main/java/com/example/ui/RiftHudOverlay.kt                       |   2864 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/RiftLiveSubBays.kt                      |   7068 lines | RIFT-codebase-3-ui-hub
app/src/main/java/com/example/ui/RiftShardsStoreModal.kt                 |      7 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/RiftViewModel.kt                        |   1371 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/SettingsModal.kt                        |      7 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/SyndicatesModal.kt                      |      7 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/theme/Color.kt                          |     11 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/theme/Theme.kt                          |     52 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/java/com/example/ui/theme/Type.kt                           |     36 lines | RIFT-codebase-4-ui-forge-hud
app/src/main/res/drawable/ic_launcher_background.xml                     |      5 lines | RIFT-codebase-1-core-data
app/src/main/res/drawable/ic_launcher_foreground.xml                     |      8 lines | RIFT-codebase-1-core-data
app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml                       |      5 lines | RIFT-codebase-1-core-data
app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml                 |      5 lines | RIFT-codebase-1-core-data
app/src/main/res/values/colors.xml                                       |     11 lines | RIFT-codebase-1-core-data
app/src/main/res/values/firebase_applet_config.xml                       |      4 lines | RIFT-codebase-1-core-data
app/src/main/res/values/strings.xml                                      |     20 lines | RIFT-codebase-1-core-data
app/src/main/res/values/themes.xml                                       |      7 lines | RIFT-codebase-1-core-data
app/src/main/res/xml/backup_rules.xml                                    |     13 lines | RIFT-codebase-1-core-data
app/src/main/res/xml/data_extraction_rules.xml                           |     19 lines | RIFT-codebase-1-core-data
app/src/test/java/com/example/ExampleRobolectricTest.kt                  |    122 lines | RIFT-codebase-1-core-data
app/src/test/java/com/example/ExampleUnitTest.kt                         |     16 lines | RIFT-codebase-1-core-data
app/src/test/java/com/example/RiftAuditConsistencyTest.kt                |   4043 lines | RIFT-codebase-1-core-data
app/src/test/java/com/example/RiftViewportSmokeTest.kt                   |   1052 lines | RIFT-codebase-1-core-data
app/src/test/java/com/example/base/FirestoreEmulatorTestBase.kt          |    119 lines | RIFT-codebase-1-core-data
app/src/test/java/com/example/data/RiftRepositoryRuleTest.kt             |    164 lines | RIFT-codebase-1-core-data
build.gradle.kts                                                         |      8 lines | RIFT-codebase-1-core-data
docs/RIFT_Visual_And_Shader_Spec.md                                      |     67 lines | RIFT-codebase-1-core-data
gradle.properties                                                        |     28 lines | RIFT-codebase-1-core-data
gradle/libs.versions.toml                                                |    107 lines | RIFT-codebase-1-core-data
index.html                                                               |      1 lines | RIFT-codebase-4-ui-forge-hud
settings.gradle.kts                                                      |     27 lines | RIFT-codebase-1-core-data
```

## 2. Source Code Files

### FILE: .github/workflows/build-apk.yml
```
name: Build & Publish RIFT APK + Play Store AAB

on:
  push:
    branches: [ "main" ]
  workflow_dispatch:

permissions:
  contents: write

jobs:
  build-android:
    runs-on: ubuntu-latest
    timeout-minutes: 15

    steps:
      - name: Checkout Repository
        uses: actions/checkout@v4
        with:
          fetch-depth: 2

      - name: Unpack & File Uploaded 3D Assets into drawable-nodpi
        run: |
          mkdir -p app/src/main/res/drawable-nodpi
          python3 -c "import PIL" 2>/dev/null || pip3 install --quiet pillow || true
          python3 - <<'PY'
          from __future__ import annotations
          from collections import deque
          import fnmatch
          import io
          import os
          import pathlib
          import re
          import shutil
          import subprocess
          import zipfile

          try:
              from PIL import Image
              HAS_PIL = True
          except Exception:
              Image = None
              HAS_PIL = False

          dest_dir = pathlib.Path("app/src/main/res/drawable-nodpi")
          dest_dir.mkdir(parents=True, exist_ok=True)

          ALLOWED_PREFIXES = (
              "ic_hub_",
              "bg_hub_",
              "bg_arena_",
              "fracture_bulkhead_",
              "ship_",
              "obs_",
              "station_",
              "pod_",
              "wpn_",
              "buff_",
          )
          ALLOWED_EXTS = (".png", ".webp", ".jpg", ".jpeg")
          RESERVED_IDENTIFIERS = {
              "in", "is", "as", "do", "if", "for", "val", "var", "fun",
              "class", "object", "return", "package", "default", "interface",
              "continue", "break", "throw", "try", "when", "while",
              "null", "true", "false",
          }

          def sanitize_drawable_filename(raw_name: str) -> str | None:
              raw_stem, raw_ext = os.path.splitext(raw_name)
              ext = raw_ext.lower()
              if ext not in ALLOWED_EXTS:
                  return None
              stem = re.sub(r"[^a-z0-9_]+", "_", raw_stem.lower()).strip("_")
              stem = re.sub(r"_+", "_", stem).strip("_")
              if not any(stem.startswith(prefix) for prefix in ALLOWED_PREFIXES):
                  return None
              if not stem or stem[0].isdigit() or stem in RESERVED_IDENTIFIERS:
                  stem = f"img_{stem}"
              return f"{stem}{ext}"

          def target_edge_for_stem(stem: str) -> int:
              if stem.startswith("bg_arena_"):
                  return 2048
              if stem.startswith("fracture_bulkhead_"):
                  return 256
              if stem.startswith("ship_"):
                  return 256
              if stem.startswith("station_"):
                  return 384
              if stem.startswith("obs_"):
                  return 224
              if stem.startswith("pod_"):
                  return 160
              if stem.startswith("wpn_") or stem.startswith("buff_"):
                  return 128
              return 256

          def remove_duplicate_stems(stem: str, keep_filename: str) -> None:
              for other_ext in (".png", ".webp", ".jpg", ".jpeg"):
                  cand_name = f"{stem}{other_ext}"
                  if cand_name == keep_filename:
                      continue
                  cand_path = dest_dir / cand_name
                  if cand_path.exists():
                      try:
                          cand_path.unlink()
                      except OSError:
                          pass

          def flood_fill_remove_dark_bg(img: "Image.Image") -> "Image.Image":
              w, h = img.size
              px = img.load()
              visited = bytearray(w * h)
              q: deque[tuple[int, int]] = deque()

              def try_enqueue(x: int, y: int) -> None:
                  idx = y * w + x
                  if visited[idx]:
                      return
                  r, g, b, a = px[x, y]
                  if a == 0 or max(r, g, b) <= 10:
                      visited[idx] = 1
                      q.append((x, y))

              for x in range(w):
                  try_enqueue(x, 0)
                  try_enqueue(x, h - 1)
              for y in range(h):
                  try_enqueue(0, y)
                  try_enqueue(w - 1, y)

              while q:
                  cx, cy = q.popleft()
                  r, g, b, _ = px[cx, cy]
                  px[cx, cy] = (r, g, b, 0)
                  if cx > 0:
                      try_enqueue(cx - 1, cy)
                  if cx + 1 < w:
                      try_enqueue(cx + 1, cy)
                  if cy > 0:
                      try_enqueue(cx, cy - 1)
                  if cy + 1 < h:
                      try_enqueue(cx, cy + 1)
              return img

          def process_and_save_asset(raw_bytes: bytes, clean_name: str) -> tuple[pathlib.Path, bool]:
              stem, ext = os.path.splitext(clean_name)
              if not HAS_PIL:
                  out_path = dest_dir / clean_name
                  out_path.write_bytes(raw_bytes)
                  remove_duplicate_stems(stem, clean_name)
                  return out_path, False

              try:
                  img = Image.open(io.BytesIO(raw_bytes)).convert("RGBA")
              except Exception:
                  out_path = dest_dir / clean_name
                  out_path.write_bytes(raw_bytes)
                  remove_duplicate_stems(stem, clean_name)
                  return out_path, False

              w, h = img.size
              if w <= 0 or h <= 0:
                  out_path = dest_dir / clean_name
                  out_path.write_bytes(raw_bytes)
                  remove_duplicate_stems(stem, clean_name)
                  return out_path, False

              corners = [
                  img.getpixel((0, 0)),
                  img.getpixel((w - 1, 0)),
                  img.getpixel((0, h - 1)),
                  img.getpixel((w - 1, h - 1)),
              ]
              already_transparent = ext in (".png", ".webp") and any(c[3] < 245 for c in corners)
              if already_transparent:
                  out_path = dest_dir / clean_name
                  out_path.write_bytes(raw_bytes)
                  remove_duplicate_stems(stem, clean_name)
                  return out_path, False

              is_raw_black_bg = ext in (".jpg", ".jpeg") or all(
                  c[3] >= 245 and max(c[0], c[1], c[2]) <= 18 for c in corners
              )
              if not is_raw_black_bg:
                  out_path = dest_dir / clean_name
                  out_path.write_bytes(raw_bytes)
                  remove_duplicate_stems(stem, clean_name)
                  return out_path, False

              img = flood_fill_remove_dark_bg(img)
              target_edge = target_edge_for_stem(stem)
              resample_lanczos = getattr(getattr(Image, "Resampling", Image), "LANCZOS")
              if stem.startswith("bg_arena_fracture_wireframe_mask"):
                  # Preserve exact 1:1 circular arena framing without bounding-box re-centering
                  square = img.resize((target_edge, target_edge), resample_lanczos)
              else:
                  bbox = img.getbbox()
                  if bbox:
                      img = img.crop(bbox)
                  cw, ch = img.size
                  pad_side = max(1, int(round(max(cw, ch) / 0.92)))
                  square = Image.new("RGBA", (pad_side, pad_side), (0, 0, 0, 0))
                  square.paste(img, ((pad_side - cw) // 2, (pad_side - ch) // 2), img)
                  square = square.resize((target_edge, target_edge), resample_lanczos)

              if stem.startswith("ship_"):
                  rot_270 = getattr(getattr(Image, "Transpose", Image), "ROTATE_270")
                  square = square.transpose(rot_270)

              out_name = f"{stem}.webp"
              out_path = dest_dir / out_name
              square.save(out_path, format="WEBP", lossless=True, quality=100)
              remove_duplicate_stems(stem, out_name)
              return out_path, True

          def asset_timestamp(path: pathlib.Path) -> float:
              try:
                  res = subprocess.run(
                      ["git", "log", "-1", "--format=%ct", "--", str(path)],
                      capture_output=True,
                      text=True,
                      check=False,
                  )
                  out = res.stdout.strip()
                  if out.isdigit():
                      return float(int(out))
              except Exception:
                  pass
              try:
                  return float(path.stat().st_mtime)
              except Exception:
                  return 0.0

          zip_candidates = []
          for folder in (pathlib.Path("incoming-assets"), pathlib.Path(".")):
              if folder.is_dir():
                  for entry in folder.iterdir():
                      if entry.is_file() and entry.suffix.lower() == ".zip":
                          zip_candidates.append(entry)

          zip_candidates.sort(key=lambda p: (asset_timestamp(p), str(p).lower()))

          cleanup_patterns = (
              "*drawable_nodpi*.zip",
              "*3d_assets*.zip",
              "*3d_drawables*.zip",
              "*rift_assets*.zip",
              "*ship_assets*.zip",
              "*normal_assets*.zip",
          )
          zips_to_remove = []
          loose_moved = []
          extracted_count = 0
          auto_cutout_count = 0

          for zpath in zip_candidates:
              try:
                  with zipfile.ZipFile(zpath, "r") as zf:
                      for member in zf.infolist():
                          if member.is_dir() or member.file_size <= 0:
                              continue
                          pure_path = pathlib.PurePosixPath(member.filename)
                          if "__macosx" in [part.lower() for part in pure_path.parts]:
                              continue
                          base = pure_path.name
                          if not base or base.startswith(".") or base.startswith("._"):
                              continue
                          clean_name = sanitize_drawable_filename(base)
                          if not clean_name:
                              continue
                          with zf.open(member, "r") as src:
                              raw_bytes = src.read()
                          out_path, was_cutout = process_and_save_asset(raw_bytes, clean_name)
                          extracted_count += 1
                          if was_cutout:
                              auto_cutout_count += 1
                          tag = "AUTO-CUTOUT" if was_cutout else "DIRECT"
                          print(f"Filed [{tag}] {zpath}:{member.filename} -> {out_path}")
              except Exception as exc:
                  print(f"Skipping unreadable zip {zpath}: {exc}")

              is_incoming = zpath.parent.name == "incoming-assets"
              low_name = zpath.name.lower()
              matches_asset_zip = any(fnmatch.fnmatch(low_name, pat) for pat in cleanup_patterns)
              if is_incoming or matches_asset_zip:
                  zips_to_remove.append(str(zpath))

          for folder in (pathlib.Path("incoming-assets"), pathlib.Path(".")):
              if folder.is_dir():
                  for entry in sorted(folder.iterdir(), key=lambda p: (asset_timestamp(p), str(p).lower())):
                      if not entry.is_file():
                          continue
                      if entry.name.startswith(".") or entry.name.startswith("._"):
                          continue
                      try:
                          if entry.stat().st_size <= 0:
                              continue
                      except OSError:
                          continue
                      clean_name = sanitize_drawable_filename(entry.name)
                      if not clean_name:
                          continue
                      raw_bytes = entry.read_bytes()
                      out_path, was_cutout = process_and_save_asset(raw_bytes, clean_name)
                      if entry.resolve() != out_path.resolve():
                          try:
                              entry.unlink()
                          except OSError:
                              pass
                          loose_moved.append(str(entry))
                      extracted_count += 1
                      if was_cutout:
                          auto_cutout_count += 1
                      tag = "AUTO-CUTOUT" if was_cutout else "DIRECT"
                      print(f"Moved loose [{tag}] {entry} -> {out_path}")

          pathlib.Path("/tmp/rift_asset_zips_to_remove.txt").write_text(
              "\n".join(zips_to_remove), encoding="utf-8"
          )
          pathlib.Path("/tmp/rift_loose_assets_moved.txt").write_text(
              "\n".join(loose_moved), encoding="utf-8"
          )
          print(
              f"3D & normal-map asset auto-filer complete: extracted={extracted_count}, "
              f"auto_cutout={auto_cutout_count}, cleanup_zips={len(zips_to_remove)}, "
              f"loose_moved={len(loose_moved)}, pillow={HAS_PIL}"
          )
          PY

          if [ -s /tmp/rift_asset_zips_to_remove.txt ]; then
            while IFS= read -r z; do
              [ -n "$z" ] || continue
              git rm -f --ignore-unmatch "$z" || rm -f "$z"
            done < /tmp/rift_asset_zips_to_remove.txt
            rm -f /tmp/rift_asset_zips_to_remove.txt
          fi

          if [ -s /tmp/rift_loose_assets_moved.txt ]; then
            while IFS= read -r f; do
              [ -n "$f" ] || continue
              git rm -f --ignore-unmatch "$f" || true
            done < /tmp/rift_loose_assets_moved.txt
            rm -f /tmp/rift_loose_assets_moved.txt
          fi

          if [ -n "$(git status --porcelain app/src/main/res/drawable-nodpi incoming-assets *.zip *.png *.webp *.jpg *.jpeg 2>/dev/null || true)" ] || [ -n "$(git diff --cached --name-only 2>/dev/null || true)" ]; then
            git config user.name "github-actions[bot]"
            git config user.email "github-actions[bot]@users.noreply.github.com"
            git add -A app/src/main/res/drawable-nodpi
            if [ -d "incoming-assets" ]; then
              git add -A incoming-assets || true
            fi
            git add -u || true
            git commit -m "chore: auto-file uploaded 3D & normal-map drawable-nodpi assets and clean asset zips [skip ci]" || true
            git pull --rebase origin main || true
            git push origin HEAD:main || true
          fi

      - name: Set up JDK 21
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'

      - name: Setup Gradle 9.3.1
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '9.3.1'

      - name: Ensure Persistent Upload Keystore, Export upload_certificate.pem, Firebase Config & Web Client ID
        env:
          GOOGLE_SERVICES_JSON: ${{ secrets.GOOGLE_SERVICES_JSON }}
          RIFT_GOOGLE_SERVICES_JSON: ${{ secrets.RIFT_GOOGLE_SERVICES_JSON }}
          RIFT_FIREBASE_API_KEY: ${{ secrets.RIFT_FIREBASE_API_KEY }}
          RIFT_WEB_CLIENT_ID: ${{ secrets.RIFT_WEB_CLIENT_ID }}
        run: |
          if [ ! -f "debug.keystore" ]; then
            keytool -genkey -v -keystore debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=RIFT Game,O=Syndicate Studios,C=US"
            git config user.name "github-actions[bot]"
            git config user.email "github-actions[bot]@users.noreply.github.com"
            git add -f debug.keystore
            git commit -m "chore: save persistent Android keystore [skip ci]" || true
            git push origin HEAD:main || true
          fi
          echo "Active signing keystore fingerprints:"
          keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android | grep -E "SHA1:|SHA256:" || true
          RIFT_APK_SHA1=$(keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android 2>/dev/null | sed -n 's/.*SHA1:[[:space:]]*\([0-9A-Fa-f:]*\).*/\1/p' | head -n 1)
          if [ -z "$RIFT_APK_SHA1" ]; then
            DETECTED_KEY_ALIAS=$(keytool -list -keystore debug.keystore -storepass android 2>/dev/null | sed -n 's/^\([^,]*\),.*/\1/p' | head -n 1)
            RIFT_APK_SHA1=$(keytool -list -v -keystore debug.keystore -alias "${DETECTED_KEY_ALIAS:-androiddebugkey}" -storepass android -keypass android 2>/dev/null | sed -n 's/.*SHA1:[[:space:]]*\([0-9A-Fa-f:]*\).*/\1/p' | head -n 1)
          fi
          echo "RIFT_APK_SHA1=${RIFT_APK_SHA1:-UNKNOWN}" >> "$GITHUB_ENV"
          echo "Exported RIFT_APK_SHA1=${RIFT_APK_SHA1:-UNKNOWN} to GITHUB_ENV"
          cp debug.keystore app/debug.keystore || true
          cp debug.keystore my-upload-key.jks || true
          cp debug.keystore app/my-upload-key.jks || true

          rm -f upload_certificate.pem
          if keytool -exportcert -rfc -keystore debug.keystore -alias androiddebugkey -storepass android -file upload_certificate.pem 2>/dev/null; then
            echo "Exported PEM public certificate upload_certificate.pem from debug.keystore (alias: androiddebugkey)."
          elif [ -f "my-upload-key.jks" ] && keytool -exportcert -rfc -keystore my-upload-key.jks -alias upload -storepass "${STORE_PASSWORD:-android}" -file upload_certificate.pem 2>/dev/null; then
            echo "Exported PEM public certificate upload_certificate.pem from my-upload-key.jks (alias: upload)."
          else
            DETECTED_ALIAS=$(keytool -list -keystore debug.keystore -storepass android | sed -n 's/^\([^,]*\),.*/\1/p' | head -n 1)
            keytool -exportcert -rfc -keystore debug.keystore -alias "${DETECTED_ALIAS:-androiddebugkey}" -storepass android -file upload_certificate.pem
            echo "Exported PEM public certificate upload_certificate.pem from debug.keystore (alias: ${DETECTED_ALIAS:-androiddebugkey})."
          fi
          if [ ! -s "upload_certificate.pem" ]; then
            echo "ERROR: upload_certificate.pem was not generated or is empty."
            exit 1
          fi
          echo "=== upload_certificate.pem Public Certificate Fingerprints (Google Play Upload Key Reset) ==="
          keytool -printcert -file upload_certificate.pem | grep -E "Owner:|Issuer:|Serial number:|Valid from:|SHA1:|SHA256:" || true

          python3 - <<'PY'
          import base64
          import json
          import os
          import pathlib

          gs_path = pathlib.Path("app/google-services.json")
          raw_secret = (
              os.environ.get("GOOGLE_SERVICES_JSON", "").strip()
              or os.environ.get("RIFT_GOOGLE_SERVICES_JSON", "").strip()
          )
          web_cid = os.environ.get("RIFT_WEB_CLIENT_ID", "").strip()
          api_key = os.environ.get("RIFT_FIREBASE_API_KEY", "").strip()

          if raw_secret:
              decoded = raw_secret
              if not raw_secret.startswith("{"):
                  try:
                      decoded = base64.b64decode(raw_secret).decode("utf-8")
                  except Exception:
                      decoded = raw_secret
              parsed = json.loads(decoded)
              gs_path.write_text(json.dumps(parsed, indent=2), encoding="utf-8")
              print("Materialized app/google-services.json from repository secret.")
          elif not gs_path.exists() and api_key:
              effective_cid = web_cid or ("000000000000-placeholder." + "apps.googleusercontent.com")
              synthesized = {
                  "project_info": {
                      "project_number": "65019105126",
                      "project_id": "gen-lang-client-0921275231",
                      "storage_bucket": "gen-lang-client-0921275231.firebasestorage.app",
                  },
                  "client": [
                      {
                          "client_info": {
                              "mobilesdk_app_id": "1:65019105126:android:25130544cd475e527cc2a7",
                              "android_client_info": {"package_name": "com.game.rift"},
                          },
                          "oauth_client": [
                              {
                                  "client_id": effective_cid,
                                  "client_type": 3,
                              }
                          ],
                          "api_key": [{"current_key": api_key}],
                          "services": {
                              "appinvite_service": {
                                  "other_platform_oauth_client": [
                                      {"client_id": effective_cid, "client_type": 3}
                                  ]
                              }
                          },
                      }
                  ],
                  "configuration_version": "1",
              }
              gs_path.write_text(json.dumps(synthesized, indent=2), encoding="utf-8")
              print("Synthesized app/google-services.json for com.game.rift from RIFT_FIREBASE_API_KEY.")

          if gs_path.exists():
              data = json.loads(gs_path.read_text(encoding="utf-8"))
              clients = data.get("client", [])
              has_rift_pkg = any(
                  c.get("client_info", {}).get("android_client_info", {}).get("package_name") == "com.game.rift"
                  for c in clients
              )
              if not has_rift_pkg and clients:
                  clients[0].setdefault("client_info", {}).setdefault("android_client_info", {})["package_name"] = "com.game.rift"
                  for oc in clients[0].get("oauth_client", []):
                      if "android_info" in oc:
                          oc["android_info"]["package_name"] = "com.game.rift"
              has_type_3 = False
              for c in clients:
                  if c.get("client_info", {}).get("android_client_info", {}).get("package_name") == "com.game.rift":
                      for oc in c.get("oauth_client", []):
                          if oc.get("client_type") == 3:
                              has_type_3 = True
                              if web_cid:
                                  oc["client_id"] = web_cid
                      if not has_type_3 and web_cid:
                          c.setdefault("oauth_client", []).append({"client_id": web_cid, "client_type": 3})
                          has_type_3 = True
                      for oc in c.get("services", {}).get("appinvite_service", {}).get("other_platform_oauth_client", []):
                          if oc.get("client_type") == 3 and web_cid:
                              oc["client_id"] = web_cid
              gs_path.write_text(json.dumps(data, indent=2), encoding="utf-8")
              fallback_xml = pathlib.Path("app/src/main/res/values/auth_fallback.xml")
              if has_type_3:
                  if fallback_xml.exists():
                      fallback_xml.unlink()
              else:
                  fallback_cid = web_cid or ("000000000000-placeholder." + "apps.googleusercontent.com")
                  fallback_xml.parent.mkdir(parents=True, exist_ok=True)
                  fallback_xml.write_text(
                      '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
                      f'    <string name="default_web_client_id" translatable="false">{fallback_cid}</string>\n'
                      '</resources>\n',
                      encoding="utf-8",
                  )
          else:
              fallback_cid = web_cid or ("000000000000-placeholder." + "apps.googleusercontent.com")
              fallback_xml = pathlib.Path("app/src/main/res/values/auth_fallback.xml")
              fallback_xml.parent.mkdir(parents=True, exist_ok=True)
              fallback_xml.write_text(
                  '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
                  f'    <string name="default_web_client_id" translatable="false">{fallback_cid}</string>\n'
                  '</resources>\n',
                  encoding="utf-8",
              )
              print("WARNING: app/google-services.json not present; set GOOGLE_SERVICES_JSON secret in GitHub for cloud Google Sign-In.")
          PY

          if [ ! -f "app/src/main/res/values/firebase_applet_config.xml" ]; then
            mkdir -p app/src/main/res/values
            printf '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <string name="firestore_database_id" translatable="false">ai-studio-android-e89169ef-97d3-4e29-8d52-8ef180c62ff3</string>\n</resources>\n' > app/src/main/res/values/firebase_applet_config.xml
          fi

      - name: Set Package ID to com.game.rift, Verify versionCode >= 108 & Point Release Signing to Keystore
        run: |
          sed -i 's/applicationId = "[^"]*"/applicationId = "com.game.rift"/g' app/build.gradle.kts
          sed -i 's/signingConfigs.getByName("release")/signingConfigs.findByName("debugConfig") ?: signingConfigs.getByName("debug")/g' app/build.gradle.kts
          sed -i 's/signingConfigs.findByName("release")/signingConfigs.findByName("debugConfig") ?: signingConfigs.getByName("debug")/g' app/build.gradle.kts
          sed -i 's/signingConfigs\["release"\]/signingConfigs.findByName("debugConfig") ?: signingConfigs.getByName("debug")/g' app/build.gradle.kts
          APP_ID=$(sed -n 's/.*applicationId *= *"\([^"]*\)".*/\1/p' app/build.gradle.kts | head -n 1)
          APP_VERSION_CODE=$(sed -n 's/.*versionCode *= *\([0-9][0-9]*\).*/\1/p' app/build.gradle.kts | head -n 1)
          APP_VERSION_NAME=$(sed -n 's/.*versionName *= *"\([^"]*\)".*/\1/p' app/build.gradle.kts | head -n 1)
          if [ "$APP_ID" != "com.game.rift" ]; then
            echo "ERROR: Expected applicationId com.game.rift for Play Console build, got '$APP_ID'"
            exit 1
          fi
          if [ -z "$APP_VERSION_CODE" ] || [ "$APP_VERSION_CODE" -lt 108 ]; then
            echo "ERROR: Expected versionCode >= 108 in app/build.gradle.kts, got '$APP_VERSION_CODE'"
            exit 1
          fi
          echo "RIFT_APP_ID=$APP_ID" >> "$GITHUB_ENV"
          echo "RIFT_VERSION_CODE=$APP_VERSION_CODE" >> "$GITHUB_ENV"
          echo "RIFT_VERSION_NAME=$APP_VERSION_NAME" >> "$GITHUB_ENV"
          echo "Verified RIFT Play Console build applicationId=$APP_ID versionCode=$APP_VERSION_CODE versionName=$APP_VERSION_NAME"

      - name: Run Deterministic Unit & Viewport Smoke Harness
        env:
          GRADLE_OPTS: "-Dorg.gradle.daemon=false -Dorg.gradle.jvmargs=-Xmx4g"
        run: |
          set -o pipefail
          gradle testDebugUnitTest --no-daemon 2>&1 | tee gradle-test.log

      - name: Build Debug APK & Signed Release AAB
        env:
          GRADLE_OPTS: "-Dorg.gradle.daemon=false -Dorg.gradle.jvmargs=-Xmx4g"
          RIFT_TELEMETRY_WEBHOOK_URL: ${{ secrets.RIFT_TELEMETRY_WEBHOOK_URL }}
          RIFT_TELEMETRY_TOKEN: ${{ secrets.RIFT_TELEMETRY_TOKEN }}
        run: |
          set -o pipefail
          gradle assembleDebug bundleRelease --no-daemon 2>&1 | tee gradle-build.log

      - name: Bundle Live Codebase & Build Log for Gemini Review
        if: always()
        run: |
          set -euo pipefail
          rm -f RIFT-codebase*.md
          FENCE=$(printf '\x60\x60\x60')
          SNAP_VER="${RIFT_VERSION_CODE:-${{ github.run_number }}}"
          SNAP_NAME="${RIFT_VERSION_NAME:-1.0.${SNAP_VER}}"
          MAX_BYTES=1400000

          SEARCH_PATHS=()
          for candidate in .github docs app public index.html build.gradle.kts settings.gradle.kts gradle.properties gradle/libs.versions.toml; do
            if [ -e "$candidate" ]; then
              SEARCH_PATHS+=("$candidate")
            fi
          done

          FILE_LIST=$(mktemp)
          trap 'rm -f "$FILE_LIST"' EXIT

          if [ "${#SEARCH_PATHS[@]}" -gt 0 ]; then
            find "${SEARCH_PATHS[@]}" -type f \
              \( -name "*.kt" -o -name "*.kts" -o -name "*.xml" -o -name "*.json" -o -name "*.md" -o -name "*.yml" -o -name "*.yaml" -o -name "*.html" -o -name "*.js" -o -name "*.css" -o -name "*.pro" -o -name "*.properties" -o -name "*.toml" \) \
              -not -path "*/build/*" \
              -not -path "*/.gradle/*" \
              -not -name "*google-services*.json" \
              -not -path "*/auth_fallback.xml" \
              -not -name "*local.properties" \
              -not -name "*.jks" \
              -not -name "*.keystore" \
              -not -name "*.pem" \
              -not -name "RIFT-codebase*.md" \
              2>/dev/null | sed 's|^\./||' | LC_ALL=C sort -u > "$FILE_LIST"
          else
            : > "$FILE_LIST"
          fi

          volume_for_file() {
            case "$1" in
              app/src/main/java/com/example/engine/*)
                echo "RIFT-codebase-2-engine"
                ;;
              app/src/main/java/com/example/ui/NexusAiConsoleModal.kt|app/src/main/java/com/example/ui/RiftHubCardsAndStoreBays.kt|app/src/main/java/com/example/ui/RiftLiveSubBays.kt|app/src/main/java/com/example/ui/RiftChangelogModal.kt)
                echo "RIFT-codebase-3-ui-hub"
                ;;
              app/src/main/java/com/example/ui/*|app/src/main/assets/*|public/*|index.html)
                echo "RIFT-codebase-4-ui-forge-hud"
                ;;
              .github/*|docs/*|build.gradle.kts|settings.gradle.kts|gradle.properties|gradle/*|app/build.gradle.kts|app/proguard-rules.pro|app/src/main/AndroidManifest.xml|app/src/main/java/com/example/data/*|app/src/main/java/com/example/*.kt|app/src/main/res/*|app/src/test/*|app/src/androidTest/*)
                echo "RIFT-codebase-1-core-data"
                ;;
              *)
                echo "RIFT-codebase-4-ui-forge-hud"
                ;;
            esac
          }

          {
            echo "# RIFT — Codebase Snapshot (Volume 1: Core, Config, Data & Resources • Build #${SNAP_VER} • v${SNAP_NAME} • CI Run #${{ github.run_number }})"
            echo ""
            echo "## 0. Latest Gradle Build Output (Tail)"
            echo "${FENCE}text"
            tail -n 140 gradle-build.log 2>/dev/null || echo "No gradle log found"
            echo "${FENCE}"
            echo ""
            echo "## 1. Full Repository Manifest"
            echo "${FENCE}text"
            while IFS= read -r mf; do
              [ -n "$mf" ] || continue
              lines=$(wc -l < "$mf" | tr -d ' ')
              vol=$(volume_for_file "$mf")
              printf "%-72s | %6s lines | %s\n" "$mf" "$lines" "$vol"
            done < "$FILE_LIST"
            echo "${FENCE}"
            echo ""
            echo "## 2. Source Code Files"
          } > RIFT-codebase-1-core-data.md

          {
            echo "# RIFT — Codebase Snapshot (Volume 2: Engine & Rendering • Build #${SNAP_VER} • v${SNAP_NAME} • CI Run #${{ github.run_number }})"
            echo ""
            echo "## Source Code Files"
          } > RIFT-codebase-2-engine.md

          {
            echo "# RIFT — Codebase Snapshot (Volume 3: Hub UI, Overwatch & Changelog • Build #${SNAP_VER} • v${SNAP_NAME} • CI Run #${{ github.run_number }})"
            echo ""
            echo "## Source Code Files"
          } > RIFT-codebase-3-ui-hub.md

          {
            echo "# RIFT — Codebase Snapshot (Volume 4: Star Forge, HUD, Assets & Auxiliary UI • Build #${SNAP_VER} • v${SNAP_NAME} • CI Run #${{ github.run_number }})"
            echo ""
            echo "## Source Code Files"
          } > RIFT-codebase-4-ui-forge-hud.md

          declare -A VOL_PART=(
            ["RIFT-codebase-1-core-data"]=1
            ["RIFT-codebase-2-engine"]=1
            ["RIFT-codebase-3-ui-hub"]=1
            ["RIFT-codebase-4-ui-forge-hud"]=1
          )
          declare -A VOL_COUNT=(
            ["RIFT-codebase-1-core-data"]=0
            ["RIFT-codebase-2-engine"]=0
            ["RIFT-codebase-3-ui-hub"]=0
            ["RIFT-codebase-4-ui-forge-hud"]=0
          )

          while IFS= read -r f; do
            [ -n "$f" ] || continue
            base=$(volume_for_file "$f")
            part="${VOL_PART[$base]}"
            count="${VOL_COUNT[$base]}"
            if [ "$part" -eq 1 ]; then
              out_file="${base}.md"
            else
              out_file="${base}-part${part}.md"
            fi
            cur_bytes=$(wc -c < "$out_file" | tr -d ' ')
            file_bytes=$(wc -c < "$f" | tr -d ' ')
            if [ "$count" -gt 0 ] && [ $((cur_bytes + file_bytes)) -gt "$MAX_BYTES" ]; then
              part=$((part + 1))
              VOL_PART[$base]="$part"
              VOL_COUNT[$base]=0
              count=0
              out_file="${base}-part${part}.md"
              {
                echo "# RIFT — Codebase Snapshot (${base} • Part ${part} • Build #${SNAP_VER} • v${SNAP_NAME} • CI Run #${{ github.run_number }})"
                echo ""
                echo "## Source Code Files (Continued)"
              } > "$out_file"
            fi
            {
              echo ""
              echo "### FILE: $f"
              echo "$FENCE"
              cat "$f"
              echo ""
              echo "$FENCE"
            } >> "$out_file"
            VOL_COUNT[$base]=$((count + 1))
          done < "$FILE_LIST"

          ls -lh RIFT-codebase-*.md

          git config user.name "github-actions[bot]"
          git config user.email "github-actions[bot]@users.noreply.github.com"
          git rm -f --ignore-unmatch RIFT-codebase.md >/dev/null 2>&1 || true
          git add -f RIFT-codebase-*.md
          git commit -m "chore: update 4-volume RIFT codebase snapshot (Build #${SNAP_VER} • v${SNAP_NAME} • CI Run #${{ github.run_number }})" || true
          git push -f origin HEAD:refs/heads/snapshot

      - name: Sync Live Codebase, Build Diff & Slices to Google Drive
        if: always()
        continue-on-error: true
        env:
          RIFT_DRIVE_WEBHOOK_URL: ${{ secrets.RIFT_DRIVE_WEBHOOK_URL }}
          RIFT_DRIVE_SYNC_SECRET: ${{ secrets.RIFT_DRIVE_SYNC_SECRET }}
          RIFT_RUN_NUMBER: ${{ github.run_number }}
          RIFT_COMMIT_SHA: ${{ github.sha }}
        run: |
          python3 - <<'PY'
          import json
          import os
          import pathlib
          import re
          import subprocess
          import sys
          import urllib.error
          import urllib.request

          SLICE_MAX_BYTES = 155000
          LARGE_FILE_THRESHOLD = 145000
          CHUNK_TARGET_BYTES = 140000
          DIFF_MAX_BYTES = 110000
          MAX_FILES_PER_BATCH = 4
          MAX_BATCH_PAYLOAD_BYTES = 1800000
          FENCE = "`" * 3

          ALLOWED_EXTS = {
              ".kt", ".kts", ".xml", ".json", ".md", ".yml", ".yaml",
              ".html", ".js", ".css", ".pro", ".properties", ".toml",
          }
          SEARCH_ROOTS = [
              ".github",
              "docs",
              "app",
              "public",
              "index.html",
              "build.gradle.kts",
              "settings.gradle.kts",
              "gradle.properties",
              "gradle/libs.versions.toml",
          ]

          def utf8_len(text: str) -> int:
              return len(text.encode("utf-8"))

          def truncate_utf8(text: str, max_bytes: int, suffix: str) -> str:
              if utf8_len(text) <= max_bytes:
                  return text
              suffix_bytes = utf8_len(suffix)
              budget = max(0, max_bytes - suffix_bytes)
              raw = text.encode("utf-8")[:budget]
              cut = raw.decode("utf-8", errors="ignore")
              last_nl = cut.rfind("\n")
              if last_nl > 0 and last_nl >= int(len(cut) * 0.75):
                  cut = cut[:last_nl]
              return cut + suffix

          def run_git(args):
              try:
                  res = subprocess.run(
                      ["git"] + args,
                      capture_output=True,
                      text=True,
                      encoding="utf-8",
                      errors="replace",
                      check=False,
                  )
                  return res.returncode, res.stdout
              except Exception:
                  return 1, ""

          raw_url = os.environ.get("RIFT_DRIVE_WEBHOOK_URL", "").strip()
          secret = os.environ.get("RIFT_DRIVE_SYNC_SECRET", "").strip()
          url_match = re.search(
              r"https?://script\.google\.com/macros/s/[A-Za-z0-9_-]+/exec",
              raw_url,
              re.IGNORECASE,
          )
          if not url_match or not secret:
              print("Skipping Google Drive sync (RIFT_DRIVE_WEBHOOK_URL or RIFT_DRIVE_SYNC_SECRET not set).")
              sys.exit(0)
          webhook_url = re.sub(r"^https?://", "https://", url_match.group(0), flags=re.IGNORECASE)

          run_number = os.environ.get("RIFT_RUN_NUMBER", "").strip() or "0"
          commit_sha = os.environ.get("RIFT_COMMIT_SHA", "").strip() or "unknown"
          snap_ver = os.environ.get("RIFT_VERSION_CODE", "").strip() or run_number
          snap_name = os.environ.get("RIFT_VERSION_NAME", "").strip() or f"1.0.{snap_ver}"

          def is_excluded(rel: str, path_obj: pathlib.Path) -> bool:
              norm = "/" + rel.lstrip("/")
              lower = norm.lower()
              name = path_obj.name
              if "/build/" in lower or "/.gradle/" in lower:
                  return True
              if "google-services" in lower:
                  return True
              if lower.endswith("/auth_fallback.xml") or name.lower() == "auth_fallback.xml":
                  return True
              if "local.properties" in lower:
                  return True
              if path_obj.suffix.lower() in {".jks", ".keystore", ".pem"}:
                  return True
              if (
                  name.startswith("RIFT-codebase")
                  or name.startswith("RIFT-slice")
                  or name.startswith("00-")
                  or rel.startswith("RIFT-codebase")
                  or rel.startswith("RIFT-slice")
                  or rel.startswith("00-")
              ):
                  return True
              return False

          discovered = set()
          for root_str in SEARCH_ROOTS:
              root_path = pathlib.Path(root_str)
              if not root_path.exists():
                  continue
              if root_path.is_file():
                  rel = root_path.as_posix().removeprefix("./")
                  if root_path.suffix.lower() in ALLOWED_EXTS and not is_excluded(rel, root_path):
                      discovered.add(rel)
              else:
                  for p in root_path.rglob("*"):
                      if not p.is_file():
                          continue
                      rel = p.as_posix().removeprefix("./")
                      if p.suffix.lower() in ALLOWED_EXTS and not is_excluded(rel, p):
                          discovered.add(rel)

          source_files = sorted(discovered)

          def slice_header(idx: int) -> str:
              return (
                  f"# RIFT — Live Codebase Slice {idx:02d} "
                  f"(Build #{snap_ver} • v{snap_name} • CI Run #{run_number})\n\n"
              )

          slices = []
          slice_state = {"idx": 1, "buf": slice_header(1), "items": 0}

          def flush_slice():
              if slice_state["items"] > 0:
                  slices.append((f"RIFT-slice-{slice_state['idx']:02d}.md", slice_state["buf"]))
                  slice_state["idx"] += 1
                  slice_state["buf"] = slice_header(slice_state["idx"])
                  slice_state["items"] = 0

          def append_block(block: str) -> str:
              if slice_state["items"] > 0 and utf8_len(slice_state["buf"]) + utf8_len(block) > SLICE_MAX_BYTES:
                  flush_slice()
              slice_state["buf"] += block
              slice_state["items"] += 1
              return f"RIFT-slice-{slice_state['idx']:02d}.md"

          file_records = []
          for rel in source_files:
              text = pathlib.Path(rel).read_text(encoding="utf-8", errors="replace")
              byte_count = utf8_len(text)
              lines = text.splitlines(keepends=True)
              total_lines = len(lines)
              body_text = text if (not text or text.endswith("\n")) else (text + "\n")
              whole_block = (
                  f"### FILE: {rel} (Lines 1..{total_lines})\n"
                  f"{FENCE}\n"
                  f"{body_text}"
                  f"{FENCE}\n\n"
              )
              locations = []
              if byte_count <= LARGE_FILE_THRESHOLD and utf8_len(whole_block) <= LARGE_FILE_THRESHOLD:
                  target_slice = append_block(whole_block)
                  locations.append(f"{target_slice} (Lines 1..{total_lines})")
              else:
                  chunks = []
                  cur_chunk_lines = []
                  cur_chunk_bytes = 0
                  chunk_start = 1
                  for line_no, line in enumerate(lines, start=1):
                      line_bytes = utf8_len(line)
                      if cur_chunk_lines and (cur_chunk_bytes + line_bytes > CHUNK_TARGET_BYTES):
                          chunks.append((chunk_start, line_no - 1, "".join(cur_chunk_lines)))
                          cur_chunk_lines = [line]
                          cur_chunk_bytes = line_bytes
                          chunk_start = line_no
                      else:
                          cur_chunk_lines.append(line)
                          cur_chunk_bytes += line_bytes
                  if cur_chunk_lines:
                      chunks.append((chunk_start, total_lines, "".join(cur_chunk_lines)))
                  total_parts = len(chunks)
                  for part_idx, (start_ln, end_ln, chunk_text) in enumerate(chunks, start=1):
                      chunk_body = chunk_text if (not chunk_text or chunk_text.endswith("\n")) else (chunk_text + "\n")
                      chunk_block = (
                          f"### FILE: {rel} (Part {part_idx}/{total_parts} • Lines {start_ln}..{end_ln} of {total_lines})\n"
                          f"{FENCE}\n"
                          f"{chunk_body}"
                          f"{FENCE}\n\n"
                      )
                      target_slice = append_block(chunk_block)
                      locations.append(f"{target_slice} (Lines {start_ln}..{end_ln})")
              file_records.append((rel, total_lines, byte_count, locations))

          flush_slice()
          for s_name, s_content in slices:
              s_bytes = utf8_len(s_content)
              if s_bytes > SLICE_MAX_BYTES:
                  raise RuntimeError(f"Slice {s_name} exceeded {SLICE_MAX_BYTES} bytes ({s_bytes})")

          # Build summary & commit diff
          gradle_log_path = pathlib.Path("gradle-build.log")
          if gradle_log_path.exists():
              full_log = gradle_log_path.read_text(encoding="utf-8", errors="replace")
              if "BUILD SUCCESSFUL" in full_log:
                  build_status = "BUILD SUCCESSFUL"
              elif "FAILURE:" in full_log or "BUILD FAILED" in full_log:
                  build_status = "BUILD FAILED"
              else:
                  build_status = "UNKNOWN (log present)"
              log_tail = "\n".join(full_log.splitlines()[-140:])
          else:
              build_status = "NO GRADLE LOG"
              log_tail = "No gradle-build.log found."
          log_tail = truncate_utf8(log_tail, 24000, "\n... [gradle log tail truncated] ...")

          test_log_path = pathlib.Path("gradle-test.log")
          if test_log_path.exists():
              full_test_log = test_log_path.read_text(encoding="utf-8", errors="replace")
              test_log_tail = "\n".join(full_test_log.splitlines()[-80:])
          else:
              test_log_tail = "No gradle-test.log found."
          test_log_tail = truncate_utf8(test_log_tail, 12000, "\n... [gradle test log tail truncated] ...")

          rc_sha, _ = run_git(["rev-parse", "--verify", commit_sha])
          target_ref = commit_sha if (commit_sha != "unknown" and rc_sha == 0) else "HEAD"
          _, git_log_recent = run_git(["log", "-n", "5", "--oneline", target_ref])
          git_log_recent = git_log_recent.strip() or "(git log unavailable)"

          parent_ref = f"{target_ref}~1"
          rc_parent, _ = run_git(["rev-parse", "--verify", parent_ref])
          if rc_parent == 0:
              _, diff_stat = run_git(["diff", "--stat", parent_ref, target_ref])
              _, diff_patch = run_git(["diff", parent_ref, target_ref])
          else:
              _, diff_stat = run_git(["show", "--stat", "--format=short", target_ref])
              diff_patch = "(HEAD~1 unavailable; commit diff skipped)"
          diff_stat = truncate_utf8(diff_stat.strip() or "(no diff stat)", 8000, "\n... [diff stat truncated] ...")
          diff_patch = truncate_utf8(
              diff_patch.strip() or "(empty diff)",
              DIFF_MAX_BYTES,
              "\n... [diff truncated at 110,000 UTF-8 bytes] ...",
          )

          summary_md = (
              f"# RIFT — Build Summary & Commit Diff (Build #{snap_ver} • v{snap_name} • CI Run #{run_number})\n\n"
              f"- **Version:** `v{snap_name}` (`versionCode = {snap_ver}`)\n"
              f"- **Commit SHA:** `{commit_sha}`\n"
              f"- **Gradle Status:** `{build_status}`\n"
              f"- **Indexed Source Files:** `{len(file_records)}`\n"
              f"- **Zero-Truncation Slices:** `{len(slices)}` (all `<= {SLICE_MAX_BYTES}` UTF-8 bytes)\n\n"
              f"## 1. Recent Commits\n"
              f"{FENCE}text\n{git_log_recent}\n{FENCE}\n\n"
              f"## 2. Commit Diff Stat (`{parent_ref}..{target_ref}`)\n"
              f"{FENCE}text\n{diff_stat}\n{FENCE}\n\n"
              f"## 3. Gradle Build Output (Tail)\n"
              f"{FENCE}text\n{log_tail}\n{FENCE}\n\n"
              f"## 3b. Unit & Viewport Smoke Test Output (Tail)\n"
              f"{FENCE}text\n{test_log_tail}\n{FENCE}\n\n"
              f"## 4. Commit Diff (`{parent_ref}..{target_ref}`)\n"
              f"{FENCE}diff\n{diff_patch}\n{FENCE}\n"
          )
          summary_md = truncate_utf8(
              summary_md,
              SLICE_MAX_BYTES,
              f"\n{FENCE}\n\n... [summary capped at 155,000 UTF-8 bytes] ...\n",
          )

          volume_paths = sorted(pathlib.Path(".").glob("RIFT-codebase-*.md"))
          vol_lines = []
          for vp in volume_paths:
              vol_lines.append(f"- `{vp.name}` ({vp.stat().st_size:,} bytes)")
          if not vol_lines:
              vol_lines.append("- (No RIFT-codebase-*.md volumes found on disk)")

          drawable_nodpi_dir = pathlib.Path("app/src/main/res/drawable-nodpi")
          drawable_assets = (
              sorted(
                  [
                      p for p in drawable_nodpi_dir.iterdir()
                      if p.is_file() and p.suffix.lower() in (".png", ".webp")
                  ],
                  key=lambda p: p.name.lower(),
              )
              if drawable_nodpi_dir.exists() and drawable_nodpi_dir.is_dir()
              else []
          )
          asset_lines = [
              f"- `{ap.name}` ({ap.stat().st_size:,} bytes) "
              f"{'[NORMAL/SPEC]' if ap.stem.lower().endswith(('_nrm', '_normal', '_spec')) else '[ALBEDO/3D]'}"
              for ap in drawable_assets
          ]
          if not asset_lines:
              asset_lines.append("- (No authored .png/.webp assets in app/src/main/res/drawable-nodpi yet)")

          table_rows = [
              "| File Path | Lines | UTF-8 Bytes | Slice Locations |",
              "| --- | ---: | ---: | --- |",
          ]
          for rel, total_lines, byte_count, locations in file_records:
              loc_str = ", ".join(f"`{loc}`" for loc in locations)
              table_rows.append(f"| `{rel}` | {total_lines} | {byte_count:,} | {loc_str} |")

          index_md = (
              f"# RIFT — Live Codebase Slice Index (Build #{snap_ver} • v{snap_name} • CI Run #{run_number})\n\n"
              f"- **Version:** `v{snap_name}` (`versionCode = {snap_ver}`)\n"
              f"- **Commit SHA:** `{commit_sha}`\n"
              f"- **Gradle Status:** `{build_status}`\n"
              f"- **Total Indexed Files:** `{len(file_records)}`\n"
              f"- **Total Slices:** `{len(slices)}` (`RIFT-slice-01.md` .. `RIFT-slice-{len(slices):02d}.md`, each `<= {SLICE_MAX_BYTES:,}` bytes)\n\n"
              f"## 4-Volume Codebase Snapshots\n"
              + "\n".join(vol_lines)
              + "\n\n## Drawable-Nodpi Binary Assets\n"
              + "\n".join(asset_lines)
              + "\n\n## Complete File-to-Slice Map\n"
              + "\n".join(table_rows)
              + "\n"
          )
          index_md = truncate_utf8(
              index_md,
              SLICE_MAX_BYTES,
              "\n... [slice index capped at 155,000 UTF-8 bytes] ...\n",
          )

          upload_items = [
              ("00-BUILD-SUMMARY-AND-DIFF.md", summary_md),
              ("00-SLICE-INDEX.md", index_md),
          ]
          upload_items.extend(slices)
          for vp in volume_paths:
              upload_items.append((vp.name, vp.read_text(encoding="utf-8", errors="replace")))

          all_uploaded_names = [name for name, _ in upload_items]

          batches = []
          cur_batch = []
          cur_batch_bytes = 0
          for name, content in upload_items:
              item_bytes = utf8_len(name) + utf8_len(content) + 128
              if name.startswith("RIFT-codebase-"):
                  if cur_batch:
                      batches.append(cur_batch)
                      cur_batch = []
                      cur_batch_bytes = 0
                  batches.append([(name, content)])
                  continue
              if cur_batch and (
                  len(cur_batch) >= MAX_FILES_PER_BATCH
                  or cur_batch_bytes + item_bytes > MAX_BATCH_PAYLOAD_BYTES
              ):
                  batches.append(cur_batch)
                  cur_batch = []
                  cur_batch_bytes = 0
              cur_batch.append((name, content))
              cur_batch_bytes += item_bytes
          if cur_batch:
              batches.append(cur_batch)

          total_batches = len(batches)
          all_prior_ok = True
          succeeded_batches = 0

          print(
              f"Starting Google Drive sync: {len(all_uploaded_names)} files "
              f"({len(slices)} slices, {len(volume_paths)} volumes) across {total_batches} batches."
          )

          for batch_idx, batch in enumerate(batches, start=1):
              is_final = batch_idx == total_batches
              payload = {
                  "secret": secret,
                  "files": [{"name": n, "content": c} for n, c in batch],
              }
              if is_final and all_prior_ok:
                  payload["keepOnly"] = all_uploaded_names

              body_bytes = json.dumps(payload, ensure_ascii=False).encode("utf-8")
              req = urllib.request.Request(
                  webhook_url,
                  data=body_bytes,
                  headers={"Content-Type": "application/json; charset=utf-8"},
                  method="POST",
              )
              batch_names = [n for n, _ in batch]
              try:
                  with urllib.request.urlopen(req, timeout=90) as resp:
                      resp_text = resp.read().decode("utf-8", errors="replace")
                  try:
                      parsed = json.loads(resp_text)
                  except Exception:
                      parsed = {"ok": False, "error": "non-json response"}
                  ok = bool(parsed.get("ok"))
                  written = parsed.get("written", len(batch) if ok else 0)
                  pruned = parsed.get("pruned")
                  prune_note = f" pruned={pruned}" if pruned is not None else ""
                  print(
                      f"Drive sync batch {batch_idx}/{total_batches}: "
                      f"ok={ok} written={written}{prune_note} files={batch_names}"
                  )
                  if ok:
                      succeeded_batches += 1
                  else:
                      all_prior_ok = False
              except urllib.error.HTTPError as exc:
                  all_prior_ok = False
                  print(
                      f"Drive sync batch {batch_idx}/{total_batches}: "
                      f"ok=False written=0 http_status={exc.code} files={batch_names}"
                  )
              except Exception as exc:
                  all_prior_ok = False
                  print(
                      f"Drive sync batch {batch_idx}/{total_batches}: "
                      f"ok=False written=0 error={type(exc).__name__} files={batch_names}"
                  )

          print(
              f"Google Drive sync complete: {succeeded_batches}/{total_batches} batches succeeded "
              f"({len(all_uploaded_names)} total files)."
          )
          if not all_prior_ok:
              sys.exit(1)
          PY

      - name: Collect APK, Play Store AAB & Public Upload Certificate
        run: |
          cp app/build/outputs/apk/debug/app-debug.apk RIFT.apk
          AAB_PATH=$(find app/build/outputs/bundle/release -name "*.aab" | head -n 1)
          cp "$AAB_PATH" RIFT-release.aab
          ls -lh RIFT.apk RIFT-release.aab upload_certificate.pem

      - name: Upload APK, AAB, Upload Certificate & Codebase Snapshot to Artifacts
        uses: actions/upload-artifact@v4
        with:
          name: RIFT-Builds
          path: |
            RIFT.apk
            RIFT-release.aab
            RIFT-codebase-*.md
            upload_certificate.pem

      - name: Remove Stale Single-File Snapshot Asset from Latest Release
        env:
          GH_TOKEN: ${{ secrets.GITHUB_TOKEN }}
        run: |
          gh release delete-asset latest RIFT-codebase.md --yes || true

      - name: Publish APK, Play Store AAB & Codebase Snapshot to GitHub Releases
        uses: softprops/action-gh-release@v2
        with:
          tag_name: latest
          name: "RIFT — Build #${{ env.RIFT_VERSION_CODE }} (v${{ env.RIFT_VERSION_NAME }} • com.game.rift)"
          body: |
            - **Direct Phone Install:** Tap **RIFT.apk** below.
            - **Sideload APK Signing SHA-1 (`com.game.rift` — Firebase Console):** `${{ env.RIFT_APK_SHA1 }}`
            - **Google Play Console Upload:** Download **RIFT-release.aab** (`com.game.rift`, Version Code `${{ env.RIFT_VERSION_CODE }}`, Version Name `${{ env.RIFT_VERSION_NAME }}`).
            - **4-Volume Codebase Snapshot for Gemini:** `RIFT-codebase-1-core-data.md`, `RIFT-codebase-2-engine.md`, `RIFT-codebase-3-ui-hub.md`, `RIFT-codebase-4-ui-forge-hud.md` (plus any auto-split `-partN.md` continuation volumes).
          files: |
            RIFT.apk
            RIFT-release.aab
            RIFT-codebase-*.md
          prerelease: false
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}

```

### FILE: app/build.gradle.kts
```
import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.time.Duration

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  // alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.game.rift"
    minSdk = 24
    targetSdk = 36
    versionCode = 236
    versionName = "1.0.236"

    val telemetryWebhookUrl = (System.getenv("RIFT_TELEMETRY_WEBHOOK_URL") ?: "").trim().replace("\"", "\\\"")
    val telemetryToken = (System.getenv("RIFT_TELEMETRY_TOKEN") ?: "").trim().replace("\"", "\\\"")
    buildConfigField("String", "RIFT_TELEMETRY_WEBHOOK_URL", "\"$telemetryWebhookUrl\"")
    buildConfigField("String", "RIFT_TELEMETRY_TOKEN", "\"$telemetryToken\"")

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.findByName("debugConfig") ?: signingConfigs.getByName("debug")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
  lint {
    checkReleaseBuilds = false
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

tasks.withType<Test> {
  maxHeapSize = "1536m"
  jvmArgs("-XX:MaxMetaspaceSize=384m")
  failFast = true
  timeout.set(Duration.ofMinutes(4))
  val localRobolectricDir =
    file("/home/appuser/.m2/repository/org/robolectric/android-all-instrumented/16-robolectric-13921718-i7")
  if (localRobolectricDir.isDirectory) {
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", localRobolectricDir.absolutePath)
  }
  testLogging {
    events("passed", "failed", "skipped")
  }
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  // implementation(libs.androidx.compose.material.icons.core)
  // implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  // implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  // implementation(libs.androidx.room.ktx)
  // implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  implementation(libs.firebase.firestore)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  implementation(libs.firebase.auth)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)
  implementation(libs.play.app.update)
  implementation(libs.play.app.update.ktx)
  implementation(libs.firebase.appcheck.recaptcha)
  implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  // debugImplementation(libs.androidx.compose.ui.tooling)
  // "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}

```

### FILE: app/proguard-rules.pro
```
# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

```

### FILE: app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt
```
package com.example

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
  @Test
  fun useAppContext() {
    // Context of the app under test.
    val appContext = InstrumentationRegistry.getInstrumentation().targetContext
    assertEquals(BuildConfig.APPLICATION_ID, appContext.packageName)
  }
}

```

### FILE: app/src/main/AndroidManifest.xml
```
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.VIBRATE" />
    <uses-permission android:name="android.permission.RECORD_AUDIO" />

    <uses-feature
        android:name="android.hardware.screen.landscape"
        android:required="false" />

    <application
        android:name=".RiftApplication"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:hardwareAccelerated="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.MyApplication">
        <activity
            android:name=".MainActivity"
            android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize|keyboard|keyboardHidden|uiMode|density"
            android:exported="true"
            android:label="@string/app_name"
            android:screenOrientation="sensorLandscape"
            android:windowSoftInputMode="adjustResize"
            android:theme="@style/Theme.MyApplication">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>

```

### FILE: app/src/main/java/com/example/AppCheckConfig.kt
```
package com.example

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

// App Check contract keys defined by the Firebase SDK and runtime harness.
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
  try {
    // 1. Ensure FirebaseApp is initialized before configuring App Check
    if (FirebaseApp.getApps(context).isEmpty()) {
      FirebaseApp.initializeApp(context)
    }

    if (BuildConfig.DEBUG) {
      // 2. Debug: Read debug token from Intent extra and persist synchronously
      val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

      if (!debugToken.isNullOrEmpty()) {
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val prefs =
          context.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE,
          )
        // CRITICAL: MUST use commit() instead of apply() so the secret is written
        // synchronously before DebugAppCheckProviderFactory reads it.
        prefs
          .edit()
          .putString(DEBUG_SECRET_KEY, debugToken)
          .commit()
        Log.d(TAG, "App Check debug secret configured successfully.")
      } else {
        Log.w(TAG, "No debug token found in Intent extra.")
      }

      FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
        DebugAppCheckProviderFactory.getInstance()
      )
      Log.d(TAG, "DebugAppCheckProviderFactory installed.")
    } else {
      // 3. Release: Look up recaptcha_site_key safely without throwing Resources.NotFoundException
      val resId =
        context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
      if (resId != 0) {
        val siteKey = context.getString(resId)
        if (siteKey.isNotBlank()) {
          FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            RecaptchaAppCheckProviderFactory.getInstance(siteKey)
          )
          Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
        } else {
          Log.e(TAG, "recaptcha_site_key resource string is blank.")
        }
      } else {
        Log.e(TAG, "recaptcha_site_key string resource not found in package.")
      }
    }
  } catch (e: Exception) {
    Log.e(TAG, "Failed to initialize Firebase App Check", e)
  }
}

```

### FILE: app/src/main/java/com/example/MainActivity.kt
```
package com.example

import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CloudCustomGameRoom
import com.example.data.CloudSyncHealth
import com.example.data.FriendPilotEntry
import com.example.data.LivePilotState
import com.example.data.LocalPilotPrefs
import com.example.data.RiftAvailableUpdate
import com.example.data.RiftBillingManager
import com.example.data.RiftRepository
import com.example.data.RiftUpdateManager
import com.example.data.SyndicateChatMessage
import com.example.data.UgcModeration
import com.example.engine.BrickWallEntity
import com.example.engine.CustomGameConfig
import com.example.engine.CustomShipLoadoutSlot
import com.example.engine.FluxCoreOrbState
import com.example.engine.GreenCrate
import com.example.engine.InterdictorBubbleEntity
import com.example.engine.KillFeedEntry
import com.example.engine.MusicSynthArchetype
import com.example.engine.RankedGameMode
import com.example.engine.RiftArenaView
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftCodex
import com.example.engine.RiftGameEngine
import com.example.engine.RiftNexusKnowledge
import com.example.engine.RiftProgressionCatalog
import com.example.engine.RiftSoundSynthesizer
import com.example.engine.RiftSpriteBaker
import com.example.engine.RiftVisualForgeState
import com.example.engine.ShipEntity
import com.example.engine.SpatialAnomalyEntity
import com.example.engine.SyndicateCrestRecipe
import com.example.engine.WallRect
import com.example.ui.ArchiveCodexSubDeck
import com.example.ui.AuthScreen
import com.example.ui.CURRENT_RIFT_BUILD_VERSION
import com.example.ui.MatchmakingQueueStatus
import com.example.ui.MatchmakingQueueViewModel
import com.example.ui.NexusAiConsoleModal
import com.example.ui.NexusAiViewModel
import com.example.ui.NexusCoreNode
import com.example.ui.NexusHubLayoutMode
import com.example.ui.NexusStreamState
import com.example.ui.OverwatchRiftInstance
import com.example.ui.ResonanceCrestIcon
import com.example.ui.RiftCalibrationDialog
import com.example.ui.RiftChangelogModal
import com.example.ui.RiftHudOverlay
import com.example.ui.RiftViewModel
import com.example.ui.SyndicateCitadelSubDeck
import com.example.ui.UiState
import com.example.ui.extractCustomRoomCode
import com.example.ui.isPrivateCustomGame
import com.example.ui.onGoogleSignInClicked
import com.example.ui.signOut
import com.example.ui.theme.MyApplicationTheme
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.InstallStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private sealed interface StagedRiftLaunch {
  data class Ranked(
    val mode: RankedGameMode,
    val teamSizeBracket: Int,
    val sectorInstanceOverride: String? = null,
  ) : StagedRiftLaunch

  data class NewCustom(val config: CustomGameConfig) : StagedRiftLaunch

  data class ExistingCustom(val instanceId: String) : StagedRiftLaunch
}

private data class SuspendedActiveMatchSnapshot(
  val sectorTag: String,
  val activeSectorInstanceOverride: String?,
  val selectedShipId: Int,
  val selectedModeId: String,
  val mode: String,
  val activeRankedMode: RankedGameMode,
  val activeTeamSizeBracket: Int,
  val teamSize: Int,
  val isShipLockedForMatch: Boolean,
  val currentCustomGame: CustomGameConfig?,
  val arenaRadius: Float,
  val westBrigReactorX: Float,
  val eastBrigReactorX: Float,
  val westBrigGeneratorHp: Float,
  val eastBrigGeneratorHp: Float,
  val stasisBreachMatchTimerSec: Float,
  val stasisWestCaptures: Int,
  val stasisEastCaptures: Int,
  val localStasisCaptures: Int,
  val riftAlphaX: Float,
  val riftOmegaX: Float,
  val riftAlphaControlSec: Float,
  val riftOmegaControlSec: Float,
  val riftAlphaLockedBy: Int,
  val riftOmegaLockedBy: Int,
  val riftControlWestScore: Float,
  val riftControlEastScore: Float,
  val riftControlMatchTimerSec: Float,
  val skirmishRound: Int,
  val skirmishWestRoundWins: Int,
  val skirmishEastRoundWins: Int,
  val skirmishWestKills: Int,
  val skirmishEastKills: Int,
  val skirmishRoundTimerSec: Float,
  val skirmishIs1v1Escalated: Boolean,
  val skirmishAbyssalBlend: Float,
  val skirmish1v1AlertBanner: String,
  val skirmish1v1AlertTimer: Float,
  val skirmishReadyCountdownSec: Float,
  val spectatingTargetShipId: String,
  val rivalSyndicateWarTag: String,
  val fluxCoreOrbSnapshot: FluxCoreOrbState,
  val fluxCoreCarrierEntityId: String,
  val localPlayerSnapshot: ShipEntity,
  val nonRemoteShipsSnapshot: List<ShipEntity>,
  val wallsSnapshot: List<WallRect>,
  val greensSnapshot: List<GreenCrate>,
  val anomaliesSnapshot: List<SpatialAnomalyEntity>,
  val brickWallsSnapshot: List<BrickWallEntity>,
  val interdictorBubblesSnapshot: List<InterdictorBubbleEntity>,
  val killFeedSnapshot: List<KillFeedEntry>,
)

private fun captureActiveMatchSnapshot(
  engine: RiftGameEngine,
  selectedShipId: Int,
  selectedModeId: String,
): SuspendedActiveMatchSnapshot {
  return SuspendedActiveMatchSnapshot(
    sectorTag = engine.activeMatchSectorTag(),
    activeSectorInstanceOverride = engine.activeSectorInstanceOverride,
    selectedShipId = selectedShipId,
    selectedModeId = selectedModeId,
    mode = engine.mode,
    activeRankedMode = engine.activeRankedMode,
    activeTeamSizeBracket = engine.activeTeamSizeBracket,
    teamSize = engine.teamSize,
    isShipLockedForMatch = engine.isShipLockedForMatch,
    currentCustomGame = engine.currentCustomGame?.copy(),
    arenaRadius = engine.arenaRadius,
    westBrigReactorX = engine.westBrigReactorX,
    eastBrigReactorX = engine.eastBrigReactorX,
    westBrigGeneratorHp = engine.westBrigGeneratorHp,
    eastBrigGeneratorHp = engine.eastBrigGeneratorHp,
    stasisBreachMatchTimerSec = engine.stasisBreachMatchTimerSec,
    stasisWestCaptures = engine.stasisWestCaptures,
    stasisEastCaptures = engine.stasisEastCaptures,
    localStasisCaptures = engine.localStasisCaptures,
    riftAlphaX = engine.riftAlphaX,
    riftOmegaX = engine.riftOmegaX,
    riftAlphaControlSec = engine.riftAlphaControlSec,
    riftOmegaControlSec = engine.riftOmegaControlSec,
    riftAlphaLockedBy = engine.riftAlphaLockedBy,
    riftOmegaLockedBy = engine.riftOmegaLockedBy,
    riftControlWestScore = engine.riftControlWestScore,
    riftControlEastScore = engine.riftControlEastScore,
    riftControlMatchTimerSec = engine.riftControlMatchTimerSec,
    skirmishRound = engine.skirmishRound,
    skirmishWestRoundWins = engine.skirmishWestRoundWins,
    skirmishEastRoundWins = engine.skirmishEastRoundWins,
    skirmishWestKills = engine.skirmishWestKills,
    skirmishEastKills = engine.skirmishEastKills,
    skirmishRoundTimerSec = engine.skirmishRoundTimerSec,
    skirmishIs1v1Escalated = engine.skirmishIs1v1Escalated,
    skirmishAbyssalBlend = engine.skirmishAbyssalBlend,
    skirmish1v1AlertBanner = engine.skirmish1v1AlertBanner,
    skirmish1v1AlertTimer = engine.skirmish1v1AlertTimer,
    skirmishReadyCountdownSec = engine.skirmishReadyCountdownSec,
    spectatingTargetShipId = engine.spectatingTargetShipId,
    rivalSyndicateWarTag = engine.rivalSyndicateWarTag,
    fluxCoreOrbSnapshot = engine.fluxCoreOrb.copy(),
    fluxCoreCarrierEntityId = engine.fluxCoreCarrierEntityId,
    localPlayerSnapshot = engine.localPlayer.copy(),
    nonRemoteShipsSnapshot = engine.ships.filter { !it.isLocalPlayer && !it.isHuman }.map { it.copy() },
    wallsSnapshot = engine.walls.map { it.copy() },
    greensSnapshot = engine.greens.map { it.copy() },
    anomaliesSnapshot = engine.anomalies.map { it.copy() },
    brickWallsSnapshot = engine.brickWalls.map { it.copy() },
    interdictorBubblesSnapshot = engine.interdictorBubbles.map { it.copy() },
    killFeedSnapshot = engine.killFeed.map { it.copy() },
  )
}

private fun restoreActiveMatchSnapshot(
  engine: RiftGameEngine,
  snap: SuspendedActiveMatchSnapshot,
) {
  engine.isHubOverwatchActive = false
  engine.isEphemeralPracticeRift = false
  engine.practiceTutorialActive = false
  engine.practiceTutorialStepIndex = 0
  engine.practiceTutorialStepJumpFlashSec = 0f
  engine.hasJoinedMatch = true
  engine.isInLobbyStaging = true
  engine.activeSectorInstanceOverride = snap.activeSectorInstanceOverride
  engine.mode = snap.mode
  engine.activeRankedMode = snap.activeRankedMode
  engine.activeTeamSizeBracket = snap.activeTeamSizeBracket
  engine.teamSize = snap.teamSize
  engine.currentCustomGame = snap.currentCustomGame?.copy()
  engine.arenaRadius = snap.arenaRadius
  engine.westBrigReactorX = snap.westBrigReactorX
  engine.eastBrigReactorX = snap.eastBrigReactorX
  engine.westBrigRect.set(
    snap.westBrigReactorX - engine.stasisJailRadius,
    engine.westBrigReactorY - engine.stasisJailRadius,
    snap.westBrigReactorX + engine.stasisJailRadius,
    engine.westBrigReactorY + engine.stasisJailRadius,
  )
  engine.eastBrigRect.set(
    snap.eastBrigReactorX - engine.stasisJailRadius,
    engine.eastBrigReactorY - engine.stasisJailRadius,
    snap.eastBrigReactorX + engine.stasisJailRadius,
    engine.eastBrigReactorY + engine.stasisJailRadius,
  )
  engine.westBrigGeneratorHp = snap.westBrigGeneratorHp
  engine.eastBrigGeneratorHp = snap.eastBrigGeneratorHp
  engine.stasisBreachMatchTimerSec = snap.stasisBreachMatchTimerSec
  engine.stasisWestCaptures = snap.stasisWestCaptures
  engine.stasisEastCaptures = snap.stasisEastCaptures
  engine.localStasisCaptures = snap.localStasisCaptures
  engine.riftAlphaX = snap.riftAlphaX
  engine.riftOmegaX = snap.riftOmegaX
  engine.riftAlphaControlSec = snap.riftAlphaControlSec
  engine.riftOmegaControlSec = snap.riftOmegaControlSec
  engine.riftAlphaLockedBy = snap.riftAlphaLockedBy
  engine.riftOmegaLockedBy = snap.riftOmegaLockedBy
  engine.riftControlWestScore = snap.riftControlWestScore
  engine.riftControlEastScore = snap.riftControlEastScore
  engine.riftControlMatchTimerSec = snap.riftControlMatchTimerSec
  engine.skirmishRound = snap.skirmishRound
  engine.skirmishWestRoundWins = snap.skirmishWestRoundWins
  engine.skirmishEastRoundWins = snap.skirmishEastRoundWins
  engine.skirmishWestKills = snap.skirmishWestKills
  engine.skirmishEastKills = snap.skirmishEastKills
  engine.skirmishRoundTimerSec = snap.skirmishRoundTimerSec
  engine.skirmishIs1v1Escalated = snap.skirmishIs1v1Escalated
  engine.skirmishAbyssalBlend = snap.skirmishAbyssalBlend
  engine.skirmish1v1AlertBanner = snap.skirmish1v1AlertBanner
  engine.skirmish1v1AlertTimer = snap.skirmish1v1AlertTimer
  engine.skirmishReadyCountdownSec = snap.skirmishReadyCountdownSec
  engine.spectatingTargetShipId = snap.spectatingTargetShipId
  engine.rivalSyndicateWarTag = snap.rivalSyndicateWarTag
  engine.fluxCoreOrb.x = snap.fluxCoreOrbSnapshot.x
  engine.fluxCoreOrb.y = snap.fluxCoreOrbSnapshot.y
  engine.fluxCoreOrb.vx = snap.fluxCoreOrbSnapshot.vx
  engine.fluxCoreOrb.vy = snap.fluxCoreOrbSnapshot.vy
  engine.fluxCoreOrb.carrierShipId = snap.fluxCoreOrbSnapshot.carrierShipId
  engine.fluxCoreOrb.holdDurationSec = snap.fluxCoreOrbSnapshot.holdDurationSec
  engine.fluxCoreOrb.overchargeTier = snap.fluxCoreOrbSnapshot.overchargeTier
  engine.fluxCoreOrb.ejectDecelTimerSec = snap.fluxCoreOrbSnapshot.ejectDecelTimerSec
  engine.fluxCoreOrb.pickupImmunitySec = snap.fluxCoreOrbSnapshot.pickupImmunitySec
  engine.fluxCoreOrb.pulsePhase = snap.fluxCoreOrbSnapshot.pulsePhase
  engine.fluxCoreCarrierEntityId = snap.fluxCoreCarrierEntityId

  val lp = engine.localPlayer
  val sp = snap.localPlayerSnapshot
  engine.isShipLockedForMatch = false
  engine.switchLocalPlayerShip(sp.shipId, forceFromHangar = true)
  engine.isShipLockedForMatch = snap.isShipLockedForMatch
  lp.callsign = sp.callsign
  lp.syndicateTag = sp.syndicateTag
  lp.armadaName = sp.armadaName
  lp.freq = sp.freq
  lp.x = sp.x
  lp.y = sp.y
  lp.vx = sp.vx
  lp.vy = sp.vy
  lp.angle = sp.angle
  lp.weaponAngle = sp.weaponAngle
  lp.independentAimActive = sp.independentAimActive
  lp.flux = sp.flux
  lp.maxFlux = sp.maxFlux
  lp.bounty = sp.bounty
  lp.kills = sp.kills
  lp.deaths = sp.deaths
  lp.gunTimer = sp.gunTimer
  lp.bombTimer = sp.bombTimer
  lp.empTimer = sp.empTimer
  lp.respawnTimer = sp.respawnTimer
  lp.deathX = sp.deathX
  lp.deathY = sp.deathY
  lp.afterburning = false
  lp.multifireOn = sp.multifireOn
  lp.repels = sp.repels
  lp.specialWeaponType = sp.specialWeaponType
  lp.specialWeaponCharges = sp.specialWeaponCharges
  lp.specialWeaponStacks = sp.specialWeaponStacks
  lp.multiShotCharges = sp.multiShotCharges
  lp.hasBouncingBulletsUpgrade = sp.hasBouncingBulletsUpgrade
  lp.speedOverchargeStacks = sp.speedOverchargeStacks
  lp.thrustOverchargeStacks = sp.thrustOverchargeStacks
  lp.rechargeOverchargeStacks = sp.rechargeOverchargeStacks
  lp.turnOverchargeStacks = sp.turnOverchargeStacks
  lp.maxFluxOverchargeStacks = sp.maxFluxOverchargeStacks
  lp.sniperOverchargeReady = sp.sniperOverchargeReady
  lp.isCloaked = sp.isCloaked
  lp.rocketBoostTimer = sp.rocketBoostTimer
  lp.phaseDashTimer = sp.phaseDashTimer
  lp.wasInSafeZone = sp.wasInSafeZone
  lp.inSafeZone = sp.inSafeZone
  lp.safeZoneLockoutTimer = sp.safeZoneLockoutTimer
  lp.weaponsLocked = sp.weaponsLocked
  lp.phaseShieldTimer = sp.phaseShieldTimer
  lp.canFire = sp.canFire
  lp.weaponState = sp.weaponState
  lp.blackHoleImmunityTimer = sp.blackHoleImmunityTimer
  lp.phaseRiftCooldownTimer = sp.phaseRiftCooldownTimer
  lp.safeZoneStayTimer = 0f
  lp.playfieldIdleTimer = 0f
  lp.isIdleDraining = false
  lp.matchPresenceTimeSec = sp.matchPresenceTimeSec
  lp.isInStasisBrig = sp.isInStasisBrig
  lp.deathLingerTimer = sp.deathLingerTimer
  lp.pendingRespawnBountyPenalty = sp.pendingRespawnBountyPenalty

  engine.ships.clear()
  engine.ships.add(lp)
  engine.ships.addAll(snap.nonRemoteShipsSnapshot.map { it.copy() })
  engine.walls.clear()
  engine.walls.addAll(snap.wallsSnapshot.map { it.copy() })
  engine.greens.clear()
  engine.greens.addAll(snap.greensSnapshot.map { it.copy() })
  engine.anomalies.clear()
  engine.anomalies.addAll(snap.anomaliesSnapshot.map { it.copy() })
  engine.brickWalls.clear()
  engine.brickWalls.addAll(snap.brickWallsSnapshot.map { it.copy() })
  engine.interdictorBubbles.clear()
  engine.interdictorBubbles.addAll(snap.interdictorBubblesSnapshot.map { it.copy() })
  engine.killFeed.clear()
  engine.killFeed.addAll(snap.killFeedSnapshot.map { it.copy() })
  engine.reattachRemotePilotsToRoster()
}

private const val RIFT_STARTUP_LOG_TAG = "RiftStartup"

private fun ensureSafeFirebaseInitialized(context: Context) {
  RiftApplication.installUncaughtExceptionGuard()
  RiftApplication.ensureSafeFirebaseInitialized(context)
}

private fun safeDefaultFirebaseAuth(context: Context? = null): FirebaseAuth {
  RiftApplication.installUncaughtExceptionGuard()
  if (context != null) {
    RiftApplication.ensureSafeFirebaseInitialized(context)
  }
  return try {
    Firebase.auth
  } catch (t: Throwable) {
    val appCtx =
      context?.applicationContext
        ?: context
        ?: runCatching {
            val atClass = Class.forName("android.app.ActivityThread")
            atClass.getMethod("currentApplication").invoke(null) as? Context
          }
          .getOrNull()
    if (appCtx != null) {
      RiftApplication.ensureSafeFirebaseInitialized(appCtx)
    }
    FirebaseAuth.getInstance()
  }
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  val listener = FirebaseAuth.AuthStateListener { auth ->
    runCatching { trySend(auth.currentUser) }
  }
  val registered =
    try {
      addAuthStateListener(listener)
      true
    } catch (t: Throwable) {
      Log.w(RIFT_STARTUP_LOG_TAG, "AuthStateListener registration skipped; using local state", t)
      trySend(runCatching { currentUser }.getOrNull())
      false
    }
  awaitClose {
    if (registered) {
      runCatching { removeAuthStateListener(listener) }
    }
  }
}

/**
 * Global 960x540 Virtual Reference Viewport Auto-Scaler:
 * Maps UI layout density to a canonical 960x540 (16:9) logical viewport so Rift Hub, side-bays,
 * modals, and HUD controls maintain identical crisp proportions across compact phones, foldables,
 * and high-res tablets (bypassScaling = true is reserved strictly for full-screen Star Forge).
 */
@Composable
fun DeviceAwareModalAutoScaler(
  bypassScaling: Boolean = false,
  content: @Composable () -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val baseDensity = LocalDensity.current
    val scaledDensity =
      if (bypassScaling) {
        remember(baseDensity.density, baseDensity.fontScale) {
          Density(
            density = baseDensity.density,
            fontScale = baseDensity.fontScale.coerceAtMost(1.08f),
          )
        }
      } else {
        val widthPx =
          (if (constraints.hasBoundedWidth) constraints.maxWidth.toFloat() else with(baseDensity) { maxWidth.toPx() })
            .coerceAtLeast(1f)
        val heightPx =
          (if (constraints.hasBoundedHeight) constraints.maxHeight.toFloat() else with(baseDensity) { maxHeight.toPx() })
            .coerceAtLeast(1f)
        val virtualDensity = minOf(widthPx / 960f, heightPx / 540f).coerceAtLeast(0.5f)
        remember(virtualDensity) {
          Density(
            density = virtualDensity,
            fontScale = 1f,
          )
        }
      }
    CompositionLocalProvider(LocalDensity provides scaledDensity) {
      content()
    }
  }
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    RiftApplication.installUncaughtExceptionGuard()
    runCatching { enableEdgeToEdge() }
      .onFailure { Log.w(RIFT_STARTUP_LOG_TAG, "enableEdgeToEdge skipped", it) }
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    ensureSafeFirebaseInitialized(this)
    runCatching {
      if (requestedOrientation != ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
      }
    }.onFailure { Log.w(RIFT_STARTUP_LOG_TAG, "Landscape orientation lock skipped on restricted window", it) }
    runCatching { window?.decorView?.post { hideSystemBars() } }

    try {
      setContent {
        MyApplicationTheme {
          val ctx = LocalContext.current
          var offlineFallbackActive by remember { mutableStateOf(false) }
          val resolvedAuth =
            remember(ctx) {
              runCatching { safeDefaultFirebaseAuth(ctx) }
                .onFailure { RiftApplication.recordNonFatalStartupError("Auth init fallback", it) }
                .getOrNull()
            }
          if (resolvedAuth != null && !offlineFallbackActive) {
            AppNavigation(auth = resolvedAuth)
          } else {
            val fallbackPrefs = remember(ctx) { LocalPilotPrefs(ctx) }
            val fallbackUid =
              remember(fallbackPrefs) {
                runCatching { fallbackPrefs.getOrCreatePermanentDeviceUid() }
                  .getOrElse { "drifter_${System.currentTimeMillis()}" }
              }
            val fallbackCallsign =
              remember(fallbackPrefs) {
                runCatching { fallbackPrefs.getCallsign() }.getOrDefault("DRIFTER")
              }
            RiftArenaScreen(
              currentUserId = fallbackUid,
              initialCallsign = fallbackCallsign,
              isGoogleAuthenticated = false,
              localPrefs = fallbackPrefs,
              onSwitchAccount = { offlineFallbackActive = false },
            )
          }
        }
      }
    } catch (t: Throwable) {
      RiftApplication.recordNonFatalStartupError("MainActivity.setContent failed", t)
    }
  }

  override fun onResume() {
    super.onResume()
    runCatching { RiftSoundSynthesizer.notifyAppForegroundState(true) }
    runCatching { window?.decorView?.post { hideSystemBars() } }
  }

  override fun onPause() {
    runCatching { RiftSoundSynthesizer.notifyAppForegroundState(false) }
    super.onPause()
  }

  override fun onStop() {
    runCatching { RiftSoundSynthesizer.notifyAppForegroundState(false) }
    super.onStop()
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) {
      runCatching { window?.decorView?.post { hideSystemBars() } }
    }
  }

  private fun hideSystemBars() {
    try {
      val decor = window?.decorView ?: return
      val windowInsetsController = WindowCompat.getInsetsController(window, decor)
      windowInsetsController.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
    } catch (t: Throwable) {
      Log.w(RIFT_STARTUP_LOG_TAG, "hideSystemBars skipped", t)
    }
  }
}

@Composable
fun RiftTitleLoadingScreen(
  progress: Float,
  statusLabel: String,
) {
  val clampedProgress = progress.coerceIn(0.05f, 1.0f)
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xFF060D1A))
        .testTag("rift_startup_loading_screen"),
    contentAlignment = Alignment.Center,
  ) {
    // Full-bleed atmospheric backdrop fill so ultrawide phones & 4:3 tablets never show harsh letterbox bars
    Image(
      painter = painterResource(id = R.drawable.rift_title_loading),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      alpha = 0.36f,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.radialGradient(
              colors = listOf(Color(0x22060D1A), Color(0x99040914), Color(0xE602050B)),
            )
          )
    )
    // Full uncropped RIFT key art centered cleanly across any aspect ratio
    Image(
      painter = painterResource(id = R.drawable.rift_title_loading),
      contentDescription = "RIFT Loading Artwork",
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize(),
    )

    // Clean plain-English bottom loading status & progress bar
    Column(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 20.dp, vertical = 14.dp)
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xDB060D1A))
          .border(
            1.dp,
            Brush.horizontalGradient(listOf(Color(0xFF00F5D4), Color(0xFFD946EF), Color(0xFF38BDF8))),
            RoundedCornerShape(10.dp),
          )
          .padding(horizontal = 14.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = statusLabel,
          color = Color(0xFFF8FAFC),
          fontSize = 10.5.sp,
          fontWeight = FontWeight.ExtraBold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
        )
        Text(
          text = "v${BuildConfig.VERSION_NAME}",
          color = Color(0xFF00F5D4),
          fontSize = 10.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
        )
      }
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xFF0F1E36))
      ) {
        Box(
          modifier =
            Modifier.fillMaxHeight()
              .fillMaxWidth(clampedProgress)
              .clip(RoundedCornerShape(3.dp))
              .background(
                Brush.horizontalGradient(
                  listOf(Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFFE879F9))
                )
              )
        )
      }
    }
  }
}

@Composable
private fun RiftUpdateAvailableBanner(
  update: RiftAvailableUpdate,
  onApplyOrDownload: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier =
      modifier
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 12.dp, vertical = 6.dp)
        .widthIn(max = 640.dp)
        .fillMaxWidth()
        .border(
          1.2.dp,
          Brush.horizontalGradient(listOf(Color(0xFF00F5D4), Color(0xFFFACC15))),
          RoundedCornerShape(10.dp),
        )
        .testTag("rift_update_available_banner"),
    color = Color(0xF2060D1A),
    shape = RoundedCornerShape(10.dp),
    tonalElevation = 8.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f).padding(end = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = "NEW RIFT UPDATE AVAILABLE // ${update.versionLabel.uppercase(Locale.US)}",
          color = Color(0xFF00F5D4),
          fontSize = 10.5.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
        )
        Text(
          text = update.headline,
          color = Color(0xFFE2E8F0),
          fontSize = 9.5.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
        )
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = onApplyOrDownload,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Color(0xFF00F5D4),
              contentColor = Color(0xFF030A14),
            ),
          shape = RoundedCornerShape(7.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          modifier = Modifier.height(34.dp).testTag("rift_update_banner_action_btn"),
        ) {
          Text(
            text =
              when {
                update.isPlayUpdateDownloaded -> "RESTART & UPDATE"
                update.isPlayStoreInstall -> "UPDATE ON PLAY"
                else -> "DOWNLOAD UPDATE"
              },
            fontSize = 9.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
          )
        }
        Button(
          onClick = onDismiss,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Color(0xFF0E1D33),
              contentColor = Color(0xFFCBD5E1),
            ),
          border = BorderStroke(1.dp, Color(0xFF475569)),
          shape = RoundedCornerShape(7.dp),
          contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
          modifier = Modifier.height(34.dp).testTag("rift_update_banner_dismiss_btn"),
        ) {
          Text(
            text = "LATER",
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun AppNavigation(
  auth: FirebaseAuth = safeDefaultFirebaseAuth(),
) {
  val context = LocalContext.current
  remember(context) {
    ensureSafeFirebaseInitialized(context)
    true
  }
  val navScope = rememberCoroutineScope { RiftApplication.safeCoroutineExceptionHandler }
  val navCredentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }
  val localPrefs = remember(context) { LocalPilotPrefs(context) }
  val permanentDeviceUid =
    remember(localPrefs) {
      runCatching { localPrefs.getOrCreatePermanentDeviceUid() }
        .getOrElse { "drifter_${System.currentTimeMillis()}" }
    }

  val initialAuthUser = remember(auth) { runCatching { auth.currentUser }.getOrNull() }
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = initialAuthUser)
  var isGuestMode by remember {
    mutableStateOf(runCatching { localPrefs.isGuestBypassEnabled() }.getOrDefault(false))
  }
  var drifterSessionEpoch by remember { mutableIntStateOf(0) }
  var showPreAuthChangelog by remember { mutableStateOf(false) }
  var isStartupAssetsReady by remember { mutableStateOf(false) }
  var startupProgress by remember { mutableFloatStateOf(0.16f) }
  var startupStatusText by remember { mutableStateOf("Loading RIFT Pilot Profile...") }

  val isPlayStoreInstall =
    remember(context) {
      runCatching { RiftUpdateManager.isInstalledFromGooglePlay(context) }.getOrDefault(false)
    }
  val appUpdateManager =
    remember(context, isPlayStoreInstall) {
      if (isPlayStoreInstall && !RiftUpdateManager.isHeadlessOrTestRuntime()) {
        runCatching { AppUpdateManagerFactory.create(context) }.getOrNull()
      } else {
        null
      }
    }
  var availableUpdate by remember { mutableStateOf<RiftAvailableUpdate?>(null) }
  var updateStatusLabel by remember { mutableStateOf("v${BuildConfig.VERSION_NAME} UP TO DATE") }
  var updateBannerDismissed by remember { mutableStateOf(false) }

  val playUpdateLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { _ -> }

  DisposableEffect(appUpdateManager) {
    if (appUpdateManager == null) {
      onDispose { }
    } else {
      val listener = InstallStateUpdatedListener { state ->
        runCatching {
          if (state.installStatus() == InstallStatus.DOWNLOADED) {
            availableUpdate =
              RiftAvailableUpdate(
                versionLabel = "Google Play Update",
                headline = "Update downloaded. Tap Restart & Update to finish installing.",
                downloadUrl = "",
                isPlayStoreInstall = true,
                isPlayUpdateDownloaded = true,
              )
            updateStatusLabel = "PLAY UPDATE READY TO INSTALL"
            updateBannerDismissed = false
          }
        }
      }
      runCatching { appUpdateManager.registerListener(listener) }
      onDispose { runCatching { appUpdateManager.unregisterListener(listener) } }
    }
  }

  val executeUpdateCheck: (Boolean, Boolean) -> Unit = { autoPromptPlay, resetDismiss ->
    navScope.launch {
      try {
        updateStatusLabel = "CHECKING FOR UPDATES..."
        val (foundUpdate, statusMsg) =
          if (isPlayStoreInstall && appUpdateManager != null) {
            RiftUpdateManager.checkAndPromptPlayStoreUpdate(
              appUpdateManager = appUpdateManager,
              launcher = playUpdateLauncher,
              autoLaunchPrompt = autoPromptPlay,
            )
          } else if (!isPlayStoreInstall) {
            RiftUpdateManager.checkDirectReleaseUpdate()
          } else {
            null to "v${BuildConfig.VERSION_NAME} UP TO DATE"
          }
        availableUpdate = foundUpdate
        updateStatusLabel = statusMsg
        if (foundUpdate != null && resetDismiss) {
          updateBannerDismissed = false
        }
      } catch (t: Throwable) {
        Log.w(RIFT_STARTUP_LOG_TAG, "Startup update check skipped", t)
        updateStatusLabel = "v${BuildConfig.VERSION_NAME} UP TO DATE"
      }
    }
  }

  val applyOrDownloadAvailableUpdate: () -> Unit = {
    val upd = availableUpdate
    when {
      upd == null -> executeUpdateCheck(true, true)
      upd.isPlayUpdateDownloaded && appUpdateManager != null -> {
        runCatching { appUpdateManager.completeUpdate() }
      }
      upd.isPlayStoreInstall && appUpdateManager != null -> {
        executeUpdateCheck(true, true)
      }
      upd.downloadUrl.isNotBlank() -> {
        runCatching { RiftUpdateManager.openExternalUpdateUrl(context, upd.downloadUrl) }
      }
    }
  }

  val handleSwitchAccount: () -> Unit = {
    runCatching {
      localPrefs.clearUnscopedCallsignOnAccountSwitch()
      localPrefs.setGuestBypassEnabled(false)
    }
    isGuestMode = false
    val cm = navCredentialManager
    if (cm != null) {
      signOut(
        credentialManager = cm,
        scope = navScope,
        onSignOutComplete = {
          runCatching {
            localPrefs.clearUnscopedCallsignOnAccountSwitch()
            localPrefs.setGuestBypassEnabled(false)
          }
          isGuestMode = false
        },
      )
    } else {
      runCatching { auth.signOut() }
    }
  }

  val user = currentUser

  LaunchedEffect(Unit) {
    try {
      // Allow ViewRootImpl to immediately commit initial frames to satisfy WMS SurfaceSyncGroup (<30ms)
      runCatching {
        withFrameNanos { }
        withFrameNanos { }
      }
      // Fire non-blocking automatic on-open update check in parallel
      executeUpdateCheck(true, false)

      val isHeadless = runCatching { RiftUpdateManager.isHeadlessOrTestRuntime() }.getOrDefault(false)
      startupProgress = 0.34f
      startupStatusText = "Preparing 2.5D Starfighters & Rift Station..."
      val prewarmUid = runCatching { auth.currentUser?.uid }.getOrNull() ?: permanentDeviceUid
      withContext(Dispatchers.Default) {
        try {
          val preferredShip = localPrefs.getPreferredShipId(prewarmUid).coerceIn(1, 10)
          val equippedTrim = localPrefs.getEquippedCosmeticId("HULL_TRIM", prewarmUid).coerceIn(0, 5)
          val activeSlotId = localPrefs.getActiveCustomSlotId(prewarmUid)
          val loadedSlot = localPrefs.getCustomShipSlot(activeSlotId, prewarmUid)
          val savedTag = localPrefs.getSyndicateTag(prewarmUid)
          RiftSpriteBaker.activeHullTrimStyle = equippedTrim
          RiftCodex.updateActiveCustomShipSlot(loadedSlot)
          RiftSpriteBaker.initHubAssetContext(context)
          RiftSpriteBaker.prewarmStartupAssets(
            activeShipId = preferredShip,
            trimStyle = equippedTrim,
            syndicateTag = savedTag,
          )
        } catch (t: Throwable) {
          Log.e(RIFT_STARTUP_LOG_TAG, "Startup sprite prewarm fallback triggered", t)
        }
      }
      startupProgress = 1.0f
      startupStatusText = "Ready to Enter Rift"
      if (!isHeadless) {
        delay(120L)
      }
    } catch (t: Throwable) {
      Log.e(RIFT_STARTUP_LOG_TAG, "Startup sequence recovered via safe fallback", t)
    } finally {
      isStartupAssetsReady = true
    }
  }

  Box(modifier = Modifier.fillMaxSize().background(Color(0xFF060D1A))) {
    if (!isStartupAssetsReady) {
      DeviceAwareModalAutoScaler(bypassScaling = false) {
        RiftTitleLoadingScreen(
          progress = startupProgress,
          statusLabel = startupStatusText,
        )
      }
      return@Box
    }
    if (user == null && !isGuestMode) {
      DeviceAwareModalAutoScaler(bypassScaling = false) {
        Box(modifier = Modifier.fillMaxSize()) {
          AuthScreen(
            onAuthSuccess = {
              isGuestMode = false
              runCatching {
                localPrefs.setGuestBypassEnabled(false)
                localPrefs.setBootToNexusHub(true)
              }
            },
            onPlayAsGuest = {
              runCatching {
                localPrefs.startFreshDrifterSession()
                localPrefs.setBootToNexusHub(true)
              }
              drifterSessionEpoch++
              isGuestMode = true
            },
            onOpenChangelog = { showPreAuthChangelog = true },
          )
          if (showPreAuthChangelog) {
            RiftChangelogModal(
              lastSeenBuild = runCatching { localPrefs.getLastSeenChangelogBuild() }.getOrDefault(0),
              onAcknowledgeAndContinue = {
                runCatching { localPrefs.setLastSeenChangelogBuild(CURRENT_RIFT_BUILD_VERSION) }
                showPreAuthChangelog = false
              },
            )
          }
        }
      }
    } else {
      LaunchedEffect(user?.uid) {
        if (user != null) {
          isGuestMode = false
          runCatching { localPrefs.setGuestBypassEnabled(false) }
        }
      }
      val uid = user?.uid ?: permanentDeviceUid
      val initialCallsign =
        runCatching {
            if (user != null) localPrefs.getCallsign(user.uid) else localPrefs.getCallsign()
          }
          .getOrDefault("DRIFTER")

      key("$uid-${user != null}-$drifterSessionEpoch") {
        RiftArenaScreen(
          currentUserId = uid,
          initialCallsign = initialCallsign,
          isGoogleAuthenticated = user != null,
          localPrefs = localPrefs,
          onSwitchAccount = handleSwitchAccount,
          updateStatusLabel = updateStatusLabel,
          hasUpdateAvailable = availableUpdate != null,
          onCheckOrApplyUpdate = applyOrDownloadAvailableUpdate,
        )
      }
    }

    val bannerUpdate = availableUpdate
    if (bannerUpdate != null && !updateBannerDismissed) {
      Box(modifier = Modifier.fillMaxSize().zIndex(45f)) {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          Box(modifier = Modifier.fillMaxSize()) {
            RiftUpdateAvailableBanner(
              update = bannerUpdate,
              onApplyOrDownload = applyOrDownloadAvailableUpdate,
              onDismiss = { updateBannerDismissed = true },
              modifier = Modifier.align(Alignment.TopCenter),
            )
          }
        }
      }
    }
  }
}

@Composable
fun RiftArenaScreen(
  currentUserId: String,
  initialCallsign: String,
  isGoogleAuthenticated: Boolean,
  localPrefs: LocalPilotPrefs = LocalPilotPrefs(LocalContext.current),
  onOpenChangelog: () -> Unit = {},
  onSwitchAccount: () -> Unit = {},
  updateStatusLabel: String = "v${BuildConfig.VERSION_NAME} UP TO DATE",
  hasUpdateAvailable: Boolean = false,
  onCheckOrApplyUpdate: () -> Unit = {},
) {
  val context = LocalContext.current
  remember(context) {
    ensureSafeFirebaseInitialized(context)
    true
  }
  val configuration = LocalConfiguration.current
  val scope = rememberCoroutineScope { RiftApplication.safeCoroutineExceptionHandler }
  val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }

  val viewModel: RiftViewModel =
    viewModel(
      key = "${currentUserId}_$isGoogleAuthenticated",
      factory =
        viewModelFactory {
          initializer {
            val repoContext = this[APPLICATION_KEY] ?: context.applicationContext ?: context
            ensureSafeFirebaseInitialized(repoContext)
            RiftViewModel(
              repository = RiftRepository(repoContext),
              currentUserId = currentUserId,
              initialCallsign = initialCallsign,
              isGoogleAuthenticated = isGoogleAuthenticated,
            )
          }
        },
    )

  val dossierState by viewModel.dossierState.collectAsStateWithLifecycle()
  val cloudProgressionJson by viewModel.cloudProgressionState.collectAsStateWithLifecycle()
  val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
  val sectorPilotsState by viewModel.sectorPilotsState.collectAsStateWithLifecycle()
  val allOnlineHumansState by viewModel.allOnlineHumansState.collectAsStateWithLifecycle()
  val sectorCombatEvents by viewModel.sectorCombatEventsState.collectAsStateWithLifecycle()
  val sectorInstanceState by viewModel.sectorInstanceState.collectAsStateWithLifecycle()
  val sectorWorldStateJson by viewModel.sectorWorldStateJson.collectAsStateWithLifecycle()
  val cloudSyncHealth by viewModel.cloudSyncHealth.collectAsStateWithLifecycle()
  val cloudSyndicatesState by viewModel.cloudSyndicatesState.collectAsStateWithLifecycle()
  val sectorCommsState by viewModel.sectorCommsState.collectAsStateWithLifecycle()
  val latestCalibBroadcast by viewModel.latestCalibrationBroadcast.collectAsStateWithLifecycle()
  val publicCustomRoomsState by viewModel.publicCustomGamesState.collectAsStateWithLifecycle()
  val cloudPublicCustomConfigs =
    remember(publicCustomRoomsState) {
      publicCustomRoomsState.mapNotNull { runCatching { it.toCustomGameConfig() }.getOrNull() }
    }

  val nexusViewModel: NexusAiViewModel = viewModel(key = "nexus_$currentUserId")
  val nexusMessages by nexusViewModel.messages.collectAsStateWithLifecycle()
  val nexusStreamState by nexusViewModel.streamState.collectAsStateWithLifecycle()
  val isNexusStreaming =
    nexusStreamState is NexusStreamState.Loading || nexusStreamState is NexusStreamState.Streaming
  val matchmakingQueueViewModel: MatchmakingQueueViewModel =
    viewModel(key = "matchmaking_${currentUserId}_$isGoogleAuthenticated")
  val matchmakingQueueState by matchmakingQueueViewModel.uiState.collectAsStateWithLifecycle()
  val isDeviceOnline by
    remember(context) {
        runCatching { com.example.data.NetworkConnectivityMonitor.observeOnlineState(context) }
          .getOrElse { kotlinx.coroutines.flow.flowOf(true) }
      }
      .collectAsStateWithLifecycle(
        initialValue =
          runCatching { com.example.data.NetworkConnectivityMonitor.isCurrentlyOnline(context) }
            .getOrDefault(true)
      )

  val lifecycleOwner = LocalLifecycleOwner.current
  val sfx = remember {
    RiftSoundSynthesizer(context.cacheDir).apply {
      runCatching {
        enabled = localPrefs.getSfxEnabled()
        setSfxVolumeLive(localPrefs.getSfxVolume())
        setMusicVolumeLive(localPrefs.getMusicVolume())
        val savedBpm = localPrefs.getMusicBpm()
        val savedPrompt = localPrefs.getMusicForgePrompt()
        val savedArchetype = MusicSynthArchetype.fromId(localPrefs.getMusicArchetypeId())
        if (savedPrompt.isNotBlank()) {
          forgeMusicFromPrompt(savedPrompt, savedBpm)
        } else {
          applyMusicArchetype(savedArchetype, overrideBpm = savedBpm)
        }
        setMusicEnabled(localPrefs.getMusicEnabled())
      }.onFailure { Log.w(RIFT_STARTUP_LOG_TAG, "Audio synthesizer startup fallback applied", it) }
    }
  }
  var sfxEnabled by remember { mutableStateOf(localPrefs.getSfxEnabled()) }
  var musicEnabled by remember { mutableStateOf(localPrefs.getMusicEnabled()) }
  var musicBpm by remember { mutableIntStateOf(sfx.musicBpm) }
  var musicVolume by remember { mutableFloatStateOf(sfx.musicVolume) }
  var sfxVolume by remember { mutableFloatStateOf(sfx.sfxVolume) }

  var showStartupWelcomePrompt by remember(currentUserId, isGoogleAuthenticated) {
    val isDrifter = !isGoogleAuthenticated || localPrefs.isGuestBypassEnabled()
    val hasLocalCareerHistory =
      !isDrifter &&
        (localPrefs.getAllTimeKills(currentUserId) > 0L ||
          localPrefs.getPvpKills(currentUserId) > 0L ||
          localPrefs.getConvergencesWon(currentUserId) > 0L ||
          localPrefs.getPeakResonance(currentUserId) > 0)
    if (hasLocalCareerHistory) {
      localPrefs.setCompletedSwornPracticeTutorial(true, currentUserId)
    }
    mutableStateOf(
      isDrifter ||
        (!hasLocalCareerHistory && !localPrefs.hasCompletedSwornPracticeTutorial(currentUserId))
    )
  }

  var currentFps by remember { mutableIntStateOf(60) }
  var frameTick by remember { mutableIntStateOf(0) }
  var toastMessage by remember {
    mutableStateOf<String?>("RIFT HUB ONLINE // SELECT RIFT TO DEPLOY")
  }
  var toastVersion by remember { mutableIntStateOf(0) }
  var unreadCommsCount by remember { mutableIntStateOf(0) }

  var bootToNexusHub by remember { mutableStateOf(true) }
  var isNexusShellOpen by remember { mutableStateOf(true) }
  var activeNexusNode by remember { mutableStateOf(NexusCoreNode.ORBITAL_HUB) }
  var hubRequestedSideBay by remember { mutableStateOf("HUB_MAIN") }
  var hubSideBayRequestNonce by remember { mutableIntStateOf(0) }
  var syndicateSubDeck by remember { mutableStateOf(SyndicateCitadelSubDeck.SYNDICATES_WARS) }
  var archiveSubDeck by remember { mutableStateOf(ArchiveCodexSubDeck.PILOT_DOSSIER) }
  var helmInitialSubDeck by remember { mutableIntStateOf(0) }
  var nexusInitialLayoutMode by remember { mutableStateOf(NexusHubLayoutMode.DECK_ONLY) }
  var showFullChangelogModal by remember { mutableStateOf(false) }
  var showExitTutorialConfirmModal by remember { mutableStateOf(false) }
  var pendingStagedLaunch by remember { mutableStateOf<StagedRiftLaunch?>(null) }
  var suspendedActiveMatch by remember { mutableStateOf<SuspendedActiveMatchSnapshot?>(null) }
  var favoriteOverwatchKey by remember {
    mutableStateOf(localPrefs.getFavoriteOverwatchRiftKey())
  }
  var userSelectedOverwatchKey by remember { mutableStateOf("") }

  var callsign by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(
      if (isGoogleAuthenticated) localPrefs.getCallsign(currentUserId) else localPrefs.getCallsign()
    )
  }
  var renamedCallsignInCurrentSession by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(false)
  }
  var needsInitialSwornCallsign by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(false)
  }
  var initialSwornCallsignDraft by remember(callsign) {
    mutableStateOf(if (callsign.equals("COMMANDER", ignoreCase = true)) "" else callsign)
  }
  var syndicateTag by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(
      if (isGoogleAuthenticated) localPrefs.getSyndicateTag(currentUserId)
      else localPrefs.getSyndicateTag()
    )
  }
  var syndicateName by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(
      if (isGoogleAuthenticated) localPrefs.getSyndicateName(currentUserId)
      else localPrefs.getSyndicateName()
    )
  }
  var selectedShipId by remember(currentUserId) {
    mutableIntStateOf(localPrefs.getBestShipId(currentUserId, 1).coerceIn(1, 10))
  }
  var hasExplicitHangarLock by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(false)
  }
  var selectedMode by remember {
    mutableStateOf(localPrefs.getPreferredMode().ifBlank { "SECTOR_CONVERGENCE" })
  }
  var activeCustomSlotId by remember(currentUserId) {
    mutableStateOf(localPrefs.getActiveCustomSlotId(currentUserId))
  }
  var activeCustomSlot by remember(currentUserId, activeCustomSlotId) {
    val loaded = localPrefs.getCustomShipSlot(activeCustomSlotId, currentUserId)
    RiftCodex.updateActiveCustomShipSlot(loaded)
    mutableStateOf(loaded)
  }
  var slot9BUnlocked by remember(currentUserId) {
    mutableStateOf(localPrefs.isCustomSlotUnlocked("Frame B", currentUserId))
  }
  var slot9CUnlocked by remember(currentUserId) {
    mutableStateOf(localPrefs.isCustomSlotUnlocked("Frame C", currentUserId))
  }
  var slot9DUnlocked by remember(currentUserId) {
    mutableStateOf(localPrefs.isCustomSlotUnlocked("Frame D", currentUserId))
  }
  var slot9EUnlocked by remember(currentUserId) {
    mutableStateOf(localPrefs.isCustomSlotUnlocked("Frame E", currentUserId))
  }
  var cameraZoom by remember { mutableFloatStateOf(localPrefs.getCameraZoom()) }
  var playfieldTextScale by remember {
    mutableFloatStateOf(localPrefs.getPlayfieldTextScale().coerceIn(0.75f, 1.75f))
  }
  var syndicateStatusBanner by remember { mutableStateOf<String?>(null) }
  var friendsRefreshKey by remember { mutableIntStateOf(0) }
  var syndicateChannelsRefreshKey by remember { mutableIntStateOf(0) }
  var hudDragOpenedFromHelm by remember { mutableStateOf(false) }
  var lastAppliedCloudCrestJson by remember { mutableStateOf("") }
  val blockedPilotUids = remember(currentUserId, friendsRefreshKey) {
    localPrefs.getBlockedPilotUids()
  }
  var allTimePeakSnapshot by remember(currentUserId) {
    mutableStateOf(localPrefs.getAllTimePeakBountySnapshot(currentUserId))
  }
  var pvpPeakSnapshot by remember(currentUserId) {
    mutableStateOf(localPrefs.getPvpPeakBountySnapshot(currentUserId))
  }
  var syndicateHistory by remember(currentUserId) {
    mutableStateOf(localPrefs.getSyndicateServiceHistory(currentUserId))
  }
  var shipResonancesState by remember(currentUserId) {
    mutableStateOf(localPrefs.getAllShipResonances(currentUserId))
  }

  val chatMessages = remember { mutableStateListOf<SyndicateChatMessage>() }

  fun isFrameBPurchasedNow(): Boolean =
    localPrefs.isCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, 1, currentUserId) ||
      localPrefs.isCustomSlotUnlocked("Frame B", currentUserId)

  fun isPaidSkinOwnedNow(skinId: Int): Boolean =
    skinId <= 0 || localPrefs.isCosmeticUnlocked("HULL_TRIM", skinId, 1, currentUserId)

  fun enforceLiveResonanceFrameSlotFallback(liveRes: Int, targetEngine: RiftGameEngine? = null) {
    val normId = CustomShipLoadoutSlot.normalizeSlotId(activeCustomSlotId)
    if (!RiftProgressionCatalog.isFrameSlotActive(normId, liveRes, isFrameBPurchasedNow())) {
      activeCustomSlotId = "Frame A"
      localPrefs.setActiveCustomSlotId("Frame A", currentUserId)
      val fallbackSlot = localPrefs.getCustomShipSlot("Frame A", currentUserId)
      activeCustomSlot = fallbackSlot
      RiftCodex.updateActiveCustomShipSlot(fallbackSlot)
      targetEngine?.let { eng ->
        eng.spentCustomizationPoints = fallbackSlot.totalAllocatedPoints()
        eng.syncLocalPlayerCustomShipSpec()
      }
    }
  }

  fun syncEquippedCosmeticsToEngine(targetEngine: RiftGameEngine) {
    enforceLiveResonanceFrameSlotFallback(targetEngine.liveResonance, targetEngine)
    val liveRes = targetEngine.liveResonance
    val activeSid = targetEngine.localPlayer.shipId.coerceIn(1, 10)

    val rawKillFin = localPrefs.getEquippedShipCosmeticId("KILL_FINISHER", activeSid, currentUserId).coerceIn(0, 5)
    val killFinItem = RiftProgressionCatalog.getCosmeticItem("KILL_FINISHER", rawKillFin)
    val killFin =
      when {
        rawKillFin <= 0 || killFinItem == null -> 0
        killFinItem.shardCost > 0L ->
          if (localPrefs.isShipCosmeticUnlocked("KILL_FINISHER", rawKillFin, activeSid, currentUserId)) rawKillFin else 0
        else ->
          if (RiftProgressionCatalog.isRankedCosmeticActive(killFinItem, liveRes)) rawKillFin else 0
      }

    val rawHvtHalo = localPrefs.getEquippedShipCosmeticId("HVT_HALO", activeSid, currentUserId).coerceIn(0, 4)
    val hvtHaloItem = RiftProgressionCatalog.getCosmeticItem("HVT_HALO", rawHvtHalo)
    val hvtHalo =
      when {
        rawHvtHalo <= 0 || hvtHaloItem == null -> 0
        hvtHaloItem.shardCost > 0L ->
          if (localPrefs.isShipCosmeticUnlocked("HVT_HALO", rawHvtHalo, activeSid, currentUserId)) rawHvtHalo else 0
        else ->
          if (RiftProgressionCatalog.isRankedCosmeticActive(hvtHaloItem, liveRes)) rawHvtHalo else 0
      }

    val rawHullTrim = localPrefs.getEquippedShipCosmeticId("HULL_TRIM", activeSid, currentUserId).coerceIn(0, 5)
    val hullTrim =
      if (rawHullTrim <= 0 || localPrefs.isShipCosmeticUnlocked("HULL_TRIM", rawHullTrim, activeSid, currentUserId)) {
        rawHullTrim
      } else {
        0
      }

    targetEngine.localPlayer.equippedHullSkin = hullTrim
    targetEngine.localPlayer.equippedKillFinisher = killFin
    targetEngine.localPlayer.equippedWarpStyle = 0
    targetEngine.localPlayer.equippedHvtHaloStyle = hvtHalo
    if (RiftSpriteBaker.activeHullTrimStyle != hullTrim) {
      RiftSpriteBaker.activeHullTrimStyle = hullTrim
      RiftCodex.updateActiveCustomShipSlot(activeCustomSlot)
    }
  }

  fun pushCloudProgressionNow() {
    if (isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled() && currentUserId.isNotBlank()) {
      val payload = localPrefs.exportCloudProgressionJson(currentUserId)
      if (payload.isNotBlank()) {
        viewModel.syncCloudPilotProgression(payload)
      }
    }
  }

  val engine = remember {
    RiftGameEngine(
      sfx = sfx,
      onStatsUpdated = {},
      onPrizeToast = { msg ->
        toastMessage = msg
        toastVersion++
      },
      onArmadaTierKill = { tierSize, bounty ->
        localPrefs.recordArmadaTierStat(tierSize, 1L, bounty, uid = currentUserId)
      },
    ).apply {
      try {
        pvpKills = localPrefs.getPvpKills(currentUserId)
        pvpDeaths = localPrefs.getPvpDeaths(currentUserId)
        pvpBountyPeak = localPrefs.getPvpBountyPeak(currentUserId)
        allTimeKills = localPrefs.getAllTimeKills(currentUserId)
        allTimeDeaths = localPrefs.getAllTimeDeaths(currentUserId)
        allTimeBountyPeak = localPrefs.getAllTimeBountyPeak(currentUserId)
        convergencesWon = localPrefs.getConvergencesWon(currentUserId)
        hvtEliminations = localPrefs.getHvtEliminations(currentUserId)
        greensCollected = localPrefs.getGreensCollected(currentUserId)
        xpFromBuffs = localPrefs.getXpFromBuffs(currentUserId).toFloat()
        xpFromDamage = localPrefs.getXpFromDamage(currentUserId).toFloat()
        xpFromAccuracy = localPrefs.getXpFromAccuracy(currentUserId).toFloat()
        xpFromBountyEarned = localPrefs.getXpFromBountyEarned(currentUserId).toFloat()
        xpFromBountyKilled = localPrefs.getXpFromBountyKilled(currentUserId).toFloat()
        pilotLevel = localPrefs.getPilotLevel(currentUserId)
        riftShards = RiftBillingManager.effectiveShardBalance(localPrefs.getRiftShards(currentUserId))
        localPrefs.setRiftShards(riftShards, currentUserId)
        liveResonance = localPrefs.getLiveResonance(currentUserId)
        peakResonance = localPrefs.getPeakResonance(currentUserId)
        loadShipResonances(localPrefs.getAllShipResonances(currentUserId), liveResonance)
        highestMilestoneLevelClaimed = localPrefs.getHighestMilestoneLevelClaimed(currentUserId)
        spentCustomizationPoints = localPrefs.getSpentCustomizationPoints(currentUserId)
        unlockedExtraSlots = localPrefs.getUnlockedExtraSlots(currentUserId)
        aiShipDesignTokens = localPrefs.getAiShipDesignTokens(currentUserId)
        this.cameraZoom = localPrefs.getCameraZoom()
        this.playfieldTextScale = localPrefs.getPlayfieldTextScale().coerceIn(0.75f, 1.75f)

        localPlayer.callsign = callsign
        localPlayer.syndicateTag = syndicateTag
        val savedArmada = localPrefs.getActiveArmadaName(currentUserId)
        if (savedArmada.isNotEmpty()) {
          runCatching { formOrJoinArmada(savedArmada, localPrefs.getFriendsList(currentUserId).take(2)) }
        }
        switchLocalPlayerShip(selectedShipId, forceFromHangar = true)
        syncEquippedCosmeticsToEngine(this)
        localPlayer.bounty = getLocalStartingBounty()
        leaveActiveMatchToNexusOrbit()
      } catch (t: Throwable) {
        Log.e(RIFT_STARTUP_LOG_TAG, "Engine startup state hydration fallback triggered", t)
        runCatching {
          switchLocalPlayerShip(1, forceFromHangar = true)
          leaveActiveMatchToNexusOrbit()
        }
      }
    }
  }

  fun openNexusNode(
    node: NexusCoreNode,
    helmSubDeckOverride: Int? = null,
    sideBayOverride: String? = null,
  ) {
    if (engine.isEphemeralPracticeRift) {
      engine.closeEphemeralPracticeRift()
      val snap = suspendedActiveMatch
      if (snap != null) {
        restoreActiveMatchSnapshot(engine, snap)
        selectedShipId = snap.selectedShipId
        selectedMode = snap.selectedModeId
        syncEquippedCosmeticsToEngine(engine)
        suspendedActiveMatch = null
        viewModel.setActiveSector(engine.activeMatchSectorTag())
        frameTick++
      }
    }
    val resolvedNode =
      if (
        node == NexusCoreNode.ARCHIVE_CODEX &&
          archiveSubDeck == ArchiveCodexSubDeck.TACTICAL_CODEX
      ) {
        archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
        NexusCoreNode.HELM_SYSTEMS
      } else {
        node
      }
    if (resolvedNode == NexusCoreNode.HELM_SYSTEMS) {
      helmInitialSubDeck =
        helmSubDeckOverride
          ?: if (node == NexusCoreNode.ARCHIVE_CODEX) 0 else helmInitialSubDeck.takeIf { it in 0..3 } ?: 0
    }
    if (resolvedNode == NexusCoreNode.ARCHIVE_CODEX) {
      archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
    }
    if (resolvedNode == NexusCoreNode.CONVERGENCE_GATE) {
      pendingStagedLaunch = null
    }
    when (resolvedNode) {
      NexusCoreNode.SUBSPACE_COMMS -> {
        unreadCommsCount = 0
        viewModel.setActiveSector(engine.activeMatchSectorTag())
        activeNexusNode = NexusCoreNode.SUBSPACE_COMMS
      }
      NexusCoreNode.STAR_FORGE,
      NexusCoreNode.HELM_SYSTEMS -> {
        hubRequestedSideBay = "HELM_CODEX_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.ORBITAL_HUB -> {
        hubRequestedSideBay = sideBayOverride ?: "HUB_MAIN"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.HANGAR_DECK -> {
        hubRequestedSideBay = sideBayOverride ?: "HANGAR_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.CONVERGENCE_GATE -> {
        hubRequestedSideBay = "GAME_MODES_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.RIFT_CONDUIT -> {
        hubRequestedSideBay = "CONDUIT_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.SYNDICATE_CITADEL -> {
        hubRequestedSideBay =
          if (syndicateSubDeck == SyndicateCitadelSubDeck.STRIKE_WING) "SQUADRON_BAY"
          else "SYNDICATE_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.ARCHIVE_CODEX -> {
        hubRequestedSideBay = "DOSSIER_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
    }
    isNexusShellOpen = true
  }

  var arenaViewRef by remember { mutableStateOf<RiftArenaView?>(null) }

  val drainArenaRsiPerfSnapshotNow: () -> Unit = {
    arenaViewRef?.drainCombatAndPerfSnapshot(engine, context)?.let { snap ->
      localPrefs.mergePerfSnapshotIntoActiveRsiSession(snap)
    }
  }

  var rsiLaunchFlushAttempted by remember(currentUserId) { mutableStateOf(false) }
  LaunchedEffect(currentUserId, isDeviceOnline) {
    if (!isDeviceOnline || rsiLaunchFlushAttempted) return@LaunchedEffect
    rsiLaunchFlushAttempted = true
    viewModel.flushPreviousSessionRsiTelemetryOnLaunch(
      localPrefs = localPrefs,
      uid = currentUserId,
      callsign = callsign,
      buildVersion = CURRENT_RIFT_BUILD_VERSION,
      activeOnlinePilots = allOnlineHumansState.size,
    )
  }

  DisposableEffect(engine, viewModel) {
    syncEquippedCosmeticsToEngine(engine)
    engine.onShipResonanceChanged = { shipId, shipRes, overallRes ->
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.setShipResonance(shipId, shipRes, currentUserId)
        localPrefs.setLiveResonance(overallRes, currentUserId)
        localPrefs.setPeakResonance(engine.peakResonance, currentUserId)
        shipResonancesState = localPrefs.getAllShipResonances(currentUserId)
        syncEquippedCosmeticsToEngine(engine)
        pushCloudProgressionNow()
      }
    }
    engine.onDailyDirectiveEvent = { metric, amount, isAbsolutePeak ->
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.recordDailyDirectiveProgress(metric, amount, isAbsolutePeak, currentUserId)
        frameTick++
      }
    }
    engine.onExtraCareerStatsDelta = { matches, losses, assists, fired, hit, captures ->
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.recordExtraCareerCounters(
          addMatchesPlayed = matches,
          addMatchesLost = losses,
          addAssists = assists,
          addShotsFired = fired,
          addShotsHit = hit,
          addRiftCaptures = captures,
          uid = currentUserId,
        )
      }
    }
    engine.onStatsUpdated = {
      if (engine.isEphemeralPracticeRift) {
        frameTick++
      } else {
      engine.riftShards = RiftBillingManager.effectiveShardBalance(engine.riftShards)
      localPrefs.setActiveArmadaName(engine.activeArmadaName, currentUserId)
      localPrefs.saveCombatStats(
        pvpKills = engine.pvpKills,
        pvpDeaths = engine.pvpDeaths,
        pvpBountyPeak = engine.pvpBountyPeak,
        allTimeKills = engine.allTimeKills,
        allTimeDeaths = engine.allTimeDeaths,
        allTimeBountyPeak = engine.allTimeBountyPeak,
        convergencesWon = engine.convergencesWon,
        hvtEliminations = engine.hvtEliminations,
        greensCollected = engine.greensCollected,
        uid = currentUserId,
      )
      localPrefs.savePilotProgression(
        uid = currentUserId,
        xpFromBuffs = engine.xpFromBuffs.toLong(),
        xpFromDamage = engine.xpFromDamage.toLong(),
        xpFromAccuracy = engine.xpFromAccuracy.toLong(),
        xpFromBountyEarned = engine.xpFromBountyEarned.toLong(),
        xpFromBountyKilled = engine.xpFromBountyKilled.toLong(),
        riftShards = engine.riftShards,
        highestMilestoneLevelClaimed = engine.highestMilestoneLevelClaimed,
      )
      localPrefs.setLiveResonance(engine.liveResonance, currentUserId)
      localPrefs.setPeakResonance(engine.peakResonance, currentUserId)
      engine.peakResonance = localPrefs.getPeakResonance(currentUserId)
      syncEquippedCosmeticsToEngine(engine)
      val bOwned = isFrameBPurchasedNow()
      slot9BUnlocked = bOwned
      slot9CUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame C", engine.liveResonance, bOwned)
      slot9DUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame D", engine.liveResonance, bOwned)
      slot9EUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame E", engine.liveResonance, bOwned)
      localPrefs.setSpentCustomizationPoints(engine.spentCustomizationPoints, currentUserId)
      localPrefs.setUnlockedExtraSlots(engine.unlockedExtraSlots, currentUserId)
      localPrefs.setAiShipDesignTokens(engine.aiShipDesignTokens, currentUserId)
      if (engine.localPlayer.respawnTimer <= 0f) {
        localPrefs.maybeRecordPeakBountySnapshot(
          snapshot = engine.currentLifeStats.toSnapshot(),
          hadPvp = engine.currentLifeHadPvp,
          isFinalizedLifeEnd = false,
          uid = currentUserId,
        )
        allTimePeakSnapshot = localPrefs.getAllTimePeakBountySnapshot(currentUserId)
        pvpPeakSnapshot = localPrefs.getPvpPeakBountySnapshot(currentUserId)
      }
      if (isGoogleAuthenticated && isDeviceOnline) {
        viewModel.syncNativePilotStats(
          callsign = engine.localPlayer.callsign,
          shipId = engine.localPlayer.shipId,
          foundry = engine.localPlayer.spec.role,
          mode = engine.mode,
          pvpKills = engine.pvpKills,
          pvpDeaths = engine.pvpDeaths,
          pvpBountyPeak = engine.pvpBountyPeak,
          allTimeKills = engine.allTimeKills,
          allTimeDeaths = engine.allTimeDeaths,
          allTimeBountyPeak = engine.allTimeBountyPeak,
          convergencesWon = engine.convergencesWon,
          syndicateTag = engine.localPlayer.syndicateTag,
          syndicateName = syndicateName,
          armadaTag = engine.activeArmadaName.ifBlank { "SOLO" },
          armadaTierSize = engine.getCurrentArmadaSize(),
        )
      }
      pushCloudProgressionNow()
      frameTick++
      }
    }
    engine.onLifeRunEnded = { finalizedSnapshot, hadPvp ->
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.maybeRecordPeakBountySnapshot(
          snapshot = finalizedSnapshot,
          hadPvp = hadPvp,
          isFinalizedLifeEnd = true,
          uid = currentUserId,
        )
        allTimePeakSnapshot = localPrefs.getAllTimePeakBountySnapshot(currentUserId)
        pvpPeakSnapshot = localPrefs.getPvpPeakBountySnapshot(currentUserId)
      }
    }
    engine.onShipLifeCompleted = { completedRecord ->
      drainArenaRsiPerfSnapshotNow()
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.recordCompletedShipLife(
          record = completedRecord,
          uid = if (isGoogleAuthenticated) currentUserId else null,
        )
        pushCloudProgressionNow()
        frameTick++
      }
    }
    engine.onSyndicateContribution = { killsDelta, currentBounty, winsDelta ->
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.recordSyndicateContribution(
          addKills = killsDelta,
          currentBounty = currentBounty,
          addPublicWins = winsDelta,
          uid = currentUserId,
        )
        syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
      }
    }
    engine.onSyndicateWarFinished = { won, delta ->
      localPrefs.recordSyndicateWarOutcome(syndicateTag, won, delta)
      syndicateChannelsRefreshKey++
    }
    engine.onOutboundCombatEvent = { evt ->
      if (isGoogleAuthenticated && isDeviceOnline && !engine.isEphemeralPracticeRift) {
        viewModel.emitCombatEvent(evt)
      }
    }
    onDispose {
      engine.onShipLifeCompleted = {}
      engine.onOutboundCombatEvent = {}
      sfx.release()
    }
  }

  LaunchedEffect(Unit) {
    runCatching { RiftCalibrationState.loadPersistedLayout(context, engine) }
      .onFailure { Log.w(RIFT_STARTUP_LOG_TAG, "Persisted layout load skipped", it) }
    val savedLocalCrest = runCatching { localPrefs.getSyndicateCrestJson(syndicateTag) }.getOrNull().orEmpty()
    if (savedLocalCrest.isNotBlank()) {
      runCatching {
        val parsed = SyndicateCrestRecipe.fromJson(JSONObject(savedLocalCrest))
        RiftVisualForgeState.updateSyndicateCrest(parsed, null)
        lastAppliedCloudCrestJson = savedLocalCrest
      }
    }
    musicBpm = sfx.musicBpm
    runCatching { RiftCalibrationState.applyCalibrationChangesLive(engine, null) }
  }

  LaunchedEffect(toastVersion) {
    if (toastMessage != null) {
      delay(1500L)
      toastMessage = null
    }
  }

  // Observe live Syndicate Crest, custom channels & guest passes from Firestore
  LaunchedEffect(syndicateTag, isGoogleAuthenticated, isDeviceOnline) {
    if (!isGoogleAuthenticated || !isDeviceOnline) return@LaunchedEffect
    val cleanSyn = RiftGameEngine.cleanTag(syndicateTag)
    if (cleanSyn.isEmpty() || cleanSyn in setOf("GUEST", "FREE", "RFT", "BOT", "SOLO")) {
      return@LaunchedEffect
    }
    viewModel.observeSyndicateMeta(cleanSyn).collect { meta ->
      if (meta != null) {
        localPrefs.mergeCloudSyndicateMeta(meta)
        if (meta.crestJson.isNotBlank() && meta.crestJson != lastAppliedCloudCrestJson) {
          runCatching {
            val parsed = SyndicateCrestRecipe.fromJson(JSONObject(meta.crestJson))
            lastAppliedCloudCrestJson = meta.crestJson
            RiftVisualForgeState.updateSyndicateCrest(parsed, context)
          }
        }
        syndicateChannelsRefreshKey++
      }
    }
  }

  // Push local Syndicate Crest, channel list & guest passes to Firestore when updated
  val activeCrestRecipe = RiftVisualForgeState.activeSyndicateCrestRecipe
  LaunchedEffect(
    activeCrestRecipe,
    syndicateChannelsRefreshKey,
    syndicateTag,
    isGoogleAuthenticated,
    isDeviceOnline,
  ) {
    val cleanSyn = RiftGameEngine.cleanTag(syndicateTag)
    if (cleanSyn.isEmpty() || cleanSyn in setOf("GUEST", "FREE", "RFT", "BOT", "SOLO")) {
      return@LaunchedEffect
    }
    val crestJson = activeCrestRecipe.toJson().toString()
    localPrefs.setSyndicateCrestJson(cleanSyn, crestJson)
    if (isGoogleAuthenticated && isDeviceOnline) {
      viewModel.syncSyndicateMetaToCloud(
        tag = cleanSyn,
        crestJson = crestJson,
        channels = localPrefs.getSyndicateCustomChannels(cleanSyn),
        invitedGuests = localPrefs.getSyndicateInvitedGuests(cleanSyn),
        inviteOnly = localPrefs.isSyndicateInviteOnly(cleanSyn),
        officerCallsigns = localPrefs.getSyndicateOfficers(cleanSyn),
      )
    }
  }

  // Monotonic max(local, cloud) merge for Sworn Pilot career stats, callsign & Syndicate tag across devices/updates
  LaunchedEffect(dossierState, currentUserId, isGoogleAuthenticated) {
    fun isValidSwornCallsign(raw: String): Boolean {
      val c = raw.trim().uppercase(Locale.US)
      return c.length >= 3 &&
        c != "COMMANDER" &&
        !c.startsWith("RFT-") &&
        !c.startsWith("#RFT") &&
        !c.contains("[BOT]")
    }

    if (isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled()) {
      val scrubbedTag = localPrefs.getSyndicateTag(currentUserId)
      val scrubbedName = localPrefs.getSyndicateName(currentUserId)
      if (syndicateTag != scrubbedTag || engine.localPlayer.syndicateTag != scrubbedTag) {
        syndicateTag = scrubbedTag
        syndicateName = scrubbedName
        engine.localPlayer.syndicateTag = scrubbedTag
        engine.syncLocalArmadaSelfSlot()
      }
      if (isValidSwornCallsign(callsign)) {
        localPrefs.setHasChosenInitialCallsign(true, currentUserId)
        needsInitialSwornCallsign = false
      }
    } else {
      needsInitialSwornCallsign = false
    }

    if (dossierState is UiState.Loading) {
      return@LaunchedEffect
    }

    val cloudDossier = (dossierState as? UiState.Success)?.data
    val dossierBelongsToCurrentPilot =
      cloudDossier != null &&
        (cloudDossier.userId.isBlank() || cloudDossier.userId == currentUserId)
    if (cloudDossier != null && dossierBelongsToCurrentPilot) {
      val cloudHasPriorCareer =
        cloudDossier.allTimeKills > 0L ||
          cloudDossier.pvpKills > 0L ||
          cloudDossier.convergencesWon > 0L
      if (
        cloudHasPriorCareer &&
          isGoogleAuthenticated &&
          !localPrefs.isGuestBypassEnabled() &&
          currentUserId.isNotBlank()
      ) {
        localPrefs.setCompletedSwornPracticeTutorial(true, currentUserId)
        showStartupWelcomePrompt = false
      }
      val mergedAllTimeKills = maxOf(engine.allTimeKills, cloudDossier.allTimeKills)
      val mergedAllTimeDeaths = maxOf(engine.allTimeDeaths, cloudDossier.allTimeDeaths)
      val mergedAllTimeBountyPeak = maxOf(engine.allTimeBountyPeak, cloudDossier.allTimeBountyPeak)
      val mergedPvpKills = maxOf(engine.pvpKills, cloudDossier.pvpKills)
      val mergedPvpDeaths = maxOf(engine.pvpDeaths, cloudDossier.pvpDeaths)
      val mergedPvpBountyPeak = maxOf(engine.pvpBountyPeak, cloudDossier.pvpBountyPeak)
      val mergedConvergencesWon = maxOf(engine.convergencesWon, cloudDossier.convergencesWon)

      val anyCareerRaised =
        mergedAllTimeKills > engine.allTimeKills ||
          mergedAllTimeDeaths > engine.allTimeDeaths ||
          mergedAllTimeBountyPeak > engine.allTimeBountyPeak ||
          mergedPvpKills > engine.pvpKills ||
          mergedPvpDeaths > engine.pvpDeaths ||
          mergedPvpBountyPeak > engine.pvpBountyPeak ||
          mergedConvergencesWon > engine.convergencesWon

      engine.allTimeKills = mergedAllTimeKills
      engine.allTimeDeaths = mergedAllTimeDeaths
      engine.allTimeBountyPeak = mergedAllTimeBountyPeak
      engine.pvpKills = mergedPvpKills
      engine.pvpDeaths = mergedPvpDeaths
      engine.pvpBountyPeak = mergedPvpBountyPeak
      engine.convergencesWon = mergedConvergencesWon

      val cloudDerivedPeakResonance =
        ((cloudDossier.pvpBountyPeak - 100L).coerceAtLeast(0L) +
            cloudDossier.pvpKills * 12L +
            cloudDossier.convergencesWon * 35L)
          .coerceIn(0L, 50_000L)
          .toInt()
      if (cloudDerivedPeakResonance > engine.peakResonance) {
        engine.peakResonance = cloudDerivedPeakResonance
        localPrefs.setPeakResonance(cloudDerivedPeakResonance, currentUserId)
        val bOwned = isFrameBPurchasedNow()
        slot9BUnlocked = bOwned
        slot9CUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame C", engine.liveResonance, bOwned)
        slot9DUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame D", engine.liveResonance, bOwned)
        slot9EUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame E", engine.liveResonance, bOwned)
      }

      if (anyCareerRaised) {
        localPrefs.saveCombatStats(
          pvpKills = engine.pvpKills,
          pvpDeaths = engine.pvpDeaths,
          pvpBountyPeak = engine.pvpBountyPeak,
          allTimeKills = engine.allTimeKills,
          allTimeDeaths = engine.allTimeDeaths,
          allTimeBountyPeak = engine.allTimeBountyPeak,
          convergencesWon = engine.convergencesWon,
          hvtEliminations = engine.hvtEliminations,
          greensCollected = engine.greensCollected,
          uid = currentUserId,
        )
      }

      if (isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled() && currentUserId.isNotBlank()) {
        val cleanedLocalSyn = localPrefs.getSyndicateTag(currentUserId)
        if (syndicateTag != cleanedLocalSyn) {
          syndicateTag = cleanedLocalSyn
          syndicateName = localPrefs.getSyndicateName(currentUserId)
          engine.localPlayer.syndicateTag = syndicateTag
          engine.syncLocalArmadaSelfSlot()
        }
        val cloudSynTag = localPrefs.sanitizeSyndicateTag(cloudDossier.syndicateTag)
        val nonPlayerTags =
          LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS + RiftGameEngine.LEGACY_FOUNDRY_TAGS
        if (
          cloudSynTag.length in 1..3 &&
            cloudSynTag !in nonPlayerTags &&
            !localPrefs.isGhostSyndicateName(cloudDossier.syndicateName) &&
            syndicateTag.isBlank() &&
            !localPrefs.hasExplicitSyndicateDecision(currentUserId) &&
            localPrefs.getRemainingSyndicateLockDays(uid = currentUserId) == 0
        ) {
          val resolvedSynName =
            cloudDossier.syndicateName
              .trim()
              .takeIf { it.isNotBlank() && !localPrefs.isGhostSyndicateName(it) }
              ?: "$cloudSynTag Syndicate"
          localPrefs.joinOfficialSyndicate(
            tag = cloudSynTag,
            name = resolvedSynName,
            apply15DayLock = false,
            uid = currentUserId,
          )
          syndicateTag = localPrefs.getSyndicateTag(currentUserId)
          syndicateName = localPrefs.getSyndicateName(currentUserId)
          engine.localPlayer.syndicateTag = syndicateTag
          engine.syncLocalArmadaSelfSlot()
          syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
        }

        val cloudCallsign = cloudDossier.callsign.trim().uppercase(Locale.US)
        val cloudHasChosenName = isValidSwornCallsign(cloudCallsign)
        val localHasChosenName = isValidSwornCallsign(callsign)

        if (cloudHasChosenName) {
          localPrefs.setHasChosenInitialCallsign(true, currentUserId)
          needsInitialSwornCallsign = false
          if (!renamedCallsignInCurrentSession) {
            val adopted = localPrefs.setCallsign(cloudCallsign, currentUserId)
            if (callsign != adopted || engine.localPlayer.callsign != adopted) {
              callsign = adopted
              initialSwornCallsignDraft = adopted
              engine.localPlayer.callsign = adopted
              engine.syncLocalArmadaSelfSlot()
              if (isDeviceOnline) {
                viewModel.syncNativePilotStats(
                  callsign = adopted,
                  shipId = engine.localPlayer.shipId,
                  foundry = engine.localPlayer.spec.role,
                  mode = engine.mode,
                  pvpKills = engine.pvpKills,
                  pvpDeaths = engine.pvpDeaths,
                  pvpBountyPeak = engine.pvpBountyPeak,
                  allTimeKills = engine.allTimeKills,
                  allTimeDeaths = engine.allTimeDeaths,
                  allTimeBountyPeak = engine.allTimeBountyPeak,
                  convergencesWon = engine.convergencesWon,
                  syndicateTag = engine.localPlayer.syndicateTag,
                  syndicateName = syndicateName,
                  armadaTag = engine.activeArmadaName.ifBlank { "SOLO" },
                  armadaTierSize = engine.getCurrentArmadaSize(),
                )
              }
            }
          }
        } else if (localHasChosenName && cloudCallsign != callsign) {
          val saved = localPrefs.setCallsign(callsign, currentUserId)
          localPrefs.setHasChosenInitialCallsign(true, currentUserId)
          needsInitialSwornCallsign = false
          engine.localPlayer.callsign = saved
          if (isDeviceOnline) {
            viewModel.syncNativePilotStats(
              callsign = saved,
              shipId = engine.localPlayer.shipId,
              foundry = engine.localPlayer.spec.role,
              mode = engine.mode,
              pvpKills = engine.pvpKills,
              pvpDeaths = engine.pvpDeaths,
              pvpBountyPeak = engine.pvpBountyPeak,
              allTimeKills = engine.allTimeKills,
              allTimeDeaths = engine.allTimeDeaths,
              allTimeBountyPeak = engine.allTimeBountyPeak,
              convergencesWon = engine.convergencesWon,
              syndicateTag = engine.localPlayer.syndicateTag,
              syndicateName = syndicateName,
              armadaTag = engine.activeArmadaName.ifBlank { "SOLO" },
              armadaTierSize = engine.getCurrentArmadaSize(),
            )
          }
        }
      }
    }

    if (isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled() && currentUserId.isNotBlank()) {
      val hasValidNameNow =
        isValidSwornCallsign(callsign) || localPrefs.hasChosenInitialCallsign(currentUserId)
      needsInitialSwornCallsign = !hasValidNameNow
    } else {
      needsInitialSwornCallsign = false
    }
  }

  LaunchedEffect(cloudProgressionJson, currentUserId, isGoogleAuthenticated) {
    val rawJson = cloudProgressionJson
    if (
      !rawJson.isNullOrBlank() &&
        isGoogleAuthenticated &&
        !localPrefs.isGuestBypassEnabled() &&
        currentUserId.isNotBlank() &&
        localPrefs.mergeCloudProgressionJson(currentUserId, rawJson)
    ) {
      val syncedShipResMap = localPrefs.getAllShipResonances(currentUserId)
      val syncedLiveRes = localPrefs.getLiveResonance(currentUserId)
      val syncedPeakRes = localPrefs.getPeakResonance(currentUserId)
      shipResonancesState = syncedShipResMap
      engine.liveResonance = syncedLiveRes
      engine.peakResonance = syncedPeakRes
      engine.loadShipResonances(syncedShipResMap, syncedLiveRes)
      for (id in 1..10) {
        engine.shipResonanceById[id] = syncedShipResMap[id] ?: 0
      }
      engine.localPlayer.liveResonanceRating = engine.getShipResonance(engine.localPlayer.shipId)

      engine.pvpKills = localPrefs.getPvpKills(currentUserId)
      engine.pvpDeaths = localPrefs.getPvpDeaths(currentUserId)
      engine.pvpBountyPeak = localPrefs.getPvpBountyPeak(currentUserId)
      engine.allTimeKills = localPrefs.getAllTimeKills(currentUserId)
      engine.allTimeDeaths = localPrefs.getAllTimeDeaths(currentUserId)
      engine.allTimeBountyPeak = localPrefs.getAllTimeBountyPeak(currentUserId)
      engine.convergencesWon = localPrefs.getConvergencesWon(currentUserId)
      engine.hvtEliminations = localPrefs.getHvtEliminations(currentUserId)
      engine.greensCollected = localPrefs.getGreensCollected(currentUserId)

      val bOwned = isFrameBPurchasedNow()
      slot9BUnlocked = bOwned
      slot9CUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame C", syncedLiveRes, bOwned)
      slot9DUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame D", syncedLiveRes, bOwned)
      slot9EUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame E", syncedLiveRes, bOwned)

      val resolvedSlotId =
        localPrefs.getActiveCustomSlotId(currentUserId).let { cand ->
          if (RiftProgressionCatalog.isFrameSlotActive(cand, syncedLiveRes, bOwned)) cand else "Frame A"
        }
      activeCustomSlotId = resolvedSlotId
      localPrefs.setActiveCustomSlotId(resolvedSlotId, currentUserId)
      val reloadedSlot = localPrefs.getCustomShipSlot(resolvedSlotId, currentUserId)
      activeCustomSlot = reloadedSlot
      RiftCodex.updateActiveCustomShipSlot(reloadedSlot)
      engine.spentCustomizationPoints = reloadedSlot.totalAllocatedPoints()
      engine.syncLocalPlayerCustomShipSpec()

      syndicateTag = localPrefs.getSyndicateTag(currentUserId)
      syndicateName = localPrefs.getSyndicateName(currentUserId)
      engine.localPlayer.syndicateTag = syndicateTag
      engine.syncLocalArmadaSelfSlot()
      syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)

      syncEquippedCosmeticsToEngine(engine)
      frameTick++
    }
  }

  val mergedLivePilots =
    remember(sectorPilotsState, allOnlineHumansState, blockedPilotUids) {
      val byUid = linkedMapOf<String, LivePilotState>()
      for (pilot in allOnlineHumansState) {
        val pUid = pilot.userId.ifEmpty { pilot.id }
        if (pUid.isBlank() || pUid in blockedPilotUids) continue
        byUid[pUid] = pilot
      }
      val sectorList = (sectorPilotsState as? UiState.Success)?.data.orEmpty()
      for (pilot in sectorList) {
        val pUid = pilot.userId.ifEmpty { pilot.id }
        if (pUid.isBlank() || pUid in blockedPilotUids) continue
        val prev = byUid[pUid]
        if (prev == null) {
          byUid[pUid] = pilot
        } else {
          val prevMs = prev.updatedAt?.toDate()?.time ?: 0L
          val curMs = pilot.updatedAt?.toDate()?.time ?: 0L
          if (curMs >= prevMs) {
            byUid[pUid] = pilot
          }
        }
      }
      byUid.values.toList()
    }

  val remoteOnlyLivePilots =
    remember(mergedLivePilots, currentUserId) {
      mergedLivePilots.filter { pilot ->
        val pUid = pilot.userId.ifEmpty { pilot.id }
        pUid.isNotBlank() && pUid != currentUserId
      }
    }

  var lastBroadcastSectorSent by remember { mutableStateOf("") }

  fun pushLivePilotHeartbeatNow() {
    if (!isGoogleAuthenticated || !isDeviceOnline) return
    val suspended = suspendedActiveMatch
    if (suspended != null) {
      suspended.localPlayerSnapshot.equippedHullSkin = engine.localPlayer.equippedHullSkin
      suspended.localPlayerSnapshot.equippedKillFinisher = engine.localPlayer.equippedKillFinisher
      suspended.localPlayerSnapshot.equippedWarpStyle = engine.localPlayer.equippedWarpStyle
      suspended.localPlayerSnapshot.equippedHvtHaloStyle = engine.localPlayer.equippedHvtHaloStyle
    }
    val queueTargetSector =
      matchmakingQueueState.targetSectorKey.takeIf { matchmakingQueueState.isQueueActive }
    val p = suspended?.localPlayerSnapshot ?: engine.localPlayer
    val activeLiveMatch =
      suspended != null || (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift)
    val safeCallsign =
      p.callsign.trim().ifBlank { callsign.trim() }.ifBlank { "PILOT" }.take(24).let {
        if (it.length < 2) "PILOT" else it
      }
    val broadcastSector =
      when {
        !queueTargetSector.isNullOrBlank() -> queueTargetSector
        suspended != null -> suspended.sectorTag
        else -> engine.activeMatchSectorTag()
      }
    if (broadcastSector != lastBroadcastSectorSent) {
      lastBroadcastSectorSent = broadcastSector
      viewModel.setActiveSector(broadcastSector)
    }
    val cleanLiveSynTag = localPrefs.sanitizeSyndicateTag(p.syndicateTag)
    val baseBomb =
      p.spec.bombType
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_-]"), "")
        .take(18)
        .ifEmpty { "NONE" }
    val skin = p.equippedHullSkin.coerceIn(0, 5)
    val fin = p.equippedKillFinisher.coerceIn(0, 5)
    val warp = 0
    val halo = p.equippedHvtHaloStyle.coerceIn(0, 4)
    val encodedSecondaryType = "${baseBomb}__C${skin}${fin}${warp}${halo}"
    viewModel.syncNativeLiveState(
      sectorId = broadcastSector,
      callsign = safeCallsign,
      syndicateTag = cleanLiveSynTag,
      armadaName = p.armadaName.take(12),
      shipId = p.shipId.coerceIn(1, 10),
      freq = p.freq.coerceIn(0, 99),
      x = p.x.coerceIn(-99000f, 99000f),
      y = p.y.coerceIn(-99000f, 99000f),
      vx = if (suspended != null) 0f else p.vx.coerceIn(-4900f, 4900f),
      vy = if (suspended != null) 0f else p.vy.coerceIn(-4900f, 4900f),
      angle = p.angle.coerceIn(-99f, 99f),
      weaponAngle = p.weaponAngle.coerceIn(-99f, 99f),
      isFiringPrimary =
        suspended == null &&
          activeLiveMatch &&
          engine.fireStickActive &&
          !engine.isCancelActive &&
          p.canFire &&
          p.respawnTimer <= 0f,
      isAfterburning = suspended == null && activeLiveMatch && p.afterburning && p.respawnTimer <= 0f,
      isCloaked = activeLiveMatch && p.isCloaked,
      isRespawning = activeLiveMatch && p.respawnTimer > 0f,
      isInStasisBrig = activeLiveMatch && p.isInStasisBrig,
      secondarySeq = engine.localSecondaryFireSeq,
      secondaryType = encodedSecondaryType,
      secondaryAim = p.weaponAngle.coerceIn(-99f, 99f),
      flux = p.flux.coerceIn(0f, 10000f),
      maxFlux = p.maxFlux.coerceIn(100f, 10000f),
      bounty = p.bounty.coerceAtLeast(0),
      liveResonance = engine.liveResonance.coerceIn(0, 1000000),
    )
  }

  DisposableEffect(engine, currentUserId, isGoogleAuthenticated, isDeviceOnline) {
    var lastLifecyclePushElapsedMs = 0L
    engine.onLocalLifecycleSyncNeeded = {
      val nowElapsed = android.os.SystemClock.elapsedRealtime()
      if (nowElapsed - lastLifecyclePushElapsedMs >= 30L) {
        lastLifecyclePushElapsedMs = nowElapsed
        pushLivePilotHeartbeatNow()
      }
    }
    onDispose {
      engine.onLocalLifecycleSyncNeeded = {}
    }
  }

  LaunchedEffect(
    currentUserId,
    callsign,
    syndicateTag,
    engine.activeArmadaName,
    selectedShipId,
    engine.liveResonance,
    isDeviceOnline,
    mergedLivePilots,
    matchmakingQueueState.isQueueActive,
  ) {
    matchmakingQueueViewModel.updateLobbySnapshot(
      currentUserId = currentUserId,
      localCallsign = callsign,
      localSyndicateTag = syndicateTag,
      localArmadaName = engine.activeArmadaName,
      localShipId = selectedShipId,
      localLiveResonance = engine.liveResonance,
      isDeviceOnline = isDeviceOnline,
      mergedLivePilots = mergedLivePilots,
    )
  }

  fun enqueueOrExecuteResonanceMatchmaking(
    modeTitle: String,
    riftLabel: String,
    targetSectorKey: String,
    rankedMode: RankedGameMode,
    isCustomInstance: Boolean,
    onExecuteLaunch: () -> Unit,
  ) {
    matchmakingQueueViewModel.updateLobbySnapshot(
      currentUserId = currentUserId,
      localCallsign = callsign,
      localSyndicateTag = syndicateTag,
      localArmadaName = engine.activeArmadaName,
      localShipId = selectedShipId,
      localLiveResonance = engine.liveResonance,
      isDeviceOnline = isDeviceOnline,
      mergedLivePilots = mergedLivePilots,
    )
    matchmakingQueueViewModel.enqueueOrExecute(
      modeTitle = modeTitle,
      riftLabel = riftLabel,
      targetSectorKey = targetSectorKey,
      rankedMode = rankedMode,
      isCustomInstance = isCustomInstance,
      onNoTeamsNotice = { msg ->
        toastMessage = msg
        toastVersion++
      },
      onExecuteLaunch = onExecuteLaunch,
    )
  }

  LaunchedEffect(
    matchmakingQueueState.isQueueActive,
    matchmakingQueueState.targetSectorKey,
    engine.hasJoinedMatch,
    engine.activeMatchSectorTag(),
  ) {
    if (isGoogleAuthenticated && isDeviceOnline) {
      pushLivePilotHeartbeatNow()
    }
  }

  LaunchedEffect(
    remoteOnlyLivePilots,
    suspendedActiveMatch == null,
    engine.isEphemeralPracticeRift,
    engine.hasJoinedMatch,
    engine.activeMatchSectorTag(),
  ) {
    engine.updateRemotePilots(remoteOnlyLivePilots, currentUserId)
  }

  LaunchedEffect(sectorCombatEvents, currentUserId) {
    if (sectorCombatEvents.isNotEmpty() && !engine.isEphemeralPracticeRift) {
      engine.applyIncomingCombatEvents(sectorCombatEvents, currentUserId)
    }
  }

  LaunchedEffect(sectorInstanceState, currentUserId) {
    if (!engine.isEphemeralPracticeRift) {
      engine.applyRemoteSectorInstanceState(sectorInstanceState, currentUserId)
    }
  }

  LaunchedEffect(
    sectorWorldStateJson,
    currentUserId,
    engine.hasJoinedMatch,
    engine.activeMatchSectorTag(),
  ) {
    if (!engine.isEphemeralPracticeRift) {
      engine.applyRemoteSectorWorldStateJson(sectorWorldStateJson, currentUserId)
    }
  }

  LaunchedEffect(cloudPublicCustomConfigs) {
    engine.syncCloudPublicCustomGames(cloudPublicCustomConfigs)
  }

  LaunchedEffect(cloudSyndicatesState) {
    val cloudList = (cloudSyndicatesState as? UiState.Success)?.data ?: return@LaunchedEffect
    localPrefs.mergeCloudSyndicates(cloudList)
  }

  LaunchedEffect(sectorCommsState) {
    val remoteComms = (sectorCommsState as? UiState.Success)?.data ?: return@LaunchedEffect
    val existingIds = chatMessages.map { it.id }.toSet()
    var newIncomingCount = 0
    for (msg in remoteComms) {
      if (msg.id.isNotEmpty() && msg.id !in existingIds) {
        chatMessages.add(msg)
        val isSubspaceOpen = isNexusShellOpen && activeNexusNode == NexusCoreNode.SUBSPACE_COMMS
        if (msg.senderUid != currentUserId && !isSubspaceOpen) {
          newIncomingCount++
        }
      }
    }
    if (newIncomingCount > 0) {
      unreadCommsCount += newIncomingCount
    }
  }

  LaunchedEffect(isNexusShellOpen, matchmakingQueueState.isQueueActive, engine.hasJoinedMatch, frameTick) {
    viewModel.setGlobalDirectoryActive(
      isNexusShellOpen || matchmakingQueueState.isQueueActive || !engine.hasJoinedMatch
    )
    viewModel.setHubMetaStreamsActive(isNexusShellOpen || !engine.hasJoinedMatch)
  }

  val latestRemoteOnlyLivePilots by androidx.compose.runtime.rememberUpdatedState(remoteOnlyLivePilots)

  LaunchedEffect(currentUserId, isGoogleAuthenticated, isDeviceOnline) {
    if (!isGoogleAuthenticated || !isDeviceOnline) return@LaunchedEffect
    pushLivePilotHeartbeatNow()
    while (true) {
      val inActiveCombatOrQueue =
        matchmakingQueueState.isQueueActive ||
          suspendedActiveMatch != null ||
          (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift)
      val hasRemoteHumansInMatch =
        latestRemoteOnlyLivePilots.any { engine.matchesCurrentInstanceSector(it.sectorId) } ||
          engine.hasRemotePilotsInActiveSector()
      val intervalMs =
        when {
          !inActiveCombatOrQueue -> 2500L
          matchmakingQueueState.isQueueActive || hasRemoteHumansInMatch -> 95L
          else -> 650L
        }
      delay(intervalMs)
      pushLivePilotHeartbeatNow()
    }
  }

  LaunchedEffect(currentUserId, isGoogleAuthenticated, isDeviceOnline) {
    if (!isGoogleAuthenticated || !isDeviceOnline) return@LaunchedEffect
    var lastSeededInstanceSectorTag = ""
    while (true) {
      delay(350L)
      if (!engine.hasJoinedMatch || engine.isEphemeralPracticeRift) {
        lastSeededInstanceSectorTag = ""
        continue
      }
      val sectorTag = engine.activeMatchSectorTag()
      val hasRemoteHumansInMatch =
        latestRemoteOnlyLivePilots.any { engine.matchesCurrentInstanceSector(it.sectorId) } ||
          engine.hasRemotePilotsInActiveSector()
      val shouldPublishInstance =
        hasRemoteHumansInMatch ||
          sectorTag.startsWith("CUSTOM_", ignoreCase = true) ||
          lastSeededInstanceSectorTag != sectorTag
      if (
        suspendedActiveMatch == null &&
          engine.effectiveModeRules() != RankedGameMode.SECTOR_CONVERGENCE &&
          engine.isLocalObjectiveHost(currentUserId) &&
          shouldPublishInstance
      ) {
        lastSeededInstanceSectorTag = sectorTag
        viewModel.publishSectorInstanceState(engine.exportSectorInstanceState(currentUserId))
      }
    }
  }

  LaunchedEffect(currentUserId, isGoogleAuthenticated, isDeviceOnline) {
    if (!isGoogleAuthenticated || !isDeviceOnline) return@LaunchedEffect
    var lastSeededWorldSectorTag = ""
    while (true) {
      delay(380L)
      if (!engine.hasJoinedMatch || engine.isEphemeralPracticeRift) {
        lastSeededWorldSectorTag = ""
        continue
      }
      val sectorTag = engine.activeMatchSectorTag()
      val hasRemoteHumansInMatch =
        latestRemoteOnlyLivePilots.any { engine.matchesCurrentInstanceSector(it.sectorId) } ||
          engine.hasRemotePilotsInActiveSector()
      val shouldPublishWorld =
        hasRemoteHumansInMatch ||
          sectorTag.startsWith("CUSTOM_", ignoreCase = true) ||
          lastSeededWorldSectorTag != sectorTag
      if (
        suspendedActiveMatch == null &&
          engine.canPublishSectorWorldState(currentUserId) &&
          shouldPublishWorld
      ) {
        lastSeededWorldSectorTag = sectorTag
        viewModel.publishSectorWorldState(
          sectorId = sectorTag,
          payloadJson = engine.exportSectorWorldStateJson(currentUserId),
        )
      }
    }
  }

  val orderedNexusNodes = remember {
    listOf(
      NexusCoreNode.ORBITAL_HUB,
      NexusCoreNode.SUBSPACE_COMMS,
      NexusCoreNode.CONVERGENCE_GATE,
      NexusCoreNode.HANGAR_DECK,
      NexusCoreNode.RIFT_CONDUIT,
      NexusCoreNode.SYNDICATE_CITADEL,
      NexusCoreNode.ARCHIVE_CODEX,
      NexusCoreNode.HELM_SYSTEMS,
    )
  }

  LaunchedEffect(engine.currentCustomGame, engine.activeRankedMode) {
    if (engine.currentCustomGame == null) {
      RiftCalibrationState.enforceRankedFactoryDefaultsIfNeeded(engine)
    }
  }

  LaunchedEffect(latestCalibBroadcast?.updatedAtMs, engine.currentCustomGame) {
    val broadcast = latestCalibBroadcast
    val activeCustom = engine.currentCustomGame
    if (
      activeCustom != null &&
        broadcast != null &&
        (broadcast.customGameId == activeCustom.instanceId ||
          broadcast.customGameId == "global_custom" ||
          broadcast.customGameId == "custom")
    ) {
      RiftCalibrationState.applyRemoteCustomGameSyncPayload(
        broadcast.payloadJson,
        engine,
        context,
      )
      toastMessage = "CALIBRATION SYNCED BY ${broadcast.authorCallsign.uppercase(Locale.US)}"
      toastVersion++
    }
  }

  LaunchedEffect(
    isNexusShellOpen,
    RiftCalibrationState.isCalibrationModalOpen,
    engine.hasJoinedMatch,
    frameTick,
  ) {
    val isInMenu =
      isNexusShellOpen ||
        RiftCalibrationState.isCalibrationModalOpen ||
        !engine.hasJoinedMatch
    engine.isInLobbyStaging = isInMenu
    if (isInMenu) {
      engine.localPlayer.isIdleDraining = false
      engine.localPlayer.playfieldIdleTimer = 0f
      engine.localPlayer.safeZoneStayTimer = 0f
      engine.localPlayer.safeZoneLockoutTimer = 0f
    } else {
      arenaViewRef?.requestFocus()
    }
  }

  BackHandler {
    if (RiftCalibrationState.isUiUnlockedForDragging && RiftCalibrationState.isCalibrationModalOpen) {
      RiftCalibrationState.isUiUnlockedForDragging = false
      RiftCalibrationState.isCalibrationModalOpen = false
      hudDragOpenedFromHelm = false
      openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
    } else if (RiftCalibrationState.isCalibrationModalOpen) {
      RiftCalibrationState.isCalibrationModalOpen = false
    } else if (showFullChangelogModal) {
      showFullChangelogModal = false
    } else if (showExitTutorialConfirmModal) {
      showExitTutorialConfirmModal = false
    } else if (!isNexusShellOpen && engine.isEphemeralPracticeRift) {
      showExitTutorialConfirmModal = true
    } else if (isNexusShellOpen && activeNexusNode != NexusCoreNode.ORBITAL_HUB) {
      activeNexusNode = NexusCoreNode.ORBITAL_HUB
    } else if (isNexusShellOpen && activeNexusNode == NexusCoreNode.ORBITAL_HUB) {
      if (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift) {
        isNexusShellOpen = false
      }
    } else {
      openNexusNode(NexusCoreNode.ORBITAL_HUB)
    }
  }

  val isLiveHudDragPillOpen =
    RiftCalibrationState.isUiUnlockedForDragging && RiftCalibrationState.isCalibrationModalOpen

  val isAnyModalCoveringArena =
    (isNexusShellOpen ||
      showFullChangelogModal ||
      showExitTutorialConfirmModal ||
      needsInitialSwornCallsign) && !isLiveHudDragPillOpen

  val isHubOverwatchVisible =
    isNexusShellOpen &&
      activeNexusNode == NexusCoreNode.ORBITAL_HUB &&
      !showFullChangelogModal &&
      !needsInitialSwornCallsign &&
      !isLiveHudDragPillOpen

  val overwatchInstances =
    remember(
      mergedLivePilots,
      cloudPublicCustomConfigs,
      callsign,
      frameTick,
      engine.hasJoinedMatch,
      engine.isEphemeralPracticeRift,
      engine.activeRankedMode,
      engine.currentCustomGame?.instanceId,
    ) {
      val cleanHumans = mergedLivePilots
      val publicHourResetSec =
        (3600 - ((System.currentTimeMillis() / 1000L) % 3600L).toInt()).coerceIn(1, 3600)

      fun humanStatsForSector(sectorTag: String, fallbackSimResonance: Int): Triple<Int, Int, Int> {
        val matching =
          cleanHumans.filter { p ->
            val pSec = p.sectorId.trim()
            if (sectorTag.equals("SECTOR_CONVERGENCE", ignoreCase = true)) {
              pSec.equals("SECTOR_CONVERGENCE", ignoreCase = true) ||
                pSec.equals("FFA", ignoreCase = true)
            } else {
              pSec.equals(sectorTag, ignoreCase = true)
            }
          }
        if (matching.isEmpty()) {
          val simAvg = (fallbackSimResonance / 6).coerceAtLeast(180)
          return Triple(0, fallbackSimResonance, simAvg)
        }
        val combinedRes =
          matching.sumOf { p ->
            if (p.liveResonance > 0L) p.liveResonance.toInt()
            else (p.bounty.toInt() / 2).coerceAtLeast(180)
          }
        val avgRes = (combinedRes / matching.size).coerceAtLeast(0)
        return Triple(matching.size, combinedRes, avgRes)
      }

      val list = mutableListOf<OverwatchRiftInstance>()

      // 1. Always-running public Sector Convergence (1-hour reset)
      val (pCount1Raw, cRes1, avgRes1) = humanStatsForSector("SECTOR_CONVERGENCE", 1420)
      val pCount1 =
        maxOf(
          pCount1Raw,
          engine.getHumanPilotCountForSectorKey("SECTOR_CONVERGENCE", RankedGameMode.SECTOR_CONVERGENCE),
        )
      list.add(
        OverwatchRiftInstance(
          key = "SECTOR_CONVERGENCE",
          modeTitle = RankedGameMode.SECTOR_CONVERGENCE.title.uppercase(Locale.US),
          riftLabel = "",
          rankedMode = RankedGameMode.SECTOR_CONVERGENCE,
          customConfig = null,
          pilotCount = pCount1,
          combinedResonance = cRes1,
          seedSalt = 101,
          avgResonance = avgRes1,
          remainingSeconds = publicHourResetSec,
        )
      )

      // 2. Always-running public Flux Core (1-hour reset)
      val (pCount3Raw, cRes3, avgRes3) = humanStatsForSector("FLUX_CORE", 1080)
      val pCount3 =
        maxOf(
          pCount3Raw,
          engine.getHumanPilotCountForSectorKey("FLUX_CORE", RankedGameMode.FLUX_CORE),
        )
      list.add(
        OverwatchRiftInstance(
          key = "FLUX_CORE",
          modeTitle = RankedGameMode.FLUX_CORE.title.uppercase(Locale.US),
          riftLabel = "",
          rankedMode = RankedGameMode.FLUX_CORE,
          customConfig = null,
          pilotCount = pCount3,
          combinedResonance = cRes3,
          seedSalt = 202,
          avgResonance = avgRes3,
          remainingSeconds = publicHourResetSec,
        )
      )

      // 3. Strictly your own active Custom Game ONLY if baseMode is SECTOR_CONVERGENCE (FFA) or FLUX_CORE
      val ownEligibleCustoms =
        buildList {
          val seen = hashSetOf<String>()
          val activeJoinedInstanceId =
            if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
              engine.currentCustomGame?.instanceId.orEmpty()
            } else {
              ""
            }
          for (c in cloudPublicCustomConfigs + engine.activeCustomGames) {
            val isAllowedBase =
              c.baseMode == RankedGameMode.SECTOR_CONVERGENCE ||
                c.baseMode == RankedGameMode.FLUX_CORE
            val isOwnCustom =
              (callsign.isNotBlank() && c.hostCallsign.equals(callsign, ignoreCase = true)) ||
                (activeJoinedInstanceId.isNotBlank() &&
                  c.instanceId.equals(activeJoinedInstanceId, ignoreCase = true))
            if (isAllowedBase && isOwnCustom && seen.add(c.instanceId.uppercase(Locale.US))) {
              add(c)
            }
          }
        }
      ownEligibleCustoms.forEach { cfg ->
        val sectorKey = "CUSTOM_${cfg.instanceId}"
        val simFallback = 720 + (kotlin.math.abs(cfg.instanceId.hashCode()) % 420)
        val (pCountRaw, cRes, avgRes) = humanStatsForSector(sectorKey, simFallback)
        val pCount = maxOf(pCountRaw, engine.getHumanPilotCountForSectorKey(sectorKey, cfg.baseMode))
        val customRemSec =
          if (cfg.matchDurationMinutes <= 0) publicHourResetSec
          else (cfg.matchDurationMinutes.coerceIn(1, 120) * 60)
        list.add(
          OverwatchRiftInstance(
            key = sectorKey,
            modeTitle = cfg.title.ifBlank { "CUSTOM • ${cfg.baseMode.title}" }.uppercase(Locale.US),
            riftLabel = "",
            rankedMode = cfg.baseMode,
            customConfig = cfg,
            pilotCount = pCount,
            combinedResonance = cRes,
            seedSalt = cfg.instanceId.hashCode(),
            avgResonance = avgRes,
            remainingSeconds = customRemSec,
          )
        )
      }

      // 4. Active Joined Match Priority: when currently deployed in any real match (including team
      // modes like Fracture / Rift Skirmish / Rift Control / Stasis Breach / Syndicate Wars or any
      // Custom Rift), prepend the player's actual active match so Overwatch mirrors its live title,
      // team bracket, pilot count, Resonance, and timer without allowing unjoined scouting.
      if (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift) {
        val activeSectorKey = engine.activeMatchSectorTag()
        val activeMode = engine.effectiveModeRules()
        val activeCustom = engine.currentCustomGame
        val activePilotCount = maxOf(1, engine.ships.count { it.isHuman })
        val activeCombinedResonance =
          engine.ships
            .filter { it.isHuman }
            .sumOf {
              if (it.isLocalPlayer) engine.liveResonance
              else it.liveResonanceRating.coerceAtLeast(0)
            }
            .coerceAtLeast(engine.liveResonance)
        val activeAvgResonance =
          (activeCombinedResonance / activePilotCount.coerceAtLeast(1)).coerceAtLeast(0)
        val activeRemainingSec =
          when (activeMode) {
            RankedGameMode.FRACTURE -> engine.fractureMatchTimerSec.toInt()
            RankedGameMode.RIFT_CONTROL -> engine.riftControlMatchTimerSec.toInt()
            RankedGameMode.STASIS_BREACH -> engine.stasisBreachMatchTimerSec.toInt()
            RankedGameMode.RIFT_SKIRMISH,
            RankedGameMode.SYNDICATE_WARS -> engine.skirmishRoundTimerSec.toInt()
            else -> (engine.publicMatchCycleLimitSec - engine.publicMatchDurationSec).toInt()
          }.coerceAtLeast(0)
        val activeMatchInstance =
          OverwatchRiftInstance(
            key = activeSectorKey,
            modeTitle =
              (activeCustom?.title?.takeIf { it.isNotBlank() } ?: activeMode.title)
                .uppercase(Locale.US),
            riftLabel =
              if (activeCustom != null) {
                "CUSTOM"
              } else if (engine.isTeamBasedRankedMode()) {
                "${engine.activeTeamSizeBracket}V${engine.activeTeamSizeBracket}"
              } else {
                ""
              },
            rankedMode = activeMode,
            customConfig = activeCustom,
            pilotCount = activePilotCount,
            combinedResonance = activeCombinedResonance,
            seedSalt = engine.currentArenaSeed,
            avgResonance = activeAvgResonance,
            remainingSeconds = activeRemainingSec,
          )
        list.removeAll { it.key.equals(activeSectorKey, ignoreCase = true) }
        list.add(0, activeMatchInstance)
      }

      list.toList()
    }

  val effectiveOverwatchInstance =
    remember(
      overwatchInstances,
      userSelectedOverwatchKey,
      favoriteOverwatchKey,
      engine.hasJoinedMatch,
      engine.isEphemeralPracticeRift,
      engine.activeMatchSectorTag(),
    ) {
      if (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift) {
        val activeSectorKey = engine.activeMatchSectorTag()
        return@remember overwatchInstances.firstOrNull {
          it.key.equals(activeSectorKey, ignoreCase = true)
        } ?: overwatchInstances.first()
      }
      val normUserKey = userSelectedOverwatchKey.removeSuffix("_1")
      val normFavKey = favoriteOverwatchKey.removeSuffix("_1")
      val manualMatch =
        if (userSelectedOverwatchKey.isNotBlank()) {
          overwatchInstances.firstOrNull { it.key == userSelectedOverwatchKey || it.key == normUserKey }
        } else {
          null
        }
      val favMatch =
        if (favoriteOverwatchKey.isNotBlank()) {
          overwatchInstances.firstOrNull { it.key == favoriteOverwatchKey || it.key == normFavKey }
        } else {
          null
        }
      when {
        manualMatch != null -> manualMatch
        favMatch != null -> favMatch
        else -> {
          val humanPopulated = overwatchInstances.filter { it.pilotCount > 0 }
          if (humanPopulated.isNotEmpty()) {
            humanPopulated.maxWithOrNull(
              compareBy<OverwatchRiftInstance> { it.combinedResonance }
                .thenBy { it.pilotCount }
            ) ?: overwatchInstances.first()
          } else {
            overwatchInstances.maxByOrNull { it.combinedResonance } ?: overwatchInstances.first()
          }
        }
      }
    }

  var overwatchZoomUi by remember { mutableFloatStateOf(1.0f) }

  DisposableEffect(lifecycleOwner, sfx) {
    val isCurrentlyResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
    RiftSoundSynthesizer.notifyAppForegroundState(isCurrentlyResumed)
    sfx.setAppForeground(isCurrentlyResumed)
    arenaViewRef?.onHostForegroundChanged(isCurrentlyResumed)

    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> {
          RiftSoundSynthesizer.notifyAppForegroundState(true)
          sfx.setAppForeground(true)
          arenaViewRef?.onHostForegroundChanged(true)
        }
        Lifecycle.Event.ON_PAUSE,
        Lifecycle.Event.ON_STOP,
        Lifecycle.Event.ON_DESTROY -> {
          if (event == Lifecycle.Event.ON_PAUSE) {
            drainArenaRsiPerfSnapshotNow()
          }
          RiftSoundSynthesizer.notifyAppForegroundState(false)
          sfx.setAppForeground(false)
          arenaViewRef?.onHostForegroundChanged(false)
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      sfx.setAppForeground(false)
    }
  }

  LaunchedEffect(effectiveOverwatchInstance.key) {
    overwatchZoomUi = 1.0f
    arenaViewRef?.resetOverwatchCamera()
  }

  LaunchedEffect(
    isHubOverwatchVisible,
    effectiveOverwatchInstance.key,
    engine.hasJoinedMatch,
  ) {
    if (isHubOverwatchVisible) {
      drainArenaRsiPerfSnapshotNow()
    }
    arenaViewRef?.isHubOverwatchMode = isHubOverwatchVisible
    if (isHubOverwatchVisible && !engine.hasJoinedMatch) {
      engine.configureHubOverwatchInstance(
        instanceKey = effectiveOverwatchInstance.key,
        rankedMode = effectiveOverwatchInstance.rankedMode,
        customConfig = effectiveOverwatchInstance.customConfig,
        seedSalt = effectiveOverwatchInstance.seedSalt,
      )
      engine.updateRemotePilots(mergedLivePilots, currentUserId)
    } else if (!isHubOverwatchVisible) {
      engine.isHubOverwatchActive = false
      overwatchZoomUi = 1.0f
      arenaViewRef?.resetOverwatchCamera()
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xFF02050B))
        .onPreviewKeyEvent { keyEvent ->
          val native = keyEvent.nativeKeyEvent
          if (native.action == KeyEvent.ACTION_DOWN && native.repeatCount == 0) {
            when (native.keyCode) {
              KeyEvent.KEYCODE_BUTTON_START -> {
                RiftCalibrationState.gamepadConnected = true
                val isHangarBayOpen =
                  isNexusShellOpen &&
                    activeNexusNode == NexusCoreNode.ORBITAL_HUB &&
                    (hubRequestedSideBay == "HANGAR_BAY" || hubRequestedSideBay == "RIFT_FRAME_BAY")
                if (isHangarBayOpen) {
                  isNexusShellOpen = false
                } else {
                  openNexusNode(NexusCoreNode.HANGAR_DECK)
                }
                sfx.playMutedClick()
                true
              }

              KeyEvent.KEYCODE_BUTTON_SELECT -> {
                RiftCalibrationState.gamepadConnected = true
                if (RiftCalibrationState.isUiUnlockedForDragging) {
                  RiftCalibrationState.isUiUnlockedForDragging = false
                  RiftCalibrationState.isCalibrationModalOpen = false
                  hudDragOpenedFromHelm = false
                  openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
                } else {
                  RiftCalibrationState.isCalibrationModalOpen = false
                  val isHelmOpen =
                    isNexusShellOpen &&
                      activeNexusNode == NexusCoreNode.ORBITAL_HUB &&
                      hubRequestedSideBay == "HELM_CODEX_BAY"
                  if (isHelmOpen) {
                    isNexusShellOpen = false
                  } else {
                    openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
                  }
                }
                sfx.playMutedClick()
                true
              }

              KeyEvent.KEYCODE_BUTTON_L1 -> {
                if (isNexusShellOpen) {
                  RiftCalibrationState.gamepadConnected = true
                  val curIdx = orderedNexusNodes.indexOf(activeNexusNode)
                  val nextIdx = if (curIdx <= 0) orderedNexusNodes.lastIndex else curIdx - 1
                  openNexusNode(orderedNexusNodes[nextIdx])
                  sfx.playMutedClick()
                  true
                } else {
                  false
                }
              }

              KeyEvent.KEYCODE_BUTTON_R1 -> {
                if (isNexusShellOpen) {
                  RiftCalibrationState.gamepadConnected = true
                  val curIdx = orderedNexusNodes.indexOf(activeNexusNode)
                  val nextIdx =
                    if (curIdx < 0 || curIdx >= orderedNexusNodes.lastIndex) 0 else curIdx + 1
                  openNexusNode(orderedNexusNodes[nextIdx])
                  sfx.playMutedClick()
                  true
                } else {
                  false
                }
              }

              KeyEvent.KEYCODE_BUTTON_B,
              KeyEvent.KEYCODE_ESCAPE -> {
                if (!isNexusShellOpen && engine.isEphemeralPracticeRift) {
                  showExitTutorialConfirmModal = !showExitTutorialConfirmModal
                  sfx.playMutedClick()
                  true
                } else {
                  false
                }
              }

              else -> false
            }
          } else {
            false
          }
        }
        .testTag("rift_arena_native_container")
  ) {
    // 1. High-Performance 120Hz Native Canvas View (Unscaled 1:1 Device Pixels)
    AndroidView(
      modifier = Modifier.fillMaxSize().testTag("rift_arena_canvas_view"),
      factory = { ctx ->
        RiftArenaView(
          context = ctx,
          engine = engine,
          onHudTelemetryTick = { fps ->
            currentFps = fps
            frameTick++
          },
          onGamepadCycleCameraZoom = { deltaSteps ->
            val nextZoom = (cameraZoom + deltaSteps * 0.15f).coerceIn(0.50f, 1.50f)
            cameraZoom = nextZoom
            engine.cameraZoom = nextZoom
            localPrefs.setCameraZoom(nextZoom)
          },
          onGamepadToggleHangar = {
            val isHangarBayOpen =
              isNexusShellOpen &&
                activeNexusNode == NexusCoreNode.ORBITAL_HUB &&
                (hubRequestedSideBay == "HANGAR_BAY" || hubRequestedSideBay == "RIFT_FRAME_BAY")
            if (isHangarBayOpen) {
              isNexusShellOpen = false
            } else {
              openNexusNode(NexusCoreNode.HANGAR_DECK)
            }
            sfx.playMutedClick()
          },
          onGamepadToggleCalibration = {
            if (RiftCalibrationState.isUiUnlockedForDragging) {
              RiftCalibrationState.isUiUnlockedForDragging = false
              RiftCalibrationState.isCalibrationModalOpen = false
              hudDragOpenedFromHelm = false
              openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
            } else {
              RiftCalibrationState.isCalibrationModalOpen = false
              val isHelmOpen =
                isNexusShellOpen &&
                  activeNexusNode == NexusCoreNode.ORBITAL_HUB &&
                  hubRequestedSideBay == "HELM_CODEX_BAY"
              if (isHelmOpen) {
                isNexusShellOpen = false
              } else {
                openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
              }
            }
            sfx.playMutedClick()
          },
          onGamepadOpenNexus = {
            openNexusNode(NexusCoreNode.ORBITAL_HUB)
            sfx.playMutedClick()
          },
        ).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          isModalOverlayOpen = isAnyModalCoveringArena
          isHubOverwatchMode = isHubOverwatchVisible
          arenaViewRef = this
        }
      },
      update = { view ->
        view.isModalOverlayOpen = isAnyModalCoveringArena
        view.isHubOverwatchMode = isHubOverwatchVisible
      },
    )

    // 2. Fullscreen Combat HUD Overlay Scaled Under the 960x540 Virtual Reference Viewport
    DeviceAwareModalAutoScaler(bypassScaling = false) {
      RiftHudOverlay(
        engine = engine,
        fps = currentFps,
        sfxEnabled = sfxEnabled,
        unreadCommsCount = unreadCommsCount,
        toastMessage = toastMessage,
        frameTick = frameTick,
        cameraZoom = cameraZoom,
        isModalOpen = isAnyModalCoveringArena,
        onOpenHangar = { openNexusNode(NexusCoreNode.HANGAR_DECK) },
        onOpenCodex = {
          openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
        },
        onOpenSyndicateCommand = {
          syndicateStatusBanner = null
          syndicateSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS
          openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
        },
        onOpenArmadaFleet = {
          syndicateSubDeck = SyndicateCitadelSubDeck.STRIKE_WING
          openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
        },
        onOpenComms = {
          nexusInitialLayoutMode = NexusHubLayoutMode.SPLIT_COMMAND
          openNexusNode(NexusCoreNode.SUBSPACE_COMMS)
        },
        onOpenDossier = {
          archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
          openNexusNode(NexusCoreNode.ARCHIVE_CODEX)
        },
        onOpenProgression = {
          openNexusNode(NexusCoreNode.RIFT_CONDUIT)
        },
        onOpenSettings = { openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0) },
        onCycleCameraZoom = {
          val nextZoom =
            when {
              cameraZoom < 0.70f -> 0.75f
              cameraZoom < 0.95f -> 1.0f
              cameraZoom < 1.20f -> 1.25f
              cameraZoom < 1.45f -> 1.5f
              else -> 0.5f
            }
          cameraZoom = nextZoom
          engine.cameraZoom = nextZoom
          localPrefs.setCameraZoom(nextZoom)
          toastMessage = String.format(Locale.US, "CAMERA FOV SET TO %.2fx", nextZoom)
          toastVersion++
        },
        isNexusStreaming = isNexusStreaming,
        onOpenNexus = {
          nexusInitialLayoutMode = NexusHubLayoutMode.SPLIT_COMMAND
          openNexusNode(NexusCoreNode.ORBITAL_HUB)
        },
        onRequestExitTutorial = {
          showExitTutorialConfirmModal = true
          sfx.playMutedClick()
        },
        onOpenModes = {
          nexusInitialLayoutMode = NexusHubLayoutMode.DECK_ONLY
          openNexusNode(NexusCoreNode.CONVERGENCE_GATE)
        },
        onEngageBrake = {
          engine.engageManualBrake()
          frameTick++
        },
        onToggleMultifire = {
          engine.toggleMultifire()
          frameTick++
        },
      )
    }

    // 3. Single Persistent NEXUS CORE Spatial Shell & Overlays Under Global DeviceAwareModalAutoScaler
    val hasAnyModalVisible =
      isNexusShellOpen ||
        showFullChangelogModal ||
        showExitTutorialConfirmModal ||
        isLiveHudDragPillOpen ||
        needsInitialSwornCallsign ||
        matchmakingQueueState.isQueueActive ||
        matchmakingQueueState.noticeMessage != null

    if (hasAnyModalVisible) {
      DeviceAwareModalAutoScaler(bypassScaling = false) {
        Box(modifier = Modifier.fillMaxSize()) {
          if (isNexusShellOpen) {
            val rawCloudLeaderboard =
              (leaderboardState as? UiState.Success)?.data ?: emptyList()
            val realSwornCloudLeaderboard =
              remember(rawCloudLeaderboard) {
                rawCloudLeaderboard.filter { entry ->
                  val cleanSyn = RiftGameEngine.cleanTag(entry.syndicateTag)
                  val cleanName = entry.callsign.trim().uppercase(Locale.US)
                  cleanName.isNotBlank() &&
                    !cleanName.contains("[BOT]") &&
                    !cleanName.startsWith("RFT-") &&
                    cleanName != "COMMANDER" &&
                    cleanSyn != "BOT" &&
                    cleanSyn != "RFT" &&
                    cleanSyn != "GUEST"
                }
              }

            val onlineHumanPilotsList = mergedLivePilots

            val highestBountySummary =
              remember(
                realSwornCloudLeaderboard,
                engine.allTimeBountyPeak,
                isGoogleAuthenticated,
                callsign,
                syndicateTag,
                frameTick,
              ) {
                val topCloudEntry = realSwornCloudLeaderboard.maxByOrNull { it.allTimeBounty }
                val topRemoteHumanShip =
                  engine.ships
                    .filter { s ->
                      s != engine.localPlayer &&
                        s.isHuman &&
                        !s.callsign.contains("[BOT]", ignoreCase = true) &&
                        !s.callsign.startsWith("RFT-", ignoreCase = true) &&
                        RiftGameEngine.cleanTag(s.syndicateTag) !in
                          setOf("BOT", "RFT", "GUEST")
                    }
                    .maxByOrNull { it.bounty }

                val cloudMax = topCloudEntry?.allTimeBounty ?: 0L
                val localIsSworn =
                  isGoogleAuthenticated &&
                    callsign.isNotBlank() &&
                    !callsign.startsWith("RFT-", ignoreCase = true) &&
                    !callsign.contains("[BOT]", ignoreCase = true) &&
                    callsign != "COMMANDER"
                val localMax =
                  if (localIsSworn) {
                    maxOf(
                      engine.allTimeBountyPeak,
                      allTimePeakSnapshot?.bountyReached?.toLong() ?: 0L,
                    )
                  } else {
                    0L
                  }
                val remoteLiveMax = (topRemoteHumanShip?.bounty ?: 0).toLong()

                when {
                  cloudMax >= localMax &&
                    cloudMax >= remoteLiveMax &&
                    cloudMax > 0L &&
                    topCloudEntry != null -> {
                    val tag = RiftGameEngine.cleanTag(topCloudEntry.syndicateTag)
                    val prefix = if (tag.isNotBlank() && tag != "FREE") "[$tag] " else ""
                    "$prefix${topCloudEntry.callsign} (${topCloudEntry.allTimeBounty})"
                  }
                  localIsSworn && localMax >= remoteLiveMax && localMax > 0L -> {
                    val cleanSyn = RiftGameEngine.cleanTag(syndicateTag)
                    val prefix =
                      if (
                        cleanSyn.isNotBlank() &&
                          cleanSyn !in setOf("GUEST", "FREE", "RFT", "BOT")
                      ) {
                        "[$cleanSyn] "
                      } else {
                        ""
                      }
                    "$prefix$callsign ($localMax)"
                  }
                  topRemoteHumanShip != null && remoteLiveMax > 0L -> {
                    val cleanSyn = RiftGameEngine.cleanTag(topRemoteHumanShip.syndicateTag)
                    val prefix =
                      if (
                        cleanSyn.isNotBlank() &&
                          cleanSyn !in setOf("GUEST", "FREE", "RFT", "BOT")
                      ) {
                        "[$cleanSyn] "
                      } else {
                        ""
                      }
                    "$prefix${topRemoteHumanShip.callsign} (${topRemoteHumanShip.bounty})"
                  }
                  else -> "NO SWORN RECORD"
                }
              }

            val activeShipTitle =
              remember(engine.localPlayer.shipId, activeCustomSlot, frameTick) {
                engine.formatShipLabel(engine.localPlayer)
              }

            val buildLiveSnapshot: () -> String = {
              RiftNexusKnowledge.compileLiveSnapshot(
                engine = engine,
                localPrefs = localPrefs,
                currentUserId = currentUserId,
                callsign = callsign,
                syndicateTag = syndicateTag,
                syndicateName = syndicateName,
                cloudLeaderboard = realSwornCloudLeaderboard,
                allTimePeakSnapshot =
                  localPrefs.getAllTimePeakBountySnapshot(currentUserId)
                    ?: allTimePeakSnapshot,
                pvpPeakSnapshot =
                  localPrefs.getPvpPeakBountySnapshot(currentUserId) ?: pvpPeakSnapshot,
                syndicateHistory =
                  localPrefs.getSyndicateServiceHistory(currentUserId)
                    .ifEmpty { syndicateHistory },
              )
            }

            val hasAnyShipResonance =
              remember(shipResonancesState, engine.liveResonance, frameTick) {
                engine.liveResonance > 0 ||
                  (1..10).any { shipIdx ->
                    maxOf(shipResonancesState[shipIdx] ?: 0, engine.getShipResonance(shipIdx)) > 0
                  }
              }
            val bestShipId =
              remember(
                currentUserId,
                selectedShipId,
                allTimePeakSnapshot,
                pvpPeakSnapshot,
                shipResonancesState,
                hasAnyShipResonance,
                frameTick,
              ) {
                if (!hasAnyShipResonance) 0
                else localPrefs.getBestShipId(currentUserId, 1).coerceIn(1, 10)
              }
            LaunchedEffect(
              bestShipId,
              hasExplicitHangarLock,
              currentUserId,
              engine.isShipLockedForMatch,
              engine.hasJoinedMatch,
            ) {
              if (!hasExplicitHangarLock && !engine.isShipLockedForMatch && !engine.hasJoinedMatch) {
                val targetBest = if (bestShipId in 1..10) bestShipId else 1
                if (selectedShipId != targetBest) {
                  selectedShipId = targetBest
                }
                if (engine.localPlayer.shipId != targetBest) {
                  engine.switchLocalPlayerShip(targetBest, forceFromHangar = true)
                  syncEquippedCosmeticsToEngine(engine)
                }
              }
            }
            val hangarCardShipId =
              if (hasExplicitHangarLock || engine.isShipLockedForMatch) {
                selectedShipId.coerceIn(1, 10)
              } else if (bestShipId in 1..10) {
                bestShipId
              } else {
                selectedShipId.coerceIn(1, 10)
              }
            val hangarCardShipSummary =
              remember(
                hangarCardShipId,
                bestShipId,
                hasExplicitHangarLock,
                engine.isShipLockedForMatch,
                activeCustomSlot,
                activeShipTitle,
                frameTick,
              ) {
                val baseTitle =
                  if (hangarCardShipId == 10) {
                    "RIFT FRAME"
                  } else if (hangarCardShipId == engine.localPlayer.shipId) {
                    activeShipTitle
                  } else {
                    RiftCodex.getAllNineShips()
                      .find { it.id == hangarCardShipId }
                      ?.name
                      ?.replace(Regex("^[0-9]+-"), "")
                      ?.uppercase(Locale.US) ?: activeShipTitle
                  }
                val prefix =
                  when {
                    hasExplicitHangarLock || engine.isShipLockedForMatch -> "CHARGED"
                    bestShipId in 1..10 -> "BEST"
                    else -> "CHARGED"
                  }
                "$prefix|$baseTitle"
              }
            val canAccessSyndicate =
              remember(syndicateTag, callsign, syndicateChannelsRefreshKey) {
                localPrefs.canAccessSyndicateChannels(syndicateTag, callsign, syndicateTag)
              }
            val customSyndicateChannels =
              remember(syndicateTag, syndicateChannelsRefreshKey) {
                localPrefs.getSyndicateCustomChannels(syndicateTag)
              }
            val invitedSyndicateGuests =
              remember(syndicateTag, syndicateChannelsRefreshKey) {
                localPrefs.getSyndicateInvitedGuests(syndicateTag)
              }
            val syndicateWarRecord =
              remember(syndicateTag, syndicateChannelsRefreshKey, frameTick) {
                localPrefs.getSyndicateWarRecord(syndicateTag)
              }
            val syndicateFriends =
              remember(syndicateTag, frameTick, friendsRefreshKey, currentUserId) {
                localPrefs.getFriendsList(currentUserId)
              }
            val humanPilotsOnline =
              remember(frameTick, sectorPilotsState, onlineHumanPilotsList, isDeviceOnline, isGoogleAuthenticated) {
                if (!isDeviceOnline) {
                  0
                } else {
                  val remoteDistinct =
                    onlineHumanPilotsList
                      .map { it.userId.ifBlank { it.id } }
                      .filter { it.isNotBlank() && it != currentUserId }
                      .distinct()
                      .size
                  val combinedOnline = if (isGoogleAuthenticated) 1 + remoteDistinct else remoteDistinct.coerceAtLeast(1)
                  maxOf(engine.getTotalHumanPilotsOnline(), combinedOnline)
                }
              }
            val syndicateOnlineCount =
              remember(syndicateTag, frameTick, friendsRefreshKey, sectorPilotsState, onlineHumanPilotsList) {
                val cleanSyn = RiftGameEngine.cleanTag(syndicateTag)
                if (
                  cleanSyn == "GUEST" ||
                    cleanSyn == "FREE" ||
                    cleanSyn == "RFT" ||
                    cleanSyn == "BOT" ||
                    cleanSyn.isEmpty()
                ) {
                  0
                } else {
                  val remoteSynOnline =
                    onlineHumanPilotsList
                      .mapNotNull { st ->
                        val rUid = st.userId.ifEmpty { st.id }
                        if (
                          rUid.isNotBlank() &&
                            rUid != currentUserId &&
                            RiftGameEngine.cleanTag(st.syndicateTag) == cleanSyn
                        ) {
                          rUid
                        } else {
                          null
                        }
                      }
                      .distinct()
                      .size
                  1 + remoteSynOnline
                }
              }
            val strikeWingOnlineCount =
              remember(frameTick, friendsRefreshKey, sectorPilotsState, onlineHumanPilotsList) {
                val activeWing = engine.activeArmadaName.trim()
                if (activeWing.isBlank()) {
                  0
                } else {
                  val slotCallsigns =
                    engine.activeArmadaSlots
                      .filter { !it.isLeader && it.callsign.isNotBlank() }
                      .map { it.callsign.uppercase(Locale.US) }
                      .toSet()
                  val remoteWingUids =
                    onlineHumanPilotsList
                      .mapNotNull { st ->
                        val rUid = st.userId.ifEmpty { st.id }
                        if (
                          rUid.isNotBlank() &&
                            rUid != currentUserId &&
                            (st.armadaName.trim().equals(activeWing, ignoreCase = true) ||
                              st.callsign.trim().uppercase(Locale.US) in slotCallsigns)
                        ) {
                          rUid
                        } else {
                          null
                        }
                      }
                      .toMutableSet()
                  syndicateFriends.forEach { fr ->
                    if (
                      fr.isOnline &&
                        fr.uid.isNotBlank() &&
                        fr.uid != currentUserId &&
                        (fr.currentArmadaName.trim().equals(activeWing, ignoreCase = true) ||
                          fr.callsign.trim().uppercase(Locale.US) in slotCallsigns)
                    ) {
                      remoteWingUids.add(fr.uid)
                    }
                  }
                  (1 + remoteWingUids.size).coerceAtMost(5)
                }
              }
            val presetArmadasReadyCount =
              remember(frameTick, friendsRefreshKey) {
                val activeArmadaCount = if (engine.activeArmadaName.isNotBlank()) 1 else 0
                val friendArmadas =
                  syndicateFriends
                    .filter { it.isOnline && it.currentArmadaName.isNotBlank() }
                    .map { it.currentArmadaName }
                    .distinct()
                    .size
                activeArmadaCount + friendArmadas
              }

            val activeModuleKey =
              when (activeNexusNode) {
                NexusCoreNode.ORBITAL_HUB,
                NexusCoreNode.SUBSPACE_COMMS,
                NexusCoreNode.CONVERGENCE_GATE -> "NEXUS"
                NexusCoreNode.HANGAR_DECK -> "HANGAR"
                NexusCoreNode.RIFT_CONDUIT -> "PROGRESSION"
                NexusCoreNode.SYNDICATE_CITADEL ->
                  if (syndicateSubDeck == SyndicateCitadelSubDeck.STRIKE_WING) "ARMADA"
                  else "SYNDICATES"
                NexusCoreNode.ARCHIVE_CODEX -> "DOSSIER"
                NexusCoreNode.STAR_FORGE,
                NexusCoreNode.HELM_SYSTEMS ->
                  if (helmInitialSubDeck == 3) "CODEX" else "SETTINGS"
              }

            val saveCustomSlotShared: (CustomShipLoadoutSlot) -> Unit = { updatedSlot ->
              activeCustomSlot = updatedSlot
              localPrefs.saveCustomShipSlot(updatedSlot, currentUserId)
              RiftCodex.updateActiveCustomShipSlot(updatedSlot)
              engine.spentCustomizationPoints = updatedSlot.totalAllocatedPoints()
              engine.syncLocalPlayerCustomShipSpec()
              pushCloudProgressionNow()
            }
            val switchCustomSlotShared: (String) -> Unit = { targetSlotId ->
              val normTarget = CustomShipLoadoutSlot.normalizeSlotId(targetSlotId)
              val resolvedTarget =
                if (RiftProgressionCatalog.isFrameSlotActive(normTarget, engine.liveResonance, isFrameBPurchasedNow())) {
                  normTarget
                } else {
                  "Frame A"
                }
              activeCustomSlotId = resolvedTarget
              localPrefs.setActiveCustomSlotId(resolvedTarget, currentUserId)
              val loaded = localPrefs.getCustomShipSlot(resolvedTarget, currentUserId)
              activeCustomSlot = loaded
              RiftCodex.updateActiveCustomShipSlot(loaded)
              engine.spentCustomizationPoints = loaded.totalAllocatedPoints()
              engine.syncLocalPlayerCustomShipSpec()
              sfx.playPrize()
            }
            val unlockCustomSlotShared: (String) -> Boolean = { targetSlotId ->
              val normSlotId = CustomShipLoadoutSlot.normalizeSlotId(targetSlotId)
              val gate = RiftProgressionCatalog.getFrameSlotGate(normSlotId)
              if (normSlotId == "Frame B") {
                val cost = gate.shardCost
                if (isFrameBPurchasedNow() || RiftBillingManager.canAffordShardSpend(engine.riftShards, cost)) {
                  if (!isFrameBPurchasedNow() && cost > 0L) {
                    engine.riftShards = RiftBillingManager.computeBalanceAfterSpend(engine.riftShards, cost)
                    localPrefs.setRiftShards(engine.riftShards, currentUserId)
                    engine.unlockedExtraSlots++
                  }
                  localPrefs.setCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, true, currentUserId)
                  localPrefs.setCustomSlotUnlocked("Frame B", true, currentUserId)
                  slot9BUnlocked = true
                  switchCustomSlotShared("Frame B")
                  pushCloudProgressionNow()
                  engine.onStatsUpdated()
                  true
                } else {
                  false
                }
              } else if (RiftProgressionCatalog.isFrameSlotActive(normSlotId, engine.liveResonance, isFrameBPurchasedNow())) {
                switchCustomSlotShared(normSlotId)
                pushCloudProgressionNow()
                engine.onStatsUpdated()
                true
              } else {
                false
              }
            }
            val toggleSfxShared: () -> Unit = {
              sfxEnabled = !sfxEnabled; sfx.enabled = sfxEnabled; localPrefs.setSfxEnabled(sfxEnabled)
            }
            val toggleMusicShared: () -> Unit = {
              musicEnabled = !musicEnabled; localPrefs.setMusicEnabled(musicEnabled); sfx.setMusicEnabled(musicEnabled)
            }
            val changeMusicBpmShared: (Int) -> Unit = { newBpm ->
              val clamped = newBpm.coerceIn(60, 180)
              musicBpm = clamped; sfx.setMusicBpmLive(clamped)
              localPrefs.setMusicBpm(clamped)
            }
            val changeMusicVolShared: (Float) -> Unit = { newVol ->
              val clamped = newVol.coerceIn(0f, 1f)
              musicVolume = clamped; sfx.setMusicVolumeLive(clamped); localPrefs.setMusicVolume(clamped)
            }
            val changeSfxVolShared: (Float) -> Unit = { newVol ->
              val clamped = newVol.coerceIn(0f, 1f)
              sfxVolume = clamped; sfx.setSfxVolumeLive(clamped); localPrefs.setSfxVolume(clamped)
            }

            val deployDirectlyWithHangarShip: (RankedGameMode, Int, String?) -> Unit =
              { mode, bracket, sectorOverride ->
                if (mode == RankedGameMode.SYNDICATE_WARS) {
                  val (eligible, reason) = engine.canQueueSyndicateWars()
                  if (!eligible) {
                    sfx.playMutedClick()
                    toastMessage = reason
                    toastVersion++
                    syndicateSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS
                    openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
                  } else {
                    val deployShipId =
                      if (hasExplicitHangarLock || engine.isShipLockedForMatch) {
                        selectedShipId.coerceIn(1, 10)
                      } else {
                        bestShipId.coerceIn(1, 10)
                      }
                    selectedShipId = deployShipId
                    localPrefs.setPreferredShipId(deployShipId, currentUserId)
                    enqueueOrExecuteResonanceMatchmaking(
                      modeTitle = mode.title.uppercase(Locale.US),
                      riftLabel = "${bracket}V${bracket}",
                      targetSectorKey = sectorOverride ?: mode.id,
                      rankedMode = mode,
                      isCustomInstance = false,
                      onExecuteLaunch = {
                        pendingStagedLaunch = null
                        suspendedActiveMatch = null
                        engine.isShipLockedForMatch = false
                        engine.switchLocalPlayerShip(deployShipId, forceFromHangar = true)
                        syncEquippedCosmeticsToEngine(engine)
                        selectedMode = mode.id
                        localPrefs.setPreferredMode(mode.id)
                        viewModel.setActiveSector(sectorOverride?.takeIf { it.isNotBlank() } ?: mode.id)
                        engine.deployToRankedMode(
                          mode,
                          bracket,
                          sectorInstanceOverride = sectorOverride,
                        )
                        syncEquippedCosmeticsToEngine(engine)
                        engine.onStatsUpdated()
                        viewModel.setActiveSector(engine.activeMatchSectorTag())
                        engine.updateRemotePilots(mergedLivePilots, currentUserId)
                        pushLivePilotHeartbeatNow()
                        isNexusShellOpen = false
                        sfx.playPrize()
                        toastMessage = "RIFTED INTO ${mode.title.uppercase(Locale.US)}"
                        toastVersion++
                        frameTick++
                      },
                    )
                  }
                } else {
                  val deployShipId =
                    if (hasExplicitHangarLock || engine.isShipLockedForMatch) {
                      selectedShipId.coerceIn(1, 10)
                    } else {
                      bestShipId.coerceIn(1, 10)
                    }
                  selectedShipId = deployShipId
                  localPrefs.setPreferredShipId(deployShipId, currentUserId)
                  val formatLabel =
                    when (mode) {
                      RankedGameMode.RIFT_SKIRMISH,
                      RankedGameMode.RIFT_CONTROL,
                      RankedGameMode.SYNDICATE_WARS -> "${bracket}V${bracket}"
                      else -> mode.teamFormatBadge
                    }
                  enqueueOrExecuteResonanceMatchmaking(
                    modeTitle = mode.title.uppercase(Locale.US),
                    riftLabel = formatLabel,
                    targetSectorKey = sectorOverride ?: mode.id,
                    rankedMode = mode,
                    isCustomInstance = false,
                    onExecuteLaunch = {
                      pendingStagedLaunch = null
                      suspendedActiveMatch = null
                      engine.isShipLockedForMatch = false
                      engine.switchLocalPlayerShip(deployShipId, forceFromHangar = true)
                      syncEquippedCosmeticsToEngine(engine)
                      selectedMode = mode.id
                      localPrefs.setPreferredMode(mode.id)
                      viewModel.setActiveSector(sectorOverride?.takeIf { it.isNotBlank() } ?: mode.id)
                      engine.deployToRankedMode(
                        mode,
                        bracket,
                        sectorInstanceOverride = sectorOverride,
                      )
                      syncEquippedCosmeticsToEngine(engine)
                      engine.onStatsUpdated()
                      viewModel.setActiveSector(engine.activeMatchSectorTag())
                      engine.updateRemotePilots(mergedLivePilots, currentUserId)
                      pushLivePilotHeartbeatNow()
                      isNexusShellOpen = false
                      sfx.playPrize()
                      toastMessage = "RIFTED INTO ${mode.title.uppercase(Locale.US)}"
                      toastVersion++
                      frameTick++
                    },
                  )
                }
              }

            val applyUnifiedCallsignRename: (String) -> Pair<Boolean, String> = { rawRequested ->
              val trimmedReq = rawRequested.trim()
              if (trimmedReq.equals(callsign, ignoreCase = true) && callsign.isNotBlank()) {
                Pair(true, "Callsign already active: $callsign")
              } else if (isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled()) {
                val effectiveBalance = RiftBillingManager.effectiveShardBalance(engine.riftShards)
                val (success, savedOrError, remainingShards) =
                  localPrefs.changeSwornPilotCallsign(trimmedReq, effectiveBalance, currentUserId)
                if (success) {
                  val finalShards = RiftBillingManager.effectiveShardBalance(remainingShards)
                  engine.riftShards = finalShards
                  localPrefs.setRiftShards(finalShards, currentUserId)
                  callsign = savedOrError
                  engine.localPlayer.callsign = savedOrError
                  engine.syncLocalArmadaSelfSlot()
                  renamedCallsignInCurrentSession = true
                  needsInitialSwornCallsign = false
                  frameTick++
                  engine.onStatsUpdated()
                  pushLivePilotHeartbeatNow()
                  toastMessage = "SWORN PILOT CALLSIGN UPDATED TO $savedOrError"
                  toastVersion++
                  Pair(true, "Callsign updated to $savedOrError")
                } else {
                  Pair(false, savedOrError)
                }
              } else {
                val cleanGuest = localPrefs.setCallsign(trimmedReq)
                callsign = cleanGuest
                engine.localPlayer.callsign = cleanGuest
                engine.syncLocalArmadaSelfSlot()
                frameTick++
                engine.onStatsUpdated()
                Pair(true, "Drifter callsign updated to $cleanGuest")
              }
            }

            val renderModuleForNode: @Composable (NexusCoreNode) -> Unit = { targetNode ->
              when (targetNode) {
                NexusCoreNode.ORBITAL_HUB,
                NexusCoreNode.CONVERGENCE_GATE,
                NexusCoreNode.HANGAR_DECK,
                NexusCoreNode.RIFT_CONDUIT,
                NexusCoreNode.SYNDICATE_CITADEL,
                NexusCoreNode.ARCHIVE_CODEX,
                NexusCoreNode.HELM_SYSTEMS -> {
                  LaunchedEffect(targetNode) {
                    openNexusNode(targetNode)
                  }
                }

                NexusCoreNode.STAR_FORGE -> {
                  LaunchedEffect(targetNode) {
                    openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
                  }
                }

                NexusCoreNode.SUBSPACE_COMMS -> Unit
              }
            }
            val embeddedModuleContent: (@Composable () -> Unit)? = null

            NexusAiConsoleModal(
              messages = nexusMessages,
              streamState = nexusStreamState,
              lastFailedQuestion = nexusViewModel.lastFailedQuestion,
              activeShipSummary = hangarCardShipSummary,
              pilotLevel = engine.pilotLevel,
              pointBudget = engine.getCustomizationPointsTotal(),
              highestBountySummary = highestBountySummary,
              onSendQuestion = { query ->
                nexusViewModel.askNexus(
                  rawQuestion = query,
                  liveTelemetrySnapshot = buildLiveSnapshot(),
                )
              },
              onRetryLastQuestion = {
                nexusViewModel.retryLastQuestion(
                  liveTelemetrySnapshot = buildLiveSnapshot(),
                )
              },
              onClearHistory = {
                nexusViewModel.clearConversation()
              },
              onCloseModal = {
                engine.isInLobbyStaging = !engine.hasJoinedMatch
                isNexusShellOpen = false
              },
              callsign = callsign,
              syndicateTag = syndicateTag,
              syndicateName = syndicateName,
              isGoogleAuthenticated = isGoogleAuthenticated,
              activeShipId = hangarCardShipId,
              bestShipId = bestShipId,
              riftShards = RiftBillingManager.effectiveShardBalance(engine.riftShards),
              unreadCommsCount = unreadCommsCount,
              currentUserId = currentUserId,
              bootToNexusHub = bootToNexusHub,
              onToggleBootToNexusHub = { _ ->
                bootToNexusHub = true
                localPrefs.setBootToNexusHub(true)
              },
              totalOnlinePilots = humanPilotsOnline,
              isNetworkOnline = isDeviceOnline,
              cloudSyncHealth = cloudSyncHealth,
              syndicateOnlineCount = syndicateOnlineCount,
              strikeWingOnlineCount = strikeWingOnlineCount,
              isInMatch =
                suspendedActiveMatch != null ||
                  (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift),
              onEnterPracticeRift = {
                if (
                  engine.hasJoinedMatch &&
                    !engine.isEphemeralPracticeRift &&
                    suspendedActiveMatch == null
                ) {
                  suspendedActiveMatch =
                    captureActiveMatchSnapshot(engine, hangarCardShipId, selectedMode)
                }
                pendingStagedLaunch = null
                showExitTutorialConfirmModal = false
                engine.isShipLockedForMatch = false
                engine.switchLocalPlayerShip(hangarCardShipId, forceFromHangar = true)
                syncEquippedCosmeticsToEngine(engine)
                engine.enterEphemeralPracticeRift(startTutorial = true)
                isNexusShellOpen = false
                toastMessage = "TUTORIAL INITIALIZED // SOLO FLIGHT BRIEFING"
                toastVersion++
                frameTick++
              },
              onEnterFreePracticeRift = {
                if (
                  engine.hasJoinedMatch &&
                    !engine.isEphemeralPracticeRift &&
                    suspendedActiveMatch == null
                ) {
                  suspendedActiveMatch =
                    captureActiveMatchSnapshot(engine, hangarCardShipId, selectedMode)
                }
                pendingStagedLaunch = null
                showExitTutorialConfirmModal = false
                engine.isShipLockedForMatch = false
                engine.switchLocalPlayerShip(hangarCardShipId, forceFromHangar = true)
                syncEquippedCosmeticsToEngine(engine)
                engine.enterEphemeralPracticeRift(startTutorial = false)
                isNexusShellOpen = false
                toastMessage = "PRACTICE RIFT // TEST RANGE READY (USE PAUSE BOTS TO FREEZE TARGETS)"
                toastVersion++
                frameTick++
              },
              onOpenHowToPlayTutorial = {
                if (
                  engine.hasJoinedMatch &&
                    !engine.isEphemeralPracticeRift &&
                    suspendedActiveMatch == null
                ) {
                  suspendedActiveMatch =
                    captureActiveMatchSnapshot(engine, hangarCardShipId, selectedMode)
                }
                pendingStagedLaunch = null
                showExitTutorialConfirmModal = false
                engine.isShipLockedForMatch = false
                engine.switchLocalPlayerShip(hangarCardShipId, forceFromHangar = true)
                syncEquippedCosmeticsToEngine(engine)
                engine.enterEphemeralPracticeRift(startTutorial = true)
                isNexusShellOpen = false
                toastMessage = "TUTORIAL INITIALIZED // SOLO FLIGHT BRIEFING"
                toastVersion++
                frameTick++
              },
              presetArmadasReadyCount = presetArmadasReadyCount,
              activeArmadaName = engine.activeArmadaName,
              armadaSlots = engine.activeArmadaSlots.toList(),
              onlineHumanPilots = onlineHumanPilotsList,
              onResolvePilotBestShipId = { uid, fallbackShip ->
                if (uid == currentUserId || uid == "local_self") {
                  localPrefs.getBestShipId(currentUserId, fallbackShip)
                } else {
                  localPrefs.getBestShipId(uid, fallbackShip)
                }
              },
              activeRankedMode = engine.activeRankedMode,
              activeTeamSizeBracket = engine.activeTeamSizeBracket,
              humanPilotCountByMode = { mode -> engine.getHumanPilotCountForMode(mode) },
              canQueueSyndicateWars = engine.canQueueSyndicateWars(),
              syndicateWarRecord = syndicateWarRecord,
              onDeployToRankedMode = { mode, bracket ->
                deployDirectlyWithHangarShip(mode, bracket, null)
              },
              onLeaveMatch = {
                drainArenaRsiPerfSnapshotNow()
                pendingStagedLaunch = null
                suspendedActiveMatch = null
                engine.leaveActiveMatchToNexusOrbit()
                viewModel.setActiveSector(engine.activeMatchSectorTag())
                pushLivePilotHeartbeatNow()
                toastMessage = "EXIT RIFT // ORBITING RIFT STATION"
                toastVersion++
                frameTick++
              },
              onOpenArmadaModal = {
                syndicateSubDeck = SyndicateCitadelSubDeck.STRIKE_WING
                openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
              },
              onQuickFormSyndicateArmada = {
                val synMates =
                  syndicateFriends
                    .filter {
                      it.isOnline &&
                        RiftGameEngine.cleanTag(it.syndicateTag) ==
                          RiftGameEngine.cleanTag(syndicateTag)
                    }
                    .take(4)
                val prefix =
                  RiftGameEngine.cleanTag(syndicateTag).let {
                    if (it == "GUEST" || it == "RFT" || it.isEmpty()) callsign.take(6) else it
                  }
                val fleetTag = "${prefix}_SQD".take(14)
                engine.formOrJoinArmada(
                  fleetTag,
                  if (synMates.isNotEmpty()) synMates else syndicateFriends.take(2),
                )
                friendsRefreshKey++
                toastMessage =
                  "SQUADRON [$fleetTag] STAGED (${engine.getCurrentArmadaSize()}/5 PILOTS)"
                toastVersion++
              },
              onOpenSyndicatesModal = {
                syndicateStatusBanner = null
                syndicateSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS
                openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
              },
              onOpenSyndicateDirectory = {
                syndicateStatusBanner = null
                syndicateSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS
                openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
              },
              onOpenHangar = { openNexusNode(NexusCoreNode.HANGAR_DECK) },
              onOpenProgression = {
                openNexusNode(NexusCoreNode.RIFT_CONDUIT)
              },
              onOpenDossier = {
                archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
                openNexusNode(NexusCoreNode.ARCHIVE_CODEX)
              },
              onOpenCodex = {
                openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
              },
              onOpenSettings = { openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0) },
              onOpenForge = {
                RiftCalibrationState.isUiUnlockedForDragging = false
                RiftCalibrationState.isCalibrationModalOpen = false
                openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
              },
              onOpenCalibration = {
                RiftCalibrationState.isUiUnlockedForDragging = false
                RiftCalibrationState.isCalibrationModalOpen = false
                openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
              },
              onOpenHangarForShip = { targetShipId ->
                val clamped = targetShipId.coerceIn(1, 10)
                val changedSelection = selectedShipId != clamped || !hasExplicitHangarLock
                selectedShipId = clamped
                hasExplicitHangarLock = true
                localPrefs.setPreferredShipId(clamped, currentUserId)
                if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
                  engine.switchLocalPlayerShip(clamped, forceFromHangar = true)
                } else {
                  val chosenSpec = RiftCodex.getShipById(clamped)
                  engine.localPlayer.shipId = clamped
                  engine.localPlayer.spec = chosenSpec
                  engine.localPlayer.liveResonanceRating = engine.getShipResonance(clamped)
                  engine.syncLocalArmadaSelfSlot()
                }
                syncEquippedCosmeticsToEngine(engine)
                engine.onStatsUpdated()
                if (changedSelection) {
                  val shipTitle =
                    RiftCodex.getAllTenShips()
                      .find { it.id == clamped }
                      ?.name
                      ?.replace(Regex("^[0-9]+-"), "")
                      ?.uppercase(Locale.US) ?: "RIFT FRAME"
                  toastMessage = "CHARGED $shipTitle ACROSS ACTIVE RIFTS"
                  toastVersion++
                }
              },
              canAccessSyndicateServer = canAccessSyndicate,
              syndicateCustomChannels = customSyndicateChannels,
              syndicateInvitedGuests = invitedSyndicateGuests,
              onAddSyndicateChannel = { rawChannel ->
                val currentChannels = localPrefs.getSyndicateCustomChannels(syndicateTag)
                if (currentChannels.size >= 5) {
                  toastMessage = "MAXIMUM 5 CHANNELS REACHED FOR [$syndicateTag]"
                  toastVersion++
                } else {
                  localPrefs.setSyndicateCustomChannels(
                    syndicateTag,
                    currentChannels + rawChannel,
                  )
                  syndicateChannelsRefreshKey++
                  toastMessage = "CREATED SYNDICATE CHANNEL IN [$syndicateTag]"
                  toastVersion++
                }
              },
              onDeleteSyndicateChannel = { rawChannel ->
                val currentChannels = localPrefs.getSyndicateCustomChannels(syndicateTag)
                val filtered =
                  currentChannels.filterNot { it.equals(rawChannel, ignoreCase = true) }
                localPrefs.setSyndicateCustomChannels(syndicateTag, filtered)
                syndicateChannelsRefreshKey++
                toastMessage = "REMOVED CHANNEL $rawChannel"
                toastVersion++
              },
              onInviteSyndicateGuest = { guestCallsign ->
                val cleanGuest =
                  guestCallsign
                    .trim()
                    .uppercase(Locale.US)
                    .replace(Regex("[^A-Z0-9_\\-]"), "")
                    .take(14)
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                if (cleanGuest.length >= 2 && cleanSyn.isNotEmpty() && cleanSyn !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
                  localPrefs.inviteGuestToSyndicateChannels(cleanSyn, cleanGuest)
                  syndicateChannelsRefreshKey++
                  val inviteMsg =
                    viewModel.postStructuredChannelMessage(
                      senderCallsign = callsign,
                      senderSyndicateTag = cleanSyn,
                      channelKey = "#syndicate-invites",
                      messageText = "SYNDICATE INVITE: [$cleanSyn] $syndicateName invited $cleanGuest",
                      armadaName = cleanSyn,
                      armadaObjective = "SYNINVITE|$cleanSyn|$cleanGuest|${syndicateName.take(28)}",
                    )
                  if (chatMessages.none { it.id == inviteMsg.id }) {
                    chatMessages.add(inviteMsg)
                  }
                  toastMessage = "SENT [$cleanSyn] SYNDICATE INVITE TO $cleanGuest"
                  toastVersion++
                }
              },
              onRevokeSyndicateGuest = { guestCallsign ->
                localPrefs.revokeGuestFromSyndicateChannels(syndicateTag, guestCallsign)
                syndicateChannelsRefreshKey++
                toastMessage = "REVOKED GUEST PASS FOR $guestCallsign"
                toastVersion++
              },
              blockedPilotUids = blockedPilotUids,
              onToggleBlockPilot = { targetUid, targetCallsign ->
                val cleanUid = targetUid.trim()
                if (cleanUid.isNotEmpty() && cleanUid != currentUserId) {
                  val currentlyBlocked = cleanUid in localPrefs.getBlockedPilotUids()
                  if (currentlyBlocked) {
                    localPrefs.unblockPilot(cleanUid)
                    toastMessage = "UNBLOCKED PILOT ${targetCallsign.uppercase(Locale.US)}"
                  } else {
                    localPrefs.blockPilot(cleanUid)
                    engine.removeMemberFromArmada(cleanUid.ifBlank { targetCallsign })
                    toastMessage = "BLOCKED PILOT ${targetCallsign.uppercase(Locale.US)}"
                  }
                  friendsRefreshKey++
                  toastVersion++
                }
              },
              onReportPilot = { reportedUid, reportedCallsign ->
                val cleanReportedCallsign = reportedCallsign.trim().uppercase(Locale.US).ifEmpty { "PILOT" }
                localPrefs.reportPilot(reportedUid, cleanReportedCallsign, "Pilot Dossier Report")
                viewModel.submitCloudBugReport(
                  reporterCallsign = callsign,
                  syndicateTag = localPrefs.sanitizeSyndicateTag(syndicateTag),
                  category = "PILOT_REPORT",
                  description = "Reported pilot $cleanReportedCallsign ($reportedUid)",
                  buildVersion = CURRENT_RIFT_BUILD_VERSION,
                  activeMode = engine.activeMatchSectorTag(),
                  activeShipId = selectedShipId,
                  screenDpSummary = "${configuration.screenWidthDp}x${configuration.screenHeightDp}dp",
                )
                toastMessage = "REPORTED PILOT $cleanReportedCallsign FOR SAFETY REVIEW"
                toastVersion++
              },
              onEnterHudDragArenaMode = {
                hudDragOpenedFromHelm = true
                isNexusShellOpen = false
                RiftCalibrationState.isCalibrationModalOpen = true
                RiftCalibrationState.isUiUnlockedForDragging = true
              },
              onSyncSyndicateMetaNow = {
                syndicateChannelsRefreshKey++
              },
              lobbyMessages = chatMessages,
              onSendChannelMessage = { channelKey, messageText ->
                val safeText = UgcModeration.sanitizeUgcText(messageText)
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                val posted =
                  viewModel.postStructuredChannelMessage(
                    senderCallsign = callsign,
                    senderSyndicateTag = cleanSyn,
                    channelKey = channelKey,
                    messageText = safeText,
                  )
                if (chatMessages.none { it.id == posted.id }) {
                  chatMessages.add(posted)
                }
              },
              onSubmitBugReport = { category, description ->
                val safeDesc = UgcModeration.sanitizeUgcText(description)
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                localPrefs.reportPilot(
                  uid = "BUG_${category.take(10)}",
                  callsign = category,
                  reason = safeDesc,
                )
                viewModel.submitCloudBugReport(
                  reporterCallsign = callsign,
                  syndicateTag = cleanSyn,
                  category = category,
                  description = safeDesc,
                  buildVersion = CURRENT_RIFT_BUILD_VERSION,
                  activeMode = engine.activeMatchSectorTag(),
                  activeShipId = selectedShipId,
                  screenDpSummary = "${configuration.screenWidthDp}x${configuration.screenHeightDp}dp",
                )
                val bugEcho =
                  SyndicateChatMessage(
                    id = "bug_${System.currentTimeMillis()}",
                    senderUid = currentUserId,
                    senderCallsign = callsign,
                    senderSyndicateTag = cleanSyn,
                    timestampLabel = "#BUG-REPORTS",
                    messageText = "[$category] $safeDesc",
                    armadaObjective = "BUG|$category|v1.0.$CURRENT_RIFT_BUILD_VERSION",
                  )
                chatMessages.add(bugEcho)
                toastMessage = "ANOMALY LOGGED TO CLOUD TELEMETRY [$category]"
                toastVersion++
              },
              onShareActiveRiftFrameBuild = {
                val frameTitle = activeCustomSlot.customName.take(16)
                val compactRecipe =
                  "BUILD|$frameTitle|" +
                    "${activeCustomSlot.speedPts},${activeCustomSlot.thrustPts},${activeCustomSlot.turnPts},${activeCustomSlot.maxFluxPts},${activeCustomSlot.rechargePts}|" +
                    "${activeCustomSlot.primaryArchetype}|${activeCustomSlot.secondaryType}"
                val summary =
                  "[$frameTitle] ${activeCustomSlot.totalAllocatedPoints()}-PT RIFT FRAME // " +
                    "${activeCustomSlot.primaryArchetype} + ${activeCustomSlot.secondaryType} " +
                    "(SPD ${activeCustomSlot.speedPts} / THR ${activeCustomSlot.thrustPts} / TRN ${activeCustomSlot.turnPts} / FLX ${activeCustomSlot.maxFluxPts} / RCH ${activeCustomSlot.rechargePts})"
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                val buildCard =
                  viewModel.postStructuredChannelMessage(
                    senderCallsign = callsign,
                    senderSyndicateTag = cleanSyn,
                    channelKey = "#shipwright-meta",
                    messageText = summary,
                    armadaName = frameTitle.take(12),
                    armadaObjective = compactRecipe.take(120),
                  )
                if (chatMessages.none { it.id == buildCard.id }) {
                  chatMessages.add(buildCard)
                }
                toastMessage = "SHARED RIFT FRAME [$frameTitle] TO #SHIPWRIGHT-META"
                toastVersion++
              },
              onLoadSharedRiftFrameBuild = { recipePayload ->
                val loadedSlot =
                  if (recipePayload.trim().startsWith("{")) {
                    CustomShipLoadoutSlot.fromJsonString(recipePayload, activeCustomSlotId)
                      .copy(slotId = activeCustomSlotId)
                  } else {
                    val stripped = recipePayload.removePrefix("BUILD|").trim()
                    val parts = stripped.split("|")
                    val namePart = parts.getOrNull(0)?.trim()?.take(18)?.ifEmpty { "Shared Frame" } ?: "Shared Frame"
                    val statNums =
                      parts.getOrNull(1)
                        ?.split(",")
                        ?.map { it.trim().toIntOrNull()?.coerceIn(0, 40) ?: 0 }
                        ?: emptyList()
                    val prim = parts.getOrNull(2)?.trim().orEmpty().ifEmpty { activeCustomSlot.primaryArchetype }
                    val sec = parts.getOrNull(3)?.trim().orEmpty().ifEmpty { activeCustomSlot.secondaryType }
                    val maxBudget = engine.getCustomizationPointsTotal()
                    val gearPts =
                      CustomShipLoadoutSlot.getPrimaryPointCost(prim) +
                        CustomShipLoadoutSlot.getSecondaryPointCost(sec)
                    var rem = (maxBudget - gearPts).coerceAtLeast(0)
                    fun takePt(v: Int): Int {
                      val c = v.coerceIn(0, rem)
                      rem -= c
                      return c
                    }
                    val sSpd = takePt(statNums.getOrElse(0) { 0 })
                    val sThr = takePt(statNums.getOrElse(1) { 0 })
                    val sTrn = takePt(statNums.getOrElse(2) { 0 })
                    val sFlx = takePt(statNums.getOrElse(3) { 0 })
                    val sRch = takePt(statNums.getOrElse(4) { 0 })
                    activeCustomSlot.copy(
                      slotId = activeCustomSlotId,
                      customName = namePart,
                      speedPts = sSpd,
                      thrustPts = sThr,
                      turnPts = sTrn,
                      maxFluxPts = sFlx,
                      rechargePts = sRch,
                      primaryArchetype = prim,
                      secondaryType = sec,
                    )
                  }
                val clampedSlot =
                  loadedSlot
                    .copy(slotId = activeCustomSlotId)
                    .clampToPointBudget(100)
                saveCustomSlotShared(clampedSlot)
                selectedShipId = 10
                hasExplicitHangarLock = true
                localPrefs.setPreferredShipId(10, currentUserId)
                val chargedKey = "charged_ship_${currentUserId.trim().ifBlank { "local" }}"
                context
                  .getSharedPreferences("rift_hub_charged_ship_prefs", Context.MODE_PRIVATE)
                  .edit()
                  .putInt(chargedKey, 10)
                  .apply()
                if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
                  engine.switchLocalPlayerShip(10, forceFromHangar = true)
                } else {
                  val chosenSpec = RiftCodex.getShipById(10)
                  engine.localPlayer.shipId = 10
                  engine.localPlayer.spec = chosenSpec
                  engine.localPlayer.liveResonanceRating = engine.getShipResonance(10)
                  engine.syncLocalArmadaSelfSlot()
                }
                syncEquippedCosmeticsToEngine(engine)
                engine.onStatsUpdated()
                sfx.playPrize()
                hubRequestedSideBay = "RIFT_FRAME_BAY"
                openNexusNode(NexusCoreNode.ORBITAL_HUB, sideBayOverride = "RIFT_FRAME_BAY")
                toastMessage = "LOADED [${clampedSlot.customName}] INTO $activeCustomSlotId"
                toastVersion++
              },
              onPostStrikeWingInvite = {
                val wingTag =
                  engine.activeArmadaName
                    .ifBlank { "${callsign.take(8)}_SQD" }
                    .uppercase(Locale.US)
                    .take(14)
                if (engine.activeArmadaName.isBlank()) {
                  engine.formOrJoinArmada(wingTag, emptyList())
                }
                val slotsNow = engine.getCurrentArmadaSize()
                val text =
                  "SQUADRON [$wingTag] RECRUITING PILOTS // ${engine.activeRankedMode.title.uppercase(Locale.US)}"
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                val inviteMsg =
                  viewModel.postStructuredChannelMessage(
                    senderCallsign = callsign,
                    senderSyndicateTag = cleanSyn,
                    channelKey = "#squadron-lfg",
                    messageText = text,
                    isArmadaRecruitBanner = true,
                    armadaName = wingTag.take(12),
                    armadaCurrentSize = slotsNow.coerceIn(1, 5),
                    armadaMaxSize = 5,
                    armadaObjective = engine.activeRankedMode.title,
                  )
                if (chatMessages.none { it.id == inviteMsg.id }) {
                  chatMessages.add(inviteMsg)
                }
                toastMessage = "POSTED SQUADRON [$wingTag] INVITE TO #SQUADRON-LFG"
                toastVersion++
              },
              onPostPrivateRoomInvite = { roomCode, modeTitle ->
                val cleanCode = roomCode.trim().uppercase(Locale.US).take(6)
                val text = "PRIVATE RIFT [$cleanCode] OPEN // $modeTitle"
                val obj = "ROOM|$cleanCode|$modeTitle".take(120)
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                val roomMsg =
                  viewModel.postStructuredChannelMessage(
                    senderCallsign = callsign,
                    senderSyndicateTag = cleanSyn,
                    channelKey = "#squadron-lfg",
                    messageText = text,
                    armadaName = cleanCode,
                    armadaObjective = obj,
                  )
                if (chatMessages.none { it.id == roomMsg.id }) {
                  chatMessages.add(roomMsg)
                }
                toastMessage = "SHARED PRIVATE RIFT [$cleanCode] TO #SQUADRON-LFG"
                toastVersion++
              },
              onJoinSharedStrikeWing = { msg ->
                val targetWing =
                  msg.armadaName
                    .ifBlank { "${msg.senderCallsign.take(8)}_SQD" }
                    .uppercase(Locale.US)
                    .take(14)
                val leaderFriend =
                  if (msg.senderUid.isNotBlank() && msg.senderUid != currentUserId) {
                    FriendPilotEntry(
                      uid = msg.senderUid,
                      callsign = msg.senderCallsign,
                      syndicateTag = msg.senderSyndicateTag.ifBlank { "FREE" },
                      shipId = 1,
                      statusText = "ONLINE // SQUADRON",
                      isOnline = true,
                      currentArmadaName = targetWing,
                      currentArmadaCount = msg.armadaCurrentSize.coerceIn(1, 5),
                      bounty = 100,
                    ).also { localPrefs.saveVerifiedFriendPilot(it, currentUserId) }
                  } else {
                    null
                  }
                engine.formOrJoinArmada(
                  targetWing,
                  if (leaderFriend != null) listOf(leaderFriend) else emptyList(),
                )
                friendsRefreshKey++
                toastMessage = "JOINED SQUADRON [$targetWing]"
                toastVersion++
              },
              onAddOnlinePilotFriend = { targetCallsign ->
                viewModel.lookupAndAddRealFriendByCallsign(
                  rawCallsign = targetCallsign,
                  localPrefs = localPrefs,
                ) { _, statusMsg ->
                  toastMessage = statusMsg
                  toastVersion++
                  friendsRefreshKey++
                }
              },
              onInviteOnlinePilotToWing = { livePilot ->
                val pUid = livePilot.userId.ifEmpty { livePilot.id }
                if (pUid.isNotBlank() && pUid != currentUserId) {
                  val wingTag =
                    engine.activeArmadaName
                      .ifBlank { "${callsign.take(8)}_SQD" }
                      .uppercase(Locale.US)
                      .take(14)
                  val verified =
                    FriendPilotEntry(
                      uid = pUid,
                      callsign = livePilot.callsign,
                      syndicateTag = livePilot.syndicateTag.ifBlank { "FREE" },
                      shipId = livePilot.shipId.toInt().coerceIn(1, 10),
                      statusText = "ONLINE // ${livePilot.sectorId.ifBlank { "SECTOR" }}",
                      isOnline = true,
                      currentArmadaName = wingTag,
                      currentArmadaCount = engine.getCurrentArmadaSize().coerceIn(1, 5),
                      bounty = livePilot.bounty.toInt().coerceAtLeast(100),
                    )
                  localPrefs.saveVerifiedFriendPilot(verified, currentUserId)
                  if (engine.activeArmadaName.isBlank()) {
                    engine.formOrJoinArmada(wingTag, listOf(verified))
                  } else {
                    engine.addMemberToArmada(verified)
                  }
                  friendsRefreshKey++
                  toastMessage = "ADDED ${livePilot.callsign} TO SQUADRON [$wingTag]"
                  toastVersion++
                }
              },
              engine = engine,
              initialLayoutMode = nexusInitialLayoutMode,
              activeModuleKey = activeModuleKey,
              activeNode = activeNexusNode,
              onSelectNode = { nextNode -> openNexusNode(nextNode) },
              syndicateSubDeck = syndicateSubDeck,
              onSelectSyndicateSubDeck = { syndicateSubDeck = it },
              archiveSubDeck = archiveSubDeck,
              onSelectArchiveSubDeck = { sub ->
                if (sub == ArchiveCodexSubDeck.TACTICAL_CODEX) {
                  archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
                  openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
                } else {
                  archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
                }
              },
              onSelectNexusLobby = { openNexusNode(NexusCoreNode.ORBITAL_HUB) },
              isCalibrationLivePeeking = false,
              hideTopHeaderForFullScreenStage = false,
              liveResonance = engine.liveResonance,
              overwatchInstances = overwatchInstances,
              selectedOverwatchKey = effectiveOverwatchInstance.key,
              favoriteOverwatchKey = favoriteOverwatchKey,
              onSelectOverwatchKey = { nextKey ->
                if (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift) {
                  sfx.playMutedClick()
                  toastMessage = "LEAVE ACTIVE MATCH FIRST TO SWITCH OVERWATCH RIFT"
                  toastVersion++
                } else {
                  userSelectedOverwatchKey = nextKey
                  overwatchZoomUi = 1.0f
                  arenaViewRef?.resetOverwatchCamera()
                  sfx.playMutedClick()
                  frameTick++
                }
              },
              onToggleFavoriteOverwatchKey = { targetKey ->
                val updatedFav = if (favoriteOverwatchKey == targetKey) "" else targetKey
                favoriteOverwatchKey = updatedFav
                localPrefs.setFavoriteOverwatchRiftKey(updatedFav)
                if (updatedFav.isNotBlank()) {
                  userSelectedOverwatchKey = updatedFav
                  toastMessage = "PINNED FAVORITE OVERWATCH // ${effectiveOverwatchInstance.riftLabel}"
                } else {
                  toastMessage = "CLEARED FAVORITE OVERWATCH PIN // AUTO HIGHEST RESONANCE"
                }
                sfx.playMutedClick()
                toastVersion++
              },
              onUpdateOverwatchViewport = { cx, cy, r ->
                arenaViewRef?.let { view ->
                  view.overwatchCenterX = cx
                  view.overwatchCenterY = cy
                  view.overwatchRadiusPx = r
                }
              },
              overwatchZoom = overwatchZoomUi,
              onOverwatchTransformGesture = { cx, cy, panDx, panDy, zoomChange ->
                val updatedZoom =
                  arenaViewRef?.applyOverwatchTransformGesture(cx, cy, panDx, panDy, zoomChange) ?: 1.0f
                overwatchZoomUi = updatedZoom
              },
              onResetOverwatchCamera = {
                arenaViewRef?.resetOverwatchCamera()
                overwatchZoomUi = 1.0f
                sfx.playMutedClick()
              },
              onQuickZoneIntoOverwatch = { inst ->
                if (
                  engine.hasJoinedMatch &&
                    !engine.isEphemeralPracticeRift &&
                    inst.key.equals(engine.activeMatchSectorTag(), ignoreCase = true)
                ) {
                  isNexusShellOpen = false
                  sfx.playPrize()
                  toastMessage = "RETURNED TO ACTIVE MATCH // ${inst.modeTitle}"
                  toastVersion++
                  frameTick++
                  return@NexusAiConsoleModal
                }
                val customCfg = inst.customConfig
                val targetMode = customCfg?.baseMode ?: inst.rankedMode
                val targetBracket =
                  customCfg?.teamSizeBracket
                    ?: when (inst.rankedMode) {
                      RankedGameMode.RIFT_SKIRMISH,
                      RankedGameMode.RIFT_CONTROL,
                      RankedGameMode.SYNDICATE_WARS,
                      RankedGameMode.FRACTURE -> 3
                      RankedGameMode.FLUX_CORE,
                      RankedGameMode.STASIS_BREACH -> 5
                      RankedGameMode.SECTOR_CONVERGENCE -> 20
                    }

                if (customCfg == null && inst.rankedMode == RankedGameMode.SYNDICATE_WARS) {
                  val (eligible, reason) = engine.canQueueSyndicateWars()
                  if (!eligible) {
                    sfx.playMutedClick()
                    toastMessage = reason
                    toastVersion++
                    syndicateSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS
                    openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
                  } else {
                    deployDirectlyWithHangarShip(inst.rankedMode, targetBracket, null)
                  }
                } else {
                  val deployShipId = hangarCardShipId
                  selectedShipId = deployShipId
                  localPrefs.setPreferredShipId(deployShipId, currentUserId)
                  val executeDirectRiftIn: () -> Unit = {
                    pendingStagedLaunch = null
                    suspendedActiveMatch = null
                    engine.isShipLockedForMatch = false
                    engine.switchLocalPlayerShip(
                      deployShipId,
                      forceFromHangar = true,
                    )
                    syncEquippedCosmeticsToEngine(engine)
                    if (customCfg != null) {
                      viewModel.setActiveSector("CUSTOM_${customCfg.instanceId}")
                      if (engine.activeCustomGames.any { it.instanceId == customCfg.instanceId }) {
                        engine.joinCustomGame(customCfg.instanceId)
                      } else {
                        engine.createAndJoinCustomGame(customCfg)
                      }
                      selectedMode = customCfg.baseMode.id
                      localPrefs.setPreferredMode(customCfg.baseMode.id)
                    } else {
                      selectedMode = inst.rankedMode.id
                      localPrefs.setPreferredMode(inst.rankedMode.id)
                      viewModel.setActiveSector(inst.rankedMode.id)
                      engine.deployToRankedMode(
                        inst.rankedMode,
                        targetBracket,
                        sectorInstanceOverride = null,
                      )
                    }
                    syncEquippedCosmeticsToEngine(engine)
                    engine.onStatsUpdated()
                    viewModel.setActiveSector(engine.activeMatchSectorTag())
                    engine.updateRemotePilots(mergedLivePilots, currentUserId)
                    pushLivePilotHeartbeatNow()
                    isNexusShellOpen = false
                    sfx.playPrize()
                    toastMessage = "RIFTED INTO ${inst.modeTitle}"
                    toastVersion++
                    frameTick++
                  }
                  enqueueOrExecuteResonanceMatchmaking(
                    modeTitle = inst.modeTitle,
                    riftLabel = inst.riftLabel,
                    targetSectorKey = inst.key,
                    rankedMode = targetMode,
                    isCustomInstance = customCfg != null,
                    onExecuteLaunch = executeDirectRiftIn,
                  )
                }
              },
              onStageRankedModeViaHangar = { mode, bracket ->
                deployDirectlyWithHangarShip(mode, bracket, null)
              },
              onStageCustomGameViaHangar = { customCfg ->
                val deployShipId = hangarCardShipId
                selectedShipId = deployShipId
                localPrefs.setPreferredShipId(deployShipId, currentUserId)
                pendingStagedLaunch = null
                suspendedActiveMatch = null
                engine.isShipLockedForMatch = false
                engine.switchLocalPlayerShip(deployShipId, forceFromHangar = true)
                syncEquippedCosmeticsToEngine(engine)
                selectedMode = customCfg.baseMode.id
                localPrefs.setPreferredMode(customCfg.baseMode.id)
                val stampedCfg =
                  if (customCfg.hostUid.isBlank() && currentUserId.isNotBlank()) {
                    customCfg.copy(hostUid = currentUserId)
                  } else {
                    customCfg
                  }
                viewModel.setActiveSector("CUSTOM_${stampedCfg.instanceId}")
                engine.createAndJoinCustomGame(stampedCfg)
                RiftCalibrationState.botsEnabled = stampedCfg.botsEnabled
                RiftCalibrationState.applyCalibrationChangesLive(engine, context)
                if (isGoogleAuthenticated && isDeviceOnline && currentUserId.isNotBlank()) {
                  viewModel.publishCustomGameRoom(
                    stampedCfg.toCloudCustomGameRoom(currentUserId)
                  )
                }
                syncEquippedCosmeticsToEngine(engine)
                engine.onStatsUpdated()
                viewModel.setActiveSector(engine.activeMatchSectorTag())
                engine.updateRemotePilots(mergedLivePilots, currentUserId)
                pushLivePilotHeartbeatNow()
                isNexusShellOpen = false
                sfx.playPrize()
                toastMessage = "RIFTED INTO CUSTOM RIFT [${customCfg.title.uppercase(Locale.US)}]"
                toastVersion++
                frameTick++
              },
              onStageExistingCustomInstanceViaHangar = { instanceId ->
                val deployShipId = hangarCardShipId
                selectedShipId = deployShipId
                localPrefs.setPreferredShipId(deployShipId, currentUserId)
                pendingStagedLaunch = null
                suspendedActiveMatch = null
                engine.isShipLockedForMatch = false
                engine.switchLocalPlayerShip(deployShipId, forceFromHangar = true)
                syncEquippedCosmeticsToEngine(engine)
                val targetCustomInstId =
                  engine.activeCustomGames.firstOrNull {
                    it.instanceId.equals(instanceId, ignoreCase = true) ||
                      (it.roomCode.isNotBlank() &&
                        (it.roomCode.equals(instanceId, ignoreCase = true) ||
                          instanceId.endsWith("_${it.roomCode}", ignoreCase = true)))
                  }?.instanceId ?: instanceId
                viewModel.setActiveSector("CUSTOM_$targetCustomInstId")
                engine.joinCustomGame(instanceId)
                engine.currentCustomGame?.let { joinedCfg ->
                  RiftCalibrationState.botsEnabled = joinedCfg.botsEnabled
                  RiftCalibrationState.applyCalibrationChangesLive(engine, context)
                }
                val resolvedModeId =
                  engine.currentCustomGame?.baseMode?.id ?: engine.activeRankedMode.id
                selectedMode = resolvedModeId
                localPrefs.setPreferredMode(resolvedModeId)
                syncEquippedCosmeticsToEngine(engine)
                engine.onStatsUpdated()
                viewModel.setActiveSector(engine.activeMatchSectorTag())
                engine.updateRemotePilots(mergedLivePilots, currentUserId)
                pushLivePilotHeartbeatNow()
                isNexusShellOpen = false
                sfx.playPrize()
                val joinedTitle = engine.currentCustomGame?.title?.uppercase(Locale.US) ?: instanceId
                toastMessage = "RIFTED INTO CUSTOM RIFT [$joinedTitle]"
                toastVersion++
                frameTick++
              },
              publicCustomGames = cloudPublicCustomConfigs,
              onLookupCustomRoomByCode = { rawCode, onResult ->
                viewModel.lookupCustomGameByCode(rawCode) { cloudRoom, statusMsg ->
                  onResult(cloudRoom?.toCustomGameConfig(), statusMsg)
                }
              },
              onDeleteCustomInstance = { instanceId ->
                engine.deleteCustomGameRoom(instanceId, currentUserId, callsign)
                viewModel.deleteCustomGameRoom(instanceId)
                toastMessage = "CUSTOM RIFT DELETED"
                toastVersion++
                frameTick++
              },
              onSwitchAccount = {
                pendingStagedLaunch = null
                suspendedActiveMatch = null
                matchmakingQueueViewModel.resetForAccountSwitch()
                engine.leaveActiveMatchToNexusOrbit()
                isNexusShellOpen = false
                localPrefs.clearUnscopedCallsignOnAccountSwitch()
                localPrefs.setGuestBypassEnabled(false)
                onSwitchAccount()
                if (isGoogleAuthenticated) {
                  val cm = credentialManager
                  if (cm != null) {
                    signOut(credentialManager = cm, scope = scope)
                  } else {
                    runCatching { safeDefaultFirebaseAuth(context).signOut() }
                  }
                }
              },
              requestedSideBayKey = hubRequestedSideBay,
              requestedSideBayNonce = hubSideBayRequestNonce,
              syndicateDirectory =
                remember(syndicateTag, frameTick, cloudSyndicatesState, syndicateChannelsRefreshKey) {
                  val cloudList = (cloudSyndicatesState as? UiState.Success)?.data ?: emptyList()
                  localPrefs.mergeCloudSyndicates(cloudList)
                  localPrefs.getAllSyndicates()
                },
              syndicateStatusMessage = syndicateStatusBanner,
              onJoinOfficialSyndicate = { info ->
                val joined = localPrefs.joinOfficialSyndicate(info.tag, info.name, uid = currentUserId)
                if (joined) {
                  syndicateTag = localPrefs.getSyndicateTag(currentUserId)
                  syndicateName = localPrefs.getSyndicateName(currentUserId)
                  syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
                  engine.localPlayer.syndicateTag = syndicateTag
                  engine.syncLocalArmadaSelfSlot()
                  syndicateStatusBanner =
                    "JOINED [$syndicateTag] $syndicateName! 15-DAY LOCK COOLDOWN (15d 00h) ACTIVE."
                  engine.onStatsUpdated()
                  pushCloudProgressionNow()
                  if (isGoogleAuthenticated && isDeviceOnline) {
                    pushLivePilotHeartbeatNow()
                  }
                } else {
                  syndicateStatusBanner =
                    "CANNOT SWITCH SYNDICATES YET: ${localPrefs.getRemainingSyndicateLockFormatted(uid = currentUserId)} REMAINING."
                }
              },
              onLeaveCurrentSyndicate = {
                val left = localPrefs.leaveSyndicate(uid = currentUserId)
                if (left) {
                  syndicateTag = localPrefs.getSyndicateTag(currentUserId)
                  syndicateName = localPrefs.getSyndicateName(currentUserId)
                  syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
                  engine.localPlayer.syndicateTag = syndicateTag
                  engine.syncLocalArmadaSelfSlot()
                  syndicateStatusBanner =
                    "LEFT SYNDICATE -> UNAFFILIATED. 15-DAY LOCK COOLDOWN TRIGGERED."
                  engine.onStatsUpdated()
                  pushCloudProgressionNow()
                  if (isGoogleAuthenticated && isDeviceOnline) {
                    pushLivePilotHeartbeatNow()
                  }
                } else {
                  syndicateStatusBanner =
                    "CANNOT LEAVE SYNDICATE YET: ${localPrefs.getRemainingSyndicateLockFormatted(uid = currentUserId)} REMAINING."
                }
              },
              onCharterCustomSyndicate = { rawTag, rawName, rawMotto ->
                val res =
                  localPrefs.createCustomSyndicate(
                    tag = rawTag,
                    name = rawName,
                    motto = rawMotto,
                    ownerUid = currentUserId.ifBlank { "local_founder" },
                  )
                res
                  .onSuccess { created ->
                    syndicateTag = created.tag
                    syndicateName = created.name
                    syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
                    engine.localPlayer.syndicateTag = syndicateTag
                    engine.syncLocalArmadaSelfSlot()
                    if (isGoogleAuthenticated) {
                      viewModel.createCloudSyndicate(created)
                    }
                    syndicateChannelsRefreshKey++
                    syndicateStatusBanner =
                      "CHARTERED [${created.tag}] ${created.name}! LOCKED FOR 15d 00h."
                    engine.onStatsUpdated()
                    pushCloudProgressionNow()
                    if (isGoogleAuthenticated && isDeviceOnline) {
                      pushLivePilotHeartbeatNow()
                    }
                  }
                  .onFailure { err ->
                    syndicateStatusBanner = err.message ?: "INVALID SYNDICATE CHARTER."
                  }
              },
              onClaimDailyDirectiveSlot = { slotIdx ->
                val claimed = localPrefs.claimDailyDirectiveReward(slotIdx, currentUserId)
                if (claimed != null) {
                  engine.riftShards =
                    RiftBillingManager.effectiveShardBalance(engine.riftShards + claimed.first)
                  localPrefs.setRiftShards(engine.riftShards, currentUserId)
                  engine.xpFromAccuracy = localPrefs.getXpFromAccuracy(currentUserId).toFloat()
                  engine.pilotLevel = localPrefs.getPilotLevel(currentUserId)
                  val refreshedShipRes = localPrefs.getAllShipResonances(currentUserId)
                  val refreshedLiveRes = localPrefs.getLiveResonance(currentUserId)
                  shipResonancesState = refreshedShipRes
                  engine.liveResonance = refreshedLiveRes
                  engine.peakResonance = maxOf(engine.peakResonance, localPrefs.getPeakResonance(currentUserId))
                  engine.loadShipResonances(refreshedShipRes, refreshedLiveRes)
                  for (id in 1..10) {
                    engine.shipResonanceById[id] = refreshedShipRes[id] ?: 0
                  }
                  engine.localPlayer.liveResonanceRating = engine.getShipResonance(engine.localPlayer.shipId)
                  val bOwned = isFrameBPurchasedNow()
                  slot9CUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame C", refreshedLiveRes, bOwned)
                  slot9DUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame D", refreshedLiveRes, bOwned)
                  slot9EUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame E", refreshedLiveRes, bOwned)
                  syncEquippedCosmeticsToEngine(engine)
                  if (!engine.hasJoinedMatch) {
                    engine.localPlayer.bounty = engine.getLocalStartingBounty()
                  }
                  frameTick++
                  sfx.playPrize()
                  engine.onStatsUpdated()
                  pushCloudProgressionNow()
                  claimed.first
                } else {
                  0L
                }
              },
              onRerollDailyDirectiveSlot = { slotIdx ->
                val ok = localPrefs.rerollDailyDirective(slotIdx, currentUserId)
                if (ok) {
                  frameTick++
                  sfx.playMutedClick()
                }
                ok
              },
              onClaimDailySweepBonus = {
                val sweep = localPrefs.claimDailySweepBonus(currentUserId)
                if (sweep != null) {
                  engine.riftShards =
                    RiftBillingManager.effectiveShardBalance(engine.riftShards + sweep.first)
                  localPrefs.setRiftShards(engine.riftShards, currentUserId)
                  engine.xpFromAccuracy = localPrefs.getXpFromAccuracy(currentUserId).toFloat()
                  engine.pilotLevel = localPrefs.getPilotLevel(currentUserId)
                  val refreshedShipRes = localPrefs.getAllShipResonances(currentUserId)
                  val refreshedLiveRes = localPrefs.getLiveResonance(currentUserId)
                  shipResonancesState = refreshedShipRes
                  engine.liveResonance = refreshedLiveRes
                  engine.peakResonance = maxOf(engine.peakResonance, localPrefs.getPeakResonance(currentUserId))
                  engine.loadShipResonances(refreshedShipRes, refreshedLiveRes)
                  for (id in 1..10) {
                    engine.shipResonanceById[id] = refreshedShipRes[id] ?: 0
                  }
                  engine.localPlayer.liveResonanceRating = engine.getShipResonance(engine.localPlayer.shipId)
                  val bOwned = isFrameBPurchasedNow()
                  slot9CUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame C", refreshedLiveRes, bOwned)
                  slot9DUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame D", refreshedLiveRes, bOwned)
                  slot9EUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame E", refreshedLiveRes, bOwned)
                  syncEquippedCosmeticsToEngine(engine)
                  if (!engine.hasJoinedMatch) {
                    engine.localPlayer.bounty = engine.getLocalStartingBounty()
                  }
                  frameTick++
                  sfx.playPrize()
                  engine.onStatsUpdated()
                  pushCloudProgressionNow()
                  sweep.first
                } else {
                  0L
                }
              },
              onUnlockOrEquipCosmeticItem = { _, item ->
                val targetShipId = engine.localPlayer.shipId.coerceIn(1, 10)
                val (ok, msg, updatedShards) =
                  localPrefs.unlockOrEquipShipCosmetic(
                    shipId = targetShipId,
                    item = item,
                    liveResonance = engine.liveResonance,
                    currentShards = engine.riftShards,
                    uid = currentUserId,
                  )
                if (ok) {
                  engine.riftShards = updatedShards
                  syncEquippedCosmeticsToEngine(engine)
                  pushCloudProgressionNow()
                  frameTick++
                  sfx.playPrize()
                  engine.onStatsUpdated()
                }
                ok to msg
              },
              onUnlockOrEquipShipCosmetic = { targetShipId, item ->
                val (ok, msg, updatedShards) =
                  localPrefs.unlockOrEquipShipCosmetic(
                    shipId = targetShipId.coerceIn(1, 10),
                    item = item,
                    liveResonance = engine.liveResonance,
                    currentShards = engine.riftShards,
                    uid = currentUserId,
                  )
                if (ok) {
                  engine.riftShards = updatedShards
                  syncEquippedCosmeticsToEngine(engine)
                  pushCloudProgressionNow()
                  frameTick++
                  sfx.playPrize()
                  engine.onStatsUpdated()
                }
                ok to msg
              },
              onUnlockOrSelectFrameSlotId = { rawSlotId ->
                val normSlotId = CustomShipLoadoutSlot.normalizeSlotId(rawSlotId)
                val gate = RiftProgressionCatalog.getFrameSlotGate(normSlotId)
                val activeNow =
                  RiftProgressionCatalog.isFrameSlotActive(
                    normSlotId,
                    engine.liveResonance,
                    isFrameBPurchasedNow(),
                  )
                if (activeNow) {
                  switchCustomSlotShared(normSlotId)
                  selectedShipId = 10
                  hasExplicitHangarLock = true
                  localPrefs.setPreferredShipId(10, currentUserId)
                  if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
                    engine.switchLocalPlayerShip(10, forceFromHangar = true)
                  } else {
                    val chosenSpec = RiftCodex.getShipById(10)
                    engine.localPlayer.shipId = 10
                    engine.localPlayer.spec = chosenSpec
                    engine.localPlayer.liveResonanceRating = engine.getShipResonance(10)
                    engine.syncLocalArmadaSelfSlot()
                  }
                  syncEquippedCosmeticsToEngine(engine)
                  engine.onStatsUpdated()
                  true to "SELECTED ${normSlotId.uppercase(Locale.US)} ON RIFT FRAME"
                } else if (normSlotId == "Frame B" && unlockCustomSlotShared("Frame B")) {
                  selectedShipId = 10
                  hasExplicitHangarLock = true
                  localPrefs.setPreferredShipId(10, currentUserId)
                  if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
                    engine.switchLocalPlayerShip(10, forceFromHangar = true)
                  } else {
                    val chosenSpec = RiftCodex.getShipById(10)
                    engine.localPlayer.shipId = 10
                    engine.localPlayer.spec = chosenSpec
                    engine.localPlayer.liveResonanceRating = engine.getShipResonance(10)
                    engine.syncLocalArmadaSelfSlot()
                  }
                  syncEquippedCosmeticsToEngine(engine)
                  engine.onStatsUpdated()
                  val spendNote =
                    if (RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE) {
                      "TESTER 0 SHARDS DEPLETED"
                    } else {
                      "-${gate.shardCost} RIFT SHARDS"
                    }
                  true to "UNLOCKED ${normSlotId.uppercase(Locale.US)} ($spendNote)"
                } else if (normSlotId == "Frame B") {
                  false to "REQUIRES ${gate.shardCost} RIFT SHARDS IN SHARD STORE"
                } else {
                  false to "ACTIVE AT ${gate.freeAtResonance} LIVE RESONANCE"
                }
              },
              activeCustomSlotId = activeCustomSlotId,
              activeCustomSlot = activeCustomSlot,
              onSaveCustomSlot = saveCustomSlotShared,
              updateStatusLabel = updateStatusLabel,
              hasUpdateAvailable = hasUpdateAvailable,
              onCheckOrApplyUpdate = onCheckOrApplyUpdate,
              cloudLeaderboard = realSwornCloudLeaderboard,
              cloudLeaderboardEntries = realSwornCloudLeaderboard,
              onRenamePilotCallsign = applyUnifiedCallsignRename,
              onResetLocalPilotTelemetry = {
                localPrefs.resetAllLocalPilotData(currentUserId)
                callsign = localPrefs.getCallsign(currentUserId)
                syndicateTag = localPrefs.getSyndicateTag(currentUserId)
                syndicateName = localPrefs.getSyndicateName(currentUserId)
                hasExplicitHangarLock = false
                selectedShipId = 1
                activeCustomSlotId = "Frame A"
                activeCustomSlot = localPrefs.getCustomShipSlot("Frame A", currentUserId)
                RiftCodex.updateActiveCustomShipSlot(activeCustomSlot)
                slot9BUnlocked = localPrefs.isCustomSlotUnlocked("Frame B", currentUserId)
                slot9CUnlocked = false
                slot9DUnlocked = false
                slot9EUnlocked = false
                engine.pvpKills = 0L
                engine.pvpDeaths = 0L
                engine.pvpBountyPeak = 100L
                engine.allTimeKills = 0L
                engine.allTimeDeaths = 0L
                engine.allTimeBountyPeak = 100L
                engine.convergencesWon = 0L
                engine.hvtEliminations = 0L
                engine.greensCollected = 0L
                engine.xpFromBuffs = 0f
                engine.xpFromDamage = 0f
                engine.xpFromAccuracy = 0f
                engine.xpFromBountyEarned = 0f
                engine.xpFromBountyKilled = 0f
                engine.pilotLevel = 1
                val effectiveShards = RiftBillingManager.effectiveShardBalance(30L)
                engine.riftShards = effectiveShards
                localPrefs.setRiftShards(effectiveShards, currentUserId)
                engine.liveResonance = 0
                engine.peakResonance = 0
                shipResonancesState = localPrefs.getAllShipResonances(currentUserId)
                engine.loadShipResonances(shipResonancesState, 0)
                engine.highestMilestoneLevelClaimed = 0
                engine.spentCustomizationPoints = 0
                engine.unlockedExtraSlots = 0
                engine.aiShipDesignTokens = 0
                engine.localPlayer.callsign = callsign
                engine.localPlayer.syndicateTag = syndicateTag
                engine.localPlayer.bounty = 100
                engine.leaveArmadaToSolo()
                if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
                  engine.switchLocalPlayerShip(1, forceFromHangar = true)
                } else {
                  val resetSpec = RiftCodex.getShipById(1)
                  engine.localPlayer.shipId = 1
                  engine.localPlayer.spec = resetSpec
                  engine.localPlayer.liveResonanceRating = 0
                  engine.syncLocalArmadaSelfSlot()
                }
                syncEquippedCosmeticsToEngine(engine)
                engine.resetCurrentLifeStats()
                engine.sessionPilotLivesCompleted = 0
                engine.sessionPilotTotalAliveSec = 0f
                engine.sessionBotLivesCompleted = 0
                engine.sessionBotTotalAliveSec = 0f
                allTimePeakSnapshot = null
                pvpPeakSnapshot = null
                syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
                friendsRefreshKey++
                frameTick++
                engine.onStatsUpdated()
                pushCloudProgressionNow()
                toastMessage = "PILOT TELEMETRY RESET TO 0 RESONANCE (CALLSIGN PRESERVED)"
                toastVersion++
              },
              helmInitialSubDeck = helmInitialSubDeck,
              sfxEnabled = sfxEnabled,
              musicEnabled = musicEnabled,
              musicBpm = musicBpm,
              musicVolume = musicVolume,
              sfxVolume = sfxVolume,
              cameraZoom = cameraZoom,
              playfieldTextScale = playfieldTextScale,
              onToggleSfx = toggleSfxShared,
              onToggleMusic = toggleMusicShared,
              onChangeMusicBpm = changeMusicBpmShared,
              onChangeMusicVolume = changeMusicVolShared,
              onChangeSfxVolume = changeSfxVolShared,
              onChangeCameraZoom = { newZoom ->
                val clamped = newZoom.coerceIn(0.5f, 1.5f)
                cameraZoom = clamped
                engine.cameraZoom = clamped
                localPrefs.setCameraZoom(clamped)
              },
              onChangePlayfieldTextScale = { newScale ->
                val clamped = newScale.coerceIn(0.75f, 1.75f)
                playfieldTextScale = clamped
                engine.playfieldTextScale = clamped
                localPrefs.setPlayfieldTextScale(clamped)
                frameTick++
              },
              onOpenChangelogModal = { showFullChangelogModal = true },
              onOpenAudioSynthForge = {
                openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 1)
              },
              showStartupWelcomePrompt =
                showStartupWelcomePrompt && !needsInitialSwornCallsign && !showFullChangelogModal,
              onDismissStartupWelcomePrompt = {
                if (
                  isGoogleAuthenticated &&
                    !localPrefs.isGuestBypassEnabled() &&
                    currentUserId.isNotBlank()
                ) {
                  localPrefs.setCompletedSwornPracticeTutorial(true, currentUserId)
                }
                showStartupWelcomePrompt = false
              },
              renderModuleForNode = renderModuleForNode,
              embeddedModuleContent = embeddedModuleContent,
            )
          }

          if (showFullChangelogModal) {
            Box(modifier = Modifier.fillMaxSize().zIndex(30f)) {
              RiftChangelogModal(
                lastSeenBuild = localPrefs.getLastSeenChangelogBuild(),
                onAcknowledgeAndContinue = {
                  localPrefs.setLastSeenChangelogBuild(CURRENT_RIFT_BUILD_VERSION)
                  showFullChangelogModal = false
                },
              )
            }
          }

          // Floating Live HUD Drag Pill rendered strictly once over the Arena
          if (isLiveHudDragPillOpen) {
            Box(modifier = Modifier.fillMaxSize().zIndex(35f)) {
              RiftCalibrationDialog(
                engine = engine,
                onDismiss = {
                  hudDragOpenedFromHelm = false
                  RiftCalibrationState.isUiUnlockedForDragging = false
                  RiftCalibrationState.isCalibrationModalOpen = false
                },
                onSyncToAllTesters = {
                  val customGameId = engine.currentCustomGame?.instanceId ?: "global_custom"
                  val json = RiftCalibrationState.exportGameplaySyncPayloadJson(engine)
                  viewModel.broadcastCalibrationToCustomGame(customGameId, callsign, json)
                  toastMessage = "CUSTOM GAME CALIBRATION SYNCED TO ALL TESTERS"
                  toastVersion++
                },
                onReturnToNexusCalibration = {
                  RiftCalibrationState.isUiUnlockedForDragging = false
                  RiftCalibrationState.isCalibrationModalOpen = false
                  hudDragOpenedFromHelm = false
                  openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
                },
              )
            }
          }

          if (needsInitialSwornCallsign) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .zIndex(40f)
                  .background(Color(0xE602050B))
                  .clickable(enabled = false) {}
                  .padding(24.dp)
                  .testTag("sworn_pilot_initial_callsign_modal"),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                modifier =
                  Modifier.widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, Color(0xFF00F5D4), RoundedCornerShape(16.dp)),
                color = Color(0xF2060D1A),
                shape = RoundedCornerShape(16.dp),
              ) {
                Column(
                  modifier = Modifier.padding(18.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "CHOOSE YOUR SWORN PILOT CALLSIGN",
                    color = Color(0xFF00F5D4),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                  Text(
                    text =
                      "Welcome, Sworn Pilot (${localPrefs.getShortPilotTag(currentUserId)}). Choose your permanent arena callsign (3-14 chars). Your first callsign change in Pilot Dossier is also free.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp,
                  )
                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF040A14))
                        .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                  ) {
                    BasicTextField(
                      value = initialSwornCallsignDraft,
                      onValueChange = { raw ->
                        initialSwornCallsignDraft =
                          raw
                            .uppercase(Locale.US)
                            .filter { it.isLetterOrDigit() || it == '_' || it == '-' }
                            .take(14)
                      },
                      singleLine = true,
                      cursorBrush = SolidColor(Color(0xFF00F5D4)),
                      textStyle =
                        TextStyle(
                          color = Color.White,
                          fontSize = 14.sp,
                          fontWeight = FontWeight.Bold,
                          fontFamily = FontFamily.Monospace,
                        ),
                      modifier =
                        Modifier.fillMaxWidth().testTag("sworn_pilot_initial_callsign_input"),
                    )
                  }
                  Button(
                    onClick = {
                      renamedCallsignInCurrentSession = true
                      val saved = localPrefs.setCallsign(initialSwornCallsignDraft, currentUserId)
                      localPrefs.setHasChosenInitialCallsign(true, currentUserId)
                      callsign = saved
                      engine.localPlayer.callsign = saved
                      needsInitialSwornCallsign = false
                      engine.onStatsUpdated()
                      toastMessage = "SWORN PILOT [$saved] REGISTERED & SYNCED"
                      toastVersion++
                    },
                    enabled = initialSwornCallsignDraft.trim().length in 3..14,
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0E7490),
                        contentColor = Color.White,
                      ),
                    border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                    shape = RoundedCornerShape(10.dp),
                    modifier =
                      Modifier.fillMaxWidth()
                        .height(42.dp)
                        .testTag("sworn_pilot_initial_callsign_confirm"),
                  ) {
                    Text(
                      text = "CONFIRM SWORN PILOT CALLSIGN",
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                }
              }
            }
          }

          if (matchmakingQueueState.isQueueActive) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .zIndex(45f)
                  .background(Color(0xD9030712))
                  .clickable(enabled = false) {}
                  .padding(20.dp)
                  .testTag("resonance_matchmaking_modal"),
              contentAlignment = Alignment.Center,
            ) {
              val isExpanding =
                matchmakingQueueState.status == MatchmakingQueueStatus.EXPANDING_BRACKET
              val statusAccent = if (isExpanding) Color(0xFF38BDF8) else Color(0xFFFFD166)
              Surface(
                modifier =
                  Modifier.widthIn(max = 500.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, statusAccent, RoundedCornerShape(16.dp)),
                color = Color(0xF5060D1A),
                shape = RoundedCornerShape(16.dp),
              ) {
                Column(
                  modifier = Modifier.padding(18.dp),
                  verticalArrangement = Arrangement.spacedBy(9.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "RESONANCE MATCHMAKING // ${matchmakingQueueState.modeTitle}",
                    color = Color(0xFFFFD166),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                  Box(
                    modifier =
                      Modifier.clip(RoundedCornerShape(8.dp))
                        .background(statusAccent.copy(alpha = 0.14f))
                        .border(1.dp, statusAccent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("matchmaking_status_badge"),
                  ) {
                    Text(
                      text = matchmakingQueueState.statusTransitionLabel,
                      color = statusAccent,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    Text(
                      text = "${matchmakingQueueState.riftLabel} • TEAM AVG",
                      color = Color(0xFFE2E8F0),
                      fontSize = 11.0.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                    )
                    ResonanceCrestIcon(sizeDp = 13.dp)
                    Text(
                      text = "${matchmakingQueueState.teamAvgResonance}",
                      color = Color(0xFFFFD700),
                      fontSize = 11.0.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                  Column(
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF040A14))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                        .testTag("matchmaking_lobby_roster"),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = "PILOTS IN LOBBY: ${matchmakingQueueState.lobbyPilots.size}",
                        color = Color(0xFF34D399),
                        fontSize = 9.8.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                      )
                      Text(
                        text = "OPPONENTS READY: ${matchmakingQueueState.eligibleOpponentCount}",
                        color = Color(0xFF38BDF8),
                        fontSize = 9.8.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                      )
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      matchmakingQueueState.lobbyPilots.forEach { pilot ->
                        val chipBorder =
                          when {
                            pilot.isLocalPilot -> Color(0xFF00F5D4)
                            pilot.isWingmate -> Color(0xFF34D399)
                            else -> Color(0xFFFFD166)
                          }
                        val synPrefix =
                          if (pilot.syndicateTag.isNotBlank()) "[${pilot.syndicateTag}] " else ""
                        Row(
                          modifier =
                            Modifier.clip(RoundedCornerShape(6.dp))
                              .background(Color(0xFF091426))
                              .border(1.dp, chipBorder.copy(alpha = 0.75f), RoundedCornerShape(6.dp))
                              .padding(horizontal = 8.dp, vertical = 4.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                          Text(
                            text = "$synPrefix${pilot.callsign} •",
                            color = Color.White,
                            fontSize = 9.2.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                          )
                          ResonanceCrestIcon(sizeDp = 11.dp)
                          Text(
                            text = "${pilot.resonance}",
                            color = Color(0xFFFFD700),
                            fontSize = 9.2.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                          )
                        }
                      }
                    }
                  }
                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF1E293B)),
                  ) {
                    Box(
                      modifier =
                        Modifier.fillMaxHeight()
                          .fillMaxWidth(matchmakingQueueState.progressFraction)
                          .background(
                            Brush.horizontalGradient(
                              listOf(Color(0xFF00F5D4), statusAccent)
                            )
                          ),
                    )
                  }
                  Text(
                    text =
                      String.format(
                        Locale.US,
                        "QUEUE TIME: %.1fs / %.1fs MAX (%.1fs REMAINING)",
                        matchmakingQueueState.elapsedSec,
                        matchmakingQueueState.maxDurationSec,
                        matchmakingQueueState.remainingSec,
                      ),
                    color = Color(0xFF00F5D4),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    if (!matchmakingQueueState.requiresOpponentTeam) {
                      Button(
                        onClick = { matchmakingQueueViewModel.deployNow() },
                        colors =
                          ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0E7490),
                            contentColor = Color.White,
                          ),
                        border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                        shape = RoundedCornerShape(10.dp),
                        modifier =
                          Modifier.weight(1f)
                            .height(40.dp)
                            .testTag("matchmaking_deploy_now_btn"),
                      ) {
                        Text(
                          text = "ENTER RIFT NOW",
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Black,
                          fontFamily = FontFamily.Monospace,
                        )
                      }
                    }
                    Button(
                      onClick = {
                        matchmakingQueueViewModel.cancelQueue()
                        sfx.playMutedClick()
                      },
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = Color(0xFF1E293B),
                          contentColor = Color(0xFFFCA5A5),
                        ),
                      border = BorderStroke(1.dp, Color(0xFFF87171)),
                      shape = RoundedCornerShape(10.dp),
                      modifier =
                        Modifier.weight(1f)
                          .height(40.dp)
                          .testTag("matchmaking_cancel_btn"),
                    ) {
                      Text(
                        text = "CANCEL QUEUE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                      )
                    }
                  }
                }
              }
            }
          }

          val noTeamsMsg = matchmakingQueueState.noticeMessage
          if (noTeamsMsg != null && !matchmakingQueueState.isQueueActive) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .zIndex(46f)
                  .background(Color(0xB802050B))
                  .clickable { matchmakingQueueViewModel.dismissNotice() }
                  .padding(20.dp)
                  .testTag("matchmaking_no_teams_banner"),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                modifier =
                  Modifier.widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, Color(0xFFF87171), RoundedCornerShape(14.dp)),
                color = Color(0xF5060D1A),
                shape = RoundedCornerShape(14.dp),
              ) {
                Column(
                  modifier = Modifier.padding(18.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = noTeamsMsg,
                    color = Color(0xFFFCA5A5),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                  Button(
                    onClick = { matchmakingQueueViewModel.dismissNotice() },
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E293B),
                        contentColor = Color.White,
                      ),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                  ) {
                    Text(
                      text = "ACKNOWLEDGE",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                }
              }
            }
          }
          if (showExitTutorialConfirmModal) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .zIndex(48f)
                  .background(Color(0xCC02050B))
                  .clickable { showExitTutorialConfirmModal = false }
                  .padding(20.dp)
                  .testTag("exit_tutorial_confirm_modal"),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                modifier =
                  Modifier.widthIn(min = 300.dp, max = 440.dp)
                    .fillMaxWidth(0.78f)
                    .clickable(enabled = false) {}
                    .border(
                      1.5.dp,
                      Brush.linearGradient(
                        listOf(Color(0xFFFACC15), Color(0xFF00F5D4), Color(0xFF38BDF8))
                      ),
                      RoundedCornerShape(14.dp),
                    ),
                color = Color(0xF8060D1A),
                shape = RoundedCornerShape(14.dp),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "EXIT TUTORIAL?",
                    color = Color(0xFFFACC15),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                  Text(
                    text =
                      if (suspendedActiveMatch != null)
                        "Leave the solo flight tutorial and return to the Rift Hub? Your active sector match will remain ready."
                      else
                        "Leave the solo flight tutorial and return to the Rift Hub?",
                    color = Color(0xFFE2E8F0),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Button(
                      onClick = {
                        showExitTutorialConfirmModal = false
                        sfx.playMutedClick()
                      },
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = Color(0xFF0F1F36),
                          contentColor = Color(0xFF00F5D4),
                        ),
                      border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                      shape = RoundedCornerShape(10.dp),
                      modifier =
                        Modifier.weight(1f)
                          .height(48.dp)
                          .testTag("exit_tutorial_stay_button"),
                    ) {
                      Text(
                        text = "KEEP FLYING",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                      )
                    }
                    Button(
                      onClick = {
                        showExitTutorialConfirmModal = false
                        sfx.playMutedClick()
                        openNexusNode(NexusCoreNode.ORBITAL_HUB)
                      },
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = Color(0xFF2B121E),
                          contentColor = Color(0xFFFDA4AF),
                        ),
                      border = BorderStroke(1.dp, Color(0xFFFB7185)),
                      shape = RoundedCornerShape(10.dp),
                      modifier =
                        Modifier.weight(1f)
                          .height(48.dp)
                          .testTag("exit_tutorial_confirm_button"),
                    ) {
                      Text(
                        text = "EXIT TUTORIAL",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun CloudCustomGameRoom.toCustomGameConfig(): CustomGameConfig {
  val cleanCode =
    roomCode
      .ifBlank { id }
      .trim()
      .uppercase(java.util.Locale.US)
      .replace(Regex("[^A-Z0-9]"), "")
      .take(8)
  val isPriv = privateRoom || visibility.equals("private", ignoreCase = true)
  val resolvedInstanceId =
    instanceId
      .trim()
      .replace(Regex("[^A-Za-z0-9_\\-]"), "")
      .take(23)
      .ifBlank { "${if (isPriv) "priv" else "pub"}_$cleanCode" }
  val resolvedMode =
    RankedGameMode.entries.firstOrNull {
      it.id.equals(baseMode, ignoreCase = true) || it.name.equals(baseMode, ignoreCase = true)
    } ?: RankedGameMode.SECTOR_CONVERGENCE
  return CustomGameConfig(
    instanceId = resolvedInstanceId,
    roomCode = cleanCode,
    privateRoom = isPriv,
    title =
      title.ifBlank {
        "${hostCallsign.uppercase(java.util.Locale.US)} ${resolvedMode.title.uppercase(java.util.Locale.US)} [$cleanCode]"
      },
    hostCallsign = hostCallsign.ifBlank { "PILOT" },
    baseMode = resolvedMode,
    teamSizeBracket = teamSizeBracket.coerceIn(2, 20),
    matchDurationMinutes = matchDurationMinutes.coerceIn(0, 60),
    allowArmadasInFfa = allowArmadasInFfa,
    botsEnabled = botsEnabled,
    bulletSizeMult = bulletSizeMult.toFloat().coerceIn(0.4f, 4.0f),
    damageMult = damageMult.toFloat().coerceIn(0.25f, 4.0f),
    speedMult = speedMult.toFloat().coerceIn(0.4f, 3.0f),
    healthMult = healthMult.toFloat().coerceIn(0.5f, 4.0f),
    rechargeMult = rechargeMult.toFloat().coerceIn(0.4f, 4.0f),
    crateSpawnMult = crateSpawnMult.toFloat().coerceIn(0.2f, 4.0f),
    damageTakenScalePct = com.example.data.snapCustomFivePercentScale(damageTakenScalePct),
    weaponFluxCostScalePct = com.example.data.snapCustomFivePercentScale(weaponFluxCostScalePct),
    botCount = if (!botsEnabled) 0 else botCount.coerceIn(0, 19),
    botSkillLevel = botSkillLevel.coerceIn(0, 3),
    scoreCap = scoreCap.coerceIn(5, 500),
    hostUid = hostUid,
  )
}

private fun CustomGameConfig.toCloudCustomGameRoom(hostUid: String): CloudCustomGameRoom {
  val code = extractCustomRoomCode(this)
  val isPriv = isPrivateCustomGame(this)
  val cleanInstanceId =
    instanceId
      .trim()
      .replace(Regex("[^A-Za-z0-9_\\-]"), "")
      .take(23)
      .ifBlank { "${if (isPriv) "priv" else "pub"}_$code" }
  return CloudCustomGameRoom(
    id = code,
    roomCode = code,
    instanceId = cleanInstanceId,
    hostUid = hostUid,
    hostCallsign = hostCallsign.ifBlank { "PILOT" }.take(24),
    title = title.ifBlank { "CUSTOM RIFT [$code]" }.take(48),
    visibility = if (isPriv) "private" else "public",
    privateRoom = isPriv,
    baseMode = baseMode.id,
    teamSizeBracket = teamSizeBracket.coerceIn(2, 20),
    matchDurationMinutes = matchDurationMinutes.coerceIn(0, 60),
    allowArmadasInFfa = allowArmadasInFfa,
    botsEnabled = botsEnabled,
    bulletSizeMult = bulletSizeMult.toDouble(),
    damageMult = damageMult.toDouble(),
    speedMult = speedMult.toDouble(),
    healthMult = healthMult.toDouble(),
    rechargeMult = rechargeMult.toDouble(),
    crateSpawnMult = crateSpawnMult.toDouble(),
    damageTakenScalePct = com.example.data.snapCustomFivePercentScale(damageTakenScalePct),
    weaponFluxCostScalePct = com.example.data.snapCustomFivePercentScale(weaponFluxCostScalePct),
    botCount = if (!botsEnabled) 0 else botCount.coerceIn(0, 19),
    botSkillLevel = botSkillLevel.coerceIn(0, 3),
    scoreCap = scoreCap.coerceIn(5, 500),
    createdAtMs = System.currentTimeMillis(),
  )
}


```

### FILE: app/src/main/java/com/example/RiftApplication.kt
```
package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CoroutineExceptionHandler

/**
 * Early process-wide initialization and crash-resilience host for RIFT.
 *
 * Ensures default [FirebaseApp] is safely initialized before any [com.google.firebase.auth.FirebaseAuth],
 * [com.google.firebase.firestore.FirebaseFirestore], `RiftRepository`, or `RiftViewModel` access runs,
 * including on GitHub APK/AAB builds where `google-services.json` is absent. Also installs a defensive
 * uncaught-exception and coroutine guard so non-fatal background SDK errors on first launch never close
 * the app immediately.
 */
class RiftApplication : Application() {

  override fun attachBaseContext(base: Context?) {
    super.attachBaseContext(base)
    runCatching { installUncaughtExceptionGuard() }
  }

  override fun onCreate() {
    super.onCreate()
    installUncaughtExceptionGuard()
    ensureSafeFirebaseInitialized(this)
  }

  companion object {
    const val LOG_TAG = "RiftApplication"

    private val initLock = Any()
    private val uncaughtGuardInstalled = AtomicBoolean(false)
    private val mainThreadRecoveryCount = AtomicInteger(0)
    private val lastMainThreadFaultElapsedMs = AtomicLong(0L)

    @Volatile
    var isUsingFallbackFirebase: Boolean = false
      private set

    val lastRecoveredStartupError: AtomicReference<String?> = AtomicReference(null)

    val safeCoroutineExceptionHandler: CoroutineExceptionHandler =
      CoroutineExceptionHandler { _, throwable ->
        recordNonFatalStartupError("Recovered coroutine exception", throwable)
      }

    fun recordNonFatalStartupError(contextLabel: String, throwable: Throwable) {
      val summary = "$contextLabel: ${throwable::class.java.simpleName}: ${throwable.message.orEmpty()}"
      lastRecoveredStartupError.set(summary)
      Log.e(LOG_TAG, summary, throwable)
    }

    /**
     * Guarantees a valid default [FirebaseApp] exists in the current process.
     *
     * When `google-services.json` was present at build time, `FirebaseInitProvider` or
     * `FirebaseApp.initializeApp(appCtx)` initializes the real project configuration.
     * When `google-services.json` was absent (such as standalone GitHub Actions builds),
     * initializes an offline-safe fallback [FirebaseOptions] with format-valid
     * `applicationId`, `apiKey`, `projectId`, and `gcmSenderId` so `Firebase.auth` and
     * `FirebaseFirestore.getInstance(...)` never throw `IllegalStateException` or
     * `IllegalArgumentException` on startup.
     */
    fun ensureSafeFirebaseInitialized(context: Context): Boolean {
      val appCtx = context.applicationContext ?: context
      if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
        return true
      }
      synchronized(initLock) {
        try {
          if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
            return true
          }
          runCatching { FirebaseApp.initializeApp(appCtx) }
          if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
            isUsingFallbackFirebase = false
            return true
          }

          val fallbackApiKey =
            buildString(39) {
              append("AI")
              append("za")
              repeat(35) { append('0') }
            }
          val fallbackOptions =
            FirebaseOptions.Builder()
              .setApplicationId("1:000000000000:android:0000000000000000000000")
              .setApiKey(fallbackApiKey)
              .setProjectId("rift-offline-fallback")
              .setGcmSenderId("000000000000")
              .build()

          FirebaseApp.initializeApp(appCtx, fallbackOptions)
          isUsingFallbackFirebase = true
          Log.w(
            LOG_TAG,
            "Initialized offline-safe fallback FirebaseApp (google-services.json resources absent).",
          )
          return FirebaseApp.getApps(appCtx).isNotEmpty()
        } catch (t: Throwable) {
          recordNonFatalStartupError("Firebase fallback initialization error", t)
          return FirebaseApp.getApps(appCtx).isNotEmpty()
        }
      }
    }

    /**
     * Installs an idempotent uncaught exception guard so background worker exceptions (such as
     * offline Firebase Installations, gRPC, App Check, Play Core, or audio threads) never kill
     * the process on launch, and transient main-looper callback faults recover up to 3 times
     * before delegating to the system handler.
     */
    fun installUncaughtExceptionGuard() {
      if (!uncaughtGuardInstalled.compareAndSet(false, true)) {
        return
      }
      val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
      Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
        recordNonFatalStartupError("Uncaught exception on thread ${thread.name}", throwable)

        if (throwable is VirtualMachineError) {
          previousHandler?.uncaughtException(thread, throwable)
          return@setDefaultUncaughtExceptionHandler
        }

        val mainLooper = runCatching { Looper.getMainLooper() }.getOrNull()
        val isMainThread = mainLooper != null && mainLooper.thread === thread
        if (!isMainThread) {
          // Absorb non-fatal background worker exceptions so the UI stays alive.
          return@setDefaultUncaughtExceptionHandler
        }

        val nowElapsed = SystemClock.elapsedRealtime()
        val prevElapsed = lastMainThreadFaultElapsedMs.getAndSet(nowElapsed)
        if (nowElapsed - prevElapsed > 15_000L) {
          mainThreadRecoveryCount.set(0)
        }

        if (mainThreadRecoveryCount.incrementAndGet() <= 3) {
          while (true) {
            try {
              Looper.loop()
              return@setDefaultUncaughtExceptionHandler
            } catch (nextThrowable: Throwable) {
              recordNonFatalStartupError("Main looper recovery fault", nextThrowable)
              if (
                nextThrowable is VirtualMachineError ||
                  mainThreadRecoveryCount.incrementAndGet() > 3
              ) {
                previousHandler?.uncaughtException(thread, nextThrowable)
                return@setDefaultUncaughtExceptionHandler
              }
            }
          }
        } else {
          previousHandler?.uncaughtException(thread, throwable)
        }
      }
    }
  }
}

```

### FILE: app/src/main/java/com/example/data/FirestoreErrorHandler.kt
```
package com.example.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
  CREATE("create"),
  UPDATE("update"),
  DELETE("delete"),
  LIST("list"),
  GET("get"),
  WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
  val causes = generateSequence(exception) { it.cause }
  val rootError =
    causes.firstOrNull { it is FirebaseFirestoreException }
      ?: causes.firstOrNull { it !is CancellationException }
      ?: exception

  val auth = FirebaseAuth.getInstance()
  val currentUser = auth.currentUser

  val providerInfoList =
    currentUser?.providerData?.map { provider ->
      JSONObject().apply {
        put("providerId", provider.providerId)
        put("email", provider.email)
      }
    } ?: emptyList()

  val authInfoJson =
    JSONObject().apply {
      put("userId", currentUser?.uid)
      put("email", currentUser?.email)
      put("emailVerified", currentUser?.isEmailVerified)
      put("tenantId", currentUser?.tenantId)
      put("providerInfo", JSONArray(providerInfoList))
    }

  val errorInfoJson =
    JSONObject().apply {
      put("error", rootError.message ?: rootError.toString())
      put("operationType", operationType.value)
      put("path", path)
      put("authInfo", authInfoJson)
    }

  val jsonString = errorInfoJson.toString()
  Log.e("FirestoreError", "Firestore Error: $jsonString")
  return jsonString
}

```

### FILE: app/src/main/java/com/example/data/LocalPilotPrefs.kt
```
package com.example.data

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.hypot
import org.json.JSONArray
import org.json.JSONObject

class LocalPilotPrefs(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val userSettingsPrefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(USER_SETTINGS_PREFS_NAME, Context.MODE_PRIVATE)
  private val chargedShipPrefs: SharedPreferences =
    context.applicationContext.getSharedPreferences("rift_hub_charged_ship_prefs", Context.MODE_PRIVATE)

  /**
   * Returns a permanent device-bound UID stored in local storage so guest stats and leaderboard
   * identity follow the player forever across app launches without requiring Google OAuth popups.
   */
  fun getOrCreatePermanentDeviceUid(): String {
    val existing = prefs.getString(KEY_DEVICE_UID, null)
    if (!existing.isNullOrBlank()) return existing
    val generated = "dev_" + UUID.randomUUID().toString().replace("-", "").take(16)
    prefs.edit().putString(KEY_DEVICE_UID, generated).apply()
    return generated
  }

  fun isGuestBypassEnabled(): Boolean = prefs.getBoolean(KEY_GUEST_BYPASS, false)

  fun isLowGraphicsMode(): Boolean = userSettingsPrefs.getBoolean(KEY_LOW_GRAPHICS_MODE, false)

  fun setLowGraphicsMode(enabled: Boolean) {
    userSettingsPrefs.edit().putBoolean(KEY_LOW_GRAPHICS_MODE, enabled).apply()
  }

  fun setGuestBypassEnabled(enabled: Boolean) {
    val editor = prefs.edit().putBoolean(KEY_GUEST_BYPASS, enabled)
    if (enabled) {
      editor.putString(KEY_SYNDICATE_TAG, "RFT")
      editor.putString(KEY_SYNDICATE_NAME, "Rift Drifters")
    } else {
      val rawTag = (prefs.getString(KEY_SYNDICATE_TAG, "") ?: "").trim().uppercase(Locale.US)
      if (rawTag in NON_PLAYER_SYNDICATE_TAGS) {
        editor.putString(KEY_SYNDICATE_TAG, "")
        editor.putString(KEY_SYNDICATE_NAME, "Unaffiliated")
      }
    }
    editor.apply()
  }

  fun isSwornPilot(isGoogleAuthenticated: Boolean): Boolean =
    isGoogleAuthenticated && !isGuestBypassEnabled()

  fun generateRandomDrifterCallsign(): String = DRIFTER_NAMES.random()

  fun isDrifterOrEphemeralUid(uid: String? = null): Boolean {
    val clean = uid?.trim().orEmpty()
    if (
      clean.startsWith("drifter_", ignoreCase = true) ||
        clean.startsWith("dev_", ignoreCase = true) ||
        clean.startsWith("guest_", ignoreCase = true)
    ) {
      return true
    }
    return isGuestBypassEnabled() && clean.isEmpty()
  }

  private fun canUseLegacyUnscopedFallback(uid: String?): Boolean {
    if (isDrifterOrEphemeralUid(uid)) return false
    val clean = uid?.trim().orEmpty()
    if (clean.isEmpty()) return !isGuestBypassEnabled()
    val owner = prefs.getString(KEY_PRIMARY_SWORN_UID, null)?.trim().orEmpty()
    if (owner.isEmpty()) {
      prefs.edit().putString(KEY_PRIMARY_SWORN_UID, clean).apply()
      return true
    }
    return owner == clean
  }

  /**
   * Starts a brand-new ephemeral Drifter session on launch or in-app swap:
   * assigns a fresh session UID, locks Drifter tag to [RFT], and picks a random Drifter callsign
   * WITHOUT touching any Sworn Pilot UID-scoped or unscoped progression keys.
   */
  fun startFreshDrifterSession(): String {
    val freshUid = "drifter_" + UUID.randomUUID().toString().replace("-", "").take(12)
    val randomCallsign = generateRandomDrifterCallsign()
    prefs
      .edit()
      .putString(KEY_DEVICE_UID, freshUid)
      .putBoolean(KEY_GUEST_BYPASS, true)
      .putString(KEY_DRIFTER_CALLSIGN, randomCallsign)
      .putString("${KEY_CALLSIGN}_$freshUid", randomCallsign)
      .putString("${KEY_SYNDICATE_TAG}_$freshUid", "RFT")
      .putString("${KEY_SYNDICATE_NAME}_$freshUid", "Rift Drifters")
      .putString("${KEY_ARMADA_NAME}_$freshUid", "")
      .putLong("${KEY_PVP_KILLS}_$freshUid", 0L)
      .putLong("${KEY_PVP_DEATHS}_$freshUid", 0L)
      .putLong("${KEY_PVP_BOUNTY_PEAK}_$freshUid", 100L)
      .putLong("${KEY_ALL_KILLS}_$freshUid", 0L)
      .putLong("${KEY_ALL_DEATHS}_$freshUid", 0L)
      .putLong("${KEY_ALL_BOUNTY_PEAK}_$freshUid", 100L)
      .putLong("${KEY_CONVERGENCES_WON}_$freshUid", 0L)
      .putLong("${KEY_HVT_ELIMINATIONS}_$freshUid", 0L)
      .putLong("${KEY_GREENS_COLLECTED}_$freshUid", 0L)
      .apply()
    return randomCallsign
  }

  fun getShortPilotTag(uid: String): String {
    val clean = uid.trim().ifEmpty { getOrCreatePermanentDeviceUid() }
    val alphabet = "0123456789ABCDEFGHJKLMNPQRSTUVWXYZ"
    var h = clean.hashCode().toLong() and 0xFFFFFFFFL
    if (h == 0L) h = 0x5A3C91L
    val sb = StringBuilder(6)
    for (i in 0 until 6) {
      val idx = ((h xor (i * 31L)) % alphabet.length).toInt().let { if (it < 0) -it else it }
      sb.append(alphabet[idx % alphabet.length])
      h = (h * 1664525L + 1013904223L) and 0xFFFFFFFFL
    }
    return "#RFT-$sb"
  }

  /**
   * Clears unscoped callsign and initial-choice markers when switching accounts or signing out so
   * another Google account on the same tablet never inherits a previous pilot's callsign.
   */
  fun clearUnscopedCallsignOnAccountSwitch() {
    prefs
      .edit()
      .remove(KEY_CALLSIGN)
      .remove(KEY_INITIAL_CALLSIGN_CHOSEN)
      .apply()
  }

  fun getCallsign(uid: String? = null): String {
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) {
      val drifterName =
        (if (!uid.isNullOrBlank()) prefs.getString(uidKey(KEY_CALLSIGN, uid), null) else null)
          ?: prefs.getString(KEY_DRIFTER_CALLSIGN, null)
      if (!drifterName.isNullOrBlank() && drifterName != "COMMANDER") return drifterName
      return generateRandomDrifterCallsign().also {
        val ed = prefs.edit().putString(KEY_DRIFTER_CALLSIGN, it)
        if (!uid.isNullOrBlank()) ed.putString(uidKey(KEY_CALLSIGN, uid), it)
        ed.apply()
      }
    }
    fun isChosenSwornName(s: String?): Boolean {
      if (s.isNullOrBlank()) return false
      val u = s.trim().uppercase(Locale.US)
      return u != "COMMANDER" && !u.startsWith("RFT-") && !u.startsWith("#RFT")
    }
    // Signed-in Sworn Pilot: strictly read uid-scoped callsign only (zero unscoped fallback or copy)
    if (!uid.isNullOrBlank()) {
      val perUid = prefs.getString(uidKey(KEY_CALLSIGN, uid), null)
      return perUid?.takeIf { isChosenSwornName(it) } ?: "COMMANDER"
    }
    val global = prefs.getString(KEY_CALLSIGN, null)
    return global?.takeIf { isChosenSwornName(it) } ?: "COMMANDER"
  }

  fun setCallsign(rawCallsign: String, uid: String? = null): String {
    val sanitizedRaw =
      rawCallsign
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(14)
    val cleaned =
      if (sanitizedRaw.isEmpty() || UgcModeration.containsProfanity(sanitizedRaw)) {
        if (isGuestBypassEnabled()) generateRandomDrifterCallsign() else "COMMANDER"
      } else {
        sanitizedRaw
      }
    val editor = prefs.edit()
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) {
      editor.putString(KEY_DRIFTER_CALLSIGN, cleaned)
      if (!uid.isNullOrBlank()) {
        editor.putString(uidKey(KEY_CALLSIGN, uid), cleaned)
      }
    } else if (!uid.isNullOrBlank()) {
      editor.putString(uidKey(KEY_CALLSIGN, uid), cleaned)
      editor.remove(KEY_CALLSIGN)
    } else {
      editor.putString(KEY_CALLSIGN, cleaned)
    }
    editor.apply()
    return cleaned
  }

  fun getCallsignChangeCount(uid: String? = null): Int =
    if (!uid.isNullOrBlank()) {
      prefs.getInt(uidKey(KEY_CALLSIGN_CHANGE_COUNT, uid), 0)
    } else {
      prefs.getInt(KEY_CALLSIGN_CHANGE_COUNT, 0)
    }

  fun incrementCallsignChangeCount(uid: String? = null) {
    val next = getCallsignChangeCount(uid) + 1
    val ed = prefs.edit()
    if (!uid.isNullOrBlank()) {
      ed.putInt(uidKey(KEY_CALLSIGN_CHANGE_COUNT, uid), next)
    } else {
      ed.putInt(KEY_CALLSIGN_CHANGE_COUNT, next)
    }
    ed.apply()
  }

  fun hasChosenInitialCallsign(uid: String? = null): Boolean {
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) return false
    val explicitChosen =
      if (!uid.isNullOrBlank()) {
        prefs.getBoolean(uidKey(KEY_INITIAL_CALLSIGN_CHOSEN, uid), false)
      } else {
        prefs.getBoolean(KEY_INITIAL_CALLSIGN_CHOSEN, false)
      }
    if (explicitChosen) return true
    val existing = getCallsign(uid)
    val upper = existing.trim().uppercase(Locale.US)
    if (upper.isNotBlank() && upper != "COMMANDER" && !upper.startsWith("RFT-") && !upper.startsWith("#RFT")) {
      setHasChosenInitialCallsign(true, uid)
      return true
    }
    return false
  }

  fun setHasChosenInitialCallsign(chosen: Boolean, uid: String? = null) {
    val editor = prefs.edit()
    if (!uid.isNullOrBlank()) {
      editor.putBoolean(uidKey(KEY_INITIAL_CALLSIGN_CHOSEN, uid), chosen)
      editor.remove(KEY_INITIAL_CALLSIGN_CHOSEN)
    } else {
      editor.putBoolean(KEY_INITIAL_CALLSIGN_CHOSEN, chosen)
    }
    editor.apply()
  }

  /**
   * Changes a Sworn Pilot's callsign:
   * - 1st change (`getCallsignChangeCount(uid) == 0`) is FREE (0 Rift Shards).
   * - Subsequent changes cost 250 Rift Shards.
   * Returns Triple(success, resultCallsignOrErrorMessage, updatedShards).
   */
  fun changeSwornPilotCallsign(
    newCallsign: String,
    currentShards: Long,
    uid: String? = null,
  ): Triple<Boolean, String, Long> {
    if (isGuestBypassEnabled()) {
      return Triple(false, "Drifters use temporary [RFT] callsigns. Sign in to claim a permanent name.", currentShards)
    }
    val sanitized =
      newCallsign
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(14)
    if (sanitized.length < 3) {
      return Triple(false, "Callsign must be 3 to 14 characters.", currentShards)
    }
    if (UgcModeration.containsProfanity(sanitized)) {
      return Triple(false, "Callsign contains blocked words.", currentShards)
    }
    val currentName = getCallsign(uid)
    if (sanitized.equals(currentName, ignoreCase = true) && hasChosenInitialCallsign(uid)) {
      return Triple(true, sanitized, currentShards)
    }
    val changeCount = getCallsignChangeCount(uid)
    val cost = if (changeCount == 0) 0L else 50L
    if (currentShards < cost) {
      return Triple(false, "Need 50 Rift Shards to change callsign.", currentShards)
    }
    val nextShards = (currentShards - cost).coerceAtLeast(0L)
    if (cost > 0L) {
      setRiftShards(nextShards, uid)
    }
    val saved = setCallsign(sanitized, uid)
    incrementCallsignChangeCount(uid)
    setHasChosenInitialCallsign(true, uid)
    return Triple(true, saved, nextShards)
  }

  fun sanitizeSyndicateTag(raw: String): String {
    val cleanedFull =
      raw
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
    if (cleanedFull.isEmpty() || cleanedFull in NON_PLAYER_SYNDICATE_TAGS) {
      return ""
    }
    val trimmed = cleanedFull.take(3)
    return if (trimmed in NON_PLAYER_SYNDICATE_TAGS) "" else trimmed
  }

  fun isGhostSyndicateName(rawName: String): Boolean {
    val clean = rawName.trim()
    if (clean.isEmpty()) return true
    return clean.equals("Rift Drifters", ignoreCase = true) ||
      clean.equals("Guest Tracking Framework", ignoreCase = true) ||
      clean.equals("GUE Syndicate", ignoreCase = true) ||
      clean.equals("GUES Syndicate", ignoreCase = true) ||
      clean.equals("NOV Syndicate", ignoreCase = true) ||
      clean.equals("NOVA VANGUARD", ignoreCase = true) ||
      clean.contains("Kestrel", ignoreCase = true) ||
      clean.contains("Aurelia", ignoreCase = true) ||
      clean.contains("Vortex", ignoreCase = true) ||
      clean.contains("Rustweld", ignoreCase = true)
  }

  fun isHumanFoundedSyndicateRecord(syn: SyndicateInfo): Boolean {
    if (!syn.isCustom) return false
    if (!syn.isRealPlayerFoundedSyndicate()) return false
    val cleanTag = sanitizeSyndicateTag(syn.tag)
    if (cleanTag.length !in 1..3 || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return false
    val cleanOwner = syn.ownerId.trim()
    if (
      cleanOwner.isEmpty() ||
        cleanOwner.startsWith("dev_", ignoreCase = true) ||
        cleanOwner.startsWith("drifter_", ignoreCase = true) ||
        cleanOwner.startsWith("guest_", ignoreCase = true) ||
        cleanOwner.startsWith("bot_", ignoreCase = true)
    ) {
      return false
    }
    if (isGhostSyndicateName(syn.name)) return false
    return true
  }

  fun getSyndicateTag(uid: String? = null): String {
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) return "RFT"
    val fallbackTag = if (canUseLegacyUnscopedFallback(uid)) (prefs.getString(KEY_SYNDICATE_TAG, "") ?: "") else ""
    val fallbackName = if (canUseLegacyUnscopedFallback(uid)) (prefs.getString(KEY_SYNDICATE_NAME, "") ?: "") else ""
    val raw = (prefs.getString(uidKey(KEY_SYNDICATE_TAG, uid), fallbackTag) ?: "").trim().uppercase(Locale.US)
    val rawName = (prefs.getString(uidKey(KEY_SYNDICATE_NAME, uid), fallbackName) ?: "").trim()
    val clean = sanitizeSyndicateTag(raw)
    if (clean.isEmpty() || raw in NON_PLAYER_SYNDICATE_TAGS || isGhostSyndicateName(rawName)) {
      if (raw.isNotEmpty() || (rawName.isNotEmpty() && !rawName.equals("Unaffiliated", ignoreCase = true))) {
        val ed =
          prefs
            .edit()
            .putString(uidKey(KEY_SYNDICATE_TAG, uid), "")
            .putString(uidKey(KEY_SYNDICATE_NAME, uid), "Unaffiliated")
        if (canUseLegacyUnscopedFallback(uid)) {
          ed.putString(KEY_SYNDICATE_TAG, "").putString(KEY_SYNDICATE_NAME, "Unaffiliated")
        }
        ed.apply()
      }
      return ""
    }
    return clean
  }

  fun getSyndicateName(uid: String? = null): String {
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) return "Rift Drifters"
    val tag = getSyndicateTag(uid)
    if (tag.isBlank()) return "Unaffiliated"
    val fallbackName =
      if (canUseLegacyUnscopedFallback(uid)) (prefs.getString(KEY_SYNDICATE_NAME, "Unaffiliated") ?: "Unaffiliated")
      else "Unaffiliated"
    val raw = (prefs.getString(uidKey(KEY_SYNDICATE_NAME, uid), fallbackName) ?: "Unaffiliated").trim()
    return if (isGhostSyndicateName(raw)) {
      val ed =
        prefs
          .edit()
          .putString(uidKey(KEY_SYNDICATE_TAG, uid), "")
          .putString(uidKey(KEY_SYNDICATE_NAME, uid), "Unaffiliated")
      if (canUseLegacyUnscopedFallback(uid)) {
        ed.putString(KEY_SYNDICATE_TAG, "").putString(KEY_SYNDICATE_NAME, "Unaffiliated")
      }
      ed.apply()
      "Unaffiliated"
    } else {
      raw
    }
  }

  fun hasExplicitSyndicateDecision(uid: String? = null): Boolean =
    prefs.contains(uidKey(KEY_SYNDICATE_TAG, uid)) ||
      (canUseLegacyUnscopedFallback(uid) && prefs.contains(KEY_SYNDICATE_TAG))

  fun getSyndicateLockUntilMs(uid: String? = null): Long {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_SYNDICATE_LOCK_UNTIL_MS, 0L) else 0L
    return prefs.getLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), fallback)
  }

  fun getRemainingSyndicateLockDays(nowMs: Long = System.currentTimeMillis(), uid: String? = null): Int {
    val lockUntil = getSyndicateLockUntilMs(uid)
    if (lockUntil <= nowMs) return 0
    val diffMs = lockUntil - nowMs
    return ceil(diffMs.toDouble() / (24.0 * 3600.0 * 1000.0)).toInt()
  }

  fun getRemainingSyndicateLockFormatted(nowMs: Long = System.currentTimeMillis(), uid: String? = null): String {
    val lockUntil = getSyndicateLockUntilMs(uid)
    if (lockUntil <= nowMs) return "00d 00h"
    val diffMs = lockUntil - nowMs
    val totalHours = ceil(diffMs.toDouble() / (3600.0 * 1000.0)).toInt()
    val days = totalHours / 24
    val hours = totalHours % 24
    return String.format(Locale.US, "%02dd %02dh", days, hours)
  }

  fun joinOfficialSyndicate(
    tag: String,
    name: String,
    apply15DayLock: Boolean = true,
    role: String = "Pilot",
    uid: String? = null,
  ): Boolean {
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) return false
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || isGhostSyndicateName(name)) {
      return false
    }
    if (apply15DayLock && getRemainingSyndicateLockDays(uid = uid) > 0) {
      return false
    }
    val now = System.currentTimeMillis()
    val cleanName = name.trim().take(28).ifEmpty { "$cleanTag Syndicate" }
    val lockUntil =
      if (apply15DayLock) {
        now + FIFTEEN_DAYS_MS
      } else {
        getSyndicateLockUntilMs(uid)
      }
    val ed =
      prefs
        .edit()
        .putString(uidKey(KEY_SYNDICATE_TAG, uid), cleanTag)
        .putString(uidKey(KEY_SYNDICATE_NAME, uid), cleanName)
        .putLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), lockUntil)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed
        .putString(KEY_SYNDICATE_TAG, cleanTag)
        .putString(KEY_SYNDICATE_NAME, cleanName)
        .putLong(KEY_SYNDICATE_LOCK_UNTIL_MS, lockUntil)
    }
    ed.apply()
    if (apply15DayLock) {
      touchProgUpdatedAtMs(uid, now)
    }
    appendSyndicateServiceTransition(
      newTag = cleanTag,
      newName = cleanName,
      newRole = role,
      nowMs = now,
      uid = uid,
    )
    return true
  }

  fun leaveSyndicate(uid: String? = null): Boolean {
    if (getRemainingSyndicateLockDays(uid = uid) > 0) {
      return false
    }
    val now = System.currentTimeMillis()
    val lockUntil = now + FIFTEEN_DAYS_MS
    val ed =
      prefs
        .edit()
        .putString(uidKey(KEY_SYNDICATE_TAG, uid), "")
        .putString(uidKey(KEY_SYNDICATE_NAME, uid), "Unaffiliated")
        .putLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), lockUntil)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed
        .putString(KEY_SYNDICATE_TAG, "")
        .putString(KEY_SYNDICATE_NAME, "Unaffiliated")
        .putLong(KEY_SYNDICATE_LOCK_UNTIL_MS, lockUntil)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid, now)
    appendSyndicateServiceTransition(
      newTag = "UNAFFILIATED",
      newName = "Unaffiliated",
      newRole = "Pilot",
      nowMs = now,
      uid = uid,
    )
    return true
  }

  fun getCameraZoom(): Float {
    val fallback = prefs.getFloat(KEY_CAMERA_ZOOM, 1.0f)
    return userSettingsPrefs.getFloat(KEY_CAMERA_ZOOM, fallback).coerceIn(0.5f, 1.5f)
  }

  fun setCameraZoom(zoom: Float) {
    val clamped = zoom.coerceIn(0.5f, 1.5f)
    userSettingsPrefs.edit().putFloat(KEY_CAMERA_ZOOM, clamped).apply()
  }

  // Active Named Squadron (SOLO = "", or up-to-14-char Squadron tag e.g. "ASTRAL_FLEET")
  fun getActiveArmadaName(uid: String? = null): String {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_ARMADA_NAME, "") ?: "" else ""
    return prefs.getString(uidKey(KEY_ARMADA_NAME, uid), fallback) ?: ""
  }

  fun setActiveArmadaName(armadaName: String, uid: String? = null) {
    val rawClean = armadaName.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
    val clean = if (UgcModeration.containsProfanity(rawClean)) "APEX_5" else rawClean
    val ed = prefs.edit().putString(uidKey(KEY_ARMADA_NAME, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_ARMADA_NAME, clean)
    }
    ed.apply()
  }

  fun getMySyndicateRoster(
    currentUid: String,
    callsign: String,
    shipId: Int,
    bounty: Long,
    kills: Long,
  ): List<SyndicateMemberEntry> {
    val scopedUid = currentUid.ifBlank { null }
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(scopedUid)) return emptyList()
    val tag = getSyndicateTag(scopedUid)
    if (tag.uppercase(Locale.US) in NON_PLAYER_SYNDICATE_TAGS) {
      return emptyList()
    }
    val officers = getSyndicateOfficers(tag)
    val isFounder =
      getAllSyndicates().any {
        it.tag.equals(tag, ignoreCase = true) &&
          (it.ownerId.isBlank() || it.ownerId == currentUid)
      } || getSyndicateServiceHistory(scopedUid).lastOrNull { it.isActive }?.role?.contains("Founder", ignoreCase = true) == true
    val localRole =
      when {
        isFounder -> "Leader"
        officers.any { it.equals(callsign, ignoreCase = true) } -> "Officer"
        else -> "Pilot"
      }
    val localEntry =
      SyndicateMemberEntry(
        uid = currentUid,
        callsign = callsign,
        tag = tag,
        shipId = shipId,
        shipName = cleanShipNameForId(shipId),
        role = localRole,
        bountyContribution = bounty.coerceAtLeast(getAllTimeBountyPeak(scopedUid)),
        kills = kills,
        isOnline = true,
        isLocalPlayer = true,
      )
    val ownerUid =
      getAllSyndicates().firstOrNull { it.tag.equals(tag, ignoreCase = true) }?.ownerId.orEmpty()
    val kickedMembers = getKickedSyndicateMembers(tag)
    val realSyndicateFriends =
      getFriendsList(scopedUid)
        .filter {
          it.syndicateTag.equals(tag, ignoreCase = true) &&
            !it.callsign.equals(callsign, ignoreCase = true) &&
            kickedMembers.none { kicked -> kicked.equals(it.callsign, ignoreCase = true) }
        }
        .map { friend ->
          val friendRole =
            when {
              ownerUid.isNotBlank() && friend.uid == ownerUid -> "Leader"
              officers.any { it.equals(friend.callsign, ignoreCase = true) } -> "Officer"
              else -> "Pilot"
            }
          SyndicateMemberEntry(
            uid = friend.uid,
            callsign = friend.callsign,
            tag = tag,
            shipId = friend.shipId,
            shipName = cleanShipNameForId(friend.shipId),
            role = friendRole,
            bountyContribution = friend.bounty.toLong(),
            kills = 0L,
            isOnline = friend.isOnline,
            isLocalPlayer = false,
          )
        }
    return listOf(localEntry) + realSyndicateFriends
  }

  fun getSyndicateMembers(
    currentUid: String,
    callsign: String,
    shipId: Int,
    bounty: Long,
    kills: Long,
  ): List<SyndicateMemberEntry> =
    getMySyndicateRoster(currentUid, callsign, shipId, bounty, kills)

  fun getPreferredShipId(uid: String? = null): Int {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_SHIP_ID, 1) else 1
    return prefs.getInt(uidKey(KEY_SHIP_ID, uid), fallback).coerceIn(1, 10)
  }

  fun setPreferredShipId(shipId: Int, uid: String? = null) {
    val clamped = shipId.coerceIn(1, 10)
    val ed = prefs.edit().putInt(uidKey(KEY_SHIP_ID, uid), clamped)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_SHIP_ID, clamped)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun getLastShipId(uid: String? = null): Int = getPreferredShipId(uid)

  fun setLastShipId(shipId: Int, uid: String? = null) = setPreferredShipId(shipId, uid)

  /**
   * Always-NEXUS Boot Law:
   * Cold boot and post-auth entry always open straight into unjoined NEXUS CORE.
   */
  fun getBootToNexusHub(): Boolean = true

  fun setBootToNexusHub(@Suppress("UNUSED_PARAMETER") enabled: Boolean) {
    prefs.edit().putBoolean(KEY_BOOT_TO_NEXUS_HUB, true).apply()
    userSettingsPrefs.edit().putBoolean(KEY_BOOT_TO_NEXUS_HUB, true).apply()
  }

  fun getSfxEnabled(): Boolean = userSettingsPrefs.getBoolean(KEY_SFX_ENABLED, true)

  fun setSfxEnabled(enabled: Boolean) {
    userSettingsPrefs.edit().putBoolean(KEY_SFX_ENABLED, enabled).apply()
  }

  fun getMusicEnabled(): Boolean {
    val fallback = prefs.getBoolean(KEY_MUSIC_ENABLED, true)
    return userSettingsPrefs.getBoolean(KEY_MUSIC_ENABLED, fallback)
  }

  fun setMusicEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
    userSettingsPrefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
  }

  fun getMusicBpm(): Int =
    userSettingsPrefs.getInt(KEY_MUSIC_BPM, 118).coerceIn(60, 180)

  fun setMusicBpm(bpm: Int) {
    userSettingsPrefs.edit().putInt(KEY_MUSIC_BPM, bpm.coerceIn(60, 180)).apply()
  }

  fun getMusicVolume(): Float =
    userSettingsPrefs.getFloat(KEY_MUSIC_VOLUME, 0.70f).coerceIn(0f, 1f)

  fun setMusicVolume(vol: Float) {
    userSettingsPrefs.edit().putFloat(KEY_MUSIC_VOLUME, vol.coerceIn(0f, 1f)).apply()
  }

  fun getSfxVolume(): Float =
    userSettingsPrefs.getFloat(KEY_SFX_VOLUME, 0.85f).coerceIn(0f, 1f)

  fun setSfxVolume(vol: Float) {
    userSettingsPrefs.edit().putFloat(KEY_SFX_VOLUME, vol.coerceIn(0f, 1f)).apply()
  }

  fun getMusicArchetypeId(): String =
    (userSettingsPrefs.getString(KEY_MUSIC_ARCHETYPE_ID, "DARK_SYNTHWAVE") ?: "DARK_SYNTHWAVE")
      .trim()
      .ifEmpty { "DARK_SYNTHWAVE" }

  fun setMusicArchetypeId(id: String) {
    val clean = id.trim().uppercase(Locale.US).ifEmpty { "DARK_SYNTHWAVE" }
    userSettingsPrefs.edit().putString(KEY_MUSIC_ARCHETYPE_ID, clean).apply()
  }

  fun getMusicForgePrompt(): String =
    userSettingsPrefs.getString(KEY_MUSIC_FORGE_PROMPT, "") ?: ""

  fun setMusicForgePrompt(prompt: String) {
    userSettingsPrefs.edit().putString(KEY_MUSIC_FORGE_PROMPT, prompt.trim().take(180)).apply()
  }

  /**
   * Best Ship Calculator:
   * Returns the ship ID (1..10) with the highest earned per-ship Resonance,
   * tie-breaking with PvP/All-Time Peak Snapshots and fallbackShipId (1..10).
   */
  fun getBestShipId(uid: String? = null, fallbackShipId: Int = getLastShipId()): Int {
    ensureShipResonancesMigrated(uid)
    var topShipId = -1
    var topShipRes = 0
    for (id in 1..10) {
      val res = getShipResonanceRaw(id, uid)
      if (res > topShipRes) {
        topShipRes = res
        topShipId = id
      }
    }
    if (topShipId in 1..10 && topShipRes > 0) {
      return topShipId
    }
    val pvpSnap = getPvpPeakBountySnapshot(uid)
    val allSnap = getAllTimePeakBountySnapshot(uid)
    val bestSnap =
      when {
        pvpSnap != null && allSnap != null ->
          if (pvpSnap.bountyReached >= allSnap.bountyReached) pvpSnap else allSnap
        pvpSnap != null -> pvpSnap
        allSnap != null -> allSnap
        else -> null
      }
    val resolvedId = bestSnap?.shipId?.takeIf { it in 1..10 } ?: fallbackShipId.takeIf { it in 1..10 } ?: getLastShipId()
    return resolvedId.coerceIn(1, 10)
  }

  fun getPreferredMode(): String = prefs.getString(KEY_MODE, "SECTOR_CONVERGENCE") ?: "SECTOR_CONVERGENCE"

  fun setPreferredMode(mode: String) {
    val clean = mode.trim().uppercase(Locale.US).ifEmpty { "SECTOR_CONVERGENCE" }
    prefs.edit().putString(KEY_MODE, clean).apply()
  }

  fun getPvpKills(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_PVP_KILLS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_PVP_KILLS, 0L) else 0L)

  fun getPvpDeaths(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_PVP_DEATHS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_PVP_DEATHS, 0L) else 0L)

  fun getPvpBountyPeak(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_PVP_BOUNTY_PEAK, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_PVP_BOUNTY_PEAK, 100L) else 100L)

  fun getAllTimeKills(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_ALL_KILLS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_ALL_KILLS, 0L) else 0L)

  fun getAllTimeDeaths(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_ALL_DEATHS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_ALL_DEATHS, 0L) else 0L)

  fun getAllTimeBountyPeak(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_ALL_BOUNTY_PEAK, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_ALL_BOUNTY_PEAK, 100L) else 100L)

  fun getConvergencesWon(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_CONVERGENCES_WON, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_CONVERGENCES_WON, 0L) else 0L)

  fun getPublicGameWins(uid: String? = null): Long = getConvergencesWon(uid)

  fun getHvtEliminations(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_HVT_ELIMINATIONS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_HVT_ELIMINATIONS, 0L) else 0L)

  fun getGreensCollected(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_GREENS_COLLECTED, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_GREENS_COLLECTED, 0L) else 0L)

  // 5 XP Earning Sources & Pilot Level Progression (Levels 1..100) persisted per UID
  private fun uidKey(baseKey: String, uid: String? = null): String {
    val activeUid = uid?.takeIf { it.isNotBlank() } ?: getOrCreatePermanentDeviceUid()
    return "${baseKey}_$activeUid"
  }

  fun getXpFromBuffs(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_XP_BUFFS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_XP_BUFFS, 0L) else 0L)

  fun getXpFromDamage(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_XP_DAMAGE, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_XP_DAMAGE, 0L) else 0L)

  fun getXpFromAccuracy(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_XP_ACCURACY, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_XP_ACCURACY, 0L) else 0L)

  fun getXpFromBountyEarned(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_XP_BOUNTY_EARNED, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_XP_BOUNTY_EARNED, 0L) else 0L)

  fun getXpFromBountyKilled(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_XP_BOUNTY_KILLED, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_XP_BOUNTY_KILLED, 0L) else 0L)

  fun getCombatXp(uid: String? = null): Long = getXpFromDamage(uid)

  fun getSurvivalXp(uid: String? = null): Long = getXpFromBountyEarned(uid)

  fun getObjectiveXp(uid: String? = null): Long = getXpFromBountyKilled(uid)

  fun getSupportCratesXp(uid: String? = null): Long = getXpFromBuffs(uid)

  fun getDailyDirectivesXp(uid: String? = null): Long = getXpFromAccuracy(uid)

  @Suppress("UNUSED_PARAMETER")
  fun awardDailyDirectivesXp(amount: Long, uid: String? = null) {
    // Progression uses Live Resonance & Daily Directives; legacy XP accumulation is disabled.
  }

  fun getMatchesPlayed(uid: String? = null): Long {
    val raw = prefs.getLong(uidKey(KEY_MATCHES_PLAYED, uid), 0L).coerceAtLeast(0L)
    val wins = getConvergencesWon(uid)
    val losses = prefs.getLong(uidKey(KEY_MATCHES_LOST, uid), 0L).coerceAtLeast(0L)
    return kotlin.math.max(raw, wins + losses)
  }

  fun getMatchesLost(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_MATCHES_LOST, uid), 0L).coerceAtLeast(0L)

  fun getCareerAssists(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_CAREER_ASSISTS, uid), 0L).coerceAtLeast(0L)

  fun getCareerShotsFired(uid: String? = null): Long {
    val raw = prefs.getLong(uidKey(KEY_CAREER_SHOTS_FIRED, uid), 0L).coerceAtLeast(0L)
    val snapFired = (getAllTimePeakBountySnapshot(uid)?.shotsFired ?: 0).toLong().coerceAtLeast(0L)
    return kotlin.math.max(raw, snapFired)
  }

  fun getCareerShotsHit(uid: String? = null): Long {
    val raw = prefs.getLong(uidKey(KEY_CAREER_SHOTS_HIT, uid), 0L).coerceAtLeast(0L)
    val snapHit = (getAllTimePeakBountySnapshot(uid)?.shotsHit ?: 0).toLong().coerceAtLeast(0L)
    return kotlin.math.max(raw, snapHit).coerceAtMost(getCareerShotsFired(uid))
  }

  fun getRiftCaptures(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_RIFT_CAPTURES, uid), 0L).coerceAtLeast(0L)

  fun recordExtraCareerCounters(
    addMatchesPlayed: Long = 0L,
    addMatchesLost: Long = 0L,
    addAssists: Long = 0L,
    addShotsFired: Long = 0L,
    addShotsHit: Long = 0L,
    addRiftCaptures: Long = 0L,
    uid: String? = null,
  ) {
    val nextPlayed = (getMatchesPlayed(uid) + addMatchesPlayed.coerceAtLeast(0L)).coerceAtLeast(0L)
    val nextLost = (getMatchesLost(uid) + addMatchesLost.coerceAtLeast(0L)).coerceAtLeast(0L)
    val nextAssists = (getCareerAssists(uid) + addAssists.coerceAtLeast(0L)).coerceAtLeast(0L)
    val nextFired = (getCareerShotsFired(uid) + addShotsFired.coerceAtLeast(0L)).coerceAtLeast(0L)
    val nextHit = (getCareerShotsHit(uid) + addShotsHit.coerceAtLeast(0L)).coerceIn(0L, nextFired)
    val nextCaps = (getRiftCaptures(uid) + addRiftCaptures.coerceAtLeast(0L)).coerceAtLeast(0L)
    prefs
      .edit()
      .putLong(uidKey(KEY_MATCHES_PLAYED, uid), kotlin.math.max(nextPlayed, getConvergencesWon(uid) + nextLost))
      .putLong(uidKey(KEY_MATCHES_LOST, uid), nextLost)
      .putLong(uidKey(KEY_CAREER_ASSISTS, uid), nextAssists)
      .putLong(uidKey(KEY_CAREER_SHOTS_FIRED, uid), nextFired)
      .putLong(uidKey(KEY_CAREER_SHOTS_HIT, uid), nextHit)
      .putLong(uidKey(KEY_RIFT_CAPTURES, uid), nextCaps)
      .apply()
  }

  fun getPilotCareerStatsSummary(uid: String? = null): PilotCareerStatsSummary {
    val totalXp = getTotalXp(uid)
    val level = computeLevelFromTotalXp(totalXp)
    val (intoLvl, spanLvl, fracLvl) = getXpProgressInLevel(totalXp)
    val wins = getConvergencesWon(uid)
    val losses = getMatchesLost(uid)
    val played = kotlin.math.max(getMatchesPlayed(uid), wins + losses)
    val winPct = if (played > 0L) ((wins.toDouble() / played.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0
    val rawFired = getCareerShotsFired(uid)
    val rawHit = getCareerShotsHit(uid)
    val elims = getAllTimeKills(uid)
    val deaths = getAllTimeDeaths(uid)
    val hasAnyCareerActivity = played > 0L || elims > 0L || deaths > 0L || totalXp > 0L
    val fired = if (rawFired <= 0L || !hasAnyCareerActivity) 0L else rawFired
    val hit = if (fired <= 0L) 0L else rawHit.coerceIn(0L, fired)
    val accPct = if (fired > 0L) ((hit.toDouble() / fired.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0
    return PilotCareerStatsSummary(
      pilotLevel = level,
      totalXp = totalXp,
      xpIntoLevel = intoLvl,
      xpSpanForLevel = spanLvl,
      levelProgressFraction = fracLvl,
      combatXp = getCombatXp(uid),
      survivalXp = getSurvivalXp(uid),
      objectiveXp = getObjectiveXp(uid),
      supportCratesXp = getSupportCratesXp(uid),
      dailyDirectivesXp = getDailyDirectivesXp(uid),
      matchesPlayed = played,
      wins = wins,
      losses = losses,
      winPercent = winPct,
      eliminations = getAllTimeKills(uid),
      deaths = getAllTimeDeaths(uid),
      assists = getCareerAssists(uid),
      shotsFired = fired,
      shotsHit = hit,
      accuracyPercent = accPct,
      cratePickups = getGreensCollected(uid),
      riftCaptures = getRiftCaptures(uid),
    )
  }

  fun getTotalXp(uid: String? = null): Long =
    getXpFromBuffs(uid) +
      getXpFromDamage(uid) +
      getXpFromAccuracy(uid) +
      getXpFromBountyEarned(uid) +
      getXpFromBountyKilled(uid)

  fun getPilotLevel(uid: String? = null): Int =
    computeLevelFromTotalXp(getTotalXp(uid))

  @Suppress("UNUSED_PARAMETER")
  fun getCustomizationPointsTotal(uid: String? = null): Int = 100

  fun getSpentCustomizationPoints(uid: String? = null): Int {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_SPENT_CUSTOM_POINTS, 0) else 0
    return prefs.getInt(uidKey(KEY_SPENT_CUSTOM_POINTS, uid), fallback)
      .coerceIn(0, getCustomizationPointsTotal(uid))
  }

  fun setSpentCustomizationPoints(points: Int, uid: String? = null) {
    val clamped = points.coerceIn(0, 100)
    val ed = prefs.edit().putInt(uidKey(KEY_SPENT_CUSTOM_POINTS, uid), clamped)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_SPENT_CUSTOM_POINTS, clamped)
    }
    ed.apply()
  }

  fun getRiftShards(uid: String? = null): Long {
    val defaultSeed = RiftBillingManager.effectiveShardBalance(30L)
    val scopedKey = uidKey(KEY_RIFT_SHARDS, uid)
    if (!uid.isNullOrBlank() && prefs.contains(scopedKey)) {
      return prefs.getLong(scopedKey, defaultSeed)
    }
    if (canUseLegacyUnscopedFallback(uid) && prefs.contains(KEY_RIFT_SHARDS)) {
      return prefs.getLong(KEY_RIFT_SHARDS, defaultSeed)
    }
    return defaultSeed
  }

  fun setRiftShards(shards: Long, uid: String? = null) {
    val clean = shards.coerceAtLeast(0L)
    val ed = prefs.edit().putLong(uidKey(KEY_RIFT_SHARDS, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putLong(KEY_RIFT_SHARDS, clean)
    }
    ed.apply()
  }

  fun getHighestMilestoneLevelClaimed(uid: String? = null): Int {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_HIGHEST_MILESTONE_LVL, 0) else 0
    return prefs.getInt(uidKey(KEY_HIGHEST_MILESTONE_LVL, uid), fallback)
  }

  fun getUnlockedExtraSlots(uid: String? = null): Int {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_UNLOCKED_EXTRA_SLOTS, 0) else 0
    return prefs.getInt(uidKey(KEY_UNLOCKED_EXTRA_SLOTS, uid), fallback)
  }

  fun setUnlockedExtraSlots(slots: Int, uid: String? = null) {
    val clean = slots.coerceAtLeast(0)
    val ed = prefs.edit().putInt(uidKey(KEY_UNLOCKED_EXTRA_SLOTS, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_UNLOCKED_EXTRA_SLOTS, clean)
    }
    ed.apply()
  }

  fun getAiShipDesignTokens(uid: String? = null): Int {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_AI_DESIGN_TOKENS, 0) else 0
    return prefs.getInt(uidKey(KEY_AI_DESIGN_TOKENS, uid), fallback)
  }

  fun setAiShipDesignTokens(tokens: Int, uid: String? = null) {
    val clean = tokens.coerceAtLeast(0)
    val ed = prefs.edit().putInt(uidKey(KEY_AI_DESIGN_TOKENS, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_AI_DESIGN_TOKENS, clean)
    }
    ed.apply()
  }

  // Custom Modular Ship Loadout Slots (Frame A through Frame E) with seamless legacy migration
  fun normalizeCustomSlotId(rawSlotId: String?): String =
    when (rawSlotId?.trim()?.uppercase(Locale.US)) {
      "FRAME B", "9B", "B" -> "Frame B"
      "FRAME C", "9C", "C" -> "Frame C"
      "FRAME D", "9D", "D" -> "Frame D"
      "FRAME E", "9E", "E" -> "Frame E"
      else -> "Frame A"
    }

  private fun legacySlotKeySuffix(cleanSlotId: String): String =
    when (cleanSlotId) {
      "Frame B" -> "9B"
      "Frame C" -> "9C"
      "Frame D" -> "9D"
      "Frame E" -> "9E"
      else -> "9A"
    }

  private fun isPersistedUnlockFlag(baseKey: String, uid: String?): Boolean {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getBoolean(baseKey, false) else false
    return if (!uid.isNullOrBlank()) {
      prefs.getBoolean(uidKey(baseKey, uid), fallback)
    } else {
      fallback
    }
  }

  fun getActiveCustomSlotId(uid: String? = null): String {
    val fallback =
      if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_ACTIVE_CUSTOM_SLOT_ID, "Frame A")
      else "Frame A"
    val raw =
      (if (!uid.isNullOrBlank()) prefs.getString(uidKey(KEY_ACTIVE_CUSTOM_SLOT_ID, uid), fallback) else fallback)
        ?: "Frame A"
    val clean = normalizeCustomSlotId(raw)
    return if (isCustomSlotUnlocked(clean, uid)) clean else "Frame A"
  }

  fun setActiveCustomSlotId(slotId: String, uid: String? = null) {
    val requested = normalizeCustomSlotId(slotId)
    val clean = if (isCustomSlotUnlocked(requested, uid)) requested else "Frame A"
    val ed = prefs.edit().putString(uidKey(KEY_ACTIVE_CUSTOM_SLOT_ID, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_ACTIVE_CUSTOM_SLOT_ID, clean)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun isCustomSlotUnlocked(slotId: String, uid: String? = null): Boolean {
    val norm = normalizeCustomSlotId(slotId)
    if (norm == "Frame A") return true
    val gate = com.example.engine.RiftProgressionCatalog.getFrameSlotGate(norm)
    return when (norm) {
      "Frame B" ->
        isPersistedUnlockFlag(KEY_SLOT_B_UNLOCKED, uid) ||
          isPersistedUnlockFlag("cosmetic_unlocked_FRAME_SLOT_PURCHASE_2", uid)
      "Frame C",
      "Frame D",
      "Frame E" -> getLiveResonance(uid) >= gate.freeAtResonance
      else -> false
    }
  }

  fun setCustomSlotUnlocked(slotId: String, unlocked: Boolean, uid: String? = null) {
    val norm = normalizeCustomSlotId(slotId)
    if (norm != "Frame B") return
    val ed =
      prefs
        .edit()
        .putBoolean(uidKey(KEY_SLOT_B_UNLOCKED, uid), unlocked)
        .putBoolean(uidKey("cosmetic_unlocked_FRAME_SLOT_PURCHASE_2", uid), unlocked)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed
        .putBoolean(KEY_SLOT_B_UNLOCKED, unlocked)
        .putBoolean("cosmetic_unlocked_FRAME_SLOT_PURCHASE_2", unlocked)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun getCustomShipSlot(slotId: String, uid: String? = null): com.example.engine.CustomShipLoadoutSlot {
    val cleanId = normalizeCustomSlotId(slotId)
    val baseKey = "${KEY_CUSTOM_SLOT_PREFIX}_$cleanId"
    val legacyBaseKey = "${KEY_CUSTOM_SLOT_PREFIX}_${legacySlotKeySuffix(cleanId)}"
    val allowLegacy = canUseLegacyUnscopedFallback(uid)
    val fallbackBase = if (allowLegacy) prefs.getString(baseKey, null) else null
    val fallbackLegacy = if (allowLegacy) prefs.getString(legacyBaseKey, null) else null
    val raw =
      prefs.getString(uidKey(baseKey, uid), fallbackBase)
        ?: prefs.getString(uidKey(legacyBaseKey, uid), fallbackLegacy)
    return com.example.engine.CustomShipLoadoutSlot.fromJsonString(raw, cleanId)
  }

  fun saveCustomShipSlot(slot: com.example.engine.CustomShipLoadoutSlot, uid: String? = null) {
    val cleanId = normalizeCustomSlotId(slot.slotId)
    val normalizedSlot = slot.copy(slotId = cleanId)
    val baseKey = "${KEY_CUSTOM_SLOT_PREFIX}_$cleanId"
    val json = normalizedSlot.toJsonString()
    val ed = prefs.edit().putString(uidKey(baseKey, uid), json)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(baseKey, json)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun savePilotProgression(
    uid: String? = null,
    xpFromBuffs: Long,
    xpFromDamage: Long,
    xpFromAccuracy: Long,
    xpFromBountyEarned: Long,
    xpFromBountyKilled: Long,
    riftShards: Long,
    highestMilestoneLevelClaimed: Int,
  ) {
    val cleanShards = riftShards.coerceAtLeast(0L)
    val nextBuffs = kotlin.math.max(getXpFromBuffs(uid), xpFromBuffs)
    val nextDmg = kotlin.math.max(getXpFromDamage(uid), xpFromDamage)
    val nextAcc = kotlin.math.max(getXpFromAccuracy(uid), xpFromAccuracy)
    val nextEarned = kotlin.math.max(getXpFromBountyEarned(uid), xpFromBountyEarned)
    val nextKilled = kotlin.math.max(getXpFromBountyKilled(uid), xpFromBountyKilled)
    val nextMilestone = kotlin.math.max(getHighestMilestoneLevelClaimed(uid), highestMilestoneLevelClaimed)
    val ed =
      prefs
        .edit()
        .putLong(uidKey(KEY_XP_BUFFS, uid), nextBuffs)
        .putLong(uidKey(KEY_XP_DAMAGE, uid), nextDmg)
        .putLong(uidKey(KEY_XP_ACCURACY, uid), nextAcc)
        .putLong(uidKey(KEY_XP_BOUNTY_EARNED, uid), nextEarned)
        .putLong(uidKey(KEY_XP_BOUNTY_KILLED, uid), nextKilled)
        .putLong(uidKey(KEY_RIFT_SHARDS, uid), cleanShards)
        .putInt(uidKey(KEY_HIGHEST_MILESTONE_LVL, uid), nextMilestone)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed
        .putLong(KEY_XP_BUFFS, nextBuffs)
        .putLong(KEY_XP_DAMAGE, nextDmg)
        .putLong(KEY_XP_ACCURACY, nextAcc)
        .putLong(KEY_XP_BOUNTY_EARNED, nextEarned)
        .putLong(KEY_XP_BOUNTY_KILLED, nextKilled)
        .putLong(KEY_RIFT_SHARDS, cleanShards)
        .putInt(KEY_HIGHEST_MILESTONE_LVL, nextMilestone)
    }
    ed.apply()
  }

  @Suppress("UNUSED_PARAMETER")
  fun claimPendingMilestoneShards(currentLevel: Int, uid: String? = null): Long = 0L

  fun isCosmeticUnlocked(
    category: String,
    itemId: Int,
    @Suppress("UNUSED_PARAMETER") pilotLevel: Int = getPilotLevel(),
    uid: String? = null,
  ): Boolean {
    val cat = category.trim().uppercase(Locale.US)
    if (cat == "WARP_SIGNATURE") return itemId == 0
    if (cat == "FRAME_SLOT_PURCHASE") {
      return when (itemId) {
        0, 1 -> true
        2 ->
          isPersistedUnlockFlag(KEY_SLOT_B_UNLOCKED, uid) ||
            isPersistedUnlockFlag("cosmetic_unlocked_FRAME_SLOT_PURCHASE_2", uid)
        else -> false
      }
    }
    if (itemId <= 0) return true
    return when (cat) {
      "HULL_TRIM",
      "SHIP_SKIN",
      "SHIP_SKIN_PURCHASE" -> {
        val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem("HULL_TRIM", itemId)
        if (item != null && item.shardCost <= 0L) {
          getLiveResonance(uid) >= item.freeAtResonance
        } else {
          isPersistedUnlockFlag("cosmetic_unlocked_SHIP_SKIN_PURCHASE_$itemId", uid) ||
            isPersistedUnlockFlag("cosmetic_unlocked_HULL_TRIM_$itemId", uid)
        }
      }
      "KILL_FINISHER",
      "HVT_HALO" -> {
        val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem(cat, itemId)
        item != null && item.shardCost <= 0L && getLiveResonance(uid) >= item.freeAtResonance
      }
      else -> isPersistedUnlockFlag("cosmetic_unlocked_${cat}_$itemId", uid)
    }
  }

  fun setCosmeticUnlocked(
    category: String,
    itemId: Int,
    unlocked: Boolean = true,
    uid: String? = null,
  ) {
    val cat = category.trim().uppercase(Locale.US)
    if (cat == "WARP_SIGNATURE") return
    val ed = prefs.edit()
    when {
      cat == "FRAME_SLOT_PURCHASE" && itemId == 2 -> {
        val purchaseKey = "cosmetic_unlocked_FRAME_SLOT_PURCHASE_2"
        ed
          .putBoolean(uidKey(purchaseKey, uid), unlocked)
          .putBoolean(uidKey(KEY_SLOT_B_UNLOCKED, uid), unlocked)
        if (canUseLegacyUnscopedFallback(uid)) {
          ed
            .putBoolean(purchaseKey, unlocked)
            .putBoolean(KEY_SLOT_B_UNLOCKED, unlocked)
        }
      }
      cat == "HULL_TRIM" || cat == "SHIP_SKIN" || cat == "SHIP_SKIN_PURCHASE" -> {
        val skinKey = "cosmetic_unlocked_SHIP_SKIN_PURCHASE_$itemId"
        val trimKey = "cosmetic_unlocked_HULL_TRIM_$itemId"
        ed
          .putBoolean(uidKey(skinKey, uid), unlocked)
          .putBoolean(uidKey(trimKey, uid), unlocked)
        if (canUseLegacyUnscopedFallback(uid)) {
          ed
            .putBoolean(skinKey, unlocked)
            .putBoolean(trimKey, unlocked)
        }
      }
      else -> {
        val baseKey = "cosmetic_unlocked_${cat}_$itemId"
        ed.putBoolean(uidKey(baseKey, uid), unlocked)
        if (canUseLegacyUnscopedFallback(uid)) {
          ed.putBoolean(baseKey, unlocked)
        }
      }
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun getEquippedCosmeticId(category: String, uid: String? = null): Int {
    val cat = category.trim().uppercase(Locale.US)
    if (cat == "WARP_SIGNATURE") return 0
    val baseKey = "cosmetic_equipped_$cat"
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(baseKey, 0) else 0
    val rawId =
      (if (!uid.isNullOrBlank()) prefs.getInt(uidKey(baseKey, uid), fallback) else fallback)
        .coerceAtLeast(0)
    if (rawId <= 0) return 0
    return if (isCosmeticUnlocked(cat, rawId, uid = uid)) rawId else 0
  }

  fun setEquippedCosmeticId(category: String, itemId: Int, uid: String? = null) {
    val cat = category.trim().uppercase(Locale.US)
    if (cat == "WARP_SIGNATURE") return
    val baseKey = "cosmetic_equipped_$cat"
    val cleanId = itemId.coerceAtLeast(0)
    val ed = prefs.edit().putInt(uidKey(baseKey, uid), cleanId)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(baseKey, cleanId)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  private fun normalizeCosmeticCategoryKey(category: String): String =
    when (val cat = category.trim().uppercase(Locale.US)) {
      "SHIP_SKIN", "SHIP_SKIN_PURCHASE" -> "HULL_TRIM"
      else -> cat
    }

  fun isShipCosmeticUnlocked(
    category: String,
    itemId: Int,
    shipId: Int,
    uid: String? = null,
  ): Boolean {
    val cat = normalizeCosmeticCategoryKey(category)
    val sid = shipId.coerceIn(1, 10)
    if (cat == "WARP_SIGNATURE") return itemId == 0
    if (itemId <= 0) return true
    val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem(cat, itemId)
    if (
      item != null &&
        item.shardCost <= 0L &&
        com.example.engine.RiftProgressionCatalog.isRankedCosmeticCategory(cat)
    ) {
      return getLiveResonance(uid) >= item.freeAtResonance
    }
    return isPersistedUnlockFlag("cosmetic_ship_${sid}_${cat}_$itemId", uid)
  }

  fun setShipCosmeticUnlocked(
    category: String,
    itemId: Int,
    shipId: Int,
    unlocked: Boolean = true,
    uid: String? = null,
  ) {
    val cat = normalizeCosmeticCategoryKey(category)
    if (cat == "WARP_SIGNATURE" || itemId <= 0) return
    val sid = shipId.coerceIn(1, 10)
    val baseKey = "cosmetic_ship_${sid}_${cat}_$itemId"
    val ed = prefs.edit().putBoolean(uidKey(baseKey, uid), unlocked)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putBoolean(baseKey, unlocked)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun getEquippedShipCosmeticId(
    category: String,
    shipId: Int,
    uid: String? = null,
  ): Int {
    val cat = normalizeCosmeticCategoryKey(category)
    if (cat == "WARP_SIGNATURE") return 0
    val sid = shipId.coerceIn(1, 10)
    val perShipBaseKey = "cosmetic_ship_${sid}_equipped_$cat"
    val scopedPerShipKey = uidKey(perShipBaseKey, uid)
    val allowLegacy = canUseLegacyUnscopedFallback(uid)
    val hasPerShipKey =
      (!uid.isNullOrBlank() && prefs.contains(scopedPerShipKey)) ||
        (allowLegacy && prefs.contains(perShipBaseKey))
    val rawId =
      if (hasPerShipKey) {
        val fallback = if (allowLegacy) prefs.getInt(perShipBaseKey, 0) else 0
        (if (!uid.isNullOrBlank()) prefs.getInt(scopedPerShipKey, fallback) else fallback)
          .coerceAtLeast(0)
      } else if (com.example.engine.RiftProgressionCatalog.isRankedCosmeticCategory(cat)) {
        val univBaseKey = "cosmetic_equipped_$cat"
        val univFallback = if (allowLegacy) prefs.getInt(univBaseKey, 0) else 0
        val univId =
          (if (!uid.isNullOrBlank()) prefs.getInt(uidKey(univBaseKey, uid), univFallback) else univFallback)
            .coerceAtLeast(0)
        val univItem = com.example.engine.RiftProgressionCatalog.getCosmeticItem(cat, univId)
        if (univId > 0 && univItem != null && univItem.shardCost <= 0L) univId else 0
      } else {
        0
      }
    if (rawId <= 0) return 0
    return if (isShipCosmeticUnlocked(cat, rawId, sid, uid)) rawId else 0
  }

  fun setEquippedShipCosmeticId(
    category: String,
    itemId: Int,
    shipId: Int,
    uid: String? = null,
  ) {
    val cat = normalizeCosmeticCategoryKey(category)
    if (cat == "WARP_SIGNATURE") return
    val sid = shipId.coerceIn(1, 10)
    val cleanId = itemId.coerceAtLeast(0)
    val allowLegacy = canUseLegacyUnscopedFallback(uid)
    val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem(cat, cleanId)
    val isUniversalEarned =
      com.example.engine.RiftProgressionCatalog.isRankedCosmeticCategory(cat) &&
        (cleanId == 0 || (item != null && item.shardCost <= 0L))

    val ed = prefs.edit()
    val perShipBaseKey = "cosmetic_ship_${sid}_equipped_$cat"
    ed.putInt(uidKey(perShipBaseKey, uid), cleanId)
    if (allowLegacy) {
      ed.putInt(perShipBaseKey, cleanId)
    }
    if (isUniversalEarned) {
      val univBaseKey = "cosmetic_equipped_$cat"
      ed.putInt(uidKey(univBaseKey, uid), cleanId)
      if (allowLegacy) {
        ed.putInt(univBaseKey, cleanId)
      }
      if (cleanId > 0) {
        for (otherSid in 1..10) {
          if (otherSid == sid) continue
          val otherBaseKey = "cosmetic_ship_${otherSid}_equipped_$cat"
          val otherScopedKey = uidKey(otherBaseKey, uid)
          val otherPresent =
            (!uid.isNullOrBlank() && prefs.contains(otherScopedKey)) ||
              (allowLegacy && prefs.contains(otherBaseKey))
          if (otherPresent) {
            val otherFallback = if (allowLegacy) prefs.getInt(otherBaseKey, 0) else 0
            val otherId =
              (if (!uid.isNullOrBlank()) prefs.getInt(otherScopedKey, otherFallback) else otherFallback)
                .coerceAtLeast(0)
            val otherItem = com.example.engine.RiftProgressionCatalog.getCosmeticItem(cat, otherId)
            val otherIsPaid = otherId > 0 && otherItem != null && otherItem.shardCost > 0L
            if (!otherIsPaid) {
              ed.putInt(otherScopedKey, cleanId)
              if (allowLegacy) ed.putInt(otherBaseKey, cleanId)
            }
          }
        }
      }
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun unlockOrEquipShipCosmetic(
    shipId: Int,
    item: com.example.engine.CosmeticCatalogItem,
    liveResonance: Int,
    currentShards: Long,
    uid: String? = null,
  ): Triple<Boolean, String, Long> {
    val cat = normalizeCosmeticCategoryKey(item.category)
    val sid = shipId.coerceIn(1, 10)
    if (cat == "WARP_SIGNATURE") {
      return Triple(false, "WARP COSMETICS REMOVED", currentShards)
    }
    if (item.id <= 0) {
      setEquippedShipCosmeticId(cat, 0, sid, uid)
      return Triple(true, "EQUIPPED ${item.name.uppercase(Locale.US)}", currentShards)
    }
    val isUniversalEarned =
      item.shardCost <= 0L && com.example.engine.RiftProgressionCatalog.isRankedCosmeticCategory(cat)
    if (isUniversalEarned) {
      return if (liveResonance >= item.freeAtResonance) {
        setEquippedShipCosmeticId(cat, item.id, sid, uid)
        Triple(true, "EQUIPPED ${item.name.uppercase(Locale.US)}", currentShards)
      } else {
        Triple(false, "ACTIVE AT ${item.freeAtResonance} LIVE RESONANCE", currentShards)
      }
    }
    if (isShipCosmeticUnlocked(cat, item.id, sid, uid)) {
      setEquippedShipCosmeticId(cat, item.id, sid, uid)
      return Triple(true, "EQUIPPED ${item.name.uppercase(Locale.US)}", currentShards)
    }
    return if (item.shardCost > 0L && RiftBillingManager.canAffordShardSpend(currentShards, item.shardCost)) {
      val updatedShards = RiftBillingManager.computeBalanceAfterSpend(currentShards, item.shardCost)
      setRiftShards(updatedShards, uid)
      setShipCosmeticUnlocked(cat, item.id, sid, true, uid)
      setEquippedShipCosmeticId(cat, item.id, sid, uid)
      val spendNote =
        if (RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE) {
          "TESTER 0 SHARDS DEPLETED"
        } else {
          "-${item.shardCost} SHARDS"
        }
      Triple(true, "UNLOCKED & EQUIPPED ${item.name.uppercase(Locale.US)} ($spendNote)", updatedShards)
    } else {
      Triple(false, "REQUIRES ${item.shardCost} RIFT SHARDS", currentShards)
    }
  }

  // =========================================================================
  // RIFT CONDUIT PER-SHIP & OVERALL RESONANCE + 3 DAILY DIRECTIVES (250 SHARDS / DAY)
  // =========================================================================
  private fun shipResonanceBaseKey(shipId: Int): String =
    "${KEY_SHIP_RESONANCE_PREFIX}${shipId.coerceIn(1, 10)}"

  private fun getShipResonanceRaw(shipId: Int, uid: String? = null): Int {
    val base = shipResonanceBaseKey(shipId)
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(base, 0) else 0
    return prefs.getInt(uidKey(base, uid), fallback).coerceAtLeast(0)
  }

  private fun ensureShipResonancesMigrated(uid: String? = null) {
    ensureResonanceMigrated(uid)
    val migKey = uidKey(KEY_SHIP_RESONANCE_MIGRATED, uid)
    if (prefs.getBoolean(migKey, false)) return
    var sum = 0
    for (id in 1..10) {
      sum += getShipResonanceRaw(id, uid)
    }
    val fallbackLive = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_LIVE_RESONANCE, 0) else 0
    val existingLive =
      prefs
        .getInt(uidKey(KEY_LIVE_RESONANCE, uid), fallbackLive)
        .coerceAtLeast(0)
    val ed = prefs.edit().putBoolean(migKey, true)
    if (sum == 0 && existingLive > 0) {
      val seedShipId = getLastShipId(uid).coerceIn(1, 10)
      val base = shipResonanceBaseKey(seedShipId)
      ed.putInt(uidKey(base, uid), existingLive)
      if (canUseLegacyUnscopedFallback(uid)) {
        ed.putInt(base, existingLive)
      }
    }
    ed.apply()
  }

  fun getShipResonance(shipId: Int, uid: String? = null): Int {
    ensureShipResonancesMigrated(uid)
    return getShipResonanceRaw(shipId.coerceIn(1, 10), uid)
  }

  fun getAllShipResonances(uid: String? = null): Map<Int, Int> {
    ensureShipResonancesMigrated(uid)
    val out = LinkedHashMap<Int, Int>(10)
    for (id in 1..10) {
      out[id] = getShipResonanceRaw(id, uid)
    }
    return out
  }

  fun setShipResonance(shipId: Int, value: Int, uid: String? = null): Pair<Int, Int> {
    ensureShipResonancesMigrated(uid)
    val cleanId = shipId.coerceIn(1, 10)
    val cleanVal = value.coerceAtLeast(0)
    val base = shipResonanceBaseKey(cleanId)
    val edShip = prefs.edit().putInt(uidKey(base, uid), cleanVal)
    if (canUseLegacyUnscopedFallback(uid)) {
      edShip.putInt(base, cleanVal)
    }
    edShip.apply()
    var totalLive = 0
    for (id in 1..10) {
      totalLive += if (id == cleanId) cleanVal else getShipResonanceRaw(id, uid)
    }
    val nextPeak = kotlin.math.max(getPeakResonance(uid), totalLive)
    val edTot =
      prefs
        .edit()
        .putInt(uidKey(KEY_LIVE_RESONANCE, uid), totalLive)
        .putInt(uidKey(KEY_PEAK_RESONANCE, uid), nextPeak)
    if (canUseLegacyUnscopedFallback(uid)) {
      edTot.putInt(KEY_LIVE_RESONANCE, totalLive).putInt(KEY_PEAK_RESONANCE, nextPeak)
    }
    edTot.apply()
    touchProgUpdatedAtMs(uid)
    return cleanVal to totalLive
  }

  fun applyShipResonanceDelta(shipId: Int, delta: Int, uid: String? = null): Triple<Int, Int, Int> {
    ensureShipResonancesMigrated(uid)
    val cleanId = shipId.coerceIn(1, 10)
    val currentShipRes = getShipResonanceRaw(cleanId, uid)
    val nextShipRes = (currentShipRes + delta).coerceAtLeast(0)
    val (savedShipRes, totalLive) = setShipResonance(cleanId, nextShipRes, uid)
    return Triple(savedShipRes, totalLive, getPeakResonance(uid))
  }

  private fun ensureResonanceMigrated(uid: String? = null) {
    val scopedKey = uidKey(KEY_RESONANCE_MIGRATED, uid)
    if (prefs.getBoolean(scopedKey, false)) return
    val hasLiveKey =
      prefs.contains(uidKey(KEY_LIVE_RESONANCE, uid)) ||
        (canUseLegacyUnscopedFallback(uid) && prefs.contains(KEY_LIVE_RESONANCE))
    val careerKills = getAllTimeKills(uid)
    val careerWins = getConvergencesWon(uid)
    if (!hasLiveKey && (careerKills > 0L || careerWins > 0L)) {
      val seeded = (careerKills * 6L + careerWins * 25L).coerceIn(0L, 1500L).toInt()
      val ed =
        prefs
          .edit()
          .putInt(uidKey(KEY_LIVE_RESONANCE, uid), seeded)
          .putInt(uidKey(KEY_PEAK_RESONANCE, uid), seeded)
          .putBoolean(scopedKey, true)
      if (canUseLegacyUnscopedFallback(uid)) {
        ed.putInt(KEY_LIVE_RESONANCE, seeded).putInt(KEY_PEAK_RESONANCE, seeded)
      }
      ed.apply()
    } else {
      prefs.edit().putBoolean(scopedKey, true).apply()
    }
  }

  fun getLiveResonance(uid: String? = null): Int {
    ensureShipResonancesMigrated(uid)
    var sum = 0
    for (id in 1..10) {
      sum += getShipResonanceRaw(id, uid)
    }
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_LIVE_RESONANCE, 0) else 0
    val rawLive =
      prefs
        .getInt(uidKey(KEY_LIVE_RESONANCE, uid), fallback)
        .coerceAtLeast(0)
    return kotlin.math.max(sum, rawLive)
  }

  fun setLiveResonance(value: Int, uid: String? = null) {
    ensureShipResonancesMigrated(uid)
    val clean = value.coerceAtLeast(0)
    var sum = 0
    for (id in 1..10) {
      sum += getShipResonanceRaw(id, uid)
    }
    val ed = prefs.edit()
    val allowLegacy = canUseLegacyUnscopedFallback(uid)
    if (clean > sum) {
      val diff = clean - sum
      val targetShip = getBestShipId(uid, getLastShipId(uid)).coerceIn(1, 10)
      val base = shipResonanceBaseKey(targetShip)
      val updatedShipRes = getShipResonanceRaw(targetShip, uid) + diff
      ed.putInt(uidKey(base, uid), updatedShipRes)
      if (allowLegacy) ed.putInt(base, updatedShipRes)
    } else if (clean < sum && sum > 0) {
      var remainingDrop = sum - clean
      val activeShip = getLastShipId(uid).coerceIn(1, 10)
      val activeRes = getShipResonanceRaw(activeShip, uid)
      val dropActive = kotlin.math.min(activeRes, remainingDrop)
      if (dropActive > 0) {
        val base = shipResonanceBaseKey(activeShip)
        ed.putInt(uidKey(base, uid), activeRes - dropActive)
        if (allowLegacy) ed.putInt(base, activeRes - dropActive)
        remainingDrop -= dropActive
      }
      if (remainingDrop > 0) {
        for (id in 1..10) {
          if (id == activeShip || remainingDrop <= 0) continue
          val r = getShipResonanceRaw(id, uid)
          val d = kotlin.math.min(r, remainingDrop)
          if (d > 0) {
            val base = shipResonanceBaseKey(id)
            ed.putInt(uidKey(base, uid), r - d)
            if (allowLegacy) ed.putInt(base, r - d)
            remainingDrop -= d
          }
        }
      }
    }
    val nextPeak = kotlin.math.max(getPeakResonance(uid), clean)
    ed
      .putInt(uidKey(KEY_LIVE_RESONANCE, uid), clean)
      .putInt(uidKey(KEY_PEAK_RESONANCE, uid), nextPeak)
    if (allowLegacy) {
      ed.putInt(KEY_LIVE_RESONANCE, clean).putInt(KEY_PEAK_RESONANCE, nextPeak)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun getPeakResonance(uid: String? = null): Int {
    ensureResonanceMigrated(uid)
    val fallbackPeak = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_PEAK_RESONANCE, 0) else 0
    val fallbackLive = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_LIVE_RESONANCE, 0) else 0
    val rawPeak =
      prefs
        .getInt(uidKey(KEY_PEAK_RESONANCE, uid), fallbackPeak)
        .coerceAtLeast(0)
    val live =
      prefs
        .getInt(uidKey(KEY_LIVE_RESONANCE, uid), fallbackLive)
        .coerceAtLeast(0)
    return kotlin.math.max(rawPeak, live)
  }

  fun setPeakResonance(value: Int, uid: String? = null) {
    ensureResonanceMigrated(uid)
    val clean = kotlin.math.max(getPeakResonance(uid), value.coerceAtLeast(0))
    val ed = prefs.edit().putInt(uidKey(KEY_PEAK_RESONANCE, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_PEAK_RESONANCE, clean)
    }
    ed.apply()
  }

  fun applyResonanceDelta(delta: Int, uid: String? = null): Pair<Int, Int> {
    val activeShip = getLastShipId(uid).coerceIn(1, 10)
    val (_, nextLive, nextPeak) = applyShipResonanceDelta(activeShip, delta, uid)
    return nextLive to nextPeak
  }

  private fun currentUtcDayIndex(): Long = System.currentTimeMillis() / 86_400_000L

  private fun ensureDailyDirectivesCurrentForToday(uid: String? = null): Long {
    val today = currentUtcDayIndex()
    val dayKey = uidKey(KEY_DAILY_DIRECTIVES_UTC_DAY, uid)
    val savedDay = prefs.getLong(dayKey, -1L)
    if (savedDay != today) {
      val ed = prefs.edit().putLong(dayKey, today)
      for (slot in 0..2) {
        ed.putInt(uidKey("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}$slot", uid), 0)
        ed.putBoolean(uidKey("${KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX}$slot", uid), false)
        ed.putInt(uidKey("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}$slot", uid), 0)
      }
      ed.putBoolean(uidKey(KEY_DAILY_DIRECTIVE_REROLL_USED, uid), false)
      ed.putBoolean(uidKey(KEY_DAILY_SWEEP_CLAIMED, uid), false)
      ed.apply()
    }
    return today
  }

  fun getDailyDirectives(uid: String? = null): List<com.example.engine.DailyConduitDirective> {
    val today = ensureDailyDirectivesCurrentForToday(uid)
    val salts =
      intArrayOf(
        prefs.getInt(uidKey("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}0", uid), 0),
        prefs.getInt(uidKey("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}1", uid), 0),
        prefs.getInt(uidKey("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}2", uid), 0),
      )
    val baseList = com.example.engine.RiftProgressionCatalog.generateDailyDirectivesForDay(today, salts)
    return baseList.map { dir ->
      val prog =
        prefs
          .getInt(uidKey("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}${dir.slotIndex}", uid), 0)
          .coerceIn(0, dir.targetValue)
      val isClaimed =
        prefs.getBoolean(uidKey("${KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX}${dir.slotIndex}", uid), false)
      dir.copy(progressValue = prog, claimed = isClaimed)
    }
  }

  fun recordDailyDirectiveProgress(
    metric: com.example.engine.DailyDirectiveMetric,
    amount: Int,
    isAbsolutePeak: Boolean = false,
    uid: String? = null,
  ) {
    if (amount <= 0) return
    val current = getDailyDirectives(uid)
    val ed = prefs.edit()
    var mutated = false
    for (dir in current) {
      if (dir.metric == metric && !dir.claimed) {
        val nextProg =
          if (isAbsolutePeak) {
            kotlin.math.max(dir.progressValue, amount).coerceAtMost(dir.targetValue)
          } else {
            (dir.progressValue + amount).coerceAtMost(dir.targetValue)
          }
        if (nextProg != dir.progressValue) {
          ed.putInt(uidKey("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}${dir.slotIndex}", uid), nextProg)
          mutated = true
        }
      }
    }
    if (mutated) {
      ed.apply()
    }
  }

  fun canRerollDailyDirectiveToday(uid: String? = null): Boolean {
    ensureDailyDirectivesCurrentForToday(uid)
    return !prefs.getBoolean(uidKey(KEY_DAILY_DIRECTIVE_REROLL_USED, uid), false)
  }

  fun rerollDailyDirective(slotIndex: Int, uid: String? = null): Boolean {
    if (slotIndex !in 0..2) return false
    ensureDailyDirectivesCurrentForToday(uid)
    if (!canRerollDailyDirectiveToday(uid)) return false
    val dir = getDailyDirectives(uid).firstOrNull { it.slotIndex == slotIndex } ?: return false
    if (dir.claimed) return false
    val saltKey = uidKey("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}$slotIndex", uid)
    val nextSalt = prefs.getInt(saltKey, 0) + 1
    prefs
      .edit()
      .putInt(saltKey, nextSalt)
      .putInt(uidKey("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}$slotIndex", uid), 0)
      .putBoolean(uidKey(KEY_DAILY_DIRECTIVE_REROLL_USED, uid), true)
      .apply()
    return true
  }

  fun claimDailyDirectiveReward(slotIndex: Int, uid: String? = null): Pair<Long, Int>? {
    if (slotIndex !in 0..2) return null
    val dir = getDailyDirectives(uid).firstOrNull { it.slotIndex == slotIndex } ?: return null
    if (!dir.isComplete || dir.claimed) return null
    val nextShards = getRiftShards(uid) + dir.shardReward
    setRiftShards(nextShards, uid)
    applyResonanceDelta(dir.resonanceReward, uid)
    awardDailyDirectivesXp(120L, uid)
    prefs
      .edit()
      .putBoolean(uidKey("${KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX}$slotIndex", uid), true)
      .apply()
    return dir.shardReward to dir.resonanceReward
  }

  fun isDailySweepBonusClaimed(uid: String? = null): Boolean {
    ensureDailyDirectivesCurrentForToday(uid)
    return prefs.getBoolean(uidKey(KEY_DAILY_SWEEP_CLAIMED, uid), false)
  }

  fun claimDailySweepBonus(uid: String? = null): Pair<Long, Int>? {
    val all = getDailyDirectives(uid)
    if (all.size < 3 || all.any { !it.claimed } || isDailySweepBonusClaimed(uid)) return null
    val sweepShards = 20L
    val sweepRes = 25
    setRiftShards(getRiftShards(uid) + sweepShards, uid)
    applyResonanceDelta(sweepRes, uid)
    awardDailyDirectivesXp(240L, uid)
    prefs.edit().putBoolean(uidKey(KEY_DAILY_SWEEP_CLAIMED, uid), true).apply()
    return sweepShards to sweepRes
  }

  // Adaptive Squadron Tier Kills (1 = SOLO, 2 = 2-Pilot, 3 = 3-Pilot, 4 = 4-Pilot, 5 = 5-Pilot Squadron)
  fun getArmadaTierKills(tierSize: Int, uid: String? = null): Long {
    val clamped = tierSize.coerceIn(1, 5)
    val baseKey = "armada_tier_${clamped}_kills"
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(baseKey, 0L) else 0L
    return prefs.getLong(uidKey(baseKey, uid), fallback)
  }

  fun getArmadaTierBountyPeak(tierSize: Int, uid: String? = null): Long {
    val clamped = tierSize.coerceIn(1, 5)
    val baseKey = "armada_tier_${clamped}_bounty"
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(baseKey, 100L) else 100L
    return prefs.getLong(uidKey(baseKey, uid), fallback)
  }

  fun recordArmadaTierStat(tierSize: Int, addKills: Long, currentBounty: Long, uid: String? = null) {
    val clamped = tierSize.coerceIn(1, 5)
    val killsBaseKey = "armada_tier_${clamped}_kills"
    val bountyBaseKey = "armada_tier_${clamped}_bounty"
    val newKills = getArmadaTierKills(clamped, uid) + addKills
    val newPeak = kotlin.math.max(getArmadaTierBountyPeak(clamped, uid), currentBounty)
    val ed =
      prefs
        .edit()
        .putLong(uidKey(killsBaseKey, uid), newKills)
        .putLong(uidKey(bountyBaseKey, uid), newPeak)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putLong(killsBaseKey, newKills).putLong(bountyBaseKey, newPeak)
    }
    ed.apply()
  }

  fun saveCombatStats(
    pvpKills: Long,
    pvpDeaths: Long,
    pvpBountyPeak: Long,
    allTimeKills: Long,
    allTimeDeaths: Long,
    allTimeBountyPeak: Long,
    convergencesWon: Long,
    hvtEliminations: Long,
    greensCollected: Long,
    uid: String? = null,
  ) {
    val ed =
      prefs
        .edit()
        .putLong(uidKey(KEY_PVP_KILLS, uid), pvpKills)
        .putLong(uidKey(KEY_PVP_DEATHS, uid), pvpDeaths)
        .putLong(uidKey(KEY_PVP_BOUNTY_PEAK, uid), pvpBountyPeak)
        .putLong(uidKey(KEY_ALL_KILLS, uid), allTimeKills)
        .putLong(uidKey(KEY_ALL_DEATHS, uid), allTimeDeaths)
        .putLong(uidKey(KEY_ALL_BOUNTY_PEAK, uid), allTimeBountyPeak)
        .putLong(uidKey(KEY_CONVERGENCES_WON, uid), convergencesWon)
        .putLong(uidKey(KEY_HVT_ELIMINATIONS, uid), hvtEliminations)
        .putLong(uidKey(KEY_GREENS_COLLECTED, uid), greensCollected)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed
        .putLong(KEY_PVP_KILLS, pvpKills)
        .putLong(KEY_PVP_DEATHS, pvpDeaths)
        .putLong(KEY_PVP_BOUNTY_PEAK, pvpBountyPeak)
        .putLong(KEY_ALL_KILLS, allTimeKills)
        .putLong(KEY_ALL_DEATHS, allTimeDeaths)
        .putLong(KEY_ALL_BOUNTY_PEAK, allTimeBountyPeak)
        .putLong(KEY_CONVERGENCES_WON, convergencesWon)
        .putLong(KEY_HVT_ELIMINATIONS, hvtEliminations)
        .putLong(KEY_GREENS_COLLECTED, greensCollected)
    }
    ed.apply()
  }

  private fun isVerifiedRealFriend(entry: FriendPilotEntry): Boolean {
    val cleanUid = entry.uid.trim()
    val cleanCallsign = entry.callsign.trim()
    val cleanTag = entry.syndicateTag.trim().uppercase(Locale.US)
    if (cleanUid.isBlank() || cleanCallsign.length < 2) return false
    if (
      cleanUid.startsWith("friend_custom_", ignoreCase = true) ||
        cleanUid.startsWith("bot_", ignoreCase = true) ||
        cleanUid.startsWith("drifter_", ignoreCase = true) ||
        cleanUid.startsWith("dev_", ignoreCase = true)
    ) {
      return false
    }
    if (cleanTag == "BOT" || cleanTag == "RFT") return false
    if (cleanCallsign.contains("[BOT]", ignoreCase = true)) return false
    if (
      entry.statusText.contains("Sector B4", ignoreCase = true) ||
        entry.statusText.contains("Sector E5", ignoreCase = true)
    ) {
      return false
    }
    return true
  }

  private fun persistVerifiedFriendsList(list: List<FriendPilotEntry>, uid: String? = null) {
    val arr = JSONArray()
    for (f in list) {
      if (!isVerifiedRealFriend(f)) continue
      arr.put(
        JSONObject().apply {
          put("uid", f.uid)
          put("callsign", f.callsign)
          put("syndicateTag", f.syndicateTag)
          put("shipId", f.shipId.coerceIn(1, 10))
          put("statusText", f.statusText)
          put("isOnline", f.isOnline)
          put("currentArmadaName", f.currentArmadaName)
          put("currentArmadaCount", f.currentArmadaCount.coerceIn(1, 5))
          put("bounty", f.bounty.coerceAtLeast(100))
        }
      )
    }
    val json = arr.toString()
    val ed = prefs.edit().putString(uidKey(KEY_CUSTOM_FRIENDS_JSON, uid), json)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_CUSTOM_FRIENDS_JSON, json)
    }
    ed.apply()
  }

  fun saveVerifiedFriendsList(list: List<FriendPilotEntry>, uid: String? = null) {
    persistVerifiedFriendsList(list, uid)
  }

  fun getFriendsList(uid: String? = null): List<FriendPilotEntry> {
    val fallback =
      if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_CUSTOM_FRIENDS_JSON, "[]") ?: "[]" else "[]"
    val customRaw = prefs.getString(uidKey(KEY_CUSTOM_FRIENDS_JSON, uid), fallback) ?: "[]"
    val verifiedList = mutableListOf<FriendPilotEntry>()
    var purgedStale = false
    try {
      val arr = JSONArray(customRaw)
      for (i in 0 until arr.length()) {
        val obj = arr.getJSONObject(i)
        val entry =
          FriendPilotEntry(
            uid = obj.optString("uid", "").trim(),
            callsign = obj.optString("callsign", "").trim(),
            syndicateTag = sanitizeSyndicateTag(obj.optString("syndicateTag", "")),
            shipId = obj.optInt("shipId", 1).coerceIn(1, 10),
            statusText = obj.optString("statusText", "Verified Sworn Pilot"),
            isOnline = obj.optBoolean("isOnline", false),
            currentArmadaName = obj.optString("currentArmadaName", "").take(14),
            currentArmadaCount = obj.optInt("currentArmadaCount", 1).coerceIn(1, 5),
            bounty = obj.optInt("bounty", 100).coerceAtLeast(100),
          )
        if (isVerifiedRealFriend(entry) && verifiedList.none { it.uid == entry.uid }) {
          verifiedList.add(entry)
        } else {
          purgedStale = true
        }
      }
    } catch (_: Exception) {}

    if (purgedStale) {
      persistVerifiedFriendsList(verifiedList, uid)
    }
    return verifiedList
  }

  fun saveVerifiedFriendPilot(entry: FriendPilotEntry, uid: String? = null) {
    if (!isVerifiedRealFriend(entry)) return
    val current = getFriendsList(uid).toMutableList()
    val existingIdx =
      current.indexOfFirst {
        it.uid == entry.uid || it.callsign.equals(entry.callsign, ignoreCase = true)
      }
    if (existingIdx >= 0) {
      current[existingIdx] = entry
    } else {
      current.add(entry)
    }
    persistVerifiedFriendsList(current, uid)
  }

  fun removeFriendPilot(uidOrCallsign: String, uid: String? = null) {
    val clean = uidOrCallsign.trim()
    if (clean.isEmpty()) return
    val remaining =
      getFriendsList(uid).filterNot {
        it.uid == clean || it.callsign.equals(clean, ignoreCase = true)
      }
    persistVerifiedFriendsList(remaining, uid)
  }

  fun removeFriend(uidOrCallsign: String, uid: String? = null) {
    removeFriendPilot(uidOrCallsign, uid)
  }

  /**
   * Returns an already-verified Sworn Pilot friend matching [rawCallsign], or null.
   * Never fabricates fake local pilots; new pilot discovery goes through Firestore lookup.
   */
  fun addFriendByCallsign(rawCallsign: String, uid: String? = null): FriendPilotEntry? {
    val clean =
      rawCallsign
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(14)
    if (clean.length < 2 || UgcModeration.containsProfanity(clean)) return null
    return getFriendsList(uid).firstOrNull { it.callsign.equals(clean, ignoreCase = true) }
  }

  fun getAllSyndicates(): List<SyndicateInfo> {
    val customRaw = prefs.getString(KEY_CUSTOM_SYNDICATES_JSON, "[]") ?: "[]"
    val dedupedByTag = linkedMapOf<String, SyndicateInfo>()
    var purgedStaleEntries = false
    try {
      val arr = JSONArray(customRaw)
      for (i in 0 until arr.length()) {
        val obj = arr.getJSONObject(i)
        val parsedTag = sanitizeSyndicateTag(obj.optString("tag", ""))
        val parsedOwner = obj.optString("ownerId", "").trim()
        val syn =
          SyndicateInfo(
            id = obj.optString("id", "syn_custom_$i"),
            ownerId = parsedOwner,
            tag = parsedTag,
            name = obj.optString("name", "$parsedTag Syndicate").trim(),
            foundryOrigin = obj.optString("foundryOrigin", "Player Founded Syndicate"),
            motto = obj.optString("motto", "Forged in the Convergence"),
            memberCount = obj.optInt("memberCount", 1).coerceAtLeast(1),
            combinedBounty = obj.optLong("combinedBounty", 100L).coerceAtLeast(100L),
            isCustom = obj.optBoolean("isCustom", false),
          )
        if (isHumanFoundedSyndicateRecord(syn)) {
          val existing = dedupedByTag[parsedTag]
          if (existing == null) {
            dedupedByTag[parsedTag] = syn
          } else {
            purgedStaleEntries = true
            dedupedByTag[parsedTag] =
              existing.copy(
                memberCount = kotlin.math.max(existing.memberCount, syn.memberCount),
                combinedBounty = kotlin.math.max(existing.combinedBounty, syn.combinedBounty),
              )
          }
        } else {
          purgedStaleEntries = true
        }
      }
    } catch (_: Exception) {}

    val cleanedList = dedupedByTag.values.toList()
    if (purgedStaleEntries) {
      persistSyndicatesJson(cleanedList)
    }
    return cleanedList
  }

  private fun persistSyndicatesJson(list: Collection<SyndicateInfo>) {
    val dedupedByTag = linkedMapOf<String, SyndicateInfo>()
    for (syn in list) {
      val cleanTag = sanitizeSyndicateTag(syn.tag)
      val normalized = syn.copy(tag = cleanTag)
      if (!isHumanFoundedSyndicateRecord(normalized)) continue
      val existing = dedupedByTag[cleanTag]
      dedupedByTag[cleanTag] =
        if (existing != null) {
          normalized.copy(
            memberCount = kotlin.math.max(existing.memberCount, normalized.memberCount),
            combinedBounty = kotlin.math.max(existing.combinedBounty, normalized.combinedBounty),
          )
        } else {
          normalized
        }
    }
    val arr = JSONArray()
    for (syn in dedupedByTag.values) {
      arr.put(
        JSONObject().apply {
          put("id", syn.id)
          put("ownerId", syn.ownerId)
          put("tag", syn.tag)
          put("name", syn.name)
          put("foundryOrigin", syn.foundryOrigin)
          put("motto", syn.motto)
          put("memberCount", syn.memberCount)
          put("combinedBounty", syn.combinedBounty)
          put("isCustom", true)
        }
      )
    }
    prefs.edit().putString(KEY_CUSTOM_SYNDICATES_JSON, arr.toString()).apply()
  }

  fun getSyndicatesList(): List<SyndicateInfo> = getAllSyndicates()

  fun mergeCloudSyndicates(cloudSyndicates: List<SyndicateInfo>) {
    val mergedByTag = linkedMapOf<String, SyndicateInfo>()
    for (local in getAllSyndicates()) {
      if (isHumanFoundedSyndicateRecord(local)) {
        mergedByTag[local.tag.uppercase(Locale.US)] = local
      }
    }
    for (cloud in cloudSyndicates) {
      val cleanTag = sanitizeSyndicateTag(cloud.tag)
      val normalized =
        cloud.copy(
          id = cloud.id.ifBlank { "syn_cloud_$cleanTag" },
          tag = cleanTag,
          isCustom = cloud.isCustom,
        )
      if (isHumanFoundedSyndicateRecord(normalized)) {
        val existing = mergedByTag[cleanTag]
        mergedByTag[cleanTag] =
          if (existing != null) {
            normalized.copy(
              memberCount = kotlin.math.max(existing.memberCount, normalized.memberCount),
              combinedBounty = kotlin.math.max(existing.combinedBounty, normalized.combinedBounty),
            )
          } else {
            normalized
          }
      }
    }
    persistSyndicatesJson(mergedByTag.values)
  }

  fun createCustomSyndicate(
    tag: String,
    name: String,
    motto: String,
    ownerUid: String = "",
  ): Result<SyndicateInfo> {
    val cleanOwner = ownerUid.trim()
    if (
      isGuestBypassEnabled() ||
        cleanOwner.isEmpty() ||
        cleanOwner.startsWith("dev_") ||
        cleanOwner.startsWith("drifter_") ||
        cleanOwner.startsWith("guest_") ||
        cleanOwner.startsWith("bot_")
    ) {
      return Result.failure(
        IllegalStateException("Only Google-authenticated Sworn Pilots can found Syndicates.")
      )
    }
    val now = System.currentTimeMillis()
    val remainingDays = getRemainingSyndicateLockDays(nowMs = now, uid = cleanOwner)
    if (remainingDays > 0) {
      return Result.failure(
        IllegalStateException(
          "15-Day Syndicate Lock active (${getRemainingSyndicateLockFormatted(nowMs = now, uid = cleanOwner)} remaining)."
        )
      )
    }

    val rawCleanedTag = tag.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "")
    if (rawCleanedTag in NON_PLAYER_SYNDICATE_TAGS) {
      return Result.failure(IllegalArgumentException("[$rawCleanedTag] is a reserved system tag."))
    }
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.length !in 1..3) {
      return Result.failure(IllegalArgumentException("Syndicate Tag must be 1 to 3 characters."))
    }
    if (cleanTag in NON_PLAYER_SYNDICATE_TAGS) {
      return Result.failure(IllegalArgumentException("[$cleanTag] is a reserved system tag."))
    }
    if (UgcModeration.containsProfanity(cleanTag)) {
      return Result.failure(IllegalArgumentException("Syndicate Tag contains prohibited language."))
    }
    val cleanName = name.trim().replace(Regex("[^a-zA-Z0-9 _\\-]"), "").take(26)
    if (cleanName.length < 3 || isGhostSyndicateName(cleanName)) {
      return Result.failure(IllegalArgumentException("Syndicate Name must be a unique 3+ character name."))
    }
    if (UgcModeration.containsProfanity(cleanName)) {
      return Result.failure(IllegalArgumentException("Syndicate Name contains prohibited language."))
    }

    val existing = getAllSyndicates()
    if (existing.any { it.tag.equals(cleanTag, ignoreCase = true) }) {
      return Result.failure(IllegalArgumentException("Tag [$cleanTag] is already registered."))
    }

    val cleanMotto =
      UgcModeration.sanitizeUgcText(motto.trim().take(60)).ifEmpty { "Forged in the RIFT Convergence" }

    val newSyndicate =
      SyndicateInfo(
        id = "syn_custom_$now",
        ownerId = cleanOwner,
        tag = cleanTag,
        name = cleanName,
        foundryOrigin = "Sworn Pilot Syndicate",
        motto = cleanMotto,
        memberCount = 1,
        combinedBounty = getAllTimeBountyPeak(cleanOwner).coerceAtLeast(100L),
        isCustom = true,
      )

    persistSyndicatesJson(existing + newSyndicate)
    joinOfficialSyndicate(cleanTag, cleanName, apply15DayLock = true, role = "Founder / Commander", uid = cleanOwner)
    return Result.success(newSyndicate)
  }

  fun getSyndicateCrestJson(tag: String = getSyndicateTag()): String? {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return null
    return prefs.getString("${KEY_SYNDICATE_CREST_PREFIX}$cleanTag", null)?.takeIf { it.isNotBlank() }
  }

  fun setSyndicateCrestJson(tag: String, crestJson: String) {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return
    if (crestJson.isBlank()) return
    prefs.edit().putString("${KEY_SYNDICATE_CREST_PREFIX}$cleanTag", crestJson.trim()).apply()
  }

  fun isSyndicateInviteOnly(tag: String = getSyndicateTag()): Boolean {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return false
    return prefs.getBoolean("${KEY_SYNDICATE_INVITE_ONLY_PREFIX}$cleanTag", false)
  }

  fun setSyndicateInviteOnly(tag: String, inviteOnly: Boolean) {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return
    prefs.edit().putBoolean("${KEY_SYNDICATE_INVITE_ONLY_PREFIX}$cleanTag", inviteOnly).apply()
  }

  fun getSyndicateOfficers(tag: String = getSyndicateTag()): Set<String> {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return emptySet()
    val raw = prefs.getString("${KEY_SYNDICATE_OFFICERS_PREFIX}$cleanTag", "") ?: ""
    return raw.split(",").map { it.trim().uppercase(Locale.US) }.filter { it.isNotEmpty() }.toSet()
  }

  fun toggleSyndicateOfficer(tag: String, callsign: String): Boolean {
    val cleanTag = sanitizeSyndicateTag(tag)
    val cleanCallsign = callsign.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
    if (cleanTag.isEmpty() || cleanCallsign.isEmpty()) return false
    val current = getSyndicateOfficers(cleanTag).toMutableSet()
    val nowOfficer =
      if (current.any { it.equals(cleanCallsign, ignoreCase = true) }) {
        current.removeAll { it.equals(cleanCallsign, ignoreCase = true) }
        false
      } else {
        current.add(cleanCallsign)
        true
      }
    prefs.edit().putString("${KEY_SYNDICATE_OFFICERS_PREFIX}$cleanTag", current.take(10).joinToString(",")).apply()
    return nowOfficer
  }

  fun getKickedSyndicateMembers(tag: String = getSyndicateTag()): Set<String> {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return emptySet()
    val raw = prefs.getString("syndicate_kicked_members_$cleanTag", "") ?: ""
    return raw.split(",").map { it.trim().uppercase(Locale.US) }.filter { it.isNotEmpty() }.toSet()
  }

  fun kickSyndicateMember(tag: String, callsign: String) {
    val cleanTag = sanitizeSyndicateTag(tag)
    val cleanCallsign = callsign.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
    if (cleanTag.isEmpty() || cleanCallsign.isEmpty()) return
    val officers = getSyndicateOfficers(cleanTag).filterNot { it.equals(cleanCallsign, ignoreCase = true) }
    val kicked = (getKickedSyndicateMembers(cleanTag) + cleanCallsign).take(30)
    prefs
      .edit()
      .putString("${KEY_SYNDICATE_OFFICERS_PREFIX}$cleanTag", officers.joinToString(","))
      .putString("syndicate_kicked_members_$cleanTag", kicked.joinToString(","))
      .apply()
    revokeGuestFromSyndicateChannels(cleanTag, cleanCallsign)
  }

  fun mergeCloudSyndicateMeta(meta: CloudSyndicateMeta) {
    val cleanTag = sanitizeSyndicateTag(meta.tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return
    if (meta.customChannels.isNotEmpty()) {
      setSyndicateCustomChannels(cleanTag, meta.customChannels)
    }
    val sanitizedGuests =
      meta.invitedGuests
        .map { it.trim().take(20) }
        .filter { it.isNotEmpty() && !it.startsWith("__") }
    val sanitizedOfficers =
      meta.officerCallsigns
        .map { it.trim().uppercase(Locale.US).take(14) }
        .filter { it.isNotEmpty() }
    prefs
      .edit()
      .putString("${KEY_SYNDICATE_GUESTS_PREFIX}$cleanTag", sanitizedGuests.joinToString(","))
      .putBoolean("${KEY_SYNDICATE_INVITE_ONLY_PREFIX}$cleanTag", meta.inviteOnly)
      .putString("${KEY_SYNDICATE_OFFICERS_PREFIX}$cleanTag", sanitizedOfficers.joinToString(","))
      .apply()
    if (meta.crestJson.isNotBlank()) {
      setSyndicateCrestJson(cleanTag, meta.crestJson)
    }
  }

  fun getAllTimePeakBountySnapshot(uid: String? = null): PeakBountyRunSnapshot? {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_ALL_TIME_PEAK_SNAPSHOT, null) else null
    val raw = prefs.getString(uidKey(KEY_ALL_TIME_PEAK_SNAPSHOT, uid), fallback)
    return PeakBountyRunSnapshot.fromJsonString(raw)
  }

  fun saveAllTimePeakBountySnapshot(snapshot: PeakBountyRunSnapshot, uid: String? = null) {
    val json = snapshot.toJsonString()
    val ed = prefs.edit().putString(uidKey(KEY_ALL_TIME_PEAK_SNAPSHOT, uid), json)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_ALL_TIME_PEAK_SNAPSHOT, json)
    }
    ed.apply()
  }

  fun getPvpPeakBountySnapshot(uid: String? = null): PeakBountyRunSnapshot? {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_PVP_PEAK_SNAPSHOT, null) else null
    val raw = prefs.getString(uidKey(KEY_PVP_PEAK_SNAPSHOT, uid), fallback)
    return PeakBountyRunSnapshot.fromJsonString(raw)
  }

  fun savePvpPeakBountySnapshot(snapshot: PeakBountyRunSnapshot, uid: String? = null) {
    val json = snapshot.toJsonString()
    val ed = prefs.edit().putString(uidKey(KEY_PVP_PEAK_SNAPSHOT, uid), json)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_PVP_PEAK_SNAPSHOT, json)
    }
    ed.apply()
  }

  /**
   * Evaluates a completed (or live milestone) life snapshot against historical All-Time and PvP-Only
   * peak bounty snapshots, saving whenever it sets or updates the record (including Executioner telemetry on death).
   */
  fun maybeRecordPeakBountySnapshot(
    snapshot: PeakBountyRunSnapshot,
    hadPvp: Boolean,
    isFinalizedLifeEnd: Boolean = true,
    uid: String? = null,
  ) {
    val existingAll = getAllTimePeakBountySnapshot(uid)
    val shouldSaveAll =
      existingAll == null ||
        snapshot.bountyReached > existingAll.bountyReached ||
        (isFinalizedLifeEnd &&
          snapshot.bountyReached == existingAll.bountyReached &&
          existingAll.executioner.killerCallsign.isBlank() &&
          !existingAll.executioner.survivedToConvergence)
    if (shouldSaveAll) {
      saveAllTimePeakBountySnapshot(snapshot, uid)
    }

    if (hadPvp || snapshot.pvpKills > 0) {
      val existingPvp = getPvpPeakBountySnapshot(uid)
      val shouldSavePvp =
        existingPvp == null ||
          snapshot.bountyReached > existingPvp.bountyReached ||
          (isFinalizedLifeEnd &&
            snapshot.bountyReached == existingPvp.bountyReached &&
            existingPvp.executioner.killerCallsign.isBlank() &&
            !existingPvp.executioner.survivedToConvergence)
      if (shouldSavePvp) {
        savePvpPeakBountySnapshot(snapshot, uid)
      }
    }
  }

  fun getSyndicateServiceHistory(uid: String? = null): List<SyndicateServiceEntry> {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_SYNDICATE_HISTORY_JSON, null) else null
    val raw = prefs.getString(uidKey(KEY_SYNDICATE_HISTORY_JSON, uid), fallback)
    val parsed = mutableListOf<SyndicateServiceEntry>()
    var mutated = false
    if (!raw.isNullOrBlank()) {
      try {
        val arr = JSONArray(raw)
        for (i in 0 until arr.length()) {
          val entry = SyndicateServiceEntry.fromJson(arr.getJSONObject(i))
          val cleanTag = sanitizeSyndicateTag(entry.syndicateTag)
          val cleanName = if (cleanTag.isEmpty() || isGhostSyndicateName(entry.syndicateName)) "Unaffiliated" else entry.syndicateName
          val normalized =
            if (cleanTag != entry.syndicateTag || cleanName != entry.syndicateName) {
              mutated = true
              entry.copy(syndicateTag = cleanTag, syndicateName = cleanName)
            } else {
              entry
            }
          parsed.add(normalized)
        }
      } catch (_: Exception) {}
    }
    if (mutated && parsed.isNotEmpty()) {
      saveSyndicateServiceHistory(parsed, uid)
    }
    if (parsed.isEmpty()) {
      val currentTag = getSyndicateTag(uid)
      val currentName = getSyndicateName(uid)
      val isCustomFounder =
        currentTag.isNotEmpty() &&
          getAllSyndicates().any {
            it.isCustom &&
              it.tag.equals(currentTag, ignoreCase = true) &&
              (uid.isNullOrBlank() || it.ownerId.isBlank() || it.ownerId == uid)
          }
      val commissionFallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_FIRST_COMMISSION_MS, 0L) else 0L
      val joinedMs =
        prefs.getLong(uidKey(KEY_FIRST_COMMISSION_MS, uid), commissionFallback).let { existingMs ->
          if (existingMs > 0L) {
            existingMs
          } else {
            val now = System.currentTimeMillis()
            val ed = prefs.edit().putLong(uidKey(KEY_FIRST_COMMISSION_MS, uid), now)
            if (canUseLegacyUnscopedFallback(uid)) {
              ed.putLong(KEY_FIRST_COMMISSION_MS, now)
            }
            ed.apply()
            now
          }
        }
      val seed =
        SyndicateServiceEntry(
          syndicateTag = currentTag,
          syndicateName = currentName,
          role = if (isCustomFounder) "Founder / Commander" else "Pilot",
          joinedTimestamp = joinedMs,
          leftTimestamp = 0L,
          totalKills = getAllTimeKills(uid),
          peakBountyAchieved = getAllTimeBountyPeak(uid),
          publicGameWins = getConvergencesWon(uid),
        )
      saveSyndicateServiceHistory(listOf(seed), uid)
      return listOf(seed)
    }
    return parsed
  }

  fun saveSyndicateServiceHistory(entries: List<SyndicateServiceEntry>, uid: String? = null) {
    val arr = JSONArray()
    entries.forEach { arr.put(it.toJson()) }
    val json = arr.toString()
    val ed = prefs.edit().putString(uidKey(KEY_SYNDICATE_HISTORY_JSON, uid), json)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_SYNDICATE_HISTORY_JSON, json)
    }
    ed.apply()
  }

  private fun appendSyndicateServiceTransition(
    newTag: String,
    newName: String,
    newRole: String,
    nowMs: Long = System.currentTimeMillis(),
    uid: String? = null,
  ) {
    val currentList = getSyndicateServiceHistory(uid).toMutableList()
    val activeIdx = currentList.indexOfLast { it.leftTimestamp <= 0L }
    if (activeIdx >= 0) {
      val active = currentList[activeIdx]
      if (active.syndicateTag.equals(newTag, ignoreCase = true) && active.role == newRole) {
        return
      }
      currentList[activeIdx] = active.copy(leftTimestamp = nowMs)
    }
    currentList.add(
      SyndicateServiceEntry(
        syndicateTag = newTag,
        syndicateName = newName,
        role = newRole,
        joinedTimestamp = nowMs,
        leftTimestamp = 0L,
        totalKills = 0L,
        peakBountyAchieved = 100L,
        publicGameWins = 0L,
      )
    )
    saveSyndicateServiceHistory(currentList, uid)
  }

  fun recordSyndicateContribution(
    addKills: Long = 0L,
    currentBounty: Long = 100L,
    addPublicWins: Long = 0L,
    uid: String? = null,
  ) {
    val currentList = getSyndicateServiceHistory(uid).toMutableList()
    val activeIdx = currentList.indexOfLast { it.leftTimestamp <= 0L }
    if (activeIdx >= 0) {
      val active = currentList[activeIdx]
      currentList[activeIdx] =
        active.copy(
          totalKills = (active.totalKills + addKills).coerceAtLeast(0L),
          peakBountyAchieved = kotlin.math.max(active.peakBountyAchieved, currentBounty),
          publicGameWins = (active.publicGameWins + addPublicWins).coerceAtLeast(0L),
        )
      saveSyndicateServiceHistory(currentList, uid)
    }
  }

  fun getPlayfieldTextScale(): Float {
    val fallback = prefs.getFloat(KEY_PLAYFIELD_TEXT_SCALE, 1.0f)
    return userSettingsPrefs.getFloat(KEY_PLAYFIELD_TEXT_SCALE, fallback).coerceIn(0.75f, 1.75f)
  }

  fun setPlayfieldTextScale(scale: Float) {
    val clamped = scale.coerceIn(0.75f, 1.75f)
    userSettingsPrefs.edit().putFloat(KEY_PLAYFIELD_TEXT_SCALE, clamped).apply()
  }

  fun getLastSeenChangelogBuild(): Int = userSettingsPrefs.getInt(KEY_LAST_SEEN_CHANGELOG_BUILD, 0)

  fun setLastSeenChangelogBuild(buildNumber: Int) {
    userSettingsPrefs.edit().putInt(KEY_LAST_SEEN_CHANGELOG_BUILD, buildNumber).apply()
  }

  fun getBlockedPilotUids(): Set<String> {
    val raw = prefs.getString(KEY_BLOCKED_PILOT_UIDS, "") ?: ""
    return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
  }

  fun blockPilot(uid: String) {
    if (uid.isBlank()) return
    val next = getBlockedPilotUids() + uid.trim()
    prefs.edit().putString(KEY_BLOCKED_PILOT_UIDS, next.joinToString(",")).apply()
  }

  fun unblockPilot(uid: String) {
    val next = getBlockedPilotUids() - uid.trim()
    prefs.edit().putString(KEY_BLOCKED_PILOT_UIDS, next.joinToString(",")).apply()
  }

  fun reportPilot(uid: String, callsign: String, reason: String = "In-Game Comms / Conduct"): Int {
    val raw = prefs.getString(KEY_REPORTED_PILOTS_JSON, "[]") ?: "[]"
    val arr =
      try {
        JSONArray(raw)
      } catch (_: Exception) {
        JSONArray()
      }
    arr.put(
      JSONObject().apply {
        put("uid", uid)
        put("callsign", callsign)
        put("reason", reason)
        put("timestampMs", System.currentTimeMillis())
      }
    )
    prefs.edit().putString(KEY_REPORTED_PILOTS_JSON, arr.toString()).apply()
    return arr.length()
  }

  /**
   * Returns up to 5 private custom channels for [syndicateTag], always starting with "#general" at index 0.
   * Defaults to listOf("#general", "#tactics", "#war-room").
   */
  fun getSyndicateCustomChannels(syndicateTag: String = getSyndicateTag()): List<String> {
    val cleanTag = syndicateTag.trim().uppercase(Locale.US)
    if (cleanTag.isEmpty() || cleanTag == "SOLO") {
      return listOf("#general", "#tactics", "#war-room")
    }
    val raw = prefs.getString("${KEY_SYNDICATE_CHANNELS_PREFIX}$cleanTag", null)
    if (raw.isNullOrBlank()) {
      return listOf("#general", "#tactics", "#war-room")
    }
    val parsed = mutableListOf<String>()
    try {
      val arr = JSONArray(raw)
      for (i in 0 until arr.length()) {
        val ch = normalizeChannelName(arr.optString(i, ""))
        if (ch.isNotEmpty() && parsed.none { it.equals(ch, ignoreCase = true) }) {
          parsed.add(ch)
        }
      }
    } catch (_: Exception) {}
    parsed.removeAll { it.equals("#general", ignoreCase = true) }
    parsed.add(0, "#general")
    return parsed.take(5)
  }

  /**
   * Saves up to 5 clean `#channel-name` strings for [syndicateTag], always keeping `"#general"` at index 0.
   */
  fun setSyndicateCustomChannels(syndicateTag: String, channels: List<String>) {
    val cleanTag = syndicateTag.trim().uppercase(Locale.US)
    if (cleanTag.isEmpty()) return
    val sanitized = mutableListOf("#general")
    for (raw in channels) {
      val norm = normalizeChannelName(raw)
      if (norm.isNotEmpty() && sanitized.none { it.equals(norm, ignoreCase = true) }) {
        sanitized.add(norm)
      }
      if (sanitized.size >= 5) break
    }
    val arr = JSONArray()
    sanitized.forEach { arr.put(it) }
    prefs.edit().putString("${KEY_SYNDICATE_CHANNELS_PREFIX}$cleanTag", arr.toString()).apply()
  }

  private fun normalizeChannelName(raw: String): String {
    val stripped =
      raw
        .trim()
        .lowercase(Locale.US)
        .removePrefix("#")
        .replace(Regex("[^a-z0-9_-]"), "-")
        .replace(Regex("-+"), "-")
        .trim('-')
        .take(18)
    return if (stripped.isEmpty()) "" else "#$stripped"
  }

  fun getSyndicateInvitedGuests(syndicateTag: String = getSyndicateTag()): Set<String> {
    val cleanTag = syndicateTag.trim().uppercase(Locale.US)
    if (cleanTag.isEmpty() || cleanTag == "SOLO") return emptySet()
    val raw = prefs.getString("${KEY_SYNDICATE_GUESTS_PREFIX}$cleanTag", "") ?: ""
    return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("__") }.toSet()
  }

  fun inviteGuestToSyndicateChannels(syndicateTag: String, guestCallsign: String) {
    val cleanTag = syndicateTag.trim().uppercase(Locale.US)
    val cleanGuest = guestCallsign.trim().take(20)
    if (cleanTag.isEmpty() || cleanTag == "SOLO" || cleanGuest.isEmpty()) return
    val existing = getSyndicateInvitedGuests(cleanTag).toMutableList()
    if (existing.none { it.equals(cleanGuest, ignoreCase = true) }) {
      existing.add(cleanGuest)
      prefs.edit().putString("${KEY_SYNDICATE_GUESTS_PREFIX}$cleanTag", existing.joinToString(",")).apply()
    }
  }

  fun revokeGuestFromSyndicateChannels(syndicateTag: String, guestCallsign: String) {
    val cleanTag = syndicateTag.trim().uppercase(Locale.US)
    val cleanGuest = guestCallsign.trim()
    if (cleanTag.isEmpty() || cleanGuest.isEmpty()) return
    val remaining =
      getSyndicateInvitedGuests(cleanTag).filterNot { it.equals(cleanGuest, ignoreCase = true) }
    prefs.edit().putString("${KEY_SYNDICATE_GUESTS_PREFIX}$cleanTag", remaining.joinToString(",")).apply()
  }

  fun canAccessSyndicateChannels(
    pilotSyndicateTag: String,
    pilotCallsign: String,
    targetSyndicateTag: String,
  ): Boolean {
    if (isGuestBypassEnabled()) return false
    val targetClean = sanitizeSyndicateTag(targetSyndicateTag)
    if (targetClean.isEmpty() || targetClean in NON_PLAYER_SYNDICATE_TAGS) return false
    val pilotClean = sanitizeSyndicateTag(pilotSyndicateTag)
    if (pilotClean == targetClean) return true
    return getSyndicateInvitedGuests(targetClean).any {
      it.equals(pilotCallsign.trim(), ignoreCase = true)
    }
  }

  fun getSyndicateWarRecord(tag: String = getSyndicateTag()): SyndicateWarRecord {
    val cleanTag = tag.trim().uppercase(Locale.US).ifEmpty { "SOLO" }
    val raw = prefs.getString(KEY_SYNDICATE_WAR_RECORDS_JSON, "{}") ?: "{}"
    try {
      val root = JSONObject(raw)
      val obj = root.optJSONObject(cleanTag)
      if (obj != null) {
        return SyndicateWarRecord.fromJson(cleanTag, obj)
      }
    } catch (_: Exception) {}
    return SyndicateWarRecord(cleanTag, warTrophies = 1000, warWins = 0, warLosses = 0, warStreak = 0)
  }

  fun recordSyndicateWarOutcome(
    tag: String = getSyndicateTag(),
    won: Boolean,
    trophyDelta: Int = if (won) 25 else -15,
  ): SyndicateWarRecord {
    val cleanTag = tag.trim().uppercase(Locale.US).ifEmpty { "SOLO" }
    val current = getSyndicateWarRecord(cleanTag)
    val signedDelta = if (won) kotlin.math.abs(trophyDelta) else -kotlin.math.abs(trophyDelta)
    val updated =
      SyndicateWarRecord(
        tag = cleanTag,
        warTrophies = (current.warTrophies + signedDelta).coerceAtLeast(0),
        warWins = current.warWins + (if (won) 1 else 0),
        warLosses = current.warLosses + (if (won) 0 else 1),
        warStreak = if (won) current.warStreak + 1 else 0,
      )
    val raw = prefs.getString(KEY_SYNDICATE_WAR_RECORDS_JSON, "{}") ?: "{}"
    val root =
      try {
        JSONObject(raw)
      } catch (_: Exception) {
        JSONObject()
      }
    root.put(cleanTag, updated.toJson())
    prefs.edit().putString(KEY_SYNDICATE_WAR_RECORDS_JSON, root.toString()).apply()
    return updated
  }

  /**
   * Master Fresh-Start Wipe:
   * Clears all combat stats, 5 XP sources, peak snapshots, Squadron tiers, active Squadron,
   * custom friends, custom Syndicates, Syndicate service history, custom Syndicate channels/guests/crests,
   * Syndicate War Trophy records, and custom modular ship slots (Frame A..E) while resetting Rift Shards
   * to RiftBillingManager.effectiveShardBalance(150L).
   * Preserves Sworn Pilot callsigns and all user audio/BPM/Music Forge preferences in userSettingsPrefs.
   */
  private fun unscopedLegacyPilotKeys(): Set<String> {
    val keys = linkedSetOf(
      KEY_SYNDICATE_TAG,
      KEY_SYNDICATE_NAME,
      KEY_SYNDICATE_LOCK_UNTIL_MS,
      KEY_ARMADA_NAME,
      KEY_CUSTOM_FRIENDS_JSON,
      KEY_SHIP_ID,
      KEY_MODE,
      KEY_SYNDICATE_WAR_RECORDS_JSON,
      KEY_PVP_KILLS,
      KEY_PVP_DEATHS,
      KEY_PVP_BOUNTY_PEAK,
      KEY_ALL_KILLS,
      KEY_ALL_DEATHS,
      KEY_ALL_BOUNTY_PEAK,
      KEY_CONVERGENCES_WON,
      KEY_HVT_ELIMINATIONS,
      KEY_GREENS_COLLECTED,
      KEY_XP_BUFFS,
      KEY_XP_DAMAGE,
      KEY_XP_ACCURACY,
      KEY_XP_BOUNTY_EARNED,
      KEY_XP_BOUNTY_KILLED,
      KEY_RIFT_SHARDS,
      KEY_HIGHEST_MILESTONE_LVL,
      KEY_SPENT_CUSTOM_POINTS,
      KEY_UNLOCKED_EXTRA_SLOTS,
      KEY_AI_DESIGN_TOKENS,
      KEY_ACTIVE_CUSTOM_SLOT_ID,
      KEY_SLOT_B_UNLOCKED,
      KEY_SLOT_C_UNLOCKED,
      KEY_SLOT_D_UNLOCKED,
      KEY_SLOT_E_UNLOCKED,
      KEY_ALL_TIME_PEAK_SNAPSHOT,
      KEY_PVP_PEAK_SNAPSHOT,
      KEY_SYNDICATE_HISTORY_JSON,
      KEY_FIRST_COMMISSION_MS,
      KEY_LIVE_RESONANCE,
      KEY_PEAK_RESONANCE,
      KEY_RESONANCE_MIGRATED,
      KEY_SHIP_RESONANCE_MIGRATED,
      KEY_DAILY_DIRECTIVES_UTC_DAY,
      KEY_DAILY_DIRECTIVE_REROLL_USED,
      KEY_DAILY_SWEEP_CLAIMED,
      KEY_SWORN_PRACTICE_TUTORIAL_DONE,
      KEY_RECENT_SHIP_LIVES_JSON,
      KEY_MATCHES_PLAYED,
      KEY_MATCHES_LOST,
      KEY_CAREER_ASSISTS,
      KEY_CAREER_SHOTS_FIRED,
      KEY_CAREER_SHOTS_HIT,
      KEY_RIFT_CAPTURES,
      KEY_PROG_UPDATED_AT_MS,
      "cosmetic_unlocked_FRAME_SLOT_PURCHASE_2",
      "cosmetic_equipped_HULL_TRIM",
      "cosmetic_equipped_KILL_FINISHER",
      "cosmetic_equipped_WARP_SIGNATURE",
      "cosmetic_equipped_HVT_HALO",
    )
    for (slot in 0..2) {
      keys.add("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}$slot")
      keys.add("${KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX}$slot")
      keys.add("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}$slot")
    }
    for (tier in 1..5) {
      keys.add("armada_tier_${tier}_kills")
      keys.add("armada_tier_${tier}_bounty")
    }
    for (skinId in 0..5) {
      keys.add("cosmetic_unlocked_HULL_TRIM_$skinId")
      keys.add("cosmetic_unlocked_SHIP_SKIN_PURCHASE_$skinId")
    }
    for (finId in 0..5) {
      keys.add("cosmetic_unlocked_KILL_FINISHER_$finId")
    }
    for (styleId in 0..4) {
      keys.add("cosmetic_unlocked_WARP_SIGNATURE_$styleId")
      keys.add("cosmetic_unlocked_HVT_HALO_$styleId")
    }
    for (shipId in 1..10) {
      for (cat in listOf("HULL_TRIM", "KILL_FINISHER", "HVT_HALO")) {
        keys.add("cosmetic_ship_${shipId}_equipped_$cat")
      }
      for (skinId in 1..5) {
        keys.add("cosmetic_ship_${shipId}_HULL_TRIM_$skinId")
      }
      for (finId in 1..5) {
        keys.add("cosmetic_ship_${shipId}_KILL_FINISHER_$finId")
      }
      for (haloId in 1..4) {
        keys.add("cosmetic_ship_${shipId}_HVT_HALO_$haloId")
      }
      keys.add(shipResonanceBaseKey(shipId))
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_lives")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_total")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_last")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_max")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_min")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_best")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_bot_lives")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_bot_total")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_bot_last")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_bot_max")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_bot_best")
      keys.add("ship_survival_${shipId}_pilot_lives")
      keys.add("ship_survival_${shipId}_pilot_sec")
      keys.add("ship_survival_${shipId}_pilot_last")
      keys.add("ship_survival_${shipId}_pilot_max")
      keys.add("ship_survival_${shipId}_pilot_min")
      keys.add("ship_survival_${shipId}_bot_lives")
      keys.add("ship_survival_${shipId}_bot_sec")
      keys.add("ship_survival_${shipId}_bot_last")
      keys.add("ship_survival_${shipId}_bot_max")
    }
    keys.add("${KEY_SHIP_SURVIVAL_PREFIX}overall_lives")
    keys.add("${KEY_SHIP_SURVIVAL_PREFIX}overall_total")
    keys.add("${KEY_SHIP_SURVIVAL_PREFIX}overall_last")
    keys.add("${KEY_SHIP_SURVIVAL_PREFIX}overall_max")
    keys.add("ship_survival_overall_pilot_lives")
    keys.add("ship_survival_overall_pilot_sec")
    keys.add("ship_survival_overall_bot_lives")
    keys.add("ship_survival_overall_bot_sec")
    for (slotId in com.example.engine.CustomShipLoadoutSlot.ALL_SLOT_IDS) {
      keys.add("${KEY_CUSTOM_SLOT_PREFIX}_$slotId")
      keys.add("${KEY_CUSTOM_SLOT_PREFIX}_${legacySlotKeySuffix(slotId)}")
    }
    return keys
  }

  private fun clearChargedShipForPilot(resolvedUid: String, clearUnscoped: Boolean) {
    val cleanUid = resolvedUid.trim()
    val ed = chargedShipPrefs.edit()
    if (cleanUid.isNotEmpty()) {
      ed.remove("hub_charged_ship_$cleanUid")
      ed.remove("charged_ship_$cleanUid")
    }
    if (clearUnscoped) {
      ed.remove("hub_charged_ship")
      ed.remove("hub_charged_ship_local")
      ed.remove("charged_ship_local")
    }
    ed.apply()
  }

  fun wipeAllStatsArmadasAndSyndicates(uid: String? = null) {
    val resolvedUid =
      uid?.trim()?.takeIf { it.isNotEmpty() }
        ?: if (isGuestBypassEnabled()) getOrCreatePermanentDeviceUid().trim() else ""
    val hasUid = resolvedUid.isNotEmpty()
    val scopedUidArg: String? = if (hasUid) resolvedUid else null
    val clearUnscoped = resolvedUid.isEmpty() || canUseLegacyUnscopedFallback(resolvedUid)
    val isDrifter = hasUid && isDrifterOrEphemeralUid(resolvedUid)
    val preservedCallsign =
      if (isDrifter || !isGuestBypassEnabled()) getCallsign(scopedUidArg) else null
    val preservedChangeCount = getCallsignChangeCount(scopedUidArg)
    val preservedChosenFlag = hasChosenInitialCallsign(scopedUidArg)
    val protectedGlobalKeys = setOf(KEY_PRIMARY_SWORN_UID, KEY_CUSTOM_SYNDICATES_JSON, KEY_DEVICE_UID, KEY_GUEST_BYPASS)
    val unscopedKeys = if (clearUnscoped) unscopedLegacyPilotKeys() else emptySet()

    val editor = prefs.edit()
    val uidSuffix = if (hasUid) "_$resolvedUid" else ""
    val overallSurvivalPrefix = if (hasUid) "${KEY_SHIP_SURVIVAL_PREFIX}overall_${resolvedUid}_" else ""
    for (key in prefs.all.keys) {
      if (key in protectedGlobalKeys) continue
      val matchesTargetUid =
        hasUid && (key.endsWith(uidSuffix) || key.startsWith(overallSurvivalPrefix))
      val matchesLegacyUnscoped = clearUnscoped && key in unscopedKeys
      if (matchesTargetUid || matchesLegacyUnscoped) {
        editor.remove(key)
      }
    }

    fun putScopedLong(baseKey: String, value: Long) {
      if (hasUid) editor.putLong(uidKey(baseKey, scopedUidArg), value)
      if (clearUnscoped) editor.putLong(baseKey, value)
    }

    fun putScopedInt(baseKey: String, value: Int) {
      if (hasUid) editor.putInt(uidKey(baseKey, scopedUidArg), value)
      if (clearUnscoped) editor.putInt(baseKey, value)
    }

    fun putScopedBoolean(baseKey: String, value: Boolean) {
      if (hasUid) editor.putBoolean(uidKey(baseKey, scopedUidArg), value)
      if (clearUnscoped) editor.putBoolean(baseKey, value)
    }

    fun putScopedString(baseKey: String, value: String) {
      if (hasUid) editor.putString(uidKey(baseKey, scopedUidArg), value)
      if (clearUnscoped) editor.putString(baseKey, value)
    }

    // Combat stats
    putScopedLong(KEY_PVP_KILLS, 0L)
    putScopedLong(KEY_PVP_DEATHS, 0L)
    putScopedLong(KEY_PVP_BOUNTY_PEAK, 100L)
    putScopedLong(KEY_ALL_KILLS, 0L)
    putScopedLong(KEY_ALL_DEATHS, 0L)
    putScopedLong(KEY_ALL_BOUNTY_PEAK, 100L)
    putScopedLong(KEY_CONVERGENCES_WON, 0L)
    putScopedLong(KEY_HVT_ELIMINATIONS, 0L)
    putScopedLong(KEY_GREENS_COLLECTED, 0L)
    putScopedLong(KEY_MATCHES_PLAYED, 0L)
    putScopedLong(KEY_MATCHES_LOST, 0L)
    putScopedLong(KEY_CAREER_ASSISTS, 0L)
    putScopedLong(KEY_CAREER_SHOTS_FIRED, 0L)
    putScopedLong(KEY_CAREER_SHOTS_HIT, 0L)
    putScopedLong(KEY_RIFT_CAPTURES, 0L)

    // Progression & Rift Shards
    val effectiveShards = RiftBillingManager.effectiveShardBalance(30L)
    putScopedLong(KEY_XP_BUFFS, 0L)
    putScopedLong(KEY_XP_DAMAGE, 0L)
    putScopedLong(KEY_XP_ACCURACY, 0L)
    putScopedLong(KEY_XP_BOUNTY_EARNED, 0L)
    putScopedLong(KEY_XP_BOUNTY_KILLED, 0L)
    putScopedLong(KEY_RIFT_SHARDS, effectiveShards)
    putScopedInt(KEY_HIGHEST_MILESTONE_LVL, 1)
    putScopedInt(KEY_SPENT_CUSTOM_POINTS, 0)
    putScopedInt(KEY_UNLOCKED_EXTRA_SLOTS, 0)
    putScopedInt(KEY_AI_DESIGN_TOKENS, 0)
    putScopedInt(KEY_LIVE_RESONANCE, 0)
    putScopedInt(KEY_PEAK_RESONANCE, 0)
    putScopedBoolean(KEY_RESONANCE_MIGRATED, true)
    putScopedBoolean(KEY_SHIP_RESONANCE_MIGRATED, true)
    putScopedLong(KEY_DAILY_DIRECTIVES_UTC_DAY, -1L)
    putScopedBoolean(KEY_DAILY_DIRECTIVE_REROLL_USED, false)
    putScopedBoolean(KEY_DAILY_SWEEP_CLAIMED, false)
    for (slot in 0..2) {
      putScopedInt("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}$slot", 0)
      putScopedBoolean("${KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX}$slot", false)
      putScopedInt("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}$slot", 0)
    }

    for (tier in 1..5) {
      putScopedLong("armada_tier_${tier}_kills", 0L)
      putScopedLong("armada_tier_${tier}_bounty", 100L)
    }
    if (clearUnscoped) {
      editor.putString(KEY_SYNDICATE_WAR_RECORDS_JSON, "{}")
    }

    // Active Squadron, verified Friends, Syndicate membership & Frame slots (never wipes KEY_CUSTOM_SYNDICATES_JSON)
    putScopedString(KEY_ARMADA_NAME, "")
    putScopedString(KEY_CUSTOM_FRIENDS_JSON, "[]")
    putScopedString(KEY_SYNDICATE_HISTORY_JSON, "[]")
    putScopedLong(KEY_SYNDICATE_LOCK_UNTIL_MS, 0L)
    if (isDrifter) {
      editor.putString("${KEY_SYNDICATE_TAG}_$resolvedUid", "RFT")
      editor.putString("${KEY_SYNDICATE_NAME}_$resolvedUid", "Rift Drifters")
    } else {
      putScopedString(KEY_SYNDICATE_TAG, "")
      putScopedString(KEY_SYNDICATE_NAME, "Unaffiliated")
    }
    putScopedBoolean(KEY_SLOT_B_UNLOCKED, false)
    putScopedBoolean(KEY_SLOT_C_UNLOCKED, false)
    putScopedBoolean(KEY_SLOT_D_UNLOCKED, false)
    putScopedBoolean(KEY_SLOT_E_UNLOCKED, false)
    putScopedString(KEY_ACTIVE_CUSTOM_SLOT_ID, "Frame A")
    putScopedBoolean(KEY_SWORN_PRACTICE_TUTORIAL_DONE, false)

    if (!preservedCallsign.isNullOrBlank() && preservedCallsign != "COMMANDER") {
      if (hasUid) editor.putString(uidKey(KEY_CALLSIGN, scopedUidArg), preservedCallsign)
      if (clearUnscoped && !isDrifter) editor.putString(KEY_CALLSIGN, preservedCallsign)
    }
    if (!isDrifter) {
      if (hasUid) {
        editor.putInt(uidKey(KEY_CALLSIGN_CHANGE_COUNT, scopedUidArg), preservedChangeCount)
        editor.putBoolean(uidKey(KEY_INITIAL_CALLSIGN_CHOSEN, scopedUidArg), preservedChosenFlag)
      }
      if (clearUnscoped) {
        editor.putInt(KEY_CALLSIGN_CHANGE_COUNT, preservedChangeCount)
        editor.putBoolean(KEY_INITIAL_CALLSIGN_CHOSEN, preservedChosenFlag)
      }
    }
    editor.apply()

    // Reset Custom Modular Ship Slots (Frame A through Frame E) to default state for target pilot
    for (slotId in com.example.engine.CustomShipLoadoutSlot.ALL_SLOT_IDS) {
      saveCustomShipSlot(com.example.engine.CustomShipLoadoutSlot.defaultSlot(slotId), scopedUidArg)
    }

    clearHubTapTelemetryHistory()
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_BUFFER, "").apply()
    clearChargedShipForPilot(resolvedUid, clearUnscoped)
  }

  /**
   * Resets local pilot progression, combat stats, Syndicate/Squadron affiliation, and verified Friends
   * for the specified [uid] without wiping other Google accounts on shared devices.
   * Preserves permanent Shard purchases (Frame B and Ship Skins 1..5), the target pilot's callsign,
   * rename counter, initial callsign flag, custom Syndicate directory, and user audio/visual settings.
   */
  fun resetAllLocalPilotData(uid: String? = null) {
    val resolvedUid =
      uid?.trim()?.takeIf { it.isNotEmpty() }
        ?: if (isGuestBypassEnabled()) getOrCreatePermanentDeviceUid().trim() else ""
    val hasUid = resolvedUid.isNotEmpty()
    val scopedUidArg: String? = if (hasUid) resolvedUid else null
    val clearUnscoped = resolvedUid.isEmpty() || canUseLegacyUnscopedFallback(resolvedUid)
    val guestBypass = isGuestBypassEnabled()
    val isDrifter = hasUid && isDrifterOrEphemeralUid(resolvedUid)
    val preservedCallsign =
      if (isDrifter || !guestBypass) getCallsign(scopedUidArg) else null
    val preservedChangeCount = getCallsignChangeCount(scopedUidArg)
    val preservedChosenFlag = if (!guestBypass && !isDrifter) hasChosenInitialCallsign(scopedUidArg) else false
    val preservedFrameBOwned =
      !isDrifter &&
        (isCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, 1, scopedUidArg) ||
          isCustomSlotUnlocked("Frame B", scopedUidArg))
    val preservedOwnedHullSkins =
      if (!isDrifter) {
        (1..5).filter { skinId -> isCosmeticUnlocked("HULL_TRIM", skinId, 1, scopedUidArg) }
      } else {
        emptyList()
      }
    val preservedPerShipPaid =
      if (!isDrifter) {
        buildList {
          for (sid in 1..10) {
            for (skinId in 1..5) {
              val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem("HULL_TRIM", skinId)
              if (
                item != null &&
                  com.example.engine.RiftProgressionCatalog.isPaidPerShipCosmetic(item) &&
                  isShipCosmeticUnlocked("HULL_TRIM", skinId, sid, scopedUidArg)
              ) {
                add(Triple(sid, "HULL_TRIM", skinId))
              }
            }
            if (isShipCosmeticUnlocked("KILL_FINISHER", 5, sid, scopedUidArg)) {
              add(Triple(sid, "KILL_FINISHER", 5))
            }
            if (isShipCosmeticUnlocked("HVT_HALO", 4, sid, scopedUidArg)) {
              add(Triple(sid, "HVT_HALO", 4))
            }
          }
        }
      } else {
        emptyList()
      }

    val protectedGlobalKeys = setOf(KEY_PRIMARY_SWORN_UID, KEY_CUSTOM_SYNDICATES_JSON, KEY_DEVICE_UID, KEY_GUEST_BYPASS)
    val unscopedKeys = if (clearUnscoped) unscopedLegacyPilotKeys() else emptySet()
    val uidSuffix = if (hasUid) "_$resolvedUid" else ""
    val overallSurvivalPrefix = if (hasUid) "${KEY_SHIP_SURVIVAL_PREFIX}overall_${resolvedUid}_" else ""

    val editor = prefs.edit()
    for (key in prefs.all.keys) {
      if (key in protectedGlobalKeys) continue
      val matchesTargetUid =
        hasUid && (key.endsWith(uidSuffix) || key.startsWith(overallSurvivalPrefix))
      val matchesLegacyUnscoped = clearUnscoped && key in unscopedKeys
      if (matchesTargetUid || matchesLegacyUnscoped) {
        editor.remove(key)
      }
    }
    editor.apply()

    clearChargedShipForPilot(resolvedUid, clearUnscoped)
    clearHubTapTelemetryHistory()
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_BUFFER, "").apply()
    getOrCreatePermanentDeviceUid()
    setRiftShards(RiftBillingManager.effectiveShardBalance(30L), scopedUidArg)

    if (isDrifter) {
      val drifterEditor =
        prefs
          .edit()
          .putString("${KEY_SYNDICATE_TAG}_$resolvedUid", "RFT")
          .putString("${KEY_SYNDICATE_NAME}_$resolvedUid", "Rift Drifters")
      if (!preservedCallsign.isNullOrBlank()) {
        drifterEditor.putString("${KEY_CALLSIGN}_$resolvedUid", preservedCallsign)
      }
      drifterEditor.apply()
    } else {
      // Restore permanent Shard purchases (Frame B and per-ship paid cosmetics) for this Sworn Pilot
      if (preservedFrameBOwned) {
        setCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, true, scopedUidArg)
        setCustomSlotUnlocked("Frame B", true, scopedUidArg)
      }
      for (skinId in preservedOwnedHullSkins) {
        setCosmeticUnlocked("HULL_TRIM", skinId, true, scopedUidArg)
        setCosmeticUnlocked("SHIP_SKIN_PURCHASE", skinId, true, scopedUidArg)
      }
      for ((sid, cat, itemId) in preservedPerShipPaid) {
        setShipCosmeticUnlocked(cat, itemId, sid, true, scopedUidArg)
      }

      if (!guestBypass) {
        val restoreEditor = prefs.edit()
        if (!preservedCallsign.isNullOrBlank() && preservedCallsign != "COMMANDER") {
          if (hasUid) restoreEditor.putString(uidKey(KEY_CALLSIGN, scopedUidArg), preservedCallsign)
          if (clearUnscoped) restoreEditor.putString(KEY_CALLSIGN, preservedCallsign)
        }
        if (hasUid) {
          restoreEditor.putInt(uidKey(KEY_CALLSIGN_CHANGE_COUNT, scopedUidArg), preservedChangeCount)
          restoreEditor.putBoolean(uidKey(KEY_INITIAL_CALLSIGN_CHOSEN, scopedUidArg), preservedChosenFlag)
        }
        if (clearUnscoped) {
          restoreEditor.putInt(KEY_CALLSIGN_CHANGE_COUNT, preservedChangeCount)
          restoreEditor.putBoolean(KEY_INITIAL_CALLSIGN_CHOSEN, preservedChosenFlag)
        }
        restoreEditor.apply()
      }
    }

    touchProgUpdatedAtMs(scopedUidArg)
  }

  private fun cleanShipNameForId(shipId: Int): String =
    when (shipId) {
      1 -> "Pulsar"
      4 -> "Quasar"
      5 -> "Orion"
      6 -> "Umbra"
      7 -> "Solaris"
      8 -> "Manta"
      9 -> "Eclipse"
      else -> "Rift Frame"
    }

  fun getFavoriteOverwatchRiftKey(): String =
    (userSettingsPrefs.getString("favorite_overwatch_rift_key", "") ?: "").trim()

  fun setFavoriteOverwatchRiftKey(key: String) {
    userSettingsPrefs.edit().putString("favorite_overwatch_rift_key", key.trim()).apply()
  }

  fun hasCompletedSwornPracticeTutorial(uid: String? = null): Boolean {
    if (isGuestBypassEnabled()) return false
    return if (!uid.isNullOrBlank()) {
      val fallback =
        if (canUseLegacyUnscopedFallback(uid)) {
          prefs.getBoolean(KEY_SWORN_PRACTICE_TUTORIAL_DONE, false)
        } else {
          false
        }
      prefs.getBoolean(uidKey(KEY_SWORN_PRACTICE_TUTORIAL_DONE, uid), fallback)
    } else {
      prefs.getBoolean(KEY_SWORN_PRACTICE_TUTORIAL_DONE, false)
    }
  }

  fun setCompletedSwornPracticeTutorial(completed: Boolean, uid: String? = null) {
    if (isGuestBypassEnabled()) return
    val editor = prefs.edit()
    if (!uid.isNullOrBlank()) {
      editor.putBoolean(uidKey(KEY_SWORN_PRACTICE_TUTORIAL_DONE, uid), completed)
    }
    if (uid.isNullOrBlank() || canUseLegacyUnscopedFallback(uid)) {
      editor.putBoolean(KEY_SWORN_PRACTICE_TUTORIAL_DONE, completed)
    }
    editor.apply()
  }

  /**
   * Returns true whenever entry should bypass NEXUS and deploy directly into the solo Practice Rift:
   * - Every [RFT] Drifter session (!isGoogleAuthenticated || isGuestBypassEnabled())
   * - First-time Sworn Pilots (!hasCompletedSwornPracticeTutorial(uid))
   */
  fun shouldAutoEnterPracticeRiftOnEntry(
    isGoogleAuthenticated: Boolean,
    uid: String? = null,
  ): Boolean {
    if (!isGoogleAuthenticated || isGuestBypassEnabled()) return true
    return !hasCompletedSwornPracticeTutorial(uid)
  }

  fun getProgUpdatedAtMs(uid: String? = null): Long {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_PROG_UPDATED_AT_MS, 0L) else 0L
    return prefs.getLong(uidKey(KEY_PROG_UPDATED_AT_MS, uid), fallback).coerceAtLeast(0L)
  }

  private fun touchProgUpdatedAtMs(uid: String? = null, timestampMs: Long = System.currentTimeMillis()): Long {
    val cleanTs = timestampMs.coerceAtLeast(0L)
    val ed = prefs.edit().putLong(uidKey(KEY_PROG_UPDATED_AT_MS, uid), cleanTs)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putLong(KEY_PROG_UPDATED_AT_MS, cleanTs)
    }
    ed.apply()
    return cleanTs
  }

  fun exportCloudProgressionJson(uid: String): String {
    if (uid.isBlank() || isDrifterOrEphemeralUid(uid)) return ""
    val existingProgTs = getProgUpdatedAtMs(uid)
    val localProgUpdatedAtMs =
      if (existingProgTs > 0L) existingProgTs else touchProgUpdatedAtMs(uid, System.currentTimeMillis())
    val obj = JSONObject()
    obj.put("uid", uid)
    obj.put("sessionInstanceId", SESSION_INSTANCE_ID)
    obj.put("progUpdatedAtMs", localProgUpdatedAtMs)
    obj.put("xpBuffs", getXpFromBuffs(uid))
    obj.put("xpDamage", getXpFromDamage(uid))
    obj.put("xpAccuracy", getXpFromAccuracy(uid))
    obj.put("xpEarned", getXpFromBountyEarned(uid))
    obj.put("xpKilled", getXpFromBountyKilled(uid))
    obj.put("liveRes", getLiveResonance(uid))
    obj.put("peakRes", getPeakResonance(uid))
    obj.put("shards", getRiftShards(uid))
    obj.put("milestoneLvl", getHighestMilestoneLevelClaimed(uid))
    obj.put("extraSlots", getUnlockedExtraSlots(uid))
    obj.put("shipId", getPreferredShipId(uid))
    obj.put("activeSlot", getActiveCustomSlotId(uid))
    obj.put("pvpKills", getPvpKills(uid))
    obj.put("pvpDeaths", getPvpDeaths(uid))
    obj.put("pvpPeak", getPvpBountyPeak(uid))
    obj.put("allKills", getAllTimeKills(uid))
    obj.put("allDeaths", getAllTimeDeaths(uid))
    obj.put("allPeak", getAllTimeBountyPeak(uid))
    obj.put("wins", getConvergencesWon(uid))
    obj.put("hvts", getHvtEliminations(uid))
    obj.put("greens", getGreensCollected(uid))
    obj.put("matchesPlayed", getMatchesPlayed(uid))
    obj.put("matchesLost", getMatchesLost(uid))
    obj.put("assists", getCareerAssists(uid))
    obj.put("shotsFired", getCareerShotsFired(uid))
    obj.put("shotsHit", getCareerShotsHit(uid))
    obj.put("riftCaptures", getRiftCaptures(uid))
    val shipResObj = JSONObject()
    for (id in 1..10) {
      shipResObj.put(id.toString(), getShipResonance(id, uid))
    }
    obj.put("shipRes", shipResObj)
    val slotsObj = JSONObject()
    for (slotId in com.example.engine.CustomShipLoadoutSlot.ALL_SLOT_IDS) {
      slotsObj.put(slotId, getCustomShipSlot(slotId, uid).toJsonString())
    }
    obj.put("slots", slotsObj)
    obj.put(
      "frameBPurchased",
      isCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, 1, uid) || isCustomSlotUnlocked("Frame B", uid),
    )
    val ownedHullSkinsArr = JSONArray()
    for (skinId in 1..5) {
      if (isCosmeticUnlocked("HULL_TRIM", skinId, 1, uid)) {
        ownedHullSkinsArr.put(skinId)
      }
    }
    obj.put("ownedHullSkins", ownedHullSkinsArr)
    val equippedCosmeticsObj =
      JSONObject().apply {
        put("HULL_TRIM", getEquippedCosmeticId("HULL_TRIM", uid))
        put("KILL_FINISHER", getEquippedCosmeticId("KILL_FINISHER", uid))
        put("WARP_SIGNATURE", 0)
        put("HVT_HALO", getEquippedCosmeticId("HVT_HALO", uid))
      }
    obj.put("equippedCosmetics", equippedCosmeticsObj)
    val ownedPerShipObj = JSONObject()
    val equippedPerShipObj = JSONObject()
    for (sid in 1..10) {
      val ownedList = JSONArray()
      for (skinId in 1..5) {
        val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem("HULL_TRIM", skinId)
        if (
          item != null &&
            com.example.engine.RiftProgressionCatalog.isPaidPerShipCosmetic(item) &&
            isShipCosmeticUnlocked("HULL_TRIM", skinId, sid, uid)
        ) {
          ownedList.put("HULL_TRIM:$skinId")
        }
      }
      if (isShipCosmeticUnlocked("KILL_FINISHER", 5, sid, uid)) {
        ownedList.put("KILL_FINISHER:5")
      }
      if (isShipCosmeticUnlocked("HVT_HALO", 4, sid, uid)) {
        ownedList.put("HVT_HALO:4")
      }
      if (ownedList.length() > 0) {
        ownedPerShipObj.put(sid.toString(), ownedList)
      }
      val shipEquip =
        JSONObject().apply {
          put("HULL_TRIM", getEquippedShipCosmeticId("HULL_TRIM", sid, uid))
          put("KILL_FINISHER", getEquippedShipCosmeticId("KILL_FINISHER", sid, uid))
          put("HVT_HALO", getEquippedShipCosmeticId("HVT_HALO", sid, uid))
        }
      equippedPerShipObj.put(sid.toString(), shipEquip)
    }
    obj.put("ownedPerShipCosmetics", ownedPerShipObj)
    obj.put("equippedPerShipCosmetics", equippedPerShipObj)
    val lockFallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_SYNDICATE_LOCK_UNTIL_MS, 0L) else 0L
    val lockUntilMs = prefs.getLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), lockFallback).coerceAtLeast(0L)
    obj.put("syndicateDecisionMade", hasExplicitSyndicateDecision(uid))
    obj.put("syndicateTag", getSyndicateTag(uid))
    obj.put("syndicateName", getSyndicateName(uid))
    obj.put("syndicateLockUntilMs", lockUntilMs)
    obj.put("shipSurvival", exportShipSurvivalJsonObject(uid))
    obj.put("updatedAtMs", localProgUpdatedAtMs)
    return obj.toString()
  }

  fun mergeCloudProgressionJson(uid: String, rawJson: String): Boolean {
    if (uid.isBlank() || isDrifterOrEphemeralUid(uid) || rawJson.isBlank()) return false
    return try {
      val obj = JSONObject(rawJson)
      if (obj.optString("sessionInstanceId") == SESSION_INSTANCE_ID) {
        return false
      }

      val localUpdatedAtMs = getProgUpdatedAtMs(uid)
      val cloudUpdatedAtMs =
        obj.optLong("progUpdatedAtMs", 0L).let { if (it > 0L) it else obj.optLong("updatedAtMs", 0L) }
      val adoptNewerCloudState = localUpdatedAtMs == 0L || cloudUpdatedAtMs > localUpdatedAtMs

      val mergedXpBuffs = kotlin.math.max(getXpFromBuffs(uid), obj.optLong("xpBuffs", 0L))
      val mergedXpDamage = kotlin.math.max(getXpFromDamage(uid), obj.optLong("xpDamage", 0L))
      val mergedXpAcc = kotlin.math.max(getXpFromAccuracy(uid), obj.optLong("xpAccuracy", 0L))
      val mergedXpEarned = kotlin.math.max(getXpFromBountyEarned(uid), obj.optLong("xpEarned", 0L))
      val mergedXpKilled = kotlin.math.max(getXpFromBountyKilled(uid), obj.optLong("xpKilled", 0L))
      val mergedShards = kotlin.math.max(getRiftShards(uid), obj.optLong("shards", 0L))
      val mergedMilestone = kotlin.math.max(getHighestMilestoneLevelClaimed(uid), obj.optInt("milestoneLvl", 1))
      savePilotProgression(
        uid = uid,
        xpFromBuffs = mergedXpBuffs,
        xpFromDamage = mergedXpDamage,
        xpFromAccuracy = mergedXpAcc,
        xpFromBountyEarned = mergedXpEarned,
        xpFromBountyKilled = mergedXpKilled,
        riftShards = mergedShards,
        highestMilestoneLevelClaimed = mergedMilestone,
      )
      setUnlockedExtraSlots(kotlin.math.max(getUnlockedExtraSlots(uid), obj.optInt("extraSlots", 0)), uid)

      // Permanent Shard unlocks always merge via union (local || cloud).
      val localFrameBOwned =
        isCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, 1, uid) || isCustomSlotUnlocked("Frame B", uid)
      val cloudFrameBOwned = obj.optBoolean("frameBPurchased", false)
      if (localFrameBOwned || cloudFrameBOwned) {
        setCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, true, uid)
        setCustomSlotUnlocked("Frame B", true, uid)
      }

      val ownedSkinsArr = obj.optJSONArray("ownedHullSkins")
      if (ownedSkinsArr != null) {
        for (idx in 0 until ownedSkinsArr.length()) {
          val skinId = ownedSkinsArr.optInt(idx, 0)
          if (skinId in 1..5) {
            setCosmeticUnlocked("HULL_TRIM", skinId, true, uid)
          }
        }
      }

      val ownedPerShipObj = obj.optJSONObject("ownedPerShipCosmetics")
      if (ownedPerShipObj != null) {
        for (sid in 1..10) {
          val arr = ownedPerShipObj.optJSONArray(sid.toString()) ?: continue
          for (idx in 0 until arr.length()) {
            val token = arr.optString(idx, "").trim()
            val parts = token.split(":")
            if (parts.size == 2) {
              val cat = normalizeCosmeticCategoryKey(parts[0])
              val itemId = parts[1].toIntOrNull() ?: 0
              if (itemId > 0 && cat != "WARP_SIGNATURE") {
                setShipCosmeticUnlocked(cat, itemId, sid, true, uid)
              }
            }
          }
        }
      }

      val cloudLive = obj.optInt("liveRes", 0).coerceAtLeast(0)
      val cloudPeak = obj.optInt("peakRes", 0).coerceAtLeast(0)
      val allowLegacy = canUseLegacyUnscopedFallback(uid)

      if (adoptNewerCloudState) {
        val shipResObj = obj.optJSONObject("shipRes")
        var adoptedTotalRes = 0
        if (shipResObj != null) {
          val ed = prefs.edit()
          for (id in 1..10) {
            val cloudR = shipResObj.optInt(id.toString(), 0).coerceAtLeast(0)
            adoptedTotalRes += cloudR
            val base = shipResonanceBaseKey(id)
            ed.putInt(uidKey(base, uid), cloudR)
            if (allowLegacy) ed.putInt(base, cloudR)
          }
          ed.putBoolean(uidKey(KEY_SHIP_RESONANCE_MIGRATED, uid), true)
          ed.putBoolean(uidKey(KEY_RESONANCE_MIGRATED, uid), true)
          ed.putInt(uidKey(KEY_LIVE_RESONANCE, uid), adoptedTotalRes)
          if (allowLegacy) ed.putInt(KEY_LIVE_RESONANCE, adoptedTotalRes)
          ed.apply()
          if (adoptedTotalRes == 0 && cloudLive > 0) {
            setLiveResonance(cloudLive, uid)
          }
        } else {
          setLiveResonance(cloudLive, uid)
        }

        val cloudShipId = obj.optInt("shipId", 0)
        if (cloudShipId in 1..10) {
          setPreferredShipId(cloudShipId, uid)
        }

        val slotsObj = obj.optJSONObject("slots")
        if (slotsObj != null) {
          for (slotId in com.example.engine.CustomShipLoadoutSlot.ALL_SLOT_IDS) {
            val slotJson = slotsObj.optString(slotId, "")
            if (slotJson.isNotBlank()) {
              saveCustomShipSlot(com.example.engine.CustomShipLoadoutSlot.fromJsonString(slotJson, slotId), uid)
            }
          }
        }

        val cloudActiveSlot = obj.optString("activeSlot", "")
        if (cloudActiveSlot.isNotBlank()) {
          setActiveCustomSlotId(cloudActiveSlot, uid)
        }

        val resultingLiveRes = getLiveResonance(uid)
        val equippedObj = obj.optJSONObject("equippedCosmetics")
        if (equippedObj != null) {
          val prevHullTrim = getEquippedCosmeticId("HULL_TRIM", uid)
          val cloudHullTrim = equippedObj.optInt("HULL_TRIM", 0).coerceIn(0, 5)
          val validHullTrim =
            if (cloudHullTrim == 0 || isCosmeticUnlocked("HULL_TRIM", cloudHullTrim, 1, uid)) {
              cloudHullTrim
            } else {
              0
            }
          setEquippedCosmeticId("HULL_TRIM", validHullTrim, uid)
          if (validHullTrim != prevHullTrim) {
            com.example.engine.RiftSpriteBaker.activeHullTrimStyle = validHullTrim
          }

          val cloudKillFinisher = equippedObj.optInt("KILL_FINISHER", 0).coerceIn(0, 5)
          val killFinItem = com.example.engine.RiftProgressionCatalog.getCosmeticItem("KILL_FINISHER", cloudKillFinisher)
          val validKillFinisher =
            if (
              cloudKillFinisher == 0 ||
                (killFinItem != null &&
                  killFinItem.shardCost <= 0L &&
                  com.example.engine.RiftProgressionCatalog.isRankedCosmeticActive(killFinItem, resultingLiveRes))
            ) {
              cloudKillFinisher
            } else {
              0
            }
          setEquippedCosmeticId("KILL_FINISHER", validKillFinisher, uid)

          val cloudHvtHalo = equippedObj.optInt("HVT_HALO", 0).coerceIn(0, 4)
          val haloItem = com.example.engine.RiftProgressionCatalog.getCosmeticItem("HVT_HALO", cloudHvtHalo)
          val validHvtHalo =
            if (
              cloudHvtHalo == 0 ||
                (haloItem != null &&
                  haloItem.shardCost <= 0L &&
                  com.example.engine.RiftProgressionCatalog.isRankedCosmeticActive(haloItem, resultingLiveRes))
            ) {
              cloudHvtHalo
            } else {
              0
            }
          setEquippedCosmeticId("HVT_HALO", validHvtHalo, uid)
        }

        val equippedPerShipObj = obj.optJSONObject("equippedPerShipCosmetics")
        if (equippedPerShipObj != null) {
          for (sid in 1..10) {
            val shipEq = equippedPerShipObj.optJSONObject(sid.toString()) ?: continue
            val trimId = shipEq.optInt("HULL_TRIM", 0).coerceIn(0, 5)
            val validTrim = if (trimId == 0 || isShipCosmeticUnlocked("HULL_TRIM", trimId, sid, uid)) trimId else 0
            setEquippedShipCosmeticId("HULL_TRIM", validTrim, sid, uid)

            val finId = shipEq.optInt("KILL_FINISHER", 0).coerceIn(0, 5)
            val validFin = if (finId == 0 || isShipCosmeticUnlocked("KILL_FINISHER", finId, sid, uid)) finId else 0
            setEquippedShipCosmeticId("KILL_FINISHER", validFin, sid, uid)

            val haloId = shipEq.optInt("HVT_HALO", 0).coerceIn(0, 4)
            val validHalo = if (haloId == 0 || isShipCosmeticUnlocked("HVT_HALO", haloId, sid, uid)) haloId else 0
            setEquippedShipCosmeticId("HVT_HALO", validHalo, sid, uid)
          }
        }

        if (obj.optBoolean("syndicateDecisionMade", false) || obj.has("syndicateTag")) {
          val rawCloudSynTag = sanitizeSyndicateTag(obj.optString("syndicateTag", ""))
          val validCloudSynTag =
            if (rawCloudSynTag.length in 1..3 && rawCloudSynTag !in NON_PLAYER_SYNDICATE_TAGS) {
              rawCloudSynTag
            } else {
              ""
            }
          val rawCloudSynName = obj.optString("syndicateName", "").trim().take(48)
          val validCloudSynName =
            when {
              validCloudSynTag.isEmpty() -> "Unaffiliated"
              rawCloudSynName.isNotEmpty() && !isGhostSyndicateName(rawCloudSynName) -> rawCloudSynName
              else -> "$validCloudSynTag Syndicate"
            }
          val localLockFallback = if (allowLegacy) prefs.getLong(KEY_SYNDICATE_LOCK_UNTIL_MS, 0L) else 0L
          val localLockMs = prefs.getLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), localLockFallback).coerceAtLeast(0L)
          val cloudLockUntilMs = obj.optLong("syndicateLockUntilMs", 0L).coerceAtLeast(0L)
          val mergedLockMs = kotlin.math.max(localLockMs, cloudLockUntilMs)
          val synEd =
            prefs
              .edit()
              .putString(uidKey(KEY_SYNDICATE_TAG, uid), validCloudSynTag)
              .putString(uidKey(KEY_SYNDICATE_NAME, uid), validCloudSynName)
              .putLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), mergedLockMs)
          if (allowLegacy) {
            synEd
              .putString(KEY_SYNDICATE_TAG, validCloudSynTag)
              .putString(KEY_SYNDICATE_NAME, validCloudSynName)
              .putLong(KEY_SYNDICATE_LOCK_UNTIL_MS, mergedLockMs)
          }
          synEd.apply()
        }
      }

      // Peak Resonance, career totals, and ship survival always merge monotonically via max(local, cloud).
      val currentLive = getLiveResonance(uid)
      val bestPeak = kotlin.math.max(getPeakResonance(uid), kotlin.math.max(currentLive, cloudPeak))
      val edPeak = prefs.edit().putInt(uidKey(KEY_PEAK_RESONANCE, uid), bestPeak)
      if (allowLegacy) {
        edPeak.putInt(KEY_PEAK_RESONANCE, bestPeak)
      }
      edPeak.apply()

      saveCombatStats(
        pvpKills = kotlin.math.max(getPvpKills(uid), obj.optLong("pvpKills", 0L)),
        pvpDeaths = kotlin.math.max(getPvpDeaths(uid), obj.optLong("pvpDeaths", 0L)),
        pvpBountyPeak = kotlin.math.max(getPvpBountyPeak(uid), obj.optLong("pvpPeak", 100L)),
        allTimeKills = kotlin.math.max(getAllTimeKills(uid), obj.optLong("allKills", 0L)),
        allTimeDeaths = kotlin.math.max(getAllTimeDeaths(uid), obj.optLong("allDeaths", 0L)),
        allTimeBountyPeak = kotlin.math.max(getAllTimeBountyPeak(uid), obj.optLong("allPeak", 100L)),
        convergencesWon = kotlin.math.max(getConvergencesWon(uid), obj.optLong("wins", 0L)),
        hvtEliminations = kotlin.math.max(getHvtEliminations(uid), obj.optLong("hvts", 0L)),
        greensCollected = kotlin.math.max(getGreensCollected(uid), obj.optLong("greens", 0L)),
        uid = uid,
      )
      val mergedPlayed = kotlin.math.max(getMatchesPlayed(uid), obj.optLong("matchesPlayed", 0L))
      val mergedLost = kotlin.math.max(getMatchesLost(uid), obj.optLong("matchesLost", 0L))
      val mergedAssists = kotlin.math.max(getCareerAssists(uid), obj.optLong("assists", 0L))
      val mergedFired = kotlin.math.max(getCareerShotsFired(uid), obj.optLong("shotsFired", 0L))
      val mergedHit = kotlin.math.max(getCareerShotsHit(uid), obj.optLong("shotsHit", 0L)).coerceAtMost(mergedFired)
      val mergedCaps = kotlin.math.max(getRiftCaptures(uid), obj.optLong("riftCaptures", 0L))
      prefs
        .edit()
        .putLong(uidKey(KEY_MATCHES_PLAYED, uid), kotlin.math.max(mergedPlayed, getConvergencesWon(uid) + mergedLost))
        .putLong(uidKey(KEY_MATCHES_LOST, uid), mergedLost)
        .putLong(uidKey(KEY_CAREER_ASSISTS, uid), mergedAssists)
        .putLong(uidKey(KEY_CAREER_SHOTS_FIRED, uid), mergedFired)
        .putLong(uidKey(KEY_CAREER_SHOTS_HIT, uid), mergedHit)
        .putLong(uidKey(KEY_RIFT_CAPTURES, uid), mergedCaps)
        .apply()

      obj.optJSONObject("shipSurvival")?.let { survObj ->
        mergeShipSurvivalJsonObject(uid, survObj)
      }

      val resolvedProgTs = kotlin.math.max(localUpdatedAtMs, cloudUpdatedAtMs)
      if (resolvedProgTs > 0L) {
        touchProgUpdatedAtMs(uid, resolvedProgTs)
      }
      true
    } catch (_: Exception) {
      false
    }
  }

  private fun survivalKey(suffix: String, shipId: Int, uid: String?): String =
    uidKey("${KEY_SHIP_SURVIVAL_PREFIX}${shipId.coerceIn(1, 10)}_$suffix", uid)

  fun recordCompletedShipLife(record: CompletedShipLifeRecord, uid: String? = null) {
    val cleanDuration = record.aliveDurationSec.coerceIn(0f, 86_400f)
    if (cleanDuration < 0.25f) return
    val sid = record.shipId.coerceIn(1, 10)
    val ed = prefs.edit()
    if (record.isLocalPilot) {
      val prevLives = prefs.getInt(survivalKey("pilot_lives", sid, uid), 0).coerceAtLeast(0)
      val prevTotal = prefs.getFloat(survivalKey("pilot_total", sid, uid), 0f).coerceAtLeast(0f)
      val prevMax = prefs.getFloat(survivalKey("pilot_max", sid, uid), 0f).coerceAtLeast(0f)
      val prevMin = prefs.getFloat(survivalKey("pilot_min", sid, uid), 0f).coerceAtLeast(0f)
      val nextLives = prevLives + 1
      val nextTotal = prevTotal + cleanDuration
      val nextMax = kotlin.math.max(prevMax, cleanDuration)
      val nextMin = if (prevLives == 0 || prevMin <= 0f) cleanDuration else kotlin.math.min(prevMin, cleanDuration)
      ed.putInt(survivalKey("pilot_lives", sid, uid), nextLives)
      ed.putFloat(survivalKey("pilot_total", sid, uid), nextTotal)
      ed.putFloat(survivalKey("pilot_last", sid, uid), cleanDuration)
      ed.putFloat(survivalKey("pilot_max", sid, uid), nextMax)
      ed.putFloat(survivalKey("pilot_min", sid, uid), nextMin)

      val overallKeyPrefix = uidKey("${KEY_SHIP_SURVIVAL_PREFIX}overall", uid)
      val prevOverallLives = prefs.getInt("${overallKeyPrefix}_lives", 0).coerceAtLeast(0)
      val prevOverallTotal = prefs.getFloat("${overallKeyPrefix}_total", 0f).coerceAtLeast(0f)
      val prevOverallMax = prefs.getFloat("${overallKeyPrefix}_max", 0f).coerceAtLeast(0f)
      ed.putInt("${overallKeyPrefix}_lives", prevOverallLives + 1)
      ed.putFloat("${overallKeyPrefix}_total", prevOverallTotal + cleanDuration)
      ed.putFloat("${overallKeyPrefix}_last", cleanDuration)
      ed.putFloat("${overallKeyPrefix}_max", kotlin.math.max(prevOverallMax, cleanDuration))
    } else if (!record.isHuman) {
      val prevBotLives = prefs.getInt(survivalKey("bot_lives", sid, uid), 0).coerceAtLeast(0)
      val prevBotTotal = prefs.getFloat(survivalKey("bot_total", sid, uid), 0f).coerceAtLeast(0f)
      val prevBotMax = prefs.getFloat(survivalKey("bot_max", sid, uid), 0f).coerceAtLeast(0f)
      ed.putInt(survivalKey("bot_lives", sid, uid), prevBotLives + 1)
      ed.putFloat(survivalKey("bot_total", sid, uid), prevBotTotal + cleanDuration)
      ed.putFloat(survivalKey("bot_last", sid, uid), cleanDuration)
      ed.putFloat(survivalKey("bot_max", sid, uid), kotlin.math.max(prevBotMax, cleanDuration))
    }

    val savedRecord =
      record.copy(
        shipId = sid,
        shipName = record.shipName.trim().ifBlank { cleanShipNameForId(sid) },
        aliveDurationSec = cleanDuration,
      )
    val recentKey = uidKey(KEY_RECENT_SHIP_LIVES_JSON, uid)
    val existingRecent = getRecentCompletedShipLives(uid).toMutableList()
    existingRecent.add(0, savedRecord)
    val trimmed = existingRecent.take(60)
    val arr = JSONArray()
    trimmed.forEach { arr.put(it.toJson()) }
    ed.putString(recentKey, arr.toString())
    ed.apply()
    appendLifeToActiveRsiSession(savedRecord)
  }

  fun getRecentCompletedShipLives(uid: String? = null): List<CompletedShipLifeRecord> {
    val raw = prefs.getString(uidKey(KEY_RECENT_SHIP_LIVES_JSON, uid), "[]") ?: "[]"
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          add(CompletedShipLifeRecord.fromJson(obj))
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun getShipSurvivalEntry(shipId: Int, uid: String? = null): ShipSurvivalTelemetryEntry {
    val sid = shipId.coerceIn(1, 10)
    val pLives = prefs.getInt(survivalKey("pilot_lives", sid, uid), 0).coerceAtLeast(0)
    val pTotal = prefs.getFloat(survivalKey("pilot_total", sid, uid), 0f).coerceAtLeast(0f)
    val pLast = prefs.getFloat(survivalKey("pilot_last", sid, uid), 0f).coerceAtLeast(0f)
    val pMax = prefs.getFloat(survivalKey("pilot_max", sid, uid), 0f).coerceAtLeast(0f)
    val pMin = prefs.getFloat(survivalKey("pilot_min", sid, uid), 0f).coerceAtLeast(0f)
    val bLives = prefs.getInt(survivalKey("bot_lives", sid, uid), 0).coerceAtLeast(0)
    val bTotal = prefs.getFloat(survivalKey("bot_total", sid, uid), 0f).coerceAtLeast(0f)
    val bLast = prefs.getFloat(survivalKey("bot_last", sid, uid), 0f).coerceAtLeast(0f)
    val bMax = prefs.getFloat(survivalKey("bot_max", sid, uid), 0f).coerceAtLeast(0f)
    return ShipSurvivalTelemetryEntry(
      shipId = sid,
      shipName = cleanShipNameForId(sid),
      completedLives = pLives,
      totalAliveSec = pTotal,
      avgSurvivalSec = if (pLives > 0) pTotal / pLives.toFloat() else 0f,
      lastSurvivalSec = pLast,
      maxSurvivalSec = pMax,
      minSurvivalSec = pMin,
      botCompletedLives = bLives,
      botTotalAliveSec = bTotal,
      botAvgSurvivalSec = if (bLives > 0) bTotal / bLives.toFloat() else 0f,
      botLastSurvivalSec = bLast,
      botMaxSurvivalSec = bMax,
    )
  }

  fun getPilotSurvivalTelemetrySummary(uid: String? = null): PilotSurvivalTelemetrySummary {
    val entries = listOf(1, 4, 5, 6, 7, 8, 9, 10).map { getShipSurvivalEntry(it, uid) }
    val pLives = entries.sumOf { it.completedLives }
    val pTotal = entries.map { it.totalAliveSec }.sum()
    val overallPrefix = uidKey("${KEY_SHIP_SURVIVAL_PREFIX}overall", uid)
    val pLast = prefs.getFloat("${overallPrefix}_last", entries.maxOfOrNull { it.lastSurvivalSec } ?: 0f).coerceAtLeast(0f)
    val pMax = kotlin.math.max(
      prefs.getFloat("${overallPrefix}_max", 0f).coerceAtLeast(0f),
      entries.maxOfOrNull { it.maxSurvivalSec } ?: 0f,
    )
    val bLives = entries.sumOf { it.botCompletedLives }
    val bTotal = entries.map { it.botTotalAliveSec }.sum()
    val bMax = entries.maxOfOrNull { it.botMaxSurvivalSec } ?: 0f
    return PilotSurvivalTelemetrySummary(
      pilotCompletedLives = pLives,
      pilotTotalAliveSec = pTotal,
      pilotAvgSurvivalSec = if (pLives > 0) pTotal / pLives.toFloat() else 0f,
      pilotLastSurvivalSec = pLast,
      pilotMaxSurvivalSec = pMax,
      botCompletedLives = bLives,
      botTotalAliveSec = bTotal,
      botAvgSurvivalSec = if (bLives > 0) bTotal / bLives.toFloat() else 0f,
      botMaxSurvivalSec = bMax,
      perShip = entries,
      recentLives = getRecentCompletedShipLives(uid),
    )
  }

  private fun exportShipSurvivalJsonObject(uid: String): JSONObject {
    val summary = getPilotSurvivalTelemetrySummary(uid)
    val root = JSONObject()
    root.put("pilotLives", summary.pilotCompletedLives)
    root.put("pilotTotalSec", summary.pilotTotalAliveSec.toDouble())
    root.put("pilotAvgSec", summary.pilotAvgSurvivalSec.toDouble())
    root.put("pilotLastSec", summary.pilotLastSurvivalSec.toDouble())
    root.put("pilotMaxSec", summary.pilotMaxSurvivalSec.toDouble())
    root.put("botLives", summary.botCompletedLives)
    root.put("botTotalSec", summary.botTotalAliveSec.toDouble())
    root.put("botAvgSec", summary.botAvgSurvivalSec.toDouble())
    val shipsObj = JSONObject()
    for (entry in summary.perShip) {
      if (entry.completedLives > 0 || entry.botCompletedLives > 0) {
        shipsObj.put(
          entry.shipId.toString(),
          JSONObject().apply {
            put("pLives", entry.completedLives)
            put("pTotal", entry.totalAliveSec.toDouble())
            put("pLast", entry.lastSurvivalSec.toDouble())
            put("pMax", entry.maxSurvivalSec.toDouble())
            put("pMin", entry.minSurvivalSec.toDouble())
            put("bLives", entry.botCompletedLives)
            put("bTotal", entry.botTotalAliveSec.toDouble())
            put("bMax", entry.botMaxSurvivalSec.toDouble())
          },
        )
      }
    }
    root.put("ships", shipsObj)
    return root
  }

  private fun mergeShipSurvivalJsonObject(uid: String, survObj: JSONObject) {
    val shipsObj = survObj.optJSONObject("ships") ?: return
    val ed = prefs.edit()
    var totalPilotLives = 0
    var totalPilotSec = 0f
    var bestPilotMax = 0f
    for (sid in 1..10) {
      val sObj = shipsObj.optJSONObject(sid.toString())
      val cur = getShipSurvivalEntry(sid, uid)
      if (sObj != null) {
        val cLives = sObj.optInt("pLives", 0).coerceAtLeast(0)
        val cTotal = sObj.optDouble("pTotal", 0.0).toFloat().coerceAtLeast(0f)
        val cLast = sObj.optDouble("pLast", 0.0).toFloat().coerceAtLeast(0f)
        val cMax = sObj.optDouble("pMax", 0.0).toFloat().coerceAtLeast(0f)
        val cMin = sObj.optDouble("pMin", 0.0).toFloat().coerceAtLeast(0f)
        if (cLives > cur.completedLives) {
          ed.putInt(survivalKey("pilot_lives", sid, uid), cLives)
          ed.putFloat(survivalKey("pilot_total", sid, uid), kotlin.math.max(cur.totalAliveSec, cTotal))
          if (cur.lastSurvivalSec <= 0f && cLast > 0f) {
            ed.putFloat(survivalKey("pilot_last", sid, uid), cLast)
          }
        }
        val mergedMax = kotlin.math.max(cur.maxSurvivalSec, cMax)
        if (mergedMax > 0f) ed.putFloat(survivalKey("pilot_max", sid, uid), mergedMax)
        val mergedMin =
          when {
            cur.minSurvivalSec > 0f && cMin > 0f -> kotlin.math.min(cur.minSurvivalSec, cMin)
            cur.minSurvivalSec > 0f -> cur.minSurvivalSec
            else -> cMin
          }
        if (mergedMin > 0f) ed.putFloat(survivalKey("pilot_min", sid, uid), mergedMin)

        val bLives = sObj.optInt("bLives", 0).coerceAtLeast(0)
        val bTotal = sObj.optDouble("bTotal", 0.0).toFloat().coerceAtLeast(0f)
        val bMax = sObj.optDouble("bMax", 0.0).toFloat().coerceAtLeast(0f)
        if (bLives > cur.botCompletedLives) {
          ed.putInt(survivalKey("bot_lives", sid, uid), bLives)
          ed.putFloat(survivalKey("bot_total", sid, uid), kotlin.math.max(cur.botTotalAliveSec, bTotal))
        }
        if (bMax > cur.botMaxSurvivalSec) {
          ed.putFloat(survivalKey("bot_max", sid, uid), bMax)
        }
        totalPilotLives += kotlin.math.max(cur.completedLives, cLives)
        totalPilotSec += kotlin.math.max(cur.totalAliveSec, cTotal)
        bestPilotMax = kotlin.math.max(bestPilotMax, mergedMax)
      } else {
        totalPilotLives += cur.completedLives
        totalPilotSec += cur.totalAliveSec
        bestPilotMax = kotlin.math.max(bestPilotMax, cur.maxSurvivalSec)
      }
    }
    val overallPrefix = uidKey("${KEY_SHIP_SURVIVAL_PREFIX}overall", uid)
    if (totalPilotLives > prefs.getInt("${overallPrefix}_lives", 0)) {
      ed.putInt("${overallPrefix}_lives", totalPilotLives)
      ed.putFloat("${overallPrefix}_total", totalPilotSec)
    }
    if (bestPilotMax > prefs.getFloat("${overallPrefix}_max", 0f)) {
      ed.putFloat("${overallPrefix}_max", bestPilotMax)
    }
    ed.apply()
  }

  fun exportSurvivalTelemetryCsv(
    callsign: String,
    liveResonance: Int,
    uid: String? = null,
  ): String {
    val buildVer = com.example.ui.CURRENT_RIFT_BUILD_VERSION
    val summary = getPilotSurvivalTelemetrySummary(uid)
    val peakResonance = kotlin.math.max(liveResonance, getPeakResonance(uid))
    val conduitRankTier =
      com.example.engine.RiftProgressionCatalog.getConduitTierForResonance(liveResonance).title
    val startingMatchResonance =
      com.example.engine.RiftProgressionCatalog.computeStartingBountyForResonance(liveResonance)
    val sb = StringBuilder()
    sb.appendLine("# RIFT SHIP SURVIVAL & COMBAT TELEMETRY EXPORT (BUILD #$buildVer)")
    sb.appendLine(
      "# Pilot,${callsign.replace(",", " ")},LiveResonance,$liveResonance,PeakResonance,$peakResonance,ConduitRankTier,$conduitRankTier,StartingMatchResonance,$startingMatchResonance,PilotLives,${summary.pilotCompletedLives},PilotAvgSec,${String.format(java.util.Locale.US, "%.2f", summary.pilotAvgSurvivalSec)},BotLives,${summary.botCompletedLives},BotAvgSec,${String.format(java.util.Locale.US, "%.2f", summary.botAvgSurvivalSec)}"
    )
    sb.appendLine()
    sb.appendLine("Section,ShipId,ShipName,PilotLives,PilotAvgSec,PilotLastSec,PilotMaxSec,PilotMinSec,PilotTotalSec,BotLives,BotAvgSec,BotMaxSec,ShipResonance")
    for (entry in summary.perShip) {
      val res = getShipResonance(entry.shipId, uid)
      sb.appendLine(
        java.lang.String.format(
          java.util.Locale.US,
          "PER_SHIP,%d,%s,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%d,%.2f,%.2f,%d",
          entry.shipId,
          entry.shipName,
          entry.completedLives,
          entry.avgSurvivalSec,
          entry.lastSurvivalSec,
          entry.maxSurvivalSec,
          entry.minSurvivalSec,
          entry.totalAliveSec,
          entry.botCompletedLives,
          entry.botAvgSurvivalSec,
          entry.botMaxSurvivalSec,
          res,
        )
      )
    }
    sb.appendLine()
    sb.appendLine("RecentLifeTimestampMs,Actor,Callsign,ShipId,ShipName,Mode,CustomGame,DamageTakenScalePct,WeaponFluxCostScalePct,AliveSec,EndReason,Elims,DamageDealt,DamageTaken,AccuracyPct,RiftFrameBuild,KillerShip")
    for (rec in summary.recentLives) {
      val actor = when {
        rec.isLocalPilot -> "PILOT"
        rec.isHuman -> "REMOTE_PILOT"
        else -> "AI_BOT"
      }
      sb.appendLine(
        java.lang.String.format(
          java.util.Locale.US,
          "%d,%s,%s,%d,%s,%s,%s,%d,%d,%.2f,%s,%d,%.1f,%.1f,%d,%s,%s",
          rec.timestampMs,
          actor,
          rec.callsign.replace(",", " "),
          rec.shipId,
          rec.shipName,
          rec.modeId,
          if (rec.isCustomGame) "YES" else "NO",
          rec.damageTakenScalePct,
          rec.weaponFluxCostScalePct,
          rec.aliveDurationSec,
          rec.endReason,
          rec.killsInLife,
          rec.damageDealtInLife,
          rec.damageTakenInLife,
          rec.accuracyPct,
          rec.riftFrameBuildCode.replace(",", " "),
          rec.killerShipName.replace(",", " "),
        )
      )
    }
    val hubTaps = getHubTapTelemetryHistory()
    sb.appendLine()
    sb.appendLine("HubTapTimestampMs,TapXNorm,TapYNorm,ActiveHubView,TargetControlTag,IsDeadTap,RageCount,TapSequence")
    for (tap in hubTaps) {
      sb.appendLine(
        java.lang.String.format(
          java.util.Locale.US,
          "%d,%.3f,%.3f,%s,%s,%s,%d,%s",
          tap.timestampMs,
          tap.tapXNorm,
          tap.tapYNorm,
          tap.activeHubView.replace(",", " "),
          tap.targetControlTag.replace(",", " "),
          if (tap.isDeadTap) "YES" else "NO",
          tap.rageRepeatCount,
          tap.tapSequenceString.replace(",", ";"),
        )
      )
    }
    return sb.toString()
  }

  fun exportSurvivalTelemetryJson(
    callsign: String,
    liveResonance: Int,
    uid: String? = null,
  ): String {
    val buildVer = com.example.ui.CURRENT_RIFT_BUILD_VERSION
    val summary = getPilotSurvivalTelemetrySummary(uid)
    val career = getPilotCareerStatsSummary(uid)
    val hubTaps = getHubTapTelemetryHistory()
    val peakResonance = kotlin.math.max(liveResonance, getPeakResonance(uid))
    val conduitRankTier =
      com.example.engine.RiftProgressionCatalog.getConduitTierForResonance(liveResonance).title
    val startingMatchResonance =
      com.example.engine.RiftProgressionCatalog.computeStartingBountyForResonance(liveResonance)
    val root = JSONObject()
    root.put("schemaVersion", buildVer)
    root.put("buildTag", "BUILD #$buildVer")
    root.put("exportedAtMs", System.currentTimeMillis())
    root.put("callsign", callsign)
    root.put("liveResonance", liveResonance)
    root.put("peakResonance", peakResonance)
    root.put("conduitRankTier", conduitRankTier)
    root.put("startingMatchResonance", startingMatchResonance)
    val perShipResObj = JSONObject()
    for (entry in summary.perShip) {
      perShipResObj.put(entry.shipName, getShipResonance(entry.shipId, uid))
    }
    root.put("perShipResonance", perShipResObj)
    root.put("matchesPlayed", career.matchesPlayed)
    root.put("wins", career.wins)
    root.put("losses", career.losses)
    root.put("winPercent", career.winPercent)
    root.put("eliminations", career.eliminations)
    root.put("deaths", career.deaths)
    root.put("assists", career.assists)
    root.put("accuracyPercent", career.accuracyPercent)
    root.put("cratePickups", career.cratePickups)
    root.put("riftCaptures", career.riftCaptures)
    root.put("pilotCompletedLives", summary.pilotCompletedLives)
    root.put("pilotTotalAliveSec", summary.pilotTotalAliveSec.toDouble())
    root.put("pilotAvgSurvivalSec", summary.pilotAvgSurvivalSec.toDouble())
    root.put("pilotLastSurvivalSec", summary.pilotLastSurvivalSec.toDouble())
    root.put("pilotMaxSurvivalSec", summary.pilotMaxSurvivalSec.toDouble())
    root.put("botCompletedLives", summary.botCompletedLives)
    root.put("botTotalAliveSec", summary.botTotalAliveSec.toDouble())
    root.put("botAvgSurvivalSec", summary.botAvgSurvivalSec.toDouble())
    root.put("botMaxSurvivalSec", summary.botMaxSurvivalSec.toDouble())
    val shipsArr = JSONArray()
    for (entry in summary.perShip) {
      shipsArr.put(
        JSONObject().apply {
          put("shipId", entry.shipId)
          put("shipName", entry.shipName)
          put("shipResonance", getShipResonance(entry.shipId, uid))
          put("completedLives", entry.completedLives)
          put("avgSurvivalSec", entry.avgSurvivalSec.toDouble())
          put("lastSurvivalSec", entry.lastSurvivalSec.toDouble())
          put("maxSurvivalSec", entry.maxSurvivalSec.toDouble())
          put("minSurvivalSec", entry.minSurvivalSec.toDouble())
          put("totalAliveSec", entry.totalAliveSec.toDouble())
          put("botCompletedLives", entry.botCompletedLives)
          put("botAvgSurvivalSec", entry.botAvgSurvivalSec.toDouble())
          put("botMaxSurvivalSec", entry.botMaxSurvivalSec.toDouble())
        }
      )
    }
    root.put("perShip", shipsArr)
    val recentArr = JSONArray()
    summary.recentLives.forEach { recentArr.put(it.toJson()) }
    root.put("recentCompletedLives", recentArr)
    val tapsArr = JSONArray()
    hubTaps.forEach { tapsArr.put(it.toJson()) }
    root.put("hubTapTelemetry", tapsArr)
    root.put("rsiGateStatus", evaluateRsiGateStatus().toJson())
    return root.toString(2)
  }

  fun exportSurvivalTelemetryHtmlSpreadsheet(
    callsign: String,
    liveResonance: Int,
    uid: String? = null,
  ): String {
    val buildVer = com.example.ui.CURRENT_RIFT_BUILD_VERSION
    val summary = getPilotSurvivalTelemetrySummary(uid)
    val career = getPilotCareerStatsSummary(uid)
    val hubTaps = getHubTapTelemetryHistory()
    val peakResonance = kotlin.math.max(liveResonance, getPeakResonance(uid))
    val conduitRankTier =
      com.example.engine.RiftProgressionCatalog.getConduitTierForResonance(liveResonance).title
    val startingMatchResonance =
      com.example.engine.RiftProgressionCatalog.computeStartingBountyForResonance(liveResonance)
    fun esc(raw: String): String =
      raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
    val fmt = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
    val nowStr = fmt.format(java.util.Date())
    val sb = StringBuilder()
    sb.appendLine("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\"/>")
    sb.appendLine("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"/>")
    sb.appendLine("<title>Rift Full Telemetry Sheet - ${esc(callsign)}</title>")
    sb.appendLine("<style>")
    sb.appendLine("body{background:#02050B;color:#E2E8F0;font-family:ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;margin:0;padding:16px;}")
    sb.appendLine("h1{color:#00F5D4;font-size:17px;margin:0 0 4px 0;letter-spacing:1px;}")
    sb.appendLine("h2{color:#38BDF8;font-size:13px;margin:16px 0 8px 0;letter-spacing:0.8px;}")
    sb.appendLine(".sub{color:#94A3B8;font-size:11px;margin-bottom:12px;}")
    sb.appendLine(".kpis{display:grid;grid-template-columns:repeat(auto-fit,minmax(145px,1fr));gap:8px;margin-bottom:14px;}")
    sb.appendLine(".kpi{background:#091528;border:1px solid #1E3A5F;border-radius:8px;padding:9px;}")
    sb.appendLine(".kpi .lbl{color:#94A3B8;font-size:10px;}")
    sb.appendLine(".kpi .val{color:#FFD700;font-size:15px;font-weight:800;margin-top:3px;}")
    sb.appendLine(".filters{display:flex;flex-wrap:wrap;gap:8px;align-items:center;background:#081426;border:1px solid #284B73;border-radius:8px;padding:9px 10px;margin-bottom:14px;}")
    sb.appendLine(".filters label{color:#94A3B8;font-size:10px;font-weight:700;display:flex;align-items:center;gap:5px;}")
    sb.appendLine(".filters select,.filters input,.filters button{background:#040A16;color:#E2E8F0;border:1px solid #38BDF8;border-radius:6px;padding:5px 8px;font-family:inherit;font-size:11px;}")
    sb.appendLine(".filters button{background:#0B253A;color:#00F5D4;font-weight:800;cursor:pointer;}")
    sb.appendLine(".count{color:#00F5D4;font-size:11px;font-weight:700;margin-left:auto;}")
    sb.appendLine("table{width:100%;border-collapse:collapse;background:#060D1A;border:1px solid #1E3A5F;font-size:11px;}")
    sb.appendLine("th{background:#0D1F38;color:#00F5D4;text-align:left;padding:7px 8px;border-bottom:1px solid #38BDF8;position:sticky;top:0;}")
    sb.appendLine("td{padding:6px 8px;border-bottom:1px solid #13233A;color:#E2E8F0;}")
    sb.appendLine("tr:nth-child(even) td{background:#081224;}")
    sb.appendLine(".num{text-align:right;font-variant-numeric:tabular-nums;}")
    sb.appendLine(".warn{color:#FB7185;font-weight:700;}")
    sb.appendLine(".good{color:#34D399;font-weight:700;}")
    sb.appendLine("</style></head><body>")
    sb.appendLine("<h1>RIFT FULL PILOT, SURVIVAL &amp; HUB TAP TELEMETRY SHEET (BUILD #$buildVer)</h1>")
    sb.appendLine("<div class=\"sub\">PILOT: ${esc(callsign)} &bull; CONDUIT TIER: ${esc(conduitRankTier)} &bull; LIVE RESONANCE: $liveResonance &bull; PEAK RESONANCE: $peakResonance &bull; START RESONANCE: $startingMatchResonance &bull; GENERATED: ${esc(nowStr)}</div>")
    sb.appendLine("<div class=\"kpis\">")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">CONDUIT RANK TIER</div><div class=\"val\">${esc(conduitRankTier)}</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">LIVE / PEAK / START RESONANCE</div><div class=\"val\">$liveResonance / $peakResonance / $startingMatchResonance</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">PILOT AVG SURVIVAL</div><div class=\"val\">${formatSurvivalDurationSec(summary.pilotAvgSurvivalSec)}</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">LATEST COMPLETED LIFE</div><div class=\"val\">${formatSurvivalDurationSec(summary.pilotLastSurvivalSec)}</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">LONGEST PILOT LIFE</div><div class=\"val\">${formatSurvivalDurationSec(summary.pilotMaxSurvivalSec)}</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">MATCHES / WIN %</div><div class=\"val\">${career.matchesPlayed} (${career.winPercent}%)</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">ELIMS / DEATHS / ASSISTS</div><div class=\"val\">${career.eliminations} / ${career.deaths} / ${career.assists}</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">ACCURACY / CRATES / CAPS</div><div class=\"val\">${career.accuracyPercent}% &bull; ${career.cratePickups} &bull; ${career.riftCaptures}</div></div>")
    sb.appendLine("</div>")
    sb.appendLine("<div class=\"filters\">")
    sb.appendLine("<label>HULL <select id=\"fHull\" onchange=\"applyFilters()\"><option value=\"ALL\">ALL HULLS</option>")
    for (entry in summary.perShip) {
      sb.appendLine("<option value=\"${esc(entry.shipName.uppercase(java.util.Locale.US))}\">${esc(entry.shipName)}</option>")
    }
    sb.appendLine("</select></label>")
    sb.appendLine("<label>ACTOR <select id=\"fActor\" onchange=\"applyFilters()\"><option value=\"ALL\">ALL ACTORS</option><option value=\"PILOT\">LOCAL PILOT</option><option value=\"BOT\">AI BOTS</option><option value=\"REMOTE\">REMOTE PILOTS</option></select></label>")
    sb.appendLine("<label>SESSION <select id=\"fSession\" onchange=\"applyFilters()\"><option value=\"ALL\">ALL SESSIONS</option><option value=\"PUBLIC\">PUBLIC RIFTS</option><option value=\"CUSTOM\">CUSTOM SANDBOX</option></select></label>")
    sb.appendLine("<label>HUB VIEW <select id=\"fHubView\" onchange=\"applyFilters()\"><option value=\"ALL\">ALL HUB VIEWS</option>")
    hubTaps.map { it.activeHubView.uppercase(java.util.Locale.US) }.distinct().sorted().forEach { v ->
      sb.appendLine("<option value=\"${esc(v)}\">${esc(v)}</option>")
    }
    sb.appendLine("</select></label>")
    sb.appendLine("<label>SEARCH <input id=\"fSearch\" type=\"text\" placeholder=\"Mode, callsign, control tag...\" oninput=\"applyFilters()\"/></label>")
    sb.appendLine("<button type=\"button\" onclick=\"resetFilters()\">RESET</button>")
    sb.appendLine("<span id=\"fCount\" class=\"count\">SHOWING ${summary.perShip.size} HULLS &bull; ${summary.recentLives.size} LIVES &bull; ${hubTaps.size} HUB TAPS</span>")
    sb.appendLine("</div>")
    sb.appendLine("<h2>PER-SHIP SURVIVAL &amp; RESONANCE BREAKDOWN (8 HULLS)</h2>")
    sb.appendLine("<table id=\"hullTable\"><thead><tr><th>HULL</th><th class=\"num\">RESONANCE</th><th class=\"num\">PILOT LIVES</th><th class=\"num\">AVG ALIVE</th><th class=\"num\">LAST LIFE</th><th class=\"num\">MAX LIFE</th><th class=\"num\">MIN LIFE</th><th class=\"num\">BOT LIVES</th><th class=\"num\">BOT AVG</th></tr></thead><tbody>")
    for (entry in summary.perShip) {
      val res = getShipResonance(entry.shipId, uid)
      val avgClass = when {
        entry.completedLives == 0 -> ""
        entry.avgSurvivalSec < 12f -> " warn"
        entry.avgSurvivalSec >= 30f -> " good"
        else -> ""
      }
      val hullKey = esc(entry.shipName.uppercase(java.util.Locale.US))
      sb.appendLine(
        "<tr data-hull=\"$hullKey\"><td>${esc(entry.shipName)}</td>" +
          "<td class=\"num\">$res</td>" +
          "<td class=\"num\">${entry.completedLives}</td>" +
          "<td class=\"num$avgClass\">${formatSurvivalDurationSec(entry.avgSurvivalSec)}</td>" +
          "<td class=\"num\">${formatSurvivalDurationSec(entry.lastSurvivalSec)}</td>" +
          "<td class=\"num\">${formatSurvivalDurationSec(entry.maxSurvivalSec)}</td>" +
          "<td class=\"num\">${formatSurvivalDurationSec(entry.minSurvivalSec)}</td>" +
          "<td class=\"num\">${entry.botCompletedLives}</td>" +
          "<td class=\"num\">${formatSurvivalDurationSec(entry.botAvgSurvivalSec)}</td></tr>"
      )
    }
    sb.appendLine("</tbody></table>")
    sb.appendLine("<h2>RECENT COMPLETED LIVES LOG (LATEST ${summary.recentLives.size})</h2>")
    sb.appendLine("<table id=\"lifeTable\"><thead><tr><th>TIME</th><th>ACTOR</th><th>HULL</th><th>MODE</th><th class=\"num\">DMG TAKEN %</th><th class=\"num\">FLUX COST %</th><th class=\"num\">ALIVE</th><th>END REASON</th><th class=\"num\">ELIMS</th><th class=\"num\">ACC %</th><th>FRAME BUILD</th><th>KILLER SHIP</th><th class=\"num\">DMG DEALT</th><th class=\"num\">DMG TAKEN</th></tr></thead><tbody>")
    for (rec in summary.recentLives) {
      val actor = when {
        rec.isLocalPilot -> "PILOT"
        rec.isHuman -> "REMOTE"
        else -> "BOT"
      }
      val sess = if (rec.isCustomGame) "CUSTOM" else "PUBLIC"
      val hullKey = esc(rec.shipName.uppercase(java.util.Locale.US))
      val tStr = fmt.format(java.util.Date(rec.timestampMs))
      val aliveCls = if (rec.aliveDurationSec < 12f) " warn" else if (rec.aliveDurationSec >= 30f) " good" else ""
      sb.appendLine(
        "<tr data-hull=\"$hullKey\" data-actor=\"$actor\" data-session=\"$sess\"><td>${esc(tStr)}</td><td>$actor (${esc(rec.callsign)})</td><td>${esc(rec.shipName)}</td>" +
          "<td>${esc(rec.modeId)}${if (rec.isCustomGame) " [CUSTOM]" else ""}</td>" +
          "<td class=\"num\">${rec.damageTakenScalePct}%</td>" +
          "<td class=\"num\">${rec.weaponFluxCostScalePct}%</td>" +
          "<td class=\"num$aliveCls\">${formatSurvivalDurationSec(rec.aliveDurationSec)}</td>" +
          "<td>${esc(rec.endReason)}</td>" +
          "<td class=\"num\">${rec.killsInLife}</td>" +
          "<td class=\"num\">${rec.accuracyPct}%</td>" +
          "<td>${esc(rec.riftFrameBuildCode.ifBlank { "-" })}</td>" +
          "<td>${esc(rec.killerShipName.ifBlank { "-" })}</td>" +
          "<td class=\"num\">${rec.damageDealtInLife.toInt()}</td>" +
          "<td class=\"num\">${rec.damageTakenInLife.toInt()}</td></tr>"
      )
    }
    sb.appendLine("</tbody></table>")
    sb.appendLine("<h2>RIFT HUB NON-TEXT TAP TELEMETRY (LATEST ${hubTaps.size})</h2>")
    sb.appendLine("<table id=\"tapTable\"><thead><tr><th>TIME</th><th>ACTIVE HUB VIEW</th><th>TARGET CONTROL TAG</th><th>DEAD TAP</th><th class=\"num\">RAGE</th><th>TAP SEQUENCE</th><th class=\"num\">TAP X (0..1)</th><th class=\"num\">TAP Y (0..1)</th></tr></thead><tbody>")
    for (tap in hubTaps) {
      val tStr = fmt.format(java.util.Date(tap.timestampMs))
      val vKey = esc(tap.activeHubView.uppercase(java.util.Locale.US))
      val deadCls = if (tap.isDeadTap) " warn" else ""
      sb.appendLine(
        "<tr data-hubview=\"$vKey\"><td>${esc(tStr)}</td><td>${esc(tap.activeHubView)}</td><td>${esc(tap.targetControlTag)}</td>" +
          "<td class=\"$deadCls\">${if (tap.isDeadTap) "YES" else "NO"}</td>" +
          "<td class=\"num$deadCls\">x${tap.rageRepeatCount}</td>" +
          "<td>${esc(tap.tapSequenceString.ifBlank { "-" })}</td>" +
          "<td class=\"num\">${String.format(java.util.Locale.US, "%.3f", tap.tapXNorm)}</td>" +
          "<td class=\"num\">${String.format(java.util.Locale.US, "%.3f", tap.tapYNorm)}</td></tr>"
      )
    }
    sb.appendLine("</tbody></table>")
    sb.appendLine("<script>")
    sb.appendLine("function applyFilters(){")
    sb.appendLine("var hull=document.getElementById('fHull').value;")
    sb.appendLine("var actor=document.getElementById('fActor').value;")
    sb.appendLine("var sess=document.getElementById('fSession').value;")
    sb.appendLine("var hv=document.getElementById('fHubView').value;")
    sb.appendLine("var q=(document.getElementById('fSearch').value||'').toUpperCase();")
    sb.appendLine("var hc=0,lc=0,tc=0;")
    sb.appendLine("var hRows=document.querySelectorAll('#hullTable tbody tr');")
    sb.appendLine("for(var i=0;i<hRows.length;i++){var r=hRows[i];var ok=(hull==='ALL'||r.getAttribute('data-hull')===hull)&&(q===''||r.textContent.toUpperCase().indexOf(q)>=0);r.style.display=ok?'':'none';if(ok)hc++;}")
    sb.appendLine("var lRows=document.querySelectorAll('#lifeTable tbody tr');")
    sb.appendLine("for(var j=0;j<lRows.length;j++){var lr=lRows[j];var okL=(hull==='ALL'||lr.getAttribute('data-hull')===hull)&&(actor==='ALL'||lr.getAttribute('data-actor')===actor)&&(sess==='ALL'||lr.getAttribute('data-session')===sess)&&(q===''||lr.textContent.toUpperCase().indexOf(q)>=0);lr.style.display=okL?'':'none';if(okL)lc++;}")
    sb.appendLine("var tRows=document.querySelectorAll('#tapTable tbody tr');")
    sb.appendLine("for(var k=0;k<tRows.length;k++){var tr=tRows[k];var okT=(hv==='ALL'||tr.getAttribute('data-hubview')===hv)&&(q===''||tr.textContent.toUpperCase().indexOf(q)>=0);tr.style.display=okT?'':'none';if(okT)tc++;}")
    sb.appendLine("document.getElementById('fCount').textContent='SHOWING '+hc+' HULLS \\u2022 '+lc+' LIVES \\u2022 '+tc+' HUB TAPS';")
    sb.appendLine("}")
    sb.appendLine("function resetFilters(){document.getElementById('fHull').value='ALL';document.getElementById('fActor').value='ALL';document.getElementById('fSession').value='ALL';document.getElementById('fHubView').value='ALL';document.getElementById('fSearch').value='';applyFilters();}")
    sb.appendLine("</script></body></html>")
    return sb.toString()
  }

  fun getPersistedCommsMessages(): List<SyndicateChatMessage> {
    val raw = userSettingsPrefs.getString(KEY_PERSISTED_COMMS_JSON, "[]") ?: "[]"
    val out = mutableListOf<SyndicateChatMessage>()
    try {
      val arr = JSONArray(raw)
      for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val label = o.optString("timestampLabel", "").trim()
        if (label.startsWith("#WING-") || label.startsWith("#VOICE-")) continue
        val id = o.optString("id", "").trim()
        if (id.isEmpty()) continue
        out.add(
          SyndicateChatMessage(
            id = id,
            senderUid = o.optString("senderUid", ""),
            senderCallsign = o.optString("senderCallsign", "PILOT"),
            senderSyndicateTag = sanitizeSyndicateTag(o.optString("senderSyndicateTag", "")),
            timestampLabel = label.ifEmpty { "#sector-lounge" },
            messageText = o.optString("messageText", ""),
            isArmadaRecruitBanner = o.optBoolean("isArmadaRecruitBanner", false),
            armadaName = o.optString("armadaName", ""),
            armadaCurrentSize = o.optInt("armadaCurrentSize", 1).coerceIn(1, 5),
            armadaMaxSize = o.optInt("armadaMaxSize", 5).coerceIn(1, 5),
            armadaObjective = o.optString("armadaObjective", ""),
            requestSent = o.optBoolean("requestSent", false),
            createdAtMs = o.optLong("createdAtMs", 0L),
          )
        )
      }
    } catch (_: Exception) {}
    return out
  }

  fun savePersistedCommsMessages(messages: List<SyndicateChatMessage>) {
    val filtered =
      messages
        .filter { m ->
          val lbl = m.timestampLabel.trim().uppercase(Locale.US)
          !lbl.startsWith("#WING-") && !lbl.startsWith("#VOICE-") && m.messageText.isNotBlank()
        }
        .distinctBy { it.id }
        .takeLast(120)
    val arr = JSONArray()
    for (m in filtered) {
      arr.put(
        JSONObject().apply {
          put("id", m.id)
          put("senderUid", m.senderUid)
          put("senderCallsign", m.senderCallsign)
          put("senderSyndicateTag", m.senderSyndicateTag)
          put("timestampLabel", m.timestampLabel)
          put("messageText", m.messageText)
          put("isArmadaRecruitBanner", m.isArmadaRecruitBanner)
          put("armadaName", m.armadaName)
          put("armadaCurrentSize", m.armadaCurrentSize)
          put("armadaMaxSize", m.armadaMaxSize)
          put("armadaObjective", m.armadaObjective)
          put("requestSent", m.requestSent)
          put("createdAtMs", m.createdAtMs)
        }
      )
    }
    userSettingsPrefs.edit().putString(KEY_PERSISTED_COMMS_JSON, arr.toString()).apply()
  }

  fun getLastReadCommsTimestampMs(): Long =
    userSettingsPrefs.getLong(KEY_LAST_READ_COMMS_MS, 0L).coerceAtLeast(0L)

  fun setLastReadCommsTimestampMs(timestampMs: Long = System.currentTimeMillis()) {
    userSettingsPrefs.edit().putLong(KEY_LAST_READ_COMMS_MS, timestampMs.coerceAtLeast(0L)).apply()
  }

  fun recordHubTapTelemetry(
    tapXNorm: Float,
    tapYNorm: Float,
    activeHubView: String,
    targetControlTag: String,
  ) {
    val cleanRecord =
      HubTapTelemetryRecord(
        timestampMs = System.currentTimeMillis(),
        tapXNorm = tapXNorm.coerceIn(0f, 1f),
        tapYNorm = tapYNorm.coerceIn(0f, 1f),
        activeHubView = activeHubView.trim().take(32).ifEmpty { "HUB_MAIN" },
        targetControlTag = targetControlTag.trim().take(40).ifEmpty { "BACKGROUND" },
      )
    val existing = getHubTapTelemetryHistory().toMutableList()
    existing.add(0, cleanRecord)
    val capped = existing.take(120)
    val arr = JSONArray()
    capped.forEach { arr.put(it.toJson()) }
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_HISTORY_JSON, arr.toString()).apply()
  }

  fun getHubTapTelemetryHistory(): List<HubTapTelemetryRecord> {
    val raw = userSettingsPrefs.getString(KEY_HUB_TAP_HISTORY_JSON, "[]") ?: "[]"
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          add(HubTapTelemetryRecord.fromJson(obj))
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun clearHubTapTelemetryHistory() {
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_HISTORY_JSON, "[]").apply()
  }

  fun recordRiftHubTap(xNorm: Float, yNorm: Float, nodeName: String, activeHubView: String = "HUB_MAIN") {
    recordHubTapTelemetry(
      tapXNorm = xNorm,
      tapYNorm = yNorm,
      activeHubView = activeHubView,
      targetControlTag = nodeName,
    )
    val entry =
      String.format(
        Locale.US,
        "%s:%.2f,%.2f",
        nodeName.take(10),
        xNorm.coerceIn(0f, 1f),
        yNorm.coerceIn(0f, 1f),
      )
    val existing =
      (userSettingsPrefs.getString(KEY_HUB_TAP_BUFFER, "") ?: "")
        .split(";")
        .filter { it.isNotBlank() }
        .toMutableList()
    existing.add(entry)
    val capped = existing.takeLast(24)
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_BUFFER, capped.joinToString(";")).apply()
  }

  fun drainRiftHubTapSummary(minCountToFlush: Int = 8): String? {
    val existing =
      (userSettingsPrefs.getString(KEY_HUB_TAP_BUFFER, "") ?: "")
        .split(";")
        .filter { it.isNotBlank() }
    if (existing.size < minCountToFlush) return null
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_BUFFER, "").apply()
    return existing.takeLast(12).joinToString(";").take(235)
  }

  // ==================== BUILD #199 RSI TELEMETRY GATE, DEAD-TAP ENGINE & LOCAL OUTBOX ====================

  private fun pacificDayStamp(nowMs: Long = System.currentTimeMillis()): Int {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"))
    cal.timeInMillis = nowMs
    return cal.get(Calendar.YEAR) * 10_000 + (cal.get(Calendar.MONTH) + 1) * 100 + cal.get(Calendar.DAY_OF_MONTH)
  }

  fun computeNextMidnightPacificMs(nowMs: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"))
    cal.timeInMillis = nowMs
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    cal.add(Calendar.DAY_OF_YEAR, 1)
    return cal.timeInMillis
  }

  fun getRsiTelemetryMode(): RsiTelemetryMode {
    val raw = userSettingsPrefs.getString(KEY_RSI_TELEMETRY_MODE, RsiTelemetryMode.AUTO.name) ?: RsiTelemetryMode.AUTO.name
    return runCatching { RsiTelemetryMode.valueOf(raw.trim().uppercase(Locale.US)) }
      .getOrDefault(RsiTelemetryMode.AUTO)
  }

  fun setRsiTelemetryMode(mode: RsiTelemetryMode) {
    userSettingsPrefs.edit().putString(KEY_RSI_TELEMETRY_MODE, mode.name).apply()
  }

  fun getRsiDailyUploadCount(nowMs: Long = System.currentTimeMillis()): Int {
    val today = pacificDayStamp(nowMs)
    val storedDay = userSettingsPrefs.getInt(KEY_RSI_DAILY_UPLOAD_DAY, 0)
    if (storedDay != today) {
      userSettingsPrefs
        .edit()
        .putInt(KEY_RSI_DAILY_UPLOAD_DAY, today)
        .putInt(KEY_RSI_DAILY_UPLOAD_COUNT, 0)
        .apply()
      return 0
    }
    return userSettingsPrefs.getInt(KEY_RSI_DAILY_UPLOAD_COUNT, 0).coerceAtLeast(0)
  }

  fun tripRsiQuotaPauseUntilMidnightPt(reason: String, nowMs: Long = System.currentTimeMillis()) {
    val untilMs = computeNextMidnightPacificMs(nowMs)
    val cleanReason = reason.trim().take(64).ifEmpty { "AUTO-PAUSED UNTIL PT RESET" }
    userSettingsPrefs
      .edit()
      .putLong(KEY_RSI_QUOTA_PAUSED_UNTIL_MS, untilMs)
      .putString(KEY_RSI_LAST_UPLOAD_ERROR, cleanReason)
      .apply()
  }

  fun recordRsiUploadFailure(errorMsg: String) {
    userSettingsPrefs
      .edit()
      .putString(KEY_RSI_LAST_UPLOAD_ERROR, errorMsg.trim().take(96))
      .apply()
  }

  fun evaluateRsiGateStatus(
    nowMs: Long = System.currentTimeMillis(),
    activeOnlinePilots: Int = 1,
  ): RsiTelemetryGateStatus {
    val mode = getRsiTelemetryMode()
    val rawPausedUntil = userSettingsPrefs.getLong(KEY_RSI_QUOTA_PAUSED_UNTIL_MS, 0L)
    val isQuotaPaused = rawPausedUntil > nowMs
    val effectivePausedUntil = if (isQuotaPaused) rawPausedUntil else 0L
    val lastOkMs = userSettingsPrefs.getLong(KEY_RSI_LAST_UPLOAD_OK_MS, 0L).coerceAtLeast(0L)
    val lastErr = userSettingsPrefs.getString(KEY_RSI_LAST_UPLOAD_ERROR, "") ?: ""
    val hasPending = !peekPendingRsiOutboxJson().isNullOrBlank()
    val (allowed, reason) =
      when (mode) {
        RsiTelemetryMode.OFF -> false to "OFF BY ARCHITECT"
        RsiTelemetryMode.FORCE_ON ->
          if (isQuotaPaused) false to "AUTO-PAUSED UNTIL PT RESET"
          else true to ""
        RsiTelemetryMode.AUTO ->
          when {
            isQuotaPaused -> false to "AUTO-PAUSED UNTIL PT RESET"
            activeOnlinePilots > 25 -> false to "AUTO-PAUSED HIGH CONCURRENCY"
            else -> true to ""
          }
      }
    return RsiTelemetryGateStatus(
      mode = mode,
      isUploadAllowed = allowed,
      pausedReason = reason,
      pausedUntilMs = effectivePausedUntil,
      hasPendingSession = hasPending,
      lastUploadOkMs = lastOkMs,
      lastUploadError = lastErr,
    )
  }

  fun recordHubTapWithOutcome(
    tapXNorm: Float,
    tapYNorm: Float,
    activeHubView: String,
    targetControlTag: String,
    stateChanged: Boolean,
  ): HubTapTelemetryRecord {
    val nowMs = System.currentTimeMillis()
    val clampedX = tapXNorm.coerceIn(0f, 1f)
    val clampedY = tapYNorm.coerceIn(0f, 1f)
    val cleanView = activeHubView.trim().replace(Regex("[^A-Za-z0-9_\\-]"), "_").take(24).ifEmpty { "HUB_MAIN" }
    val cleanTag = targetControlTag.trim().replace(Regex("[^A-Za-z0-9_\\-]"), "_").take(32).ifEmpty { "BACKGROUND" }
    val existing = getHubTapTelemetryHistory().toMutableList()

    var priorClusterCount = 0
    for (prev in existing) {
      if (nowMs - prev.timestampMs > 1800L) break
      val dist = hypot((clampedX - prev.tapXNorm).toDouble(), (clampedY - prev.tapYNorm).toDouble()).toFloat()
      if (dist <= 0.045f) {
        priorClusterCount++
      }
    }
    val rageCount = (priorClusterCount + 1).coerceIn(1, 99)
    val isDeadTap = !stateChanged

    val recentChain = existing.take(5).reversed()
    val seqParts = mutableListOf<String>()
    var prevTs = recentChain.firstOrNull()?.timestampMs ?: nowMs
    for (item in recentChain) {
      val delta = (item.timestampMs - prevTs).coerceAtLeast(0L)
      prevTs = item.timestampMs
      val token =
        if (item.isDeadTap) {
          String.format(
            Locale.US,
            "%s:DEAD@%.2f,%.2fx%d(%dms)",
            item.activeHubView.take(14),
            item.tapXNorm,
            item.tapYNorm,
            item.rageRepeatCount,
            delta,
          )
        } else {
          String.format(
            Locale.US,
            "%s:%s(%dms)",
            item.activeHubView.take(14),
            item.targetControlTag.take(14),
            delta,
          )
        }
      seqParts.add(token)
    }
    val currentDelta = if (recentChain.isEmpty()) 0L else (nowMs - prevTs).coerceAtLeast(0L)
    val currentToken =
      if (isDeadTap) {
        String.format(
          Locale.US,
          "%s:DEAD@%.2f,%.2fx%d(%dms)",
          cleanView.take(14),
          clampedX,
          clampedY,
          rageCount,
          currentDelta,
        )
      } else {
        String.format(
          Locale.US,
          "%s:%s(%dms)",
          cleanView.take(14),
          cleanTag.take(14),
          currentDelta,
        )
      }
    seqParts.add(currentToken)
    val rawSeq = seqParts.joinToString("->")
    val tapSequence = if (rawSeq.length > 220) rawSeq.takeLast(220) else rawSeq

    val cleanRecord =
      HubTapTelemetryRecord(
        timestampMs = nowMs,
        tapXNorm = clampedX,
        tapYNorm = clampedY,
        activeHubView = cleanView,
        targetControlTag = cleanTag,
        stateChanged = stateChanged,
        isDeadTap = isDeadTap,
        rageRepeatCount = rageCount,
        tapSequenceString = tapSequence,
      )
    existing.add(0, cleanRecord)
    val capped = existing.take(120)
    val arr = JSONArray()
    capped.forEach { arr.put(it.toJson()) }
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_HISTORY_JSON, arr.toString()).apply()
    appendTapToActiveRsiSession(cleanRecord)
    return cleanRecord
  }

  private fun readActiveRsiSessionJsonObject(): JSONObject {
    val raw = userSettingsPrefs.getString(KEY_RSI_ACTIVE_SESSION_JSON, null)
    if (raw.isNullOrBlank()) return JSONObject()
    return runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
  }

  private fun writeActiveRsiSessionJsonObject(obj: JSONObject) {
    val existingSid = userSettingsPrefs.getString(KEY_RSI_ACTIVE_SESSION_ID, "") ?: ""
    val activeSid = existingSid.ifBlank { SESSION_INSTANCE_ID }
    userSettingsPrefs
      .edit()
      .putString(KEY_RSI_ACTIVE_SESSION_ID, activeSid)
      .putString(KEY_RSI_ACTIVE_SESSION_JSON, obj.toString())
      .apply()
  }

  fun appendLifeToActiveRsiSession(record: CompletedShipLifeRecord) {
    val root = readActiveRsiSessionJsonObject()
    val prevArr = root.optJSONArray("lives") ?: JSONArray()
    val list = mutableListOf<JSONObject>()
    for (i in 0 until prevArr.length()) {
      prevArr.optJSONObject(i)?.let { list.add(it) }
    }
    list.add(record.toJson())
    val trimmed = if (list.size > 35) list.takeLast(35) else list
    val nextArr = JSONArray()
    trimmed.forEach { nextArr.put(it) }
    root.put("lives", nextArr)
    writeActiveRsiSessionJsonObject(root)
  }

  private fun appendTapToActiveRsiSession(record: HubTapTelemetryRecord) {
    val root = readActiveRsiSessionJsonObject()
    val prevArr = root.optJSONArray("taps") ?: JSONArray()
    val list = mutableListOf<JSONObject>()
    for (i in 0 until prevArr.length()) {
      prevArr.optJSONObject(i)?.let { list.add(it) }
    }
    list.add(record.toJson())
    val trimmed = if (list.size > 48) list.takeLast(48) else list
    val nextArr = JSONArray()
    trimmed.forEach { nextArr.put(it) }
    root.put("taps", nextArr)
    writeActiveRsiSessionJsonObject(root)
  }

  fun mergePerfSnapshotIntoActiveRsiSession(snap: RsiControlAndPerfSnapshot) {
    val root = readActiveRsiSessionJsonObject()
    val existing = RsiControlAndPerfSnapshot.fromJson(root.optJSONObject("perf"))
    val mergedAvgFps =
      when {
        existing.avgFps > 0f && snap.avgFps > 0f -> (existing.avgFps + snap.avgFps) * 0.5f
        snap.avgFps > 0f -> snap.avgFps
        else -> existing.avgFps
      }
    val mergedMinFps =
      when {
        existing.minFps > 0 && snap.minFps > 0 -> kotlin.math.min(existing.minFps, snap.minFps)
        snap.minFps > 0 -> snap.minFps
        else -> existing.minFps
      }
    val mergedLowFpsPct =
      when {
        existing.avgFps > 0f && snap.avgFps > 0f -> (existing.lowFpsPct + snap.lowFpsPct) * 0.5f
        snap.avgFps > 0f -> snap.lowFpsPct
        else -> existing.lowFpsPct
      }
    val mergedAbandoned =
      (existing.abandonedFlowsCsv.split(",") + snap.abandonedFlowsCsv.split(","))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString(",")
        .take(120)

    val merged =
      RsiControlAndPerfSnapshot(
        combatMissTaps = existing.combatMissTaps + snap.combatMissTaps.coerceAtLeast(0),
        secondaryDragAims = existing.secondaryDragAims + snap.secondaryDragAims.coerceAtLeast(0),
        secondaryQuickTaps = existing.secondaryQuickTaps + snap.secondaryQuickTaps.coerceAtLeast(0),
        secondaryCancels = existing.secondaryCancels + snap.secondaryCancels.coerceAtLeast(0),
        avgFps = mergedAvgFps,
        minFps = mergedMinFps,
        lowFpsPct = mergedLowFpsPct,
        netSnapBacks = existing.netSnapBacks + snap.netSnapBacks.coerceAtLeast(0),
        netHostMigrations = existing.netHostMigrations + snap.netHostMigrations.coerceAtLeast(0),
        netStallEvents = existing.netStallEvents + snap.netStallEvents.coerceAtLeast(0),
        welcomeChoice = snap.welcomeChoice.ifBlank { existing.welcomeChoice },
        maxHubGuideStep = kotlin.math.max(existing.maxHubGuideStep, snap.maxHubGuideStep),
        maxPracticeStep = kotlin.math.max(existing.maxPracticeStep, snap.maxPracticeStep),
        abandonedFlowsCsv = mergedAbandoned,
        hudOverridesSummary = snap.hudOverridesSummary.ifBlank { existing.hudOverridesSummary },
        deviceModel = snap.deviceModel.ifBlank { existing.deviceModel },
        androidSdk = if (snap.androidSdk > 0) snap.androidSdk else existing.androidSdk,
        screenBucket = if (snap.deviceModel.isNotBlank() || snap.androidSdk > 0) snap.screenBucket else existing.screenBucket,
        lastNonFatalErrorTag = snap.lastNonFatalErrorTag.ifBlank { existing.lastNonFatalErrorTag },
      )
    root.put("perf", merged.toJson())
    writeActiveRsiSessionJsonObject(root)
  }

  private fun buildCappedOutboxBundleJson(
    callsign: String,
    uid: String,
    buildVersion: Int,
    activeObj: JSONObject,
    sealedAtMs: Long,
  ): String {
    val livesList = mutableListOf<JSONObject>()
    activeObj.optJSONArray("lives")?.let { arr ->
      for (i in 0 until arr.length()) {
        arr.optJSONObject(i)?.let { livesList.add(it) }
      }
    }
    val tapsList = mutableListOf<JSONObject>()
    activeObj.optJSONArray("taps")?.let { arr ->
      for (i in 0 until arr.length()) {
        arr.optJSONObject(i)?.let { tapsList.add(it) }
      }
    }
    val perfObj = activeObj.optJSONObject("perf") ?: RsiControlAndPerfSnapshot().toJson()

    fun encode(): String {
      val bundle = JSONObject()
      bundle.put("schemaVersion", 1)
      bundle.put("buildVersion", buildVersion)
      bundle.put("uid", uid.trim().take(64))
      bundle.put("callsign", callsign.trim().take(24))
      bundle.put("sealedAtMs", sealedAtMs)
      val lArr = JSONArray()
      livesList.forEach { lArr.put(it) }
      bundle.put("lives", lArr)
      val tArr = JSONArray()
      tapsList.forEach { tArr.put(it) }
      bundle.put("taps", tArr)
      bundle.put("perf", perfObj)
      return bundle.toString()
    }

    var encoded = encode()
    while (encoded.toByteArray(Charsets.UTF_8).size > 26_000 && (livesList.isNotEmpty() || tapsList.isNotEmpty())) {
      if (tapsList.size > livesList.size && tapsList.isNotEmpty()) {
        tapsList.removeAt(0)
      } else if (livesList.isNotEmpty()) {
        livesList.removeAt(0)
      } else if (tapsList.isNotEmpty()) {
        tapsList.removeAt(0)
      }
      encoded = encode()
    }
    return encoded
  }

  private fun hasAnyRsiSessionSamples(obj: JSONObject): Boolean {
    val livesCount = obj.optJSONArray("lives")?.length() ?: 0
    val tapsCount = obj.optJSONArray("taps")?.length() ?: 0
    val hasPerf = obj.optJSONObject("perf") != null
    return livesCount > 0 || tapsCount > 0 || hasPerf
  }

  fun sealPreviousSessionForNextLaunch(
    callsign: String,
    uid: String,
    buildVersion: Int,
    currentSessionId: String = SESSION_INSTANCE_ID,
  ): Boolean {
    val storedSid = userSettingsPrefs.getString(KEY_RSI_ACTIVE_SESSION_ID, "") ?: ""
    if (storedSid.isBlank() || storedSid == currentSessionId) {
      return false
    }
    val activeObj = readActiveRsiSessionJsonObject()
    if (!hasAnyRsiSessionSamples(activeObj)) {
      userSettingsPrefs
        .edit()
        .putString(KEY_RSI_ACTIVE_SESSION_ID, currentSessionId)
        .remove(KEY_RSI_ACTIVE_SESSION_JSON)
        .apply()
      return false
    }
    val payload =
      buildCappedOutboxBundleJson(
        callsign = callsign,
        uid = uid,
        buildVersion = buildVersion,
        activeObj = activeObj,
        sealedAtMs = System.currentTimeMillis(),
      )
    userSettingsPrefs
      .edit()
      .putString(KEY_RSI_PENDING_OUTBOX_JSON, payload)
      .putString(KEY_RSI_ACTIVE_SESSION_ID, currentSessionId)
      .remove(KEY_RSI_ACTIVE_SESSION_JSON)
      .apply()
    return true
  }

  fun sealCurrentSessionForManualFlush(
    callsign: String,
    uid: String,
    buildVersion: Int,
  ): Boolean {
    val activeObj = readActiveRsiSessionJsonObject()
    if (hasAnyRsiSessionSamples(activeObj)) {
      val payload =
        buildCappedOutboxBundleJson(
          callsign = callsign,
          uid = uid,
          buildVersion = buildVersion,
          activeObj = activeObj,
          sealedAtMs = System.currentTimeMillis(),
        )
      userSettingsPrefs
        .edit()
        .putString(KEY_RSI_PENDING_OUTBOX_JSON, payload)
        .putString(KEY_RSI_ACTIVE_SESSION_ID, SESSION_INSTANCE_ID)
        .remove(KEY_RSI_ACTIVE_SESSION_JSON)
        .apply()
      return true
    }
    if (!peekPendingRsiOutboxJson().isNullOrBlank()) {
      return true
    }
    val emptyProbe =
      buildCappedOutboxBundleJson(
        callsign = callsign,
        uid = uid,
        buildVersion = buildVersion,
        activeObj = JSONObject(),
        sealedAtMs = System.currentTimeMillis(),
      )
    userSettingsPrefs
      .edit()
      .putString(KEY_RSI_PENDING_OUTBOX_JSON, emptyProbe)
      .putString(KEY_RSI_ACTIVE_SESSION_ID, SESSION_INSTANCE_ID)
      .apply()
    return true
  }

  fun peekPendingRsiOutboxJson(): String? =
    userSettingsPrefs.getString(KEY_RSI_PENDING_OUTBOX_JSON, null)?.takeIf { it.isNotBlank() }

  fun clearPendingRsiOutboxOnAck(ackMs: Long = System.currentTimeMillis()) {
    val today = pacificDayStamp(ackMs)
    val prevCount = getRsiDailyUploadCount(ackMs)
    userSettingsPrefs
      .edit()
      .remove(KEY_RSI_PENDING_OUTBOX_JSON)
      .putLong(KEY_RSI_LAST_UPLOAD_OK_MS, ackMs)
      .putString(KEY_RSI_LAST_UPLOAD_ERROR, "")
      .putInt(KEY_RSI_DAILY_UPLOAD_DAY, today)
      .putInt(KEY_RSI_DAILY_UPLOAD_COUNT, prevCount + 1)
      .apply()
  }

  companion object {
    val NON_PLAYER_SYNDICATE_TAGS: Set<String> =
      setOf(
        "",
        "GUEST",
        "GUE",
        "GUES",
        "NOV",
        "NOVA",
        "RFT",
        "BOT",
        "SOLO",
        "FREE",
        "NONE",
        "UNAFFILIATED",
        "KSTL",
        "AURL",
        "VRTX",
        "RUST",
      )

    val DRIFTER_NAMES: List<String> =
      listOf(
        "SOLARIS",
        "DRIFTER",
        "NOMAD",
        "PHANTOM",
        "STRIDER",
        "SPECTRE",
        "NOVA",
        "COMET",
        "PULSAR",
        "QUASAR",
        "KESTREL",
        "CORSAIR",
        "RAVEN",
        "FALCON",
        "SHADOW",
        "VECTOR",
        "ZENITH",
        "CYPHER",
        "ASTRAL",
        "HORIZON",
      )

    private const val PREFS_NAME = "rift_permanent_pilot_prefs"
    private const val USER_SETTINGS_PREFS_NAME = "rift_user_settings"
    private const val KEY_PRIMARY_SWORN_UID = "primary_sworn_uid_v90"
    private const val KEY_DRIFTER_CALLSIGN = "drifter_ephemeral_callsign"
    private const val KEY_PERSISTED_COMMS_JSON = "persisted_subspace_comms_v90"
    private const val KEY_HUB_TAP_BUFFER = "rift_hub_tap_buffer_v90"
    private const val KEY_BLOCKED_PILOT_UIDS = "ugc_blocked_pilot_uids"
    private const val KEY_REPORTED_PILOTS_JSON = "ugc_reported_pilots_json"
    private const val KEY_DEVICE_UID = "permanent_device_uid"
    private const val KEY_GUEST_BYPASS = "guest_bypass_enabled"
    private const val KEY_CALLSIGN = "pilot_callsign"
    private const val KEY_CALLSIGN_CHANGE_COUNT = "pilot_callsign_change_count"
    private const val KEY_INITIAL_CALLSIGN_CHOSEN = "pilot_initial_callsign_chosen"
    private const val KEY_SYNDICATE_TAG = "syndicate_tag"
    private const val KEY_SYNDICATE_NAME = "syndicate_name"
    private const val KEY_SYNDICATE_LOCK_UNTIL_MS = "syndicate_lock_until_ms"
    private const val KEY_ARMADA_NAME = "active_armada_name"
    private const val KEY_CUSTOM_SYNDICATES_JSON = "custom_syndicates_json"
    private const val KEY_CUSTOM_FRIENDS_JSON = "custom_friends_json"
    private const val KEY_SHIP_ID = "preferred_ship_id"
    private const val KEY_MODE = "preferred_mode"
    private const val KEY_BOOT_TO_NEXUS_HUB = "boot_to_nexus_hub_v30"
    private const val KEY_SFX_ENABLED = "sfx_enabled"
    private const val KEY_MUSIC_ENABLED = "music_enabled"
    private const val KEY_MUSIC_BPM = "music_bpm"
    private const val KEY_MUSIC_VOLUME = "music_volume"
    private const val KEY_SFX_VOLUME = "sfx_volume"
    private const val KEY_MUSIC_ARCHETYPE_ID = "music_archetype_id"
    private const val KEY_MUSIC_FORGE_PROMPT = "music_forge_prompt"
    private const val KEY_SYNDICATE_CHANNELS_PREFIX = "syndicate_custom_channels_"
    private const val KEY_SYNDICATE_GUESTS_PREFIX = "syndicate_invited_guests_"
    private const val KEY_SYNDICATE_CREST_PREFIX = "syndicate_crest_json_"
    private const val KEY_SYNDICATE_WAR_RECORDS_JSON = "syndicate_war_records_json"
    private const val KEY_PVP_KILLS = "pvp_kills"
    private const val KEY_PVP_DEATHS = "pvp_deaths"
    private const val KEY_PVP_BOUNTY_PEAK = "pvp_bounty_peak"
    private const val KEY_ALL_KILLS = "all_time_kills"
    private const val KEY_ALL_DEATHS = "all_time_deaths"
    private const val KEY_ALL_BOUNTY_PEAK = "all_time_bounty_peak"
    private const val KEY_CONVERGENCES_WON = "convergences_won"
    private const val KEY_HVT_ELIMINATIONS = "hvt_eliminations"
    private const val KEY_GREENS_COLLECTED = "greens_collected"
    private const val KEY_CAMERA_ZOOM = "camera_zoom_level"
    private const val KEY_PLAYFIELD_TEXT_SCALE = "playfield_text_scale"
    private const val KEY_LAST_SEEN_CHANGELOG_BUILD = "last_seen_changelog_build"

    // Pilot Level (1..100), 5 XP Sources & Rift Shards Currency Keys
    private const val KEY_XP_BUFFS = "xp_source_buffs"
    private const val KEY_XP_DAMAGE = "xp_source_damage"
    private const val KEY_XP_ACCURACY = "xp_source_accuracy"
    private const val KEY_XP_BOUNTY_EARNED = "xp_source_bounty_earned"
    private const val KEY_XP_BOUNTY_KILLED = "xp_source_bounty_killed"
    private const val KEY_RIFT_SHARDS = "rift_shards_balance"
    private const val KEY_HIGHEST_MILESTONE_LVL = "highest_milestone_level_claimed"
    private const val KEY_SPENT_CUSTOM_POINTS = "spent_customization_points"
    private const val KEY_UNLOCKED_EXTRA_SLOTS = "unlocked_extra_hull_slots"
    private const val KEY_AI_DESIGN_TOKENS = "ai_ship_design_tokens"
    private const val KEY_ACTIVE_CUSTOM_SLOT_ID = "active_custom_slot_id"
    private const val KEY_SLOT_B_UNLOCKED = "custom_slot_9b_unlocked"
    private const val KEY_SLOT_C_UNLOCKED = "custom_slot_9c_unlocked"
    private const val KEY_SLOT_D_UNLOCKED = "custom_slot_9d_unlocked"
    private const val KEY_SLOT_E_UNLOCKED = "custom_slot_9e_unlocked"
    private const val KEY_CUSTOM_SLOT_PREFIX = "custom_ship_slot_json"
    private const val KEY_ALL_TIME_PEAK_SNAPSHOT = "all_time_peak_bounty_snapshot_json"
    private const val KEY_PVP_PEAK_SNAPSHOT = "pvp_peak_bounty_snapshot_json"
    private const val KEY_SYNDICATE_HISTORY_JSON = "syndicate_service_history_json"
    private const val KEY_FIRST_COMMISSION_MS = "pilot_first_commission_ms"
    private const val KEY_LIVE_RESONANCE = "conduit_live_resonance"
    private const val KEY_PEAK_RESONANCE = "conduit_peak_resonance"
    private const val KEY_RESONANCE_MIGRATED = "conduit_resonance_migrated_v57"
    private const val KEY_SHIP_RESONANCE_PREFIX = "conduit_ship_resonance_v83_"
    private const val KEY_SHIP_RESONANCE_MIGRATED = "conduit_ship_resonance_migrated_v83"
    private const val KEY_DAILY_DIRECTIVES_UTC_DAY = "daily_directives_utc_day"
    private const val KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX = "daily_directive_prog_"
    private const val KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX = "daily_directive_claimed_"
    private const val KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX = "daily_directive_salt_"
    private const val KEY_DAILY_DIRECTIVE_REROLL_USED = "daily_directive_reroll_used"
    private const val KEY_DAILY_SWEEP_CLAIMED = "daily_directive_sweep_claimed"
    private const val KEY_SWORN_PRACTICE_TUTORIAL_DONE = "sworn_practice_tutorial_done_v79"
    private const val KEY_SHIP_SURVIVAL_PREFIX = "ship_survival_v103_"
    private const val KEY_RECENT_SHIP_LIVES_JSON = "recent_ship_lives_v103_json"
    private const val KEY_HUB_TAP_HISTORY_JSON = "rift_hub_tap_history_v115_json"
    private const val KEY_LAST_READ_COMMS_MS = "last_read_subspace_comms_ms_v115"
    private const val KEY_SYNDICATE_INVITE_ONLY_PREFIX = "syndicate_invite_only_v115_"
    private const val KEY_SYNDICATE_OFFICERS_PREFIX = "syndicate_officers_v115_"
    private const val KEY_MATCHES_PLAYED = "career_matches_played_v115"
    private const val KEY_MATCHES_LOST = "career_matches_lost_v115"
    private const val KEY_CAREER_ASSISTS = "career_assists_v115"
    private const val KEY_CAREER_SHOTS_FIRED = "career_shots_fired_v115"
    private const val KEY_CAREER_SHOTS_HIT = "career_shots_hit_v115"
    private const val KEY_RIFT_CAPTURES = "career_rift_captures_v115"
    private const val KEY_PROG_UPDATED_AT_MS = "pilot_prog_updated_at_ms"
    private const val KEY_LOW_GRAPHICS_MODE = "rift_low_graphics_mode"
    private const val KEY_RSI_TELEMETRY_MODE = "rsi_telemetry_mode_v199"
    private const val KEY_RSI_QUOTA_PAUSED_UNTIL_MS = "rsi_quota_paused_until_ms_v199"
    private const val KEY_RSI_LAST_UPLOAD_OK_MS = "rsi_last_upload_ok_ms_v199"
    private const val KEY_RSI_LAST_UPLOAD_ERROR = "rsi_last_upload_error_v199"
    private const val KEY_RSI_DAILY_UPLOAD_COUNT = "rsi_daily_upload_count_v199"
    private const val KEY_RSI_DAILY_UPLOAD_DAY = "rsi_daily_upload_day_v199"
    private const val KEY_RSI_ACTIVE_SESSION_ID = "rsi_active_session_id_v199"
    private const val KEY_RSI_ACTIVE_SESSION_JSON = "rsi_active_session_json_v199"
    private const val KEY_RSI_PENDING_OUTBOX_JSON = "rsi_pending_outbox_json_v199"

    val SESSION_INSTANCE_ID: String = UUID.randomUUID().toString()

    const val FIFTEEN_DAYS_MS = 15L * 24L * 3600L * 1000L

    /**
     * Cumulative XP required to reach the start of Level [level] (1..100).
     * Level 1 starts at 0 XP; Level 2 requires 250 XP; each subsequent level step requires +50 XP more.
     */
    fun xpForLevelStart(level: Int): Long {
      val clamped = level.coerceIn(1, 100)
      if (clamped <= 1) return 0L
      val n = (clamped - 1).toLong()
      return n * 250L + (n * (n - 1L) / 2L) * 50L
    }

    /**
     * Computes Pilot Level (1..100) from cumulative total XP.
     */
    fun computeLevelFromTotalXp(totalXp: Long): Int {
      val cleanXp = totalXp.coerceAtLeast(0L)
      for (lvl in 100 downTo 1) {
        if (cleanXp >= xpForLevelStart(lvl)) {
          return lvl
        }
      }
      return 1
    }

    /**
     * Returns (xpIntoCurrentLevel, xpSpanForCurrentLevel, progressFraction 0f..1f).
     */
    fun getXpProgressInLevel(totalXp: Long): Triple<Long, Long, Float> {
      val cleanXp = totalXp.coerceAtLeast(0L)
      val lvl = computeLevelFromTotalXp(cleanXp)
      if (lvl >= 100) {
        val capXp = xpForLevelStart(100)
        return Triple(cleanXp - capXp, 0L, 1.0f)
      }
      val startXp = xpForLevelStart(lvl)
      val nextXp = xpForLevelStart(lvl + 1)
      val span = (nextXp - startXp).coerceAtLeast(1L)
      val into = (cleanXp - startXp).coerceAtLeast(0L)
      val frac = (into.toFloat() / span.toFloat()).coerceIn(0f, 1f)
      return Triple(into, span, frac)
    }
  }
}

```

### FILE: app/src/main/java/com/example/data/RiftBillingManager.kt
```
package com.example.data

import android.app.Activity
import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

const val STUDIO_LEGAL_NAME: String = "Threshold Dynamics Studio, LLC"
const val ENABLE_LIVE_PLAY_BILLING: Boolean = false
const val TESTER_INFINITE_SHARD_BALANCE: Long = 999L

val TESTER_INFINITE_SHARDS_ACTIVE: Boolean
  get() = !RiftBillingManager.isLivePlayBillingEnabled

data class ShardVaultSkuPack(
  val productId: String,
  val title: String,
  val shardAmount: Long,
  val bonusShards: Long,
  val displayPriceUsd: String,
  val badgeLabel: String,
  val accentHex: String,
) {
  val totalShards: Long
    get() = shardAmount + bonusShards
}

sealed interface ShardPurchaseResult {
  data class VerifiedAndCredited(
    val productId: String,
    val purchaseToken: String,
    val shardsCredited: Long,
  ) : ShardPurchaseResult

  data class TesterModeDormantNotice(
    val productId: String,
    val message: String,
  ) : ShardPurchaseResult

  data class BillingUnavailable(
    val reason: String,
  ) : ShardPurchaseResult
}

/**
 * Production-ready Google Play Billing & Tester Treasury controller for RIFT
 * (Threshold Dynamics Studio, LLC).
 *
 * While [ENABLE_LIVE_PLAY_BILLING] is `false`, all testers operate with a non-depleting
 * `999` Rift Shard treasury so every cosmetic, Rift Frame bay (A–E), respec, and
 * Hull Forge voucher can be tested freely while commercial Play Billing stays cleanly dormant.
 */
object RiftBillingManager {
  const val STUDIO_LEGAL_NAME: String = com.example.data.STUDIO_LEGAL_NAME
  const val ENABLE_LIVE_PLAY_BILLING: Boolean = com.example.data.ENABLE_LIVE_PLAY_BILLING
  const val TESTER_INFINITE_SHARD_BALANCE: Long = com.example.data.TESTER_INFINITE_SHARD_BALANCE

  val isLivePlayBillingEnabled: Boolean
    get() = System.getProperty("nexus.live.play.billing")?.toBoolean() ?: ENABLE_LIVE_PLAY_BILLING

  val TESTER_INFINITE_SHARDS_ACTIVE: Boolean
    get() = !isLivePlayBillingEnabled

  val OFFICIAL_SKU_CATALOG: List<ShardVaultSkuPack> =
    listOf(
      ShardVaultSkuPack(
        productId = "shards_250",
        title = "DRIFTER POUCH",
        shardAmount = 50L,
        bonusShards = 0L,
        displayPriceUsd = "$1.99",
        badgeLabel = "STARTER",
        accentHex = "#38BDF8",
      ),
      ShardVaultSkuPack(
        productId = "shards_700",
        title = "VANGUARD CACHE",
        shardAmount = 120L,
        bonusShards = 20L,
        displayPriceUsd = "$4.99",
        badgeLabel = "+20 BONUS",
        accentHex = "#00F5D4",
      ),
      ShardVaultSkuPack(
        productId = "shards_2000",
        title = "CONDUIT VAULT",
        shardAmount = 330L,
        bonusShards = 70L,
        displayPriceUsd = "$12.99",
        badgeLabel = "POPULAR",
        accentHex = "#A855F7",
      ),
      ShardVaultSkuPack(
        productId = "shards_5000",
        title = "ARCHON TREASURY",
        shardAmount = 800L,
        bonusShards = 200L,
        displayPriceUsd = "$29.99",
        badgeLabel = "BEST VALUE",
        accentHex = "#FACC15",
      ),
    )

  fun findSkuByProductId(productId: String): ShardVaultSkuPack? =
    OFFICIAL_SKU_CATALOG.firstOrNull { it.productId.equals(productId.trim(), ignoreCase = true) }

  fun effectiveShardBalance(storedShards: Long): Long =
    if (TESTER_INFINITE_SHARDS_ACTIVE) {
      maxOf(storedShards, TESTER_INFINITE_SHARD_BALANCE)
    } else {
      storedShards.coerceAtLeast(0L)
    }

  fun canAffordShardSpend(currentShards: Long, cost: Long): Boolean {
    if (cost <= 0L) return true
    if (TESTER_INFINITE_SHARDS_ACTIVE) return true
    return currentShards >= cost
  }

  fun computeBalanceAfterSpend(currentShards: Long, cost: Long): Long {
    if (cost <= 0L) return effectiveShardBalance(currentShards)
    return if (TESTER_INFINITE_SHARDS_ACTIVE) {
      maxOf(currentShards, TESTER_INFINITE_SHARD_BALANCE)
    } else {
      (currentShards - cost).coerceAtLeast(0L)
    }
  }

  suspend fun launchShardPackPurchaseFlow(
    activity: Activity?,
    sku: ShardVaultSkuPack,
    currentUid: String = "",
    callsign: String = "",
  ): ShardPurchaseResult {
    if (!isLivePlayBillingEnabled) {
      return ShardPurchaseResult.TesterModeDormantNotice(
        productId = sku.productId,
        message =
          "TESTER TREASURY ACTIVE: INFINITE 999 RIFT SHARDS ENABLED. " +
            "GOOGLE PLAY BILLING ($STUDIO_LEGAL_NAME) STANDING BY FOR COMMERCIAL RELEASE.",
      )
    }

    if (activity == null || activity.isFinishing) {
      return ShardPurchaseResult.BillingUnavailable(
        reason = "BILLING ACTIVITY CONTEXT UNAVAILABLE. RETURN TO RIFT CONDUIT AND RETRY."
      )
    }

    val signedInUid = Firebase.auth.currentUser?.uid?.trim().orEmpty().ifEmpty { currentUid.trim() }
    if (signedInUid.isEmpty() || signedInUid.startsWith("dev_")) {
      return ShardPurchaseResult.BillingUnavailable(
        reason = "LINK GOOGLE PLAY / SWORN PILOT ACCOUNT IN HELM SYSTEMS BEFORE PURCHASING RIFT SHARDS."
      )
    }

    val billingClientAvailable =
      runCatching {
          Class.forName("com.android.billingclient.api.BillingClient")
          true
        }
        .getOrDefault(false)

    if (!billingClientAvailable) {
      return ShardPurchaseResult.BillingUnavailable(
        reason =
          "GOOGLE PLAY BILLING SDK NOT ATTACHED FOR SKU [${sku.productId.uppercase(Locale.US)}] ($callsign)."
      )
    }

    return ShardPurchaseResult.BillingUnavailable(
      reason =
        "GOOGLE PLAY CONSOLE PRODUCT [${sku.productId}] AWAITING LIVE MERCHANT ACTIVATION ($STUDIO_LEGAL_NAME)."
    )
  }

  fun resolveNamedFirestore(context: Context?): FirebaseFirestore? =
    runCatching {
        val appCtx = context?.applicationContext ?: return@runCatching null
        FirebaseFirestore.getInstance(appCtx.getString(R.string.firestore_database_id))
      }
      .getOrNull()

  /**
   * Records a verified Google Play `purchaseToken` idempotently in Firestore (`pilot_shard_purchases`)
   * before crediting consumable Rift Shards so replay/duplicate tokens can never double-credit.
   */
  suspend fun recordVerifiedPurchaseTokenBestEffort(
    firestore: FirebaseFirestore?,
    uid: String,
    callsign: String,
    sku: ShardVaultSkuPack,
    purchaseToken: String,
    orderId: String = "",
  ): Boolean {
    val db = firestore ?: return false
    val cleanToken = purchaseToken.trim().replace(Regex("[^a-zA-Z0-9_\\-.]"), "").take(120)
    val cleanUid = uid.trim()
    if (cleanToken.isEmpty() || cleanUid.isEmpty() || cleanUid.startsWith("dev_")) {
      return false
    }
    return try {
      val docRef = db.collection("pilot_shard_purchases").document(cleanToken)
      val existing = docRef.get().await()
      if (existing.exists()) {
        false
      } else {
        val payload =
          mapOf(
            "userId" to cleanUid,
            "callsign" to UgcModeration.sanitizeIdentifier(callsign, "PILOT"),
            "productId" to sku.productId,
            "baseShards" to sku.shardAmount,
            "bonusShards" to sku.bonusShards,
            "shardsCredited" to sku.totalShards,
            "displayPriceUsd" to sku.displayPriceUsd,
            "orderId" to orderId.trim().take(64),
            "publisher" to STUDIO_LEGAL_NAME,
            "verifiedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(payload).await()
        true
      }
    } catch (ce: CancellationException) {
      throw ce
    } catch (_: Exception) {
      false
    }
  }
}

```

### FILE: app/src/main/java/com/example/data/RiftModels.kt
```
package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale
import org.json.JSONObject

object RiftCommunityRoles {
  val VERIFIED_DEV_CALLSIGNS: Set<String> = setOf("GRATZ", "GRATZDUDE", "ARCHITECT")
  val VERIFIED_DEV_UIDS: MutableSet<String> = mutableSetOf()

  fun isDeveloperArchitect(uid: String, callsign: String): Boolean {
    val cleanUid = uid.trim()
    if (cleanUid.isNotBlank() && cleanUid in VERIFIED_DEV_UIDS) return true
    val cleanCallsign = callsign.trim().uppercase(Locale.US)
    return cleanCallsign in VERIFIED_DEV_CALLSIGNS
  }
}

@IgnoreExtraProperties
data class PilotDossier(
  @DocumentId val id: String = "",
  val userId: String = "",
  val callsign: String = "COMMANDER",
  val syndicateTag: String = "GUEST",
  val syndicateName: String = "Unaffiliated",
  val preferredShipId: Long = 1L,
  val preferredFoundry: String = "Independent",
  val preferredMode: String = "FFA",
  val pvpKills: Long = 0L,
  val pvpDeaths: Long = 0L,
  val pvpBountyPeak: Long = 100L,
  val allTimeKills: Long = 0L,
  val allTimeDeaths: Long = 0L,
  val allTimeBountyPeak: Long = 100L,
  val convergencesWon: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class LeaderboardEntry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val visibility: String = "public",
  val callsign: String = "COMMANDER",
  val syndicateTag: String = "GUEST",
  val armadaTag: String = "SOLO",
  val armadaTierSize: Int = 1,
  val shipId: Long = 1L,
  val foundry: String = "Independent",
  val pvpKills: Long = 0L,
  val pvpDeaths: Long = 0L,
  val pvpBounty: Long = 100L,
  val allTimeKills: Long = 0L,
  val allTimeDeaths: Long = 0L,
  val allTimeBounty: Long = 100L,
  val convergencesWon: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LivePilotState(
  @DocumentId val id: String = "",
  val userId: String = "",
  val visibility: String = "public",
  val sectorId: String = "warzone_10v10",
  val callsign: String = "COMMANDER",
  val syndicateTag: String = "",
  val armadaName: String = "",
  val shipId: Long = 1L,
  val freq: Long = 0L,
  val x: Double = 2000.0,
  val y: Double = 2000.0,
  val vx: Double = 0.0,
  val vy: Double = 0.0,
  val angle: Double = 0.0,
  val weaponAngle: Double = 0.0,
  @get:PropertyName("isFiringPrimary") @PropertyName("isFiringPrimary") val isFiringPrimary: Boolean = false,
  @get:PropertyName("isAfterburning") @PropertyName("isAfterburning") val isAfterburning: Boolean = false,
  @get:PropertyName("isCloaked") @PropertyName("isCloaked") val isCloaked: Boolean = false,
  @get:PropertyName("isRespawning") @PropertyName("isRespawning") val isRespawning: Boolean = false,
  @get:PropertyName("isInStasisBrig") @PropertyName("isInStasisBrig") val isInStasisBrig: Boolean = false,
  val secondarySeq: Long = 0L,
  val secondaryType: String = "NONE",
  val secondaryAim: Double = 0.0,
  val energy: Long = 2400L,
  val maxEnergy: Long = 2400L,
  val bounty: Long = 100L,
  val liveResonance: Long = 0L,
  val lastPingType: String = "NONE",
  val lastPingX: Double = 0.0,
  val lastPingY: Double = 0.0,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
  @get:Exclude val localSyncSeq: Long = 0L,
)

data class CloudSyncHealth(
  val isConnected: Boolean = false,
  val lastHeartbeatOkMs: Long = 0L,
  val lastSnapshotOkMs: Long = 0L,
  val statusLabel: String = "STANDBY",
  val lastError: String? = null,
)

@Keep
@IgnoreExtraProperties
data class SectorCombatEvent(
  @DocumentId val id: String = "",
  val senderUid: String = "",
  val targetUid: String = "",
  val sectorId: String = "SECTOR_CONVERGENCE",
  val eventType: String = "HIT",
  val damage: Long = 0L,
  val bountyAward: Long = 0L,
  val weaponLabel: String = "",
  val senderCallsign: String = "PILOT",
  val senderTag: String = "",
  val senderShipId: Long = 1L,
  val createdAtMs: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SectorInstanceState(
  @DocumentId val id: String = "",
  val sectorId: String = "SECTOR_CONVERGENCE",
  val hostUid: String = "",
  val fluxCarrierUid: String = "",
  val fluxOrbX: Double = 4000.0,
  val fluxOrbY: Double = 3680.0,
  val fluxOrbVx: Double = 0.0,
  val fluxOrbVy: Double = 0.0,
  val fluxTier: Long = 0L,
  val fluxHoldSec: Double = 0.0,
  val rcWestScore: Double = 0.0,
  val rcEastScore: Double = 0.0,
  val rcTimerSec: Double = 180.0,
  val rcAlphaCtrl: Double = 0.0,
  val rcAlphaLock: Long = -1L,
  val rcOmegaCtrl: Double = 0.0,
  val rcOmegaLock: Long = -1L,
  val sbTimerSec: Double = 180.0,
  val sbWestCaps: Long = 0L,
  val sbEastCaps: Long = 0L,
  val sbWestCoreHp: Double = 6000.0,
  val sbEastCoreHp: Double = 6000.0,
  val jailedUidsCsv: String = "",
  val updatedAtMs: Long = 0L,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SyndicateInfo(
  @DocumentId val id: String = "",
  val ownerId: String = "",
  val tag: String = "",
  val name: String = "",
  val foundryOrigin: String = "Independent",
  val motto: String = "",
  val memberCount: Int = 1,
  val combinedBounty: Long = 100L,
  @get:PropertyName("isCustom") @PropertyName("isCustom") val isCustom: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun isRealPlayerFoundedSyndicate(): Boolean {
    val cleanId = id.trim().lowercase(Locale.US)
    val cleanTag = tag.trim().uppercase(Locale.US)
    val cleanOwner = ownerId.trim()
    if (!isCustom) return false
    if (cleanId in setOf("syn_aex", "syn_obs", "syn_sol", "syn_vtx", "syn_rft")) return false
    if (
      cleanOwner.isEmpty() ||
        cleanOwner.startsWith("dev_", ignoreCase = true) ||
        cleanOwner.startsWith("drifter_", ignoreCase = true) ||
        cleanOwner.startsWith("guest_", ignoreCase = true) ||
        cleanOwner.startsWith("bot_", ignoreCase = true)
    ) {
      return false
    }
    if (cleanTag.length !in 1..4) return false
    if (
      cleanTag in
        setOf(
          "BOT",
          "RFT",
          "GUEST",
          "GUE",
          "GUES",
          "NOV",
          "NOVA",
          "FREE",
          "SOLO",
          "UNAFFILIATED",
          "NONE",
          "KSTL",
          "AURL",
          "VRTX",
          "RUST",
        )
    ) {
      return false
    }
    return true
  }

  fun isValidRealPlayerSyndicate(): Boolean = isRealPlayerFoundedSyndicate()
}

data class SyndicateMemberEntry(
  val uid: String,
  val callsign: String,
  val tag: String,
  val shipId: Int,
  val shipName: String,
  val role: String,
  val bountyContribution: Long,
  val kills: Long,
  val isOnline: Boolean,
  val isLocalPlayer: Boolean = false,
)

data class PilotAchievement(
  val id: String,
  val title: String,
  val description: String,
  val unlocked: Boolean,
  val progressText: String,
)

data class FriendPilotEntry(
  val uid: String,
  val callsign: String,
  val syndicateTag: String,
  val shipId: Int,
  val statusText: String,
  val isOnline: Boolean,
  val currentArmadaName: String,
  val currentArmadaCount: Int,
  val bounty: Int,
)

data class ArmadaMemberSlot(
  val uid: String,
  val callsign: String,
  val syndicateTag: String,
  val shipId: Int,
  val isLeader: Boolean = false,
  val resonance: Int = 0,
  val isOnline: Boolean = true,
  val activityLabel: String = "ONLINE",
)

@Keep
@IgnoreExtraProperties
data class CloudCustomGameRoom(
  @DocumentId val id: String = "",
  val roomCode: String = "",
  val instanceId: String = "",
  val hostUid: String = "",
  val hostCallsign: String = "PILOT",
  val title: String = "",
  val visibility: String = "public",
  @get:PropertyName("privateRoom") @PropertyName("privateRoom") val privateRoom: Boolean = false,
  val baseMode: String = "SECTOR_CONVERGENCE",
  val teamSizeBracket: Int = 5,
  val matchDurationMinutes: Int = 10,
  val allowArmadasInFfa: Boolean = true,
  val botsEnabled: Boolean = true,
  val bulletSizeMult: Double = 1.0,
  val damageMult: Double = 1.0,
  val speedMult: Double = 1.0,
  val healthMult: Double = 1.0,
  val rechargeMult: Double = 1.0,
  val crateSpawnMult: Double = 1.0,
  val damageTakenScalePct: Int = 100,
  val weaponFluxCostScalePct: Int = 100,
  val botCount: Int = 12,
  val botSkillLevel: Int = 1,
  val scoreCap: Int = 50,
  val createdAtMs: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SyndicateChatMessage(
  @DocumentId val id: String = "",
  val senderUid: String = "",
  val senderCallsign: String = "PILOT",
  val senderSyndicateTag: String = "",
  val timestampLabel: String = "JUST NOW",
  val messageText: String = "",
  @get:PropertyName("isArmadaRecruitBanner") @PropertyName("isArmadaRecruitBanner") val isArmadaRecruitBanner: Boolean = false,
  val armadaName: String = "",
  val armadaCurrentSize: Int = 1,
  val armadaMaxSize: Int = 5,
  val armadaObjective: String = "",
  val requestSent: Boolean = false,
  val createdAtMs: Long = System.currentTimeMillis(),
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun normalizedChannelKey(): String {
    val raw = timestampLabel.trim().uppercase(Locale.US)
    return when {
      raw.isEmpty() || raw == "JUST NOW" || raw == "LIVE" || raw == "#MAIN-LOBBY" || raw == "MAIN-LOBBY" ->
        "#SECTOR-LOUNGE"
      raw == "#CHANGE-LOG" || raw == "CHANGE-LOG" || raw == "#PATCH-LOG" -> "#PATCH-LOG"
      raw == "#BUG-REPORT" || raw == "BUG-REPORT" || raw == "#BUG-REPORTS" -> "#BUG-REPORTS"
      raw == "#ARMADA-CHAT" || raw == "ARMADA-CHAT" ->
        if (armadaName.isNotBlank()) "STRIKE:${armadaName.trim().uppercase(Locale.US)}".take(24)
        else "STRIKE:SQUAD"
      raw.startsWith("SYNDICATE:") -> {
        val sub = raw.removePrefix("SYNDICATE:").trim().let { if (it.startsWith("#")) it else "#$it" }
        val tag = senderSyndicateTag.trim().uppercase(Locale.US).take(4).ifEmpty { "SYN" }
        "SYN:$tag:$sub".take(24)
      }
      raw.startsWith("SYN:") || raw.startsWith("STRIKE:") -> raw.take(24)
      raw.startsWith("#") -> raw.take(24)
      else -> "#$raw".take(24)
    }
  }

  fun resolvedChannelKey(): String = normalizedChannelKey().lowercase(Locale.US)

  fun isBugReportCard(): Boolean =
    resolvedChannelKey() == "#bug-reports" || armadaObjective.startsWith("BUG|", ignoreCase = true)

  fun isBuildShareCard(): Boolean = armadaObjective.startsWith("BUILD|", ignoreCase = true)

  fun isPrivateRoomInviteCard(): Boolean = armadaObjective.startsWith("ROOM|", ignoreCase = true)

  fun parsedBuildShareRecipeJson(): String? {
    if (!isBuildShareCard()) return null
    val fromObjective = armadaObjective.substringAfter("|", "").trim()
    if (fromObjective.startsWith("{") && fromObjective.endsWith("}")) return fromObjective
    val braceStart = messageText.indexOf('{')
    val braceEnd = messageText.lastIndexOf('}')
    if (braceStart >= 0 && braceEnd > braceStart) {
      return messageText.substring(braceStart, braceEnd + 1).trim()
    }
    return fromObjective.takeIf { it.isNotEmpty() }
  }

  fun parsedRoomCode(): String? {
    if (!isPrivateRoomInviteCard()) return null
    val parts = armadaObjective.split("|")
    val fromObj =
      parts
        .getOrNull(1)
        ?.trim()
        ?.uppercase(Locale.US)
        ?.replace(Regex("[^A-Z0-9]"), "")
        ?.take(6)
        .orEmpty()
    if (fromObj.length in 4..6) return fromObj
    val regexMatch = Regex("\\b([A-Z0-9]{6})\\b").find(messageText.uppercase(Locale.US))
    return regexMatch?.groupValues?.getOrNull(1)
  }
}

data class SectorBugReport(
  val id: String = "",
  val reporterUid: String = "",
  val reporterCallsign: String = "",
  val syndicateTag: String = "",
  val category: String = "PHYSICS / COLLISION",
  val description: String = "",
  val buildVersion: Int = 57,
  val activeMode: String = "NEXUS_LOBBY",
  val activeShipId: Int = 1,
  val screenDpSummary: String = "",
  val createdAtMs: Long = System.currentTimeMillis(),
)

data class CloudSyndicateMeta(
  val tag: String = "",
  val ownerId: String = "",
  val crestJson: String = "",
  val customChannels: List<String> = listOf("#general"),
  val invitedGuests: Set<String> = emptySet(),
  val inviteOnly: Boolean = false,
  val officerCallsigns: Set<String> = emptySet(),
  val updatedAtMs: Long = 0L,
)

data class ExecutionerTelemetry(
  val survivedToConvergence: Boolean = false,
  val killerCallsign: String = "",
  val killerSyndicateTag: String = "GUEST",
  val killerShip: String = "",
  val killingWeapon: String = "",
  val killerBountyAtKill: Int = 0,
  val bountyEarnedFromYou: Int = 0,
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("survivedToConvergence", survivedToConvergence)
      put("killerCallsign", killerCallsign)
      put("killerSyndicateTag", killerSyndicateTag)
      put("killerShip", killerShip)
      put("killingWeapon", killingWeapon)
      put("killerBountyAtKill", killerBountyAtKill)
      put("bountyEarnedFromYou", bountyEarnedFromYou)
    }

  companion object {
    fun fromJson(obj: JSONObject?): ExecutionerTelemetry {
      if (obj == null) return ExecutionerTelemetry()
      val rawTag = obj.optString("killerSyndicateTag", "GUEST").uppercase(Locale.US)
      val cleanTag = if (rawTag in setOf("KSTL", "AURL", "VRTX", "RUST", "")) "GUEST" else rawTag
      return ExecutionerTelemetry(
        survivedToConvergence = obj.optBoolean("survivedToConvergence", false),
        killerCallsign = obj.optString("killerCallsign", ""),
        killerSyndicateTag = cleanTag,
        killerShip = stripShipNumberPrefix(obj.optString("killerShip", "")),
        killingWeapon = obj.optString("killingWeapon", ""),
        killerBountyAtKill = obj.optInt("killerBountyAtKill", 0),
        bountyEarnedFromYou = obj.optInt("bountyEarnedFromYou", 0),
      )
    }
  }
}

private fun stripShipNumberPrefix(raw: String): String =
  raw
    .trim()
    .replace(Regex("^\\d+\\s*-\\s*"), "")
    .replace("9A", "Frame A")
    .replace("9B", "Frame B")
    .replace("9C", "Frame C")
    .replace("9D", "Frame D")
    .replace("9E", "Frame E")

data class CurrentLifeStats(
  var bountyReached: Int = 100,
  var shipId: Int = 1,
  var shipFlown: String = "Pulsar",
  var timeSurvivedSec: Float = 0f,
  var pvpKills: Int = 0,
  var botKills: Int = 0,
  var hvtShutdowns: Int = 0,
  var damageDealt: Float = 0f,
  var damageTaken: Float = 0f,
  var shotsFired: Int = 0,
  var shotsHit: Int = 0,
  var buffsCollected: Int = 0,
) {
  fun accuracyPercent(): Int {
    if (shotsFired <= 0) return 0
    return ((shotsHit.toFloat() / shotsFired.toFloat()) * 100f).toInt().coerceIn(0, 100)
  }

  fun toSnapshot(
    executioner: ExecutionerTelemetry = ExecutionerTelemetry(),
    recordedAtMs: Long = System.currentTimeMillis(),
  ): PeakBountyRunSnapshot =
    PeakBountyRunSnapshot(
      bountyReached = bountyReached,
      shipId = shipId,
      shipFlown = shipFlown,
      timeSurvivedSec = timeSurvivedSec,
      pvpKills = pvpKills,
      botKills = botKills,
      hvtShutdowns = hvtShutdowns,
      damageDealt = damageDealt,
      damageTaken = damageTaken,
      shotsFired = shotsFired,
      shotsHit = shotsHit,
      buffsCollected = buffsCollected,
      recordedAtMs = recordedAtMs,
      executioner = executioner,
    )
}

data class PeakBountyRunSnapshot(
  val bountyReached: Int = 100,
  val shipId: Int = 1,
  val shipFlown: String = "Pulsar",
  val timeSurvivedSec: Float = 0f,
  val pvpKills: Int = 0,
  val botKills: Int = 0,
  val hvtShutdowns: Int = 0,
  val damageDealt: Float = 0f,
  val damageTaken: Float = 0f,
  val shotsFired: Int = 0,
  val shotsHit: Int = 0,
  val buffsCollected: Int = 0,
  val recordedAtMs: Long = System.currentTimeMillis(),
  val executioner: ExecutionerTelemetry = ExecutionerTelemetry(),
) {
  fun accuracyPercent(): Int {
    if (shotsFired <= 0) return 0
    return ((shotsHit.toFloat() / shotsFired.toFloat()) * 100f).toInt().coerceIn(0, 100)
  }

  fun formattedDuration(): String {
    val totalSec = timeSurvivedSec.toInt().coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return String.format(Locale.US, "%dm %02ds", mins, secs)
  }

  fun toJsonString(): String =
    JSONObject().apply {
      put("bountyReached", bountyReached)
      put("shipId", shipId)
      put("shipFlown", shipFlown)
      put("timeSurvivedSec", timeSurvivedSec.toDouble())
      put("pvpKills", pvpKills)
      put("botKills", botKills)
      put("hvtShutdowns", hvtShutdowns)
      put("damageDealt", damageDealt.toDouble())
      put("damageTaken", damageTaken.toDouble())
      put("shotsFired", shotsFired)
      put("shotsHit", shotsHit)
      put("buffsCollected", buffsCollected)
      put("recordedAtMs", recordedAtMs)
      put("executioner", executioner.toJson())
    }.toString()

  companion object {
    fun fromJsonString(raw: String?): PeakBountyRunSnapshot? {
      if (raw.isNullOrBlank()) return null
      return try {
        val obj = JSONObject(raw)
        PeakBountyRunSnapshot(
          bountyReached = obj.optInt("bountyReached", 100),
          shipId = obj.optInt("shipId", 1),
          shipFlown = stripShipNumberPrefix(obj.optString("shipFlown", "Pulsar")).ifEmpty { "Pulsar" },
          timeSurvivedSec = obj.optDouble("timeSurvivedSec", 0.0).toFloat(),
          pvpKills = obj.optInt("pvpKills", 0),
          botKills = obj.optInt("botKills", 0),
          hvtShutdowns = obj.optInt("hvtShutdowns", 0),
          damageDealt = obj.optDouble("damageDealt", 0.0).toFloat(),
          damageTaken = obj.optDouble("damageTaken", 0.0).toFloat(),
          shotsFired = obj.optInt("shotsFired", 0),
          shotsHit = obj.optInt("shotsHit", 0),
          buffsCollected = obj.optInt("buffsCollected", 0),
          recordedAtMs = obj.optLong("recordedAtMs", System.currentTimeMillis()),
          executioner = ExecutionerTelemetry.fromJson(obj.optJSONObject("executioner")),
        )
      } catch (_: Exception) {
        null
      }
    }
  }
}

data class SyndicateServiceEntry(
  val syndicateTag: String,
  val syndicateName: String,
  val role: String = "Pilot",
  val joinedTimestamp: Long,
  val leftTimestamp: Long = 0L,
  val totalKills: Long = 0L,
  val peakBountyAchieved: Long = 100L,
  val publicGameWins: Long = 0L,
) {
  val isActive: Boolean
    get() = leftTimestamp <= 0L

  fun formatTenure(nowMs: Long = System.currentTimeMillis()): String {
    val endMs = if (leftTimestamp > 0L) leftTimestamp else nowMs
    val elapsedMs = (endMs - joinedTimestamp).coerceAtLeast(0L)
    val totalMinutes = elapsedMs / 60_000L
    val days = totalMinutes / (24L * 60L)
    val hours = (totalMinutes / 60L) % 24L
    val mins = totalMinutes % 60L
    return String.format(Locale.US, "%dd %dh %dm", days, hours, mins)
  }

  fun toJson(): JSONObject =
    JSONObject().apply {
      put("syndicateTag", syndicateTag)
      put("syndicateName", syndicateName)
      put("role", role)
      put("joinedTimestamp", joinedTimestamp)
      put("leftTimestamp", leftTimestamp)
      put("totalKills", totalKills)
      put("peakBountyAchieved", peakBountyAchieved)
      put("publicGameWins", publicGameWins)
    }

  companion object {
    fun fromJson(obj: JSONObject): SyndicateServiceEntry {
      val rawTag = obj.optString("syndicateTag", "GUEST").uppercase(Locale.US)
      val cleanTag = if (rawTag in setOf("KSTL", "AURL", "VRTX", "RUST", "")) "GUEST" else rawTag
      val rawName = obj.optString("syndicateName", "Unaffiliated")
      val cleanName =
        if (
          rawName.contains("Kestrel", ignoreCase = true) ||
            rawName.contains("Aurelia", ignoreCase = true) ||
            rawName.contains("Vortex", ignoreCase = true) ||
            rawName.contains("Rustweld", ignoreCase = true)
        ) {
          "Unaffiliated"
        } else {
          rawName
        }
      return SyndicateServiceEntry(
        syndicateTag = cleanTag,
        syndicateName = cleanName,
        role = obj.optString("role", "Pilot"),
        joinedTimestamp = obj.optLong("joinedTimestamp", System.currentTimeMillis()),
        leftTimestamp = obj.optLong("leftTimestamp", 0L),
        totalKills = obj.optLong("totalKills", 0L),
        peakBountyAchieved = obj.optLong("peakBountyAchieved", 100L),
        publicGameWins = obj.optLong("publicGameWins", 0L),
      )
    }
  }
}

data class SyndicateWarRecord(
  val tag: String,
  val warTrophies: Int = 1000,
  val warWins: Int = 0,
  val warLosses: Int = 0,
  val warStreak: Int = 0,
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("tag", tag)
      put("warTrophies", warTrophies)
      put("warWins", warWins)
      put("warLosses", warLosses)
      put("warStreak", warStreak)
    }

  companion object {
    fun fromJson(tag: String, obj: JSONObject): SyndicateWarRecord =
      SyndicateWarRecord(
        tag = obj.optString("tag", tag),
        warTrophies = obj.optInt("warTrophies", 1000),
        warWins = obj.optInt("warWins", 0),
        warLosses = obj.optInt("warLosses", 0),
        warStreak = obj.optInt("warStreak", 0),
      )
  }
}

fun snapCustomFivePercentScale(pct: Int): Int =
  (((pct.coerceIn(0, 100)) + 2) / 5 * 5).coerceIn(0, 100)

fun formatSurvivalDurationSec(sec: Float): String {
  if (sec <= 0.01f) return "0.0s"
  return if (sec < 60f) {
    String.format(Locale.US, "%.1fs", sec)
  } else {
    val mins = (sec / 60f).toInt()
    val rem = sec - mins * 60f
    String.format(Locale.US, "%dm %04.1fs", mins, rem)
  }
}

data class CompletedShipLifeRecord(
  val timestampMs: Long = System.currentTimeMillis(),
  val shipId: Int = 1,
  val shipName: String = "Pulsar",
  val isLocalPilot: Boolean = true,
  val isHuman: Boolean = true,
  val callsign: String = "PILOT",
  val modeId: String = "SECTOR_CONVERGENCE",
  val isCustomGame: Boolean = false,
  val damageTakenScalePct: Int = 100,
  val weaponFluxCostScalePct: Int = 100,
  val aliveDurationSec: Float = 0f,
  val endReason: String = "ELIMINATED",
  val killsInLife: Int = 0,
  val damageDealtInLife: Float = 0f,
  val damageTakenInLife: Float = 0f,
  val buildVersion: Int = 199,
  val primaryArchetype: String = "",
  val secondaryType: String = "",
  val riftFrameBuildCode: String = "",
  val shotsFired: Int = 0,
  val shotsHit: Int = 0,
  val accuracyPct: Int = 0,
  val pvpKillsInLife: Int = 0,
  val botKillsInLife: Int = 0,
  val secondaryUses: Int = 0,
  val specialUses: Int = 0,
  val repelUses: Int = 0,
  val bankShotHits: Int = 0,
  val buffsCollectedInLife: Int = 0,
  val heldBuffsAtDeath: Int = 0,
  val avgDuelSec: Float = 0f,
  val fluxStarvedSec: Float = 0f,
  val regenIdleSec: Float = 0f,
  val regenAttackSec: Float = 0f,
  val regenDamagedSec: Float = 0f,
  val regenEmpSec: Float = 0f,
  val killerShipId: Int = 0,
  val killerShipName: String = "",
  val killerWeaponLabel: String = "",
  val humanCountInMatch: Int = 1,
  val botCountInMatch: Int = 0,
  val resonanceBracket: Int = 0,
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("ts", timestampMs)
      put("shipId", shipId.coerceIn(1, 10))
      put("shipName", shipName)
      put("isLocalPilot", isLocalPilot)
      put("isHuman", isHuman)
      put("callsign", callsign)
      put("modeId", modeId)
      put("isCustomGame", isCustomGame)
      put("damageTakenScalePct", snapCustomFivePercentScale(damageTakenScalePct))
      put("weaponFluxCostScalePct", snapCustomFivePercentScale(weaponFluxCostScalePct))
      put("aliveDurationSec", aliveDurationSec.toDouble())
      put("endReason", endReason)
      put("killsInLife", killsInLife)
      put("damageDealtInLife", damageDealtInLife.toDouble())
      put("damageTakenInLife", damageTakenInLife.toDouble())
      put("buildVersion", buildVersion)
      put("primaryArchetype", primaryArchetype.take(32))
      put("secondaryType", secondaryType.take(32))
      put("riftFrameBuildCode", riftFrameBuildCode.take(40))
      put("shotsFired", shotsFired.coerceAtLeast(0))
      put("shotsHit", shotsHit.coerceAtLeast(0))
      put("accuracyPct", accuracyPct.coerceIn(0, 100))
      put("pvpKillsInLife", pvpKillsInLife.coerceAtLeast(0))
      put("botKillsInLife", botKillsInLife.coerceAtLeast(0))
      put("secondaryUses", secondaryUses.coerceAtLeast(0))
      put("specialUses", specialUses.coerceAtLeast(0))
      put("repelUses", repelUses.coerceAtLeast(0))
      put("bankShotHits", bankShotHits.coerceAtLeast(0))
      put("buffsCollectedInLife", buffsCollectedInLife.coerceAtLeast(0))
      put("heldBuffsAtDeath", heldBuffsAtDeath.coerceAtLeast(0))
      put("avgDuelSec", avgDuelSec.coerceAtLeast(0f).toDouble())
      put("fluxStarvedSec", fluxStarvedSec.coerceAtLeast(0f).toDouble())
      put("regenIdleSec", regenIdleSec.coerceAtLeast(0f).toDouble())
      put("regenAttackSec", regenAttackSec.coerceAtLeast(0f).toDouble())
      put("regenDamagedSec", regenDamagedSec.coerceAtLeast(0f).toDouble())
      put("regenEmpSec", regenEmpSec.coerceAtLeast(0f).toDouble())
      put("killerShipId", killerShipId.coerceIn(0, 10))
      put("killerShipName", killerShipName.take(28))
      put("killerWeaponLabel", killerWeaponLabel.take(48))
      put("humanCountInMatch", humanCountInMatch.coerceAtLeast(0))
      put("botCountInMatch", botCountInMatch.coerceAtLeast(0))
      put("resonanceBracket", resonanceBracket.coerceAtLeast(0))
    }

  companion object {
    fun fromJson(obj: JSONObject): CompletedShipLifeRecord {
      val shotsF = obj.optInt("shotsFired", 0).coerceAtLeast(0)
      val shotsH = obj.optInt("shotsHit", 0).coerceIn(0, shotsF.coerceAtLeast(0))
      val derivedAcc =
        if (obj.has("accuracyPct")) obj.optInt("accuracyPct", 0).coerceIn(0, 100)
        else if (shotsF > 0) ((shotsH.toFloat() / shotsF.toFloat()) * 100f).toInt().coerceIn(0, 100) else 0
      return CompletedShipLifeRecord(
        timestampMs = obj.optLong("ts", System.currentTimeMillis()),
        shipId = obj.optInt("shipId", 1).coerceIn(1, 10),
        shipName = stripShipNumberPrefix(obj.optString("shipName", "Pulsar")).ifEmpty { "Pulsar" },
        isLocalPilot = obj.optBoolean("isLocalPilot", true),
        isHuman = obj.optBoolean("isHuman", true),
        callsign = obj.optString("callsign", "PILOT"),
        modeId = obj.optString("modeId", "SECTOR_CONVERGENCE"),
        isCustomGame = obj.optBoolean("isCustomGame", false),
        damageTakenScalePct = snapCustomFivePercentScale(obj.optInt("damageTakenScalePct", 100)),
        weaponFluxCostScalePct = snapCustomFivePercentScale(obj.optInt("weaponFluxCostScalePct", 100)),
        aliveDurationSec = obj.optDouble("aliveDurationSec", 0.0).toFloat().coerceAtLeast(0f),
        endReason = obj.optString("endReason", "ELIMINATED"),
        killsInLife = obj.optInt("killsInLife", 0).coerceAtLeast(0),
        damageDealtInLife = obj.optDouble("damageDealtInLife", 0.0).toFloat().coerceAtLeast(0f),
        damageTakenInLife = obj.optDouble("damageTakenInLife", 0.0).toFloat().coerceAtLeast(0f),
        buildVersion = obj.optInt("buildVersion", 199),
        primaryArchetype = obj.optString("primaryArchetype", "").take(32),
        secondaryType = obj.optString("secondaryType", "").take(32),
        riftFrameBuildCode = obj.optString("riftFrameBuildCode", "").take(40),
        shotsFired = shotsF,
        shotsHit = shotsH,
        accuracyPct = derivedAcc,
        pvpKillsInLife = obj.optInt("pvpKillsInLife", 0).coerceAtLeast(0),
        botKillsInLife = obj.optInt("botKillsInLife", 0).coerceAtLeast(0),
        secondaryUses = obj.optInt("secondaryUses", 0).coerceAtLeast(0),
        specialUses = obj.optInt("specialUses", 0).coerceAtLeast(0),
        repelUses = obj.optInt("repelUses", 0).coerceAtLeast(0),
        bankShotHits = obj.optInt("bankShotHits", 0).coerceAtLeast(0),
        buffsCollectedInLife = obj.optInt("buffsCollectedInLife", 0).coerceAtLeast(0),
        heldBuffsAtDeath = obj.optInt("heldBuffsAtDeath", 0).coerceAtLeast(0),
        avgDuelSec = obj.optDouble("avgDuelSec", 0.0).toFloat().coerceAtLeast(0f),
        fluxStarvedSec = obj.optDouble("fluxStarvedSec", 0.0).toFloat().coerceAtLeast(0f),
        regenIdleSec = obj.optDouble("regenIdleSec", 0.0).toFloat().coerceAtLeast(0f),
        regenAttackSec = obj.optDouble("regenAttackSec", 0.0).toFloat().coerceAtLeast(0f),
        regenDamagedSec = obj.optDouble("regenDamagedSec", 0.0).toFloat().coerceAtLeast(0f),
        regenEmpSec = obj.optDouble("regenEmpSec", 0.0).toFloat().coerceAtLeast(0f),
        killerShipId = obj.optInt("killerShipId", 0).coerceIn(0, 10),
        killerShipName = stripShipNumberPrefix(obj.optString("killerShipName", "")).take(28),
        killerWeaponLabel = obj.optString("killerWeaponLabel", "").take(48),
        humanCountInMatch = obj.optInt("humanCountInMatch", 1).coerceAtLeast(0),
        botCountInMatch = obj.optInt("botCountInMatch", 0).coerceAtLeast(0),
        resonanceBracket = obj.optInt("resonanceBracket", 0).coerceAtLeast(0),
      )
    }
  }
}

data class ShipSurvivalTelemetryEntry(
  val shipId: Int,
  val shipName: String,
  val completedLives: Int = 0,
  val totalAliveSec: Float = 0f,
  val avgSurvivalSec: Float = 0f,
  val lastSurvivalSec: Float = 0f,
  val maxSurvivalSec: Float = 0f,
  val minSurvivalSec: Float = 0f,
  val botCompletedLives: Int = 0,
  val botTotalAliveSec: Float = 0f,
  val botAvgSurvivalSec: Float = 0f,
  val botLastSurvivalSec: Float = 0f,
  val botMaxSurvivalSec: Float = 0f,
)

data class PilotSurvivalTelemetrySummary(
  val pilotCompletedLives: Int = 0,
  val pilotTotalAliveSec: Float = 0f,
  val pilotAvgSurvivalSec: Float = 0f,
  val pilotLastSurvivalSec: Float = 0f,
  val pilotMaxSurvivalSec: Float = 0f,
  val botCompletedLives: Int = 0,
  val botTotalAliveSec: Float = 0f,
  val botAvgSurvivalSec: Float = 0f,
  val botMaxSurvivalSec: Float = 0f,
  val perShip: List<ShipSurvivalTelemetryEntry> = emptyList(),
  val recentLives: List<CompletedShipLifeRecord> = emptyList(),
)

data class HubTapTelemetryRecord(
  val timestampMs: Long = System.currentTimeMillis(),
  val tapXNorm: Float = 0.5f,
  val tapYNorm: Float = 0.5f,
  val activeHubView: String = "HUB_MAIN",
  val targetControlTag: String = "BACKGROUND",
  val stateChanged: Boolean = true,
  val isDeadTap: Boolean = false,
  val rageRepeatCount: Int = 1,
  val tapSequenceString: String = "",
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("ts", timestampMs)
      put("x", ((tapXNorm.coerceIn(0f, 1f) * 1000f).toInt() / 1000.0))
      put("y", ((tapYNorm.coerceIn(0f, 1f) * 1000f).toInt() / 1000.0))
      put("view", activeHubView.take(32))
      put("tag", targetControlTag.take(40))
      put("stateChanged", stateChanged)
      put("isDeadTap", isDeadTap)
      put("rageRepeatCount", rageRepeatCount.coerceIn(1, 99))
      put("tapSeq", tapSequenceString.take(220))
    }

  companion object {
    fun fromJson(obj: JSONObject): HubTapTelemetryRecord {
      val changed = obj.optBoolean("stateChanged", true)
      val dead = if (obj.has("isDeadTap")) obj.optBoolean("isDeadTap", !changed) else !changed
      return HubTapTelemetryRecord(
        timestampMs = obj.optLong("ts", System.currentTimeMillis()),
        tapXNorm = obj.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f),
        tapYNorm = obj.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f),
        activeHubView = obj.optString("view", "HUB_MAIN").take(32).ifEmpty { "HUB_MAIN" },
        targetControlTag = obj.optString("tag", "BACKGROUND").take(40).ifEmpty { "BACKGROUND" },
        stateChanged = changed,
        isDeadTap = dead,
        rageRepeatCount = obj.optInt("rageRepeatCount", 1).coerceIn(1, 99),
        tapSequenceString = obj.optString("tapSeq", "").take(220),
      )
    }
  }
}

enum class RsiTelemetryMode {
  AUTO,
  FORCE_ON,
  OFF,
}

data class RsiControlAndPerfSnapshot(
  val combatMissTaps: Int = 0,
  val secondaryDragAims: Int = 0,
  val secondaryQuickTaps: Int = 0,
  val secondaryCancels: Int = 0,
  val avgFps: Float = 0f,
  val minFps: Int = 0,
  val lowFpsPct: Float = 0f,
  val netSnapBacks: Int = 0,
  val netHostMigrations: Int = 0,
  val netStallEvents: Int = 0,
  val welcomeChoice: String = "",
  val maxHubGuideStep: Int = 0,
  val maxPracticeStep: Int = 0,
  val abandonedFlowsCsv: String = "",
  val hudOverridesSummary: String = "",
  val deviceModel: String = "",
  val androidSdk: Int = 0,
  val screenBucket: String = "phone",
  val lastNonFatalErrorTag: String = "",
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("combatMissTaps", combatMissTaps.coerceAtLeast(0))
      put("secondaryDragAims", secondaryDragAims.coerceAtLeast(0))
      put("secondaryQuickTaps", secondaryQuickTaps.coerceAtLeast(0))
      put("secondaryCancels", secondaryCancels.coerceAtLeast(0))
      put("avgFps", avgFps.coerceAtLeast(0f).toDouble())
      put("minFps", minFps.coerceAtLeast(0))
      put("lowFpsPct", lowFpsPct.coerceIn(0f, 100f).toDouble())
      put("netSnapBacks", netSnapBacks.coerceAtLeast(0))
      put("netHostMigrations", netHostMigrations.coerceAtLeast(0))
      put("netStallEvents", netStallEvents.coerceAtLeast(0))
      put("welcomeChoice", welcomeChoice.take(32))
      put("maxHubGuideStep", maxHubGuideStep.coerceAtLeast(0))
      put("maxPracticeStep", maxPracticeStep.coerceAtLeast(0))
      put("abandonedFlowsCsv", abandonedFlowsCsv.take(120))
      put("hudOverridesSummary", hudOverridesSummary.take(160))
      put("deviceModel", deviceModel.take(28))
      put("androidSdk", androidSdk.coerceAtLeast(0))
      put("screenBucket", screenBucket.take(16).ifEmpty { "phone" })
      put("lastNonFatalErrorTag", lastNonFatalErrorTag.take(64))
    }

  companion object {
    fun fromJson(obj: JSONObject?): RsiControlAndPerfSnapshot {
      if (obj == null) return RsiControlAndPerfSnapshot()
      return RsiControlAndPerfSnapshot(
        combatMissTaps = obj.optInt("combatMissTaps", 0).coerceAtLeast(0),
        secondaryDragAims = obj.optInt("secondaryDragAims", 0).coerceAtLeast(0),
        secondaryQuickTaps = obj.optInt("secondaryQuickTaps", 0).coerceAtLeast(0),
        secondaryCancels = obj.optInt("secondaryCancels", 0).coerceAtLeast(0),
        avgFps = obj.optDouble("avgFps", 0.0).toFloat().coerceAtLeast(0f),
        minFps = obj.optInt("minFps", 0).coerceAtLeast(0),
        lowFpsPct = obj.optDouble("lowFpsPct", 0.0).toFloat().coerceIn(0f, 100f),
        netSnapBacks = obj.optInt("netSnapBacks", 0).coerceAtLeast(0),
        netHostMigrations = obj.optInt("netHostMigrations", 0).coerceAtLeast(0),
        netStallEvents = obj.optInt("netStallEvents", 0).coerceAtLeast(0),
        welcomeChoice = obj.optString("welcomeChoice", "").take(32),
        maxHubGuideStep = obj.optInt("maxHubGuideStep", 0).coerceAtLeast(0),
        maxPracticeStep = obj.optInt("maxPracticeStep", 0).coerceAtLeast(0),
        abandonedFlowsCsv = obj.optString("abandonedFlowsCsv", "").take(120),
        hudOverridesSummary = obj.optString("hudOverridesSummary", "").take(160),
        deviceModel = obj.optString("deviceModel", "").take(28),
        androidSdk = obj.optInt("androidSdk", 0).coerceAtLeast(0),
        screenBucket = obj.optString("screenBucket", "phone").take(16).ifEmpty { "phone" },
        lastNonFatalErrorTag = obj.optString("lastNonFatalErrorTag", "").take(64),
      )
    }
  }
}

data class RsiTelemetryGateStatus(
  val mode: RsiTelemetryMode,
  val isUploadAllowed: Boolean,
  val pausedReason: String,
  val pausedUntilMs: Long,
  val hasPendingSession: Boolean,
  val lastUploadOkMs: Long,
  val lastUploadError: String,
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("mode", mode.name)
      put("isUploadAllowed", isUploadAllowed)
      put("pausedReason", pausedReason.take(64))
      put("pausedUntilMs", pausedUntilMs.coerceAtLeast(0L))
      put("hasPendingSession", hasPendingSession)
      put("lastUploadOkMs", lastUploadOkMs.coerceAtLeast(0L))
      put("lastUploadError", lastUploadError.take(96))
    }

  companion object {
    fun fromJson(obj: JSONObject?): RsiTelemetryGateStatus {
      if (obj == null) {
        return RsiTelemetryGateStatus(
          mode = RsiTelemetryMode.AUTO,
          isUploadAllowed = true,
          pausedReason = "",
          pausedUntilMs = 0L,
          hasPendingSession = false,
          lastUploadOkMs = 0L,
          lastUploadError = "",
        )
      }
      val parsedMode =
        runCatching { RsiTelemetryMode.valueOf(obj.optString("mode", "AUTO")) }
          .getOrDefault(RsiTelemetryMode.AUTO)
      return RsiTelemetryGateStatus(
        mode = parsedMode,
        isUploadAllowed = obj.optBoolean("isUploadAllowed", true),
        pausedReason = obj.optString("pausedReason", "").take(64),
        pausedUntilMs = obj.optLong("pausedUntilMs", 0L).coerceAtLeast(0L),
        hasPendingSession = obj.optBoolean("hasPendingSession", false),
        lastUploadOkMs = obj.optLong("lastUploadOkMs", 0L).coerceAtLeast(0L),
        lastUploadError = obj.optString("lastUploadError", "").take(96),
      )
    }
  }
}

data class PilotCareerStatsSummary(
  val pilotLevel: Int = 1,
  val totalXp: Long = 0L,
  val xpIntoLevel: Long = 0L,
  val xpSpanForLevel: Long = 250L,
  val levelProgressFraction: Float = 0f,
  val combatXp: Long = 0L,
  val survivalXp: Long = 0L,
  val objectiveXp: Long = 0L,
  val supportCratesXp: Long = 0L,
  val dailyDirectivesXp: Long = 0L,
  val matchesPlayed: Long = 0L,
  val wins: Long = 0L,
  val losses: Long = 0L,
  val winPercent: Int = 0,
  val eliminations: Long = 0L,
  val deaths: Long = 0L,
  val assists: Long = 0L,
  val shotsFired: Long = 0L,
  val shotsHit: Long = 0L,
  val accuracyPercent: Int = 0,
  val cratePickups: Long = 0L,
  val riftCaptures: Long = 0L,
)



```

### FILE: app/src/main/java/com/example/data/RiftRepository.kt
```
package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.SystemClock
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object NetworkConnectivityMonitor {
  fun isCurrentlyOnline(context: Context): Boolean {
    return try {
      val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
      val activeNet = cm.activeNetwork ?: return false
      val caps = cm.getNetworkCapabilities(activeNet) ?: return false
      caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) {
      false
    }
  }

  fun observeOnlineState(context: Context): Flow<Boolean> =
    callbackFlow {
        val appContext = context.applicationContext
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
          trySend(false)
          awaitClose {}
          return@callbackFlow
        }
        trySend(isCurrentlyOnline(appContext))
        val callback =
          object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
              trySend(isCurrentlyOnline(appContext))
            }

            override fun onLost(network: Network) {
              trySend(isCurrentlyOnline(appContext))
            }

            override fun onCapabilitiesChanged(
              network: Network,
              networkCapabilities: NetworkCapabilities,
            ) {
              val hasNet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
              trySend(hasNet || isCurrentlyOnline(appContext))
            }
          }
        val registered =
          try {
            val req =
              NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(req, callback)
            true
          } catch (_: Exception) {
            false
          }
        awaitClose {
          if (registered) {
            runCatching { cm.unregisterNetworkCallback(callback) }
          }
        }
      }
      .distinctUntilChanged()
}

typealias LiveCalibrationBroadcast = RiftRepository.LiveCalibrationBroadcast

class RiftRepository(private val dbProvider: () -> FirebaseFirestore) {
  private val remoteSeenElapsedMsByUid = ConcurrentHashMap<String, Long>()
  private val remoteLastServerMsByUid = ConcurrentHashMap<String, Long>()
  private val knownExistingPilotDocUids = ConcurrentHashMap.newKeySet<String>()
  private val knownExistingDossierUids = ConcurrentHashMap.newKeySet<String>()
  private val lastSavedDossierByUid = ConcurrentHashMap<String, PilotDossier>()
  private val knownExistingLeaderboardUids = ConcurrentHashMap.newKeySet<String>()
  private val lastSavedLeaderboardByUid = ConcurrentHashMap<String, LeaderboardEntry>()
  private val pilotSnapshotSeqGen = AtomicLong(1L)
  private val _cloudSyncHealth = MutableStateFlow(CloudSyncHealth())
  val cloudSyncHealth: StateFlow<CloudSyncHealth> = _cloudSyncHealth.asStateFlow()

  data class LiveCalibrationBroadcast(
    val customGameId: String = "",
    val authorCallsign: String = "",
    val payloadJson: String = "",
    val updatedAtMs: Long = 0L,
  )

  constructor(db: FirebaseFirestore) : this({ db })

  constructor(context: Context) : this({
    val appContext = context.applicationContext
    val db =
      FirebaseFirestore.getInstance(
        appContext.getString(R.string.firestore_database_id)
      )
    try {
      db.firestoreSettings =
        FirebaseFirestoreSettings.Builder()
          .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
          .build()
    } catch (_: Exception) {
      // Settings already applied on this instance
    }
    db
  })

  private val db: FirebaseFirestore by lazy { dbProvider() }

  private val firestore: FirebaseFirestore?
    get() = runCatching { db }.getOrNull()

  private val auth = Firebase.auth

  private fun markHeartbeatSuccess() {
    val now = System.currentTimeMillis()
    val prev = _cloudSyncHealth.value
    _cloudSyncHealth.value =
      prev.copy(
        isConnected = true,
        lastHeartbeatOkMs = now,
        statusLabel = "LIVE SYNC OK",
        lastError = null,
      )
  }

  private fun markSnapshotSuccess() {
    val now = System.currentTimeMillis()
    val prev = _cloudSyncHealth.value
    _cloudSyncHealth.value =
      prev.copy(
        isConnected = true,
        lastSnapshotOkMs = now,
        statusLabel = "LIVE SYNC OK",
        lastError = null,
      )
  }

  private fun markSyncError(error: Throwable) {
    val prev = _cloudSyncHealth.value
    val msg = (error.message ?: error.javaClass.simpleName).take(72)
    _cloudSyncHealth.value =
      prev.copy(
        isConnected = false,
        statusLabel = "SYNC RETRYING",
        lastError = msg,
      )
  }

  private fun requireUserId(): String {
    val uid = auth.currentUser?.uid?.trim()
    if (uid.isNullOrEmpty() || uid.startsWith("dev_")) {
      throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }
    return uid
  }

  private fun isAuthenticatedNonGuest(): Boolean {
    val uid = auth.currentUser?.uid?.trim()
    return !uid.isNullOrEmpty() && !uid.startsWith("dev_")
  }

  private fun sanitizeCallsign(raw: String): String {
    val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\- ]"), "")
    return when {
      cleaned.length < 2 -> "PILOT_01"
      cleaned.length > 24 -> cleaned.take(24)
      else -> cleaned
    }
  }

  private fun sanitizeSyndicateTag(raw: String): String {
    val cleanedFull =
      raw
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
    if (cleanedFull.isEmpty() || cleanedFull in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
      return ""
    }
    val trimmed = cleanedFull.take(3)
    return if (trimmed in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) "" else trimmed
  }

  private fun isReservedOrGhostSyndicateName(rawName: String): Boolean {
    val clean = rawName.trim()
    if (clean.isEmpty()) return true
    return clean.equals("Rift Drifters", ignoreCase = true) ||
      clean.equals("Guest Tracking Framework", ignoreCase = true) ||
      clean.equals("GUE Syndicate", ignoreCase = true) ||
      clean.equals("GUES Syndicate", ignoreCase = true) ||
      clean.equals("NOV Syndicate", ignoreCase = true) ||
      clean.equals("NOVA VANGUARD", ignoreCase = true) ||
      clean.contains("Guest", ignoreCase = true) ||
      clean.contains("Kestrel", ignoreCase = true) ||
      clean.contains("Aurelia", ignoreCase = true) ||
      clean.contains("Vortex", ignoreCase = true) ||
      clean.contains("Rustweld", ignoreCase = true)
  }

  private fun sanitizeArmadaTag(raw: String): String {
    return raw.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
  }

  private fun sanitizeFoundry(raw: String): String {
    val clean = raw.trim()
    return if (clean.isEmpty()) "Independent" else clean.take(32)
  }

  fun sanitizeSectorMode(raw: String): String {
    val trimmed = raw.trim()
    val withoutLegacyOne =
      when (trimmed.uppercase(Locale.US)) {
        "SECTOR_CONVERGENCE_1" -> "SECTOR_CONVERGENCE"
        "FLUX_CORE_1" -> "FLUX_CORE"
        "RIFT_SKIRMISH_1" -> "RIFT_SKIRMISH"
        "STASIS_BREACH_1" -> "STASIS_BREACH"
        "RIFT_CONTROL_1" -> "RIFT_CONTROL"
        "SYNDICATE_WARS_1" -> "SYNDICATE_WARS"
        "RIFT_LOBBY" -> "NEXUS_LOBBY"
        else -> trimmed
      }
    val allowed =
      setOf(
        "FFA",
        "SECTOR_CONVERGENCE",
        "SECTOR_CONVERGENCE_2",
        "RIFT_SKIRMISH",
        "RIFT_CONTROL",
        "FLUX_CORE",
        "STASIS_BREACH",
        "SYNDICATE_WARS",
        "NEXUS_LOBBY",
        "RIFT_LOBBY",
        "warzone_10v10",
        "ranked_3v3",
        "ranked_5v5",
      )
    return when {
      withoutLegacyOne in allowed -> withoutLegacyOne
      withoutLegacyOne.uppercase(Locale.US) in allowed -> withoutLegacyOne.uppercase(Locale.US)
      withoutLegacyOne.startsWith("CUSTOM_") &&
        withoutLegacyOne.length <= 30 &&
        withoutLegacyOne.matches(Regex("^CUSTOM_[A-Za-z0-9_\\-]{1,23}$")) -> withoutLegacyOne
      else -> "SECTOR_CONVERGENCE"
    }
  }

  private fun sanitizeMode(raw: String): String = sanitizeSectorMode(raw)

  suspend fun getPilotDossier(userId: String = requireUserId()): Result<PilotDossier?> = runCatching {
    val callerUid = requireUserId()
    val resolvedUid = userId.trim().ifEmpty { callerUid }
    if (resolvedUid.startsWith("dev_")) {
      return@runCatching null
    }
    val path = "users/$resolvedUid"
    try {
      val snapshot = db.collection("users").document(resolvedUid).get().await()
      markSnapshotSuccess()
      if (snapshot.exists()) {
        val parsed =
          snapshot.toObject(PilotDossier::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        if (snapshot.getTimestamp("createdAt") != null) {
          knownExistingDossierUids.add(resolvedUid)
          if (parsed != null) {
            lastSavedDossierByUid[resolvedUid] = parsed
          }
        }
        parsed
      } else {
        null
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.GET, path)
      }
      throw e
    }
  }

  fun observePilotDossier(userId: String): Flow<PilotDossier?> {
    val path = "users/$userId"
    return db.collection("users")
      .document(userId)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        if (snapshot.exists()) {
          val parsed =
            snapshot.toObject(PilotDossier::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          if (snapshot.getTimestamp("createdAt") != null) {
            knownExistingDossierUids.add(userId)
            if (parsed != null) {
              lastSavedDossierByUid[userId] = parsed
            }
          }
          parsed
        } else {
          null
        }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest() && auth.currentUser?.uid == userId) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.GET, path)
        }
        throw error
      }
  }

  private fun isSameDossierContent(a: PilotDossier, b: PilotDossier): Boolean =
    a.callsign == b.callsign &&
      a.syndicateTag == b.syndicateTag &&
      a.syndicateName == b.syndicateName &&
      a.preferredShipId == b.preferredShipId &&
      a.preferredFoundry == b.preferredFoundry &&
      a.preferredMode == b.preferredMode &&
      a.pvpKills == b.pvpKills &&
      a.pvpDeaths == b.pvpDeaths &&
      a.pvpBountyPeak == b.pvpBountyPeak &&
      a.allTimeKills == b.allTimeKills &&
      a.allTimeDeaths == b.allTimeDeaths &&
      a.allTimeBountyPeak == b.allTimeBountyPeak &&
      a.convergencesWon == b.convergencesWon

  private fun isSameLeaderboardContent(a: LeaderboardEntry, b: LeaderboardEntry): Boolean =
    a.callsign == b.callsign &&
      a.shipId == b.shipId &&
      a.syndicateTag == b.syndicateTag &&
      a.armadaTag == b.armadaTag &&
      a.armadaTierSize == b.armadaTierSize &&
      a.foundry == b.foundry &&
      a.pvpKills == b.pvpKills &&
      a.pvpDeaths == b.pvpDeaths &&
      a.pvpBounty == b.pvpBounty &&
      a.allTimeKills == b.allTimeKills &&
      a.allTimeDeaths == b.allTimeDeaths &&
      a.allTimeBounty == b.allTimeBounty &&
      a.convergencesWon == b.convergencesWon

  suspend fun savePilotDossier(dossier: PilotDossier): Result<Unit> = runCatching {
    val uid = requireUserId()
    val docRef = db.collection("users").document(uid)
    val safeCallsign = sanitizeCallsign(dossier.callsign)
    val safeSynTag = sanitizeSyndicateTag(dossier.syndicateTag)
    val safeSynName =
      dossier.syndicateName
        .trim()
        .take(48)
        .let { if (safeSynTag.isEmpty() || isReservedOrGhostSyndicateName(it)) "Unaffiliated" else it }
    val safeShipId = dossier.preferredShipId.coerceIn(1L, 10L)
    val safeFoundry = sanitizeFoundry(dossier.preferredFoundry)
    val safeMode = sanitizeMode(dossier.preferredMode)
    val explicitUnaffiliated =
      safeSynTag.isEmpty() && dossier.syndicateName.trim().equals("Unaffiliated", ignoreCase = true)

    fun buildMergedDossier(existingObj: PilotDossier?): PilotDossier {
      val mergedCallsign =
        if (safeCallsign == "COMMANDER" || safeCallsign == "PILOT_01") {
          existingObj?.callsign?.takeIf { it.isNotBlank() && it != "COMMANDER" } ?: safeCallsign
        } else {
          safeCallsign
        }
      val existingCleanTag = existingObj?.syndicateTag?.let { sanitizeSyndicateTag(it) }.orEmpty()
      val mergedSynTag =
        when {
          safeSynTag.isNotEmpty() -> safeSynTag
          explicitUnaffiliated -> ""
          else -> existingCleanTag
        }
      val existingCleanName =
        existingObj
          ?.syndicateName
          ?.take(48)
          ?.takeIf { !isReservedOrGhostSyndicateName(it) }
          .orEmpty()
      val mergedSynName =
        when {
          mergedSynTag.isEmpty() -> "Unaffiliated"
          safeSynTag.isNotEmpty() && !isReservedOrGhostSyndicateName(safeSynName) -> safeSynName
          existingCleanName.isNotEmpty() -> existingCleanName
          else -> "$mergedSynTag Syndicate"
        }
      return PilotDossier(
        userId = uid,
        callsign = mergedCallsign,
        syndicateTag = mergedSynTag,
        syndicateName = mergedSynName,
        preferredShipId = safeShipId,
        preferredFoundry = safeFoundry,
        preferredMode = safeMode,
        pvpKills = kotlin.math.max(existingObj?.pvpKills ?: 0L, dossier.pvpKills.coerceAtLeast(0L)),
        pvpDeaths = kotlin.math.max(existingObj?.pvpDeaths ?: 0L, dossier.pvpDeaths.coerceAtLeast(0L)),
        pvpBountyPeak = kotlin.math.max(existingObj?.pvpBountyPeak ?: 100L, dossier.pvpBountyPeak.coerceAtLeast(0L)),
        allTimeKills = kotlin.math.max(existingObj?.allTimeKills ?: 0L, dossier.allTimeKills.coerceAtLeast(0L)),
        allTimeDeaths = kotlin.math.max(existingObj?.allTimeDeaths ?: 0L, dossier.allTimeDeaths.coerceAtLeast(0L)),
        allTimeBountyPeak = kotlin.math.max(existingObj?.allTimeBountyPeak ?: 100L, dossier.allTimeBountyPeak.coerceAtLeast(0L)),
        convergencesWon = kotlin.math.max(existingObj?.convergencesWon ?: 0L, dossier.convergencesWon.coerceAtLeast(0L)),
      )
    }

    fun buildUpdatePayload(merged: PilotDossier): Map<String, Any> =
      mapOf(
        "callsign" to merged.callsign,
        "syndicateTag" to merged.syndicateTag,
        "syndicateName" to merged.syndicateName,
        "preferredShipId" to merged.preferredShipId,
        "preferredFoundry" to merged.preferredFoundry,
        "preferredMode" to merged.preferredMode,
        "pvpKills" to merged.pvpKills,
        "pvpDeaths" to merged.pvpDeaths,
        "pvpBountyPeak" to merged.pvpBountyPeak,
        "allTimeKills" to merged.allTimeKills,
        "allTimeDeaths" to merged.allTimeDeaths,
        "allTimeBountyPeak" to merged.allTimeBountyPeak,
        "convergencesWon" to merged.convergencesWon,
        "updatedAt" to FieldValue.serverTimestamp(),
      )

    suspend fun saveWithFullReadAndRepair() {
      val existingSnap = docRef.get().await()
      if (!existingSnap.exists() || existingSnap.getTimestamp("createdAt") == null) {
        val createdSnapshot =
          PilotDossier(
            userId = uid,
            callsign = safeCallsign,
            syndicateTag = safeSynTag,
            syndicateName = safeSynName,
            preferredShipId = safeShipId,
            preferredFoundry = safeFoundry,
            preferredMode = safeMode,
            pvpKills = dossier.pvpKills.coerceAtLeast(0L),
            pvpDeaths = dossier.pvpDeaths.coerceAtLeast(0L),
            pvpBountyPeak = dossier.pvpBountyPeak.coerceAtLeast(0L),
            allTimeKills = dossier.allTimeKills.coerceAtLeast(0L),
            allTimeDeaths = dossier.allTimeDeaths.coerceAtLeast(0L),
            allTimeBountyPeak = dossier.allTimeBountyPeak.coerceAtLeast(0L),
            convergencesWon = dossier.convergencesWon.coerceAtLeast(0L),
          )
        val createPayload =
          mapOf(
            "userId" to uid,
            "callsign" to createdSnapshot.callsign,
            "syndicateTag" to createdSnapshot.syndicateTag,
            "syndicateName" to createdSnapshot.syndicateName,
            "preferredShipId" to createdSnapshot.preferredShipId,
            "preferredFoundry" to createdSnapshot.preferredFoundry,
            "preferredMode" to createdSnapshot.preferredMode,
            "pvpKills" to createdSnapshot.pvpKills,
            "pvpDeaths" to createdSnapshot.pvpDeaths,
            "pvpBountyPeak" to createdSnapshot.pvpBountyPeak,
            "allTimeKills" to createdSnapshot.allTimeKills,
            "allTimeDeaths" to createdSnapshot.allTimeDeaths,
            "allTimeBountyPeak" to createdSnapshot.allTimeBountyPeak,
            "convergencesWon" to createdSnapshot.convergencesWon,
            "createdAt" to (existingSnap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(createPayload).await()
        knownExistingDossierUids.add(uid)
        lastSavedDossierByUid[uid] = createdSnapshot
      } else {
        val existingObj =
          existingSnap.toObject(PilotDossier::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val merged = buildMergedDossier(existingObj)
        docRef.update(buildUpdatePayload(merged)).await()
        knownExistingDossierUids.add(uid)
        lastSavedDossierByUid[uid] = merged
      }
    }

    try {
      if (uid in knownExistingDossierUids) {
        val cached = lastSavedDossierByUid[uid]
        val merged = buildMergedDossier(cached)
        if (cached != null && isSameDossierContent(cached, merged)) {
          markHeartbeatSuccess()
          return@runCatching
        }
        try {
          // Single-round-trip fast path with zero pre-write Firestore reads
          docRef.update(buildUpdatePayload(merged)).await()
          lastSavedDossierByUid[uid] = merged
        } catch (updateErr: Exception) {
          if (updateErr is CancellationException) throw updateErr
          if (updateErr is FirebaseFirestoreException && updateErr.code != FirebaseFirestoreException.Code.NOT_FOUND) {
            throw updateErr
          }
          knownExistingDossierUids.remove(uid)
          lastSavedDossierByUid.remove(uid)
          saveWithFullReadAndRepair()
        }
      } else {
        saveWithFullReadAndRepair()
      }
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  suspend fun saveLeaderboardEntry(entry: LeaderboardEntry): Result<Unit> = runCatching {
    val uid = requireUserId()
    val safeSyndicateTag = sanitizeSyndicateTag(entry.syndicateTag)
    if (safeSyndicateTag == "RFT" || safeSyndicateTag == "BOT" || entry.callsign.contains("[BOT]", ignoreCase = true)) {
      return@runCatching
    }
    val docRef = db.collection("leaderboard").document(uid)
    val safeCallsign = sanitizeCallsign(entry.callsign)
    val safeShipId = entry.shipId.coerceIn(1L, 10L)
    val safeFoundry = sanitizeFoundry(entry.foundry)
    val safeArmadaTag = sanitizeArmadaTag(entry.armadaTag).take(14).ifEmpty { "SOLO" }
    val safeArmadaTierSize = entry.armadaTierSize.coerceIn(1, 5)

    fun buildMergedLeaderboard(existingObj: LeaderboardEntry?): LeaderboardEntry {
      val mergedCallsign =
        if (safeCallsign == "COMMANDER" || safeCallsign == "PILOT_01") {
          existingObj?.callsign?.takeIf { it.isNotBlank() && it != "COMMANDER" } ?: safeCallsign
        } else {
          safeCallsign
        }
      return LeaderboardEntry(
        userId = uid,
        callsign = mergedCallsign,
        shipId = safeShipId,
        syndicateTag = safeSyndicateTag,
        armadaTag = safeArmadaTag,
        armadaTierSize = safeArmadaTierSize,
        foundry = safeFoundry,
        pvpKills = kotlin.math.max(existingObj?.pvpKills ?: 0L, entry.pvpKills.coerceAtLeast(0L)),
        pvpDeaths = kotlin.math.max(existingObj?.pvpDeaths ?: 0L, entry.pvpDeaths.coerceAtLeast(0L)),
        pvpBounty = kotlin.math.max(existingObj?.pvpBounty ?: 100L, entry.pvpBounty.coerceAtLeast(0L)),
        allTimeKills = kotlin.math.max(existingObj?.allTimeKills ?: 0L, entry.allTimeKills.coerceAtLeast(0L)),
        allTimeDeaths = kotlin.math.max(existingObj?.allTimeDeaths ?: 0L, entry.allTimeDeaths.coerceAtLeast(0L)),
        allTimeBounty = kotlin.math.max(existingObj?.allTimeBounty ?: 100L, entry.allTimeBounty.coerceAtLeast(0L)),
        convergencesWon = kotlin.math.max(existingObj?.convergencesWon ?: 0L, entry.convergencesWon.coerceAtLeast(0L)),
      )
    }

    fun buildUpdatePayload(merged: LeaderboardEntry): Map<String, Any> =
      mapOf(
        "callsign" to merged.callsign,
        "shipId" to merged.shipId,
        "syndicateTag" to merged.syndicateTag,
        "armadaTag" to merged.armadaTag,
        "armadaTierSize" to merged.armadaTierSize,
        "foundry" to merged.foundry,
        "pvpKills" to merged.pvpKills,
        "pvpDeaths" to merged.pvpDeaths,
        "pvpBounty" to merged.pvpBounty,
        "allTimeKills" to merged.allTimeKills,
        "allTimeDeaths" to merged.allTimeDeaths,
        "allTimeBounty" to merged.allTimeBounty,
        "convergencesWon" to merged.convergencesWon,
        "updatedAt" to FieldValue.serverTimestamp(),
      )

    suspend fun saveWithFullReadAndRepair() {
      val existingSnap = docRef.get().await()
      if (!existingSnap.exists() || existingSnap.getTimestamp("createdAt") == null) {
        val createdSnapshot =
          LeaderboardEntry(
            userId = uid,
            callsign = safeCallsign,
            shipId = safeShipId,
            syndicateTag = safeSyndicateTag,
            armadaTag = safeArmadaTag,
            armadaTierSize = safeArmadaTierSize,
            foundry = safeFoundry,
            pvpKills = entry.pvpKills.coerceAtLeast(0L),
            pvpDeaths = entry.pvpDeaths.coerceAtLeast(0L),
            pvpBounty = entry.pvpBounty.coerceAtLeast(0L),
            allTimeKills = entry.allTimeKills.coerceAtLeast(0L),
            allTimeDeaths = entry.allTimeDeaths.coerceAtLeast(0L),
            allTimeBounty = entry.allTimeBounty.coerceAtLeast(0L),
            convergencesWon = entry.convergencesWon.coerceAtLeast(0L),
          )
        val createPayload =
          mapOf(
            "userId" to uid,
            "visibility" to "public",
            "callsign" to createdSnapshot.callsign,
            "shipId" to createdSnapshot.shipId,
            "syndicateTag" to createdSnapshot.syndicateTag,
            "armadaTag" to createdSnapshot.armadaTag,
            "armadaTierSize" to createdSnapshot.armadaTierSize,
            "foundry" to createdSnapshot.foundry,
            "pvpKills" to createdSnapshot.pvpKills,
            "pvpDeaths" to createdSnapshot.pvpDeaths,
            "pvpBounty" to createdSnapshot.pvpBounty,
            "allTimeKills" to createdSnapshot.allTimeKills,
            "allTimeDeaths" to createdSnapshot.allTimeDeaths,
            "allTimeBounty" to createdSnapshot.allTimeBounty,
            "convergencesWon" to createdSnapshot.convergencesWon,
            "createdAt" to (existingSnap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(createPayload).await()
        knownExistingLeaderboardUids.add(uid)
        lastSavedLeaderboardByUid[uid] = createdSnapshot
      } else {
        val existingObj =
          existingSnap.toObject(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val merged = buildMergedLeaderboard(existingObj)
        docRef.update(buildUpdatePayload(merged)).await()
        knownExistingLeaderboardUids.add(uid)
        lastSavedLeaderboardByUid[uid] = merged
      }
    }

    try {
      if (uid in knownExistingLeaderboardUids) {
        val cached = lastSavedLeaderboardByUid[uid]
        val merged = buildMergedLeaderboard(cached)
        if (cached != null && isSameLeaderboardContent(cached, merged)) {
          markHeartbeatSuccess()
          return@runCatching
        }
        try {
          // Single-round-trip fast path with zero pre-write Firestore reads
          docRef.update(buildUpdatePayload(merged)).await()
          lastSavedLeaderboardByUid[uid] = merged
        } catch (updateErr: Exception) {
          if (updateErr is CancellationException) throw updateErr
          if (updateErr is FirebaseFirestoreException && updateErr.code != FirebaseFirestoreException.Code.NOT_FOUND) {
            throw updateErr
          }
          knownExistingLeaderboardUids.remove(uid)
          lastSavedLeaderboardByUid.remove(uid)
          saveWithFullReadAndRepair()
        }
      } else {
        saveWithFullReadAndRepair()
      }
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  fun observeLeaderboard(): Flow<List<LeaderboardEntry>> {
    val path = "leaderboard"
    return db.collection(path)
      .whereEqualTo("visibility", "public")
      .limit(150)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val callerUid = auth.currentUser?.uid?.trim()
        if (!callerUid.isNullOrEmpty()) {
          snapshot.documents.firstOrNull { it.id == callerUid && it.getTimestamp("createdAt") != null }?.let { ownDoc ->
            knownExistingLeaderboardUids.add(callerUid)
            ownDoc.toObject(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.let { ownEntry ->
              lastSavedLeaderboardByUid.putIfAbsent(callerUid, ownEntry)
            }
          }
        }
        snapshot
          .toObjects(
            LeaderboardEntry::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          .filter { entry ->
            val cleanUid = entry.userId.ifBlank { entry.id }.trim()
            val rawUpperTag = entry.syndicateTag.trim().uppercase(Locale.US)
            cleanUid.isNotEmpty() &&
              !cleanUid.startsWith("dev_") &&
              !cleanUid.startsWith("drifter_") &&
              rawUpperTag != "BOT" &&
              rawUpperTag != "RFT" &&
              !entry.callsign.contains("[BOT]", ignoreCase = true)
          }
          .map { entry ->
            entry.copy(syndicateTag = sanitizeSyndicateTag(entry.syndicateTag))
          }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun saveLivePilotState(state: LivePilotState): Result<Unit> = runCatching {
    val uid = requireUserId()
    val docRef = db.collection("sector_pilots").document(uid)
    val safeCallsign = sanitizeCallsign(state.callsign)
    val safeSyndicateTag = sanitizeSyndicateTag(state.syndicateTag)
    val safeArmadaName = sanitizeArmadaTag(state.armadaName).take(14)
    val safeSector = sanitizeMode(state.sectorId)
    val safeShip = state.shipId.coerceIn(1L, 10L)
    val safeFreq = state.freq.coerceIn(0L, 99L)
    val safeSecondaryType =
      state.secondaryType
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(28)
        .ifEmpty { "NONE" }
    val safePing =
      if (state.lastPingType in listOf("NONE", "ATTACK", "DEFEND", "CONVERGENCE")) {
        state.lastPingType
      } else {
        "NONE"
      }

    val updatePayload =
      mapOf(
        "visibility" to "public",
        "sectorId" to safeSector,
        "callsign" to safeCallsign,
        "syndicateTag" to safeSyndicateTag,
        "armadaName" to safeArmadaName,
        "shipId" to safeShip,
        "freq" to safeFreq,
        "x" to state.x.coerceIn(-100000.0, 100000.0),
        "y" to state.y.coerceIn(-100000.0, 100000.0),
        "vx" to state.vx.coerceIn(-5000.0, 5000.0),
        "vy" to state.vy.coerceIn(-5000.0, 5000.0),
        "angle" to state.angle.coerceIn(-100.0, 100.0),
        "weaponAngle" to state.weaponAngle.coerceIn(-100.0, 100.0),
        "isFiringPrimary" to state.isFiringPrimary,
        "isAfterburning" to state.isAfterburning,
        "isCloaked" to state.isCloaked,
        "isRespawning" to state.isRespawning,
        "isInStasisBrig" to state.isInStasisBrig,
        "secondarySeq" to state.secondarySeq.coerceIn(0L, 100_000_000L),
        "secondaryType" to safeSecondaryType,
        "secondaryAim" to state.secondaryAim.coerceIn(-100.0, 100.0),
        "energy" to state.energy.coerceIn(0L, 10000L),
        "maxEnergy" to state.maxEnergy.coerceIn(100L, 10000L),
        "bounty" to state.bounty.coerceIn(0L, 100000000L),
        "liveResonance" to state.liveResonance.coerceIn(0L, 1_000_000L),
        "lastPingType" to safePing,
        "lastPingX" to state.lastPingX.coerceIn(-100000.0, 100000.0),
        "lastPingY" to state.lastPingY.coerceIn(-100000.0, 100000.0),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

    suspend fun initializeOrRepairPilotDoc() {
      val existingSnap = runCatching { docRef.get().await() }.getOrNull()
      val preservedCreatedAt =
        if (existingSnap != null && existingSnap.exists()) {
          existingSnap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
        } else {
          FieldValue.serverTimestamp()
        }
      val fullPayload =
        updatePayload +
          mapOf(
            "userId" to uid,
            "createdAt" to preservedCreatedAt,
          )
      docRef.set(fullPayload).await()
      knownExistingPilotDocUids.add(uid)
    }

    try {
      if (uid in knownExistingPilotDocUids) {
        try {
          // Single-round-trip fast path for combat & lobby heartbeats
          docRef.update(updatePayload).await()
        } catch (updateErr: Exception) {
          if (updateErr is CancellationException) throw updateErr
          knownExistingPilotDocUids.remove(uid)
          initializeOrRepairPilotDoc()
        }
      } else {
        initializeOrRepairPilotDoc()
      }
      val nowElapsed = SystemClock.elapsedRealtime()
      remoteSeenElapsedMsByUid[uid] = nowElapsed
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  private fun DocumentSnapshot.toLivePilotStateSafe(syncSeq: Long): LivePilotState? {
    if (!exists()) return null
    val docUid = (getString("userId")?.trim()?.takeIf { it.isNotEmpty() } ?: id.trim())
    if (docUid.isEmpty()) return null
    val angleVal = (get("angle") as? Number)?.toDouble() ?: 0.0
    val weaponAngleVal = (get("weaponAngle") as? Number)?.toDouble() ?: angleVal
    val firingVal =
      getBoolean("isFiringPrimary")
        ?: getBoolean("firingPrimary")
        ?: false
    val afterburnVal =
      getBoolean("isAfterburning")
        ?: getBoolean("afterburning")
        ?: false
    val cloakedVal =
      getBoolean("isCloaked")
        ?: getBoolean("cloaked")
        ?: false
    val respawningVal =
      getBoolean("isRespawning")
        ?: getBoolean("respawning")
        ?: false
    val brigVal =
      getBoolean("isInStasisBrig")
        ?: getBoolean("inStasisBrig")
        ?: false
    return LivePilotState(
      id = id,
      userId = docUid,
      visibility = getString("visibility") ?: "public",
      sectorId = getString("sectorId") ?: "NEXUS_LOBBY",
      callsign = getString("callsign") ?: "PILOT",
      syndicateTag = sanitizeSyndicateTag(getString("syndicateTag").orEmpty()),
      armadaName = sanitizeArmadaTag(getString("armadaName").orEmpty()).take(14),
      shipId = ((get("shipId") as? Number)?.toLong() ?: 1L).coerceIn(1L, 10L),
      freq = ((get("freq") as? Number)?.toLong() ?: 0L).coerceIn(0L, 99L),
      x = (get("x") as? Number)?.toDouble() ?: 2000.0,
      y = (get("y") as? Number)?.toDouble() ?: 2000.0,
      vx = (get("vx") as? Number)?.toDouble() ?: 0.0,
      vy = (get("vy") as? Number)?.toDouble() ?: 0.0,
      angle = angleVal,
      weaponAngle = weaponAngleVal,
      isFiringPrimary = firingVal,
      isAfterburning = afterburnVal,
      isCloaked = cloakedVal,
      isRespawning = respawningVal,
      isInStasisBrig = brigVal,
      secondarySeq = (get("secondarySeq") as? Number)?.toLong() ?: 0L,
      secondaryType = getString("secondaryType") ?: "NONE",
      secondaryAim = (get("secondaryAim") as? Number)?.toDouble() ?: weaponAngleVal,
      energy = (get("energy") as? Number)?.toLong() ?: 2400L,
      maxEnergy = (get("maxEnergy") as? Number)?.toLong() ?: 2400L,
      bounty = (get("bounty") as? Number)?.toLong() ?: 100L,
      liveResonance = (get("liveResonance") as? Number)?.toLong() ?: 0L,
      lastPingType = getString("lastPingType") ?: "NONE",
      lastPingX = (get("lastPingX") as? Number)?.toDouble() ?: 0.0,
      lastPingY = (get("lastPingY") as? Number)?.toDouble() ?: 0.0,
      createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
      updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
      localSyncSeq = syncSeq,
    )
  }

  private fun recordPilotSnapshotActivity(
    snapshot: QuerySnapshot,
    nowWallMs: Long,
    nowElapsedMs: Long,
    initialSkewWindowMs: Long = 90_000L,
  ) {
    for (change in snapshot.documentChanges) {
      val docId =
        (change.document.getString("userId")?.trim()?.takeIf { it.isNotEmpty() }
            ?: change.document.id.trim())
      if (docId.isEmpty()) continue
      val serverMs =
        change.document
          .getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.toDate()
          ?.time
      when (change.type) {
        DocumentChange.Type.ADDED -> {
          val previousElapsed = remoteSeenElapsedMsByUid[docId]
          val withinSkewSafeBootWindow =
            serverMs == null || kotlin.math.abs(nowWallMs - serverMs) <= initialSkewWindowMs
          if (previousElapsed != null || withinSkewSafeBootWindow) {
            remoteSeenElapsedMsByUid[docId] = nowElapsedMs
            if (serverMs != null) {
              remoteLastServerMsByUid[docId] = serverMs
            }
          }
        }
        DocumentChange.Type.MODIFIED -> {
          remoteSeenElapsedMsByUid[docId] = nowElapsedMs
          if (serverMs != null) {
            remoteLastServerMsByUid[docId] = serverMs
          }
        }
        DocumentChange.Type.REMOVED -> {
          // Keep monotonic seen timestamp across sector query transitions unless truly expired
        }
      }
    }
    for (doc in snapshot.documents) {
      val docId =
        (doc.getString("userId")?.trim()?.takeIf { it.isNotEmpty() } ?: doc.id.trim())
      if (docId.isEmpty()) continue
      val serverMs =
        doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.toDate()
          ?.time
      if (serverMs != null) {
        val prevServerMs = remoteLastServerMsByUid[docId]
        if (prevServerMs != null && serverMs != prevServerMs) {
          remoteLastServerMsByUid[docId] = serverMs
          remoteSeenElapsedMsByUid[docId] = nowElapsedMs
        } else if (prevServerMs == null && kotlin.math.abs(nowWallMs - serverMs) <= initialSkewWindowMs) {
          remoteLastServerMsByUid[docId] = serverMs
          remoteSeenElapsedMsByUid.putIfAbsent(docId, nowElapsedMs)
        }
      } else {
        remoteSeenElapsedMsByUid[docId] = nowElapsedMs
      }
    }
  }

  private fun isPilotFreshEnough(
    uid: String,
    nowElapsedMs: Long,
    activeElapsedTtlMs: Long = 75_000L,
  ): Boolean {
    if (uid.isEmpty()) return false
    val seenElapsed = remoteSeenElapsedMsByUid[uid] ?: return false
    return (nowElapsedMs - seenElapsed) <= activeElapsedTtlMs
  }

  fun observeSectorPilots(sectorId: String): Flow<List<LivePilotState>> {
    val path = "sector_pilots"
    val safeSector = sanitizeMode(sectorId)
    return db.collection(path)
      .whereEqualTo("visibility", "public")
      .whereEqualTo("sectorId", safeSector)
      .limit(40)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val nowWallMs = System.currentTimeMillis()
        val nowElapsedMs = SystemClock.elapsedRealtime()
        val syncSeq = pilotSnapshotSeqGen.incrementAndGet()
        recordPilotSnapshotActivity(snapshot, nowWallMs, nowElapsedMs)
        snapshot.documents
          .mapNotNull { doc -> doc.toLivePilotStateSafe(syncSeq) }
          .filter { state ->
            val cleanUid = state.userId.ifBlank { state.id }.trim()
            val rawUpperTag = state.syndicateTag.trim().uppercase(Locale.US)
            cleanUid.isNotEmpty() &&
              !cleanUid.startsWith("dev_", ignoreCase = true) &&
              !cleanUid.startsWith("bot_", ignoreCase = true) &&
              rawUpperTag != "BOT" &&
              !state.callsign.contains("[BOT]", ignoreCase = true) &&
              isPilotFreshEnough(cleanUid, nowElapsedMs)
          }
          .sortedWith(
            compareByDescending<LivePilotState> { it.liveResonance }
              .thenByDescending { it.bounty }
          )
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  fun observeAllOnlineHumanPilots(): Flow<List<LivePilotState>> {
    val path = "sector_pilots"
    return db.collection(path)
      .whereEqualTo("visibility", "public")
      .limit(120)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val nowWallMs = System.currentTimeMillis()
        val nowElapsedMs = SystemClock.elapsedRealtime()
        val syncSeq = pilotSnapshotSeqGen.incrementAndGet()
        recordPilotSnapshotActivity(snapshot, nowWallMs, nowElapsedMs)
        snapshot.documents
          .mapNotNull { doc -> doc.toLivePilotStateSafe(syncSeq) }
          .filter { state ->
            val cleanUid = state.userId.ifBlank { state.id }.trim()
            val rawUpperTag = state.syndicateTag.trim().uppercase(Locale.US)
            cleanUid.isNotEmpty() &&
              !cleanUid.startsWith("dev_", ignoreCase = true) &&
              !cleanUid.startsWith("bot_", ignoreCase = true) &&
              rawUpperTag != "BOT" &&
              !state.callsign.contains("[BOT]", ignoreCase = true) &&
              isPilotFreshEnough(cleanUid, nowElapsedMs)
          }
          .sortedWith(
            compareByDescending<LivePilotState> { it.liveResonance }
              .thenByDescending { it.bounty }
          )
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun postSectorCombatEvent(event: SectorCombatEvent): Result<Unit> = runCatching {
    val uid = requireUserId()
    val targetClean = event.targetUid.trim().take(128)
    if (targetClean.isEmpty() || targetClean == uid) return@runCatching
    val now = event.createdAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()
    val rawId = event.id.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
    val docId =
      if (rawId.matches(Regex("^ce_\\d{13}_.*$"))) {
        rawId
      } else {
        buildSortableEventDocId("ce", now, uid.take(8))
      }
    val docRef = db.collection("sector_combat_events").document(docId)
    val safeType =
      when (event.eventType.trim().uppercase(Locale.US)) {
        "ELIMINATED" -> "ELIMINATED"
        "BOT_HIT" -> "BOT_HIT"
        "BOT_ELIMINATED" -> "BOT_ELIMINATED"
        else -> "HIT"
      }
    val payload =
      mapOf(
        "senderUid" to uid,
        "targetUid" to targetClean,
        "sectorId" to sanitizeMode(event.sectorId),
        "eventType" to safeType,
        "damage" to event.damage.coerceIn(0L, 25000L),
        "bountyAward" to event.bountyAward.coerceIn(0L, 100_000_000L),
        "weaponLabel" to event.weaponLabel.trim().take(48),
        "senderCallsign" to sanitizeCallsign(event.senderCallsign),
        "senderTag" to sanitizeArmadaTag(event.senderTag).take(14),
        "senderShipId" to event.senderShipId.coerceIn(1L, 10L),
        "createdAtMs" to now,
        "createdAt" to FieldValue.serverTimestamp(),
      )
    try {
      docRef.set(payload).await()
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  fun observeSectorCombatEvents(sectorId: String): Flow<List<SectorCombatEvent>> {
    val path = "sector_combat_events"
    val safeSector = sanitizeMode(sectorId)
    val seenFreshEventElapsedById = ConcurrentHashMap<String, Long>()
    val ignoredInitialHistoricalIds = ConcurrentHashMap.newKeySet<String>()
    var initialBatchProcessed = false
    return db.collection(path)
      .whereEqualTo("sectorId", safeSector)
      .orderBy(FieldPath.documentId(), Query.Direction.DESCENDING)
      .limit(64)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val nowWallMs = System.currentTimeMillis()
        val nowElapsedMs = SystemClock.elapsedRealtime()
        if (!initialBatchProcessed) {
          initialBatchProcessed = true
          for (doc in snapshot.documents) {
            val id = doc.id
            val serverMs = doc.getTimestamp("createdAt")?.toDate()?.time
            val clientMs = doc.getLong("createdAtMs") ?: nowWallMs
            val isJustEmitted =
              serverMs == null ||
                kotlin.math.abs(nowWallMs - serverMs) <= 8_000L ||
                kotlin.math.abs(nowWallMs - clientMs) <= 8_000L
            if (isJustEmitted) {
              seenFreshEventElapsedById[id] = nowElapsedMs
            } else {
              ignoredInitialHistoricalIds.add(id)
            }
          }
        } else {
          for (change in snapshot.documentChanges) {
            val id = change.document.id
            if (change.type == DocumentChange.Type.ADDED && id !in ignoredInitialHistoricalIds) {
              seenFreshEventElapsedById[id] = nowElapsedMs
            } else if (change.type == DocumentChange.Type.REMOVED) {
              seenFreshEventElapsedById.remove(id)
            }
          }
        }
        snapshot
          .toObjects(
            SectorCombatEvent::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          .filter { evt ->
            val seenElapsed = seenFreshEventElapsedById[evt.id]
            seenElapsed != null && (nowElapsedMs - seenElapsed) <= 30_000L
          }
          .sortedBy { seenFreshEventElapsedById[it.id] ?: 0L }
          .takeLast(48)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun saveSectorInstanceState(state: SectorInstanceState): Result<Unit> = runCatching {
    val uid = requireUserId()
    val safeSector = sanitizeMode(state.sectorId)
    if (safeSector == "NEXUS_LOBBY") return@runCatching
    val docRef = db.collection("sector_instances").document(safeSector)
    val payload =
      mapOf(
        "sectorId" to safeSector,
        "hostUid" to uid,
        "fluxCarrierUid" to state.fluxCarrierUid.trim().take(128),
        "fluxOrbX" to state.fluxOrbX.coerceIn(-100000.0, 100000.0),
        "fluxOrbY" to state.fluxOrbY.coerceIn(-100000.0, 100000.0),
        "fluxOrbVx" to state.fluxOrbVx.coerceIn(-5000.0, 5000.0),
        "fluxOrbVy" to state.fluxOrbVy.coerceIn(-5000.0, 5000.0),
        "fluxTier" to state.fluxTier.coerceIn(0L, 10L),
        "fluxHoldSec" to state.fluxHoldSec.coerceIn(0.0, 3600.0),
        "rcWestScore" to state.rcWestScore.coerceIn(0.0, 1000.0),
        "rcEastScore" to state.rcEastScore.coerceIn(0.0, 1000.0),
        "rcTimerSec" to state.rcTimerSec.coerceIn(0.0, 600.0),
        "rcAlphaCtrl" to state.rcAlphaCtrl.coerceIn(-30.0, 30.0),
        "rcAlphaLock" to state.rcAlphaLock.coerceIn(-1L, 2L),
        "rcOmegaCtrl" to state.rcOmegaCtrl.coerceIn(-30.0, 30.0),
        "rcOmegaLock" to state.rcOmegaLock.coerceIn(-1L, 2L),
        "sbTimerSec" to state.sbTimerSec.coerceIn(0.0, 600.0),
        "sbWestCaps" to state.sbWestCaps.coerceIn(0L, 10000L),
        "sbEastCaps" to state.sbEastCaps.coerceIn(0L, 10000L),
        "sbWestCoreHp" to state.sbWestCoreHp.coerceIn(0.0, 250000.0),
        "sbEastCoreHp" to state.sbEastCoreHp.coerceIn(0.0, 250000.0),
        "jailedUidsCsv" to state.jailedUidsCsv.take(640),
        "updatedAtMs" to (state.updatedAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    try {
      docRef.set(payload).await()
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  fun observeSectorInstanceState(sectorId: String): Flow<SectorInstanceState?> {
    val safeSector = sanitizeMode(sectorId)
    val path = "sector_instances/$safeSector"
    return db.collection("sector_instances")
      .document(safeSector)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        if (snapshot.exists()) {
          snapshot.toObject(
            SectorInstanceState::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        } else {
          null
        }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.GET, path)
        }
        throw error
      }
  }

  suspend fun findRealSwornPilotByCallsign(
    rawCallsign: String,
    excludeUid: String = "",
  ): FriendPilotEntry? {
    if (!isAuthenticatedNonGuest()) return null
    val targetClean =
      rawCallsign
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(14)
    if (targetClean.length < 2 || UgcModeration.containsProfanity(targetClean)) return null
    val nowMs = System.currentTimeMillis()

    try {
      val liveSnap = db.collection("sector_pilots").whereEqualTo("visibility", "public").get().await()
      val liveMatch =
        liveSnap
          .toObjects(LivePilotState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .firstOrNull { st ->
            val uid = st.userId.ifBlank { st.id }.trim()
            val tag = st.syndicateTag.trim().uppercase(Locale.US)
            uid.isNotEmpty() &&
              uid != excludeUid &&
              !uid.startsWith("dev_", ignoreCase = true) &&
              !uid.startsWith("drifter_", ignoreCase = true) &&
              !uid.startsWith("bot_", ignoreCase = true) &&
              tag != "BOT" &&
              tag != "RFT" &&
              !st.callsign.contains("[BOT]", ignoreCase = true) &&
              st.callsign.trim().equals(targetClean, ignoreCase = true)
          }

      if (liveMatch != null) {
        val uid = liveMatch.userId.ifBlank { liveMatch.id }.trim()
        val updatedMs = liveMatch.updatedAt?.toDate()?.time
        val nowElapsed = SystemClock.elapsedRealtime()
        val isOnlineNow =
          isPilotFreshEnough(uid, nowElapsed) ||
            updatedMs == null ||
            kotlin.math.abs(nowMs - updatedMs) <= 120_000L
        val sectorTitle =
          when {
            liveMatch.sectorId == "SECTOR_CONVERGENCE" || liveMatch.sectorId == "FFA" -> "Sector Convergence"
            liveMatch.sectorId == "SECTOR_CONVERGENCE_2" -> "Sector Convergence #07"
            liveMatch.sectorId == "RIFT_SKIRMISH" -> "Rift Skirmish"
            liveMatch.sectorId == "RIFT_CONTROL" -> "Rift Control"
            liveMatch.sectorId == "FLUX_CORE" -> "Flux Core"
            liveMatch.sectorId == "STASIS_BREACH" -> "Stasis Breach"
            liveMatch.sectorId == "SYNDICATE_WARS" -> "Syndicate Wars"
            liveMatch.sectorId == "NEXUS_LOBBY" -> "Rift Hub"
            liveMatch.sectorId.startsWith("CUSTOM_") -> "Custom Rift"
            else -> "Sector Orbit"
          }
        return FriendPilotEntry(
          uid = uid,
          callsign = liveMatch.callsign.trim().uppercase(Locale.US),
          syndicateTag = sanitizeSyndicateTag(liveMatch.syndicateTag),
          shipId = liveMatch.shipId.toInt().coerceIn(1, 10),
          statusText = if (isOnlineNow) "Online in $sectorTitle" else "Last seen in $sectorTitle",
          isOnline = isOnlineNow,
          currentArmadaName = sanitizeArmadaTag(liveMatch.armadaName),
          currentArmadaCount = if (liveMatch.armadaName.isNotBlank()) 2 else 1,
          bounty = liveMatch.liveResonance.toInt().coerceAtLeast(liveMatch.bounty.toInt().coerceAtLeast(100)),
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {}

    try {
      val lbSnap =
        db.collection("leaderboard")
          .whereEqualTo("visibility", "public")
          .get()
          .await()
      val lbMatch =
        lbSnap
          .toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .firstOrNull { entry ->
            val uid = entry.userId.ifBlank { entry.id }.trim()
            val tag = entry.syndicateTag.trim().uppercase(Locale.US)
            uid.isNotEmpty() &&
              uid != excludeUid &&
              !uid.startsWith("dev_", ignoreCase = true) &&
              !uid.startsWith("drifter_", ignoreCase = true) &&
              !uid.startsWith("bot_", ignoreCase = true) &&
              tag != "BOT" &&
              tag != "RFT" &&
              !entry.callsign.contains("[BOT]", ignoreCase = true) &&
              entry.callsign.trim().equals(targetClean, ignoreCase = true)
          }

      if (lbMatch != null) {
        val uid = lbMatch.userId.ifBlank { lbMatch.id }.trim()
        val armada = sanitizeArmadaTag(lbMatch.armadaTag).let { if (it == "SOLO") "" else it }
        return FriendPilotEntry(
          uid = uid,
          callsign = lbMatch.callsign.trim().uppercase(Locale.US),
          syndicateTag = sanitizeSyndicateTag(lbMatch.syndicateTag),
          shipId = lbMatch.shipId.toInt().coerceIn(1, 10),
          statusText = "Sworn Pilot Archive • Peak ${lbMatch.allTimeBounty}",
          isOnline = false,
          currentArmadaName = armada,
          currentArmadaCount = lbMatch.armadaTierSize.coerceIn(1, 5),
          bounty = lbMatch.allTimeBounty.toInt().coerceAtLeast(100),
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {}

    return null
  }

  fun observeCloudSyndicates(): Flow<List<SyndicateInfo>> {
    val path = "syndicates"
    return db.collection(path)
      .whereEqualTo("isCustom", true)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val dedupedByTag = linkedMapOf<String, SyndicateInfo>()
        snapshot
          .toObjects(
            SyndicateInfo::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          .forEach { syn ->
            val cleanTag = sanitizeSyndicateTag(syn.tag)
            val normalized = syn.copy(tag = cleanTag)
            if (
              cleanTag.length in 1..3 &&
                cleanTag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS &&
                normalized.isCustom &&
                normalized.isRealPlayerFoundedSyndicate() &&
                !isReservedOrGhostSyndicateName(normalized.name)
            ) {
              val existing = dedupedByTag[cleanTag]
              dedupedByTag[cleanTag] =
                if (existing != null) {
                  normalized.copy(
                    memberCount = kotlin.math.max(existing.memberCount, normalized.memberCount),
                    combinedBounty = kotlin.math.max(existing.combinedBounty, normalized.combinedBounty),
                  )
                } else {
                  normalized
                }
            }
          }
        dedupedByTag.values.toList()
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun saveCloudSyndicate(syndicate: SyndicateInfo): Result<Unit> = runCatching {
    val uid = requireUserId()
    val cleanTag = sanitizeSyndicateTag(syndicate.tag)
    if (cleanTag.length !in 1..3 || cleanTag in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
      throw IllegalArgumentException("Syndicate tag must be a valid 1 to 3 character human Syndicate tag.")
    }
    val cleanName = syndicate.name.trim().take(36).ifEmpty { "$cleanTag Syndicate" }
    if (isReservedOrGhostSyndicateName(cleanName)) {
      throw IllegalArgumentException("Syndicate name is reserved.")
    }
    val docRef = db.collection("syndicates").document(cleanTag)
    try {
      val existingSnap = docRef.get().await()
      if (!existingSnap.exists()) {
        val createPayload =
          mapOf(
            "ownerId" to uid,
            "tag" to cleanTag,
            "name" to cleanName,
            "foundryOrigin" to sanitizeFoundry(syndicate.foundryOrigin),
            "motto" to syndicate.motto.trim().take(64).ifEmpty { "Independent Rift Syndicate" },
            "memberCount" to syndicate.memberCount.coerceAtLeast(1),
            "combinedBounty" to syndicate.combinedBounty.coerceAtLeast(100L),
            "isCustom" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(createPayload).await()
      } else {
        val updatePayload =
          mapOf(
            "name" to cleanName,
            "foundryOrigin" to sanitizeFoundry(syndicate.foundryOrigin),
            "motto" to syndicate.motto.trim().take(64).ifEmpty { "Independent Rift Syndicate" },
            "memberCount" to syndicate.memberCount.coerceAtLeast(1),
            "combinedBounty" to syndicate.combinedBounty.coerceAtLeast(100L),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.update(updatePayload).await()
      }
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  suspend fun saveCloudSyndicateMeta(meta: CloudSyndicateMeta): Boolean {
    if (!isAuthenticatedNonGuest()) return false
    val fs = firestore ?: return false
    val cleanTag = sanitizeSyndicateTag(meta.tag)
    if (cleanTag.isEmpty() || cleanTag in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) return false
    val uid = auth.currentUser?.uid?.trim().orEmpty()
    val packedTokens = mutableListOf<String>()
    if (meta.inviteOnly) {
      packedTokens.add("__INVITE_ONLY__")
    }
    meta.officerCallsigns
      .map { it.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14) }
      .filter { it.isNotEmpty() }
      .take(10)
      .forEach { packedTokens.add("__OFF_$it") }
    meta.invitedGuests
      .map { it.trim().take(20) }
      .filter { it.isNotEmpty() && !it.startsWith("__") }
      .take(18)
      .forEach { packedTokens.add(it) }
    val payload =
      mapOf(
        "tag" to cleanTag,
        "ownerId" to meta.ownerId.ifBlank { uid },
        "crestJson" to meta.crestJson.take(4096),
        "customChannelsJson" to JSONArray(meta.customChannels.take(5)).toString(),
        "invitedGuestsCsv" to packedTokens.joinToString(",").take(1024),
        "updatedAtMs" to System.currentTimeMillis(),
      )
    return try {
      fs.collection("global_state")
        .document("syndicate_meta_$cleanTag")
        .set(payload)
        .await()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  fun observeCloudSyndicateMeta(tag: String): Flow<CloudSyndicateMeta?> = callbackFlow {
    val cleanTag = sanitizeSyndicateTag(tag)
    val fs = firestore
    if (fs == null || cleanTag.isEmpty() || cleanTag in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
      trySend(null)
      close()
      return@callbackFlow
    }
    val reg =
      fs.collection("global_state")
        .document("syndicate_meta_$cleanTag")
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            return@addSnapshotListener
          }
          if (snapshot != null && snapshot.exists()) {
            val channelsRaw = snapshot.getString("customChannelsJson") ?: "[]"
            val parsedChannels = mutableListOf<String>()
            try {
              val arr = JSONArray(channelsRaw)
              for (i in 0 until arr.length()) {
                val ch = arr.optString(i, "").trim()
                if (ch.isNotEmpty()) parsedChannels.add(ch)
              }
            } catch (_: Exception) {}
            val guestsCsv = snapshot.getString("invitedGuestsCsv") ?: ""
            val rawTokens = guestsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val isInviteOnly = rawTokens.any { it.equals("__INVITE_ONLY__", ignoreCase = true) }
            val officers =
              rawTokens
                .filter { it.startsWith("__OFF_", ignoreCase = true) }
                .map { it.substring(6).trim().uppercase(Locale.US) }
                .filter { it.isNotEmpty() }
                .toSet()
            val guests = rawTokens.filterNot { it.startsWith("__") }.toSet()
            trySend(
              CloudSyndicateMeta(
                tag = snapshot.getString("tag") ?: cleanTag,
                ownerId = snapshot.getString("ownerId") ?: "",
                crestJson = snapshot.getString("crestJson") ?: "",
                customChannels = parsedChannels.ifEmpty { listOf("#general") },
                invitedGuests = guests,
                inviteOnly = isInviteOnly,
                officerCallsigns = officers,
                updatedAtMs = snapshot.getLong("updatedAtMs") ?: 0L,
              )
            )
          } else {
            trySend(null)
          }
        }
    awaitClose { reg.remove() }
  }

  suspend fun saveCloudPilotProgression(payloadJson: String): Boolean {
    if (!isAuthenticatedNonGuest()) return false
    val fs = firestore ?: return false
    val uid = auth.currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty() || payloadJson.length < 2) return false
    val payload =
      mapOf(
        "ownerId" to uid,
        "payloadJson" to payloadJson.take(16384),
        "updatedAtMs" to System.currentTimeMillis(),
      )
    return try {
      fs.collection("global_state")
        .document("pilot_prog_$uid")
        .set(payload)
        .await()
      markHeartbeatSuccess()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  fun observeCloudPilotProgression(uid: String): Flow<String?> = callbackFlow {
    val cleanUid = uid.trim()
    val fs = firestore
    if (fs == null || cleanUid.isEmpty() || cleanUid.startsWith("dev_") || cleanUid.startsWith("drifter_")) {
      trySend(null)
      close()
      return@callbackFlow
    }
    val reg =
      fs.collection("global_state")
        .document("pilot_prog_$cleanUid")
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            return@addSnapshotListener
          }
          if (snapshot != null && snapshot.exists()) {
            trySend(snapshot.getString("payloadJson"))
          } else {
            trySend(null)
          }
        }
    awaitClose { reg.remove() }
  }

  fun observeSectorComms(): Flow<List<SyndicateChatMessage>> {
    val path = "sector_comms"
    return db.collection(path)
      .whereEqualTo("visibility", "public")
      .orderBy(FieldPath.documentId(), Query.Direction.DESCENDING)
      .limit(160)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        snapshot
          .toObjects(
            SyndicateChatMessage::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
          .map { msg ->
            msg.copy(senderSyndicateTag = sanitizeSyndicateTag(msg.senderSyndicateTag))
          }
          .sortedBy { it.createdAt?.toDate()?.time ?: it.createdAtMs }
          .takeLast(160)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun postSectorCommMessage(msg: SyndicateChatMessage): Result<Unit> = runCatching {
    val uid = requireUserId()
    val rawId = msg.id.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
    val docId =
      if (rawId.matches(Regex("^comm_\\d{13}_.*$"))) {
        rawId
      } else {
        buildSortableEventDocId("comm", msg.createdAtMs.takeIf { it > 0L } ?: System.currentTimeMillis())
      }
    val docRef = db.collection("sector_comms").document(docId)
    val safeLabel = msg.timestampLabel.trim().uppercase(Locale.US).take(24).ifEmpty { "#SECTOR-LOUNGE" }
    val safeObjective =
      (if (
        msg.armadaObjective.startsWith("BUILD|", ignoreCase = true) ||
          msg.armadaObjective.startsWith("ROOM|", ignoreCase = true) ||
          msg.armadaObjective.startsWith("BUG|", ignoreCase = true)
      ) {
        msg.armadaObjective.trim()
      } else {
        UgcModeration.sanitizeUgcText(msg.armadaObjective)
      }).take(120)

    val payload =
      mapOf(
        "senderUid" to uid,
        "visibility" to "public",
        "senderCallsign" to sanitizeCallsign(msg.senderCallsign),
        "senderSyndicateTag" to sanitizeSyndicateTag(msg.senderSyndicateTag),
        "timestampLabel" to safeLabel,
        "messageText" to UgcModeration.sanitizeUgcText(msg.messageText).take(240),
        "isArmadaRecruitBanner" to msg.isArmadaRecruitBanner,
        "armadaName" to sanitizeArmadaTag(msg.armadaName).take(14),
        "armadaCurrentSize" to msg.armadaCurrentSize.coerceIn(1, 5),
        "armadaMaxSize" to msg.armadaMaxSize.coerceIn(1, 5),
        "armadaObjective" to safeObjective,
        "requestSent" to msg.requestSent,
        "createdAtMs" to msg.createdAtMs.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
      )
    try {
      docRef.set(payload).await()
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  suspend fun submitBugReportToCloud(report: SectorBugReport): Result<Unit> = runCatching {
    val now = report.createdAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()
    val rawId = report.id.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
    val docId = rawId.ifEmpty { "bug_$now" }
    val safeDesc = UgcModeration.sanitizeUgcText(report.description).trim().take(220)
    if (safeDesc.isEmpty()) return@runCatching
    val safeCat = report.category.trim().uppercase(Locale.US).take(24).ifEmpty { "PHYSICS / COLLISION" }

    val fs = firestore
    if (fs != null && isAuthenticatedNonGuest()) {
      val uid = requireUserId()
      val reportPayload =
        mapOf(
          "reporterUid" to uid,
          "reporterCallsign" to sanitizeCallsign(report.reporterCallsign),
          "syndicateTag" to sanitizeSyndicateTag(report.syndicateTag),
          "category" to safeCat,
          "description" to safeDesc,
          "buildVersion" to report.buildVersion,
          "activeMode" to report.activeMode.take(32),
          "activeShipId" to report.activeShipId.coerceIn(1, 10),
          "screenDpSummary" to report.screenDpSummary.take(40),
          "createdAtMs" to now,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      try {
        fs.collection("sector_bug_reports").document(docId).set(reportPayload).await()
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {}
    }

    if (isAuthenticatedNonGuest()) {
      val commCard =
        SyndicateChatMessage(
          id = buildSortableEventDocId("comm", now, "bug"),
          senderUid = requireUserId(),
          senderCallsign = report.reporterCallsign,
          senderSyndicateTag = report.syndicateTag,
          timestampLabel = "#BUG-REPORTS",
          messageText = "[$safeCat] $safeDesc",
          isArmadaRecruitBanner = false,
          armadaName = "",
          armadaCurrentSize = 1,
          armadaMaxSize = 5,
          armadaObjective = "BUG|$safeCat|v${report.buildVersion}|${report.activeMode.take(24)}".take(120),
          createdAtMs = now,
        )
      postSectorCommMessage(commCard).getOrThrow()
    }
  }

  private fun calibrationDocIdForRoom(customGameId: String): String {
    val trimmed = customGameId.trim()
    if (
      trimmed.isEmpty() ||
        trimmed.equals("global_custom", ignoreCase = true) ||
        trimmed.equals("custom", ignoreCase = true)
    ) {
      return "custom_game_calibration"
    }
    val roomToken = sanitizeCustomRoomCode(trimmed.substringAfterLast('_')).ifEmpty { "default" }
    return "custom_calib_$roomToken"
  }

  suspend fun broadcastCustomGameCalibration(
    customGameId: String,
    authorCallsign: String,
    payloadJson: String,
  ): Boolean {
    if (!isAuthenticatedNonGuest()) return false
    val fs = firestore ?: return false
    val safeGameId = customGameId.trim().take(40).ifEmpty { "custom" }
    val safeAuthor = sanitizeCallsign(authorCallsign)
    val docId = calibrationDocIdForRoom(safeGameId)
    val payload =
      mapOf(
        "customGameId" to safeGameId,
        "authorCallsign" to safeAuthor,
        "payloadJson" to payloadJson.take(16384),
        "updatedAtMs" to System.currentTimeMillis(),
      )
    return try {
      fs.collection("global_state")
        .document(docId)
        .set(payload)
        .await()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  fun observeCustomGameCalibration(): Flow<LiveCalibrationBroadcast?> =
    observeCustomGameCalibrationForRoom("custom")

  fun observeCustomGameCalibrationForRoom(customGameId: String): Flow<LiveCalibrationBroadcast?> = callbackFlow {
    val fs = firestore
    if (fs == null || !isAuthenticatedNonGuest()) {
      trySend(null)
      close()
      return@callbackFlow
    }
    val docId = calibrationDocIdForRoom(customGameId)
    val reg =
      fs.collection("global_state")
        .document(docId)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            return@addSnapshotListener
          }
          if (snapshot != null && snapshot.exists()) {
            val broadcast =
              LiveCalibrationBroadcast(
                customGameId = snapshot.getString("customGameId") ?: "",
                authorCallsign = snapshot.getString("authorCallsign") ?: "",
                payloadJson = snapshot.getString("payloadJson") ?: "",
                updatedAtMs = snapshot.getLong("updatedAtMs") ?: 0L,
              )
            trySend(broadcast)
          } else {
            trySend(null)
          }
        }
    awaitClose { reg.remove() }
  }

  suspend fun saveSectorWorldStateJson(sectorId: String, payloadJson: String): Boolean {
    if (!isAuthenticatedNonGuest()) return false
    val fs = firestore ?: return false
    val uid = auth?.currentUser?.uid ?: return false
    val safeSector = sanitizeMode(sectorId)
    if (safeSector.equals("NEXUS_LOBBY", ignoreCase = true)) return false
    val payload =
      mapOf(
        "ownerId" to uid,
        "sectorId" to safeSector,
        "payloadJson" to payloadJson.take(15500),
        "updatedAtMs" to System.currentTimeMillis(),
      )
    return try {
      fs.collection("global_state")
        .document("sector_world_$safeSector")
        .set(payload)
        .await()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  fun observeSectorWorldStateJson(sectorId: String): Flow<String?> = callbackFlow {
    val fs = firestore
    val safeSector = sanitizeMode(sectorId)
    if (fs == null || !isAuthenticatedNonGuest() || safeSector.equals("NEXUS_LOBBY", ignoreCase = true)) {
      trySend(null)
      close()
      return@callbackFlow
    }
    val reg =
      fs.collection("global_state")
        .document("sector_world_$safeSector")
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            return@addSnapshotListener
          }
          if (snapshot != null && snapshot.exists()) {
            trySend(snapshot.getString("payloadJson"))
          } else {
            trySend(null)
          }
        }
    awaitClose { reg.remove() }
  }

  private fun sanitizeCustomRoomCode(raw: String): String =
    raw.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "").take(8)

  private fun sanitizeCustomBaseMode(raw: String): String {
    val clean = raw.trim().uppercase(Locale.US)
    val allowed =
      setOf(
        "SECTOR_CONVERGENCE",
        "RIFT_SKIRMISH",
        "FLUX_CORE",
        "STASIS_BREACH",
        "RIFT_CONTROL",
        "SYNDICATE_WARS",
      )
    return if (clean in allowed) clean else "SECTOR_CONVERGENCE"
  }

  private val customScaleSuffixRegex =
    Regex(
      """\s*\{DT(\d{1,3})FC(\d{1,3})(?:BC(\d{1,2}))?(?:BS(\d))?(?:SC(\d{1,3}))?\}\s*$""",
      RegexOption.IGNORE_CASE,
    )

  private fun DocumentSnapshot.toCloudCustomGameRoomSafe(): CloudCustomGameRoom? {
    if (!exists()) return null
    val rawVisibility = getString("visibility")?.trim()?.lowercase(Locale.US) ?: ""
    if (rawVisibility == "deleted") return null
    val code = sanitizeCustomRoomCode(getString("roomCode") ?: id)
    if (code.length !in 4..8) return null
    val priv = getBoolean("privateRoom") ?: (rawVisibility == "private")
    val defaultInst = "${if (priv) "priv" else "pub"}_$code"
    val inst =
      (getString("instanceId")?.trim()?.replace(Regex("[^a-zA-Z0-9_\\-]"), "")?.take(23))
        ?.takeIf { it.length >= 4 }
        ?: defaultInst
    val rawTitle = (getString("title")?.trim()?.take(48))?.takeIf { it.length >= 2 } ?: "CUSTOM RIFT [$code]"
    val scaleMatch = customScaleSuffixRegex.find(rawTitle)
    val botsOn = getBoolean("botsEnabled") ?: true
    val parsedDtPct =
      scaleMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { snapCustomFivePercentScale(it) }
        ?: ((get("damageTakenScalePct") as? Number)?.toInt()?.let { snapCustomFivePercentScale(it) } ?: 100)
    val parsedFcPct =
      scaleMatch?.groupValues?.getOrNull(2)?.toIntOrNull()?.let { snapCustomFivePercentScale(it) }
        ?: ((get("weaponFluxCostScalePct") as? Number)?.toInt()?.let { snapCustomFivePercentScale(it) } ?: 100)
    val parsedBotCount =
      scaleMatch?.groupValues?.getOrNull(3)?.takeIf { it.isNotEmpty() }?.toIntOrNull()?.coerceIn(0, 19)
        ?: (if (botsOn) 12 else 0)
    val parsedBotSkill =
      scaleMatch?.groupValues?.getOrNull(4)?.takeIf { it.isNotEmpty() }?.toIntOrNull()?.coerceIn(0, 3) ?: 1
    val parsedScoreCap =
      scaleMatch?.groupValues?.getOrNull(5)?.takeIf { it.isNotEmpty() }?.toIntOrNull()?.coerceIn(5, 500) ?: 50
    val displayTitle =
      rawTitle.replace(customScaleSuffixRegex, "").trim().ifBlank { "CUSTOM RIFT [$code]" }
    return CloudCustomGameRoom(
      id = id,
      roomCode = code,
      instanceId = inst,
      hostUid = getString("hostUid") ?: "",
      hostCallsign = sanitizeCallsign(getString("hostCallsign") ?: "PILOT"),
      title = displayTitle,
      visibility = rawVisibility.ifBlank { if (priv) "private" else "public" },
      privateRoom = priv,
      baseMode = sanitizeCustomBaseMode(getString("baseMode") ?: "SECTOR_CONVERGENCE"),
      teamSizeBracket = ((get("teamSizeBracket") as? Number)?.toInt() ?: 5).coerceIn(1, 20),
      matchDurationMinutes = ((get("matchDurationMinutes") as? Number)?.toInt() ?: 10).coerceIn(0, 120),
      allowArmadasInFfa = getBoolean("allowArmadasInFfa") ?: true,
      botsEnabled = botsOn && parsedBotCount > 0,
      bulletSizeMult = ((get("bulletSizeMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.25, 4.0),
      damageMult = ((get("damageMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.25, 4.0),
      speedMult = ((get("speedMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.25, 3.0),
      healthMult = ((get("healthMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.25, 4.0),
      rechargeMult = ((get("rechargeMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.25, 4.0),
      crateSpawnMult = ((get("crateSpawnMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.0, 4.0),
      damageTakenScalePct = parsedDtPct,
      weaponFluxCostScalePct = parsedFcPct,
      botCount = parsedBotCount,
      botSkillLevel = parsedBotSkill,
      scoreCap = parsedScoreCap,
      createdAtMs = (get("createdAtMs") as? Number)?.toLong() ?: 0L,
      createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
      updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
    )
  }

  suspend fun saveCustomGameRoom(room: CloudCustomGameRoom): Result<Unit> = runCatching {
    val uid = requireUserId()
    val cleanCode = sanitizeCustomRoomCode(room.roomCode)
    if (cleanCode.length !in 4..8) {
      throw IllegalArgumentException("Custom game Join Code must be 4 to 8 uppercase characters.")
    }
    val priv = room.privateRoom
    val cleanVis = if (priv) "private" else "public"
    val fallbackInst = "${if (priv) "priv" else "pub"}_$cleanCode"
    val cleanInst =
      room.instanceId
        .trim()
        .replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        .take(23)
        .let { if (it.length >= 4) it else fallbackInst }
    val safeCallsign = sanitizeCallsign(room.hostCallsign)
    val dtPct = snapCustomFivePercentScale(room.damageTakenScalePct)
    val fcPct = snapCustomFivePercentScale(room.weaponFluxCostScalePct)
    val cleanBotCount = if (!room.botsEnabled) 0 else room.botCount.coerceIn(0, 19)
    val cleanBotSkill = room.botSkillLevel.coerceIn(0, 3)
    val cleanScoreCap = room.scoreCap.coerceIn(5, 500)
    val hasNonDefaultRules =
      dtPct != 100 || fcPct != 100 || cleanBotCount != 12 || cleanBotSkill != 1 || cleanScoreCap != 50
    val scaleTag =
      if (hasNonDefaultRules) {
        " {DT${dtPct}FC${fcPct}BC${cleanBotCount}BS${cleanBotSkill}SC${cleanScoreCap}}"
      } else {
        ""
      }
    val strippedTitle =
      UgcModeration.sanitizeUgcText(room.title.replace(customScaleSuffixRegex, ""))
        .trim()
        .let { if (it.length >= 2) it else "$safeCallsign RIFT [$cleanCode]" }
    val maxBaseTitleLen = (48 - scaleTag.length).coerceAtLeast(8)
    val safeTitle = (strippedTitle.take(maxBaseTitleLen).trimEnd() + scaleTag).take(48)
    val safeBaseMode = sanitizeCustomBaseMode(room.baseMode)
    val nowMs = room.createdAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()
    val docRef = db.collection("custom_games").document(cleanCode)
    val resolvedHostUid = room.hostUid.trim().ifBlank { uid }

    val mutablePayload =
      mapOf(
        "instanceId" to cleanInst,
        "hostUid" to resolvedHostUid,
        "hostCallsign" to safeCallsign,
        "title" to safeTitle,
        "visibility" to cleanVis,
        "privateRoom" to priv,
        "baseMode" to safeBaseMode,
        "teamSizeBracket" to room.teamSizeBracket.coerceIn(1, 20),
        "matchDurationMinutes" to room.matchDurationMinutes.coerceIn(0, 120),
        "allowArmadasInFfa" to room.allowArmadasInFfa,
        "botsEnabled" to room.botsEnabled,
        "bulletSizeMult" to room.bulletSizeMult.coerceIn(0.25, 4.0),
        "damageMult" to room.damageMult.coerceIn(0.25, 4.0),
        "speedMult" to room.speedMult.coerceIn(0.25, 3.0),
        "healthMult" to room.healthMult.coerceIn(0.25, 4.0),
        "rechargeMult" to room.rechargeMult.coerceIn(0.25, 4.0),
        "crateSpawnMult" to room.crateSpawnMult.coerceIn(0.0, 4.0),
        "createdAtMs" to nowMs.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

    try {
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val createPayload =
          mutablePayload +
            mapOf(
              "roomCode" to cleanCode,
              "hostUid" to uid,
              "createdAt" to FieldValue.serverTimestamp(),
            )
        docRef.set(createPayload).await()
      } else if (existing.getString("hostUid") == uid) {
        docRef.update(mutablePayload).await()
      } else {
        throw IllegalStateException("Join Code [$cleanCode] is already in use by another pilot.")
      }
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  fun observePublicCustomGames(): Flow<List<CloudCustomGameRoom>> {
    val path = "custom_games"
    return db.collection(path)
      .whereEqualTo("visibility", "public")
      .whereEqualTo("privateRoom", false)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val nowWallMs = System.currentTimeMillis()
        snapshot.documents
          .mapNotNull { doc -> doc.toCloudCustomGameRoomSafe() }
          .filter { room ->
            !room.visibility.equals("deleted", ignoreCase = true) &&
              run {
                val updatedMs = room.updatedAt?.toDate()?.time ?: room.createdAtMs
                updatedMs <= 0L || kotlin.math.abs(nowWallMs - updatedMs) <= 6L * 3600_000L
              }
          }
          .sortedByDescending { it.updatedAt?.toDate()?.time ?: it.createdAtMs }
          .take(40)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun getCustomGameByJoinCode(rawCode: String): Result<CloudCustomGameRoom?> = runCatching {
    requireUserId()
    val cleanCode = sanitizeCustomRoomCode(rawCode)
    if (cleanCode.length !in 4..8) {
      return@runCatching null
    }
    val docRef = db.collection("custom_games").document(cleanCode)
    try {
      val snap = docRef.get().await()
      markSnapshotSuccess()
      if (snap.exists()) snap.toCloudCustomGameRoomSafe() else null
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.GET, docRef.path)
      }
      throw e
    }
  }

  suspend fun deleteCustomGameRoom(instanceId: String, requesterUid: String): Boolean {
    val cleanInst = instanceId.trim()
    if (cleanInst.isBlank()) return false
    val uid = requesterUid.trim().ifBlank { runCatching { requireUserId() }.getOrDefault("") }
    val derivedCode = sanitizeCustomRoomCode(cleanInst.substringAfterLast('_'))
    val targetDocId = if (derivedCode.length in 4..8) derivedCode else cleanInst
    val docRef = db.collection("custom_games").document(targetDocId)
    val softDeletePayload =
      mapOf(
        "visibility" to "deleted",
        "privateRoom" to true,
        "deletedAtMs" to System.currentTimeMillis(),
        "deletedByUid" to uid,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.delete().await()
      markHeartbeatSuccess()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (e: FirebaseFirestoreException) {
      // Fallback to soft-delete merge when hard delete is blocked by Firestore security rules
      try {
        docRef.set(softDeletePayload, SetOptions.merge()).await()
        markHeartbeatSuccess()
        true
      } catch (mergeErr: CancellationException) {
        throw mergeErr
      } catch (mergeErr: Exception) {
        if (isAuthenticatedNonGuest()) {
          markSyncError(mergeErr)
          handleFirestoreError(mergeErr, OperationType.WRITE, docRef.path)
        }
        false
      }
    } catch (e: Exception) {
      // Also attempt soft-delete merge if a security/permission exception was wrapped
      val isPermissionDenied =
        e.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true ||
          e.cause is FirebaseFirestoreException
      if (isPermissionDenied) {
        try {
          docRef.set(softDeletePayload, SetOptions.merge()).await()
          markHeartbeatSuccess()
          true
        } catch (mergeErr: CancellationException) {
          throw mergeErr
        } catch (mergeErr: Exception) {
          if (isAuthenticatedNonGuest()) {
            markSyncError(mergeErr)
            handleFirestoreError(mergeErr, OperationType.WRITE, docRef.path)
          }
          false
        }
      } else {
        if (isAuthenticatedNonGuest()) {
          markSyncError(e)
          handleFirestoreError(e, OperationType.DELETE, docRef.path)
        }
        false
      }
    }
  }

  suspend fun saveCloudRsiGateMode(mode: RsiTelemetryMode): Boolean {
    if (!isAuthenticatedNonGuest()) return false
    val fs = firestore ?: return false
    val uid = auth.currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) return false
    val payload =
      mapOf(
        "mode" to mode.name,
        "updatedByUid" to uid,
        "updatedAtMs" to System.currentTimeMillis(),
      )
    return try {
      fs.collection("global_state")
        .document("rsi_telemetry_config")
        .set(payload)
        .await()
      markHeartbeatSuccess()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  suspend fun fetchCloudRsiGateMode(): RsiTelemetryMode? {
    val fs = firestore ?: return null
    return try {
      val snap =
        fs.collection("global_state")
          .document("rsi_telemetry_config")
          .get()
          .await()
      if (!snap.exists()) return null
      val rawMode = snap.getString("mode")?.trim()?.uppercase(Locale.US).orEmpty()
      if (rawMode.isEmpty()) return null
      runCatching { RsiTelemetryMode.valueOf(rawMode) }.getOrNull()
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      null
    }
  }

  companion object {
    internal fun buildSortableEventDocId(
      prefix: String,
      timestampMs: Long,
      salt: String = "",
    ): String {
      val cleanPrefix = prefix.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "").ifEmpty { "evt" }
      val paddedTs = timestampMs.coerceAtLeast(0L).toString().padStart(13, '0')
      val cleanSalt = salt.trim().replace(Regex("[^a-zA-Z0-9_-]"), "").take(16)
      val rand = (100..999).random()
      return if (cleanSalt.isNotEmpty()) "${cleanPrefix}_${paddedTs}_${cleanSalt}_${rand}"
      else "${cleanPrefix}_${paddedTs}_${rand}"
    }
  }
}

data class RiftTelemetryUploadResult(
  val ok: Boolean,
  val quotaPause: Boolean,
  val detail: String,
)

object RiftTelemetryUploader {
  suspend fun uploadSessionToGoogleDriveDetailed(
    uid: String,
    payloadJson: String,
    webhookUrl: String = com.example.BuildConfig.RIFT_TELEMETRY_WEBHOOK_URL,
    token: String = com.example.BuildConfig.RIFT_TELEMETRY_TOKEN,
  ): RiftTelemetryUploadResult =
    withContext(Dispatchers.IO) {
      val cleanUrl = webhookUrl.trim()
      val cleanToken = token.trim()
      val cleanPayload = payloadJson.trim()
      if (cleanUrl.isBlank()) {
        return@withContext RiftTelemetryUploadResult(ok = false, quotaPause = false, detail = "NO WEBHOOK URL")
      }
      if (cleanToken.isBlank()) {
        return@withContext RiftTelemetryUploadResult(ok = false, quotaPause = false, detail = "NO SECRET TOKEN")
      }
      if (cleanPayload.isBlank()) {
        return@withContext RiftTelemetryUploadResult(ok = false, quotaPause = false, detail = "EMPTY PAYLOAD")
      }
      var postConn: HttpURLConnection? = null
      var followConn: HttpURLConnection? = null
      try {
        val body =
          JSONObject()
            .apply {
              put("token", cleanToken)
              put("uid", uid.trim().take(64))
              put("payload", cleanPayload)
            }
            .toString()

        postConn =
          (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 7000
            readTimeout = 9000
            instanceFollowRedirects = false
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
          }
        OutputStreamWriter(postConn.outputStream, Charsets.UTF_8).use { writer ->
          writer.write(body)
          writer.flush()
        }

        val initialCode = postConn.responseCode
        val finalCode: Int
        val responseBody: String
        if (initialCode in listOf(301, 302, 303, 307, 308)) {
          val location = postConn.getHeaderField("Location")?.trim().orEmpty()
          postConn.disconnect()
          postConn = null
          if (location.isBlank()) {
            return@withContext RiftTelemetryUploadResult(
              ok = false,
              quotaPause = false,
              detail = "HTTP $initialCode (CHECK SCRIPT ACCESS)",
            )
          }
          followConn =
            (URL(location).openConnection() as HttpURLConnection).apply {
              requestMethod = "GET"
              connectTimeout = 7000
              readTimeout = 9000
              instanceFollowRedirects = true
              setRequestProperty("Accept", "application/json")
            }
          finalCode = followConn.responseCode
          responseBody = readResponseBodySafe(followConn, finalCode)
        } else {
          finalCode = initialCode
          responseBody = readResponseBodySafe(postConn, initialCode)
        }

        if (finalCode == 429 || finalCode == 503) {
          return@withContext RiftTelemetryUploadResult(
            ok = false,
            quotaPause = true,
            detail = "HTTP $finalCode DRIVE QUOTA",
          )
        }
        val parsed = runCatching { JSONObject(responseBody) }.getOrNull()
        if (parsed != null) {
          if (parsed.optBoolean("quotaPause", false)) {
            val err = parsed.optString("error", "DRIVE QUOTA").trim().ifEmpty { "DRIVE QUOTA" }
            return@withContext RiftTelemetryUploadResult(
              ok = false,
              quotaPause = true,
              detail = "ERR: ${err.uppercase(Locale.US).take(42)}",
            )
          }
          if (parsed.optBoolean("ok", false)) {
            val modeLabel = parsed.optString("mode", "saved").trim().ifEmpty { "saved" }.uppercase(Locale.US)
            return@withContext RiftTelemetryUploadResult(
              ok = true,
              quotaPause = false,
              detail = "OK ($modeLabel)",
            )
          }
          val err = parsed.optString("error", "").trim()
          if (err.isNotEmpty()) {
            val looksQuota = err.lowercase(Locale.US).let { it.contains("quota") || it.contains("rate") || it.contains("exceeded") }
            return@withContext RiftTelemetryUploadResult(
              ok = false,
              quotaPause = looksQuota,
              detail = "ERR: ${err.uppercase(Locale.US).take(42)}",
            )
          }
        }
        val lower = responseBody.lowercase(Locale.US)
        val looksLikeQuota =
          lower.contains("quota") ||
            lower.contains("rate limit") ||
            lower.contains("too many times") ||
            lower.contains("exceeded")
        if (looksLikeQuota) {
          return@withContext RiftTelemetryUploadResult(
            ok = false,
            quotaPause = true,
            detail = "DRIVE QUOTA EXCEEDED",
          )
        }
        RiftTelemetryUploadResult(
          ok = false,
          quotaPause = false,
          detail = "HTTP $finalCode (CHECK SCRIPT ACCESS)",
        )
      } catch (e: CancellationException) {
        throw e
      } catch (ex: Throwable) {
        val exName = ex.javaClass.simpleName.ifBlank { "ERROR" }.uppercase(Locale.US)
        RiftTelemetryUploadResult(
          ok = false,
          quotaPause = false,
          detail = "NET: $exName",
        )
      } finally {
        runCatching { postConn?.disconnect() }
        runCatching { followConn?.disconnect() }
      }
    }

  suspend fun uploadSessionToGoogleDrive(
    uid: String,
    payloadJson: String,
    webhookUrl: String = com.example.BuildConfig.RIFT_TELEMETRY_WEBHOOK_URL,
    token: String = com.example.BuildConfig.RIFT_TELEMETRY_TOKEN,
  ): Pair<Boolean, Boolean> {
    val res = uploadSessionToGoogleDriveDetailed(uid, payloadJson, webhookUrl, token)
    return res.ok to res.quotaPause
  }

  private fun readResponseBodySafe(conn: HttpURLConnection, code: Int): String {
    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
    if (stream == null) return ""
    return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
      val sb = StringBuilder()
      var line = reader.readLine()
      while (line != null && sb.length < 16_384) {
        sb.append(line)
        line = reader.readLine()
      }
      sb.toString()
    }
  }
}

```

### FILE: app/src/main/java/com/example/data/RiftUpdateManager.kt
```
package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.example.BuildConfig
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class RiftAvailableUpdate(
  val versionLabel: String,
  val headline: String,
  val downloadUrl: String,
  val isPlayStoreInstall: Boolean,
  val isPlayUpdateDownloaded: Boolean = false,
)

object RiftUpdateManager {
  const val GITHUB_LATEST_RELEASE_API = "https://api.github.com/repos/GratzDude/RIFT/releases/latest"
  const val GITHUB_RELEASES_WEB_URL = "https://github.com/GratzDude/RIFT/releases/latest"

  fun isHeadlessOrTestRuntime(): Boolean {
    return Build.FINGERPRINT.equals("robolectric", ignoreCase = true) ||
      System.getProperty("robolectric.offline") == "true"
  }

  fun isInstalledFromGooglePlay(context: Context): Boolean {
    return runCatching {
      val installer =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
          context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
          @Suppress("DEPRECATION")
          context.packageManager.getInstallerPackageName(context.packageName)
        }
      installer == "com.android.vending"
    }.getOrDefault(false)
  }

  suspend fun checkAndPromptPlayStoreUpdate(
    appUpdateManager: AppUpdateManager,
    launcher: ActivityResultLauncher<IntentSenderRequest>?,
    autoLaunchPrompt: Boolean,
  ): Pair<RiftAvailableUpdate?, String> {
    return try {
      val info = appUpdateManager.appUpdateInfo.await()
      when {
        info.installStatus() == InstallStatus.DOWNLOADED -> {
          val update =
            RiftAvailableUpdate(
              versionLabel = "Play Store Build #${info.availableVersionCode()}",
              headline = "Update downloaded from Google Play. Restart RIFT to finish installing.",
              downloadUrl = "",
              isPlayStoreInstall = true,
              isPlayUpdateDownloaded = true,
            )
          update to "PLAY UPDATE READY TO INSTALL"
        }
        info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE ||
          info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
          val updateType =
            when {
              info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
              info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
              else -> null
            }
          if (autoLaunchPrompt && launcher != null && updateType != null) {
            runCatching {
              appUpdateManager.startUpdateFlowForResult(
                info,
                launcher,
                AppUpdateOptions.newBuilder(updateType).build(),
              )
            }
          }
          val update =
            RiftAvailableUpdate(
              versionLabel = "Play Store Build #${info.availableVersionCode()}",
              headline = "A newer RIFT build is available on Google Play.",
              downloadUrl = "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}",
              isPlayStoreInstall = true,
              isPlayUpdateDownloaded = false,
            )
          update to "UPDATE AVAILABLE ON GOOGLE PLAY"
        }
        else -> {
          null to "v${BuildConfig.VERSION_NAME} UP TO DATE (GOOGLE PLAY)"
        }
      }
    } catch (_: Exception) {
      null to "v${BuildConfig.VERSION_NAME} UP TO DATE"
    }
  }

  suspend fun checkDirectReleaseUpdate(
    currentVersionCode: Int = BuildConfig.VERSION_CODE,
    currentVersionName: String = BuildConfig.VERSION_NAME,
  ): Pair<RiftAvailableUpdate?, String> =
    withContext(Dispatchers.IO) {
      if (isHeadlessOrTestRuntime()) {
        return@withContext null to "v$currentVersionName UP TO DATE"
      }
      var conn: HttpURLConnection? = null
      try {
        val url = URL(GITHUB_LATEST_RELEASE_API)
        conn =
          (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5500
            readTimeout = 5500
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "RIFT-Android/${BuildConfig.VERSION_NAME}")
          }
        val code = conn.responseCode
        if (code !in 200..299) {
          return@withContext null to "v$currentVersionName UP TO DATE"
        }
        val rawBody = conn.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(rawBody)
        if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) {
          return@withContext null to "v$currentVersionName UP TO DATE"
        }
        val tagName = json.optString("tag_name", "").trim()
        val releaseTitle = json.optString("name", "").trim()
        val htmlUrl = json.optString("html_url", GITHUB_RELEASES_WEB_URL).ifBlank { GITHUB_RELEASES_WEB_URL }
        var apkDownloadUrl = ""
        val assets = json.optJSONArray("assets")
        if (assets != null) {
          for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val assetName = asset.optString("name", "").lowercase(Locale.US)
            val dl = asset.optString("browser_download_url", "").trim()
            if (dl.isNotEmpty() && assetName.endsWith(".apk")) {
              apkDownloadUrl = dl
              break
            }
          }
        }
        val targetUrl = apkDownloadUrl.ifEmpty { htmlUrl }
        val isNewer =
          isRemoteReleaseNewer(
            tagName = tagName,
            releaseTitle = releaseTitle,
            currentVersionCode = currentVersionCode,
            currentVersionName = currentVersionName,
          )
        if (isNewer) {
          val displayTag =
            when {
              tagName.isNotEmpty() -> tagName
              releaseTitle.isNotEmpty() -> releaseTitle.take(28)
              else -> "Latest Release"
            }
          val summary =
            releaseTitle
              .takeIf { it.isNotEmpty() && !it.equals(tagName, ignoreCase = true) }
              ?.take(72)
              ?: "New RIFT build ($displayTag) is ready to download."
          RiftAvailableUpdate(
            versionLabel = displayTag,
            headline = summary,
            downloadUrl = targetUrl,
            isPlayStoreInstall = false,
            isPlayUpdateDownloaded = false,
          ) to "NEW BUILD $displayTag AVAILABLE"
        } else {
          null to "v$currentVersionName UP TO DATE"
        }
      } catch (_: Exception) {
        null to "v$currentVersionName UP TO DATE"
      } finally {
        runCatching { conn?.disconnect() }
      }
    }

  internal fun isRemoteReleaseNewer(
    tagName: String,
    releaseTitle: String,
    currentVersionCode: Int,
    currentVersionName: String,
  ): Boolean {
    val combined = "$tagName $releaseTitle"
    // 1. Check explicit build number if present (e.g. "build 93", "build #93", "b93")
    val buildMatch = Regex("""(?i)\bbuild\s*#?\s*(\d+)\b""").find(combined)
    if (buildMatch != null) {
      val remoteBuild = buildMatch.groupValues[1].toIntOrNull()
      if (remoteBuild != null && remoteBuild != currentVersionCode) {
        return remoteBuild > currentVersionCode
      }
    }
    // 2. Compare semantic version tuple (e.g. "v1.0.93" vs "1.0.92")
    val remoteNums = extractSemverParts(tagName).ifEmpty { extractSemverParts(releaseTitle) }
    val localNums = extractSemverParts(currentVersionName)
    if (remoteNums.isNotEmpty() && localNums.isNotEmpty()) {
      val maxLen = maxOf(remoteNums.size, localNums.size)
      for (i in 0 until maxLen) {
        val r = remoteNums.getOrElse(i) { 0 }
        val l = localNums.getOrElse(i) { 0 }
        if (r != l) return r > l
      }
      return false
    }
    // 3. Single integer tag fallback (e.g. "v93")
    val singleNum = tagName.trimStart('v', 'V', '#').toIntOrNull()
    if (singleNum != null) {
      return singleNum > currentVersionCode
    }
    return false
  }

  private fun extractSemverParts(raw: String): List<Int> {
    val match = Regex("""(\d+)\.(\d+)(?:\.(\d+))?""").find(raw) ?: return emptyList()
    return match.groupValues.drop(1).filter { it.isNotEmpty() }.mapNotNull { it.toIntOrNull() }
  }

  fun openExternalUpdateUrl(context: Context, url: String) {
    if (url.isBlank()) return
    runCatching {
      val intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
    }
  }
}

```

### FILE: app/src/main/java/com/example/data/UgcModeration.kt
```
package com.example.data

import java.util.Locale

/**
 * Lightweight on-device UGC moderation helper for pilot callsigns, Syndicate metadata,
 * Armada tags, and Syndicate Comms chat messages.
 */
object UgcModeration {
  private val BLOCKED_WORDS =
    listOf(
      "fuck",
      "shit",
      "bitch",
      "asshole",
      "bastard",
      "cunt",
      "dickhead",
      "motherfucker",
      "nigger",
      "nigga",
      "faggot",
      "retard",
      "slut",
      "whore",
      "nazi",
      "hitler",
      "kys",
    )

  private val WHOLE_WORD_REGEX =
    Regex(
      "\\b(${BLOCKED_WORDS.joinToString("|") { Regex.escape(it) }})\\b",
      RegexOption.IGNORE_CASE,
    )

  private val COMPACT_TOKEN_REGEX =
    Regex(
      "(${BLOCKED_WORDS.filter { it.length >= 4 }.joinToString("|") { Regex.escape(it) }})",
      RegexOption.IGNORE_CASE,
    )

  fun containsProfanity(raw: String): Boolean {
    if (raw.isBlank()) return false
    if (WHOLE_WORD_REGEX.containsMatchIn(raw)) return true
    val stripped = raw.lowercase(Locale.US).replace(Regex("[^a-z]"), "")
    return BLOCKED_WORDS.any { word ->
      word.length >= 4 && stripped.contains(word)
    }
  }

  fun sanitizeUgcText(raw: String): String {
    if (raw.isBlank()) return raw
    var cleaned = WHOLE_WORD_REGEX.replace(raw) { match -> "*".repeat(match.value.length.coerceAtLeast(3)) }
    if (containsProfanity(cleaned)) {
      cleaned = COMPACT_TOKEN_REGEX.replace(cleaned) { match -> "*".repeat(match.value.length.coerceAtLeast(3)) }
    }
    return cleaned
  }

  fun sanitizeIdentifier(raw: String, fallback: String): String {
    if (raw.isBlank() || containsProfanity(raw)) return fallback
    return raw
  }
}

```

### FILE: app/src/main/res/drawable/ic_launcher_background.xml
```
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#03060B" />
</shape>

```

### FILE: app/src/main/res/drawable/ic_launcher_foreground.xml
```
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:width="66dp"
        android:height="66dp"
        android:drawable="@drawable/ic_rift_winged_crest_icon"
        android:gravity="center" />
</layer-list>

```

### FILE: app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
```
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>

```

### FILE: app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml
```
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>

```

### FILE: app/src/main/res/values/colors.xml
```
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="purple_200">#FFBB86FC</color>
    <color name="purple_500">#FF6200EE</color>
    <color name="purple_700">#FF3700B3</color>
    <color name="teal_200">#FF03DAC5</color>
    <color name="teal_700">#FF018786</color>
    <color name="black">#FF000000</color>
    <color name="white">#FFFFFFFF</color>
    <color name="nexus_boot_bg">#FF060D1A</color>
</resources>

```

### FILE: app/src/main/res/values/firebase_applet_config.xml
```
<?xml version="1.0" encoding="utf-8" standalone="no"?>
<resources>
    <string name="firestore_database_id" translatable="false">ai-studio-android-e89169ef-97d3-4e29-8d52-8ef180c62ff3</string>
    <string name="recaptcha_site_key" translatable="false">6Lcfki0uAAAAAGP0uNhvaj2kiVYfainwEuUWkx3D</string>
</resources>
```

### FILE: app/src/main/res/values/strings.xml
```
<resources>
    <string name="app_name">RIFT</string>
    <string name="auth_title">RIFT</string>
    <string name="auth_subtitle">Fast-Paced Competitive 2.5D Space Dogfighter</string>
    <string name="auth_tagline_two">Master the Rifts. Build Your Resonance. Rule the Sector.</string>
    <string name="sign_in_with_google">SIGN IN WITH GOOGLE (SWORN PILOT)</string>
    <string name="enter_as_drifter">PLAY AS DRIFTER (OFFLINE OR QUICK SESSION)</string>
    <string name="signing_in">Connecting to RIFT…</string>
    <string name="auth_feature_physics">8 Distinct Ships • Fair Balanced Loadouts From Day One</string>
    <string name="auth_feature_ships">100-Point Parity • Modular Rift Frame • Normal-Lit 2.5D Hulls</string>
    <string name="auth_feature_cloud">Cloud Save • Syndicates • Live Sector Overwatch</string>
    <string name="sign_out">Sign Out</string>
    <string name="nexus_orb_content_desc">Open Rift Hub &amp; Live Overwatch</string>
    <string name="nexus_console_title">RIFT HUB // LIVE OVERWATCH</string>
    <string name="nexus_input_placeholder">Ask Rift AI anything (ship builds, Gravity Rifts, Rift Station…)</string>
    <string name="nexus_transmit">TRANSMIT</string>
    <string name="nexus_clear">CLEAR</string>
    <string name="nexus_close">CLOSE</string>
    <string name="nexus_retry">RETRY</string>
</resources>

```

### FILE: app/src/main/res/values/themes.xml
```
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.MyApplication" parent="android:Theme.DeviceDefault.NoActionBar">
        <item name="android:windowBackground">@color/nexus_boot_bg</item>
    </style>
</resources>

```

### FILE: app/src/main/res/xml/backup_rules.xml
```
<?xml version="1.0" encoding="utf-8"?><!--
   Sample backup rules file; uncomment and customize as necessary.
   See https://developer.android.com/guide/topics/data/autobackup
   for details.
   Note: This file is ignored for devices older than API 31
   See https://developer.android.com/about/versions/12/backup-restore
-->
<full-backup-content>
    <!--
   <include domain="sharedpref" path="."/>
   <exclude domain="sharedpref" path="device.xml"/>
-->
</full-backup-content>

```

### FILE: app/src/main/res/xml/data_extraction_rules.xml
```
<?xml version="1.0" encoding="utf-8"?><!--
   Sample data extraction rules file; uncomment and customize as necessary.
   See https://developer.android.com/about/versions/12/backup-restore#xml-changes
   for details.
-->
<data-extraction-rules>
    <cloud-backup>
        <!-- TODO: Use <include> and <exclude> to control what is backed up.
        <include .../>
        <exclude .../>
        -->
    </cloud-backup>
    <!--
    <device-transfer>
        <include .../>
        <exclude .../>
    </device-transfer>
    -->
</data-extraction-rules>

```

### FILE: app/src/test/java/com/example/ExampleRobolectricTest.kt
```
package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import com.example.engine.RiftSpriteBaker
import com.example.engine.RiftVisualForgeState
import com.example.engine.SpaceObstacleStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("RIFT", appName)
  }

  @Test
  fun `build103 custom 5pct scale adjusters survival spreadsheet and gaussian splat state work`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.LocalPilotPrefs(context)
    prefs.recordCompletedShipLife(
      record =
        com.example.data.CompletedShipLifeRecord(
          shipId = 1,
          shipName = "VIPER",
          aliveDurationSec = 42.5f,
          isLocalPilot = true,
          isHuman = true,
          modeId = "CUSTOM_RIFT",
          isCustomGame = true,
          damageTakenScalePct = 65,
          weaponFluxCostScalePct = 40,
          endReason = "ELIMINATED",
        ),
      uid = "test_u103",
    )
    val summary = prefs.getPilotSurvivalTelemetrySummary("test_u103")
    assertTrue(summary.perShip.first { it.shipId == 1 }.completedLives >= 1)
    val html = prefs.exportSurvivalTelemetryHtmlSpreadsheet("PILOT103", 120, "test_u103")
    assertTrue(html.contains("VIPER") && html.contains("applyFilters"))

    val customCfg =
      com.example.engine.CustomGameConfig(
        instanceId = "pub_test103",
        title = "TEST CUSTOM RIFT",
        hostCallsign = "PILOT103",
        baseMode = com.example.engine.RankedGameMode.SECTOR_CONVERGENCE,
        damageTakenScalePct = 65,
        weaponFluxCostScalePct = 40,
      )
    assertEquals(65, customCfg.damageTakenScalePct)
    assertEquals(40, customCfg.weaponFluxCostScalePct)

    val splatRecipe =
      com.example.engine.VisualElementRecipe.defaultFor(com.example.engine.ForgeElementTarget.RIFT_PLASMA)
        .copy(splatSoftness = 1.35f, splatRadiusMult = 1.25f)
    assertEquals(1.35f, splatRecipe.splatSoftness, 0.01f)
    RiftVisualForgeState.resetAllVisualTargetsToDefault()
  }

  @Test
  fun `riftSpriteBaker and AuthSafeHarborRadarShowcase assets initialize and render without ExceptionInInitializerError`() {
    assertTrue(RiftVisualForgeState.visualRevision >= 0)
    assertTrue(RiftSpriteBaker.customShip9Version >= 1)
    assertNotNull(RiftSpriteBaker.safeZoneStationBitmap)
    assertNotNull(RiftSpriteBaker.supplyPodFrameBitmap)
    assertNotNull(RiftSpriteBaker.fluxIconBitmap)
    assertNotNull(RiftSpriteBaker.resonanceIconBitmap)
    assertNotNull(RiftSpriteBaker.riftShardIconBitmap)
    assertNotNull(RiftSpriteBaker.getRiftAnomalyIconBitmap("plasma_rift"))
    assertNotNull(RiftSpriteBaker.getRiftAnomalyIconBitmap("repulsor_rift"))
    assertNotNull(RiftSpriteBaker.getRiftAnomalyIconBitmap("gravity_rift"))
    assertNotNull(RiftSpriteBaker.getRiftAnomalyIconBitmap("phase_rift"))
    assertNotNull(RiftSpriteBaker.getRiftAnomalyIconBitmap("unstable_rift"))

    for (shipId in 1..10) {
      assertNotNull(RiftSpriteBaker.getShipSprite(shipId, isAllied = true, isHitFlashing = false))
      assertNotNull(RiftSpriteBaker.getShipSprite(shipId, isAllied = false, isHitFlashing = false))
    }

    assertNotNull(RiftSpriteBaker.getSpaceObstacleBitmap(SpaceObstacleStyle.ORBITAL_STATION, 0))
    assertNotNull(RiftSpriteBaker.getNexusHubModuleEmblemBitmap("HANGAR_DECK", activeShipId = 1))
    for (iconKey in listOf("RESONANCE", "SUBSPACE_COMMS", "ACTIVE_RIFTS", "SHARD_STORE")) {
      val iconBmp = RiftSpriteBaker.getBrawl3dMenuIconBitmap(iconKey)
      assertNotNull(iconBmp)
      assertTrue("Expected positive dimensions for $iconKey", iconBmp.width > 0 && iconBmp.height > 0)
    }

    // Exercise the exact Safe-Harbor Holo-Ring & Playfield Rift Canvas calls used by AuthScreen & Arena
    val testBmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
    val testCanvas = Canvas(testBmp)
    RiftSpriteBaker.drawSafeZoneStationHoloRing(
      c = testCanvas,
      cx = 64f,
      cy = 64f,
      stationRadius = 48f,
      timeSec = 1.25f,
      isLockedOut = false,
      alphaScale = 1f,
    )
    RiftSpriteBaker.drawUnstableMergedRiftOnCanvas(
      canvas = testCanvas,
      cx = 64f,
      cy = 64f,
      r = 36f,
      spinAngle = 0.5f,
      pulsePhase = 0.4f,
    )
  }
}

```

### FILE: app/src/test/java/com/example/ExampleUnitTest.kt
```
package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }
}

```

### FILE: app/src/test/java/com/example/RiftAuditConsistencyTest.kt
```
package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.LocalPilotPrefs
import com.example.data.RiftRepository
import com.example.data.UgcModeration
import com.example.engine.AnomalyType
import com.example.engine.CustomShipLoadoutSlot
import com.example.engine.RankedGameMode
import com.example.engine.RiftArenaView
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftCodex
import com.example.engine.RiftGameEngine
import com.example.engine.RiftNexusKnowledge
import com.example.engine.RiftSoundSynthesizer
import com.example.engine.RiftSpriteBaker
import com.example.engine.SpatialAnomalyEntity
import com.example.engine.WallRect
import kotlin.math.hypot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RiftAuditConsistencyTest {

  private lateinit var context: Context
  private lateinit var engine: RiftGameEngine

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    RiftCalibrationState.resetAll(context = null, engine = null)
    engine = RiftGameEngine(sfx = RiftSoundSynthesizer())
    engine.rebuildRosterForMode("FFA")
    engine.hasJoinedMatch = true
    engine.isInLobbyStaging = false
    engine.anomalies.clear()
    engine.walls.clear()
  }

  @After
  fun tearDown() {
    RiftCalibrationState.resetAll(context = null, engine = null)
  }

  @Test
  fun `zero friction coasting persists when left stick is released and only brakes via manual button`() {
    engine.switchLocalPlayerShip(1, forceFromHangar = true)
    val player = engine.localPlayer
    player.x = 2000f
    player.y = 2000f
    player.vx = 420f
    player.vy = -160f

    // Ensure no stick drag and no manual brake: velocity must NOT decay over multiple updates
    engine.leftStickActive = false
    engine.leftStickMag = 0f
    repeat(10) { engine.stepSimulation(0.016f) }
    assertFalse(engine.autoBraking)
    assertEquals(420f, player.vx, 1.0f)
    assertEquals(-160f, player.vy, 1.0f)

    // Engaging manual [BRAKE] slows velocity down cleanly
    engine.engageManualBrake()
    assertTrue(engine.autoBraking)
    repeat(15) { engine.stepSimulation(0.016f) }
    assertTrue(hypot(player.vx, player.vy) < hypot(420f, -160f) * 0.7f)
  }

  @Test
  fun `viper phase dash cancels brake raises speed cap and primes overcharge`() {
    engine.switchLocalPlayerShip(1, forceFromHangar = true)
    val player = engine.localPlayer
    player.x = 2200f
    player.y = 2200f
    player.vx = 250f
    player.vy = 0f
    player.angle = 0f
    player.bombTimer = 0f
    player.flux = player.maxFlux
    engine.engageManualBrake()
    assertTrue(engine.autoBraking)

    engine.fireSecondaryBomb(player, 0f)

    assertFalse(engine.autoBraking)
    assertTrue(player.phaseDashTimer > 0.30f)
    assertTrue(player.phaseShieldTimer > 0.50f)
    assertTrue(player.sniperOverchargeReady)
    val speedAfter = hypot(player.vx, player.vy)
    assertTrue("Phase Dash speed should exceed normal topSpeed", speedAfter > player.spec.topSpeed)

    // Advance physics a few frames while Phase Dash window is active: burst speed must not be clamped to topSpeed
    repeat(5) { engine.stepSimulation(0.016f) }
    assertTrue(hypot(player.vx, player.vy) > player.spec.topSpeed)
  }

  @Test
  fun `disruptor cloak and zero-flux decloak emp work on button tap and primary fire pull`() {
    engine.anomalies.clear()
    engine.switchLocalPlayerShip(6, forceFromHangar = true)
    val player = engine.localPlayer
    player.x = 2000f
    player.y = 2000f
    player.flux = 400f
    assertFalse(player.isCloaked)

    // Enemy within 220px radius
    val enemy = engine.ships.first { !it.isLocalPlayer }
    engine.ships.retainAll { it === player || it === enemy }
    enemy.respawnTimer = 0f
    enemy.x = 2120f
    enemy.y = 2000f
    enemy.flux = enemy.maxFlux
    val enemyStartFlux = enemy.flux

    // Tap to cloak
    engine.fireSecondaryBomb(player, 0f)
    assertTrue(player.isCloaked)

    // Drop Flux below 350 (above 150 floor) and pull Primary Fire trigger -> must still detonate EMP at 0 Flux cost
    player.flux = 240f
    player.gunTimer = 0f
    val shockwavesBefore = engine.shockwaves.size
    engine.firePrimaryGun(player)

    assertFalse(player.isCloaked)
    // Only primary gun cost is deducted; EMP Pulse itself costs 0 Flux
    assertEquals(240f - player.spec.primaryCost, player.flux, 0.5f)
    assertTrue(engine.shockwaves.size > shockwavesBefore)
    assertTrue("Enemy Flux should drop by 25% Max Flux", enemy.flux < enemyStartFlux)
    assertTrue("Enemy should receive 2.0s EMP recharge lock", enemy.empTimer >= 1.9f)
  }

  @Test
  fun `disruptor 150 flux safety floor breaks cloak without firing emp`() {
    engine.anomalies.clear()
    engine.switchLocalPlayerShip(6, forceFromHangar = true)
    val player = engine.localPlayer
    player.x = 2000f
    player.y = 2000f
    player.isCloaked = true
    player.flux = 152f

    // Isolate target enemy from unrelated AI combat and set Flux below max to verify recharge stays intact
    val enemy = engine.ships.first { !it.isLocalPlayer }
    engine.ships.retainAll { it === player || it === enemy }
    enemy.respawnTimer = 0f
    enemy.x = 2100f
    enemy.y = 2000f
    enemy.empTimer = 0f
    enemy.gunTimer = 5f
    enemy.bombTimer = 5f
    enemy.flux = enemy.maxFlux * 0.5f
    val enemyStartFlux = enemy.flux

    // Tick enough 36 Flux/s cloak drain (3.6 Flux over 0.10s) to cross <= 150 Flux threshold
    engine.stepSimulation(0.10f)
    assertFalse(player.isCloaked)
    assertTrue("Forced uncloak must not drain enemy Flux with EMP", enemy.flux >= enemyStartFlux)
    assertTrue("Forced uncloak must not apply EMP recharge lock", enemy.empTimer <= 0.01f)
  }

  @Test
  fun `dynamic buff cap scales by mode override`() {
    RiftCalibrationState.buffTargetCountOverride = null
    RiftCalibrationState.buffModeOverride = "3V3"
    assertEquals(12, engine.getEffectiveBuffCap())
    RiftCalibrationState.buffModeOverride = "5V5"
    assertEquals(10, engine.getEffectiveBuffCap())
    RiftCalibrationState.buffModeOverride = "10V10"
    assertEquals(20, engine.getEffectiveBuffCap())
    RiftCalibrationState.buffModeOverride = "FFA"
    assertEquals(40, engine.getEffectiveBuffCap())
  }

  @Test
  fun `phase rift pair warps aim bounce raycast trajectories between Node A and Node B`() {
    engine.walls.clear()
    engine.walls.add(WallRect(0f, 0f, 8000f, 16f))
    engine.anomalies.clear()
    val nodeA =
      SpatialAnomalyEntity(
        id = "anom_test_a",
        type = AnomalyType.PHASE_RIFT_A,
        x = 2250f,
        y = 2000f,
        physicalRadius = 180f,
        partnerId = "anom_test_b",
      )
    val nodeB =
      SpatialAnomalyEntity(
        id = "anom_test_b",
        type = AnomalyType.PHASE_RIFT_B,
        x = 6000f,
        y = 5500f,
        physicalRadius = 180f,
        partnerId = "anom_test_a",
      )
    engine.anomalies.add(nodeA)
    engine.anomalies.add(nodeB)

    val player = engine.localPlayer
    player.x = 2000f
    player.y = 2000f
    val pts = engine.computeBounceTrajectory(player, angle = 0f, maxBounces = 2, segmentMaxLen = 540f)

    assertTrue(pts.any { it.isWarp && !it.isBounce })
    assertTrue(pts.any { it.isWarp && it.isBounce && it.x == 6000f && it.y == 5500f })
    assertTrue(pts.last().x > 6100f)
  }

  @Test
  fun `ship names codex and ugc moderation adhere to clean rift rules`() {
    val allShips = RiftCodex.getAllTenShips()
    assertEquals(8, allShips.size)
    val legacyPrefix = Regex("^[0-9]+-")
    val forbiddenWords = listOf("Energy", "NRG", "Thor", "Wormhole", "Shotgun", "Missile", "Rocket", "Decoy", "Brick")

    for (s in allShips) {
      assertFalse("Ship ${s.name} must not have numeric prefix", legacyPrefix.containsMatchIn(s.name))
      for (bad in forbiddenWords) {
        assertFalse("Ship title contains $bad", s.primaryTitle.contains(bad, ignoreCase = true))
        assertFalse("Ship secondary contains $bad", s.secondaryTitle.contains(bad, ignoreCase = true))
      }
    }

    assertTrue(UgcModeration.containsProfanity("badshitname"))
    assertFalse(UgcModeration.containsProfanity("APEX_ACE"))
    val masked = UgcModeration.sanitizeUgcText("Good luck fuck that")
    assertFalse(masked.contains("fuck", ignoreCase = true))

    val prefs = LocalPilotPrefs(context)
    prefs.blockPilot("toxic_1")
    assertTrue("toxic_1" in prefs.getBlockedPilotUids())
    assertEquals(1, prefs.reportPilot("toxic_1", "TOXIC_PILOT", "Abusive Comms"))
  }

  @Test
  fun `eclipse ship 9 has 100 point parity and deploys two-way containment bubble`() {
    val eclipse = RiftCodex.getShipById(9)
    assertEquals("Eclipse", eclipse.name)
    assertEquals("INTERDICTOR_DOME", eclipse.bombType)
    assertEquals(320f, eclipse.bombCost, 0.1f)
    assertEquals(8.5f, eclipse.bombCooldown, 0.1f)
    assertEquals(6.0f, RiftCalibrationState.interdictorBubbleDuration, 0.1f)
    assertEquals(275f, RiftCalibrationState.interdictorBubbleRadius, 0.1f)
    assertEquals(
      100,
      eclipse.speedPts +
        eclipse.thrustPts +
        eclipse.turnPts +
        eclipse.maxFluxPts +
        eclipse.rechargePts +
        eclipse.primaryPts +
        eclipse.secondaryPts,
    )
    assertEquals(100, eclipse.totalAllocatedPoints)

    val riftFrame = RiftCodex.getShipById(10)
    assertEquals(10, riftFrame.id)

    engine.walls.clear()
    engine.anomalies.clear()
    engine.interdictorBubbles.clear()
    engine.switchLocalPlayerShip(9, forceFromHangar = true)
    val player = engine.localPlayer
    val enemy = engine.ships.first { !it.isLocalPlayer }
    engine.ships.retainAll { it === player || it === enemy }

    player.x = 2000f
    player.y = 2000f
    player.vx = 0f
    player.vy = 0f
    player.flux = player.maxFlux
    player.bombTimer = 0f

    // Deploy Eclipse Stasis Bubble at (2000, 2000)
    engine.fireSecondaryBomb(player, 0f)
    assertEquals(1, engine.interdictorBubbles.size)
    val bubble = engine.interdictorBubbles.first()
    assertEquals(275f, bubble.radius, 0.1f)
    assertEquals(6.0f, bubble.life, 0.1f)

    // 1. Inside ship attempting to cross outward beyond (radius - 36f = 239f) is clamped inside and reflected
    player.x = 2235f
    player.y = 2000f
    player.vx = 400f
    player.vy = 0f
    engine.stepSimulation(0.05f)
    val distInsideAfter = hypot(player.x - bubble.x, player.y - bubble.y)
    assertTrue("Ship inside dome must not escape perimeter", distInsideAfter <= bubble.radius - 35.5f)
    assertTrue("Ship velocity must reflect inward", player.vx < 0f)

    // 2. Outside ship attempting to enter inward within (radius + 36f = 311f) is clamped outside and reflected
    enemy.respawnTimer = 0f
    enemy.x = 2315f
    enemy.y = 2000f
    enemy.vx = -400f
    enemy.vy = 0f
    engine.stepSimulation(0.05f)
    val distOutsideAfter = hypot(enemy.x - bubble.x, enemy.y - bubble.y)
    assertTrue("Ship outside dome must not breach perimeter", distOutsideAfter >= bubble.radius + 35.5f)
    assertTrue("Outside ship velocity must reflect outward", enemy.vx > 0f)
  }

  @Test
  fun `flux core mode overcharges carrier and ejects at 1650 px per sec`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.FLUX_CORE)
    val player = engine.localPlayer
    engine.ships.retainAll { it === player }

    // Position player outside the Safe Zone right on top of the Flux Core Orb
    player.respawnTimer = 0f
    player.x = engine.fluxCoreOrb.x
    player.y = engine.fluxCoreOrb.y
    player.vx = 0f
    player.vy = 0f
    engine.fluxCoreOrb.pickupImmunitySec = 0f

    // Step simulation so player picks up the Flux Core Orb
    engine.stepSimulation(0.05f)
    assertEquals(player.id, engine.fluxCoreCarrierEntityId)
    assertEquals(1, engine.fluxCoreOrb.overchargeTier)

    // Advance holdDurationSec to 25.0s -> Tier 5 (up to Tier 10 at 50s)
    engine.fluxCoreOrb.holdDurationSec = 25.0f
    engine.stepSimulation(0.05f)
    assertEquals(5, engine.fluxCoreOrb.overchargeTier)

    engine.fluxCoreOrb.holdDurationSec = 52.0f
    engine.stepSimulation(0.05f)
    assertEquals(10, engine.fluxCoreOrb.overchargeTier)

    // Entering the Safe Zone ejects the Flux Core at 1650 px/s with a 30.0s deceleration timer
    player.x = engine.safeZone.centerX()
    player.y = engine.safeZone.centerY()
    engine.stepSimulation(0.01f)

    assertEquals("", engine.fluxCoreCarrierEntityId)
    assertEquals(-1, engine.fluxCoreOrb.carrierShipId)
    assertTrue("Eject deceleration timer must be ~30.0s", engine.fluxCoreOrb.ejectDecelTimerSec >= 29.9f)
    val ejectSpeed = hypot(engine.fluxCoreOrb.vx, engine.fluxCoreOrb.vy)
    assertEquals(1650f, ejectSpeed, 25f)
  }

  @Test
  fun `stasis breach captures eliminated ships and prisoner core breakout releases all prisoners`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.STASIS_BREACH, teamSizeBracket = 10)
    assertEquals(6000f, engine.westBrigGeneratorHp, 0.1f)
    assertEquals(6000f, engine.eastBrigGeneratorHp, 0.1f)

    val player = engine.localPlayer // freq = 0 (West Horizon)
    val eastVictim = engine.ships.first { it.freq == 1 }

    // Eliminate eastVictim outside the Safe Zone using a bullet from player
    eastVictim.respawnTimer = 0f
    eastVictim.wasInSafeZone = false
    eastVictim.inSafeZone = false
    eastVictim.phaseShieldTimer = 0f
    eastVictim.isInStasisBrig = false
    eastVictim.x = 2000f
    eastVictim.y = 2000f
    eastVictim.flux = 10f

    engine.bullets.clear()
    engine.bullets.add(
      com.example.engine.BulletEntity(
        ownerId = player.id,
        ownerCallsign = player.callsign,
        ownerSyndicateTag = player.syndicateTag,
        ownerArmadaName = player.armadaName,
        ownerIsHuman = true,
        freq = player.freq,
        x = 2000f,
        y = 2000f,
        vx = 0f,
        vy = 0f,
        damage = 250f,
        bouncesLeft = 0,
        life = 1.0f,
        color = 0xFF00F5D4.toInt(),
      )
    )
    engine.stepSimulation(0.02f)

    assertTrue("Eliminated ship in Stasis Breach must be captured in Stasis Vault", eastVictim.isInStasisBrig)

    // Detained pilot inside the West Stasis Vault destroys the 6,000f reactor core at 100% weapon damage
    engine.damageBrigReactorCore(targetBrigFreq = 0, attacker = eastVictim, rawDamage = 6000f)

    assertFalse("Destroyed Stasis Vault Reactor Core must release detained pilot", eastVictim.isInStasisBrig)
    assertEquals("Stasis Vault Reactor Core HP must reset to 6000f after breach", 6000f, engine.westBrigGeneratorHp, 0.1f)
  }

  @Test
  fun `rift control disables safe zone completely and ship lock applies strictly to skirmish and syndicate wars`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.RIFT_CONTROL, teamSizeBracket = 5)
    assertFalse("Rift Control must have no active Safe Zone", engine.hasActiveSafeZone())
    assertFalse("Center of arena must not count as Safe Zone in Rift Control", engine.isInsideSafeZone(4000f, 4000f))
    assertFalse("Rift Control must not lock ship selection", engine.doesModeLockShipSelection())

    assertTrue(engine.doesModeLockShipSelection(com.example.engine.RankedGameMode.RIFT_SKIRMISH))
    assertTrue(engine.doesModeLockShipSelection(com.example.engine.RankedGameMode.SYNDICATE_WARS))
    assertFalse(engine.doesModeLockShipSelection(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE))
    assertFalse(engine.doesModeLockShipSelection(com.example.engine.RankedGameMode.FLUX_CORE))
    assertFalse(engine.doesModeLockShipSelection(com.example.engine.RankedGameMode.STASIS_BREACH))

    engine.pilotLevel = 20
    assertEquals("Rift Frame must provide full 100 customization points", 100, engine.getCustomizationPointsTotal())
  }

  @Test
  fun `canQueueSyndicateWars enforces non guest syndicate membership and same syndicate armada`() {
    engine.localPlayer.syndicateTag = "GUEST"
    engine.activeArmadaSlots.clear()
    assertFalse("GUEST pilot must not be eligible for Syndicate Wars", engine.canQueueSyndicateWars().first)

    engine.localPlayer.syndicateTag = "KRN"
    engine.activeArmadaSlots.clear()
    engine.activeArmadaSlots.add(
      com.example.data.ArmadaMemberSlot(
        uid = "pilot_1",
        callsign = "PILOT_1",
        syndicateTag = "KRN",
        shipId = 1,
        isLeader = true,
      )
    )
    engine.activeArmadaSlots.add(
      com.example.data.ArmadaMemberSlot(
        uid = "pilot_2",
        callsign = "WINGMAN_KRN",
        syndicateTag = "KRN",
        shipId = 3,
        isLeader = false,
      )
    )
    assertTrue("Same-Syndicate Armada must be eligible for Syndicate Wars", engine.canQueueSyndicateWars().first)

    // Add a mixed-Syndicate wingman -> must reject
    engine.activeArmadaSlots.add(
      com.example.data.ArmadaMemberSlot(
        uid = "pilot_3",
        callsign = "RIVAL_ZEN",
        syndicateTag = "ZEN",
        shipId = 5,
        isLeader = false,
      )
    )
    assertFalse("Mixed-Syndicate Armada must not be eligible for Syndicate Wars", engine.canQueueSyndicateWars().first)
  }

  @Test
  fun `performMasterFreshStartWipe resets kills bounties armadas and syndicate tag back to GUEST`() {
    val prefs = LocalPilotPrefs(context)
    prefs.savePilotProgression(
      uid = "test_uid",
      xpFromBuffs = 5000L,
      xpFromDamage = 8000L,
      xpFromAccuracy = 4000L,
      xpFromBountyEarned = 6000L,
      xpFromBountyKilled = 7000L,
      riftShards = 4200L,
      highestMilestoneLevelClaimed = 15,
    )
    prefs.recordSyndicateWarOutcome(tag = "KRN", won = true, trophyDelta = 35)

    engine.allTimeKills = 42L
    engine.allTimeBountyPeak = 9500L
    engine.localPlayer.bounty = 1800
    engine.localPlayer.syndicateTag = "KRN"
    engine.activeArmadaName = "KRONOS STRIKE"

    engine.performMasterFreshStartWipe(localPrefs = prefs, uid = "test_uid")

    assertEquals(0L, engine.allTimeKills)
    assertEquals(100L, engine.allTimeBountyPeak)
    assertEquals(100, engine.localPlayer.bounty)
    assertEquals("GUEST", engine.localPlayer.syndicateTag)
    assertEquals("", engine.activeArmadaName)
    assertEquals(30L, engine.riftShards)
    assertEquals(0L, prefs.getAllTimeKills("test_uid"))
    assertEquals(
      com.example.data.RiftBillingManager.effectiveShardBalance(30L),
      prefs.getRiftShards("test_uid"),
    )
  }

  @Test
  fun `stage5 circular wall-less safe zone and anti-afk apply strictly to sector convergence and flux core`() {
    // Active in SECTOR_CONVERGENCE & FLUX_CORE
    engine.deployToRankedMode(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE)
    assertTrue(engine.hasActiveSafeZone())
    assertTrue(engine.isInsideSafeZone(engine.arenaCenterX, engine.arenaCenterY))
    assertTrue(
      "Safe Zone must be completely wall-less with zero PERMANENT_BARRIER obstacles",
      engine.walls.none { it.style == com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER },
    )

    engine.deployToRankedMode(com.example.engine.RankedGameMode.FLUX_CORE)
    assertTrue(engine.hasActiveSafeZone())
    assertTrue(engine.isInsideSafeZone(engine.arenaCenterX, engine.arenaCenterY))

    // Disabled in RIFT_CONTROL, STASIS_BREACH, RIFT_SKIRMISH, and SYNDICATE_WARS
    val noSafeModes =
      listOf(
        com.example.engine.RankedGameMode.RIFT_CONTROL,
        com.example.engine.RankedGameMode.STASIS_BREACH,
        com.example.engine.RankedGameMode.RIFT_SKIRMISH,
        com.example.engine.RankedGameMode.SYNDICATE_WARS,
      )
    for (mode in noSafeModes) {
      engine.deployToRankedMode(mode, teamSizeBracket = 5)
      assertFalse("Mode $mode must not have an active Safe Zone", engine.hasActiveSafeZone())
      assertFalse("Arena center must not be Safe Zone in $mode", engine.isInsideSafeZone(engine.arenaCenterX, engine.arenaCenterY))

      // Open-Space Anti-AFK must NEVER trigger outside SECTOR_CONVERGENCE / FLUX_CORE
      val p = engine.localPlayer
      p.respawnTimer = 0f
      p.x = 2200f
      p.y = 2200f
      p.vx = 0f
      p.vy = 0f
      p.playfieldIdleTimer = 25f
      engine.stepSimulation(0.10f)
      assertFalse("Anti-AFK drain must stay disabled in $mode", p.isIdleDraining)
      assertEquals(0f, p.playfieldIdleTimer, 0.01f)
    }
  }

  @Test
  fun `stage5 custom game standardizes 100 starting resonance pool and scales seeker and swarm drone speed by speedMult`() {
    engine.liveResonance = 1600 // Apex Archon (500 starting value in Ranked)
    engine.deployToRankedMode(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE)
    assertEquals(500, engine.localPlayer.bounty)

    val fastCustom =
      com.example.engine.CustomGameConfig(
        instanceId = "cust_spd_test",
        title = "HYPER SEEKER LAB",
        hostCallsign = "TESTER",
        baseMode = com.example.engine.RankedGameMode.SECTOR_CONVERGENCE,
        botsEnabled = false,
        speedMult = 1.6f,
        damageMult = 1.5f,
      )
    engine.activeCustomGames.add(fastCustom)
    engine.joinCustomGame(fastCustom.instanceId)
    val p = engine.localPlayer
    assertEquals("Custom game must start local pilot at 100 baseline regardless of Resonance", 100, p.bounty)

    p.x = 2000f
    p.y = 2000f
    p.angle = 0f
    p.weaponAngle = 0f
    engine.walls.clear()
    engine.bombs.clear()
    p.specialWeaponType = "SEEKER_TORPEDO"
    p.specialWeaponCharges = 1
    engine.activateUtility("SPECIAL")
    assertEquals(1, engine.bombs.size)
    val seeker = engine.bombs.first()
    val seekerLaunchSpd = hypot(seeker.vx, seeker.vy)
    assertTrue(
      "Seeker launch speed ($seekerLaunchSpd) must scale by custom speedMult 1.6x",
      seekerLaunchSpd >= RiftCalibrationState.seekerSpeed * 1.5f,
    )

    // Verify SWARM_DRONES (buffType == 11) spawns 5 drones scaled by speedMult & damageMult
    engine.swarmDrones.clear()
    p.specialWeaponType = "SWARM_DRONES"
    p.specialWeaponCharges = 1
    engine.activateUtility("SPECIAL")
    assertEquals(5, engine.swarmDrones.size)
    val drone = engine.swarmDrones.first()
    assertTrue("Swarm drone speed must scale with custom speedMult", hypot(drone.vx, drone.vy) > 620f * 1.35f)
    assertEquals(220f * 1.5f, drone.damage, 1.0f)

    // Verify zero-redundancy 13-crate pool drop weights sum to 100%
    assertEquals(13, RiftCodex.POWERUP_CODEX.size)
    assertEquals(100, RiftCodex.POWERUP_CODEX.sumOf { it.dropRatePercent })
  }

  @Test
  fun `stage5 overlapping rifts merge into 10s unstable rift and eliminate exposed ships plus shatter asteroids`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE)
    val player = engine.localPlayer
    val bots = engine.ships.filter { !it.isLocalPlayer }
    assertTrue("Expected at least 2 bots for 3-band Unstable Rift test", bots.size >= 2)
    val coreVictim = bots[0]
    val shockVictim = bots[1]
    val safeDistShip = player
    engine.ships.retainAll { it === player || it === coreVictim || it === shockVictim }

    engine.walls.clear()
    engine.pendingAsteroidRespawns.clear()
    engine.walls.add(
      WallRect(
        x = 2480f,
        y = 2480f,
        w = 164f,
        h = 164f,
        style = com.example.engine.SpaceObstacleStyle.CRYSTAL_ASTEROID,
        hp = 2400f,
        maxHp = 2400f,
      )
    )

    engine.anomalies.clear()
    engine.anomalies.add(
      SpatialAnomalyEntity(
        id = "rift_merge_1",
        type = AnomalyType.PLASMA_RIFT,
        x = 2500f,
        y = 2500f,
        physicalRadius = 210f,
        life = 40f,
        maxLife = 60f,
      )
    )
    engine.anomalies.add(
      SpatialAnomalyEntity(
        id = "rift_merge_2",
        type = AnomalyType.REPULSOR_RIFT,
        x = 2620f,
        y = 2500f,
        physicalRadius = 210f,
        life = 40f,
        maxLife = 60f,
      )
    )

    // Step once -> overlapping non-partnered Rifts fuse into a single 10.0s Unstable Rift
    engine.stepSimulation(0.05f)
    val merged = engine.anomalies.firstOrNull { it.isUnstableMergedRift }
    assertTrue("Overlapping Rifts must merge into an Unstable Rift", merged != null)
    val unstable = merged!!
    assertEquals(10.0f, unstable.maxLife, 0.1f)
    assertTrue(unstable.life in 9.5f..10.0f)

    val coreR = unstable.physicalRadius
    // Band 1: <= 1.0x core radius -> insta-kill
    coreVictim.respawnTimer = 0f
    coreVictim.wasInSafeZone = false
    coreVictim.inSafeZone = false
    coreVictim.phaseShieldTimer = 0f
    coreVictim.gunTimer = 5f
    coreVictim.bombTimer = 5f
    coreVictim.x = unstable.x + coreR * 0.45f
    coreVictim.y = unstable.y
    coreVictim.flux = coreVictim.maxFlux

    // Band 2: 2.0x radius -> diminishing shockwave damage & survives at full Flux
    shockVictim.respawnTimer = 0f
    shockVictim.wasInSafeZone = false
    shockVictim.inSafeZone = false
    shockVictim.phaseShieldTimer = 0f
    shockVictim.gunTimer = 5f
    shockVictim.bombTimer = 5f
    shockVictim.x = unstable.x + coreR * 2.0f
    shockVictim.y = unstable.y
    shockVictim.flux = shockVictim.maxFlux
    val shockStartFlux = shockVictim.flux

    // Band 3: 3.5x radius -> zero damage (localPlayer with idle controls, outside Safe Zone)
    safeDistShip.respawnTimer = 0f
    safeDistShip.wasInSafeZone = false
    safeDistShip.phaseShieldTimer = 0f
    safeDistShip.inSafeZone = false
    safeDistShip.x = unstable.x + coreR * 3.5f
    safeDistShip.y = unstable.y
    safeDistShip.vx = 0f
    safeDistShip.vy = 0f
    safeDistShip.flux = safeDistShip.maxFlux
    val safeDistStartFlux = safeDistShip.flux

    unstable.life = 0.02f
    engine.stepSimulation(0.05f)

    assertTrue(
      "Band 1 (<= 1.0x core) must insta-kill exposed ship",
      coreVictim.respawnTimer > 0f && coreVictim.flux <= 0f,
    )
    assertTrue(
      "Band 2 (2.0x shockwave) must deal diminishing partial damage while allowing full-Flux survival",
      shockVictim.respawnTimer <= 0f && shockVictim.flux < shockStartFlux && shockVictim.flux > 0f,
    )
    assertTrue(
      "Band 3 (3.5x outside shockwave) must take zero damage",
      safeDistShip.respawnTimer <= 0f && safeDistShip.flux >= safeDistStartFlux - 1f,
    )
    assertTrue(
      "Unstable Rift detonation must shatter Crystal Asteroids within 3x shockwave and queue 20s respawn",
      engine.walls.none { it.style == com.example.engine.SpaceObstacleStyle.CRYSTAL_ASTEROID } &&
        engine.pendingAsteroidRespawns.isNotEmpty(),
    )
  }

  @Test
  fun `stage5 max gravity rift pulls obstacles and repulsor inner core triggers supersonic slingshot`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE)
    val p = engine.localPlayer
    engine.ships.retainAll { it === p }
    engine.walls.clear()
    engine.anomalies.clear()

    val rock =
      WallRect(
        x = 2650f,
        y = 2118f,
        w = 164f,
        h = 164f,
        style = com.example.engine.SpaceObstacleStyle.CRYSTAL_ASTEROID,
      )
    engine.walls.add(rock)
    val startRockCenterX = rock.x + rock.w * 0.5f

    engine.anomalies.add(
      SpatialAnomalyEntity(
        id = "max_grav",
        type = AnomalyType.GRAVITY_RIFT,
        x = 2200f,
        y = 2200f,
        physicalRadius = 420f,
        life = 30f,
        maxLife = 60f,
      )
    )
    p.x = 6200f
    p.y = 6200f
    repeat(10) { engine.stepSimulation(0.05f) }
    val pulledRockCenterX = rock.x + rock.w * 0.5f
    assertTrue("Max-size 420px Gravity Rift must pull nearby obstacle inward", pulledRockCenterX < startRockCenterX - 3f)

    // Test Repulsor inner-core supersonic slingshot (> afterburnerSpeed)
    engine.anomalies.clear()
    engine.anomalies.add(
      SpatialAnomalyEntity(
        id = "rep_sling",
        type = AnomalyType.REPULSOR_RIFT,
        x = 6200f,
        y = 6200f,
        physicalRadius = 220f,
        life = 30f,
        maxLife = 60f,
      )
    )
    p.x = 6230f
    p.y = 6200f
    p.vx = 40f
    p.vy = 0f
    engine.stepSimulation(0.05f)
    val slingSpeed = hypot(p.vx, p.vy)
    assertTrue(
      "Repulsor inner core must launch ship faster than afterburnerSpeed (${p.spec.afterburnerSpeed}), got $slingSpeed",
      slingSpeed > p.spec.afterburnerSpeed * 1.15f,
    )
  }

  @Test
  fun `stage5 destructible crystal asteroids drop crate 10-hit station fires 16-bolt nova and stasis barriers stack`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.RIFT_SKIRMISH, teamSizeBracket = 2)
    val p = engine.localPlayer
    engine.ships.retainAll { it === p }
    engine.walls.clear()
    engine.anomalies.clear()
    engine.greens.clear()
    engine.bullets.clear()
    engine.brickWalls.clear()
    engine.pendingAsteroidRespawns.clear()

    // 1. Stack two Stasis Barriers at the same coordinates -> single BrickWallEntity with stackCount == 2
    p.x = engine.arenaCenterX - 300f
    p.y = engine.arenaCenterY
    p.angle = 0f
    p.specialWeaponType = "STASIS_BARRIER"
    p.specialWeaponCharges = 1
    engine.activateUtility("SPECIAL")
    p.specialWeaponType = "STASIS_BARRIER"
    p.specialWeaponCharges = 1
    engine.activateUtility("SPECIAL")
    assertEquals(1, engine.brickWalls.size)
    assertEquals(2, engine.brickWalls.first().stackCount)

    // 2. Destructible 2,400 HP Crystal Asteroid shatters, drops guaranteed GreenCrate, and queues 20.0s respawn
    val asteroidX = engine.arenaCenterX + 300f
    val asteroidY = engine.arenaCenterY - 82f
    val asteroidCx = asteroidX + 82f
    val asteroidCy = asteroidY + 82f
    engine.walls.add(
      WallRect(
        x = asteroidX,
        y = asteroidY,
        w = 164f,
        h = 164f,
        style = com.example.engine.SpaceObstacleStyle.CRYSTAL_ASTEROID,
        hp = 200f,
        maxHp = 2400f,
      )
    )
    engine.bullets.add(
      com.example.engine.BulletEntity(
        ownerId = p.id,
        ownerCallsign = p.callsign,
        ownerSyndicateTag = p.syndicateTag,
        ownerArmadaName = "",
        ownerIsHuman = true,
        freq = p.freq,
        x = asteroidX - 20f,
        y = asteroidCy,
        vx = 1200f,
        vy = 0f,
        damage = 260f,
        bouncesLeft = 0,
        life = 1.0f,
        color = 0xFF00F5D4.toInt(),
      )
    )
    engine.stepSimulation(0.05f)
    assertTrue("Crystal Asteroid reduced to <= 0 HP must shatter", engine.walls.isEmpty())
    assertTrue(
      "Shattered Crystal Asteroid must drop a guaranteed Supply Crate at its center",
      engine.greens.any { hypot(it.x - asteroidCx, it.y - asteroidCy) < 12f },
    )
    assertEquals("Shattered Crystal Asteroid must queue a 20.0s respawn", 1, engine.pendingAsteroidRespawns.size)
    assertTrue(engine.pendingAsteroidRespawns.first().timerSec >= 19.8f)

    // 3. Orbital Station fires a 16-bolt 360-degree Station Defense Nova on the 10th impact
    val stationX = engine.arenaCenterX + 420f
    val stationY = engine.arenaCenterY + 200f
    val station =
      WallRect(
        x = stationX,
        y = stationY,
        w = 168f,
        h = 168f,
        style = com.example.engine.SpaceObstacleStyle.ORBITAL_STATION,
      )
    engine.walls.add(station)
    engine.bullets.clear()
    repeat(10) {
      engine.bullets.add(
        com.example.engine.BulletEntity(
          ownerId = p.id,
          ownerCallsign = p.callsign,
          ownerSyndicateTag = p.syndicateTag,
          ownerArmadaName = "",
          ownerIsHuman = true,
          freq = p.freq,
          x = stationX - 20f,
          y = stationY + 84f,
          vx = 1400f,
          vy = 0f,
          damage = 120f,
          bouncesLeft = 0,
          life = 0.5f,
          color = 0xFF00F5D4.toInt(),
        )
      )
      engine.stepSimulation(0.03f)
    }
    val novaBolts = engine.bullets.filter { it.ownerId == "station_defense" }
    assertEquals("10th impact on Orbital Station must unleash 16 radial Defense Nova bolts", 16, novaBolts.size)
    assertEquals(-999, novaBolts.first().freq)
  }

  @Test
  fun `hostBroadcastCustomPhysics defaults to true and toggles cleanly`() {
    val initial = com.example.ui.RiftViewModel.hostBroadcastCustomPhysics
    try {
      assertTrue("hostBroadcastCustomPhysics must default to true", initial)
      com.example.ui.RiftViewModel.hostBroadcastCustomPhysics = false
      assertFalse(com.example.ui.RiftViewModel.hostBroadcastCustomPhysics)
      com.example.ui.RiftViewModel.hostBroadcastCustomPhysics = true
      assertTrue(com.example.ui.RiftViewModel.hostBroadcastCustomPhysics)
    } finally {
      com.example.ui.RiftViewModel.hostBroadcastCustomPhysics = true
    }
  }

  @Test
  fun `build157 sortable event doc ids order chronologically across combat events comms and bug cards`() {
    val t1 = 1_760_000_000_000L
    val t2 = 1_760_000_005_000L
    val t3 = 1_760_000_010_000L

    val combatOld = RiftRepository.buildSortableEventDocId("ce", t1, "zzzz9999")
    val combatNew = RiftRepository.buildSortableEventDocId("ce", t2, "aaaa1111")
    assertTrue("Newer combat event ID ($combatNew) must sort after older ($combatOld)", combatNew > combatOld)
    assertTrue("Combat ID must match time-first pattern", combatOld.matches(Regex("^ce_\\d{13}_.*$")))
    assertTrue("Combat ID must match time-first pattern", combatNew.matches(Regex("^ce_\\d{13}_.*$")))

    val commT1 = RiftRepository.buildSortableEventDocId("comm", t1)
    val bugCardT2 = RiftRepository.buildSortableEventDocId("comm", t2, "bug")
    val commT3 = RiftRepository.buildSortableEventDocId("comm", t3)
    assertTrue("Bug card at t2 ($bugCardT2) must sort after chat at t1 ($commT1)", bugCardT2 > commT1)
    assertTrue("Chat at t3 ($commT3) must sort after bug card at t2 ($bugCardT2)", commT3 > bugCardT2)
    assertTrue("Bug card must share comm_ time-first prefix", bugCardT2.matches(Regex("^comm_\\d{13}_.*$")))
  }

  @Test
  fun `build157 riftSpriteBaker initHubAssetContext initializes safely off main thread`() {
    runBlocking(Dispatchers.Default) {
      RiftSpriteBaker.initHubAssetContext(context)
      val stationBmp = RiftSpriteBaker.safeZoneStationBitmap
      val podBmp = RiftSpriteBaker.supplyPodFrameBitmap
      val shipBmp = RiftSpriteBaker.getShipSprite(1, isAllied = true)
      assertTrue("safeZoneStationBitmap must have positive dimensions", stationBmp.width > 0 && stationBmp.height > 0)
      assertTrue("supplyPodFrameBitmap must have positive dimensions", podBmp.width > 0 && podBmp.height > 0)
      assertTrue("Ship 1 sprite must have positive dimensions", shipBmp.width > 0 && shipBmp.height > 0)
    }
  }

  @Test
  fun `build159_economyDownscale_botZeroResonance_warpRemoved_andRiftFrameNaming`() {
    assertEquals("Convergence", com.example.engine.RankedGameMode.SECTOR_CONVERGENCE.title)

    assertEquals(999L, com.example.data.RiftBillingManager.TESTER_INFINITE_SHARD_BALANCE)
    val drifterPouch = com.example.data.RiftBillingManager.findSkuByProductId("shards_250")
    assertTrue("Drifter Pouch SKU must exist", drifterPouch != null)
    assertEquals(50L, drifterPouch!!.totalShards)

    val directives = com.example.engine.RiftProgressionCatalog.generateDailyDirectivesForDay(20_000L)
    assertEquals(listOf(8L, 10L, 12L), directives.map { it.shardReward })
    assertEquals(50L, com.example.engine.RiftProgressionCatalog.getFrameSlotGate("Frame B").shardCost)

    assertTrue(com.example.engine.RiftProgressionCatalog.warpSignatures.isEmpty())
    assertTrue(com.example.engine.RiftProgressionCatalog.getItemsForCategory("WARP_SIGNATURE").isEmpty())
    assertFalse(com.example.engine.RiftProgressionCatalog.isRankedCosmeticCategory("WARP_SIGNATURE"))

    assertFalse(com.example.engine.RiftProgressionCatalog.ENABLE_COMMERCIAL_PAID_COSMETICS)
    assertEquals(1, com.example.engine.RiftProgressionCatalog.hullTrims.count { it.shardCost > 0L })
    assertEquals(1, com.example.engine.RiftProgressionCatalog.killFinishers.count { it.shardCost > 0L })
    assertEquals(1, com.example.engine.RiftProgressionCatalog.hvtHalos.count { it.shardCost > 0L })

    for (slotId in com.example.engine.CustomShipLoadoutSlot.ALL_SLOT_IDS) {
      assertEquals(
        "Slot $slotId must default to Rift Frame",
        "Rift Frame",
        com.example.engine.CustomShipLoadoutSlot.defaultSlot(slotId).customName,
      )
    }
    val legacyDecoded =
      com.example.engine.CustomShipLoadoutSlot.fromJsonString(
        """{"slotId":"Frame A","customName":"Rail Interceptor","aiGenerationsCount":0}""",
        "Frame A",
      )
    assertEquals("Rift Frame", legacyDecoded.customName)

    engine.rebuildRosterForMode("SECTOR_CONVERGENCE")
    val bots = engine.ships.filter { !it.isHuman && !it.isLocalPlayer }
    assertTrue("Expected AI bots in SECTOR_CONVERGENCE roster", bots.isNotEmpty())
    for (bot in bots) {
      assertEquals("Bot ${bot.callsign} must start at 0 Resonance", 0, bot.liveResonanceRating)
      assertEquals("Bot ${bot.callsign} must have warp style 0", 0, bot.equippedWarpStyle)
      assertEquals("Bot ${bot.callsign} must equip default hull skin at 0 Resonance", 0, bot.equippedHullSkin)
      assertEquals("Bot ${bot.callsign} must equip default finisher at 0 Resonance", 0, bot.equippedKillFinisher)
      assertEquals("Bot ${bot.callsign} must equip default halo at 0 Resonance", 0, bot.equippedHvtHaloStyle)
    }
  }

  @Test
  fun `build160_perShipPaidCosmetics_80PctRenameAndSweep_andCrystalSwap`() {
    val prefs = LocalPilotPrefs(context)
    val uid = "uid_build160_test"
    prefs.setGuestBypassEnabled(false)
    prefs.resetAllLocalPilotData(uid)

    val paidSkin = com.example.engine.RiftProgressionCatalog.getCosmeticItem("HULL_TRIM", 1)
    assertTrue("Visual-test paid Skin id 1 must exist", paidSkin != null && paidSkin.shardCost > 0L)
    val (skinOk, _, _) =
      prefs.unlockOrEquipShipCosmetic(
        shipId = 1,
        item = paidSkin!!,
        liveResonance = 0,
        currentShards = 500L,
        uid = uid,
      )
    assertTrue("Unlocking paid Skin on Ship 1 must succeed", skinOk)
    assertTrue("Ship 1 must own paid Skin id 1", prefs.isShipCosmeticUnlocked("HULL_TRIM", 1, 1, uid))
    assertEquals("Ship 1 must equip paid Skin id 1", 1, prefs.getEquippedShipCosmeticId("HULL_TRIM", 1, uid))
    assertFalse("Ship 2 must NOT own Ship 1's paid Skin", prefs.isShipCosmeticUnlocked("HULL_TRIM", 1, 2, uid))
    assertEquals("Ship 2 must stay on default skin 0", 0, prefs.getEquippedShipCosmeticId("HULL_TRIM", 2, uid))

    val earnedFinisher = com.example.engine.RiftProgressionCatalog.getCosmeticItem("KILL_FINISHER", 1)
    assertTrue("Earned Finisher id 1 must exist at 200 Resonance", earnedFinisher != null && earnedFinisher.freeAtResonance == 200)
    prefs.setLiveResonance(250, uid)
    val (finOk, _, _) =
      prefs.unlockOrEquipShipCosmetic(
        shipId = 1,
        item = earnedFinisher!!,
        liveResonance = 250,
        currentShards = 500L,
        uid = uid,
      )
    assertTrue("Equipping earned Finisher at 250 Resonance must succeed", finOk)
    assertEquals("Ship 1 must have earned Finisher active", 1, prefs.getEquippedShipCosmeticId("KILL_FINISHER", 1, uid))
    assertEquals("Ship 2 must share universal earned Finisher", 1, prefs.getEquippedShipCosmeticId("KILL_FINISHER", 2, uid))
    prefs.setLiveResonance(100, uid)
    assertEquals("Ship 1 earned Finisher must revert to 0 below 200 Resonance", 0, prefs.getEquippedShipCosmeticId("KILL_FINISHER", 1, uid))
    assertEquals("Ship 2 earned Finisher must revert to 0 below 200 Resonance", 0, prefs.getEquippedShipCosmeticId("KILL_FINISHER", 2, uid))

    val (firstRenameOk, _, firstShards) = prefs.changeSwornPilotCallsign("ALPHA_ONE", 100L, uid)
    assertTrue("1st callsign rename must be free", firstRenameOk)
    assertEquals(100L, firstShards)
    val (blockedRenameOk, blockedMsg, _) = prefs.changeSwornPilotCallsign("ALPHA_TWO", 49L, uid)
    assertFalse("2nd callsign rename must fail with 49 Shards", blockedRenameOk)
    assertTrue("Error message must mention 50 Rift Shards", blockedMsg.contains("50"))
    val (secondRenameOk, _, secondShards) = prefs.changeSwornPilotCallsign("ALPHA_TWO", 100L, uid)
    assertTrue("2nd callsign rename must succeed with 100 Shards", secondRenameOk)
    assertEquals("2nd callsign rename must cost exactly 50 Shards", 50L, secondShards)

    val directives = prefs.getDailyDirectives(uid)
    assertEquals(3, directives.size)
    for (dir in directives) {
      prefs.recordDailyDirectiveProgress(dir.metric, dir.targetValue, isAbsolutePeak = true, uid = uid)
      val claimed = prefs.claimDailyDirectiveReward(dir.slotIndex, uid)
      assertTrue("Directive ${dir.slotIndex} must claim cleanly", claimed != null)
    }
    val sweepReward = prefs.claimDailySweepBonus(uid)
    assertTrue("Daily sweep bonus must trigger after 3 claimed directives", sweepReward != null)
    assertEquals("Daily sweep bonus must pay 20 Shards", 20L, sweepReward!!.first)

    RiftSpriteBaker.initHubAssetContext(context)
    val resIcon = RiftSpriteBaker.resonanceIconBitmap
    val resHub = RiftSpriteBaker.getHubMenu3dAssetBitmap("RESONANCE", 256)
    val overwatchOuter = RiftSpriteBaker.getHubMenu3dAssetBitmap("OVERWATCH_OUTER", 512)
    assertTrue("resonanceIconBitmap must be non-empty", resIcon.width > 0 && resIcon.height > 0)
    assertTrue("RESONANCE hub asset must be non-empty", resHub.width > 0 && resHub.height > 0)
    assertTrue("OVERWATCH_OUTER hub asset must be non-empty", overwatchOuter.width > 0 && overwatchOuter.height > 0)
  }

  @Test
  fun `build162_twinfangMultiFire_disruptorCloakEmp_andBuildVersionLockstep`() {
    val orion = RiftCodex.getShipById(5)
    assertTrue("Orion (#5) must support native multi-fire", orion.supportsNativeMultifire)
    assertEquals("Orion (#5) must use NATIVE_MULTI secondary toggle", "NATIVE_MULTI", orion.bombType)

    val umbra = RiftCodex.getShipById(6)
    assertEquals("Umbra (#6) must use CLOAK_EMP secondary", "CLOAK_EMP", umbra.bombType)
    assertTrue("Cloak drain per second must be positive", RiftCalibrationState.cloakDrainPerSec > 0f)

    assertTrue("Build version must be at least 162", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 162)
  }

  @Test
  fun `build163_resonanceBadgeAndOverwatchHexGemFit`() {
    val synthetic = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    for (y in 12..47) {
      for (x in 18..41) {
        synthetic.setPixel(x, y, android.graphics.Color.argb(255, 192, 132, 252))
      }
    }
    val tight = RiftSpriteBaker.computeOpaqueBoundsRect(synthetic, alphaThreshold = 24)
    assertEquals(18, tight.left)
    assertEquals(12, tight.top)
    assertEquals(42, tight.right)
    assertEquals(48, tight.bottom)
    synthetic.recycle()

    RiftSpriteBaker.initHubAssetContext(context)
    val resBadge = RiftSpriteBaker.getHubMenu3dAssetBitmap("RESONANCE", 256)
    val overwatchOuter = RiftSpriteBaker.getHubMenu3dAssetBitmap("OVERWATCH_OUTER", 512)
    assertTrue("RESONANCE Hub badge must have positive dimensions", resBadge.width > 0 && resBadge.height > 0)
    assertTrue("OVERWATCH_OUTER ring must have positive dimensions", overwatchOuter.width > 0 && overwatchOuter.height > 0)

    assertTrue("Build version must be at least 163", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 163)
  }

  @Test
  fun `build165_fourNewCrates_andUniversalAimableSecondaries`() {
    assertEquals(13, RiftCodex.POWERUP_CODEX.size)
    assertEquals(100, RiftCodex.POWERUP_CODEX.sumOf { it.dropRatePercent })
    assertTrue("Build version must be at least 165", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 165)
    assertTrue(RiftCodex.nextCustomBuffTypeIndex() >= 20)

    engine.deployToRankedMode(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE)
    val p = engine.localPlayer
    val enemy = engine.ships.first { !it.isLocalPlayer }
    engine.ships.retainAll { it === p || it === enemy }
    engine.walls.clear()
    engine.anomalies.clear()
    engine.greens.clear()
    engine.fluxRegenZones.clear()
    engine.interdictorBubbles.clear()
    engine.brickWalls.clear()

    // Position both ships in open sector outside Safe Zone
    p.x = 2200f
    p.y = 2200f
    p.vx = 0f
    p.vy = 0f
    p.angle = 0f
    p.canFire = true
    p.inSafeZone = false
    p.phaseShieldTimer = 0f
    p.flux = p.maxFlux
    enemy.x = 2320f
    enemy.y = 2200f
    enemy.vx = 0f
    enemy.vy = 0f
    enemy.respawnTimer = 0f
    enemy.phaseShieldTimer = 0f
    enemy.phaseDashTimer = 0f
    enemy.inSafeZone = false
    enemy.gunTimer = 5f
    enemy.bombTimer = 5f
    enemy.flux = enemy.maxFlux
    engine.hitStopTimer = 0f

    // 1. PLASMA_SHIELD: drains Flux, burns nearby enemy, and auto-disables at 150 Flux safety floor
    engine.grantSpecialBuffWeapon(p, "PLASMA_SHIELD", 1)
    engine.activateShipSpecialBuff(p)
    assertTrue("Plasma Shield must activate", p.plasmaShieldActive)
    val enemyPrePlasmaFlux = enemy.flux
    val playerPrePlasmaFlux = p.flux
    engine.stepSimulation(0.05f)
    assertTrue("Plasma Shield must drain caster Flux", p.flux < playerPrePlasmaFlux)
    assertTrue("Plasma Shield must damage nearby enemy", enemy.flux < enemyPrePlasmaFlux)
    engine.hitStopTimer = 0f
    p.flux = 152f
    engine.stepSimulation(0.10f)
    assertFalse(
      "Plasma Shield must auto-disable at 150 Flux safety floor (flux=${p.flux}, hitStop=${engine.hitStopTimer})",
      p.plasmaShieldActive,
    )

    // 2. PICKUP_MAGNET: expands crate pickup radius across stacks 1..3
    p.flux = p.maxFlux
    p.vx = 0f
    p.vy = 0f
    p.pickupMagnetStacks = 3
    val basePickup = p.radius + 60f
    val magnetTestCrate =
      com.example.engine.GreenCrate(
        x = p.x + basePickup * 2.2f,
        y = p.y,
        spinPhase = 0f,
        buffType = 6,
      )
    engine.greens.add(magnetTestCrate)
    engine.stepSimulation(0.05f)
    assertFalse("Magnet Field x3 must collect crate well beyond base pickup radius", engine.greens.contains(magnetTestCrate))

    // 3. DAMAGE_SHIELD (Aegis Plating): 8% / 14% / 20% DR and does NOT block Unstable Rift Core insta-kill
    enemy.x = 2600f
    enemy.y = 2200f
    enemy.phaseShieldTimer = 0f
    enemy.damageShieldStacks = 1
    enemy.flux = enemy.maxFlux
    val before1 = enemy.flux
    engine.applyProjectileDamage(enemy, p.id, true, 100f, 0f, false, false)
    assertEquals(92f, before1 - enemy.flux, 0.5f)

    enemy.damageShieldStacks = 2
    enemy.flux = enemy.maxFlux
    val before2 = enemy.flux
    engine.applyProjectileDamage(enemy, p.id, true, 100f, 0f, false, false)
    assertEquals(86f, before2 - enemy.flux, 0.5f)

    enemy.damageShieldStacks = 3
    enemy.flux = enemy.maxFlux
    val before3 = enemy.flux
    engine.applyProjectileDamage(enemy, p.id, true, 100f, 0f, false, false)
    assertEquals(80f, before3 - enemy.flux, 0.5f)

    // Unstable Rift Core insta-kill bypasses Aegis Plating
    enemy.flux = enemy.maxFlux
    engine.applyProjectileDamage(
      target = enemy,
      attackerId = "unstable_rift",
      attackerIsHuman = false,
      rawDamage = enemy.maxFlux * 2.5f,
      impactAngle = 0f,
      isHeavyImpact = true,
      isEmp = false,
      forceUnstableRiftInstaKill = true,
    )
    assertTrue("Aegis Plating must not block Unstable Rift Core insta-kill", enemy.respawnTimer > 0f && enemy.flux <= 0f)

    // 4. FLUX_REGEN_AOE: Keep-Caster-Inside projection + allied Flux heal + zero enemy heal
    engine.hitStopTimer = 0f
    p.vx = 0f
    p.vy = 0f
    enemy.respawnTimer = 0f
    enemy.x = p.x + 60f
    enemy.y = p.y
    enemy.vx = 0f
    enemy.vy = 0f
    enemy.gunTimer = 5f
    enemy.bombTimer = 5f
    enemy.flux = 400f
    p.flux = 400f
    engine.grantSpecialBuffWeapon(p, "FLUX_REGEN_AOE", 1)
    engine.activateShipSpecialBuff(p, explicitAimAngle = 0f, dragFrac = 1.0f)
    assertEquals(1, engine.fluxRegenZones.size)
    val conduit = engine.fluxRegenZones.first()
    val distCasterToConduit = hypot(conduit.x - p.x, conduit.y - p.y)
    assertTrue(
      "Keep-Caster-Inside must project Flux Conduit forward while keeping caster inside rim",
      distCasterToConduit > 100f && distCasterToConduit <= conduit.radius - p.radius,
    )
    val enemyBeforeConduit = enemy.flux
    val playerBeforeConduit = p.flux
    val enemyBaseRegen = enemy.spec.rechargeRate * 0.20f
    engine.stepSimulation(0.20f)
    assertTrue(
      "Flux Conduit must boost caster Flux significantly faster than normal passive regen",
      (p.flux - playerBeforeConduit) > (p.spec.rechargeRate * 0.20f + 20f),
    )
    assertTrue(
      "Flux Conduit must grant zero bonus Flux to enemy ships",
      (enemy.flux - enemyBeforeConduit) <= enemyBaseRegen + 5f,
    )

    // 5. STASIS_BARRIER aimed at PI/2 deploys along PI/2 (+Y)
    p.angle = 0f
    engine.brickWalls.clear()
    engine.grantSpecialBuffWeapon(p, "STASIS_BARRIER", 1)
    engine.activateShipSpecialBuff(p, explicitAimAngle = (Math.PI * 0.5).toFloat(), dragFrac = 1.0f)
    assertEquals(1, engine.brickWalls.size)
    val wall = engine.brickWalls.first()
    val wallCy = wall.y + wall.h * 0.5f
    assertTrue("Aimed Stasis Barrier at PI/2 must deploy south (+Y) of ship", wallCy > p.y + 100f)

    // 6. INTERDICTOR_DOME aimed with dragFrac = 1.0f projects center outward along aim angle while keeping caster inside
    p.spec = RiftCodex.SHIPS.first { it.bombType == "INTERDICTOR_DOME" }
    p.maxFlux = p.spec.maxFlux
    p.x = 2200f
    p.y = 2200f
    p.flux = p.maxFlux
    p.bombTimer = 0f
    p.canFire = true
    p.inSafeZone = false
    engine.interdictorBubbles.clear()
    engine.fireSecondaryBomb(p, aimAngle = 0f, dragFrac = 1.0f)
    assertEquals(1, engine.interdictorBubbles.size)
    val dome = engine.interdictorBubbles.first()
    val distCasterToDome = hypot(dome.x - p.x, dome.y - p.y)
    assertTrue(
      "Aimed Interdictor Dome at dragFrac=1.0 must shift center east (+X) while keeping caster inside rim",
      dome.x > p.x + 150f && distCasterToDome <= dome.radius - p.radius,
    )
  }

  @Test
  fun `build167_targetHullSprite_andSafeZoneBotRespawnEmergenceBuffer`() {
    val targetHull = RiftSpriteBaker.getTacticalTargetHullSprite()
    assertEquals(128, targetHull.width)
    assertEquals(128, targetHull.height)
    val tight = RiftSpriteBaker.computeOpaqueBoundsRect(targetHull, alphaThreshold = 24)
    assertTrue("Tactical target hull sprite must have non-empty opaque pixels", tight.width() > 24 && tight.height() > 24)

    for (mode in listOf(
      com.example.engine.RankedGameMode.SECTOR_CONVERGENCE,
      com.example.engine.RankedGameMode.FLUX_CORE,
    )) {
      engine.deployToRankedMode(mode)
      val safeR = (engine.safeZone.width() * 0.5f) * RiftCalibrationState.safeZoneScale
      assertTrue(
        "Point at safeR * 1.45f must be inside half-Safe-Zone-width ban perimeter ($mode)",
        engine.isWithinBotBanPerimeter(4000f + safeR * 1.45f, 4000f),
      )
      assertFalse(
        "Point at safeR * 2.15f must be outside half-Safe-Zone-width ban perimeter ($mode)",
        engine.isWithinBotBanPerimeter(4000f + safeR * 2.15f, 4000f),
      )

      // Eliminated bot respawns inside Safe Zone and steers radially outward without firing
      val bot = engine.ships.first { !it.isLocalPlayer }
      val target = engine.ships.first { it !== bot && !it.isLocalPlayer }
      engine.ships.retainAll { it === engine.localPlayer || it === bot || it === target }
      engine.walls.clear()
      engine.anomalies.clear()
      engine.bullets.clear()
      engine.bombs.clear()
      engine.hitStopTimer = 0f

      bot.x = 2200f
      bot.y = 2200f
      bot.vx = 0f
      bot.vy = 0f
      bot.respawnTimer = 0.02f
      bot.flux = 0f
      engine.stepSimulation(0.05f)
      val respawnDist = hypot(bot.x - 4000f, bot.y - 4000f)
      assertTrue(
        "Respawned bot in $mode must spawn inside Safe Zone (dist=$respawnDist, safeR=$safeR)",
        respawnDist <= safeR,
      )
      val startDist = hypot(bot.x - 4000f, bot.y - 4000f)
      repeat(4) { engine.stepSimulation(0.05f) }
      val radialDot = (bot.x - 4000f) * bot.vx + (bot.y - 4000f) * bot.vy
      val endDist = hypot(bot.x - 4000f, bot.y - 4000f)
      assertTrue(
        "Bot exiting Safe Zone in $mode must accelerate radially outward (radialDot=$radialDot, startDist=$startDist, endDist=$endDist)",
        radialDot > 0f || endDist > startDist + 1f,
      )

      // Armed bot outside ban perimeter must NOT fire at a target inside the emergence buffer (safeR * 1.45f)
      engine.bullets.clear()
      engine.bombs.clear()
      engine.localPlayer.x = 1200f
      engine.localPlayer.y = 1200f
      engine.localPlayer.respawnTimer = 5f
      bot.respawnTimer = 0f
      bot.inSafeZone = false
      bot.canFire = true
      bot.x = 4000f + safeR * 2.25f
      bot.y = 4000f
      bot.vx = 0f
      bot.vy = 0f
      bot.angle = Math.PI.toFloat()
      bot.gunTimer = 0f
      bot.bombTimer = 0f
      bot.flux = bot.maxFlux

      target.respawnTimer = 0f
      target.inSafeZone = false
      target.x = 4000f + safeR * 1.45f
      target.y = 4000f
      target.vx = 0f
      target.vy = 0f
      target.flux = target.maxFlux
      target.freq = bot.freq + 1

      repeat(3) { engine.stepSimulation(0.05f) }
      val botShotsFired = engine.bullets.count { it.ownerId == bot.id } + engine.bombs.count { it.ownerId == bot.id }
      assertEquals("Armed bot outside ban perimeter must not fire at target inside emergence buffer ($mode)", 0, botShotsFired)
    }
  }

  @Test
  fun `build168_newCrateIcons_secondaryIconParity_andVersionLockstep`() {
    for (buffType in 16..19) {
      val bmp = RiftSpriteBaker.getBuffIconBitmap(buffType)
      assertTrue(
        "Crate buff icon $buffType width must be 68 or 128, got ${bmp.width}",
        bmp.width == 68 || bmp.width == 128,
      )
      assertEquals("Crate buff icon $buffType must be square", bmp.width, bmp.height)
      val bounds = RiftSpriteBaker.computeOpaqueBoundsRect(bmp, alphaThreshold = 24)
      assertTrue("Crate buff icon $buffType must contain non-empty opaque pixels", bounds.width() > 16 && bounds.height() > 16)
    }

    val plasmaSecBmp = RiftSpriteBaker.getSecondaryAbilityIconBitmap("PLASMA_SHIELD")
    val plasmaBuffBmp = RiftSpriteBaker.getBuffIconBitmap(16)
    assertTrue(
      "Rift Frame PLASMA_SHIELD icon must match Crate #16 bitmap identity or dimensions",
      plasmaSecBmp === plasmaBuffBmp ||
        (plasmaSecBmp.width == plasmaBuffBmp.width &&
          plasmaSecBmp.height == plasmaBuffBmp.height &&
          plasmaSecBmp.width > 0),
    )

    val fluxAoeBmp = RiftSpriteBaker.getSecondaryAbilityIconBitmap("FLUX_REGEN_AOE")
    assertTrue(
      "Rift Frame FLUX_REGEN_AOE icon width must be 68 or 128, got ${fluxAoeBmp.width}",
      fluxAoeBmp.width == 68 || fluxAoeBmp.width == 128,
    )
    assertEquals("Rift Frame FLUX_REGEN_AOE icon must be square", fluxAoeBmp.width, fluxAoeBmp.height)
    val fluxBounds = RiftSpriteBaker.computeOpaqueBoundsRect(fluxAoeBmp, alphaThreshold = 24)
    assertTrue(
      "Rift Frame FLUX_REGEN_AOE icon must contain non-empty opaque pixels",
      fluxBounds.width() > 16 && fluxBounds.height() > 16,
    )

    assertTrue("Build version must be at least 168", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 168)
  }

  @Test
  fun `build169_versionLockstep`() {
    assertTrue("Build version must be at least 169", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 169)
  }

  @Test
  fun `build170_overwatchFlushStormWallScale_andVersionLockstep`() {
    val effectiveR = 200f
    val arenaR = 3800f
    val renderedStormWallRadius = RiftArenaView.computeOverwatchBaseScale(effectiveR, arenaR) * arenaR
    assertTrue(
      "Rift Storm Wall radius at 1.0x Overwatch zoom ($renderedStormWallRadius) must sit in calibrated bezel band",
      renderedStormWallRadius in (effectiveR * 0.89f)..(effectiveR * 0.93f),
    )
    assertTrue("Build version must be at least 170", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 170)
    assertTrue("Changelog must retain Build #170", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 170 })
  }

  @Test
  fun `build171_overwatchCalibratedStormWallSweetSpot_andVersionLockstep`() {
    val renderedStormWallRadius = RiftArenaView.computeOverwatchBaseScale(200f, 3800f) * 3800f
    assertEquals(
      "Rift Storm Wall radius at 1.0x Overwatch zoom must match 0.910f * 200f (182f)",
      182f,
      renderedStormWallRadius,
      0.5f,
    )
    assertTrue("Build version must be at least 171", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 171)
    assertTrue("Changelog must retain Build #171", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 171 })
  }

  @Test
  fun `build172_versionLockstep`() {
    assertTrue("Build version must be at least 172", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 172)
    assertTrue("Changelog must retain Build #172", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 172 })
  }

  @Test
  fun `build173_versionLockstep`() {
    assertTrue("Build version must be at least 173", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 173)
    assertTrue("Changelog must retain Build #173", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 173 })
  }

  @Test
  fun `build174_eightShipCosmicRoster_andFiveSecondEmergenceShield`() {
    val allHulls = RiftCodex.getAllTenShips()
    assertEquals("Cosmic roster must contain 8 hulls", 8, allHulls.size)
    val expectedIds = setOf(1, 4, 5, 6, 7, 8, 9, 10)
    assertEquals(expectedIds, allHulls.map { it.id }.toSet())
    assertEquals("Exit emergence shield must be 5.0s", 5.0f, RiftCalibrationState.exitPhaseShieldSec, 0.01f)
  }

  @Test
  fun `build175_thirteenCratePool_andFifteenSecondaries`() {
    assertEquals("Supply pod pool must contain 13 zero-redundancy crates", 13, RiftCodex.POWERUP_CODEX.size)
    assertEquals("Supply pod weights must sum to 100%", 100, RiftCodex.POWERUP_CODEX.sumOf { it.dropRatePercent })
    assertTrue("Flux Surge must exist", RiftCodex.POWERUP_CODEX.any { it.id == "flux_restore" })
    assertTrue("Holo Phantom must exist", RiftCodex.POWERUP_CODEX.any { it.id == "special_holo_phantom" })
    assertEquals(
      "Rift Frame must offer exact 15 zero-redundancy secondary options",
      15,
      CustomShipLoadoutSlot.SECONDARY_OPTIONS.size,
    )
  }

  @Test
  fun `build177_chronoRiftBulletTime_andCooldownAcceleration`() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    assertTrue(
      "Initial anomalies must include CHRONO_RIFT",
      engine.anomalies.any { it.type == AnomalyType.CHRONO_RIFT },
    )
    val chrono = engine.anomalies.first { it.type == AnomalyType.CHRONO_RIFT }
    assertEquals(chrono.physicalRadius * 1.45f, engine.chronoFieldRadius(chrono), 0.1f)
    // Verify 1.5x secondary cooldown acceleration inside Chrono Rift
    engine.localPlayer.x = chrono.x
    engine.localPlayer.y = chrono.y
    engine.localPlayer.respawnTimer = 0f
    engine.localPlayer.inSafeZone = false
    engine.localPlayer.bombTimer = 2.0f
    repeat(4) { engine.stepSimulation(0.05f) }
    assertTrue(
      "Secondary cooldown inside Chrono Rift should tick at ~1.5x speed (<= 1.72s remaining)",
      engine.localPlayer.bombTimer <= 1.72f,
    )
  }

  @Test
  fun `build178_chronoCodex_andRiftAiGroundTruthClean`() {
    assertTrue(
      "RIFT_ANOMALIES_CODEX must include chrono_rift",
      RiftCodex.RIFT_ANOMALIES_CODEX.any { it.id == "chrono_rift" },
    )
    val knowledge = RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION
    assertTrue("Knowledge must mention Chrono Rift", knowledge.contains("Chrono Rift"))
    assertTrue("Knowledge must mention 8-Ship Cosmic Roster", knowledge.contains("8-SHIP COSMIC ROSTER"))
    val forbidden = listOf("999,999", "Warp Signatures", "Powerball", "Safe Harbor", "pizza-colored", "NEXUS HUB", "NEXUS AI")
    for (term in forbidden) {
      assertFalse("Knowledge must not contain stale/banned term: $term", knowledge.contains(term, ignoreCase = true))
    }
  }

  @Test
  fun `build179_remotePlayerHermiteInterpolation_andPacketDedup`() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    val pilotState =
      com.example.data.LivePilotState(
        id = "remote_u1",
        userId = "remote_u1",
        callsign = "NOVA",
        shipId = 1L,
        sectorId = engine.activeMatchSectorTag(),
        x = 4500.0,
        y = 4000.0,
        vx = 200.0,
        vy = 0.0,
        angle = 0.0,
        weaponAngle = 0.0,
      )
    engine.updateRemotePilots(listOf(pilotState), currentUid = "local_u0")
    val remote = engine.ships.first { it.id == "remote_remote_u1" }
    val moved = pilotState.copy(x = 4560.0, y = 4020.0, vx = 220.0, vy = 30.0)
    engine.updateRemotePilots(listOf(moved), currentUid = "local_u0")
    val firstHash = remote.lastRemoteKinematicsHash
    engine.stepSimulation(0.05f)
    val midElapsed = remote.netInterpElapsedSec
    // Sending identical packet must not reset interpolation elapsed time
    engine.updateRemotePilots(listOf(moved), currentUid = "local_u0")
    assertEquals(firstHash, remote.lastRemoteKinematicsHash)
    assertEquals(midElapsed, remote.netInterpElapsedSec, 0.0001f)
  }

  @Test
  fun `build180_stickyHostElection_andPersistentOngoingWorldSync`() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val hostEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    hostEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    hostEngine.publicMatchDurationSec = 42.5f
    val snapshotJson = hostEngine.exportSectorWorldStateJson(currentUid = "uid_host_z")
    assertTrue("Snapshot must contain arenaSeed", snapshotJson.contains("\"arenaSeed\""))
    assertTrue("Snapshot must contain bots", snapshotJson.contains("\"bots\""))
    assertTrue("Snapshot must contain rifts", snapshotJson.contains("\"rifts\""))

    val joinerEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    joinerEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    val hostPilot =
      com.example.data.LivePilotState(
        id = "uid_host_z",
        userId = "uid_host_z",
        callsign = "HOST",
        shipId = 1L,
        sectorId = joinerEngine.activeMatchSectorTag(),
        x = 4400.0,
        y = 4000.0,
      )
    joinerEngine.updateRemotePilots(listOf(hostPilot), currentUid = "uid_joiner_a")
    // Apply host snapshot even though joiner UID ("uid_joiner_a") < host UID ("uid_host_z")
    joinerEngine.applyRemoteSectorWorldStateJson(snapshotJson, currentUid = "uid_joiner_a")
    assertFalse(
      "Sticky host election must respect existing active world host",
      joinerEngine.isLocalObjectiveHost("uid_joiner_a"),
    )
    assertTrue(
      "Joiner must follow remote world host",
      joinerEngine.isFollowingRemoteWorldHost("uid_joiner_a"),
    )
    assertEquals("Arena seed must sync from host", hostEngine.currentArenaSeed, joinerEngine.currentArenaSeed)
    assertEquals("Match clock must sync from host", 42.5f, joinerEngine.publicMatchDurationSec, 0.2f)
    assertTrue("Build version must be at least 180", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 180)
    assertTrue("Changelog must retain Build #180", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 180 })
    assertEquals("LATEST RELEASE", com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel)
  }

  @Test
  fun `build184_lowGraphicsClearsBuffCache_andJoinGraceProtectsOngoingHost`() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    RiftSpriteBaker.initHubAssetContext(ctx)

    try {
      val revBeforeLow = RiftSpriteBaker.spriteVisualRevision
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      assertTrue("Enabling low graphics must increment spriteVisualRevision", RiftSpriteBaker.spriteVisualRevision > revBeforeLow)

      val lowBuffBmp = RiftSpriteBaker.getBuffIconBitmap(11)
      val lowPriBmp = RiftSpriteBaker.getPrimaryWeaponIconBitmap("SNIPER_RAIL")
      val lowSecBmp = RiftSpriteBaker.getSecondaryAbilityIconBitmap("NATIVE_MULTI")
      assertTrue("Low-graphics buff icon must be non-empty", lowBuffBmp.width > 0 && lowBuffBmp.height > 0)
      assertTrue("Low-graphics primary weapon icon must be non-empty", lowPriBmp.width > 0 && lowPriBmp.height > 0)
      assertTrue("Low-graphics secondary icon must be non-empty", lowSecBmp.width > 0 && lowSecBmp.height > 0)
      for (variant in 0..3) {
        val obsBmp = RiftSpriteBaker.getSpaceObstacleBitmap(com.example.engine.SpaceObstacleType.CRYSTAL_ASTEROID, variant)
        assertTrue("Low-graphics obstacle variant $variant must be non-empty", obsBmp.width > 0 && obsBmp.height > 0)
      }

      val revBeforeHigh = RiftSpriteBaker.spriteVisualRevision
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      assertTrue("Disabling low graphics must increment spriteVisualRevision", RiftSpriteBaker.spriteVisualRevision > revBeforeHigh)

      val highBuffBmp = RiftSpriteBaker.getBuffIconBitmap(11)
      val highPriBmp = RiftSpriteBaker.getPrimaryWeaponIconBitmap("SNIPER_RAIL")
      val highSecBmp = RiftSpriteBaker.getSecondaryAbilityIconBitmap("NATIVE_MULTI")
      assertTrue("High-graphics buff icon must be non-empty", highBuffBmp.width > 0 && highBuffBmp.height > 0)
      assertTrue("High-graphics primary weapon icon must be non-empty", highPriBmp.width > 0 && highPriBmp.height > 0)
      assertTrue("High-graphics secondary icon must be non-empty", highSecBmp.width > 0 && highSecBmp.height > 0)
      for (variant in 0..3) {
        val obsBmp = RiftSpriteBaker.getSpaceObstacleBitmap(com.example.engine.SpaceObstacleType.CRYSTAL_ASTEROID, variant)
        assertTrue("High-graphics obstacle variant $variant must be non-empty", obsBmp.width > 0 && obsBmp.height > 0)
      }
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
    }

    val joinerEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    joinerEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    val remoteHost =
      com.example.data.LivePilotState(
        id = "zzz_host",
        userId = "zzz_host",
        callsign = "HOST_Z",
        shipId = 1L,
        sectorId = joinerEngine.activeMatchSectorTag(),
        x = 4400.0,
        y = 4000.0,
      )
    joinerEngine.updateRemotePilots(listOf(remoteHost), currentUid = "aaa_joiner")
    assertFalse(
      "Newly joined player with smaller UID must defer host election during 2.5s join grace window",
      joinerEngine.isLocalObjectiveHost("aaa_joiner"),
    )

    assertTrue("Build version must be at least 184", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 184)
    assertTrue("Changelog must retain Build #184", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 184 })
  }

  @Test
  fun build189_snappyTtkValues_andAntiStuckBotRecovery() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()

    // 1. Verify Build #189 TTK primary weapon damages and passive Flux recharge trim
    assertEquals(135f, RiftCodex.getPrimaryWeaponStats("LIGHT_PULSE").damagePerBolt, 0.01f)
    assertEquals(68f, RiftCodex.getPrimaryWeaponStats("ION_NEEDLER").damagePerBolt, 0.01f)
    assertEquals(46f, RiftCodex.getPrimaryWeaponStats("TWIN_SCATTER").damagePerBolt, 0.01f)
    assertEquals(80f, RiftCodex.getPrimaryWeaponStats("ANGLED_PULSE").damagePerBolt, 0.01f)
    assertEquals(53f, RiftCodex.getPrimaryWeaponStats("TRI_PRISM").damagePerBolt, 0.01f)
    assertEquals(124f, RiftCodex.getPrimaryWeaponStats("HEAVY_PLASMA").damagePerBolt, 0.01f)
    assertEquals(175f, RiftCodex.getPrimaryWeaponStats("SNIPER_RAIL").damagePerBolt, 0.01f)
    assertEquals(78f, RiftCodex.getPrimaryWeaponStats("PARALLEL_AUTOCANNON").damagePerBolt, 0.01f)
    assertEquals(210f, RiftCodex.BASE_RECHARGE, 0.01f)
    assertEquals(7f, RiftCodex.RECHARGE_PER_PT, 0.01f)

    // 2. Verify low-Flux bot outside safeR * 2.25f disengages cleanly without diving into Sanctuary ban perimeter
    val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    engine.greens.clear()
    engine.anomalies.clear()
    val bot = engine.ships.first { !it.isLocalPlayer && it.respawnTimer <= 0f }
    val safeR = engine.getSafeZoneRadius()
    bot.inSafeZone = false
    bot.wasInSafeZone = false
    bot.safeZoneLockoutTimer = 0f
    bot.unstickTimer = 0f
    bot.x = engine.arenaCenterX + safeR * 2.40f
    bot.y = engine.arenaCenterY
    bot.vx = 0f
    bot.vy = 0f
    bot.aiLastAnchorX = bot.x
    bot.aiLastAnchorY = bot.y
    bot.aiStuckCheckTimer = 0f
    bot.flux = bot.maxFlux * 0.16f
    bot.canFire = true
    val startDistFromCenter = kotlin.math.hypot(bot.x - engine.arenaCenterX, bot.y - engine.arenaCenterY)
    repeat(6) { engine.stepSimulation(0.04f) }
    val endDistFromCenter = kotlin.math.hypot(bot.x - engine.arenaCenterX, bot.y - engine.arenaCenterY)
    assertFalse(
      "Low-Flux bot must NOT dive inward into Sanctuary ban perimeter",
      engine.isWithinBotBanPerimeter(bot.x, bot.y),
    )
    assertTrue(
      "Low-Flux bot must maintain or expand distance outside Sanctuary ban perimeter (start=$startDistFromCenter, end=$endDistFromCenter)",
      endDistFromCenter >= startDistFromCenter - 15f,
    )

    // 3. Verify active stall detector triggers unstick escape velocity for stationary bots
    bot.x = engine.arenaCenterX + safeR * 3.1f
    bot.y = engine.arenaCenterY + 320f
    bot.vx = 0f
    bot.vy = 0f
    bot.flux = bot.maxFlux
    bot.unstickTimer = 0f
    bot.inSafeZone = false
    bot.aiLastAnchorX = bot.x
    bot.aiLastAnchorY = bot.y
    bot.aiStuckCheckTimer = 0.98f
    engine.stepSimulation(0.05f)
    val escapeSpeed = kotlin.math.hypot(bot.vx, bot.vy)
    assertTrue("Stalled bot must trigger unstickTimer > 0.5s (actual=${bot.unstickTimer})", bot.unstickTimer > 0.5f)
    assertTrue("Stalled bot must receive immediate open-space escape velocity (actual=$escapeSpeed)", escapeSpeed > 120f)

    assertTrue("Build version must be at least 189", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 189)
    assertTrue("Changelog must retain Build #189", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 189 })
  }

  @Test
  fun build192_swarmDamageRebalance_practiceBotPause_andAimableLance() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.walls.clear()
    testEngine.anomalies.clear()

    // 1. Verify Swarm Drones spawns 5 drones at 220f base damage and >= 620f launch speed
    val p = testEngine.localPlayer
    p.x = 2000f
    p.y = 2000f
    p.angle = 0f
    p.weaponAngle = 0f
    p.canFire = true
    p.flux = p.maxFlux
    testEngine.swarmDrones.clear()
    p.specialWeaponType = "SWARM_DRONES"
    p.specialWeaponCharges = 1
    testEngine.activateUtility("SPECIAL")
    assertEquals(5, testEngine.swarmDrones.size)
    val swarmDrone = testEngine.swarmDrones.first()
    assertEquals(220f, swarmDrone.damage, 0.5f)
    assertTrue("Swarm drone speed must be >= 620 px/s", hypot(swarmDrone.vx, swarmDrone.vy) >= 619f)

    // 2. Verify Free Practice Rift auto-spawns >= 1 bot, togglePracticeBotsPaused freezes movement, and paused bots take full damage
    testEngine.enterEphemeralPracticeRift(startTutorial = false)
    assertFalse("Free Practice Rift must not activate tutorial overlay", testEngine.practiceTutorialActive)
    assertTrue("Free Practice Rift must auto-spawn >= 1 bot", testEngine.activePracticeBotCount() >= 1)
    val pausedNow = testEngine.togglePracticeBotsPaused()
    assertTrue("togglePracticeBotsPaused() must pause bots", pausedNow)
    assertTrue("practiceBotsPaused flag must be true", testEngine.practiceBotsPaused)
    val targetBot = testEngine.ships.first { !it.isLocalPlayer && it.respawnTimer <= 0f }
    val startX = targetBot.x
    val startY = targetBot.y
    targetBot.vx = 180f
    targetBot.vy = -120f
    val startFlux = targetBot.flux
    testEngine.stepSimulation(0.20f)
    assertEquals(0f, targetBot.vx, 0.001f)
    assertEquals(0f, targetBot.vy, 0.001f)
    assertEquals(startX, targetBot.x, 0.5f)
    assertEquals(startY, targetBot.y, 0.5f)
    targetBot.phaseShieldTimer = 0f
    testEngine.applyProjectileDamage(
      target = targetBot,
      attackerId = testEngine.localPlayer.id,
      attackerIsHuman = true,
      rawDamage = 220f,
      impactAngle = 0f,
    )
    assertTrue("Paused Practice Rift bot must still take full damage", targetBot.flux < startFlux - 100f)

    // 3. Verify Lance Beam initializes beamAimAngle and steers continuously from bombStickAngle
    val local = testEngine.localPlayer
    local.canFire = true
    local.flux = local.maxFlux
    local.specialWeaponType = "LANCE_BEAM"
    local.specialWeaponCharges = 1
    testEngine.activateUtility("SPECIAL", explicitAimAngle = 1.57f)
    assertTrue("Lance Beam must be active", local.lanceBeamActive)
    assertTrue("Lance Beam must enable beamAimActive", local.beamAimActive)
    assertEquals(1.57f, local.beamAimAngle, 0.01f)
    testEngine.bombStickActive = true
    testEngine.bombStickAngle = -1.57f
    testEngine.stepSimulation(0.05f)
    assertEquals(-1.57f, local.beamAimAngle, 0.01f)

    assertTrue("Build version must be at least 194", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 194)
    assertTrue("Changelog must contain Build #192", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 192 })
    assertTrue("Changelog must contain Build #193", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 193 })
    assertTrue("Changelog must contain Build #194", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 194 })
  }

  @Test
  fun build195_threeTierCombatRegen_closedBuffConservation_andFluxCoreBotSync() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.walls.clear()
    testEngine.anomalies.clear()

    // 1. Verify 3-tier combat Flux regen: 100% idle > 50% attacking > 25% taking fire
    val p = testEngine.localPlayer
    p.x = 1200f
    p.y = 1200f
    p.respawnTimer = 0f
    p.empTimer = 0f
    p.phaseShieldTimer = 0f
    p.canFire = true
    p.primaryAttackRegenTimer = 0f
    p.damagedRegenTimer = 0f
    p.flux = p.maxFlux * 0.40f
    val beforeIdle = p.flux
    testEngine.stepSimulation(0.10f)
    val idleGain = p.flux - beforeIdle

    p.primaryAttackRegenTimer = 0.85f
    p.damagedRegenTimer = 0f
    p.flux = p.maxFlux * 0.40f
    val beforeAttack = p.flux
    testEngine.stepSimulation(0.10f)
    val attackGain = p.flux - beforeAttack

    p.primaryAttackRegenTimer = 0f
    p.damagedRegenTimer = 1.50f
    p.flux = p.maxFlux * 0.40f
    val beforeDamaged = p.flux
    testEngine.stepSimulation(0.10f)
    val damagedGain = p.flux - beforeDamaged

    assertTrue("Idle Flux regen ($idleGain) must exceed 50% attacking regen ($attackGain)", idleGain > attackGain * 1.5f)
    assertTrue("Attacking 50% regen ($attackGain) must exceed 25% damaged regen ($damagedGain)", attackGain > damagedGain * 1.5f)
    assertTrue("Damaged 25% regen ($damagedGain) must remain positive", damagedGain > 0f)

    // 2. Verify closed 2x-ships buff conservation & drop-on-death release
    val victimBot = testEngine.ships.first { !it.isLocalPlayer && it.respawnTimer <= 0f }
    victimBot.x = 1350f
    victimBot.y = 1350f
    victimBot.phaseShieldTimer = 0f
    victimBot.flux = 40f
    victimBot.specialWeaponType = "SWARM_DRONES"
    victimBot.specialWeaponCharges = 2
    victimBot.specialWeaponStacks = 2
    victimBot.hasBouncingBulletsUpgrade = true
    assertEquals(testEngine.ships.size * 2, testEngine.computeTotalRiftBuffBudget())
    assertTrue("Victim bot must hold >= 3 counted buffs before death", testEngine.countHeldBuffs(victimBot) >= 3)
    testEngine.greens.clear()
    testEngine.pendingBuffSpawns.clear()
    testEngine.applyProjectileDamage(
      target = victimBot,
      attackerId = p.id,
      attackerIsHuman = true,
      rawDamage = 600f,
      impactAngle = 0f,
    )
    assertTrue(
      "Eliminated buff-carrying ship must release crates back into the playfield (greens=${testEngine.greens.size})",
      testEngine.greens.size >= 2,
    )
    assertTrue(
      "Released playfield crates (${testEngine.greens.size}) must obey 2x-ships conservation cap (${testEngine.computeTotalRiftBuffBudget()})",
      testEngine.greens.size + testEngine.countTotalHeldBuffsInRift() <= testEngine.computeTotalRiftBuffBudget(),
    )

    // 3. Verify Flux Core carrier strict entity-ID matching (no shipId aliasing) & host BOT_HIT relay
    testEngine.deployToRankedMode(RankedGameMode.FLUX_CORE)
    val carrier = testEngine.localPlayer
    val sameHullBot = testEngine.ships.first { !it.isLocalPlayer }
    sameHullBot.x = 1350f
    sameHullBot.y = 1350f
    sameHullBot.shipId = carrier.shipId
    sameHullBot.spec = carrier.spec
    sameHullBot.respawnTimer = 0f
    sameHullBot.phaseShieldTimer = 0f
    testEngine.fluxCoreCarrierEntityId = carrier.id
    testEngine.fluxCoreOrb.overchargeTier = 10
    assertNotEquals("Carrier and same-hull bot must have distinct entity IDs", carrier.id, sameHullBot.id)
    assertEquals(carrier.id, testEngine.fluxCoreCarrierEntityId)

    val botFluxBefore = sameHullBot.flux
    testEngine.applyIncomingCombatEvents(
      events =
        listOf(
          com.example.data.SectorCombatEvent(
            id = "evt_bot_hit_195",
            sectorId = testEngine.activeMatchSectorTag(),
            senderUid = "remote_human_alpha",
            senderCallsign = "ALLY_TEST",
            targetUid = sameHullBot.id,
            eventType = "BOT_HIT",
            damage = 180L,
            weaponLabel = "Plasma Cannon",
            createdAtMs = System.currentTimeMillis(),
          )
        ),
      currentUid = "local_host_uid",
    )
    assertTrue(
      "Host engine must apply inbound BOT_HIT damage to matching bot entity",
      sameHullBot.flux < botFluxBefore - 100f,
    )
  }

  @Test
  fun build201_rsiNextLaunchOutbox_deadTapRageClustering_andFailsafeGate() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val prefs = LocalPilotPrefs(ctx)

    // 1. Verify CompletedShipLifeRecord & RsiControlAndPerfSnapshot JSON round-trips
    val lifeRecord =
      com.example.data.CompletedShipLifeRecord(
        timestampMs = 1_760_000_000_000L,
        shipId = 10,
        shipName = "RIFT FRAME",
        isLocalPilot = true,
        isHuman = true,
        callsign = "TESTPILOT",
        modeId = "SECTOR_CONVERGENCE",
        aliveDurationSec = 95f,
        endReason = "ELIMINATED",
        killsInLife = 4,
        damageDealtInLife = 3400f,
        damageTakenInLife = 1900f,
        buildVersion = 201,
        primaryArchetype = "RAIL_BEAM",
        secondaryType = "SWARM_DRONES",
        riftFrameBuildCode = "S12/T10/R10/F18/G14",
        shotsFired = 40,
        shotsHit = 22,
        accuracyPct = 55,
        pvpKillsInLife = 2,
        botKillsInLife = 2,
        secondaryUses = 3,
        specialUses = 1,
        repelUses = 2,
        bankShotHits = 4,
        buffsCollectedInLife = 3,
        heldBuffsAtDeath = 1,
        avgDuelSec = 6.4f,
        fluxStarvedSec = 2.1f,
        regenIdleSec = 41.0f,
        regenAttackSec = 29.0f,
        regenDamagedSec = 18.0f,
        regenEmpSec = 1.2f,
        killerShipId = 6,
        killerShipName = "UMBRA",
        killerWeaponLabel = "Rail Cannon",
        humanCountInMatch = 3,
        botCountInMatch = 5,
        resonanceBracket = 300,
      )
    val parsedLife = com.example.data.CompletedShipLifeRecord.fromJson(lifeRecord.toJson())
    assertNotNull(parsedLife)
    assertEquals(201, parsedLife.buildVersion)
    assertEquals("S12/T10/R10/F18/G14", parsedLife.riftFrameBuildCode)
    assertEquals(55, parsedLife.accuracyPct)
    assertEquals("UMBRA", parsedLife.killerShipName)
    assertEquals(4, parsedLife.bankShotHits)

    // 2. Verify dead-tap detection, rage-tap clustering, and compact <= 220 char rolling tap sequence
    val t1 = prefs.recordHubTapWithOutcome(0.42f, 0.51f, "HANGAR_BAY", "LEFT_SHELF_UPPER_HANGAR_BAY", stateChanged = false)
    val t2 = prefs.recordHubTapWithOutcome(0.43f, 0.52f, "HANGAR_BAY", "LEFT_SHELF_UPPER_HANGAR_BAY", stateChanged = false)
    val t3 = prefs.recordHubTapWithOutcome(0.425f, 0.515f, "HANGAR_BAY", "LEFT_SHELF_UPPER_HANGAR_BAY", stateChanged = true)
    assertTrue("Unchanged UI state tap must be flagged as dead tap", t1.isDeadTap)
    assertTrue("Second rapid tap near same coordinate must increment rageRepeatCount", t2.rageRepeatCount >= 2)
    assertTrue("Third rapid tap near same coordinate must cluster rageRepeatCount >= 3", t3.rageRepeatCount >= 3)
    assertFalse("State-changing tap must not be flagged as dead tap", t3.isDeadTap)
    assertTrue("Rolling tap sequence must be populated and <= 220 chars", t3.tapSequenceString.isNotBlank() && t3.tapSequenceString.length <= 220)

    // 3. Verify local-first session sealing on simulated next launch, <= 26 KB cap, and clear on ack
    prefs.recordCompletedShipLife(lifeRecord, uid = "pilot_201")
    prefs.mergePerfSnapshotIntoActiveRsiSession(
      com.example.data.RsiControlAndPerfSnapshot(
        combatMissTaps = 3,
        secondaryDragAims = 5,
        secondaryQuickTaps = 2,
        secondaryCancels = 1,
        avgFps = 59.2f,
        minFps = 51,
        lowFpsPct = 2.0f,
        welcomeChoice = "GUIDED_TUTORIAL",
        maxHubGuideStep = 4,
      )
    )
    val sealed =
      prefs.sealPreviousSessionForNextLaunch(
        callsign = "TESTPILOT",
        uid = "pilot_201",
        buildVersion = 201,
        currentSessionId = "simulated_next_launch_session_201",
      )
    assertTrue("Previous active session with data must seal into next-launch outbox", sealed)
    val outboxJson = prefs.peekPendingRsiOutboxJson()
    assertNotNull("Pending RSI outbox JSON must exist after sealing", outboxJson)
    assertTrue(
      "Sealed RSI outbox JSON must stay <= 26,000 UTF-8 bytes",
      outboxJson!!.toByteArray(Charsets.UTF_8).size <= 26_000,
    )
    val parsedOutbox = org.json.JSONObject(outboxJson)
    assertEquals(201, parsedOutbox.optInt("buildVersion"))
    assertTrue("Outbox must contain lives array", parsedOutbox.optJSONArray("lives")!!.length() >= 1)
    assertTrue("Outbox must contain taps array", parsedOutbox.optJSONArray("taps")!!.length() >= 1)

    val nowMs = System.currentTimeMillis()
    prefs.clearPendingRsiOutboxOnAck(nowMs)
    assertNull("Pending outbox must clear after Drive ACK", prefs.peekPendingRsiOutboxJson())
    assertTrue("Daily upload counter must increment after ACK", prefs.getRsiDailyUploadCount(nowMs) >= 1)

    // 4. Verify RsiTelemetryGate AUTO (<= 25 pilots vs > 25), OFF, FORCE_ON, and midnight PT quota pause
    prefs.setRsiTelemetryMode(com.example.data.RsiTelemetryMode.AUTO)
    val gateAutoOk = prefs.evaluateRsiGateStatus(nowMs = nowMs, activeOnlinePilots = 12)
    assertTrue("AUTO mode must allow upload at 12 online pilots", gateAutoOk.isUploadAllowed)

    val gateAutoHighTraffic = prefs.evaluateRsiGateStatus(nowMs = nowMs, activeOnlinePilots = 26)
    assertFalse("AUTO mode must auto-pause above 25 online pilots", gateAutoHighTraffic.isUploadAllowed)

    prefs.setRsiTelemetryMode(com.example.data.RsiTelemetryMode.OFF)
    val gateOff = prefs.evaluateRsiGateStatus(nowMs = nowMs, activeOnlinePilots = 1)
    assertFalse("OFF mode must block uploads", gateOff.isUploadAllowed)
    assertEquals("OFF BY ARCHITECT", gateOff.pausedReason)

    prefs.setRsiTelemetryMode(com.example.data.RsiTelemetryMode.FORCE_ON)
    val gateForceOn = prefs.evaluateRsiGateStatus(nowMs = nowMs, activeOnlinePilots = 40)
    assertTrue("FORCE_ON must override high-traffic auto pause", gateForceOn.isUploadAllowed)

    prefs.tripRsiQuotaPauseUntilMidnightPt("DRIVE QUOTA BACKOFF", nowMs = nowMs)
    val gateQuotaPaused = prefs.evaluateRsiGateStatus(nowMs = nowMs, activeOnlinePilots = 1)
    assertFalse("Quota pause must halt uploads until midnight PT even under FORCE_ON", gateQuotaPaused.isUploadAllowed)
    assertTrue("Quota pause timestamp must be in the future", gateQuotaPaused.pausedUntilMs > nowMs)

    // 5. Verify version lockstep & cumulative changelog preservation
    assertTrue("Build version must be at least 201", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 201)
    assertTrue("Changelog must contain Build #198", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 198 })
    assertTrue("Changelog must contain Build #199", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 199 })
    assertTrue("Changelog must contain Build #200", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 200 })
    assertTrue("Changelog must contain Build #201", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 201 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build202_closedCrateEconomy_plasmaRiftDrop_practiceFloor_andBotAntiHoard() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))

    // 1. Practice Rift enforces >= 12 buff budget floor and does NOT pop existing playfield crates mid-flight
    testEngine.enterEphemeralPracticeRift(startTutorial = false)
    testEngine.walls.clear()
    testEngine.anomalies.clear()
    val practiceBudget = testEngine.computeTotalRiftBuffBudget()
    assertTrue("Practice Rift must maintain at least a 12-buff floor (was $practiceBudget)", practiceBudget >= 12)
    val player = testEngine.localPlayer
    player.x = 1400f
    player.y = 1400f
    player.respawnTimer = 0f
    player.specialWeaponType = "CHAKRAM"
    player.specialWeaponCharges = 2
    player.specialWeaponStacks = 2
    player.hasBouncingBulletsUpgrade = true
    player.speedOverchargeStacks = 2
    player.thrustOverchargeStacks = 2
    val cratesBeforeStep = testEngine.greens.size
    assertTrue("Practice Rift should have playfield crates present before stepping", cratesBeforeStep > 0)
    // Even if held + playfield temporarily exceeds budget, stepSimulation must never pop existing crates mid-flight
    val excessBefore = testEngine.greens.size + testEngine.countTotalHeldBuffsInRift()
    testEngine.stepSimulation(0.05f)
    assertTrue(
      "Existing playfield crates must not vanish mid-flight (before=$cratesBeforeStep, after=${testEngine.greens.size}, excessBefore=$excessBefore)",
      testEngine.greens.size >= cratesBeforeStep - 1 && testEngine.greens.size > 0,
    )

    // 2. Pending buff spawns must not inflate when playfield is already at or above available slots
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.walls.clear()
    testEngine.anomalies.clear()
    val availableAtStart = testEngine.computeAvailablePlayfieldCrateSlots()
    assertTrue("Ranked mode must expose positive available crate slots", availableAtStart >= 6)
    testEngine.pendingBuffSpawns.clear()
    repeat(6) { testEngine.pendingBuffSpawns.add(1.0f) }
    testEngine.stepSimulation(0.05f)
    assertTrue(
      "pendingBuffSpawns (${testEngine.pendingBuffSpawns.size}) must be trimmed to remaining free slots",
      testEngine.greens.size + testEngine.pendingBuffSpawns.size <= testEngine.computeAvailablePlayfieldCrateSlots() + 2,
    )

    // 3. Projectile kill drops first released crate visibly near wreckage
    val projVictim = testEngine.ships.first { !it.isLocalPlayer && it.respawnTimer <= 0f }
    val vx = 1450f
    val vy = 1450f
    projVictim.x = vx
    projVictim.y = vy
    projVictim.phaseShieldTimer = 0f
    projVictim.flux = 30f
    projVictim.specialWeaponType = "PLASMA_SHIELD"
    projVictim.specialWeaponCharges = 1
    projVictim.specialWeaponStacks = 1
    projVictim.hasBouncingBulletsUpgrade = true
    testEngine.greens.clear()
    testEngine.pendingBuffSpawns.clear()
    testEngine.applyProjectileDamage(
      target = projVictim,
      attackerId = testEngine.localPlayer.id,
      attackerIsHuman = true,
      rawDamage = 600f,
      impactAngle = 0f,
    )
    assertTrue(
      "Projectile elimination of buffed ship must drop a visible crate near wreckage",
      testEngine.greens.any { kotlin.math.hypot(it.x - vx, it.y - vy) < 260f },
    )
    assertEquals("Eliminated ship held buffs must reset to 0", 0, testEngine.countHeldBuffs(projVictim))

    // 4. Plasma Rift shear kill resets held buffs and drops a visible crate near wreckage
    val riftVictim = testEngine.ships.first { !it.isLocalPlayer && it.id != projVictim.id && it.respawnTimer <= 0f }
    val rx = 1700f
    val ry = 1700f
    riftVictim.x = rx
    riftVictim.y = ry
    riftVictim.vx = 0f
    riftVictim.vy = 0f
    riftVictim.respawnTimer = 0f
    riftVictim.phaseShieldTimer = 0f
    riftVictim.plasmaRiftTickTimer = 0f
    riftVictim.flux = 5f
    riftVictim.specialWeaponType = "FLUX_REGEN_AOE"
    riftVictim.specialWeaponCharges = 1
    riftVictim.specialWeaponStacks = 1
    riftVictim.speedOverchargeStacks = 2
    testEngine.greens.clear()
    testEngine.pendingBuffSpawns.clear()
    testEngine.anomalies.clear()
    testEngine.anomalies.add(
      SpatialAnomalyEntity(
        id = "test_plasma_rift_202",
        type = AnomalyType.PLASMA_RIFT,
        x = rx,
        y = ry,
        physicalRadius = 180f,
        life = 20f,
        maxLife = 20f,
      )
    )
    testEngine.stepSimulation(0.05f)
    assertTrue("Ship inside Plasma Rift at low Flux must be eliminated by shear", riftVictim.respawnTimer > 0f)
    assertEquals("Plasma Rift kill must reset held buffs to 0", 0, testEngine.countHeldBuffs(riftVictim))
    assertTrue(
      "Plasma Rift kill of buffed ship must drop a visible crate safely outside the Plasma Rift rim (greens=${testEngine.greens.size})",
      testEngine.greens.any { kotlin.math.hypot(it.x - rx, it.y - ry) < 420f },
    )

    // 5. Google Drive diagnostic uploader returns clean detail string when unconfigured
    val uploadDiag =
      kotlinx.coroutines.runBlocking {
        com.example.data.RiftTelemetryUploader.uploadSessionToGoogleDriveDetailed(
          uid = "pilot_202",
          payloadJson = "{}",
          webhookUrl = "",
          token = "",
        )
      }
    assertFalse("Blank webhook URL must return ok=false", uploadDiag.ok)
    assertTrue("Diagnostic detail must be non-blank", uploadDiag.detail.isNotBlank())

    // 6. Version & cumulative changelog lockstep for Builds #202-#204
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 204", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 204)
    assertTrue("Changelog must contain Build #202", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 202 })
    assertTrue("Changelog must contain Build #203", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 203 })
    assertTrue("Changelog must contain Build #204", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 204 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build217_fractureMode_ruinedStation_andCenterFluxBoost() {
    assertEquals(RankedGameMode.FRACTURE, RankedGameMode.fromId("FRACTURE"))
    assertEquals(RankedGameMode.FRACTURE, RankedGameMode.fromId("TRENCH"))

    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)

    assertTrue("Fracture rules must be active", testEngine.isFractureRulesActive())
    assertTrue("Fracture must be a team-based ranked mode", testEngine.isTeamBasedRankedMode())
    assertFalse("Fracture must disable central Sanctuary", testEngine.hasActiveSafeZone())
    assertTrue(
      "Fracture must generate ruined concentric-ring station walls",
      testEngine.fractureStationWalls.isNotEmpty(),
    )

    // Linked North (top-left) / South (bottom-right) Phase Rift coordinates are offset from cross-map lanes
    assertEquals(testEngine.arenaCenterX - testEngine.arenaRadius * 0.398f, testEngine.fractureNorthRiftX, 0.5f)
    assertEquals(testEngine.arenaCenterY - testEngine.arenaRadius * 0.398f, testEngine.fractureNorthRiftY, 0.5f)
    assertEquals(testEngine.arenaCenterX + testEngine.arenaRadius * 0.398f, testEngine.fractureSouthRiftX, 0.5f)
    assertEquals(testEngine.arenaCenterY + testEngine.arenaRadius * 0.398f, testEngine.fractureSouthRiftY, 0.5f)

    // Place Freq 0 local pilot inside contested center ring and move all other ships outside center ring
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val holder = testEngine.localPlayer
    holder.freq = 0
    holder.respawnTimer = 0f
    holder.x = cx
    holder.y = cy
    holder.vx = 0f
    holder.vy = 0f

    for (s in testEngine.ships) {
      if (s.id == holder.id) continue
      s.respawnTimer = 0f
      s.x = cx + testEngine.fractureCenterRadius + 750f
      s.y = cy
      s.vx = 0f
      s.vy = 0f
    }

    testEngine.stepSimulation(0.05f)

    assertEquals("Uncontested Freq 0 pilot at center must hold Fracture center ring", 0, testEngine.fractureHolderFreq)
    assertFalse("Uncontested Fracture center ring must not be marked contested", testEngine.fractureIsContested)
    assertEquals(
      "Holding team inside center ring must receive 1.35x Flux recharge boost",
      1.35f,
      testEngine.fractureFluxRechargeBoostForShip(holder),
      0.001f,
    )

    val enemy =
      requireNotNull(testEngine.ships.firstOrNull { it.id != holder.id && it.freq == 1 }) {
        "Fracture 5v5 must spawn opposing team ships"
      }
    enemy.x = cx
    enemy.y = cy
    assertEquals(
      "Enemy ship must not receive holding team's Flux recharge boost",
      1.0f,
      testEngine.fractureFluxRechargeBoostForShip(enemy),
      0.001f,
    )

    val outsideAlly =
      requireNotNull(testEngine.ships.firstOrNull { it.id != holder.id && it.freq == 0 }) {
        "Fracture 5v5 must spawn allied ships"
      }
    outsideAlly.x = cx + testEngine.fractureCenterRadius * 1.6f
    outsideAlly.y = cy
    assertEquals(
      "Holding-team ally outside center ring radius must not receive Flux recharge boost",
      1.0f,
      testEngine.fractureFluxRechargeBoostForShip(outsideAlly),
      0.001f,
    )

    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 217", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 217)
    assertTrue("Changelog must contain Build #217", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 217 })
  }

  @Test
  fun build218_fractureMode_hudAndCodexSync() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 3)

    // Confirm Fracture +35% Flux recharge anchor predicate holds strictly for the owning team inside the center ring
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val pilot = testEngine.localPlayer
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.x = cx
    pilot.y = cy
    for (s in testEngine.ships) {
      if (s.id == pilot.id) continue
      s.x = cx - testEngine.fractureCenterRadius - 800f
      s.y = cy
    }
    testEngine.stepSimulation(0.05f)
    assertEquals(1.35f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)
    pilot.x = cx + testEngine.fractureCenterRadius * 1.5f
    assertEquals(1.0f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)

    // Confirm RIFT AI ground truth is synced with Fracture Mode and Mirrored Bottom Flux Bars
    val aiPrompt = RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION
    assertTrue("RIFT AI prompt must document Fracture mode", aiPrompt.contains("Fracture", ignoreCase = true))
    assertTrue("RIFT AI prompt must document +35% Flux recharge boost", aiPrompt.contains("+35% Flux recharge", ignoreCase = true))
    assertTrue(
      "RIFT AI prompt must document Mirrored Bottom Flux Bars",
      aiPrompt.contains("Mirrored Bottom Flux Bars", ignoreCase = true),
    )

    // Version lockstep and cumulative changelog for Build #218
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 218", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 218)
    assertTrue("Changelog must contain Build #217", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 217 })
    assertTrue("Changelog must contain Build #218", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 218 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build219_umbraNanites_stackCapAndDoT() {
    // 1. Verify NANITE_SWARM canonical primary spec and Umbra (#6) / Rift Frame parity
    val naniteStats = RiftCodex.getPrimaryWeaponStats("NANITE_SWARM")
    assertEquals("NANITE_SWARM", naniteStats.id)
    assertEquals("Nanites", naniteStats.title)
    assertEquals("NANITES", naniteStats.shortLabel)
    assertEquals(12, naniteStats.pointCost)
    assertEquals(2, naniteStats.streams)
    assertEquals(26f, naniteStats.damagePerBolt, 0.01f)
    assertEquals(0.14f, naniteStats.cooldown, 0.001f)
    assertEquals(14f, naniteStats.fluxCost, 0.01f)
    assertEquals(980f, naniteStats.speed, 0.01f)
    assertEquals(0.035f, naniteStats.spreadRad, 0.001f)
    assertEquals(0, naniteStats.bounces)
    assertTrue(
      "Rift Frame PRIMARY_OPTIONS must include NANITE_SWARM",
      CustomShipLoadoutSlot.PRIMARY_OPTIONS.any { it.id == "NANITE_SWARM" },
    )

    RiftCodex.resetShipsToDefaults()
    val umbra = RiftCodex.getShipById(6)
    assertEquals("NANITE_SWARM", RiftCodex.resolvePrimaryArchetypeForSpec(umbra))
    assertEquals("Nanites", umbra.primaryTitle)
    assertEquals("NANITES", umbra.primaryShortLabel)
    assertEquals(12, umbra.primaryPts)
    assertEquals(26f, umbra.primaryDamage, 0.01f)
    assertEquals("CLOAK_EMP", umbra.bombType)
    assertEquals("Umbra must maintain exact 100-Point Parity", 100, umbra.totalAllocatedPoints)

    // 2. Verify live NANITE_SWARM projectile hits apply +1 stack up to hard cap of 6, blocked by Emergence Shield
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.walls.clear()
    testEngine.anomalies.clear()
    testEngine.greens.clear()

    val attacker = testEngine.localPlayer
    val target = testEngine.ships.first { !it.isLocalPlayer && it.respawnTimer <= 0f }.copy(isHuman = true)
    testEngine.ships.clear()
    testEngine.ships.add(attacker)
    testEngine.ships.add(target)
    attacker.spec = umbra
    attacker.shipId = 6
    attacker.freq = 0
    attacker.respawnTimer = 0f
    attacker.phaseShieldTimer = 0f
    attacker.x = 1800f
    attacker.y = 1800f
    attacker.vx = 0f
    attacker.vy = 0f

    target.freq = 1
    target.respawnTimer = 0f
    target.x = 2000f
    target.y = 1800f
    target.vx = 0f
    target.vy = 0f
    target.maxFlux = 4000f
    target.flux = 4000f
    target.damageShieldStacks = 0
    target.empTimer = 0f
    target.phaseDashTimer = 0f

    // Emergence Shield must block Nanite stack application completely
    target.phaseShieldTimer = 2.0f
    testEngine.bullets.clear()
    testEngine.bullets.add(
      com.example.engine.BulletEntity(
        ownerId = attacker.id,
        ownerShipId = 6,
        ownerCallsign = attacker.callsign,
        ownerSyndicateTag = attacker.syndicateTag,
        ownerArmadaName = attacker.armadaName,
        ownerIsHuman = true,
        freq = attacker.freq,
        x = target.x,
        y = target.y,
        vx = 980f,
        vy = 0f,
        damage = 26f,
        bouncesLeft = 0,
        life = 1.5f,
        color = android.graphics.Color.CYAN,
        ownerShipLabel = "Umbra",
        weaponLabel = "Nanites",
        primaryArchetype = "NANITE_SWARM",
      )
    )
    testEngine.stepSimulation(0.01f)
    assertEquals("Emergence Shield must block Nanite stacks", 0, target.naniteStacks)

    // Unshielded hits add +1 stack per hit and clamp strictly at 6 stacks
    target.phaseShieldTimer = 0f
    repeat(10) {
      target.x = 2000f
      target.y = 1800f
      target.vx = 0f
      target.vy = 0f
      target.flux = 4000f
      testEngine.bullets.add(
        com.example.engine.BulletEntity(
          ownerId = attacker.id,
          ownerShipId = 6,
          ownerCallsign = attacker.callsign,
          ownerSyndicateTag = attacker.syndicateTag,
          ownerArmadaName = attacker.armadaName,
          ownerIsHuman = true,
          freq = attacker.freq,
          x = target.x,
          y = target.y,
          vx = 980f,
          vy = 0f,
          damage = 26f,
          bouncesLeft = 0,
          life = 1.5f,
          color = android.graphics.Color.CYAN,
          ownerShipLabel = "Umbra",
          weaponLabel = "Nanites",
          primaryArchetype = "NANITE_SWARM",
        )
      )
      testEngine.stepSimulation(0.01f)
    }
    assertEquals("Nanite stacks must clamp at hard cap of 6", 6, target.naniteStacks)
    assertTrue("Nanite duration must refresh close to 3.5s", target.naniteTimerSec >= 3.4f)
    assertTrue("Nanite hit must stamp 1.50s 25% Under Fire recharge timer", target.damagedRegenTimer >= 1.45f)

    // 3. Verify 6-stack DoT deals exact 108 DPS (54 per 0.50s tick) with EMP locking regen so net Flux loss is exact
    attacker.x = 5600f
    attacker.y = 5600f
    testEngine.bullets.clear()
    testEngine.bombs.clear()
    target.empTimer = 5.0f
    target.naniteTimerSec = 3.5f
    target.naniteTickAccumSec = 0f
    target.currentLifeDamageTaken = 0f
    target.flux = 3000f
    target.x = 2000f
    target.y = 1800f
    target.vx = 0f
    target.vy = 0f
    val fluxBeforeDoT = target.flux
    repeat(20) {
      target.x = 2000f
      target.y = 1800f
      target.vx = 0f
      target.vy = 0f
      target.gunTimer = 5.0f
      target.bombTimer = 5.0f
      target.afterburning = false
      testEngine.stepSimulation(0.05f)
    }
    val damageOverOneSecond = fluxBeforeDoT - target.flux
    assertEquals(
      "6-stack Nanites DoT must deal exact 108 DPS over 1.0s (2 ticks x 54f)",
      108f,
      damageOverOneSecond,
      0.5f,
    )
    assertEquals(
      "6-stack Nanites DoT recorded damage taken must be exact 108f",
      108f,
      target.currentLifeDamageTaken,
      0.5f,
    )
    assertTrue("Nanite DoT ticks must keep target in 25% damaged recharge tier", target.damagedRegenTimer >= 1.0f)

    // Stepping past remaining 2.5s must expire and clear Nanite stacks cleanly
    repeat(55) {
      target.x = 2000f
      target.y = 1800f
      target.vx = 0f
      target.vy = 0f
      target.gunTimer = 5.0f
      target.bombTimer = 5.0f
      target.afterburning = false
      testEngine.stepSimulation(0.05f)
    }
    assertEquals("Nanite stacks must clear when 3.5s timer expires", 0, target.naniteStacks)
    assertEquals("Nanite timer must reach 0f after expiry", 0f, target.naniteTimerSec, 0.001f)

    // 4. Verify RIFT AI ground truth & Build #219 version lockstep
    val aiPrompt = RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION
    assertTrue("RIFT AI prompt must document Umbra Nanites primary", aiPrompt.contains("Nanites", ignoreCase = true))
    assertTrue("RIFT AI prompt must document 108 DoT DPS cap", aiPrompt.contains("108 DoT DPS", ignoreCase = true))
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 219", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 219)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #219", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 219 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build221_fractureSolidBarriersAndCenterHold() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)

    // 1. Verify Fracture populates non-empty solid PERMANENT_BARRIER bulkheads inside walls with clean rebuilds
    val initialBarrierCount = testEngine.fractureStationWalls.size
    assertTrue("Fracture must populate solid symmetric bulkhead segments", initialBarrierCount >= 6)
    assertTrue(
      "Every Fracture bulkhead must be registered as a PERMANENT_BARRIER collider in walls",
      testEngine.fractureStationWalls.all { b ->
        b.style == com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER && testEngine.walls.contains(b)
      },
    )
    // Rebuilding the arena must clear stale barriers without duplicating them
    testEngine.generateSectorArena(testEngine.currentArenaSeed + 7)
    assertEquals(
      "Rebuilding Fracture layout must not accumulate stale barriers",
      initialBarrierCount,
      testEngine.fractureStationWalls.size,
    )
    assertEquals(
      "walls PERMANENT_BARRIER count must match fractureStationWalls 1:1",
      testEngine.fractureStationWalls.size,
      testEngine.walls.count { it.style == com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER },
    )

    // 2. Verify a Fracture barrier physically blocks ship movement across its center with elastic reflection
    val barrier = testEngine.fractureStationWalls.first()
    val barrierCx = barrier.x + barrier.w * 0.5f
    val barrierCy = barrier.y + barrier.h * 0.5f
    val pilot = testEngine.localPlayer
    testEngine.anomalies.clear()
    pilot.respawnTimer = 0f
    pilot.phaseShieldTimer = 0f
    pilot.afterburning = false
    pilot.x = barrier.x - pilot.radius - 3f
    pilot.y = barrierCy
    pilot.vx = 460f
    pilot.vy = 0f
    pilot.gunTimer = 5f
    pilot.bombTimer = 5f
    repeat(3) {
      testEngine.stepSimulation(0.04f)
    }
    assertTrue(
      "Solid Fracture barrier must prevent ship from crossing barrier center (ship.x=${pilot.x}, barrierCx=$barrierCx)",
      pilot.x < barrierCx,
    )
    assertTrue(
      "Impact against Fracture barrier left face must elastically reflect velocity negative (vx=${pilot.vx})",
      pilot.vx < 0f,
    )

    // 3. Verify 1.35f Flux boost for holding team inside fractureCenterRadius and 1.0f outside
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.x = cx
    pilot.y = cy
    pilot.vx = 0f
    pilot.vy = 0f
    for (s in testEngine.ships) {
      if (s.id == pilot.id) continue
      s.x = cx - testEngine.fractureCenterRadius - 900f
      s.y = cy
    }
    testEngine.stepSimulation(0.05f)
    assertEquals(1.35f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)
    pilot.x = cx + testEngine.fractureCenterRadius + 160f
    assertEquals(1.0f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)

    // 4. Verify Build #221 version lockstep and cumulative changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 221", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 221)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #221", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 221 })
    assertTrue("Changelog must preserve Build #220", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 220 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build222_activeTeamOverwatchCameraLock_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    val arenaView = com.example.engine.RiftArenaView(ctx, testEngine)
    arenaView.layout(0, 0, 960, 540)
    arenaView.overwatchCenterX = 480f
    arenaView.overwatchCenterY = 270f
    arenaView.overwatchRadiusPx = 220f

    // 1. Joined team match (Fracture) in Hub Overwatch must activate 1:1 ship-centered anti-cheat fog lock
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isEphemeralPracticeRift = false
    arenaView.isHubOverwatchMode = true
    assertTrue(
      "Joined Fracture team match in Hub Overwatch must enforce 1:1 ship-centered fog lock",
      arenaView.isTeamMatchOverwatchFogLockActive(),
    )
    val lockedZoom =
      arenaView.applyOverwatchTransformGesture(
        centroidScreenX = 480f,
        centroidScreenY = 270f,
        panDxPx = 140f,
        panDyPx = -95f,
        zoomChange = 2.5f,
      )
    assertEquals("Fog-locked team Overwatch must return 1.0f zoom", 1.0f, lockedZoom, 0.001f)
    assertEquals("Fog-locked team Overwatch must keep overwatchZoom at 1.0f", 1.0f, arenaView.overwatchZoom, 0.001f)
    assertEquals("Fog-locked team Overwatch must keep pan X at 0f", 0f, arenaView.overwatchPanWorldX, 0.001f)
    assertEquals("Fog-locked team Overwatch must keep pan Y at 0f", 0f, arenaView.overwatchPanWorldY, 0.001f)

    // 2. Unjoined Overwatch must preserve full-arena pinch-zoom & panning
    testEngine.hasJoinedMatch = false
    assertFalse(
      "Unjoined Hub Overwatch must not enable team anti-cheat fog lock",
      arenaView.isTeamMatchOverwatchFogLockActive(),
    )
    val unjoinedZoom =
      arenaView.applyOverwatchTransformGesture(
        centroidScreenX = 480f,
        centroidScreenY = 270f,
        panDxPx = 120f,
        panDyPx = -80f,
        zoomChange = 2.2f,
      )
    assertTrue("Unjoined Overwatch must allow zoom > 1.5x (got $unjoinedZoom)", unjoinedZoom > 1.5f)
    assertTrue(
      "Unjoined Overwatch must allow world panning when zoomed in",
      hypot(arenaView.overwatchPanWorldX, arenaView.overwatchPanWorldY) > 1f,
    )

    // 3. Joined FFA (Sector Convergence) must also preserve full-arena zoom & panning
    arenaView.resetOverwatchCamera()
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.hasJoinedMatch = true
    testEngine.isEphemeralPracticeRift = false
    arenaView.isHubOverwatchMode = true
    assertFalse(
      "Joined FFA Sector Convergence must not enable team anti-cheat fog lock",
      arenaView.isTeamMatchOverwatchFogLockActive(),
    )
    val ffaZoom =
      arenaView.applyOverwatchTransformGesture(
        centroidScreenX = 480f,
        centroidScreenY = 270f,
        panDxPx = 90f,
        panDyPx = 60f,
        zoomChange = 2.0f,
      )
    assertTrue("Joined FFA Overwatch must allow zoom > 1.5x (got $ffaZoom)", ffaZoom > 1.5f)

    // 4. Verify Build #222 version lockstep and cumulative changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 222", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 222)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #222", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 222 })
    assertTrue("Changelog must preserve Build #221", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 221 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build223_fractureMobaCapacitors_andMaskBarriers_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false
    testEngine.walls.retainAll { it.style == com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER }
    testEngine.brickWalls.clear()

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify West & East Capacitors exist at arenaCenterX +/- arenaRadius * 0.813f with 25,000 HP
    assertEquals(25000f, testEngine.fractureCapacitorMaxHp, 0.1f)
    assertEquals(cx - r * 0.813f, testEngine.fractureWestCapacitorX, 0.5f)
    assertEquals(cy, testEngine.fractureWestCapacitorY, 0.5f)
    assertEquals(cx + r * 0.813f, testEngine.fractureEastCapacitorX, 0.5f)
    assertEquals(cy, testEngine.fractureEastCapacitorY, 0.5f)
    assertEquals(25000f, testEngine.fractureWestCapacitorHp, 0.1f)
    assertEquals(25000f, testEngine.fractureEastCapacitorHp, 0.1f)

    // 2. Verify offset Phase Rifts (top-left and bottom-right) & no outer storm wall in Fracture
    assertEquals(cx - r * 0.398f, testEngine.fractureNorthRiftX, 0.5f)
    assertEquals(cy - r * 0.398f, testEngine.fractureNorthRiftY, 0.5f)
    assertEquals(cx + r * 0.398f, testEngine.fractureSouthRiftX, 0.5f)
    assertEquals(cy + r * 0.398f, testEngine.fractureSouthRiftY, 0.5f)
    assertFalse("Outer storm wall must be disabled in Fracture", testEngine.isOuterStormWallActive())

    // 3. Verify center ring gives 1.35f Flux boost with ZERO passive point tick generation
    val pilot = testEngine.localPlayer
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.x = cx
    pilot.y = cy
    pilot.vx = 0f
    pilot.vy = 0f
    for (s in testEngine.ships) {
      if (s.id == pilot.id) continue
      s.respawnTimer = 0f
      s.x = cx - r * 0.60f
      s.y = cy - r * 0.60f
      s.vx = 0f
      s.vy = 0f
    }
    testEngine.fractureWestScore = 0f
    testEngine.fractureEastScore = 0f
    repeat(10) {
      pilot.x = cx
      pilot.y = cy
      testEngine.stepSimulation(0.10f)
    }
    assertEquals("West team holding center must own center ring", 0, testEngine.fractureHolderFreq)
    assertEquals(1.35f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)
    assertEquals("Center ring must generate zero West score ticks", 0f, testEngine.fractureWestScore, 0.001f)
    assertEquals("Center ring must generate zero East score ticks", 0f, testEngine.fractureEastScore, 0.001f)

    // 4. Verify outer Rift storm wall is inactive while circular station hull contains ships cleanly
    pilot.x = cx + r + 120f
    pilot.y = cy - 420f
    pilot.vx = 200f
    pilot.vy = 0f
    val preHullFlux = pilot.flux
    testEngine.stepSimulation(0.05f)
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())
    assertTrue("Outer station hull must contain ships without storm-wall damage", pilot.flux >= preHullFlux - 1f)

    // 5. Verify destroying enemy East Capacitor wins match, awards +85 Shards & +30 Resonance, and resets Capacitor HP
    val startShards = testEngine.riftShards
    val startResonance = testEngine.liveResonance
    // Friendly fire against West Capacitor must deal 0 damage
    testEngine.damageFractureCapacitor(targetTeamFreq = 0, attacker = pilot, rawDamage = 5000f)
    assertEquals("Friendly fire must not damage own Capacitor", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)
    // Enemy damage against East Capacitor reduces HP and destroying it triggers victory + clean reset
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = pilot, rawDamage = 10000f)
    assertEquals(15000f, testEngine.fractureEastCapacitorHp, 0.1f)
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = pilot, rawDamage = 15000f)
    assertEquals("Destroying enemy Capacitor must award +85 Rift Shards", startShards + 85L, testEngine.riftShards)
    assertTrue("Destroying enemy Capacitor must award +30 Resonance", testEngine.liveResonance >= startResonance + 30)
    assertTrue(
      "Victory banner must announce Fracture Victory",
      testEngine.highBountyShutdownBanner?.contains("FRACTURE VICTORY", ignoreCase = true) == true,
    )
    // Advance past the 3.5s Capacitor destruction celebration hold so match reset completes
    repeat(36) { testEngine.stepSimulation(0.10f) }
    assertEquals("Capacitor HP must reset to 25,000 after match end", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)

    // 6. Verify solid Fracture bulkheads block movement while center Flux ring and middle lane remain unblocked
    val sampleWall = testEngine.fractureStationWalls.first()
    assertTrue(
      "circleIntersectsWalls must return true on solid Fracture bulkhead barriers",
      testEngine.circleIntersectsWalls(sampleWall.x + sampleWall.w * 0.5f, sampleWall.y + sampleWall.h * 0.5f, 24f),
    )
    assertFalse(
      "Protected center Flux ring must remain unblocked",
      testEngine.isFractureMaskCellBlocked(cx, cy),
    )
    assertFalse(
      "Protected middle cross-map lane must remain unblocked",
      testEngine.isFractureMaskCellBlocked(cx + r * 0.35f, cy),
    )

    // 7. Verify Build #223 version lockstep and cumulative changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 223", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 223)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #223", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 223 })
    assertTrue("Changelog must preserve Build #222", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 222 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build224_fractureMobaPatchVerification() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    assertTrue("Fracture rules must be active", testEngine.isFractureRulesActive())
    assertFalse("Outer Rift storm wall must be disabled in Fracture", testEngine.isOuterStormWallActive())

    // 1. Static offset Phase Rifts & zero random Playfield Rifts (no random spawns or Unstable merges)
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius
    assertTrue("Fracture must start with zero random Playfield Rifts", testEngine.anomalies.isEmpty())
    assertTrue("North Phase Rift must stay offset left/north of center push lane", testEngine.fractureNorthRiftX < cx && testEngine.fractureNorthRiftY < cy)
    assertTrue("South Phase Rift must stay offset right/south of center push lane", testEngine.fractureSouthRiftX > cx && testEngine.fractureSouthRiftY > cy)

    // Inject overlapping random rifts and step simulation: Fracture must clear them with zero merges/respawns
    testEngine.spawnSingleAnomaly(AnomalyType.PLASMA_RIFT)
    testEngine.spawnSingleAnomaly(AnomalyType.GRAVITY_RIFT)
    testEngine.stepSimulation(0.05f)
    assertTrue("Fracture must clear any stray random Playfield Rifts without merging or respawning", testEngine.anomalies.isEmpty())

    // 2. Center control ring grants +35% Flux recharge boost with ZERO point generation
    val pilot = testEngine.localPlayer
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.isCloaked = false
    pilot.x = cx
    pilot.y = cy
    for (s in testEngine.ships) {
      if (s.id != pilot.id) {
        s.x = cx + r * 0.55f
        s.y = cy + r * 0.35f
      }
    }
    testEngine.stepSimulation(0.5f)
    assertEquals("West team must hold center ring", 0, testEngine.fractureHolderFreq)
    assertFalse("Uncontested center hold must not be flagged contested", testEngine.fractureIsContested)
    assertEquals(1.35f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)
    assertEquals("Center ring must not add West score points", 0f, testEngine.fractureWestScore, 0.001f)
    assertEquals("Center ring must not add East score points", 0f, testEngine.fractureEastScore, 0.001f)

    // 3. No outer Rift storm wall damage in Fracture (circular station hull contains ships cleanly)
    pilot.x = cx + r + 150f
    pilot.y = cy - 380f
    pilot.vx = 180f
    pilot.vy = 0f
    val preOutsideFlux = pilot.flux
    testEngine.stepSimulation(0.05f)
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())
    assertTrue("Outer storm wall must not deal boundary damage in Fracture", pilot.flux >= preOutsideFlux - 1f)

    // 4. West & East Capacitor destruction win check, rewards, and clean HP reset
    val eastAttacker = testEngine.ships.firstOrNull { it.freq == 1 && !it.isLocalPlayer }
      ?: error("Expected at least one East ship in Fracture roster")
    testEngine.damageFractureCapacitor(targetTeamFreq = 0, attacker = eastAttacker, rawDamage = 4000f)
    assertEquals("East attacker must damage West Capacitor", 21000f, testEngine.fractureWestCapacitorHp, 0.1f)
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = eastAttacker, rawDamage = 4000f)
    assertEquals("East friendly fire must not damage East Capacitor", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)

    val startShards = testEngine.riftShards
    val startResonance = testEngine.liveResonance
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = pilot, rawDamage = 25000f)
    assertEquals("Destroying enemy Capacitor must award +85 Rift Shards", startShards + 85L, testEngine.riftShards)
    assertTrue("Destroying enemy Capacitor must award +30 Resonance", testEngine.liveResonance >= startResonance + 30)
    // Advance past the 3.5s celebration hold so Capacitors reset cleanly to 25,000
    repeat(36) { testEngine.stepSimulation(0.10f) }
    assertEquals("West Capacitor HP must reset to 25,000 after match end", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)
    assertEquals("East Capacitor HP must reset to 25,000 after match end", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)

    // 5. Verify Build #224 version lockstep and full Build #1..#224 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 224", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 224)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #224", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 224 })
    assertEquals(
      "Build #223 badgeLabel must be updated to FRACTURE MOBA",
      "FRACTURE MOBA",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 223 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build225_fractureThreeLanesOpen_outerHullSolid_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    assertTrue("Fracture rules must be active", testEngine.isFractureRulesActive())
    assertFalse("Outer Rift storm wall must be inactive in Fracture", testEngine.isOuterStormWallActive())

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Middle, Top, and Bottom lanes must be wide open and unblocked
    assertFalse(
      "Middle lane (arenaCenterX, arenaCenterY) must be open",
      testEngine.circleIntersectsWalls(cx, cy, 24f),
    )
    assertFalse(
      "Top lane (arenaCenterX, arenaCenterY - arenaRadius * 0.76f) must be open",
      testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f),
    )
    assertFalse(
      "Bottom lane (arenaCenterX, arenaCenterY + arenaRadius * 0.76f) must be open",
      testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f),
    )

    // 2. Outer circular station hull past arenaRadius - 40f must be solid/blocked
    assertTrue(
      "Outer station hull past arenaRadius - 40f (East) must be blocked",
      testEngine.circleIntersectsWalls(cx + r - 35f, cy, 24f),
    )
    assertTrue(
      "Outer station hull past arenaRadius - 40f (North) must be blocked",
      testEngine.circleIntersectsWalls(cx, cy - (r - 35f), 24f),
    )

    // 3. Build #225 version lockstep and full Build #1..#225 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 225", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 225)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #225", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 225 })
    assertEquals(
      "Build #224 badgeLabel must be updated to FRACTURE MOBA",
      "FRACTURE MOBA",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 224 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build226_fractureProcedural25dStation_hardLinedBulkheads_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify all 3 lanes (Top, Middle, Bottom) + center control ring remain open and passable
    assertFalse("Middle lane center must be open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Middle lane West approach must be open", testEngine.circleIntersectsWalls(cx - r * 0.42f, cy, 24f))
    assertFalse("Middle lane East approach must be open", testEngine.circleIntersectsWalls(cx + r * 0.42f, cy, 24f))
    assertFalse("Top lane must be open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Bottom lane must be open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))

    // 2. Verify solid outer circular station hull containment with zero outer Rift storm wall
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())
    assertTrue(
      "Outer circular station hull must block points past fractureOuterHullRadius",
      testEngine.circleIntersectsWalls(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    // 3. Verify active hard-lined fractureStationWalls cover/bank-shot bulkheads exist & collide
    assertTrue(
      "Fracture must populate >= 6 solid station bulkhead colliders (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    val bulkhead = testEngine.fractureStationWalls.first()
    assertTrue(
      "Fracture bulkhead must collide cleanly in circleIntersectsWalls",
      testEngine.circleIntersectsWalls(bulkhead.x + bulkhead.w * 0.5f, bulkhead.y + bulkhead.h * 0.5f, 24f),
    )

    // 4. Verify Build #226 version lockstep and full Build #1..#226 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 226", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 226)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #226", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 226 })
    assertEquals(
      "Build #225 badgeLabel must be updated to 3-LANE FRACTURE",
      "3-LANE FRACTURE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 225 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build227_fractureRich25dStation_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify Top, Middle, and Bottom lanes + center control ring remain open and passable
    assertFalse("Center control ring must be open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Middle lane West approach must be open", testEngine.circleIntersectsWalls(cx - r * 0.42f, cy, 24f))
    assertFalse("Middle lane East approach must be open", testEngine.circleIntersectsWalls(cx + r * 0.42f, cy, 24f))
    assertFalse("Top lane must be open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Bottom lane must be open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))

    // 2. Verify solid outer circular station hull containment with zero outer Rift storm wall
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())
    assertTrue(
      "Outer circular station hull must block points past fractureOuterHullRadius",
      testEngine.circleIntersectsWalls(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    // 3. Verify active hard-lined 2.5D fractureStationWalls bulkheads exist and collide
    assertTrue(
      "Fracture must populate >= 6 solid station bulkhead colliders (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    val bulkhead = testEngine.fractureStationWalls.first()
    assertTrue(
      "Fracture bulkhead must collide cleanly in circleIntersectsWalls",
      testEngine.circleIntersectsWalls(bulkhead.x + bulkhead.w * 0.5f, bulkhead.y + bulkhead.h * 0.5f, 24f),
    )

    // 4. Verify Build #227 version lockstep and full Build #1..#227 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 227", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 227)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #227", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 227 })
    assertEquals(
      "Build #226 badgeLabel must be updated to 2.5D STATION",
      "2.5D STATION",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 226 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build228_fractureMaster2048ArtworkAlignment_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify symmetric West/East Capacitor and offset North/South Phase Rift landmark alignment
    assertEquals(cx - r * 0.813f, testEngine.fractureWestCapacitorX, 0.5f)
    assertEquals(cy, testEngine.fractureWestCapacitorY, 0.5f)
    assertEquals(cx + r * 0.813f, testEngine.fractureEastCapacitorX, 0.5f)
    assertEquals(cy, testEngine.fractureEastCapacitorY, 0.5f)
    assertEquals(cx - r * 0.398f, testEngine.fractureNorthRiftX, 0.5f)
    assertEquals(cy - r * 0.398f, testEngine.fractureNorthRiftY, 0.5f)
    assertEquals(cx + r * 0.398f, testEngine.fractureSouthRiftX, 0.5f)
    assertEquals(cy + r * 0.398f, testEngine.fractureSouthRiftY, 0.5f)

    // 2. Verify all 3 lanes + center ring open, outer hull solid, and cover bulkheads active
    assertFalse("Center control ring must be open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Top lane must be open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Bottom lane must be open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))
    assertTrue(
      "Outer station hull must remain solid",
      testEngine.circleIntersectsWalls(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )
    assertTrue(
      "Cover bulkheads must populate >= 6 colliders (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )

    // 3. Verify Build #228 version lockstep and full Build #1..#228 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 228", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 228)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #228", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 228 })
    assertEquals(
      "Build #227 badgeLabel must be updated to 2.5D DECKS",
      "2.5D DECKS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 227 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build229_fractureFullGameplayLoop_bulkheadCollision_botObjectiveAi_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify every fractureStationWalls bulkhead blocks circleIntersectsWalls(..., 24f) while open lanes stay passable
    assertTrue(
      "Fracture must populate >= 6 solid station bulkhead colliders (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    for (w in testEngine.fractureStationWalls) {
      assertTrue(
        "Every Fracture bulkhead must block circleIntersectsWalls at its center",
        testEngine.circleIntersectsWalls(w.x + w.w * 0.5f, w.y + w.h * 0.5f, 24f),
      )
    }
    assertFalse("Center control ring must stay open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Top lane must stay open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Bottom lane must stay open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))

    // 2. Verify Fracture AI bots update their heading toward the center ring or opposing team's Capacitor
    val westBot =
      requireNotNull(testEngine.ships.firstOrNull { !it.isLocalPlayer && it.freq == 0 }) {
        "Fracture 5v5 must spawn West AI bots"
      }
    // Clear other enemies far away so bot steers cleanly toward center ring or East Capacitor
    for (s in testEngine.ships) {
      if (s.id == westBot.id) continue
      s.x = cx - r * 0.72f
      s.y = cy + r * 0.60f
      s.vx = 0f
      s.vy = 0f
    }
    westBot.respawnTimer = 0f
    westBot.canFire = true
    westBot.unstickTimer = 0f
    westBot.x = cx - r * 0.45f
    westBot.y = cy
    westBot.vx = 0f
    westBot.vy = 0f
    westBot.angle = kotlin.math.PI.toFloat() // initially facing away (West)
    testEngine.stepSimulation(0.25f)
    assertTrue(
      "West Fracture bot placed on middle bridge must accelerate Eastward toward center ring / East Capacitor (vx=${westBot.vx})",
      westBot.vx > 15f,
    )

    // 3. Verify destroying the East Capacitor triggers victory hold and resets Capacitor HP to 25,000 after hold
    val attacker = testEngine.localPlayer
    attacker.freq = 0
    attacker.respawnTimer = 0f
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = attacker, rawDamage = 25000f)
    repeat(36) { testEngine.stepSimulation(0.10f) }
    assertEquals(
      "East Capacitor HP must reset cleanly to 25,000 after Fracture match resolution",
      25000f,
      testEngine.fractureEastCapacitorHp,
      0.1f,
    )
    assertEquals(
      "West Capacitor HP must remain at 25,000 after Fracture match resolution",
      25000f,
      testEngine.fractureWestCapacitorHp,
      0.1f,
    )

    // 4. Verify Build #229 version lockstep and full Build #1..#229 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 229", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 229)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #229", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 229 })
    assertEquals(
      "Build #228 badgeLabel must be updated to 2048 STATION ART",
      "2048 STATION ART",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 228 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build230_fractureTrenchBreachesAndHardBulkheads_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify Outer Corridor, Inner Corridor, Middle Corridor, Interstitial Space bays, and Control Center are unblocked
    assertFalse("Control Center must be open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Middle Corridor West must be open", testEngine.circleIntersectsWalls(cx - r * 0.42f, cy, 24f))
    assertFalse("Middle Corridor East must be open", testEngine.circleIntersectsWalls(cx + r * 0.42f, cy, 24f))
    assertFalse("Outer Corridor North must be open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Outer Corridor South must be open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))
    val diag = kotlin.math.sqrt(0.5f)
    assertFalse(
      "Inner Corridor NE sector must be open",
      testEngine.circleIntersectsWalls(cx + r * 0.38f * diag, cy - r * 0.38f * diag, 24f),
    )
    assertFalse(
      "Interstitial Space NE breach bay must be open",
      testEngine.circleIntersectsWalls(cx + r * 0.54f * diag, cy - r * 0.54f * diag, 24f),
    )
    assertFalse(
      "Interstitial Space SW breach bay must be open",
      testEngine.circleIntersectsWalls(cx - r * 0.54f * diag, cy + r * 0.54f * diag, 24f),
    )

    // 2. Verify solid fractureStationWalls bulkheads and outer station wall block movement/shots
    assertTrue(
      "Fracture must populate >= 6 solid bulkhead segments (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    for (w in testEngine.fractureStationWalls) {
      assertTrue(
        "Every Fracture bulkhead must block circleIntersectsWalls",
        testEngine.circleIntersectsWalls(w.x + w.w * 0.5f, w.y + w.h * 0.5f, 24f),
      )
    }
    assertFalse("Outer Rift storm wall must stay inactive in Fracture", testEngine.isOuterStormWallActive())
    assertTrue(
      "Solid outer station wall must block past fractureOuterHullRadius",
      testEngine.circleIntersectsWalls(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    // 3. Verify destroying enemy Capacitor triggers victory and holds 3.5s celebration state cleanly before resetting
    val attacker = testEngine.localPlayer
    attacker.freq = 0
    attacker.respawnTimer = 0f
    val startShards = testEngine.riftShards
    val startResonance = testEngine.liveResonance
    val timerBeforeDestroy = testEngine.fractureMatchTimerSec

    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = attacker, rawDamage = 25000f)
    assertEquals("Destroying enemy Capacitor must award +85 Shards immediately", startShards + 85L, testEngine.riftShards)
    assertTrue("Destroying enemy Capacitor must award +30 Resonance immediately", testEngine.liveResonance >= startResonance + 30)
    assertTrue(
      "Victory banner must announce FRACTURE VICTORY!",
      testEngine.highBountyShutdownBanner?.contains("FRACTURE VICTORY!", ignoreCase = true) == true,
    )
    assertEquals(
      "Destroying a Capacitor must enter the 3.5s post-match celebration hold",
      3.5f,
      testEngine.fracturePostMatchHoldTimerSec,
      0.01f,
    )
    assertEquals("Destroyed East Capacitor must remain at 0 HP during celebration hold", 0f, testEngine.fractureEastCapacitorHp, 0.1f)

    // Step 1.5s into the 3.5s hold: timer & Capacitor damage must stay frozen
    repeat(15) { testEngine.stepSimulation(0.10f) }
    assertTrue("Celebration hold timer must still be active at 1.5s", testEngine.fracturePostMatchHoldTimerSec > 1.5f)
    assertEquals("Match timer must stay frozen during celebration hold", timerBeforeDestroy, testEngine.fractureMatchTimerSec, 0.01f)
    val eastBot = testEngine.ships.firstOrNull { it.freq == 1 && !it.isLocalPlayer }
    testEngine.damageFractureCapacitor(targetTeamFreq = 0, attacker = eastBot, rawDamage = 6000f)
    assertEquals("Capacitor damage must stay frozen during celebration hold", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)
    assertEquals("East Capacitor must still sit at 0 HP mid-celebration", 0f, testEngine.fractureEastCapacitorHp, 0.1f)

    // Step remaining ticks until the 3.5s celebration hold expires: Capacitor HP & match state must reset cleanly
    var holdSteps230 = 0
    while (testEngine.fracturePostMatchHoldTimerSec > 0f && holdSteps230 < 30) {
      testEngine.stepSimulation(0.10f)
      holdSteps230++
    }
    assertEquals("Celebration hold timer must finish at 0f", 0f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals("East Capacitor HP must reset to 25,000 after celebration hold", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)
    assertEquals("West Capacitor HP must reset to 25,000 after celebration hold", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)

    // 4. Verify Build #230 version lockstep and cumulative Build #1..#230 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 230", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 230)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #230", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 230 })
    assertEquals(
      "Build #229 badgeLabel must be updated to FRACTURE LOOP",
      "FRACTURE LOOP",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 229 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build231_fractureCompact3v3SingleSourceTrenchWalls_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    // Even if a larger bracket is requested, Fracture clamps cleanly to the compact 3v3 footprint
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    // 1. Verify compact 3v3 roster (3 West vs 3 East = 6 total ships) and tight 2100f 3v3 arenaRadius
    assertEquals("Fracture must clamp activeTeamSizeBracket to 3", 3, testEngine.activeTeamSizeBracket)
    assertEquals("Fracture teamSize must be 3", 3, testEngine.teamSize)
    assertEquals("Fracture must spawn 6 total ships (3v3)", 6, testEngine.ships.size)
    assertEquals("Fracture West roster must have 3 ships", 3, testEngine.ships.count { it.freq == 0 })
    assertEquals("Fracture East roster must have 3 ships", 3, testEngine.ships.count { it.freq == 1 })
    assertEquals(
      "Fracture arenaRadius must match 2x 4200f 3v3 footprint",
      4200f,
      testEngine.arenaRadius,
      0.5f,
    )

    // 2. Verify hard bulkhead & outer hull containment with 100% open corridors, breach gaps, and center Flux ring
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius
    val diag = kotlin.math.sqrt(0.5f)

    assertFalse("Control Center must be open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Middle Corridor West must be open", testEngine.circleIntersectsWalls(cx - r * 0.42f, cy, 24f))
    assertFalse("Middle Corridor East must be open", testEngine.circleIntersectsWalls(cx + r * 0.42f, cy, 24f))
    assertFalse("Outer Corridor North must be open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Outer Corridor South must be open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))
    assertFalse(
      "Interstitial Space NE breach bay must be open",
      testEngine.circleIntersectsWalls(cx + r * 0.54f * diag, cy - r * 0.54f * diag, 24f),
    )
    assertFalse(
      "Interstitial Space SW breach bay must be open",
      testEngine.circleIntersectsWalls(cx - r * 0.54f * diag, cy + r * 0.54f * diag, 24f),
    )
    assertTrue(
      "Fracture must populate >= 6 PERMANENT_BARRIER bulkheads (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    for (w in testEngine.fractureStationWalls) {
      assertTrue(
        "Every Fracture bulkhead must block circleIntersectsWalls",
        testEngine.circleIntersectsWalls(w.x + w.w * 0.5f, w.y + w.h * 0.5f, 24f),
      )
    }
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())
    assertTrue(
      "Outer circular station hull must block past fractureOuterHullRadius",
      testEngine.circleIntersectsWalls(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    // 3. Verify 3.5s Capacitor destruction victory hold before resetting
    val attacker = testEngine.localPlayer
    attacker.freq = 0
    attacker.respawnTimer = 0f
    val timerBeforeDestroy = testEngine.fractureMatchTimerSec
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = attacker, rawDamage = 25000f)
    assertEquals(3.5f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals(0f, testEngine.fractureEastCapacitorHp, 0.1f)
    repeat(15) { testEngine.stepSimulation(0.10f) }
    assertTrue("Hold timer must remain active mid-celebration", testEngine.fracturePostMatchHoldTimerSec > 1.5f)
    assertEquals("Match timer must freeze during 3.5s celebration hold", timerBeforeDestroy, testEngine.fractureMatchTimerSec, 0.01f)
    var holdSteps231 = 0
    while (testEngine.fracturePostMatchHoldTimerSec > 0f && holdSteps231 < 30) {
      testEngine.stepSimulation(0.10f)
      holdSteps231++
    }
    assertEquals("Hold timer must expire cleanly to 0f", 0f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals("East Capacitor HP must reset to 25,000 after 3.5s hold", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)
    assertEquals("West Capacitor HP must reset to 25,000 after 3.5s hold", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)

    // 4. Verify Build #231 version lockstep and cumulative Build #1..#231 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 231", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 231)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #231", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 231 })
    assertEquals(
      "Build #230 badgeLabel must be updated to TRENCH WARS 2.5D",
      "TRENCH WARS 2.5D",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 230 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build232_skirmishSimultaneousTrade_readyUpCameraAndBackdropContinuity_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.RIFT_SKIRMISH, teamSizeBracket = 3)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false
    testEngine.skirmishReadyCountdownSec = 0f

    // 1. Set up a 1v1 endgame state with stale spectator id, active nanites, and moving ships
    val local = testEngine.localPlayer
    val westAllies = testEngine.ships.filter { it.freq == local.freq && !it.isLocalPlayer }
    val eastEnemies = testEngine.ships.filter { it.freq != local.freq }
    assertTrue("Skirmish must have opposing ships", eastEnemies.isNotEmpty())
    for (ally in westAllies) {
      ally.respawnTimer = 9999f
      ally.deathLingerTimer = 1.0f
    }
    for (enemy in eastEnemies.drop(1)) {
      enemy.respawnTimer = 9999f
      enemy.deathLingerTimer = 1.0f
    }
    val finalEnemy = eastEnemies.first()
    local.phaseShieldTimer = 0f
    local.respawnTimer = 0f
    local.vx = 280f
    local.vy = -190f
    local.naniteStacks = 4
    local.naniteTimerSec = 3.0f
    local.deathX = 99999f
    local.deathY = -99999f
    finalEnemy.phaseShieldTimer = 0f
    finalEnemy.respawnTimer = 0f
    testEngine.spectatingTargetShipId = westAllies.firstOrNull()?.id ?: "stale_ally_id"

    // 2. Simultaneous trade: lethal hit on final enemy triggers round end + Ready-Up, followed immediately by lethal hit on local
    testEngine.applyProjectileDamage(
      target = finalEnemy,
      attackerId = local.id,
      attackerIsHuman = true,
      rawDamage = finalEnemy.maxFlux + 5000f,
      impactAngle = 0f,
      forceUnstableRiftInstaKill = true,
    )
    assertTrue("Round resolution must enter Skirmish Ready-Up countdown", testEngine.skirmishReadyCountdownSec > 0f)
    assertEquals("Round resolution must clear spectatingTargetShipId", "", testEngine.spectatingTargetShipId)

    // Attempt second simultaneous lethal hit on local during Ready-Up: must be ignored without trapping local dead
    testEngine.applyProjectileDamage(
      target = local,
      attackerId = finalEnemy.id,
      attackerIsHuman = false,
      rawDamage = local.maxFlux + 5000f,
      impactAngle = 0f,
      forceUnstableRiftInstaKill = true,
    )

    for (s in testEngine.ships) {
      assertEquals("Ship ${s.id} must have respawnTimer == 0f in Ready-Up", 0f, s.respawnTimer, 0.001f)
      assertEquals("Ship ${s.id} must have deathLingerTimer == 0f in Ready-Up", 0f, s.deathLingerTimer, 0.001f)
      assertEquals("Ship ${s.id} must have zero lingering vx in Ready-Up", 0f, s.vx, 0.001f)
      assertEquals("Ship ${s.id} must have zero lingering vy in Ready-Up", 0f, s.vy, 0.001f)
      assertEquals("Ship ${s.id} must clear nanite stacks in Ready-Up", 0, s.naniteStacks)
      assertTrue("Ship ${s.id} x must be finite", s.x.isFinite())
      assertTrue("Ship ${s.id} y must be finite", s.y.isFinite())
      val distFromCenter = kotlin.math.hypot(s.x - testEngine.arenaCenterX, s.y - testEngine.arenaCenterY)
      assertTrue(
        "Ship ${s.id} must sit inside arena envelope during Ready-Up (dist=$distFromCenter, r=${testEngine.arenaRadius})",
        distFromCenter < testEngine.arenaRadius,
      )
    }

    // 3. Verify RiftArenaView camera continuity during Ready-Up and dead/empty-spectator edge cases
    val arenaView = RiftArenaView(ctx, testEngine)
    // Poison stale death coordinates + stale spectator id during Ready-Up: camera must snap onto staged local ship
    local.deathX = Float.NaN
    local.deathY = Float.POSITIVE_INFINITY
    testEngine.spectatingTargetShipId = "dead_stale_ship"
    arenaView.updatePilotCameraTarget(0.016f)
    assertEquals("Ready-Up camera X must track staged local ship", local.x, arenaView.getCameraFocusX(), 0.5f)
    assertEquals("Ready-Up camera Y must track staged local ship", local.y, arenaView.getCameraFocusY(), 0.5f)

    // Step simulation through the full Ready-Up countdown into live round
    var steps = 0
    while (testEngine.skirmishReadyCountdownSec > 0f && steps < 250) {
      testEngine.stepSimulation(0.05f)
      steps++
    }
    assertEquals("Ready-Up countdown must finish cleanly at 0f", 0f, testEngine.skirmishReadyCountdownSec, 0.001f)
    assertEquals("spectatingTargetShipId must stay cleared after Ready-Up", "", testEngine.spectatingTargetShipId)
    assertEquals("Local ship must be alive after Ready-Up", 0f, local.respawnTimer, 0.001f)
    assertFalse("Weapons must unlock when Ready-Up finishes", local.weaponsLocked)
    assertTrue("Local ship must be able to fire when Ready-Up finishes", local.canFire)
    assertEquals("Weapon state must become ARMED after Ready-Up", "ARMED", local.weaponState)

    // Verify dead + empty spectator + out-of-bounds death coordinates never frame empty void or NaN
    local.respawnTimer = 9999f
    local.deathLingerTimer = 0.5f
    local.deathX = Float.NaN
    local.deathY = 999999f
    testEngine.spectatingTargetShipId = ""
    arenaView.updatePilotCameraTarget(0.016f)
    val camX = arenaView.getCameraFocusX()
    val camY = arenaView.getCameraFocusY()
    assertTrue("Fallback dead camera X must stay finite", camX.isFinite())
    assertTrue("Fallback dead camera Y must stay finite", camY.isFinite())
    val camDist = kotlin.math.hypot(camX - testEngine.arenaCenterX, camY - testEngine.arenaCenterY)
    assertTrue(
      "Fallback dead camera must stay inside arena envelope (dist=$camDist, r=${testEngine.arenaRadius})",
      camDist <= testEngine.arenaRadius + 240f,
    )

    // 4. Verify Build #232 version lockstep and cumulative Build #1..#232 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 232", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 232)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #232", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 232 })
    assertEquals(
      "Build #231 badgeLabel must be updated to FRACTURE 3V3",
      "FRACTURE 3V3",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 231 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build233_fractureTrenchWarsLayout_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    // 1. Verify compact 3v3 roster & 2100f Fracture footprint with outer hull containment
    assertEquals("Fracture must clamp activeTeamSizeBracket to 3", 3, testEngine.activeTeamSizeBracket)
    assertEquals("Fracture teamSize must be 3", 3, testEngine.teamSize)
    assertEquals("Fracture must spawn 6 total ships (3v3)", 6, testEngine.ships.size)
    assertEquals("Fracture arenaRadius must stay locked at 4200f", 4200f, testEngine.arenaRadius, 0.5f)
    assertEquals("fractureOuterHullRadius must be arenaRadius - 128f", 4072f, testEngine.fractureOuterHullRadius(), 0.5f)
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())

    // 2. Verify all PERMANENT_BARRIER bulkheads + outer hull block 1:1 while attack lanes & center ring stay open
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius
    val diag = kotlin.math.sqrt(0.5f)

    assertTrue(
      "Fracture 3v3 must populate >= 6 PERMANENT_BARRIER bulkheads (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    for (w in testEngine.fractureStationWalls) {
      assertEquals(com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER, w.style)
      assertTrue(
        "Every Fracture bulkhead must block isFractureCorridorBlocked 1:1",
        testEngine.isFractureCorridorBlocked(w.x + w.w * 0.5f, w.y + w.h * 0.5f, 24f),
      )
    }
    assertTrue(
      "Outer station hull must block past fractureOuterHullRadius()",
      testEngine.isFractureCorridorBlocked(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    assertFalse("Control Center must be open", testEngine.isFractureCorridorBlocked(cx, cy, 24f))
    assertFalse("Middle Lane West must be open", testEngine.isFractureCorridorBlocked(cx - r * 0.42f, cy, 24f))
    assertFalse("Middle Lane East must be open", testEngine.isFractureCorridorBlocked(cx + r * 0.42f, cy, 24f))
    assertFalse("North Approach must be open", testEngine.isFractureCorridorBlocked(cx, cy - r * 0.56f, 24f))
    assertFalse("South Approach must be open", testEngine.isFractureCorridorBlocked(cx, cy + r * 0.56f, 24f))
    assertFalse("Top Flank Lane must be open", testEngine.isFractureCorridorBlocked(cx, cy - r * 0.78f, 24f))
    assertFalse("Bottom Flank Lane must be open", testEngine.isFractureCorridorBlocked(cx, cy + r * 0.78f, 24f))
    assertFalse("NE Flank Sector must be open", testEngine.isFractureCorridorBlocked(cx + r * 0.54f * diag, cy - r * 0.54f * diag, 24f))
    assertFalse("SW Flank Sector must be open", testEngine.isFractureCorridorBlocked(cx - r * 0.54f * diag, cy + r * 0.54f * diag, 24f))

    // 3. Verify 3.5s Capacitor destruction celebration hold resets cleanly
    val attacker = testEngine.localPlayer
    attacker.freq = 0
    attacker.respawnTimer = 0f
    val timerBeforeDestroy = testEngine.fractureMatchTimerSec
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = attacker, rawDamage = 25000f)
    assertEquals(3.5f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals(0f, testEngine.fractureEastCapacitorHp, 0.1f)
    repeat(15) { testEngine.stepSimulation(0.10f) }
    assertTrue("Hold timer must remain active mid-celebration", testEngine.fracturePostMatchHoldTimerSec > 1.5f)
    assertEquals("Match timer must freeze during celebration hold", timerBeforeDestroy, testEngine.fractureMatchTimerSec, 0.01f)
    var holdSteps = 0
    while (testEngine.fracturePostMatchHoldTimerSec > 0f && holdSteps < 30) {
      testEngine.stepSimulation(0.10f)
      holdSteps++
    }
    assertEquals("Hold timer must expire cleanly to 0f", 0f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals("East Capacitor HP must reset to 25,000", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)
    assertEquals("West Capacitor HP must reset to 25,000", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)

    // 4. Verify Build #233 version lockstep and cumulative Build #1..#233 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 233", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 233)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #233", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 233 })
    assertEquals(
      "Build #232 badgeLabel must be updated to SKIRMISH & CAMERA",
      "SKIRMISH & CAMERA",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 232 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build234_cleanFracturePlayfield_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    // 1. Verify 3v3 4200f 2x footprint, 560f center ring, +/-0.813R Capacitors, and zero outer Rift storm wall
    assertEquals("Fracture must clamp activeTeamSizeBracket to 3", 3, testEngine.activeTeamSizeBracket)
    assertEquals("Fracture teamSize must be 3", 3, testEngine.teamSize)
    assertEquals("Fracture must spawn 6 total ships (3v3)", 6, testEngine.ships.size)
    assertEquals("Fracture arenaRadius must be 4200f", 4200f, testEngine.arenaRadius, 0.5f)
    assertEquals("fractureOuterHullRadius must be 4072f", 4072f, testEngine.fractureOuterHullRadius(), 0.5f)
    assertEquals("fractureCenterRadius must be 560f", 560f, testEngine.fractureCenterRadius, 0.5f)
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius
    assertEquals("West Capacitor X must sit at cx - 0.813R", cx - r * 0.813f, testEngine.fractureWestCapacitorX, 0.5f)
    assertEquals("East Capacitor X must sit at cx + 0.813R", cx + r * 0.813f, testEngine.fractureEastCapacitorX, 0.5f)
    assertEquals("West Capacitor Y must sit on cy", cy, testEngine.fractureWestCapacitorY, 0.5f)
    assertEquals("East Capacitor Y must sit on cy", cy, testEngine.fractureEastCapacitorY, 0.5f)

    // 2. Verify exactly 6 symmetric PERMANENT_BARRIER bulkheads (3 West / 3 East) with 1:1 collision parity
    assertEquals(
      "Clean SubSpace Fracture playfield must populate exactly 6 symmetric bulkheads",
      6,
      testEngine.fractureStationWalls.size,
    )
    val westWalls = testEngine.fractureStationWalls.filter { (it.x + it.w * 0.5f) < cx }
    val eastWalls = testEngine.fractureStationWalls.filter { (it.x + it.w * 0.5f) > cx }
    assertEquals("Fracture must have exactly 3 West bulkheads", 3, westWalls.size)
    assertEquals("Fracture must have exactly 3 East bulkheads", 3, eastWalls.size)
    for (w in testEngine.fractureStationWalls) {
      assertEquals(com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER, w.style)
      val wCx = w.x + w.w * 0.5f
      val wCy = w.y + w.h * 0.5f
      assertTrue(
        "Every Fracture bulkhead must block isFractureCorridorBlocked 1:1",
        testEngine.isFractureCorridorBlocked(wCx, wCy, 24f),
      )
      // Verify mirror-symmetric counterpart across x = cx
      val mirrorX = cx + (cx - wCx)
      assertTrue(
        "Every Fracture bulkhead must have an exact East/West mirror twin",
        testEngine.fractureStationWalls.any { other ->
          kotlin.math.abs((other.x + other.w * 0.5f) - mirrorX) < 1f &&
            kotlin.math.abs((other.y + other.h * 0.5f) - wCy) < 1f &&
            kotlin.math.abs(other.w - w.w) < 1f &&
            kotlin.math.abs(other.h - w.h) < 1f
        },
      )
    }
    assertTrue(
      "Outer station containment collar must block past fractureOuterHullRadius()",
      testEngine.isFractureCorridorBlocked(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    // 3. Verify open center ring, West/East Capacitor approaches, and top/bottom flank lanes
    assertFalse("Center Flux Ring must be open", testEngine.isFractureCorridorBlocked(cx, cy, 24f))
    assertFalse("Center lane West must be open", testEngine.isFractureCorridorBlocked(cx - r * 0.38f, cy, 24f))
    assertFalse("Center lane East must be open", testEngine.isFractureCorridorBlocked(cx + r * 0.38f, cy, 24f))
    assertFalse("West Capacitor direct pocket must be open", testEngine.isFractureCorridorBlocked(cx - r * 0.60f, cy, 24f))
    assertFalse("East Capacitor direct pocket must be open", testEngine.isFractureCorridorBlocked(cx + r * 0.60f, cy, 24f))
    assertFalse("West Capacitor upper approach must be open", testEngine.isFractureCorridorBlocked(cx - r * 0.55f, cy - 260f, 24f))
    assertFalse("East Capacitor lower approach must be open", testEngine.isFractureCorridorBlocked(cx + r * 0.55f, cy + 260f, 24f))
    assertFalse("Top momentum flank lane must be open", testEngine.isFractureCorridorBlocked(cx, cy - r * 0.72f, 24f))
    assertFalse("Bottom momentum flank lane must be open", testEngine.isFractureCorridorBlocked(cx, cy + r * 0.72f, 24f))
    assertFalse("North Phase Rift approach must be open", testEngine.isFractureCorridorBlocked(testEngine.fractureNorthRiftX, testEngine.fractureNorthRiftY, 24f))
    assertFalse("South Phase Rift approach must be open", testEngine.isFractureCorridorBlocked(testEngine.fractureSouthRiftX, testEngine.fractureSouthRiftY, 24f))

    // 4. Verify 3.5s Capacitor destruction celebration hold resets cleanly
    val attacker = testEngine.localPlayer
    attacker.freq = 0
    attacker.respawnTimer = 0f
    val timerBeforeDestroy = testEngine.fractureMatchTimerSec
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = attacker, rawDamage = 25000f)
    assertEquals(3.5f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals(0f, testEngine.fractureEastCapacitorHp, 0.1f)
    repeat(15) { testEngine.stepSimulation(0.10f) }
    assertTrue("Hold timer must remain active mid-celebration", testEngine.fracturePostMatchHoldTimerSec > 1.5f)
    assertEquals("Match timer must freeze during celebration hold", timerBeforeDestroy, testEngine.fractureMatchTimerSec, 0.01f)
    var holdSteps = 0
    while (testEngine.fracturePostMatchHoldTimerSec > 0f && holdSteps < 30) {
      testEngine.stepSimulation(0.10f)
      holdSteps++
    }
    assertEquals("Hold timer must expire cleanly to 0f", 0f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals("East Capacitor HP must reset to 25,000", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)
    assertEquals("West Capacitor HP must reset to 25,000", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)

    // 5. Verify Build #234 version lockstep and cumulative Build #1..#234 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 234", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 234)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #234", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 234 })
    assertEquals(
      "Build #233 badgeLabel must be updated to TRENCH PASS",
      "TRENCH PASS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 233 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build235_fractureCutoutAlphaMaskCollision_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val prevLowGfx = com.example.engine.RiftSpriteBaker.lowGraphicsMode
    val syntheticBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val cx = testEngine.arenaCenterX
      val cy = testEngine.arenaCenterY
      val r = testEngine.arenaRadius

      // Start fully transparent (open corridors everywhere), then paint solid opaque bulkhead blocks
      // plus deliberate opaque paint over protected objective pockets to verify pocket protection.
      syntheticBmp.eraseColor(android.graphics.Color.TRANSPARENT)

      fun fillWorldSquare(wx: Float, wy: Float, halfSpanWorld: Float, color: Int) {
        val uMin = (((wx - halfSpanWorld) - (cx - r)) / (r * 2f) * 256f).toInt().coerceIn(0, 255)
        val uMax = (((wx + halfSpanWorld) - (cx - r)) / (r * 2f) * 256f).toInt().coerceIn(0, 255)
        val vMin = (((wy - halfSpanWorld) - (cy - r)) / (r * 2f) * 256f).toInt().coerceIn(0, 255)
        val vMax = (((wy + halfSpanWorld) - (cy - r)) / (r * 2f) * 256f).toInt().coerceIn(0, 255)
        for (py in vMin..vMax) {
          for (px in uMin..uMax) {
            syntheticBmp.setPixel(px, py, color)
          }
        }
      }

      val opaqueWallColor = android.graphics.Color.argb(255, 160, 180, 200)
      // Author an opaque bulkhead wall at (cx - 1100f, cy - 1100f) and mirror at (cx + 1100f, cy + 1100f)
      fillWorldSquare(cx - 1100f, cy - 1100f, 180f, opaqueWallColor)
      fillWorldSquare(cx + 1100f, cy + 1100f, 180f, opaqueWallColor)
      // Paint opaque pixels directly across protected pockets to prove the loader keeps them open
      fillWorldSquare(cx, cy, 240f, opaqueWallColor)
      fillWorldSquare(testEngine.fractureWestCapacitorX, testEngine.fractureWestCapacitorY, 160f, opaqueWallColor)
      fillWorldSquare(testEngine.fractureEastCapacitorX, testEngine.fractureEastCapacitorY, 160f, opaqueWallColor)
      fillWorldSquare(testEngine.fractureNorthRiftX, testEngine.fractureNorthRiftY, 120f, opaqueWallColor)
      fillWorldSquare(testEngine.fractureSouthRiftX, testEngine.fractureSouthRiftY, 120f, opaqueWallColor)
      fillWorldSquare(cx - r * 0.635f, cy, 160f, opaqueWallColor)
      fillWorldSquare(cx + r * 0.635f, cy, 160f, opaqueWallColor)

      testEngine.loadFractureStationAlphaMask(syntheticBmp)

      // 1. Opaque authored bulkheads must block both corridor checks and circleIntersectsWalls
      assertTrue(
        "Opaque authored bulkhead (NW) must block isFractureCorridorBlocked",
        testEngine.isFractureCorridorBlocked(cx - 1100f, cy - 1100f, 24f),
      )
      assertTrue(
        "Opaque authored bulkhead (SE) must block isFractureCorridorBlocked",
        testEngine.isFractureCorridorBlocked(cx + 1100f, cy + 1100f, 24f),
      )
      assertTrue(
        "Opaque authored bulkhead must block circleIntersectsWalls",
        testEngine.circleIntersectsWalls(cx - 1100f, cy - 1100f, 24f),
      )

      // 2. Transparent corridors (including over a fallback bulkhead location) must stay 100% open
      val fallbackWall = testEngine.fractureStationWalls.first()
      val fbCx = fallbackWall.x + fallbackWall.w * 0.5f
      val fbCy = fallbackWall.y + fallbackWall.h * 0.5f
      assertFalse(
        "Transparent corridor must stay open under alpha-mask collision",
        testEngine.isFractureCorridorBlocked(cx + 1100f, cy - 1100f, 24f),
      )
      assertFalse(
        "Fallback rectangular bulkhead must not cause phantom collision while alpha-mask is active",
        testEngine.circleIntersectsWalls(fbCx, fbCy, 20f),
      )

      // 3. Protected navigable objective pockets must remain unblocked even with opaque pixels underneath
      assertFalse(
        "Center Flux Ring pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(cx, cy, 24f),
      )
      assertFalse(
        "West Capacitor pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(testEngine.fractureWestCapacitorX, testEngine.fractureWestCapacitorY, 24f),
      )
      assertFalse(
        "East Capacitor pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(testEngine.fractureEastCapacitorX, testEngine.fractureEastCapacitorY, 24f),
      )
      assertFalse(
        "North Phase Rift pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(testEngine.fractureNorthRiftX, testEngine.fractureNorthRiftY, 24f),
      )
      assertFalse(
        "South Phase Rift pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(testEngine.fractureSouthRiftX, testEngine.fractureSouthRiftY, 24f),
      )
      assertFalse(
        "West Team Gate spawn pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(cx - r * 0.635f, cy, 24f),
      )
      assertFalse(
        "East Team Gate spawn pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(cx + r * 0.635f, cy, 24f),
      )

      // 4. Calling loadFractureStationAlphaMask(null) must cleanly restore 6-bulkhead + 4072f outer hull fallback
      testEngine.loadFractureStationAlphaMask(null)
      assertEquals("fractureOuterHullRadius must remain 4072f", 4072f, testEngine.fractureOuterHullRadius(), 0.5f)
      assertEquals("Fallback layout must keep 6 solid bulkheads", 6, testEngine.fractureStationWalls.size)
      assertFalse(
        "Previously opaque alpha-mask patch must be open once mask is cleared",
        testEngine.isFractureCorridorBlocked(cx - 1100f, cy - 1100f, 24f),
      )
      assertTrue(
        "Fallback rectangular bulkhead must resume blocking when mask is null",
        testEngine.isFractureCorridorBlocked(fbCx, fbCy, 24f),
      )
      assertTrue(
        "Outer station containment collar must still block past 4072f",
        testEngine.isFractureCorridorBlocked(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
      )
    } finally {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
      syntheticBmp.recycle()
    }

    // 5. Verify Build #235 version lockstep and cumulative Build #1..#235 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 235", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 235)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #235", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 235 })
    assertEquals(
      "Build #234 badgeLabel must be updated to CLEAN RESET",
      "CLEAN RESET",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 234 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve full historical archive", com.example.ui.RIFT_FULL_CHANGELOG.size >= 180)
    val recordedBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in 220..235) {
      assertTrue("Changelog must preserve Build #$b", recordedBuilds.contains(b))
    }
  }

  @Test
  fun build236_fracture2xScale_openCenterBlueRift_crateExclusion_andAntiExploit() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify 2x Fracture footprint (4200f radius, 4072f outer hull, 560f center ring, 230f Capacitors, 185f Rifts)
    assertEquals("Fracture arenaRadius must be 4200f", 4200f, r, 0.5f)
    assertEquals("fractureOuterHullRadius must be 4072f", 4072f, testEngine.fractureOuterHullRadius(), 0.5f)
    assertEquals("fractureCenterRadius must be 560f", 560f, testEngine.fractureCenterRadius, 0.5f)
    assertEquals("fractureCapacitorRadius must be 230f", 230f, testEngine.fractureCapacitorRadius, 0.5f)
    assertEquals("fracturePhaseRiftRadius must be 185f", 185f, testEngine.fracturePhaseRiftRadius, 0.5f)
    assertEquals("West Capacitor X must sit at cx - 0.813R", cx - r * 0.813f, testEngine.fractureWestCapacitorX, 0.5f)
    assertEquals("East Capacitor X must sit at cx + 0.813R", cx + r * 0.813f, testEngine.fractureEastCapacitorX, 0.5f)
    assertEquals("North Phase Rift X must sit at cx - 0.398R", cx - r * 0.398f, testEngine.fractureNorthRiftX, 0.5f)
    assertEquals("South Phase Rift Y must sit at cy + 0.398R", cy + r * 0.398f, testEngine.fractureSouthRiftY, 0.5f)

    // 2. Verify wide-open center ring (N, S, E, W, and diagonal approaches completely clear in both fallback & alpha-mask)
    val approachDist = testEngine.fractureCenterRadius * 1.32f
    val diag = kotlin.math.sqrt(0.5f)
    fun assertOpenCenterApproaches(modeLabel: String) {
      assertFalse("$modeLabel: Center core must be open", testEngine.isFractureCorridorBlocked(cx, cy, 24f))
      assertFalse("$modeLabel: North center entry must be open", testEngine.isFractureCorridorBlocked(cx, cy - approachDist, 24f))
      assertFalse("$modeLabel: South center entry must be open", testEngine.isFractureCorridorBlocked(cx, cy + approachDist, 24f))
      assertFalse("$modeLabel: West center entry must be open", testEngine.isFractureCorridorBlocked(cx - approachDist, cy, 24f))
      assertFalse("$modeLabel: East center entry must be open", testEngine.isFractureCorridorBlocked(cx + approachDist, cy, 24f))
      assertFalse("$modeLabel: NE diagonal entry must be open", testEngine.isFractureCorridorBlocked(cx + approachDist * diag, cy - approachDist * diag, 24f))
      assertFalse("$modeLabel: SW diagonal entry must be open", testEngine.isFractureCorridorBlocked(cx - approachDist * diag, cy + approachDist * diag, 24f))
    }
    assertOpenCenterApproaches("Low-Gfx Fallback")

    val prevLowGfx = com.example.engine.RiftSpriteBaker.lowGraphicsMode
    val solidBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      // Fill entire bitmap opaque to prove the 1.48x center ring exclusion carves out a wide-open center arena
      solidBmp.eraseColor(android.graphics.Color.argb(255, 180, 190, 210))
      testEngine.loadFractureStationAlphaMask(solidBmp)
      assertOpenCenterApproaches("High-Gfx AlphaMask")
      testEngine.loadFractureStationAlphaMask(null)
    } finally {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
      solidBmp.recycle()
    }

    // 3. Verify Supply Crate spawn exclusion on Phase Rifts, Capacitors, Center Flux Ring, and Bulkheads
    assertFalse(
      "Crates must never spawn inside North Phase Rift",
      testEngine.isClearCrateSpawnPosition(testEngine.fractureNorthRiftX, testEngine.fractureNorthRiftY),
    )
    assertFalse(
      "Crates must never spawn inside South Phase Rift",
      testEngine.isClearCrateSpawnPosition(testEngine.fractureSouthRiftX, testEngine.fractureSouthRiftY),
    )
    assertFalse(
      "Crates must never spawn inside West Capacitor bay",
      testEngine.isClearCrateSpawnPosition(testEngine.fractureWestCapacitorX, testEngine.fractureWestCapacitorY),
    )
    assertFalse(
      "Crates must never spawn inside East Capacitor bay",
      testEngine.isClearCrateSpawnPosition(testEngine.fractureEastCapacitorX, testEngine.fractureEastCapacitorY),
    )
    assertFalse(
      "Crates must never spawn inside Center Flux Ring",
      testEngine.isClearCrateSpawnPosition(cx, cy),
    )
    val bulkhead = testEngine.fractureStationWalls.first()
    assertFalse(
      "Crates must never spawn inside a solid bulkhead",
      testEngine.isClearCrateSpawnPosition(bulkhead.x + bulkhead.w * 0.5f, bulkhead.y + bulkhead.h * 0.5f),
    )
    assertTrue(
      "Crates must be allowed in clean open Fracture combat lanes",
      testEngine.isClearCrateSpawnPosition(cx, cy - 1350f),
    )

    // 4. Verify Eclipse Stasis Dome Capacitor exclusion & two-way boundary blocking against Capacitor damage
    val pilot = testEngine.localPlayer
    testEngine.switchLocalPlayerShip(9, forceFromHangar = true) // Eclipse (INTERDICTOR_DOME)
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.flux = pilot.maxFlux
    pilot.bombTimer = 0f
    pilot.x = testEngine.fractureEastCapacitorX - 180f
    pilot.y = testEngine.fractureEastCapacitorY
    testEngine.interdictorBubbles.clear()
    testEngine.fireSecondaryBomb(pilot, aimAngle = 0f, dragFrac = 0f)
    assertTrue(
      "Stasis Dome placement overlapping East Capacitor clearance must be rejected",
      testEngine.interdictorBubbles.isEmpty(),
    )

    // Place a valid Stasis Dome outside Capacitor exclusion and put attacker inside it
    val validDomeX = testEngine.fractureEastCapacitorX - 720f
    val validDomeY = testEngine.fractureEastCapacitorY
    pilot.x = validDomeX
    pilot.y = validDomeY
    pilot.flux = pilot.maxFlux
    pilot.bombTimer = 0f
    testEngine.fireSecondaryBomb(pilot, aimAngle = 0f, dragFrac = 0f)
    assertEquals("Valid Stasis Dome outside Capacitor clearance must deploy", 1, testEngine.interdictorBubbles.size)
    assertTrue(
      "isBlockedByStasisBoundary must block shot from inside Stasis Dome to outside Capacitor",
      testEngine.isBlockedByStasisBoundary(pilot.x, pilot.y, testEngine.fractureEastCapacitorX, testEngine.fractureEastCapacitorY),
    )
    val hpBeforeBlockedHit = testEngine.fractureEastCapacitorHp
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = pilot, rawDamage = 1200f)
    assertEquals(
      "Capacitor damage from inside Stasis Dome must be blocked",
      hpBeforeBlockedHit,
      testEngine.fractureEastCapacitorHp,
      0.1f,
    )
    testEngine.interdictorBubbles.clear()

    // 5. Verify Solaris Conduit 40% diminishing synergy inside Fracture Center Flux Ring vs 100% outside
    val solarisSpec = RiftCodex.SHIPS.first { it.bombType == "FLUX_REGEN_AOE" }
    testEngine.switchLocalPlayerShip(solarisSpec.id, forceFromHangar = true)
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.empTimer = 0f
    // Move all other ships away so no combat interference occurs
    for (s in testEngine.ships) {
      if (s.id != pilot.id) {
        s.x = cx + 2600f
        s.y = cy + 900f
        s.respawnTimer = 10f
      }
    }

    // Baseline inside Center Flux Ring (without Conduit) vs with Conduit (0.50s step -> +22.0F delta = 40% of 55F)
    // Hold fractureHolderFreq = 0 across both steps so the +35% Center Ring passive boost is constant and delta isolates Conduit.
    testEngine.fractureHolderFreq = 0
    pilot.x = cx
    pilot.y = cy
    pilot.vx = 0f
    pilot.vy = 0f
    pilot.damagedRegenTimer = 10f
    pilot.primaryAttackRegenTimer = 0f
    testEngine.fluxRegenZones.clear()
    pilot.flux = 200f
    testEngine.stepSimulation(0.50f)
    val baseGainInside = pilot.flux - 200f

    testEngine.fractureHolderFreq = 0
    pilot.x = cx
    pilot.y = cy
    pilot.vx = 0f
    pilot.vy = 0f
    pilot.damagedRegenTimer = 10f
    pilot.primaryAttackRegenTimer = 0f
    testEngine.fluxRegenZones.add(
      com.example.engine.FluxRegenZoneEntity(
        id = "test_conduit_center",
        ownerId = pilot.id,
        ownerFreq = pilot.freq,
        x = cx,
        y = cy,
        radius = 240f,
        life = 8.0f,
        maxLife = 8.0f,
        regenPerSec = 110f,
      )
    )
    pilot.flux = 200f
    testEngine.stepSimulation(0.50f)
    val conduitDeltaInside = (pilot.flux - 200f) - baseGainInside

    // Baseline outside Center Flux Ring (without Conduit) vs with Conduit (0.50s step -> +55.0F delta = 100%)
    val outX = cx
    val outY = cy - 1350f
    pilot.x = outX
    pilot.y = outY
    pilot.vx = 0f
    pilot.vy = 0f
    pilot.damagedRegenTimer = 10f
    pilot.primaryAttackRegenTimer = 0f
    testEngine.fluxRegenZones.clear()
    pilot.flux = 200f
    testEngine.stepSimulation(0.50f)
    val baseGainOutside = pilot.flux - 200f

    pilot.x = outX
    pilot.y = outY
    pilot.vx = 0f
    pilot.vy = 0f
    pilot.damagedRegenTimer = 10f
    pilot.primaryAttackRegenTimer = 0f
    testEngine.fluxRegenZones.add(
      com.example.engine.FluxRegenZoneEntity(
        id = "test_conduit_outside",
        ownerId = pilot.id,
        ownerFreq = pilot.freq,
        x = outX,
        y = outY,
        radius = 240f,
        life = 8.0f,
        maxLife = 8.0f,
        regenPerSec = 110f,
      )
    )
    pilot.flux = 200f
    testEngine.stepSimulation(0.50f)
    val conduitDeltaOutside = (pilot.flux - 200f) - baseGainOutside
    assertEquals("Conduit delta inside Center Ring must scale to 40% (+22F per 0.5s)", 22f, conduitDeltaInside, 2.0f)
    assertEquals("Conduit delta outside Center Ring must remain 100% (+55F per 0.5s)", 55f, conduitDeltaOutside, 2.0f)

    // 6. Verify Build #236 version lockstep and cumulative Build #1..#236 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 236", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 236)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #236", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 236 })
    assertEquals(
      "Build #235 badgeLabel must be updated to STATION MASK",
      "STATION MASK",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 235 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve full historical archive", com.example.ui.RIFT_FULL_CHANGELOG.size >= 180)
    val recordedBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in 220..236) {
      assertTrue("Changelog must preserve Build #$b", recordedBuilds.contains(b))
    }
  }
}





```

### FILE: app/src/test/java/com/example/RiftViewportSmokeTest.kt
```
package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.CloudSyncHealth
import com.example.data.LeaderboardEntry
import com.example.data.LivePilotState
import com.example.data.RiftBillingManager
import com.example.data.SyndicateInfo
import com.example.engine.RankedGameMode
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftGameEngine
import com.example.engine.RiftSoundSynthesizer
import com.example.ui.CURRENT_RIFT_BUILD_VERSION
import com.example.ui.NexusAiConsoleModal
import com.example.ui.NexusChatMessage
import com.example.ui.NexusCoreNode
import com.example.ui.NexusStreamState
import com.example.ui.OverwatchRiftInstance
import com.example.ui.RIFT_FULL_CHANGELOG
import com.example.ui.RiftCalibrationDialog
import com.example.ui.RiftChangelogModal
import com.example.ui.RiftHudOverlay
import com.example.ui.theme.MyApplicationTheme
import kotlin.math.abs
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RiftViewportSmokeTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Before
  fun setUp() {
    RiftSoundSynthesizer.notifyAppForegroundState(false)
    RiftCalibrationState.resetAll(context = null, engine = null)
  }

  @After
  fun tearDown() {
    RiftSoundSynthesizer.notifyAppForegroundState(false)
    RiftSoundSynthesizer.activeInstance?.release()
    RiftSoundSynthesizer.activeInstance = null
    RiftCalibrationState.resetAll(context = null, engine = null)
  }

  private fun settleUi() {
    if (composeTestRule.mainClock.autoAdvance) {
      composeTestRule.waitForIdle()
    } else {
      composeTestRule.mainClock.advanceTimeByFrame()
      composeTestRule.waitForIdle()
    }
  }

  private fun assertAllVisibleTagsInsideRoot(tags: List<String>) {
    settleUi()
    val rootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val rootLeftPx = rootNode.positionInRoot.x
    val rootTopPx = rootNode.positionInRoot.y
    val rootWidthPx = rootNode.size.width.toFloat()
    val rootHeightPx = rootNode.size.height.toFloat()
    val rootRightPx = rootLeftPx + rootWidthPx
    val rootBottomPx = rootTopPx + rootHeightPx
    assertTrue("Root width must be positive ($rootWidthPx px)", rootWidthPx > 0f)
    assertTrue("Root height must be positive ($rootHeightPx px)", rootHeightPx > 0f)
    val tolerancePx = 2f * rootNode.layoutInfo.density.density
    for (tag in tags) {
      val matches = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
      assertTrue("Expected testTag '$tag' to exist in composition tree", matches.isNotEmpty())
      val node = matches.first()
      val leftPx = node.positionInRoot.x
      val topPx = node.positionInRoot.y
      val widthPx = node.size.width.toFloat()
      val heightPx = node.size.height.toFloat()
      val rightPx = leftPx + widthPx
      val bottomPx = topPx + heightPx
      assertTrue("Tag '$tag' has non-positive width ($widthPx px)", widthPx > 0f)
      assertTrue("Tag '$tag' has non-positive height ($heightPx px)", heightPx > 0f)
      assertTrue(
        "Tag '$tag' clipped left: left=${leftPx}px, rootLeft=${rootLeftPx}px",
        leftPx >= rootLeftPx - tolerancePx,
      )
      assertTrue(
        "Tag '$tag' clipped right: right=${rightPx}px, rootRight=${rootRightPx}px",
        rightPx <= rootRightPx + tolerancePx,
      )
      assertTrue(
        "Tag '$tag' clipped top: top=${topPx}px, rootTop=${rootTopPx}px",
        topPx >= rootTopPx - tolerancePx,
      )
      assertTrue(
        "Tag '$tag' clipped bottom: bottom=${bottomPx}px, rootBottom=${rootBottomPx}px",
        bottomPx <= rootBottomPx + tolerancePx,
      )
    }
  }

  private fun assertNoBannedCopyOrEmojis() {
    composeTestRule.waitForIdle()
    val allNodes =
      composeTestRule.onAllNodes(SemanticsMatcher("all_semantics_nodes") { true }, useUnmergedTree = true)
        .fetchSemanticsNodes()
    val collectedStrings = ArrayList<String>(allNodes.size * 2)
    for (node in allNodes) {
      val cfg = node.config
      if (SemanticsProperties.Text in cfg) {
        cfg[SemanticsProperties.Text].forEach { collectedStrings.add(it.text) }
      }
      if (SemanticsProperties.EditableText in cfg) {
        collectedStrings.add(cfg[SemanticsProperties.EditableText].text)
      }
      if (SemanticsProperties.ContentDescription in cfg) {
        collectedStrings.addAll(cfg[SemanticsProperties.ContentDescription])
      }
    }
    for (raw in collectedStrings) {
      if (raw.isEmpty()) continue
      for (ch in raw) {
        val code = ch.code
        val isEmoji =
          Character.isSurrogate(ch) ||
            code == 0xFE0F ||
            code in 0x2600..0x27BF ||
            code in 0x23E9..0x23FF ||
            code == 0x2B50 ||
            code == 0x2B55
        assertFalse("Found disallowed emoji/symbol U+${code.toString(16)} in UI string: '$raw'", isEmoji)
      }
      for (pattern in BANNED_COPY_PATTERNS) {
        assertFalse(
          "Found banned jargon matching '${pattern.pattern}' in UI string: '$raw'",
          pattern.containsMatchIn(raw),
        )
      }
    }
  }

  private fun clickFirstTag(tag: String, scrollFirst: Boolean = false) {
    val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).onFirst()
    if (scrollFirst) {
      runCatching { node.performScrollTo() }
    }
    node.performClick()
    settleUi()
  }

  private fun buildSampleOverwatchInstances(): List<OverwatchRiftInstance> =
    listOf(
      OverwatchRiftInstance(
        key = "SECTOR_CONVERGENCE",
        modeTitle = "CONVERGENCE",
        riftLabel = "SECTOR ALPHA",
        rankedMode = RankedGameMode.SECTOR_CONVERGENCE,
        customConfig = null,
        pilotCount = 6,
        combinedResonance = 1860,
        seedSalt = 101,
        avgResonance = 310,
        remainingSeconds = 2400,
      ),
      OverwatchRiftInstance(
        key = "FLUX_CORE",
        modeTitle = "FLUX CORE",
        riftLabel = "CORE BETA",
        rankedMode = RankedGameMode.FLUX_CORE,
        customConfig = null,
        pilotCount = 4,
        combinedResonance = 1120,
        seedSalt = 202,
        avgResonance = 280,
        remainingSeconds = 1800,
      ),
    )

  private fun buildSamplePilots(): List<LivePilotState> =
    listOf(
      LivePilotState(
        id = "pilot_2",
        userId = "pilot_2",
        callsign = "VANGUARD",
        syndicateTag = "NOVA",
        shipId = 2L,
        sectorId = "RIFT_HUB",
        bounty = 420L,
        liveResonance = 420L,
      ),
      LivePilotState(
        id = "pilot_3",
        userId = "pilot_3",
        callsign = "SPECTRE",
        syndicateTag = "SOL",
        shipId = 5L,
        sectorId = "SECTOR_CONVERGENCE",
        bounty = 610L,
        liveResonance = 610L,
      ),
    )

  private fun buildSampleSyndicates(): List<SyndicateInfo> =
    listOf(
      SyndicateInfo(
        tag = "NOVA",
        name = "SOLAR NOVA",
        motto = "Hold the Rift horizon.",
        memberCount = 12,
        combinedBounty = 9400L,
        isCustom = false,
      ),
    )

  private fun buildSampleLeaderboard(): List<LeaderboardEntry> =
    listOf(
      LeaderboardEntry(
        userId = "pilot_1",
        callsign = "TESTPILOT",
        syndicateTag = "NOVA",
        shipId = 1L,
        pvpBounty = 320L,
        allTimeBounty = 320L,
      ),
      LeaderboardEntry(
        userId = "pilot_2",
        callsign = "VANGUARD",
        syndicateTag = "NOVA",
        shipId = 2L,
        pvpBounty = 420L,
        allTimeBounty = 420L,
      ),
    )

  private class HubHarnessCounters {
    var showWelcome by mutableStateOf(true)
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var enterPracticeRiftCount by mutableIntStateOf(0)
    var openChangelogCount by mutableIntStateOf(0)
  }

  private fun mountHubHarness(): HubHarnessCounters {
    val state = HubHarnessCounters()
    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "320",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "TESTPILOT",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            currentUserId = "pilot_1",
            totalOnlinePilots = 3,
            syndicateOnlineCount = 2,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            onEnterPracticeRift = { state.enterPracticeRiftCount++ },
            onOpenHowToPlayTutorial = { state.enterPracticeRiftCount++ },
            activeNode = state.activeNode,
            onSelectNode = { state.activeNode = it },
            onSelectNexusLobby = { state.activeNode = NexusCoreNode.ORBITAL_HUB },
            onOpenChangelogModal = { state.openChangelogCount++ },
            liveResonance = 320,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = state.showWelcome,
            onDismissStartupWelcomePrompt = { state.showWelcome = false },
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    return state
  }

  private fun verifyHubMainAndFullBaySweep(state: HubHarnessCounters) {
    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)
    assertNoBannedCopyOrEmojis()
    if (RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE) {
      assertTrue(
        "Tester Shard treasury invariant must render 999 on Rift Hub",
        composeTestRule
          .onAllNodesWithText("999", substring = true, useUnmergedTree = true)
          .fetchSemanticsNodes()
          .isNotEmpty(),
      )
    }

    // 1. Hangar Deck -> Unified 5 stat tiles + Primary/Secondary sockets + Closeup toggle -> Cosmetics -> Weapon Intel -> Compare -> Rift Frame click-only inspect/install/compare
    val allFiveStatTags =
      listOf(
        "hangar_stat_btn_max_flux",
        "hangar_stat_btn_regen",
        "hangar_stat_btn_max_spd",
        "hangar_stat_btn_thrust",
        "hangar_stat_btn_turn",
      )
    val hangarSocketAndPreviewTags =
      listOf(
        "overwatch_ship_primary_socket",
        "overwatch_ship_secondary_socket",
        "overwatch_preview_toggle_closeup",
      )
    clickFirstTag("nexus_node_hangar_deck")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "hangar_bay_ship_1",
        "hangar_bay_ship_4",
        "hangar_bay_ship_5",
        "hangar_bay_ship_6",
        "hangar_bay_ship_7",
        "hangar_bay_ship_8",
        "hangar_bay_ship_9",
        "hangar_bay_ship_10",
        "hangar_compare_button",
        "overwatch_compare_checkbox",
        "overwatch_ship_charge_button",
        "rift_frame_right_cosmetics_bay",
        "hangar_cosmetic_tab_skins",
        "hangar_cosmetic_tab_finish",
        "hangar_cosmetic_tab_halos",
      ) + allFiveStatTags + hangarSocketAndPreviewTags,
    )
    assertNoBannedCopyOrEmojis()

    // 1a. Toggle Static Cosmetic Close-Up and resume Live Duel
    clickFirstTag("overwatch_preview_toggle_closeup")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + hangarSocketAndPreviewTags)
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_preview_toggle_closeup")

    // 1b. Tap Primary Weapon Socket -> Weapon Inspect -> Top-Scoop < HANGAR returns to ShipInspect (not Hub!)
    clickFirstTag("overwatch_ship_primary_socket")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_weapon_inspect",
        "overwatch_weapon_compare_checkbox",
        "overwatch_weapon_open_compare_btn",
        "overwatch_bottom_scoop_done_btn",
      ),
    )
    assertTrue(
      "Top scoop must show < HANGAR while inspecting a weapon inside Hangar",
      composeTestRule
        .onAllNodesWithText("< HANGAR", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isNotEmpty(),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + hangarSocketAndPreviewTags)

    // 1c. Single-Stat Compare -> Bottom-Scoop DONE
    clickFirstTag("hangar_stat_btn_max_flux")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_bottom_scoop_done_btn"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_bottom_scoop_done_btn")

    // 1d. Right-Side Tabbed Cosmetics Live Preview (never replaces Overwatch ShipInspect)
    clickFirstTag("hangar_cosmetic_item_hull_trim_1")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + listOf("overwatch_ship_charge_button"))
    assertNoBannedCopyOrEmojis()

    clickFirstTag("hangar_cosmetic_tab_finish")
    assertAllVisibleTagsInsideRoot(listOf("hangar_cosmetic_item_kill_finisher_1") + allFiveStatTags)
    clickFirstTag("hangar_cosmetic_item_kill_finisher_1")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + listOf("overwatch_ship_charge_button"))
    assertNoBannedCopyOrEmojis()

    clickFirstTag("hangar_cosmetic_tab_halos")
    assertAllVisibleTagsInsideRoot(listOf("hangar_cosmetic_item_hvt_halo_1") + allFiveStatTags)
    clickFirstTag("hangar_cosmetic_item_hvt_halo_1")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + listOf("overwatch_ship_charge_button"))
    assertNoBannedCopyOrEmojis()

    // Switch back to Skins tab so default state is clean
    clickFirstTag("hangar_cosmetic_tab_skins")

    // 1e. Unified 3-Tab Overwatch Compare Workbench (SHIPS / PRIMARY / SECONDARY) -> Pick 2 -> Compare -> PICK AGAIN -> DONE
    clickFirstTag("hangar_compare_button")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_compare_launch_btn",
        "overwatch_compare_tab_ships",
        "overwatch_compare_tab_primary",
        "overwatch_compare_tab_secondary",
        "overwatch_bottom_scoop_done_btn",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_compare_tab_primary")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_compare_launch_btn", "overwatch_bottom_scoop_done_btn"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_compare_tab_secondary")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_compare_launch_btn", "overwatch_bottom_scoop_done_btn"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_compare_tab_ships")
    clickFirstTag("overwatch_compare_pick_ship_1", scrollFirst = true)
    clickFirstTag("overwatch_compare_pick_ship_5", scrollFirst = true)
    clickFirstTag("overwatch_compare_launch_btn")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_ship_compare",
        "overwatch_compare_pick_again_btn",
        "overwatch_bottom_scoop_done_btn",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_bottom_scoop_done_btn")

    // 1f. Ship 10 (unified 5 stat tiles + sockets + CUSTOMIZE button inside bounds) -> Rift Frame Drydock
    clickFirstTag("hangar_bay_ship_10")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + hangarSocketAndPreviewTags + listOf("overwatch_customize_rift_frame_btn"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_customize_rift_frame_btn")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "rift_frame_left_loadout_bay",
        "rift_frame_right_cosmetics_bay",
        "rift_frame_weapon_tab_pri",
        "rift_frame_weapon_tab_sec",
        "rift_frame_compare_weapon_button",
        "overwatch_rift_frame_drydock",
        "drydock_stat_btn_flux",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("drydock_stat_btn_flux")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_slider_workbench",
        "overwatch_bottom_scoop_done_btn",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_bottom_scoop_done_btn")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_rift_frame_drydock"))

    // 1g. Click-Only Weapon Inspect -> Top-Scoop < RIFT FRAME cancels back to Drydock -> Re-inspect + Compare + Install -> Weapon Compare -> DONE
    clickFirstTag("rift_frame_pri_heavy_plasma", scrollFirst = true)
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_weapon_inspect",
        "overwatch_weapon_compare_checkbox",
        "overwatch_bottom_scoop_install_btn",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_rift_frame_drydock"))

    clickFirstTag("rift_frame_pri_heavy_plasma", scrollFirst = true)
    clickFirstTag("overwatch_weapon_compare_checkbox")
    clickFirstTag("overwatch_bottom_scoop_install_btn")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_rift_frame_drydock"))

    clickFirstTag("rift_frame_compare_weapon_button")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_weapon_compare",
        "overwatch_bottom_scoop_done_btn",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_bottom_scoop_done_btn")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_rift_frame_drydock"))

    // Top scoop in Rift Frame returns to Hangar Deck, then second tap returns to Rift Hub
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(listOf("hangar_bay_ship_1", "hangar_compare_button"))
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)

    // 2. Resonance Bay -> Return to Hub
    clickFirstTag("nexus_node_resonance")
    assertAllVisibleTagsInsideRoot(listOf("nexus_scoop_window_identifier"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")

    // 3. Active Rifts Bay -> Skirmish Overwatch Bracket Pills + Public Browser / Create Rift Overhaul -> Return to Hub
    clickFirstTag("nexus_node_convergence_gate")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "game_mode_card_RIFT_SKIRMISH",
        "custom_right_tab_0",
        "custom_right_tab_1",
        "custom_join_code_input",
        "custom_btn_join_code",
      ),
    )
    clickFirstTag("game_mode_card_RIFT_SKIRMISH", scrollFirst = true)
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "overwatch_mode_bracket_2",
        "overwatch_mode_bracket_3",
        "overwatch_mode_bracket_4",
        "overwatch_mode_bracket_5",
        "overwatch_mode_rift_in_btn",
        "overwatch_info_close_button",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_mode_bracket_4")
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_info_close_button")

    // Switch right wing to CREATE RIFT: room code bar must hide, room title input + conditional Skirmish team size chips appear
    clickFirstTag("custom_right_tab_1")
    assertTrue(
      "custom_join_code_input must not appear in CREATE RIFT tab",
      composeTestRule.onAllNodesWithTag("custom_join_code_input", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertAllVisibleTagsInsideRoot(listOf("custom_room_title_input"))
    clickFirstTag("hub_custom_base_mode_RIFT_SKIRMISH", scrollFirst = true)
    listOf(
      "custom_create_bracket_2",
      "custom_create_bracket_3",
      "custom_create_bracket_4",
      "custom_create_bracket_5",
    ).forEach { bracketTag ->
      runCatching {
        composeTestRule.onAllNodesWithTag(bracketTag, useUnmergedTree = true).onFirst().performScrollTo()
      }
      assertAllVisibleTagsInsideRoot(listOf(bracketTag))
    }
    assertNoBannedCopyOrEmojis()
    clickFirstTag("custom_right_tab_0")
    assertAllVisibleTagsInsideRoot(listOf("custom_join_code_input", "custom_btn_join_code"))
    clickFirstTag("nexus_scoop_window_identifier")

    // 4. Full-Screen Subspace Comms -> Return to Hub
    clickFirstTag("nexus_node_subspace_comms")
    assertEquals(NexusCoreNode.SUBSPACE_COMMS, state.activeNode)
    assertAllVisibleTagsInsideRoot(listOf("nexus_btn_back_to_hub"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_btn_back_to_hub")
    assertEquals(NexusCoreNode.ORBITAL_HUB, state.activeNode)

    // 5. Squadron Bay -> Return to Hub
    clickFirstTag("nexus_top_wing")
    assertAllVisibleTagsInsideRoot(listOf("nexus_scoop_window_identifier"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")

    // 6. Syndicates Bay -> Return to Hub
    clickFirstTag("nexus_top_syn")
    assertAllVisibleTagsInsideRoot(listOf("nexus_scoop_window_identifier"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")

    // 7. Pilot Dossier Bay (Left Identity + 3-Tab Right: CAREER / HULLS / TELEMETRY) -> Return to Hub
    clickFirstTag("nexus_top_callsign")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "dossier_left_identity_bay",
        "dossier_right_career_bay",
        "dossier_right_tab_0",
        "dossier_right_tab_1",
        "dossier_right_tab_2",
      ),
    )
    clickFirstTag("dossier_right_tab_0")
    assertAllVisibleTagsInsideRoot(listOf("dossier_career_stats_grid"))
    assertNoBannedCopyOrEmojis()

    clickFirstTag("dossier_right_tab_1")
    val perShipNodes =
      composeTestRule.onAllNodesWithTag("dossier_per_ship_mastery", useUnmergedTree = true).fetchSemanticsNodes()
    assertTrue("Expected dossier_per_ship_mastery in Dossier HULLS tab", perShipNodes.isNotEmpty())
    val dossierRootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val dossierTolPx = 2f * dossierRootNode.layoutInfo.density.density
    val perShipNode = perShipNodes.first()
    assertTrue("dossier_per_ship_mastery must have positive bounds", perShipNode.size.width > 0 && perShipNode.size.height > 0)
    assertTrue(
      "dossier_per_ship_mastery clipped horizontally",
      perShipNode.positionInRoot.x >= dossierRootNode.positionInRoot.x - dossierTolPx &&
        perShipNode.positionInRoot.x + perShipNode.size.width <=
          dossierRootNode.positionInRoot.x + dossierRootNode.size.width + dossierTolPx,
    )
    assertNoBannedCopyOrEmojis()

    clickFirstTag("dossier_right_tab_2")
    runCatching {
      composeTestRule.onAllNodesWithTag("dossier_btn_survival_sheet", useUnmergedTree = true).onFirst().performScrollTo()
    }
    assertAllVisibleTagsInsideRoot(listOf("dossier_btn_survival_sheet"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")

    // 8. Rift Shards Store Bay -> Return to Hub
    clickFirstTag("nexus_top_shards")
    assertAllVisibleTagsInsideRoot(listOf("nexus_scoop_window_identifier"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")

    // 9. Helm Systems (Controls / Audio Synth Deck / System), Patch Log, Codex tabs -> Return to Hub
    clickFirstTag("nexus_node_helm_systems")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "helm_left_systems_bay",
        "helm_systems_tab_0",
        "helm_systems_tab_1",
        "helm_systems_tab_2",
        "helm_open_changelog",
      ),
    )
    assertNoBannedCopyOrEmojis()

    val changelogBefore = state.openChangelogCount
    clickFirstTag("helm_open_changelog")
    assertEquals(changelogBefore + 1, state.openChangelogCount)

    clickFirstTag("helm_systems_tab_1")
    // Verify embedded 3-Track Procedural Synth Deck, Combat SFX Prompt Forge, Reset Synth, and absence of Graphics Mode
    val synthDeckNodes =
      composeTestRule.onAllNodesWithTag("helm_procedural_synth_deck", useUnmergedTree = true).fetchSemanticsNodes()
    assertTrue("Expected helm_procedural_synth_deck in Helm Audio tab", synthDeckNodes.isNotEmpty())
    val rootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val rootTolerancePx = 2f * rootNode.layoutInfo.density.density
    val deckNode = synthDeckNodes.first()
    assertTrue("helm_procedural_synth_deck must have positive bounds", deckNode.size.width > 0 && deckNode.size.height > 0)
    assertTrue(
      "helm_procedural_synth_deck clipped horizontally",
      deckNode.positionInRoot.x >= rootNode.positionInRoot.x - rootTolerancePx &&
        deckNode.positionInRoot.x + deckNode.size.width <= rootNode.positionInRoot.x + rootNode.size.width + rootTolerancePx,
    )
    listOf(
      "helm_sfx_prompt_input",
      "helm_sfx_forge_btn",
      "helm_synth_reset_btn",
    ).forEach { audioTag ->
      runCatching {
        composeTestRule.onAllNodesWithTag(audioTag, useUnmergedTree = true).onFirst().performScrollTo()
      }
      assertAllVisibleTagsInsideRoot(listOf(audioTag))
    }
    assertTrue(
      "helm_low_graphics_toggle must not appear in Helm AUDIO tab",
      composeTestRule.onAllNodesWithTag("helm_low_graphics_toggle", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()

    clickFirstTag("helm_systems_tab_2")
    listOf(
      "helm_low_graphics_toggle",
      "helm_toggle_graphics_tier",
      "helm_toggle_frame_pacing",
      "helm_start_tutorial",
    ).forEach { systemTag ->
      runCatching {
        composeTestRule.onAllNodesWithTag(systemTag, useUnmergedTree = true).onFirst().performScrollTo()
      }
      assertAllVisibleTagsInsideRoot(listOf(systemTag))
    }
    assertNoBannedCopyOrEmojis()

    for (codexIdx in 0..3) {
      clickFirstTag("helm_codex_tab_$codexIdx")
      assertNoBannedCopyOrEmojis()
    }
    assertTrue(
      "helm_codex_tab_4 (removed SHIPS tab) must not exist in Helm Tactical Codex",
      composeTestRule.onAllNodesWithTag("helm_codex_tab_4", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun phone960x540_hubCornerPodsAndFullBaySweep_zeroClippingOrCrash() {
    val state = mountHubHarness()

    // Welcome briefing verification & full 6-step guided Hub tutorial walkthrough
    assertAllVisibleTagsInsideRoot(
      listOf("rift_startup_welcome_prompt", "welcome_btn_skip", "welcome_btn_tutorial"),
    )
    assertNoBannedCopyOrEmojis()

    clickFirstTag("welcome_btn_tutorial")
    assertFalse("Welcome overlay should dismiss when Tutorial starts", state.showWelcome)

    for (step in 1..6) {
      assertAllVisibleTagsInsideRoot(listOf("hub_guided_tutorial_card", "hub_tutorial_btn_next"))
      assertNoBannedCopyOrEmojis()
      clickFirstTag("hub_tutorial_btn_next")
    }
    assertEquals(1, state.enterPracticeRiftCount)

    verifyHubMainAndFullBaySweep(state)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h600dp-land-xhdpi")
  fun tablet88Inch16x10_hubAndSubBays_zeroClippingOrCrash() {
    val state = mountHubHarness()

    assertAllVisibleTagsInsideRoot(
      listOf("rift_startup_welcome_prompt", "welcome_btn_skip", "welcome_btn_tutorial"),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("welcome_btn_skip")
    assertFalse("Welcome overlay should dismiss on Skip", state.showWelcome)

    verifyHubMainAndFullBaySweep(state)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w800dp-h500dp-land-xhdpi")
  fun virtualViewportScalerAndChangelog_verifyDensityAndDismissal() {
    var nativeDensity = 0f
    var scaledCapturedDensity = 0f
    var changelogAcknowledged by mutableStateOf(false)

    composeTestRule.mainClock.autoAdvance = false
    try {
      composeTestRule.setContent {
        MyApplicationTheme {
          nativeDensity = LocalDensity.current.density
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            scaledCapturedDensity = LocalDensity.current.density
            RiftChangelogModal(
              lastSeenBuild = CURRENT_RIFT_BUILD_VERSION - 1,
              onAcknowledgeAndContinue = { changelogAcknowledged = true },
            )
          }
        }
      }
      settleUi()
      composeTestRule.mainClock.advanceTimeByFrame()

      assertTrue("Native density must be positive", nativeDensity > 0f)
      assertTrue(
        "bypassScaling = false must compute 960x540 virtual viewport density cleanly",
        abs(scaledCapturedDensity - (1600f / 960f).coerceAtMost(1000f / 540f)) < 0.05f,
      )
      assertAllVisibleTagsInsideRoot(listOf("rift_changelog_modal", "changelog_btn_continue"))
      assertTrue(
        "Changelog modal must display current build version $CURRENT_RIFT_BUILD_VERSION",
        composeTestRule.onAllNodesWithText(
          "BUILD #$CURRENT_RIFT_BUILD_VERSION",
          substring = true,
          useUnmergedTree = true,
        ).fetchSemanticsNodes().isNotEmpty(),
      )
      RIFT_FULL_CHANGELOG.take(3).forEach { entry ->
        val entryText = buildString {
          append(entry.headline).append(' ')
          append(entry.badgeLabel).append(' ')
          entry.highlights.forEach { append(it).append(' ') }
        }
        for (pattern in LEGACY_HUD_FORBIDDEN_PATTERNS) {
          assertFalse(
            "Found forbidden legacy phrase '${pattern.pattern}' in BUILD #${entry.buildNumber} changelog: '$entryText'",
            pattern.containsMatchIn(entryText),
          )
        }
      }
      clickFirstTag("changelog_btn_continue")
      assertTrue("Changelog acknowledge button must invoke dismissal callback", changelogAcknowledged)
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun hudCalibrationAndChangelogCopy_forbidsLegacyTerms() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val sfx = RiftSoundSynthesizer(context.cacheDir)
    val engine = RiftGameEngine(sfx)
    var showCalibrationOverlay by mutableStateOf(false)
    composeTestRule.mainClock.autoAdvance = false
    try {
      engine.isEphemeralPracticeRift = true
      engine.localPlayer.x = engine.arenaCenterX
      engine.localPlayer.y = engine.arenaCenterY
      engine.localPlayer.inSafeZone = true
      engine.localPlayer.respawnTimer = 0f
      engine.localPlayer.safeZoneLockoutTimer = 3.2f
      engine.localPlayer.safeZoneStayTimer = 2f
      RiftCalibrationState.isUiUnlockedForDragging = false
      RiftCalibrationState.minimapHidden = false

      composeTestRule.setContent {
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            if (showCalibrationOverlay) {
              RiftCalibrationDialog(
                engine = engine,
                onDismiss = {},
              )
            } else {
              RiftHudOverlay(
                engine = engine,
                fps = 60,
                sfxEnabled = true,
                unreadCommsCount = 0,
                toastMessage = null,
                frameTick = 1,
                onOpenHangar = {},
                onOpenCodex = {},
                onOpenSyndicateCommand = {},
                onOpenArmadaFleet = {},
                onOpenComms = {},
                onOpenDossier = {},
                onOpenSettings = {},
                onEngageBrake = {},
                onToggleMultifire = {},
              )
            }
          }
        }
      }
      settleUi()
      composeTestRule.mainClock.advanceTimeByFrame()

      fun assertNoOverlap(tagA: String, tagB: String) {
        val nodeA = composeTestRule.onAllNodesWithTag(tagA, useUnmergedTree = true).fetchSemanticsNodes().first()
        val nodeB = composeTestRule.onAllNodesWithTag(tagB, useUnmergedTree = true).fetchSemanticsNodes().first()
        val aLeft = nodeA.positionInRoot.x
        val aTop = nodeA.positionInRoot.y
        val aRight = aLeft + nodeA.size.width
        val aBottom = aTop + nodeA.size.height
        val bLeft = nodeB.positionInRoot.x
        val bTop = nodeB.positionInRoot.y
        val bRight = bLeft + nodeB.size.width
        val bBottom = bTop + nodeB.size.height
        val overlaps = aLeft < bRight && aRight > bLeft && aTop < bBottom && aBottom > bTop
        assertFalse(
          "Expected '$tagA' ($aLeft,$aTop-$aRight,$aBottom) not to overlap '$tagB' ($bLeft,$bTop-$bRight,$bBottom)",
          overlaps,
        )
      }

      // Minimap ON: circular radar, both mirrored bottom Flux bars, Sanctuary banner, and tactical toast all fit with zero overlap
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hud_circular_radar",
          "hud_bottom_flux_bars_row",
          "hud_flux_bar_left",
          "hud_flux_bar_right",
          "hud_sanctuary_status_banner",
          "hud_tactical_toast",
        )
      )
      assertNoOverlap("hud_flux_bar_left", "hud_tactical_toast")
      assertNoOverlap("hud_flux_bar_right", "hud_tactical_toast")
      assertNoOverlap("hud_sanctuary_status_banner", "hud_tactical_toast")
      assertNoOverlap("hud_sanctuary_status_banner", "hud_bottom_flux_bars_row")
      val leftFluxNode = composeTestRule.onAllNodesWithTag("hud_flux_bar_left", useUnmergedTree = true).fetchSemanticsNodes().first()
      val rightFluxNode = composeTestRule.onAllNodesWithTag("hud_flux_bar_right", useUnmergedTree = true).fetchSemanticsNodes().first()
      assertEquals("Mirrored bottom Flux bars must have identical width", leftFluxNode.size.width, rightFluxNode.size.width)
      assertEquals("Mirrored bottom Flux bars must have identical height", leftFluxNode.size.height, rightFluxNode.size.height)
      assertTrue(
        "Left Flux bar must sit cleanly to the left of right Flux bar",
        leftFluxNode.positionInRoot.x + leftFluxNode.size.width < rightFluxNode.positionInRoot.x,
      )

      assertTrue(
        "HUD Sanctuary banner must render RIFT STATION SANCTUARY",
        composeTestRule.onAllNodesWithText("RIFT STATION SANCTUARY", substring = true, useUnmergedTree = true)
          .fetchSemanticsNodes().isNotEmpty(),
      )
      assertTrue(
        "HUD lockout banner must render SANCTUARY LOCKED",
        composeTestRule.onAllNodesWithText("SANCTUARY LOCKED", substring = true, useUnmergedTree = true)
          .fetchSemanticsNodes().isNotEmpty(),
      )
      assertTrue(
        "Practice Range top-bar exit button must render EXIT RIFT",
        composeTestRule.onAllNodesWithText("EXIT RIFT", substring = true, useUnmergedTree = true)
          .fetchSemanticsNodes().isNotEmpty(),
      )
      assertNoBannedCopyOrEmojis()

      // Minimap OFF: circular radar is hidden and the bottom console renders a single unified Flux bar with zero overlap
      RiftCalibrationState.minimapHidden = true
      settleUi()
      composeTestRule.mainClock.advanceTimeByFrame()
      assertTrue(
        "Circular radar minimap must hide when RiftCalibrationState.minimapHidden is true",
        composeTestRule.onAllNodesWithTag("hud_circular_radar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertTrue(
        "Mirrored left Flux bar tag must not exist when minimap is hidden",
        composeTestRule.onAllNodesWithTag("hud_flux_bar_left", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertTrue(
        "Mirrored right Flux bar tag must not exist when minimap is hidden",
        composeTestRule.onAllNodesWithTag("hud_flux_bar_right", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hud_bottom_flux_bars_row",
          "hud_flux_bar_single",
          "hud_sanctuary_status_banner",
          "hud_tactical_toast",
        )
      )
      assertNoOverlap("hud_flux_bar_single", "hud_tactical_toast")
      assertNoOverlap("hud_sanctuary_status_banner", "hud_bottom_flux_bars_row")

      RiftCalibrationState.minimapHidden = false
      RiftCalibrationState.isUiUnlockedForDragging = true
      showCalibrationOverlay = true
      settleUi()
      composeTestRule.mainClock.advanceTimeByFrame()

      assertTrue(
        "Calibration drag bar must render LOCK & RETURN TO HELM",
        composeTestRule.onAllNodesWithText("LOCK & RETURN TO HELM", substring = true, useUnmergedTree = true)
          .fetchSemanticsNodes().isNotEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftCalibrationState.minimapHidden = false
      RiftCalibrationState.isUiUnlockedForDragging = false
      composeTestRule.mainClock.autoAdvance = true
      sfx.release()
    }
  }

  @Test
  fun audioLifecycleSilence_togglesCleanlyAcrossPauseAndResume() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val sfx = RiftSoundSynthesizer(context.cacheDir)
    try {
      RiftSoundSynthesizer.activeInstance = sfx

      RiftSoundSynthesizer.notifyAppForegroundState(false)
      assertFalse(
        "Audio foreground state must be false after backgrounding",
        RiftSoundSynthesizer.isAppCurrentlyForeground(),
      )

      RiftSoundSynthesizer.notifyAppForegroundState(true)
      assertTrue(
        "Audio foreground state must be true after resuming",
        RiftSoundSynthesizer.isAppCurrentlyForeground(),
      )

      RiftSoundSynthesizer.notifyAppForegroundState(false)
      assertFalse(
        "Audio foreground state must return to false on pause/stop",
        RiftSoundSynthesizer.isAppCurrentlyForeground(),
      )
    } finally {
      sfx.release()
      RiftSoundSynthesizer.activeInstance = null
    }
  }

  companion object {
    private val HUB_MAIN_CORE_TAGS =
      listOf(
        "nexus_top_callsign",
        "nexus_btn_how_to_play",
        "nexus_top_shards",
        "nexus_node_helm_systems",
        "nexus_top_syn",
        "nexus_top_wing",
        "nexus_node_hangar_deck",
        "nexus_node_resonance",
        "nexus_node_subspace_comms",
        "nexus_node_convergence_gate",
        "nexus_overwatch_terminal_readout",
        "nexus_overwatch_bottom_scoop_readout",
      )

    private val LEGACY_HUD_FORBIDDEN_PATTERNS =
      listOf(
        Regex("\\bSAFE\\s+HARBOR\\b", RegexOption.IGNORE_CASE),
        Regex("\\bSTAR\\s+FORGE\\b", RegexOption.IGNORE_CASE),
        Regex("\\bRIFT\\s+IN\\b", RegexOption.IGNORE_CASE),
        Regex("\\bRIFT\\s+OUT\\b", RegexOption.IGNORE_CASE),
      )

    private val BANNED_COPY_PATTERNS =
      listOf(
        Regex("\\bNEXUS\\s+HUB\\b", RegexOption.IGNORE_CASE),
        Regex("\\bNEXUS\\s+AI\\b", RegexOption.IGNORE_CASE),
        Regex("\\bNEXUS\\s+STATION\\b", RegexOption.IGNORE_CASE),
        Regex("\\bHVT\\b", RegexOption.IGNORE_CASE),
        Regex("\\bHIGH-VALUE\\s+TARGET", RegexOption.IGNORE_CASE),
        Regex("\\bDYSON\\b", RegexOption.IGNORE_CASE),
        Regex("\\bBOUNTY\\b", RegexOption.IGNORE_CASE),
        Regex("\\bBTY\\b", RegexOption.IGNORE_CASE),
        Regex("\\bCLANS\\b", RegexOption.IGNORE_CASE),
        Regex("\\bDOOMSDAY\\b", RegexOption.IGNORE_CASE),
        Regex("HOW\\s+TO\\?", RegexOption.IGNORE_CASE),
        Regex("\\bSTRIKE\\s+WING\\b", RegexOption.IGNORE_CASE),
        Regex("\\bPILOT\\s+LEVEL\\b", RegexOption.IGNORE_CASE),
        Regex("\\bSAFE\\s+HARBOR\\b", RegexOption.IGNORE_CASE),
        Regex("\\bSTAR\\s+FORGE\\b", RegexOption.IGNORE_CASE),
        Regex("\\bRIFT\\s+IN\\b", RegexOption.IGNORE_CASE),
        Regex("\\bRIFT\\s+OUT\\b", RegexOption.IGNORE_CASE),
      )
  }
}

```

### FILE: app/src/test/java/com/example/base/FirestoreEmulatorTestBase.kt
```
package com.example.base

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@LooperMode(LooperMode.Mode.INSTRUMENTATION_TEST)
abstract class FirestoreEmulatorTestBase {

  protected lateinit var firestore: FirebaseFirestore
  protected lateinit var auth: FirebaseAuth
  protected lateinit var databaseId: String

  @Before
  open fun setUpFirebase() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val resId =
      context.resources.getIdentifier("firestore_database_id", "string", context.packageName)
    databaseId = if (resId != 0) context.getString(resId) else "demo-database"

    val app =
      if (FirebaseApp.getApps(context).isEmpty()) {
        val newApp =
          FirebaseApp.initializeApp(
            context,
            FirebaseOptions.Builder()
              .setApplicationId("com.game.rift")
              .setProjectId(PROJECT_ID)
              .setApiKey("fake-api-key-for-emulator")
              .build(),
          )
        val newFirestore = FirebaseFirestore.getInstance(newApp, databaseId)
        newFirestore.useEmulator(EMULATOR_HOST, FIRESTORE_PORT)
        newFirestore.firestoreSettings =
          FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
            .build()

        val newAuth = FirebaseAuth.getInstance(newApp)
        newAuth.useEmulator(EMULATOR_HOST, AUTH_PORT)
        newApp
      } else {
        FirebaseApp.getInstance()
      }

    val emulatorAvailable = try {
      java.net.Socket().use { socket ->
        socket.connect(java.net.InetSocketAddress(EMULATOR_HOST, FIRESTORE_PORT), 500)
        true
      }
    } catch (_: Exception) {
      false
    }
    org.junit.Assume.assumeTrue(
      "Firestore emulator is not running on $EMULATOR_HOST:$FIRESTORE_PORT",
      emulatorAvailable,
    )

    firestore = FirebaseFirestore.getInstance(app, databaseId)
    auth = FirebaseAuth.getInstance(app)
  }

  @After
  open fun tearDownFirebase() {
    if (::auth.isInitialized) {
      auth.signOut()
    }
  }

  protected suspend fun signInTestUser(email: String): String =
    withContext(Dispatchers.IO) {
      withTimeout(AUTH_TIMEOUT_MS) {
        val result =
          try {
            auth.signInWithEmailAndPassword(email, DEFAULT_PASSWORD).await()
          } catch (unused: Exception) {
            auth.createUserWithEmailAndPassword(email, DEFAULT_PASSWORD).await()
          }
        checkNotNull(result.user?.uid) { "User auth failed" }
      }
    }

  protected fun Throwable.unwrapFirestoreException(): FirebaseFirestoreException? {
    var current: Throwable? = this
    while (current != null) {
      if (current is FirebaseFirestoreException) return current
      current = current.cause
    }
    return null
  }

  private companion object {
    const val EMULATOR_HOST = "127.0.0.1"
    const val FIRESTORE_PORT = 8085
    const val AUTH_PORT = 9099
    const val PROJECT_ID = "demo-no-project"
    const val DEFAULT_PASSWORD = "password123"
    const val AUTH_TIMEOUT_MS = 5000L
  }
}

```

### FILE: app/src/test/java/com/example/data/RiftRepositoryRuleTest.kt
```
package com.example.data

import com.example.base.FirestoreEmulatorTestBase
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@Config(sdk = [36])
@LooperMode(LooperMode.Mode.INSTRUMENTATION_TEST)
class RiftRepositoryRuleTest : FirestoreEmulatorTestBase() {

  @Test
  fun saveAndObservePilotDossier_authenticatedOwner_succeeds() = runBlocking {
    val uid = signInTestUser(ALICE_EMAIL)
    val repo = RiftRepository(firestore)

    val saveResult =
      withTimeout(DEFAULT_TIMEOUT_MS) {
        repo.savePilotDossier(
          PilotDossier(
            userId = uid,
            callsign = "VIPER_ACE",
            preferredShipId = 2L,
            preferredFoundry = "Independent",
            preferredMode = "FFA",
            pvpKills = 8L,
            pvpDeaths = 2L,
            pvpBountyPeak = 640L,
            allTimeKills = 25L,
            allTimeDeaths = 5L,
            allTimeBountyPeak = 1100L,
            convergencesWon = 2L,
          )
        )
      }
    assertTrue("Expected dossier save to succeed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)

    val emitted =
      withTimeout(FLOW_TIMEOUT_MS) {
        repo.observePilotDossier(uid).first { it != null && it.callsign == "VIPER_ACE" }
      }
    assertNotNull(emitted)
    assertEquals(8L, emitted?.pvpKills)
  }

  @Test
  fun getPilotDossier_crossUserAccess_failsWithPermissionDenied() = runBlocking {
    val aliceUid = signInTestUser(ALICE_EMAIL)
    val aliceRepo = RiftRepository(firestore)
    withTimeout(DEFAULT_TIMEOUT_MS) {
      aliceRepo.savePilotDossier(PilotDossier(userId = aliceUid, callsign = "ALICE_ACE")).getOrThrow()
    }

    signInTestUser(BOB_EMAIL)
    val bobRepo = RiftRepository(firestore)
    val result = withTimeout(DEFAULT_TIMEOUT_MS) { bobRepo.getPilotDossier(aliceUid) }
    assertTrue("Expected cross-user read to fail", result.isFailure)
    val ex = result.exceptionOrNull()?.unwrapFirestoreException()
    assertNotNull("Expected FirebaseFirestoreException", ex)
    assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, ex?.code)
  }

  @Test
  fun saveAndObserveLeaderboard_authenticatedUsers_succeeds() = runBlocking {
    val aliceUid = signInTestUser(ALICE_EMAIL)
    val repo = RiftRepository(firestore)

    val saveResult =
      withTimeout(DEFAULT_TIMEOUT_MS) {
        repo.saveLeaderboardEntry(
          LeaderboardEntry(
            userId = aliceUid,
            callsign = "ALICE_TOP",
            shipId = 4L,
            foundry = "Independent",
            pvpKills = 12L,
            pvpDeaths = 3L,
            pvpBounty = 950L,
            allTimeKills = 40L,
            allTimeDeaths = 8L,
            allTimeBounty = 1800L,
            convergencesWon = 3L,
          )
        )
      }
    assertTrue("Expected leaderboard save to succeed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)

    val entries =
      withTimeout(FLOW_TIMEOUT_MS) {
        repo.observeLeaderboard().first { list -> list.any { it.id == aliceUid } }
      }
    assertTrue(entries.any { it.callsign == "ALICE_TOP" && it.pvpKills == 12L })
  }

  @Test
  fun observeLeaderboard_unauthenticatedUser_failsWithPermissionDenied() = runBlocking {
    auth.signOut()
    val repo = RiftRepository(firestore)

    try {
      withTimeout(FLOW_TIMEOUT_MS) { repo.observeLeaderboard().first() }
      fail("Expected unauthenticated leaderboard query to fail")
    } catch (e: Exception) {
      val firestoreEx = e.unwrapFirestoreException()
      assertNotNull("Expected nested FirebaseFirestoreException, got $e", firestoreEx)
      assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreEx?.code)
    }
  }

  @Test
  fun saveAndObserveLivePilotState_authenticatedOwner_succeeds() = runBlocking {
    val aliceUid = signInTestUser(ALICE_EMAIL)
    val repo = RiftRepository(firestore)

    val saveResult =
      withTimeout(DEFAULT_TIMEOUT_MS) {
        repo.saveLivePilotState(
          LivePilotState(
            userId = aliceUid,
            sectorId = "SECTOR_CONVERGENCE",
            callsign = "ALICE_ACE",
            syndicateTag = "AEX",
            armadaName = "SOLO",
            shipId = 9L,
            freq = 0L,
            x = 2400.0,
            y = 2100.0,
            vx = 180.0,
            vy = -60.0,
            angle = 1.2,
            weaponAngle = 1.2,
            isFiringPrimary = true,
            isAfterburning = false,
            isCloaked = false,
            energy = 2400L,
            maxEnergy = 2400L,
            bounty = 350L,
          )
        )
      }
    assertTrue("Expected live pilot state save to succeed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)

    val pilots =
      withTimeout(FLOW_TIMEOUT_MS) {
        repo.observeSectorPilots("SECTOR_CONVERGENCE").first { list -> list.any { it.id == aliceUid } }
      }
    assertTrue(pilots.any { it.callsign == "ALICE_ACE" && it.shipId == 9L })
  }

  private companion object {
    const val ALICE_EMAIL = "alice_rift@test.com"
    const val BOB_EMAIL = "bob_rift@test.com"
    const val DEFAULT_TIMEOUT_MS = 15000L
    const val FLOW_TIMEOUT_MS = 10000L
  }
}

```

### FILE: build.gradle.kts
```
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}

```

### FILE: docs/RIFT_Visual_And_Shader_Spec.md
```
# RIFT — Visual & Shader Architecture Specification
**Studio:** Threshold Dynamics Studio, LLC  
**Active Build Baseline:** Build #115 (`v1.0.115`)  
**Application ID / Namespace:** `com.game.rift` / `com.example`

---

## 1. Volumetric Spacetime Geometry & True-Centered Rift Cores
1. **Zero Rigid Lines, Spokes, Line-Attached Orbs, or Central Balls on Volumetric Entities:**
   - Playfield Rifts (`PLASMA_RIFT`, `REPULSOR_RIFT`, `GRAVITY_RIFT`, `PHASE_RIFT_A`, `PHASE_RIFT_B`), Unstable Merged Rifts, the `Rift Station` Safe-Zone perimeter, Eclipse Stasis containment domes, Stasis Brig jails, Rift Control zones, and the Outer Storm Border Wall **must never** render:
     - Solid jagged sawtooth perimeter polylines or polygon crag loops (`jaggedFractureRimPath`, `sharedFractureRimPath`).
     - Radial straight or curved spoke lines (including Safe-Zone radial stabilizer beams).
     - Orbs, dots, or circular nodes attached to lines or perimeter rings.
     - Central core balls/spheres (`throatR` solid circles), 6-node emitter circles, or circular meniscus droplet beads.
2. **True-Centered Rift Cores (`(cx, cy)` Lock):**
   - Every Playfield Rift and Unstable Merged Rift anchors its abyssal void throat (`0.0r .. 0.42r`) and volumetric storm-cloud focal center at the Rift's true geometric center `(cx, cy)`.
   - Never apply camera-relative or diagonal parallax offsets that shift the throat off-center inside the Rift.
   - At most, apply a subtle zero-mean organic breathing drift strictly bounded within `<= 0.025f * r`:
     - `dx = sin(t * 1.1f + seed) * 0.025f * r`
     - `dy = cos(t * 0.85f + seed) * 0.025f * r`
3. **2.5D Hard-Surface Entities Preserved:**
   - Crisp 2.5D 5-stop metallic and basalt styling applies strictly to `128x128` starfighter hulls, the `180px` (`5x` ship-scale) `Rift Station` hull structure, hexagonal `Supply Pods`, and `224x224` Space Obstacles (`ORBITAL_STATION`, `ASTEROID_STATION`, `CRYSTAL_ASTEROID`, `FLOATING_DEBRIS`), with zero solid-white ship hit-flashes.
   - All physical collision, swept weapon absorption, tidal crush, and convergence math in `RiftGameEngine.kt` remains untouched.

---

## 2. Volumetric Storm-Cloud Rifts, Fixed 4-Stop Palettes & Fractal Branching Lightning
1. **Volumetric Cloud Anatomy:**
   - Centered `#000000` -> `#02040A` abyssal void throat (`0.0r .. 0.42r`) smoothly feathered into multi-layered semi-translucent billowing storm clouds (`0.30r .. 1.08r`).
   - **API 33+ Hardware Canvas (`VOLUMETRIC_RIFT_AGSL`):** 3 octaves of Quintic-interpolated (`u * u * u * (u * (u * 6.0 - 15.0) + 10.0)`) domain-warped FBM cloud density inrotated 2D Cartesian coordinates, feathered smoothly at both inner and outer radii.
   - **API 24–32 & Offscreen Bitmap Icon Fallback:** Multi-layer feathered `RadialGradient` anisotropic cloud puffs rendered over a feathered `#000000` -> `#02040A` abyssal throat using pre-allocated `Paint`, `Path`, `Matrix`, and `RadialGradient` instances (zero per-frame heap allocations; all shared objects declared above `init {}` in `RiftSpriteBaker.kt` for `<clinit>` safety).
2. **Strict Fixed Color Palettes (Time-Shifting Strictly Within Range):**
   - `PLASMA_RIFT`: Deep Crimson `#991B1B` -> Hot Scarlet `#EF4444` -> Electric Magenta `#EC4899` -> Rose-White core `#FFE4E6`.
   - `REPULSOR_RIFT`: Pure Ice/Sky Blue ONLY — Deep Cobalt `#0369A1` -> Electric Sky `#0EA5E9` -> Ice Blue `#7DD3FC` -> White-Blue core `#F0F9FF` across sprite baker, arena world aura/particles, Star Forge, Codex, and radar blips (strictly zero `#00F5D4` mint/teal/green stops so `REPULSOR_RIFT` never looks like `PHASE_RIFT`).
   - `GRAVITY_RIFT`: Deep Indigo `#3730A3` -> Royal Violet `#7C3AED` -> Luminous Purple `#A855F7` -> Lavender-White core `#F3E8FF`.
   - `PHASE_RIFT_A` / `PHASE_RIFT_B`: Deep Teal `#0F766E` -> Turquoise `#06B6D4` -> Electric Mint-Cyan `#00F5D4` -> Pale Cyan-White core `#CCFBF1`.
   - `Unstable Merged Rift`: Swirling multi-color volumetric storm clouds (`#00F5D4`, `#38BDF8`, `#A855F7`, `#EC4899`) centered at `(cx, cy)` over an abyssal throat with multi-hue perimeter branching lightning.
3. **Fractal Branching Perimeter Lightning (`0.68r .. 1.06r`):**
   - `5..8` organic midpoint-displaced fractal electric lightning arcs curving tangentially and diagonally across the `0.68r .. 1.06r` storm tear boundary, each spawning `2..3` thinner forked sub-branches.
   - Drawn with `Paint.Cap.ROUND` and `Paint.Join.ROUND` in two passes:
     1. Wide soft-alpha colored plasma glow (`~0.055r` primary trunk / `~0.034r` fork).
     2. Crisp bright inner filament (`~0.014r` primary trunk / `~0.009r` fork).
   - `riftAnomalyIconBitmaps` bakes directly from the unified volumetric + fractal lightning renderer for 1:1 parity across Tactical Codex, Overwatch, and Star Forge.

---

## 3. Smooth, Box-Free, Non-Snapping Volumetric Outer Storm Wall
1. **Continuous World-Space Coordinates & Quintic FBM (`STORM_BOUNDARY_AGSL`):**
   - Samples continuous 2D Cartesian world-space coordinates `(worldX * scale, worldY * scale)` relative to `uCenter` rather than polar angle projections or un-smoothed integer grid cells.
   - Uses 3 octaves of Quintic-interpolated (`u * u * u * (u * (u * 6.0 - 15.0) + 10.0)`) rotated domain-warped FBM clouds with smooth radial `smoothstep` feathering across the `280px` perimeter band.
2. **Monotonic Elapsed Time:**
   - Driven exclusively by monotonic elapsed seconds (`(SystemClock.elapsedRealtimeNanos() - startElapsedNanos) * 1e-9f`) with zero `time % period` wraps or match-timer resets, preventing any animation snap when flying near the wall.
3. **Proximity & Sheet Lightning:**
   - Renders organic midpoint-displaced sheet lightning inside the storm cloud band plus live `220px` proximity branching lightning arcs toward nearby living ships.

---

## 4. True Deep-Space Playfield Background & Release SHA-1 Telemetry
1. **Zero Background Lines or Grid Artifacts:**
   - Zero sector grid crosshairs, coordinate rings, radar guide lines, linear parallax velocity streaks, megastructure wireframe arcs/ribs, polygonal micro-rock wireframe rims, or rectangular bitmap wrap seams.
2. **Atmospheric Multi-Plane Deep Space:**
   - Deep `#010308` -> `#040917` abyssal space gradient backdrop.
   - Soft feathered multi-plane volumetric nebula and spiral galaxy clouds (`#1E1B4B` indigo, `#3B0764` cosmic violet, `#083344` deep cyan, and stardust wisps) wrapped with full radius padding so clouds never pop at viewport edges.
   - Crisp 3-plane parallax pinpoint stars (`0.04x`, `0.09x`, `0.16x`) with natural stellar hues (blue-white `#DBEAFE`, pure white `#F8FAFC`, warm-gold `#FEF08A`).
   - Distant softly-lit celestial bodies (crescent moon and spiral galaxy) in ultra-deep parallax (`0.032x`–`0.048x`).
3. **GitHub Release Keystore SHA-1 Readout (`.github/workflows/build-apk.yml`):**
   - Extracts `RIFT_APK_SHA1` from `debug.keystore` via `keytool -list -v`, exports it to `$GITHUB_ENV`, and prints it directly in the GitHub Release notes for one-step Firebase Console registration.

```

### FILE: gradle.properties
```
# Project-wide Gradle settings.
# IDE (e.g. Android Studio) users:
# Gradle settings configured through the IDE *will override*
# any settings specified in this file.
# For more details on how to configure your build environment visit
# http://www.gradle.org/docs/current/userguide/build_environment.html
# Specifies the JVM arguments used for the daemon process.
# The setting is particularly useful for tweaking memory settings.
org.gradle.jvmargs=-Xmx4g -XX:+UseParallelGC -Dfile.encoding=UTF-8
# When configured, Gradle will run in incubating parallel mode.
# This option should only be used with decoupled projects. For more details, visit
# https://developer.android.com/r/tools/gradle-multi-project-decoupled-projects
org.gradle.parallel=true
# Kotlin code style for this project: "official" or "obsolete":
kotlin.code.style=official
# Enables namespacing of each library's R class so that its R class includes only the
# resources declared in the library itself and none from the library's dependencies,
# thereby reducing the size of the R class for that library
android.nonTransitiveRClass=true
org.gradle.caching=true
org.gradle.configuration-cache=true
# Set the maximum number of workers to 4 to avoid overloading the machine.
org.gradle.workers.max=4
# Set the Kotlin compiler execution strategy to in-process to avoid "Could not
# connect to Kotlin compile daemon" error.
kotlin.compiler.execution.strategy=in-process
# Allow the google-services plugin to work even if the google-services.json is not present.
googleServices.missing.passthrough=true

```

### FILE: gradle/libs.versions.toml
```
[versions]
agp = "9.1.1"
coreKtx = "1.18.0"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
lifecycleRuntimeKtx = "2.8.7"
lifecycleViewmodelCompose = "2.8.7"
lifecycleRuntimeCompose = "2.8.7"
activityCompose = "1.10.1"
kotlin = "2.2.10"
composeBom = "2024.09.00"
googleDevtoolsKsp = "2.3.5"
navigationCompose = "2.8.9"
roomRuntime = "2.7.0"
roomKtx = "2.7.0"
roomCompiler = "2.7.0"
kotlinxCoroutinesTest = "1.10.2"
core = "1.6.1"
runner = "1.6.2"
coilCompose = "2.7.0"
retrofit = "2.12.0"
converterMoshi = "2.12.0"
kotlinxCoroutinesAndroid = "1.10.2"
kotlinxCoroutinesCore = "1.10.2"
accompanistPermissions = "0.37.3"
playServicesLocation = "21.3.0"
cameraCamera2 = "1.5.0"
cameraLifecycle = "1.5.0"
cameraView = "1.5.0"
cameraCore = "1.5.0"
loggingInterceptor = "4.10.0"
okhttp = "4.10.0"
moshiKotlin = "1.15.2"
moshiKotlinCodegen = "1.15.2"
datastorePreferences = "1.1.7"
robolectric = "4.16.1"
firebaseBom = "34.17.0"
secretsGradlePlugin = "2.0.1"
googleServices = "4.5.0"
credentials = "1.5.0"
googleid = "1.1.1"
playAppUpdate = "2.1.0"


[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleViewmodelCompose" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeCompose" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "roomRuntime" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "roomKtx" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "roomCompiler" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutinesTest" }
androidx-core = { group = "androidx.test", name = "core", version.ref = "core" }
androidx-runner = { group = "androidx.test", name = "runner", version.ref = "runner" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-core = { group = "androidx.compose.material", name = "material-icons-core" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coilCompose" }
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
converter-moshi = { group = "com.squareup.retrofit2", name = "converter-moshi", version.ref = "converterMoshi" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "kotlinxCoroutinesAndroid" }
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "kotlinxCoroutinesCore" }
accompanist-permissions = { group = "com.google.accompanist", name = "accompanist-permissions", version.ref = "accompanistPermissions" }
play-services-location = { group = "com.google.android.gms", name = "play-services-location", version.ref = "playServicesLocation" }
androidx-camera-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "cameraCamera2" }
androidx-camera-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "cameraLifecycle" }
androidx-camera-view = { group = "androidx.camera", name = "camera-view", version.ref = "cameraView" }
androidx-camera-core = { group = "androidx.camera", name = "camera-core", version.ref = "cameraCore" }
logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "loggingInterceptor" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
moshi-kotlin = { group = "com.squareup.moshi", name = "moshi-kotlin", version.ref = "moshiKotlin" }
moshi-kotlin-codegen = { group = "com.squareup.moshi", name = "moshi-kotlin-codegen", version.ref = "moshiKotlinCodegen" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastorePreferences" }
robolectric = { group = "org.robolectric", name = "robolectric", version.ref = "robolectric" }
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-ai = { group = "com.google.firebase", name = "firebase-ai" }
firebase-appcheck-recaptcha = { group = "com.google.firebase", name = "firebase-appcheck-recaptcha" }
firebase-appcheck-debug = { group = "com.google.firebase", name = "firebase-appcheck-debug" }
firebase-firestore = { group = "com.google.firebase", name = "firebase-firestore" }
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }
androidx-credentials = { group = "androidx.credentials", name = "credentials", version.ref = "credentials" }
androidx-credentials-play-services = { group = "androidx.credentials", name = "credentials-play-services-auth", version.ref = "credentials" }
googleid = { group = "com.google.android.libraries.identity.googleid", name = "googleid", version.ref = "googleid" }
play-app-update = { group = "com.google.android.play", name = "app-update", version.ref = "playAppUpdate" }
play-app-update-ktx = { group = "com.google.android.play", name = "app-update-ktx", version.ref = "playAppUpdate" }


[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
google-devtools-ksp = { id = "com.google.devtools.ksp", version.ref = "googleDevtoolsKsp" }
secrets = { id = "com.google.android.libraries.mapsplatform.secrets-gradle-plugin", version.ref = "secretsGradlePlugin" }
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }

```

### FILE: settings.gradle.kts
```
pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "RIFT"

include(":app")

```
