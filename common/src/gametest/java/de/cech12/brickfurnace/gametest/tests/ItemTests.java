package de.cech12.brickfurnace.gametest.tests;

import de.cech12.brickfurnace.Constants;
import de.cech12.brickfurnace.gametest.BrickFurnaceGameTests;
import de.cech12.brickfurnace.gametest.Furnaces;
import de.cech12.brickfurnace.gametest.Resources;
import de.cech12.brickfurnace.gametest.TestUtils;
import de.cech12.brickfurnace.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;

import java.util.Arrays;
import java.util.List;

/**
 * Crafting recipes, recipe advancements, creative tab, names and models of the three items.
 */
public final class ItemTests {

    private ItemTests() {}

    public static void register(BrickFurnaceGameTests.TestCollector tests) {
        tests.add("item/brick_furnace_is_crafted_from_bricks", ItemTests::brickFurnaceIsCraftedFromBricks);
        tests.add("item/brick_blast_furnace_is_crafted", ItemTests::brickBlastFurnaceIsCrafted);
        tests.add("item/brick_smoker_is_crafted_from_logs", ItemTests::brickSmokerIsCraftedFromLogs);
        tests.add("item/recipes_are_unlocked", ItemTests::recipesAreUnlocked);
        tests.add("item/creative_tab", ItemTests::creativeTab);
        tests.add("item/names_are_translated", ItemTests::namesAreTranslated);
        tests.add("item/models_and_textures_exist", ItemTests::modelsAndTexturesExist);
        tests.add("item/crafting_remainder_of_the_platform", ItemTests::craftingRemainderOfThePlatform);
    }

    private static ItemStack craft(GameTestHelper helper, Item... grid) {
        return TestUtils.craft(helper, CraftingInput.of(3, 3, Arrays.stream(grid).map(ItemStack::new).toList()));
    }

    private static ItemStack ring(GameTestHelper helper, Item material, Item center) {
        return craft(helper, material, material, material, material, center, material, material, material, material);
    }

    private static void assertResult(GameTestHelper helper, ItemStack result, Furnaces expected) {
        helper.assertTrue(result.is(expected.block().asItem()) && result.getCount() == 1, "crafted " + result + " instead of " + expected);
    }

    /** Eight bricks (the item) like the vanilla furnace, the vanilla recipe still works. */
    public static void brickFurnaceIsCraftedFromBricks(GameTestHelper helper) {
        assertResult(helper, ring(helper, Items.BRICK, Items.AIR), Furnaces.FURNACE);
        helper.assertTrue(ring(helper, Items.COBBLESTONE, Items.AIR).is(Items.FURNACE), "the vanilla furnace cannot be crafted");
        helper.assertFalse(ring(helper, Items.NETHER_BRICK, Items.AIR).is(Furnaces.FURNACE.block().asItem()), "nether bricks craft a brick furnace");
        helper.succeed();
    }

    /** Iron ingots, brick furnace and brick blocks (regression, changelog: items instead of blocks). */
    public static void brickBlastFurnaceIsCrafted(GameTestHelper helper) {
        Item iron = Items.IRON_INGOT;
        Item furnace = Furnaces.FURNACE.block().asItem();
        assertResult(helper, craft(helper, iron, iron, iron, iron, furnace, iron, Items.BRICKS, Items.BRICKS, Items.BRICKS), Furnaces.BLAST_FURNACE);
        helper.assertTrue(craft(helper, iron, iron, iron, iron, furnace, iron, Items.BRICK, Items.BRICK, Items.BRICK).isEmpty(), "brick items craft a blast furnace");
        helper.assertTrue(craft(helper, iron, iron, iron, iron, Items.FURNACE, iron, Items.BRICKS, Items.BRICKS, Items.BRICKS).isEmpty(), "a vanilla furnace crafts a brick blast furnace");
        helper.succeed();
    }

