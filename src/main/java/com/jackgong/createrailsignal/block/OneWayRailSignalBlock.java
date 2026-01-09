package com.jackgong.createrailsignal.block;

import com.jackgong.createrailsignal.CreateRailSignal;
import com.simibubi.create.content.trains.signal.SignalBlock;
import com.simibubi.create.content.trains.track.TrackTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public class OneWayRailSignalBlock extends SignalBlock {
    public OneWayRailSignalBlock(Properties properties) {
        super(properties);
    }

    // 核心：限制列车只能单向通行
    @Override
    public boolean allowsDirection(BlockState state, BlockGetter level, BlockPos pos, TrackTarget from, TrackTarget to) {
        // 获取方块朝向（与Create信号灯一致的朝向逻辑）
        Direction facing = state.getValue(FACING);
        // 只允许列车沿朝向方向通行
        return to.getPos().relative(facing).equals(from.getPos());
    }

    // 预约路线：调用全局管理器
    public boolean reserveRoute(TrackTarget start, TrackTarget end, String trainId) {
        return CreateRailSignal.ROUTE_MANAGER.reserveRoute(start, end, trainId, false); // false=单向
    }
}
