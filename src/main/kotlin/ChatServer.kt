package org.example

import io.netty.bootstrap.ServerBootstrap
import io.netty.channel.Channel
import io.netty.channel.ChannelFuture
import io.netty.channel.ChannelInitializer
import io.netty.channel.group.ChannelGroup
import io.netty.channel.group.DefaultChannelGroup
import io.netty.channel.nio.NioEventLoopGroup
import io.netty.channel.socket.nio.NioServerSocketChannel
import io.netty.util.concurrent.ImmediateEventExecutor
import java.net.InetSocketAddress

fun main(args: Array<String>) {
    if (args.size != 1) {
        println("Please give port as argument")
        System.exit(1)
    }
    val port = Integer.parseInt(args[0])
    val endPoint = ChatServer()
    val future = endPoint.start(InetSocketAddress(port))
    Runtime.getRuntime().addShutdownHook(Thread{
        endPoint.destroy()
    })
    future.channel().closeFuture().syncUninterruptibly()
}

class ChatServer() {
    private val channelGroup: ChannelGroup = DefaultChannelGroup(ImmediateEventExecutor.INSTANCE)
    private val group: NioEventLoopGroup = NioEventLoopGroup()
    private var channel: Channel? = null

    fun start(address: InetSocketAddress): ChannelFuture {
        val bootstrap = ServerBootstrap()
        bootstrap.group(group)
            .channel(NioServerSocketChannel::class.java)
            .childHandler(createInitializer(channelGroup))

        val future = bootstrap.bind(address)
        future.syncUninterruptibly()
        channel = future.channel()
        return future
    }

    protected fun createInitializer(group: ChannelGroup): ChannelInitializer<Channel> {
     return ChatServerInitializer(group)
    }

    public fun destroy() {
        channel?.close()
        channelGroup.close()
        group.shutdownGracefully()
    }
}
