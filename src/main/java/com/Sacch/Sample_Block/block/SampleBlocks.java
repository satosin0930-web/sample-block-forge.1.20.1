package com.Sacch.Sample_Block.block;

import com.Sacch.Sample_Block.SampleBlock;
import com.Sacch.Sample_Block.block.custom.SampleBlockBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class SampleBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, SampleBlock.MOD_ID);

    public static final RegistryObject<Block> SAMPLE_BLOCK = BLOCKS.register("sample_block",
            () -> new SampleBlockBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(SampleBlockBlock.LIT) ? 15 : 0)  //レッドストーン信号がONなら15、OFFなら0の光源となる設定
            ));
}