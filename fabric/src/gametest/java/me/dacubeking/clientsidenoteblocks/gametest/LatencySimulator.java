package me.dacubeking.clientsidenoteblocks.gametest;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import me.dacubeking.clientsidenoteblocks.gametest.mixin.ConnectionAccessor;
import net.minecraft.network.Connection;
import net.minecraft.network.HandlerNames;

import java.util.concurrent.TimeUnit;

/**
 * Delays every packet the client receives by a fixed time. The server still receives the client's packets straight
 * away, so the delay stands in for the whole round trip.
 */
public final class LatencySimulator extends ChannelInboundHandlerAdapter {
    private static final String NAME = "clientsidenoteblocks_gametest_latency";

    private final long delayMillis;

    private LatencySimulator(long delayMillis) {
        this.delayMillis = delayMillis;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        // Every packet gets the same delay on the same event loop, so packets keep their order.
        ctx.executor().schedule(() -> ctx.fireChannelRead(msg), delayMillis, TimeUnit.MILLISECONDS);
    }

    /**
     * Sets the delay for packets the client receives on this connection. Zero removes the delay. Wait for packets
     * already in flight before lowering it, or they can arrive out of order.
     */
    public static void set(Connection connection, long delayMillis) {
        ChannelPipeline pipeline = ((ConnectionAccessor) connection).clientSideNoteblocksGametest$getChannel().pipeline();
        if (pipeline.get(NAME) != null) {
            pipeline.remove(NAME);
        }
        if (delayMillis > 0) {
            pipeline.addBefore(HandlerNames.PACKET_HANDLER, NAME, new LatencySimulator(delayMillis));
        }
    }
}
