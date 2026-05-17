package com.Sacch.Sample_Block.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SampleBlockEntity extends BlockEntity {
    //forgeのBlockEntityクラスを拡張してきて、FEなどに対応できる形にしている

    private int energy = Integer.MAX_VALUE;
    private boolean powered = false;
    //それぞれこのクラス内での値を代入する

    private int lastOutput = 0;
    //デバッグ用コード１、初期化

    public int getLastOutput() {
        return lastOutput;
    }
    //デバッグ用コード２、オープン化

    //以下でforgeのFE対応を行う
    private final IEnergyStorage energyStorage = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            return 0;
        }
        //FEを受け取る処理(ここでは行われていない)

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            if (!isPowered()) {
                return 0;
            }

            return maxExtract;
            //FE出力処理(レッドストーンOFF:0、ON:今回はmaxExtract)
        }

        @Override
        public int getEnergyStored() {
            return powered ? energy : 0;
        }
        //現在のFE容量として表示する値。実際の保存値を参照させると間違わない

        @Override
        public int getMaxEnergyStored() {
            return Integer.MAX_VALUE;
        }
        //最大FE容量として表示する値。

        @Override
        public boolean canExtract() {
            return isPowered();
        }
        //FE搬出の条件設定(今回は信号が必要)

        @Override
        public boolean canReceive() {
            return false;
        }
        //FEの受け取りを行うかどうか(今回はなし)
    };

    private final LazyOptional<IEnergyStorage> energyOptional =
            LazyOptional.of(() -> energyStorage);
    //外部に渡すFE機能を保持する処理、FE機能に対応させるために必要

    public SampleBlockEntity(BlockPos pos, BlockState state) {
        super(SampleBlockEntities.SAMPLE_BLOCK.get(), pos, state);
    }
    //SampleBlockEntityの基本情報をForgeのBlockEntityクラスに渡す

    //↓tick毎の検知処理
    public static void tick(Level level, BlockPos pos, BlockState state, SampleBlockEntity blockEntity) {

        boolean currentPowered = level.hasNeighborSignal(pos);

        if (blockEntity.powered != currentPowered) {
            blockEntity.powered = currentPowered;
            blockEntity.setChanged();
        }
        //内部データの変更を保存する
        
        blockEntity.lastOutput = 0;
        //デバッグ用コード３、毎ティックリセット

        if (!blockEntity.isPowered()) {
            return;
        }
        //レッドストーン信号の有無によって処理を変えるif文、信号なしならここで止まる

        blockEntity.energy = Integer.MAX_VALUE;
        //energyにMAX_VALUE(相手機械要求最大値)を代入する

        for (Direction direction : Direction.values()) {
            BlockPos targetPos = pos.relative(direction);
            //ブロックの６面全てを調べる

            BlockEntity targetEntity = level.getBlockEntity(targetPos);
            if (targetEntity == null) {
                continue;
            }
            //ブロックエンティティを探す処理

            Direction opposite = direction.getOpposite();
            //こちらと相手とのブロックの接続面を指定

            targetEntity.getCapability(ForgeCapabilities.ENERGY, opposite).ifPresent(targetEnergy -> {
                if (targetEnergy.canReceive()) {

                    int sent = targetEnergy.receiveEnergy(Integer.MAX_VALUE, false);

                    blockEntity.lastOutput += sent;
                }  //↑デバッグ用コード４、sentを足して入力
            });//FEの受取先があればFEを最大出力する
        }
    }

    private boolean isPowered() {
        return powered;
    }
    //保存しているレッドストーン信号の有無を返す

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull Capability<T> capability,
            @Nullable Direction side
    ) {
        if (capability == ForgeCapabilities.ENERGY) {
            return energyOptional.cast();
        }

        return super.getCapability(capability, side);
    }
    //FEに関する機能を外部に知らせ、使えるようにする処理

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyOptional.invalidate();
    }
    //ブロック破壊時にBlockEntity削除と同時に内部データを無効化する

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt("Energy", energy);
        tag.putBoolean("Powered", powered);
    }
    //ブロックに関するNBTを保存する

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        energy = tag.getInt("Energy");
        powered = tag.getBoolean("Powered");
    }
    //ブロックに関するNBTを読み込む
}