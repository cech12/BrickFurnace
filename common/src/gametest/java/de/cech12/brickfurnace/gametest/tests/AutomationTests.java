package de.cech12.brickfurnace.gametest.tests;

import de.cech12.brickfurnace.gametest.BrickFurnaceGameTests;
import de.cech12.brickfurnace.gametest.Furnaces;
import de.cech12.brickfurnace.gametest.ItemTransfer;
import de.cech12.brickfurnace.gametest.KnownIssues;
import de.cech12.brickfurnace.gametest.Platforms;
import de.cech12.brickfurnace.gametest.TestUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Hoppers and pipes of other mods: input from above, fuel from the sides, results and empty buckets out of the bottom.
 */
public final class AutomationTests {

    private static final BlockPos POS = TestUtils.CENTER.above();

    private AutomationTests() {}

    public static void register(BrickFurnaceGameTests.TestCollector tests) {
        tests.add("automation/hoppers_run_the_furnace", helper -> hoppersRun(helper, Furnaces.FURNACE));
        tests.add("automation/hoppers_run_the_blast_furnace", helper -> hoppersRun(helper, Furnaces.BLAST_FURNACE));
        tests.add("automation/hoppers_run_the_smoker", helper -> hoppersRun(helper, Furnaces.SMOKER));
        tests.add("automation/hopper_only_extracts_result_and_bucket", AutomationTests::hopperOnlyExtractsResultAndBucket);
        tests.add("automation/pipes_can_run_the_furnace", AutomationTests::pipesCanRunTheFurnace);
        tests.add("automation/pipes_insert_like_vanilla", AutomationTests::pipesInsertLikeVanilla);
        tests.add("automation/pipes_extract_like_vanilla", AutomationTests::pipesExtractLikeVanilla);
    }

