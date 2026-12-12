package dev.dragonfall.kingdoms;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A kingdom notice board, two blocks tall: the lower half carries the whole model (roof, posts, notices, the kingdom's
 * banner), the upper half is invisible and only gives it a body to click. hall = the town hall board (wider; join,
 * petition, rule), otherwise a gate board. notices = papers pinned on it (open events), banner = the kingdom's dye colour.
 * Unbreakable.
 */
public final class NoticeBoardBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<NoticeBoardBlock> CODEC = simpleCodec(NoticeBoardBlock::new);
    public static final BooleanProperty HALL = BooleanProperty.create("hall");
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final IntegerProperty NOTICES = IntegerProperty.create("notices", 0, 3);
    public static final IntegerProperty BANNER = IntegerProperty.create("banner", 0, 15);
    private static final VoxelShape LOW_NS = Shapes.or(Block.box(1, 0, 6, 15, 16, 10));
    private static final VoxelShape LOW_EW = Shapes.or(Block.box(6, 0, 1, 10, 16, 15));
    private static final VoxelShape UP_NS = Block.box(0, 0, 4, 16, 14, 12);
    private static final VoxelShape UP_EW = Block.box(4, 0, 0, 12, 14, 16);

    public NoticeBoardBlock(BlockBehaviour.Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALL, false)
                .setValue(HALF, DoubleBlockHalf.LOWER).setValue(NOTICES, 0).setValue(BANNER, DyeColor.RED.getId()));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, HALL, HALF, NOTICES, BANNER);
    }

    @Override
    protected RenderShape getRenderShape(BlockState s) {
        return s.getValue(HALF) == DoubleBlockHalf.UPPER ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        boolean ns = s.getValue(FACING).getAxis() == Direction.Axis.Z;
        if (s.getValue(HALF) == DoubleBlockHalf.UPPER) return ns ? UP_NS : UP_EW;
        return ns ? LOW_NS : LOW_EW;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos base = s.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        if (player instanceof ServerPlayer sp) Boards.open(sp, base, s.getValue(HALL));
        return InteractionResult.CONSUME;
    }

    /** The dye colour closest to a kingdom colour (0xRRGGBB). */
    public static int bannerFor(int rgb) {
        int best = DyeColor.RED.getId();
        long bestD = Long.MAX_VALUE;
        for (DyeColor d : DyeColor.values()) {
            int c = d.getTextureDiffuseColor();
            long dr = ((c >> 16) & 255) - ((rgb >> 16) & 255), dg = ((c >> 8) & 255) - ((rgb >> 8) & 255), db = (c & 255) - (rgb & 255);
            long dist = dr * dr * 3 + dg * dg * 4 + db * db * 2;
            if (dist < bestD) {
                bestD = dist;
                best = d.getId();
            }
        }
        return best;
    }
}
