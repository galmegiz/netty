package org.example

import io.netty.bootstrap.Bootstrap
import io.netty.buffer.ByteBuf
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelOption
import io.netty.channel.SimpleChannelInboundHandler
import io.netty.channel.nio.NioEventLoopGroup
import io.netty.channel.socket.nio.NioSocketChannel
import io.netty.util.AttributeKey

fun main() {
    val id: AttributeKey<Int> = AttributeKey.newInstance("Id")
    val b = Bootstrap()
    b.group(NioEventLoopGroup())
    b.channel(NioSocketChannel::class.java)
    b.handler(object : SimpleChannelInboundHandler<ByteBuf>(){
        override fun channelRegistered(ctx: ChannelHandlerContext) {
            val idValue = ctx.channel().attr(id).get()
        }

        override fun channelRead0(p0: ChannelHandlerContext?, p1: ByteBuf?) {

        }
    })
    b.option(ChannelOption.SO_KEEPALIVE, true)
        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 4000)
    b.attr(id, 123456)
    
}

class NettyAttribute {
}