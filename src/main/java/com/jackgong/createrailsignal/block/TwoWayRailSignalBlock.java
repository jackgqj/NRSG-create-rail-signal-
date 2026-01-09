package com.jackgong.createrailsignal.block;

import com.jackgong.createrailsignal.CreateRailSignal;
import com.simibubi.create.content.trains.signal.SignalBlock;
import com.simibubi.create.content.trains.track.TrackTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public class TwoWayRailSignalBlock extends SignalBlock {
    public TwoWayRailSignalBlock(Properties properties) {
        super(properties);
    }

    // 核心：允许双向通行
    @Override
    public boolean allowsDirection(BlockState state, BlockGetter level, BlockPos pos, TrackTarget from, TrackTarget to) {
        // 不限制方向，返回true
        return true;
    }

    // 预约路线：调用全局管理器
    public boolean reserveRoute(TrackTarget start, TrackTarget end, String trainId) {
        return CreateRailSignal.ROUTE_MANAGER.reserveRoute(start, end, trainId, true); // true=双向
    }
}
