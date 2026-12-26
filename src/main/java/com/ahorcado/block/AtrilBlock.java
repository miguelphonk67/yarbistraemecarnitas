package com.ahorcado.block;

import com.ahorcado.game.GameManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Atril: el dibujante hace clic derecho y ve la palabra en una pantalla. */
public class AtrilBlock extends BaseEntityBlock {
    public AtrilBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING =
            net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

    // Cajas del modelo mirando al NORTE; se giran según FACING
    private static final double[][] BOXES = {
            {4, 0, 5, 12, 1, 11},      // base
            {7, 1, 7, 9, 16, 9},       // poste
            {1, 15, 5, 15, 26, 10}};   // tabla inclinada
    private static final java.util.Map<net.minecraft.core.Direction, net.minecraft.world.phys.shapes.VoxelShape> SHAPES = new java.util.EnumMap<>(net.minecraft.core.Direction.class);
    static {
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            net.minecraft.world.phys.shapes.VoxelShape sh = net.minecraft.world.phys.shapes.Shapes.empty();
            for (double[] b : BOXES) {
                double x1 = b[0], z1 = b[2], x2 = b[3], z2 = b[5], nx1, nz1, nx2, nz2;
                switch (d) {
                    case EAST  -> { nx1 = 16 - z2; nz1 = x1; nx2 = 16 - z1; nz2 = x2; }
                    case SOUTH -> { nx1 = 16 - x2; nz1 = 16 - z2; nx2 = 16 - x1; nz2 = 16 - z1; }
                    case WEST  -> { nx1 = z1; nz1 = 16 - x2; nx2 = z2; nz2 = 16 - x1; }
                    default    -> { nx1 = x1; nz1 = z1; nx2 = x2; nz2 = z2; }
                }
                sh = net.minecraft.world.phys.shapes.Shapes.or(sh, Block.box(nx1, b[1], nz1, nx2, b[4], nz2));
            }
            SHAPES.put(d, sh);
        }
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());    // la tabla mira al jugador
    }

    @Override public BlockState rotate(BlockState st, net.minecraft.world.level.block.Rotation r) { return st.setValue(FACING, r.rotate(st.getValue(FACING))); }
    @Override public BlockState mirror(BlockState st, net.minecraft.world.level.block.Mirror m) { return st.rotate(m.getRotation(st.getValue(FACING))); }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState s, net.minecraft.world.level.BlockGetter l, BlockPos p, net.minecraft.world.phys.shapes.CollisionContext c) { return SHAPES.get(s.getValue(FACING)); }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new AtrilBlockEntity(pos, state); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof AtrilBlockEntity be)
            GameManager.I.openAtril(sp, be.getTeamName());
        return InteractionResult.CONSUME;
    }
}
