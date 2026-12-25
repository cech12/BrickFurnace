package de.cech12.brickfurnace.gametest.tests;

import de.cech12.brickfurnace.gametest.BrickFurnaceGameTests;
import de.cech12.brickfurnace.gametest.Config;
import de.cech12.brickfurnace.gametest.GameTestPlatform;
import de.cech12.brickfurnace.gametest.Resources;
import de.cech12.brickfurnace.gametest.TestUtils;
import de.cech12.brickfurnace.platform.Services;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.DoubleSupplier;

/**
 * Config definition and config service. What the options do is tested in the test class of the feature.
 */
public final class ConfigTests {

    /** Documented defaults (wiki, config descriptions). */
    private static final Map<String, Object> DEFAULTS = Map.of(
            "BURN_TIME_FACTOR", 1.0, "COOK_TIME_FACTOR", 1.0, "RECIPE_BLOCKED_LIST", "", "VANILLA_RECIPES_ENABLED", true);

    /** Documented ranges of the number options with the method of the config service that reads them. */
    private record Range(double min, double max, DoubleSupplier getter) {}

    private static final Map<String, Range> RANGES = Map.of(
            "BURN_TIME_FACTOR", new Range(0, 100, Services.CONFIG::getBurnTimeFactor),
            "COOK_TIME_FACTOR", new Range(0, 100, Services.CONFIG::getCookTimeFactor));

    private ConfigTests() {}

    public static void register(BrickFurnaceGameTests.TestCollector tests) {
        tests.add("config/default_values", ConfigTests::defaultValues);
        tests.add("config/default_values_while_not_loaded", ConfigTests::defaultValuesWhileNotLoaded);
        tests.add("config/values_are_limited", ConfigTests::valuesAreLimited);
        tests.add("config/tooltips_show_defaults_and_ranges", ConfigTests::tooltipsShowDefaultsAndRanges);
    }

    /** Values that the config service of the mod returns right now, keyed like the config options. */
    private static Map<String, Object> serviceValues() {
        Map<String, Object> values = new LinkedHashMap<>();
        RANGES.forEach((option, range) -> values.put(option, range.getter().getAsDouble()));
        values.put("RECIPE_BLOCKED_LIST", Services.CONFIG.getRecipeBlockedList());
        values.put("VANILLA_RECIPES_ENABLED", Services.CONFIG.areVanillaRecipesEnabled());
        return values;
    }

    /** The defaults of the config definition are the documented ones and are used by the test environment "default". */
    public static void defaultValues(GameTestHelper helper) {
        TestUtils.assertEquals(helper, GameTestPlatform.INSTANCE.defaultConfig(), DEFAULTS, "defaults of the config definition");
        TestUtils.assertEquals(helper, serviceValues(), DEFAULTS, "values of the config service");
        helper.succeed();
    }

    /** While no config is loaded (main menu, startup), the defaults are used instead of crashing (Forge, NeoForge). */
    public static void defaultValuesWhileNotLoaded(GameTestHelper helper) {
        Map<String, Object> changed = Map.of("COOK_TIME_FACTOR", 0.5, "BURN_TIME_FACTOR", 2, "RECIPE_BLOCKED_LIST", "stone", "VANILLA_RECIPES_ENABLED", false);
        Config.with(changed, () -> {
            GameTestPlatform.INSTANCE.whileConfigIsNotLoaded(() -> TestUtils.assertEquals(helper, serviceValues(), DEFAULTS, "values without loaded config"));
            TestUtils.assertEquals(helper, Services.CONFIG.getCookTimeFactor(), 0.5, "cook time factor after loading the config again");
        });
        helper.succeed();
    }

    private static double valueOf(String option, Object value) {
        double[] result = new double[1];
        Config.with(option, value, () -> result[0] = RANGES.get(option).getter().getAsDouble());
        return result[0];
    }

    /** Values outside the documented ranges are never used. The nearest limit is used instead. */
    public static void valuesAreLimited(GameTestHelper helper) {
        RANGES.forEach((option, range) -> {
            TestUtils.assertEquals(helper, valueOf(option, range.min()), range.min(), option + " with its minimum");
            TestUtils.assertEquals(helper, valueOf(option, range.max()), range.max(), option + " with its maximum");
            TestUtils.assertEquals(helper, valueOf(option, 0.25), 0.25, option + " with 0.25");
            TestUtils.assertEquals(helper, valueOf(option, range.min() - 0.5), range.min(), option + " below its minimum");
            TestUtils.assertEquals(helper, valueOf(option, range.max() + 0.5), range.max(), option + " above its maximum");
        });
        helper.succeed();
    }

    /** The tooltips in the config screen (Cloth Config, Fabric) show the real defaults and ranges (as percent) in every language. */
    public static void tooltipsShowDefaultsAndRanges(GameTestHelper helper) {
        RANGES.forEach((option, range) ->
                Resources.assertConfigTooltip(helper, option, (int) (range.min() * 100), (int) (range.max() * 100), (int) ((Double) DEFAULTS.get(option) * 100)));
        Resources.assertConfigTooltip(helper, "VANILLA_RECIPES_ENABLED", "true");
        Resources.assertConfigTooltip(helper, "RECIPE_BLOCKED_LIST");
        helper.succeed();
    }

}