    private static HopperBlockEntity hopper(GameTestHelper helper, BlockPos pos, Direction facing, ItemStack content) {
        helper.setBlock(pos, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, facing));
        HopperBlockEntity hopper = helper.getBlockEntity(pos, HopperBlockEntity.class);
        hopper.setItem(0, content);
        return hopper;
    }

    /** Hopper above: input, hoppers at the sides: only fuel, hopper below: result. */
    private static void hoppersRun(GameTestHelper helper, Furnaces kind) {
        Furnaces.place(helper, POS, kind.block());
        HopperBlockEntity output = hopper(helper, POS.below(), Direction.NORTH, ItemStack.EMPTY);
        hopper(helper, POS.above(), Direction.DOWN, kind.input());
        hopper(helper, POS.east(), Direction.WEST, new ItemStack(Items.COAL));
        HopperBlockEntity noFuel = hopper(helper, POS.west(), Direction.EAST, kind.input());
        helper.succeedWhen(() -> {
            helper.assertTrue(output.getItem(0).is(kind.result()) && output.getItem(0).getCount() == 1, "the hopper below contains " + output.getItem(0));
            helper.assertTrue(noFuel.getItem(0).getCount() == 1, "an item that is no fuel was inserted from the side");
        });
    }

    /** The hopper below takes results and empty buckets of the fuel slot, but neither fuel nor input. */
    public static void hopperOnlyExtractsResultAndBucket(GameTestHelper helper) {
        BlockPos other = POS.east(2);
        // cooking is not possible, because the result slot contains something else
        Furnaces.fill(Furnaces.place(helper, POS, Furnaces.FURNACE.block()), new ItemStack(Items.COBBLESTONE), new ItemStack(Items.COAL), ItemStack.EMPTY.copy());
        Furnaces.fill(Furnaces.place(helper, other, Furnaces.SMOKER.block()), new ItemStack(Items.COBBLESTONE), new ItemStack(Items.BUCKET), new ItemStack(Items.DIRT));
        helper.getBlockEntity(POS, AbstractFurnaceBlockEntity.class).setItem(Furnaces.INPUT, new ItemStack(Items.STICK));
        HopperBlockEntity coalHopper = hopper(helper, POS.below(), Direction.NORTH, ItemStack.EMPTY);
        HopperBlockEntity bucketHopper = hopper(helper, other.below(), Direction.NORTH, ItemStack.EMPTY);
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(coalHopper.isEmpty(), "the hopper extracted " + coalHopper.getItem(0));
            helper.assertTrue(bucketHopper.hasAnyOf(Set.of(Items.BUCKET)) && bucketHopper.hasAnyOf(Set.of(Items.DIRT)), "bucket or result was not extracted");
            helper.assertFalse(bucketHopper.hasAnyOf(Set.of(Items.COBBLESTONE)), "the hopper extracted the input");
            helper.succeed();
        });
    }

    private static List<String> content(AbstractFurnaceBlockEntity furnace) {
        return List.of(furnace.getItem(Furnaces.INPUT).toString(), furnace.getItem(Furnaces.FUEL).toString(), furnace.getItem(Furnaces.RESULT).toString());
    }

    /** Pipes of other mods use the item API of the loader. */
    public static void pipesCanRunTheFurnace(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            AbstractFurnaceBlockEntity furnace = Furnaces.place(helper, POS, kind.block());
            BlockPos pos = helper.absolutePos(POS);
            TestUtils.assertEquals(helper, ItemTransfer.INSTANCE.insert(helper.getLevel(), pos, Direction.UP, kind.input()), 1, "inserted input");
            Furnaces.fill(furnace, furnace.getItem(Furnaces.INPUT), new ItemStack(Items.COAL), ItemStack.EMPTY);
            helper.assertTrue(Furnaces.ticksUntilResult(helper, furnace, 250) > 0, kind + " does not work with inserted items");
            ItemStack extracted = ItemTransfer.INSTANCE.extractOne(helper.getLevel(), pos, Direction.DOWN);
            helper.assertTrue(extracted.is(kind.result()), "extracted " + extracted);
        }
        helper.succeed();
    }

    /** Runs the same action with a brick and a vanilla furnace and compares the result. */
    private interface Action {
        Object run(Block block);
    }

    private static final Set<String> NEOFORGE = Set.of(Platforms.NEOFORGE);

    private static void assertLikeVanilla(GameTestHelper helper, Furnaces kind, String name, Action action) {
        Object vanilla = action.run(kind.vanillaBlock());
        Object brick = action.run(kind.block());
        TestUtils.assertEquals(helper, brick, vanilla, name + " (" + kind + ")");
    }

    /** Input only from above, fuel only from the sides, results never. */
    public static void pipesInsertLikeVanilla(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(POS);
        KnownIssues.run(helper, "KI-7: pipes ignore the sides of the furnaces", NEOFORGE, () -> {
            for (Furnaces kind : Furnaces.values()) {
                for (Direction side : Direction.values()) {
                    for (Item item : List.of(kind.input().getItem(), Items.COAL, Items.BUCKET, Items.DIRT)) {
                        assertLikeVanilla(helper, kind, "content after inserting " + item + " from " + side, block -> {
                            AbstractFurnaceBlockEntity furnace = Furnaces.place(helper, POS, block);
                            int inserted = ItemTransfer.INSTANCE.insert(helper.getLevel(), pos, side, new ItemStack(item, item == Items.BUCKET ? 1 : 10));
                            return inserted + " " + content(furnace);
                        });
                    }
                }
            }
        });
    }

    /** Pipes below get the result and empty buckets, but not the input. */
    public static void pipesExtractLikeVanilla(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(POS);
        KnownIssues.run(helper, "KI-7: pipes ignore the sides of the furnaces", NEOFORGE, () -> {
            for (Furnaces kind : Furnaces.values()) {
                for (Direction side : Direction.values()) {
                    for (Item fuel : List.of(Items.COAL, Items.BUCKET)) {
                        assertLikeVanilla(helper, kind, "extracted items with " + fuel + " as fuel from " + side, block -> {
                            Furnaces.fill(Furnaces.place(helper, POS, block), kind.input(), new ItemStack(fuel), new ItemStack(Items.DIRT));
                            List<String> extracted = new ArrayList<>();
                            ItemStack stack;
                            while (!(stack = ItemTransfer.INSTANCE.extractOne(helper.getLevel(), pos, side)).isEmpty()) {
                                extracted.add(stack.toString());
                            }
                            return extracted;
                        });
                    }
                }
            }
        });
    }

}
