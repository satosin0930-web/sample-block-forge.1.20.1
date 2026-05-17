package com.Sacch.Sample_Block.blockentity;

import com.Sacch.Sample_Block.SampleBlock;
import com.Sacch.Sample_Block.block.SampleBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class SampleBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, SampleBlock.MOD_ID);
    //ブロックエンティティ登録用オブジェクトを作成

    //↓ここにこのブロックエンティティに登録したいブロックを入れる
    public static final RegistryObject<BlockEntityType<SampleBlockEntity>> SAMPLE_BLOCK =
                                         //↓ブロックのidを登録
            BLOCK_ENTITIES.register("sample_block",
                    () -> BlockEntityType.Builder.of(
                            SampleBlockEntity::new,          //使用される際に新しく生成する
                            SampleBlocks.SAMPLE_BLOCK.get()  //このブロックエンティティを使用するブロックを登録
                    ).build(null));
}