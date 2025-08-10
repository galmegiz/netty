package org.example

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import io.netty.channel.Channel
import io.netty.channel.ChannelFutureListener
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelInboundHandlerAdapter
import io.netty.channel.ChannelInitializer
import io.netty.handler.codec.LengthFieldBasedFrameDecoder
import io.netty.handler.timeout.IdleStateEvent
import io.netty.handler.timeout.IdleStateHandler
import io.netty.util.CharsetUtil
import java.util.concurrent.TimeUnit

class IdleStateHandlerInitializer : ChannelInitializer<Channel>() {
    override fun initChannel(channel: Channel) {

        val pipeline = channel.pipeline()
        pipeline.addLast(IdleStateHandler(0, 0, 60, TimeUnit.SECONDS))
        pipeline.addLast(HeartbeatHandler())
    }

    class HeartbeatHandler : ChannelInboundHandlerAdapter() {
        companion object {
            private val HEARTBEAT_SEQUENCE: ByteBuf =
                Unpooled.unreleasableBuffer(Unpooled.copiedBuffer("HEARTBEAT", CharsetUtil.UTF_8))
        }
        override fun userEventTriggered(ctx: ChannelHandlerContext, evt: Any?) {
            if (evt is IdleStateEvent) {
                ctx.writeAndFlush(HEARTBEAT_SEQUENCE.duplicate())
                    .addListener(ChannelFutureListener.CLOSE_ON_FAILURE)
            } else {
                super.userEventTriggered(ctx, evt)
            }
        }
    }
}
