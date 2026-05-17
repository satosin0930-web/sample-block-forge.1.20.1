package com.Sacch.Sample_Block.block.custom;

import com.Sacch.Sample_Block.blockentity.SampleBlockEntities;
import com.Sacch.Sample_Block.blockentity.SampleBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;


public class SampleBlockBlock extends Block implements EntityBlock {
//クラス名はSampleBlock(mod名) + Block(種類)という意味

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    //LITの二択処理定義(true:false)、レッドストーン状態の保存

    public SampleBlockBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(LIT, false));
    }
    //初期状態でのLITをfalseとする

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    //ブロックのモデルを設定(今回は通常のブロックモデル)

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SampleBlockEntity(pos, state);
    }
    //ブロックの設置に対応する新しいBlockEntityを生成する

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        if (level.isClientSide()) {
            return null;
        }

        return type == SampleBlockEntities.SAMPLE_BLOCK.get()
                ? (lvl, pos, blockState, blockEntity) ->
                SampleBlockEntity.tick(lvl, pos, blockState, (SampleBlockEntity) blockEntity)
                : null;
    }
    //tickごとにブロックエンティティの処理を実行

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }
    //このブロックでLITを使えるように登録

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide()) {
            boolean powered = level.hasNeighborSignal(pos);

            if (state.getValue(LIT) != powered) {
                level.setBlock(pos, state.setValue(LIT, powered), 3);
                //レッドストーン状態に合わせてLITを更新
            }
        }
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (!level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof SampleBlockEntity sampleBlockEntity) {
                player.sendSystemMessage(
                        Component.literal("FE/t: " + sampleBlockEntity.getLastOutput())
                );
            }
        }

        return InteractionResult.SUCCESS;
    }
    //デバッグ用コード５、右クリックで出力表示
}