    public static void brickSmokerIsCraftedFromLogs(GameTestHelper helper) {
        BuiltInRegistries.ITEM.getOrThrow(ItemTags.LOGS).forEach(holder -> {
            Item log = holder.value();
            assertResult(helper, craft(helper, Items.AIR, log, Items.AIR, log, Furnaces.FURNACE.block().asItem(), log, Items.AIR, log, Items.AIR), Furnaces.SMOKER);
            helper.assertTrue(craft(helper, Items.AIR, log, Items.AIR, log, Items.FURNACE, log, Items.AIR, log, Items.AIR).is(Items.SMOKER), "the vanilla smoker cannot be crafted");
        });
        helper.succeed();
    }

    /** The furnace is unlocked by bricks, the other ones by the brick furnace. */
    public static void recipesAreUnlocked(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            ItemStack unlocking = kind == Furnaces.FURNACE ? new ItemStack(Items.BRICK) : new ItemStack(Furnaces.FURNACE.block());
            TestUtils.assertUnlockedBy(helper, Constants.id("recipes/decorations/" + kind.id()), Constants.id(kind.id()), unlocking, new ItemStack(Items.COBBLESTONE));
        }
        helper.succeed();
    }

    /** Every furnace is listed once in "Functional Blocks". */
    public static void creativeTab(GameTestHelper helper) {
        var tab = TestUtils.creativeTab(helper, "functional_blocks");
        for (Furnaces kind : Furnaces.values()) {
            TestUtils.assertEquals(helper, tab.stream().filter(stack -> stack.is(kind.block().asItem())).count(), 1L, "entries of " + kind);
        }
        helper.succeed();
    }

    /** Every shipped language translates the names. */
    public static void namesAreTranslated(GameTestHelper helper) {
        List<String> names = List.of("Brick Furnace", "Brick Blast Furnace", "Brick Smoker");
        for (Furnaces kind : Furnaces.values()) {
            Resources.assertTranslated(helper, List.of(kind.block().getDescriptionId(), kind.block().asItem().getDescriptionId()));
            TestUtils.assertEquals(helper, Resources.english(kind.block().getName()), names.get(kind.ordinal()), "english name");
        }
        for (String key : List.of("top.brickfurnace.fuel", "top.brickfurnace.n_ticks")) {
            helper.assertTrue(Resources.language(helper, "en_us").has(key), "en_us does not translate " + key);
        }
        helper.succeed();
    }

    /** Block states and items reference existing models and textures, every state of the block has a model. */
    public static void modelsAndTexturesExist(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            Resources.assertAllModels(helper, Resources.readAsset(helper, "items/" + kind.id() + ".json"));
            var blockState = Resources.readAsset(helper, "blockstates/" + kind.id() + ".json");
            Resources.assertAllModels(helper, blockState);
            var variants = blockState.getAsJsonObject("variants");
            TestUtils.assertEquals(helper, variants.size(), kind.block().getStateDefinition().getPossibleStates().size(), "number of variants of " + kind);
            for (String facing : List.of("north", "east", "south", "west")) {
                for (boolean lit : new boolean[]{true, false}) {
                    var variant = variants.getAsJsonObject("facing=" + facing + ",lit=" + lit);
                    helper.assertTrue(variant != null, kind + " has no model for " + facing + ", lit=" + lit);
                    TestUtils.assertEquals(helper, variant.get("model").getAsString(), "brickfurnace:block/" + kind.id() + (lit ? "_on" : ""), "model for lit=" + lit);
                    int rotation = List.of("north", "east", "south", "west").indexOf(facing) * 90;
                    TestUtils.assertEquals(helper, variant.has("y") ? variant.get("y").getAsInt() : 0, rotation, "rotation for " + facing);
                }
            }
        }
        helper.succeed();
    }

    /** Platform service for the item that remains after using a fuel. */
    public static void craftingRemainderOfThePlatform(GameTestHelper helper) {
        ItemStack lava = new ItemStack(Items.LAVA_BUCKET);
        helper.assertTrue(Services.PLATFORM.hasCraftingRemainingItem(lava), "lava buckets have no remainder");
        helper.assertTrue(Services.PLATFORM.getCraftingRemainingItem(lava).create().is(Items.BUCKET), "remainder of the lava bucket is no bucket");
        helper.assertFalse(Services.PLATFORM.hasCraftingRemainingItem(new ItemStack(Items.COAL)), "coal has a remainder");
        helper.succeed();
    }

}
