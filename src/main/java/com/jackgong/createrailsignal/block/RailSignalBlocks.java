package com.jackgong.createrailsignal.block;

import com.jackgong.createrailsignal.CreateRailSignal;
import com.simibubi.create.content.trains.signal.SignalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RailSignalBlocks {
    // 注册器（Forge 1.18+推荐）
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreateRailSignal.MOD_ID);

    // 1. 单向路线信号灯（继承Create的SignalBlock，保持放置逻辑一致）
    public static final RegistryObject<Block> ONE_WAY_RAIL_SIGNAL = BLOCKS.register("one_way_rail_signal",
            () -> new OneWayRailSignalBlock(Block.Properties.of(Material.METAL)
                    .strength(2.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    // 2. 双向路线信号灯
    public static final RegistryObject<Block> TWO_WAY_RAIL_SIGNAL = BLOCKS.register("two_way_rail_signal",
            () -> new TwoWayRailSignalBlock(Block.Properties.of(Material.METAL)
                    .strength(2.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    // 注册方法（主类调用）
    public static void register() {
        // 注册器会自动关联到ModEventBus，无需额外操作
    }
}
