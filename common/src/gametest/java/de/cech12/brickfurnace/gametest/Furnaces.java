package de.cech12.brickfurnace.gametest;

import de.cech12.brickfurnace.Constants;
import de.cech12.brickfurnace.blockentity.AbstractBrickFurnaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

import java.util.function.Supplier;

/**
 * The three brick furnaces with their vanilla equivalents and helpers to run them.
 */
public enum Furnaces {

    FURNACE(Constants.BRICK_FURNACE_NAME, () -> Constants.BRICK_FURNACE_BLOCK.get(), Blocks.FURNACE, Items.COBBLESTONE, Items.STONE, 200),
    BLAST_FURNACE(Constants.BRICK_BLAST_FURNACE_NAME, () -> Constants.BRICK_BLAST_FURNACE_BLOCK.get(), Blocks.BLAST_FURNACE, Items.RAW_IRON, Items.IRON_INGOT, 100),
    SMOKER(Constants.BRICK_SMOKER_NAME, () -> Constants.BRICK_SMOKER_BLOCK.get(), Blocks.SMOKER, Items.COD, Items.COOKED_COD, 100);

    public static final int INPUT = 0;
    public static final int FUEL = 1;
    public static final int RESULT = 2;

    private final String id;
    private final Supplier<Block> block;
    private final Block vanillaBlock;
    private final Item input;
    private final Item result;
    private final int cookingTime;

    Furnaces(String id, Supplier<Block> block, Block vanillaBlock, Item input, Item result, int cookingTime) {
        this.id = id;
        this.block = block;
        this.vanillaBlock = vanillaBlock;
        this.input = input;
        this.result = result;
        this.cookingTime = cookingTime;
    }

    /** @return registry name of the block, item and block entity type */
    public String id() {
        return this.id;
    }

    public Block block() {
        return this.block.get();
    }

    /** @return the vanilla equivalent */
    public Block vanillaBlock() {
        return this.vanillaBlock;
    }

    /** @return an item with a vanilla recipe that only this kind (and the normal furnace) can process */
    public ItemStack input() {
        return new ItemStack(this.input);
    }

    /** @return result item of {@link #input()} */
    public Item result() {
        return this.result;
    }

    /** @return vanilla cooking time of {@link #input()} in ticks */
    public int cookingTime() {
        return this.cookingTime;
    }

    /** Places the brick furnace with a full stack of coal. */
    public AbstractBrickFurnaceBlockEntity placeWithCoal(GameTestHelper helper, BlockPos pos, ItemStack input) {
        AbstractBrickFurnaceBlockEntity furnace = (AbstractBrickFurnaceBlockEntity) place(helper, pos, this.block());
        fill(furnace, input, new ItemStack(Items.COAL, 64), ItemStack.EMPTY);
        return furnace;
    }

    /** Places a new empty furnace, a furnace that was there before is removed. */
    public static AbstractFurnaceBlockEntity place(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos, block);
        return helper.getBlockEntity(pos, AbstractFurnaceBlockEntity.class);
    }

    public static void fill(AbstractFurnaceBlockEntity furnace, ItemStack input, ItemStack fuel, ItemStack result) {
        furnace.setItem(INPUT, input.copy());
        furnace.setItem(FUEL, fuel.copy());
        furnace.setItem(RESULT, result.copy());
    }

    /**
     * Runs one tick of a brick or vanilla furnace immediately. So a test can run a furnace for a long time without
     * waiting and with changed config values.
     */
    public static void tick(GameTestHelper helper, AbstractFurnaceBlockEntity furnace) {
        var level = helper.getLevel();
        BlockPos pos = furnace.getBlockPos();
        if (furnace instanceof AbstractBrickFurnaceBlockEntity brickFurnace) {
            AbstractBrickFurnaceBlockEntity.tick(level, pos, level.getBlockState(pos), brickFurnace);
        } else {
            AbstractFurnaceBlockEntity.serverTick(level, pos, level.getBlockState(pos), furnace);
        }
    }

    /** Runs the furnace until its result slot changes. Returns the number of ticks or -1 after the given maximum. */
    public static int ticksUntilResult(GameTestHelper helper, AbstractFurnaceBlockEntity furnace, int maxTicks) {
        int before = furnace.getItem(RESULT).getCount();
        for (int tick = 1; tick <= maxTicks; tick++) {
            tick(helper, furnace);
            if (furnace.getItem(RESULT).getCount() != before) {
                return tick;
            }
        }
        return -1;
    }

    public static boolean isLit(GameTestHelper helper, AbstractFurnaceBlockEntity furnace) {
        return helper.getLevel().getBlockState(furnace.getBlockPos()).getValue(AbstractFurnaceBlock.LIT);
    }

    /** @return everything the furnace saves: items, remaining times, used recipes, name */
    public static CompoundTag save(GameTestHelper helper, AbstractFurnaceBlockEntity furnace) {
        return furnace.saveWithoutMetadata(helper.getLevel().registryAccess());
    }

}
