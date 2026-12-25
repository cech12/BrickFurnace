# AGENTS.md

Instructions for AI coding agents working on this repository.

## About the mod

Brick Furnace adds a brick furnace, a brick blast furnace and a brick smoker. They work like the vanilla blocks and use
the vanilla recipes, plus own recipe types for data packs (`brickfurnace:smelting`, `brickfurnace:blasting`,
`brickfurnace:smoking`). The blast furnace and the smoker are workplaces of villagers. Config options: use vanilla
recipes (default true), cook time factor and burn time factor (default 1, range 0 - 100, Fabric: percent) and a list of
blocked vanilla recipes.
The complete feature catalog, the matching tests and the known issues are in [TESTING.md](TESTING.md).

## Project structure

- `common/` - all game logic, resources and data (recipes, tags, lang, textures).
  `common/src/gametest/` contains all game tests (vanilla API only).
- `fabric/`, `forge/`, `neoforge/` - loader specific code only: registration, config implementation, loader mixins.
  `<loader>/src/gametest/` is a thin adapter that registers the common tests. Never put test logic there.
- `buildSrc/` - shared Gradle logic (`multiloader-common.gradle`, `multiloader-loader.gradle`, incl. the gametest
  source set wiring).
- `scripts/` - harmless log lines of the server start test (`server-starttest.allowlist`). The script is shared and
  lives in cech12/MinecraftModActions; it reads the dependencies from the mod metadata and tests with the build and
  the minimum versions (weekly also with the newest versions, `server-starttest-newest.yml`; scheduled runs only
  happen on the default branch `26.x`, on older version branches start it manually).
- Integrations: Cloth Config (required) and ModMenu (optional) on Fabric only, JEI and REI on Fabric and NeoForge, The One Probe on NeoForge.

## Build and test

```bash
./gradlew build                              # all loaders, release jars in <loader>/build/libs
./gradlew runGameTestServer                  # game tests of all loaders
./gradlew :fabric:runGameTestServer          # game tests of one loader (also :forge:, :neoforge:)
curl -fsSL https://raw.githubusercontent.com/cech12/MinecraftModActions/main/scripts/server-starttest.sh \
    | bash -s -- <fabric|forge|neoforge> [--versions <build|minimum|newest>] [--with-integrations]   # needs Docker, curl, Python 3.11+
```

The game test task fails if a test fails or no test was found. CI (`.github/workflows/cicd-workflow.yml`) runs build
and game tests in one job, then the server start test, for every loader on every pull request.

## Conventions

- All versions live in `gradle.properties`. Every new field must also be added to the `expandProps` map in
  `buildSrc/src/main/groovy/multiloader-common.gradle`.
- One branch per Minecraft version, the default branch is `26.x`.
- `CHANGELOG.md` follows Keep a Changelog, version scheme `<MC version>-<mod version>` (e.g. `26.2-5.2.1.0`).
  Bugfix entries look like "... (thanks to X for the report) #N".
- Every new feature or bugfix gets a game test (bugfixes as regression test that names the issue), and the feature
  table in `TESTING.md` is updated. Check that the new test fails when the feature is broken.
- Each test needs a test instance json in `common/src/gametest/resources/data/brickfurnace/test_instance/`.

## Do not

- Push directly to version branches (`26.x`, `1.21.1`, ...) or `main`. Use a feature branch and a pull request.
- Create tags or releases, touch the publish jobs of the CI or any secrets. Change `mod_version` only in a bugfix pull
  request, together with its CHANGELOG entry (4th digit for bugfixes); the maintainer tags and releases.
- Change mod behavior in a test-only PR. If a test reveals a bug that is not fixed in the same pull request, mark it
  with `KnownIssues` and open an issue.

## Mod specific notes

- `AbstractBrickFurnaceBlockEntity#tick` is an adapted copy of the vanilla `AbstractFurnaceBlockEntity#serverTick`. After
  a Minecraft update compare both. The tests `cooking/*_equals_vanilla` run a brick and a vanilla furnace side by side and
  compare the complete saved data after every tick, so they fail if vanilla changes its behavior.
- The workplaces of the villagers are registered differently on every loader: `CommonLoader.initPoiStates` with mixin
  accessors (Fabric), a replaced registry entry (Forge), `ExtendPoiTypesEvent` (NeoForge).
- Fabric stores the factors as percent (100), Forge and NeoForge as factor (1.0). `Config` of the tests always uses factors.
- `data/minecraft/predicate/block/fast_cooking.json` replaces the vanilla file (fuel burns half as long in fast
  furnaces). It must contain the vanilla blocks, too.
