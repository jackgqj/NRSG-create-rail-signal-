package com.jackgong.createrailsignal.event;

import com.jackgong.createrailsignal.CreateRailSignal;
import com.jackgong.createrailsignal.block.OneWayRailSignalBlock;
import com.jackgong.createrailsignal.block.TwoWayRailSignalBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.trains.Train;
import com.simibubi.create.content.trains.TrainEventHandler;
import com.simibubi.create.content.trains.signal.SignalBlock;
import com.simibubi.create.content.trains.track.TrackTarget;
import com.simibubi.create.foundation.item.TooltipHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod.EventBusSubscriber(modid = CreateRailSignal.MOD_ID)
public class RailSignalEvents {
    // 监听列车路径查找事件（Create原生事件）
    @SubscribeEvent
    public static void onTrainPathFind(TrainEventHandler.PathFindEvent event) {
        Train train = event.getTrain();
        String trainId = train.getId().toString();
        TrackTarget start = event.getStart();
        TrackTarget end = event.getEnd();

        // 查找路径上的信号灯
        BlockState signalState = event.getLevel().getBlockState(start.getPos());
        if (!(signalState.getBlock() instanceof OneWayRailSignalBlock || signalState.getBlock() instanceof TwoWayRailSignalBlock)) {
            return; // 不是本模组的信号灯，跳过
        }

        // 尝试预约路线
        boolean reserved = false;
        boolean isTwoWay = signalState.getBlock() instanceof TwoWayRailSignalBlock;
        if (isTwoWay) {
            reserved = ((TwoWayRailSignalBlock) signalState.getBlock()).reserveRoute(start, end, trainId);
        } else {
            reserved = ((OneWayRailSignalBlock) signalState.getBlock()).reserveRoute(start, end, trainId);
        }

        // 路径查找失败：聊天提示+10秒后停车
        if (!reserved) {
            // 给列车驾驶员发提示
            if (train.getDriver() != null && train.getDriver() instanceof Player player) {
                player.sendMessage(new TextComponent("[铁路信号] 无法预约路线！10秒后列车将停车！"), player.getUUID());
            }

            // 设置10秒后停车
            CreateRailSignal.ROUTE_MANAGER.setTrainTimeout(trainId, () -> {
                train.setSpeed(0); // 停车
                if (train.getDriver() != null && train.getDriver() instanceof Player player) {
                    player.sendMessage(new TextComponent("[铁路信号] 列车已因路线冲突停车！"), player.getUUID());
                }
            });
            event.setCanceled(true); // 取消本次路径查找
        }
    }

    // 监听扳手右键事件：释放预约路线
    @SubscribeEvent
    public static void onPlayerRightClick(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getPlayer();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        // 判断是否是扳手（Create扳手或原版扳手）
        if (!player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.WRENCH) && !TooltipHelper.isTool(player.getItemInHand(InteractionHand.MAIN_HAND), "wrench")) {
            return;
        }

        // 判断是否是本模组的信号灯
        if (!(state.getBlock() instanceof OneWayRailSignalBlock || state.getBlock() instanceof TwoWayRailSignalBlock)) {
            return;
        }

        // 释放该区块的所有预约路线
        ChunkPos chunkPos = new ChunkPos(pos);
        CreateRailSignal.ROUTE_MANAGER.releaseAllRoutesInChunk(chunkPos);
        player.sendMessage(new TextComponent("[铁路信号] 已释放该区块的所有预约路线！"), player.getUUID());
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    // 注册客户端渲染（高光）
    public static void registerRenderers() {
        if (FMLEnvironment.dist != Dist.CLIENT) {
            return;
        }

        // 监听关卡渲染事件：绘制轨道高光
        Minecraft.getInstance().gameRenderer.registerRenderLayer(RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT, RailSignalEvents::renderReservedRoutes);
    }

    // 渲染已预约路线的高光
    private static void renderReservedRoutes(RenderLevelStageEvent event) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        PoseStack poseStack = event.getPoseStack();
        // 获取所有已预约路线
        var reservedRoutes = CreateRailSignal.ROUTE_MANAGER.getReservedRoutes();

        // 遍历路线，绘制高光（红色半透明）
        for (var chunkEntry : reservedRoutes.entrySet()) {
            ChunkPos chunkPos = chunkEntry.getKey();
            for (var routeEntry : chunkEntry.getValue().entrySet()) {
                String routeKey = routeEntry.getKey();
                String[] posStrs = routeKey.split("-");
                BlockPos startPos = BlockPos.of(Long.parseLong(posStrs[0]));
                BlockPos endPos = BlockPos.of(Long.parseLong(posStrs[1]));

                // 绘制轨道高光（使用Create的渲染工具）
                LevelRenderer.renderLineBox(
                        poseStack,
                        event.getMultiBufferSource().getBuffer(LevelRenderer.getLinesBlockSheet()),
                        startPos,
                        endPos,
                        1.0f, 0.0f, 0.0f, 0.5f // 红色半透明
                );
            }
        }
    }
}