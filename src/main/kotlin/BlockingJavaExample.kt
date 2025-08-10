package org.example

import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket

class BlockingJavaExample {
    fun network() {
        val portNumber = 1992
        val serverSocket: ServerSocket = ServerSocket(portNumber)
        val clientSocket: Socket = serverSocket.accept() // blocking
        val bufferedIn: BufferedReader = BufferedReader(InputStreamReader(clientSocket.getInputStream()))
        val out: PrintWriter = PrintWriter(clientSocket.getOutputStream(), true)
        var request: String = ""
        var response: String
        while (bufferedIn.readLine()?.let { request = it } != null) {
            if ("Done" == request) {
                break
            }

            response = processRequest(request)
        }
    }

    private fun processRequest(request: String): String {
        return ""
    }
}