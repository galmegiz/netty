package org.example

import io.netty.bootstrap.Bootstrap
import io.netty.bootstrap.ServerBootstrap
import io.netty.buffer.ByteBuf
import io.netty.channel.ChannelFuture
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.SimpleChannelInboundHandler
import io.netty.channel.nio.NioEventLoopGroup
import io.netty.channel.socket.nio.NioServerSocketChannel
import io.netty.channel.socket.nio.NioSocketChannel
import java.net.InetSocketAddress

fun main() {
    val bootStrap: ServerBootstrap = ServerBootstrap()
    val parentGroup = NioEventLoopGroup(1)
    val childGroup = NioEventLoopGroup(10)
    bootStrap.group(parentGroup, childGroup)
        .channel(NioServerSocketChannel::class.java)
        .childHandler(object : SimpleChannelInboundHandler<ByteBuf>(){
            lateinit var channelFuture: ChannelFuture

            override fun channelActive(ctx: ChannelHandlerContext) {
                val b = Bootstrap()
                b.channel(NioSocketChannel::class.java)
                    .handler(object : SimpleChannelInboundHandler<ByteBuf>(){
                        override fun channelRead0(p0: ChannelHandlerContext?, p1: ByteBuf?) {
                            println("cchannelread")
                        }
                    })
                b.group(ctx.channel().eventLoop())
                channelFuture = b.connect(InetSocketAddress("www.manning.com", 80))
            }

            override fun channelRead0(p0: ChannelHandlerContext, p1: ByteBuf?) {
                if(channelFuture.isDone) {
                    println("do something")
                }
            }
        })
    val channelFuture = bootStrap.bind(InetSocketAddress(8080))

}

class LoopExample {
}