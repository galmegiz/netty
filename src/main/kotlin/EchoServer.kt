package org.example

import io.netty.bootstrap.ServerBootstrap
import io.netty.channel.ChannelInitializer
import io.netty.channel.nio.NioEventLoopGroup
import io.netty.channel.socket.SocketChannel
import io.netty.channel.socket.nio.NioServerSocketChannel
import java.net.InetSocketAddress

fun main() {
     EchoServer(1992).start()
}

class EchoServer(private val port: Int) {
    fun start() {
        val echoServerHandler = EchoServerHandler()
        val group = NioEventLoopGroup()
        try {
            val serverBootStrap = ServerBootstrap()
            serverBootStrap.group(group)
                .channel(NioServerSocketChannel::class.java)
                .localAddress(InetSocketAddress(port))
                .childHandler(object : ChannelInitializer<SocketChannel>() {
                    override fun initChannel(p0: SocketChannel) {
                        p0.pipeline().addLast(echoServerHandler)
                    }
                })
            val channelFuture = serverBootStrap.bind().sync()
            channelFuture.channel().closeFuture().sync()
        } finally {
            group.shutdownGracefully().sync()
        }
    }
}