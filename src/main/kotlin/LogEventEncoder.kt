package org.example

import io.netty.channel.ChannelHandlerContext
import io.netty.channel.socket.DatagramPacket
import io.netty.handler.codec.MessageToMessageEncoder
import io.netty.util.CharsetUtil
import java.net.InetSocketAddress

class LogEventEncoder(
    private val remoteAddress: InetSocketAddress
) : MessageToMessageEncoder<LogEvent>() {

    override fun encode(
        ctxt: ChannelHandlerContext,
        event: LogEvent,
        out: MutableList<Any>) {
        val file: ByteArray = event.logfile.toByteArray(CharsetUtil.UTF_8)
        val msg = event.msg.toByteArray(CharsetUtil.UTF_8)
        val buf = ctxt.alloc().buffer(file.size + msg.size + 1)

        buf.writeBytes(file)
        buf.writeByte(LogEvent.SEPARATOR)
        buf.writeBytes(msg)
        out.add(DatagramPacket(buf, remoteAddress))
    }
}