package org.example

import java.net.InetSocketAddress

class LogEvent(
    val source: InetSocketAddress?,
    val logfile: String,
    val msg: String,
    val receivedTimestamp: Long
) {

    companion object {
        const val SEPARATOR: Int = ':'.code
    }

    constructor(
        logfile: String,
        msg: String
    ): this(null, logfile, msg, -1)
}