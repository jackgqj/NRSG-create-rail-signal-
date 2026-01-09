package com.jackgong.createrailsignal.manager;

import com.simibubi.create.content.trains.track.TrackTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// 全局路线预约管理器（单例）
public class RouteReservationManager {
    // 存储预约：区块Pos → 路线（start-end） → 列车ID
    private final Map<ChunkPos, Map<String, String>> reservedRoutes = new HashMap<>();
    // 存储列车超时任务：列车ID → 超时时间（毫秒）
    private final Map<String, Long> trainTimeoutTasks = new HashMap<>();

    public void init() {
        // 初始化：清空缓存（防止重启残留）
        reservedRoutes.clear();
        trainTimeoutTasks.clear();
    }

    // 核心：预约路线
    public boolean reserveRoute(TrackTarget start, TrackTarget end, String trainId, boolean isTwoWay) {
        ChunkPos chunkPos = new ChunkPos(start.getPos());
        String routeKey = getRouteKey(start, end, isTwoWay);

        // 检查该区块的该路线是否已被预约
        if (reservedRoutes.containsKey(chunkPos) && reservedRoutes.get(chunkPos).containsKey(routeKey)) {
            return false; // 已被占用，预约失败
        }

        // 预约成功：存储路线
        reservedRoutes.computeIfAbsent(chunkPos, k -> new HashMap<>()).put(routeKey, trainId);
        return true;
    }

    // 释放路线
    public void releaseRoute(TrackTarget start, TrackTarget end, String trainId, boolean isTwoWay) {
        ChunkPos chunkPos = new ChunkPos(start.getPos());
        String routeKey = getRouteKey(start, end, isTwoWay);

        // 只释放该列车预约的路线
        if (reservedRoutes.containsKey(chunkPos) && reservedRoutes.get(chunkPos).getOrDefault(routeKey, "").equals(trainId)) {
            reservedRoutes.get(chunkPos).remove(routeKey);
            // 清空空区块的缓存
            if (reservedRoutes.get(chunkPos).isEmpty()) {
                reservedRoutes.remove(chunkPos);
            }
        }

        // 取消超时任务
        trainTimeoutTasks.remove(trainId);
    }

    // 手动释放（扳手右键）
    public void releaseAllRoutesInChunk(ChunkPos chunkPos) {
        reservedRoutes.remove(chunkPos);
    }

    // 生成路线唯一标识
    private String getRouteKey(TrackTarget start, TrackTarget end, boolean isTwoWay) {
        BlockPos sPos = start.getPos();
        BlockPos ePos = end.getPos();
        // 双向路线不区分start/end顺序
        if (isTwoWay) {
            return sPos.compareTo(ePos) < 0 ? sPos + "-" + ePos : ePos + "-" + sPos;
        }
        // 单向路线区分顺序
        return sPos + "-" + ePos;
    }

    // 检查路线是否可用
    public boolean isRouteAvailable(TrackTarget start, TrackTarget end, boolean isTwoWay) {
        ChunkPos chunkPos = new ChunkPos(start.getPos());
        String routeKey = getRouteKey(start, end, isTwoWay);
        return !reservedRoutes.containsKey(chunkPos) || !reservedRoutes.get(chunkPos).containsKey(routeKey);
    }

    // 设置列车超时停车任务（10秒）
    public void setTrainTimeout(String trainId, Runnable onTimeout) {
        long timeoutTime = System.currentTimeMillis() + 10000; // 10秒后
        trainTimeoutTasks.put(trainId, timeoutTime);

        // 异步检查超时
        new Thread(() -> {
            try {
                Thread.sleep(10000);
                if (trainTimeoutTasks.getOrDefault(trainId, 0L) == timeoutTime) {
                    onTimeout.run(); // 执行停车逻辑
                    trainTimeoutTasks.remove(trainId);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    // 获取已预约路线（用于渲染高光）
    public Map<ChunkPos, Map<String, String>> getReservedRoutes() {
        return new HashMap<>(reservedRoutes); // 返回副本，防止并发修改
    }
}