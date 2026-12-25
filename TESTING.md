# Testing

Brick Furnace has two automated test levels. Both run in CI for every loader (Fabric, Forge, NeoForge) on every pull
request and on pushes to version branches and release tags, and turn the build red on failure. Pushes to branches
with a `/` in their name (e.g. `feature/...`) do not start the CI themselves (the branch filter `*` does not match
`/`), only their pull request does. Pushes and pull requests that only change Markdown files (`**/*.md`) do not start
the CI.

| Level | What it checks | Where it runs |
|---|---|---|
| **GameTests** | Every feature of the mod (see table below) in a real game test server | Gradle (`runGameTestServer`), development environment |
| **Server start test** | The built release jar starts cleanly on a real dedicated server, with and without the optional integrations, with the build and the minimum versions of loader and dependencies (and weekly with the newest versions) | Docker image [itzg/minecraft-server](https://github.com/itzg/docker-minecraft-server) |

In CI (`.github/workflows/cicd-workflow.yml`) the game tests run in the build job right after `./gradlew build`, so
they reuse the Minecraft setup and the compiled classes of the build. The server start test runs after the build (it
needs the release jars), and publishing on a tag only starts when build, game tests and server start test succeeded.
Once a week (`.github/workflows/server-starttest-newest.yml`, also startable manually) the server start test runs with
the newest loader and dependency versions. It does not block releases, but shows when a new loader or dependency
release breaks the mod. GitHub runs scheduled workflows only on the default branch (`26.x`), so the older version
branches (`26.1`, `1.21`, `1.20`, ...) never get the weekly run; start it manually (`workflow_dispatch`) on such a
branch if needed. GitHub deactivates scheduled workflows of public repositories after 60 days without activity in the
repository, and mails about failed scheduled runs only go to the user who last changed the cron line. If the weekly
run is deactivated, enable it again in the Actions tab of the repository.

The CI depends on external services: the shared workflows and the server start script are used from `@main` of
[cech12/MinecraftModActions](https://github.com/cech12/MinecraftModActions), the server start test needs Docker Hub
(image `itzg/minecraft-server`) and the Modrinth API (to resolve the dependency versions). If one of them is not
available, the server start test fails and a release on a tag is not published until the run is repeated.

## Running the tests locally

GameTests (Java 25 toolchain is provisioned by Gradle):

```bash
./gradlew runGameTestServer              # all loaders
./gradlew :fabric:runGameTestServer      # one loader
./gradlew :forge:runGameTestServer
./gradlew :neoforge:runGameTestServer
```

The task fails if a test fails or if no test was found. A JUnit report is written to
`<loader>/build/gametest-report.xml`, logs are in `<loader>/runs/gametest/logs/`.

Server start test (needs bash, Docker, curl and Python 3.11+; on Windows use WSL or Git Bash with Docker Desktop). The script is
shared by all mods and lives in [cech12/MinecraftModActions](https://github.com/cech12/MinecraftModActions)
(`scripts/server-starttest.sh`):

```bash
./gradlew build
S=https://raw.githubusercontent.com/cech12/MinecraftModActions/main/scripts/server-starttest.sh
curl -fsSL $S | bash -s -- fabric                        # mod + required mods, build versions
curl -fsSL $S | bash -s -- fabric --with-integrations    # + optional integrations
curl -fsSL $S | bash -s -- fabric --versions minimum     # oldest allowed versions (also: newest)
curl -fsSL $S | bash -s -- forge
curl -fsSL $S | bash -s -- neoforge
```

The server runs with the Minecraft version of `gradle.properties`. `--versions` chooses the loader and dependency
versions, always within the version ranges of the mod metadata (lower and upper bounds): `build` (default) uses the
versions of `gradle.properties`, `minimum` the oldest versions the mod allows (skipped if they equal the build
versions), `newest` the newest versions. The dependencies are read from the metadata of the jar (`fabric.mod.json`,
`mods.toml`, `neoforge.mods.toml`): required dependencies are always installed, optional ones (on Fabric
`recommends`/`suggests`, e.g. ModMenu) only with `--with-integrations`. Mod ids with another name on Modrinth are mapped
centrally in `scripts/server-starttest-mods.txt` of MinecraftModActions. The test fails if the server does not log
"Done" within 10 minutes, stops again right after the start, writes a crash report, logs exceptions, mixin errors or
errors mentioning the mod id, or if the mod or one of its dependencies is not in the mod list of the loader. Known
harmless log lines can be excluded in `scripts/server-starttest.allowlist` (one regex per line, in addition to the
built-in ones of the script). Logs and a summary are written to `.server-starttest/<loader>-<versions>-<mode>/`.
`--with-integrations` is skipped (exit 0) for loaders without optional dependencies (currently Forge).
To reproduce a failure with another loader version, set `STARTTEST_LOADER_VERSION`.

## How the GameTests are organized

```
common/src/gametest/java/.../gametest/          test logic, only vanilla API (shared by all loaders)
  BrickFurnaceGameTests                         central list of all test classes
  tests/*Tests                                  the tests, grouped by feature
  Furnaces                                      the three furnaces with their vanilla equivalents, runs them tick by tick
  ItemTransfer                                  moves items like pipes of other mods (item API of the loader)
  TestUtils, Resources                          helpers (players, creative tabs, tags; reading of client resources)
  Config, ConfigEnvironment                     change the config for a part of a test or for a whole batch
  KnownIssues                                   marks tests that are known to fail on some loaders ("deactivated")
common/src/gametest/resources/data/brickfurnace/
  test_instance/**.json                         one json per test (structure, environment, max ticks)
  test_environment/*.json                       config values used by the tests
  structure/platform.nbt                        5x4x5 test area with a stone floor
<loader>/src/gametest/                          thin adapter: registers the test functions, changes the config
```

Since Minecraft 1.21.5 test functions are a registry and test instances are data pack entries. The adapters only
register the functions; everything else is plain data. On Fabric and Forge the gametest source set is a separate test
mod (`brickfurnace_gametest`), on NeoForge it is part of the main mod. It is never part of the release jars.

Every test runs with the default config (environment `default`), independently of a local config file. Tests that only
need other values within one tick use `Config.with("OPTION", value, () -> ...)`, tests that wait for later ticks need
their own environment.

`Furnaces.tick` runs a furnace immediately without waiting for the server. So most tests need only one server tick and can
use `Config.with` for the whole cooking process. The tests `cooking/*_cooks_in_the_world` make sure that the placed blocks
are really ticked by the game.

### Writing a new test

1. Add a method `public static void myTest(GameTestHelper helper)` to the matching class in `tests/` and register it
   in its `register` method: `tests.add("group/my_test", Class::myTest);`. Call `helper.succeed()` (or use
   `helper.succeedWhen(...)` for tests that need ticks).
2. Add `common/src/gametest/resources/data/brickfurnace/test_instance/group/my_test.json` (copy an existing one).
   The meta test `meta/every_test_function_has_an_instance` fails if you forget it or if its `function` names another test.
3. Tests that need other config values use `Config.with` or, if they wait for later ticks, another `environment`
   (`test_environment/*.json`). Tests of one environment run together, different environments never run at the same time.
4. Run `./gradlew runGameTestServer` and make sure the test fails if the feature is broken.
5. Add the test to the feature table below.

Pitfalls: the test area is only 4 blocks high and closed by a barrier ceiling, `GameTestHelper#relativePos` returns
wrong positions for tests without rotation (vanilla bug), and `placeAt` uses the item in the hand of the player.

If a test reveals a bug that cannot be fixed in the same change, wrap the assertion in
`KnownIssues.run(helper, "KI-<n>: <description>", Set.of(Platforms.FORGE), () -> ...)`, add it to "Known issues" and
open an issue. On the listed loaders the test passes (with a warning in the log) while the bug exists and fails as soon
as it is fixed, so the marker is not forgotten. Every failed assertion inside the lambda counts as "the bug is still
there", so only put the assertion of the bug itself into the lambda. Setup and plausibility checks belong before it.

## Features and tests

All test names are relative to `brickfurnace:`. Every test runs on Fabric, Forge and NeoForge. Tests marked with KI-n
are affected by a known issue (see below).

### Cooking

| Feature | Test(s) |
|---|---|
| The placed furnaces cook with the vanilla cooking time | `cooking/furnace_cooks_in_the_world`, `cooking/blast_furnace_cooks_in_the_world`, `cooking/smoker_cooks_in_the_world` |
| Same behavior as vanilla in every tick: fuel, fuel runs out, buckets, full or blocked result slot | `cooking/furnace_equals_vanilla`, `cooking/blast_furnace_equals_vanilla`, `cooking/smoker_equals_vanilla` |
| Same behavior when the items are changed while cooking, incl. the wet sponge | `cooking/changed_input_equals_vanilla` |
| Each furnace only uses the recipes of its kind | `cooking/only_uses_recipes_of_its_kind` |
| The progress is saved and available for The One Probe | `cooking/progress_is_saved`, `cooking/progress_for_other_mods` |
| Cook time factor | `cooking/cook_time_factor`, `cooking/cook_time_factor_zero` (KI-1), `cooking/cook_time_factor_reduced_while_cooking` (KI-2) |
| Burn time factor | `cooking/burn_time_factor`, `cooking/burn_time_factor_zero` |
| Vanilla recipes can be disabled completely or one by one | `cooking/vanilla_recipes_can_be_disabled`, `cooking/recipes_can_be_blocked`, `cooking/invalid_blocked_recipe` (KI-3) |

### Recipe types for data packs

| Feature | Test(s) |
|---|---|
| `brickfurnace:smelting` and `brickfurnace:smoking` | `recipe_type/smelting`, `recipe_type/smoking`, `recipe_type/serializers` |
| `brickfurnace:blasting` | `recipe_type/blasting` (KI-4), `recipe_type/blasting_serializer` (KI-4) |
| They have priority over vanilla recipes and work without them | `recipe_type/data_pack_recipes_replace_vanilla_recipes`, `recipe_type/works_without_vanilla_recipes` |
| The cook time factor only applies to vanilla recipes | `recipe_type/cook_time_factor_is_not_applied` |
| Vanilla recipes are converted for JEI and REI | `recipe_type/vanilla_recipes_are_converted` |

### Blocks

| Feature | Test(s) |
|---|---|
| Registration, hardness, color, light, tool | `block/is_registered`, `block/properties` |
| The front faces the player | `block/faces_the_player` |
| Right click opens the vanilla menu and counts the statistic | `block/opens_the_menu` |
| Experience and unlocked recipes when taking the result | `block/result_gives_experience_and_unlocks_the_recipe` |
| Drops: the block only with a pickaxe, content and experience always | `block/drops_itself_with_a_pickaxe`, `block/drops_content_and_experience`, `block/drop_can_be_destroyed_by_explosions` (KI-6) |
| Renamed furnaces | `block/named_furnace`, `block/named_furnace_drops_with_name` (KI-5) |
| Comparator signal | `block/comparator_signal` |
| Hoppers: input from above, fuel from the sides, result and empty buckets out of the bottom | `automation/hoppers_run_the_furnace`, `automation/hoppers_run_the_blast_furnace`, `automation/hoppers_run_the_smoker`, `automation/hopper_only_extracts_result_and_bucket` |
| Pipes of other mods | `automation/pipes_can_run_the_furnace`, `automation/pipes_insert_like_vanilla` (KI-7), `automation/pipes_extract_like_vanilla` (KI-7) |
| Brick blast furnace and brick smoker are workplaces of villagers | `villager/blast_furnace_is_an_armorer_workplace`, `villager/smoker_is_a_butcher_workplace`, `villager/furnace_is_no_workplace`, `villager/becomes_armorer`, `villager/becomes_butcher` |

### Items, config and resources

| Feature | Test(s) |
|---|---|
| Crafting recipes | `item/brick_furnace_is_crafted_from_bricks`, `item/brick_blast_furnace_is_crafted`, `item/brick_smoker_is_crafted_from_logs`, `item/recipes_are_unlocked` |
| Creative tab | `item/creative_tab` |
| Names in every shipped language, models and textures of every block state | `item/names_are_translated`, `item/models_and_textures_exist` |
| Crafting remainder of the platform service | `item/crafting_remainder_of_the_platform` |
| Config defaults, also while the config is not loaded (Forge, NeoForge), and ranges | `config/default_values`, `config/default_values_while_not_loaded`, `config/values_are_limited` |
| The config screen tooltips (Fabric) show the real defaults and ranges | `config/tooltips_show_defaults_and_ranges` |

On Forge and NeoForge the config system corrects values outside the range when it loads the file. The adapters apply the
same correction, so there the tests check the range of the config definition, not the loading of a file.

### Test setup

| Feature | Test(s) |
|---|---|
| Every test function has a test instance that runs exactly this function | `meta/every_test_function_has_an_instance` |
| Platform name, loaded mods, environment, missing services | `meta/platform_name_matches_the_loader`, `meta/platform_helper`, `meta/missing_service_fails` |
| The release jar starts on a dedicated server, with and without optional integrations | server start test |

## Known issues

These bugs were found by the tests and are not fixed yet. Their tests are marked with `KnownIssues`.

| Id | Loader | Bug | Cause |
|---|---|---|---|
| KI-1 | all | With cook time factor 0 (the documented minimum) nothing is ever cooked, but fuel is burned | `tick` compares `cookingTimer == cookingTotalTime` after increasing the timer, vanilla uses `>=` |
| KI-2 | all | If the cook time is reduced while an item is cooking, the item may never be finished and the furnace burns all fuel | Same cause as KI-1 |
| KI-3 | all | An invalid id in the recipe blocked list (e.g. with a space or an upper case letter) crashes the game as soon as a furnace looks for a recipe | `IConfigHelper#isRecipeAllowed` uses `Identifier.parse`, which throws an exception |
| KI-4 | all | Data pack recipes of the type `brickfurnace:blasting` work in the brick furnace instead of the brick blast furnace | `BrickBlastingRecipe.SERIALIZER` uses the codecs of `BrickSmeltingRecipe` |
| KI-5 | all | Renamed furnaces lose their name when they are broken | The loot tables use the old keys `functions`/`function`, which Minecraft 26.3 ignores (vanilla: `modifier`/`type`, `copy_components`) |
| KI-6 | all | The items always survive explosions | Same files: old key `conditions` (vanilla: `condition`/`type`) |
| KI-7 | NeoForge | Pipes of other mods can extract the input and the fuel, and insert from every side into every slot | `BrickFurnaceMod#registerCapabilities` uses `VanillaContainerWrapper`, NeoForge uses `WorldlyContainerWrapper` for the vanilla furnaces |

## Code coverage

Every `runGameTestServer` run measures the coverage of the mod classes with JaCoCo and prints it. The html report is in
`<loader>/build/reports/jacoco/gametest/html/index.html`. State of 26.2-5.2.1.0:

| Loader | Lines | Instructions | Branches |
|---|---|---|---|
| Fabric | 97.5% | 98.2% | 84.8% |
| Forge | 94.2% | 94.7% | 84.8% |
| NeoForge | 93.9% | 94.5% | 83.2% |

Not measured: the client and integration classes (`client`, `compat`, `jei`, `rei`) and mixins. On Forge and NeoForge
`CommonLoader.initPoiStates` is never called (only Fabric needs it). The rest are mainly implicit constructors, the
production environment and branches that only exist on the client.

## Not tested automatically

| Feature | Why | Manual check |
|---|---|---|
| Block rendering, flames, smoke and sounds | Client rendering | Start `runClient`, place all three furnaces, use them |
| Recipe book in the furnace menus | Client GUI | Open the recipe book, click on a recipe |
| Shown recipes in JEI and REI (Fabric, NeoForge) | Client GUI of another mod (the conversion of the recipes is tested) | Look up the uses of raw iron, click on the progress arrow |
| The One Probe (NeoForge) | Needs the other mod | Look at a burning furnace |
| Config screen via ModMenu (Fabric) | Client GUI | Mods > Brick Furnace > config, change values, reopen |
| Creating and loading the config file | The tests change the config at runtime | Start a server, change the cook time factor in the file, restart, check it |
