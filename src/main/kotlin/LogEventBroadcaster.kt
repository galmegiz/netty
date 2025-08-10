package org.example

import io.netty.bootstrap.Bootstrap
import io.netty.channel.ChannelOption
import io.netty.channel.EventLoopGroup
import io.netty.channel.nio.NioEventLoopGroup
import io.netty.channel.socket.nio.NioDatagramChannel
import java.io.File
import java.io.InterruptedIOException
import java.io.RandomAccessFile
import java.net.InetSocketAddress
import java.net.InterfaceAddress

class LogEventBroadcaster(
    address: InetSocketAddress,
    private val file: File
) {
    private val group: EventLoopGroup = NioEventLoopGroup()
    private val bootStrap: Bootstrap = Bootstrap()

    init {
        bootStrap.group(group)
            .channel(NioDatagramChannel::class.java)
            .option(ChannelOption.SO_BROADCAST, true)
            .handler(LogEventEncoder(address))
    }

    public fun run() {
        val ch = bootStrap.bind(0).sync().channel()
        var pointer = 0L
        while (true) {
            val len = file.length()
            if(len < pointer){
                pointer = len
            } else if (len > pointer) {
                val raf = RandomAccessFile(file, "r")
                raf.seek(pointer)
                var line: String? = null
                while (raf.readLine()?.let { line = it } != null) {
                    ch.writeAndFlush(LogEvent(null, file.absolutePath, line!!, -1))
                }
                pointer = raf.filePointer
                raf.close()
            }

            try {
                Thread.sleep(1000)
            } catch (e: InterruptedIOException) {
                Thread.interrupted()
                break
            }

        }
    }

    fun stop() {
        group.shutdownGracefully()
    }
}