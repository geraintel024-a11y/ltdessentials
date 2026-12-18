# LT Essentials (`ltdessentials`)

Server-side Fabric utility mod. Players do not need to install this mod on their clients.

## Target platform
- Minecraft **26.4** (exact target; not 26.4.1)
- Fabric Loader 0.20.1+
- Fabric API 0.169.4+26.4
- Java 25
- Fabric Loom 1.19-SNAPSHOT
- Gradle 9.8.0

These toolchain versions follow Fabric's Minecraft 26.4 guidance and the published 26.4 Fabric API release.

## Build locally
Install JDK 25 and Gradle 9.8.0, then run from this directory:

```sh
gradle --no-daemon clean build
```

The remapped mod JAR is produced in `build/libs/`. This source archive has **not** yet been compiled or runtime-tested, so do not install it on a production server before a successful build and test.

## Build with GitHub Actions (easiest)
1. Create a new empty repository on GitHub.
2. Extract this ZIP and upload the contents of the `ltdessentials` folder to the repository root (so `.github`, `build.gradle`, `gradle.properties`, and `src` are at the root).
3. Commit the files to the `main` branch.
4. Open the repository's **Actions** tab and select the **Build mod** workflow.
5. When the run succeeds, open it and download the `ltdessentials-...` artifact. The JAR is inside that downloaded artifact.

The workflow builds with Java 25 and Gradle 9.8.0. If it fails, download or copy the build log and send it here; I can fix the reported source/build errors.

## Data files
- `config/ltdessentials.json` — mod configuration
- `config/ltdessentials-players.json` — player groups, homes and player state
- `config/ltdessentials-spawn.json` — server spawn

This is an early development build. Some commands and features still need implementation and testing. Back up the server before testing.
