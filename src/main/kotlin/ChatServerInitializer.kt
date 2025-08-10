package org.example

import io.netty.channel.Channel
import io.netty.channel.ChannelInitializer
import io.netty.channel.group.ChannelGroup
import io.netty.handler.codec.http.HttpObjectAggregator
import io.netty.handler.codec.http.HttpServerCodec
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler
import io.netty.handler.stream.ChunkedFile
import io.netty.handler.stream.ChunkedWriteHandler

class ChatServerInitializer(
    private val group: ChannelGroup
) : ChannelInitializer<Channel>() {

    override fun initChannel(channel: Channel) {
        val pipeline = channel.pipeline()
        pipeline.addLast(HttpServerCodec())
        pipeline.addLast(ChunkedWriteHandler())
        pipeline.addLast(HttpObjectAggregator(64 * 1024))
        pipeline.addLast(HttpRequestHandler("/ws"))
        pipeline.addLast(WebSocketServerProtocolHandler("/ws"))
        pipeline.addLast(TextWebSocketFrameHandler(group))
    }
}