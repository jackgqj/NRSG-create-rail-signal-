package com.jackgong.createrailsignal;

import com.jackgong.createrailsignal.block.RailSignalBlocks;
import com.jackgong.createrailsignal.event.RailSignalEvents;
import com.jackgong.createrailsignal.manager.RouteReservationManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// 模组ID需与mods.toml一致
@Mod(CreateRailSignal.MOD_ID)
public class CreateRailSignal {
    // 模组核心常量
    public static final String MOD_ID = "createrailsignal";
    public static final RouteReservationManager ROUTE_MANAGER = new RouteReservationManager();

    public CreateRailSignal() {
        // 注册方块
        RailSignalBlocks.register();

        // 注册生命周期事件
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::clientSetup);

        // 注册游戏事件（列车、右键交互等）
        MinecraftForge.EVENT_BUS.register(new RailSignalEvents());
    }

    // 通用初始化（服务端+客户端）
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // 初始化路线管理器
            ROUTE_MANAGER.init();
        });
    }

    // 客户端初始化（渲染、高光等）
    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // 注册轨道高光渲染
            RailSignalEvents.registerRenderers();
        });
    }
}