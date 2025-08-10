package org.example

import io.netty.channel.ChannelFutureListener
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.DefaultFileRegion
import io.netty.channel.SimpleChannelInboundHandler
import io.netty.handler.codec.http.DefaultHttpResponse
import io.netty.handler.codec.http.FullHttpRequest
import io.netty.handler.codec.http.HttpHeaderNames
import io.netty.handler.codec.http.HttpHeaderValues
import io.netty.handler.codec.http.HttpHeaders
import io.netty.handler.codec.http.HttpResponseStatus
import io.netty.handler.codec.http.HttpUtil
import io.netty.handler.codec.http.HttpVersion
import io.netty.handler.codec.http.LastHttpContent
import io.netty.handler.ssl.SslHandler
import io.netty.handler.stream.ChunkedNioFile
import java.io.File
import java.io.RandomAccessFile

class HttpRequestHandler(
    private val wsUri: String,
) : SimpleChannelInboundHandler<FullHttpRequest>() {

    companion object {
        val INDEX: File
        val location = HttpRequestHandler.javaClass
            .protectionDomain.codeSource.location

        init {
            var path = "${location.toURI()}index.html"
            path = if (!path.contains("file:")) path
            else path.substring(5)

            INDEX = File(path)
        }

        private fun send100Continue(ctx: ChannelHandlerContext){
            val response = DefaultHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.CONTINUE)
            ctx.writeAndFlush(response)
        }

    }

    override fun channelRead0(ctx: ChannelHandlerContext, request: FullHttpRequest) {
        if (wsUri == request.uri.lowercase()) {
            ctx.fireChannelRead(request.retain())
        } else {
            if (HttpUtil.is100ContinueExpected(request)) {
                send100Continue(ctx)
            }

            val file = RandomAccessFile(INDEX, "r")
            val response = DefaultHttpResponse(request.protocolVersion(), HttpResponseStatus.OK).also {
                it.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; charset=UTF-8")
            }
            val keepAlive = HttpUtil.isKeepAlive(request)
            if (keepAlive) {
                response.headers().set(HttpHeaderNames.CONTENT_LENGTH, file.length())
                response.headers().set(HttpHeaderNames.CONNECTION, HttpHeaderValues.KEEP_ALIVE)
            }

            ctx.write(response)
            if (ctx.pipeline().get(SslHandler::class.java) == null) {
                ctx.write(DefaultFileRegion(file.channel, 0, file.length()))
            } else {
                ctx.write(ChunkedNioFile(file.channel))
            }

            val future = ctx.writeAndFlush(LastHttpContent.EMPTY_LAST_CONTENT)
            if (!keepAlive) {
                future.addListener(ChannelFutureListener.CLOSE_ON_FAILURE)
            }
        }
    }

    override fun exceptionCaught(ctx: ChannelHandlerContext, cause: Throwable) {
        cause.printStackTrace()
        ctx.close()
    }
}