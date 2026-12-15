package com.example.util

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket

class LocalApkHttpServer(private val context: Context) {
    private var serverSocket: ServerSocket? = null
    private var serverJob: Job? = null

    val isRunning: Boolean get() = serverSocket?.isClosed == false

    fun getLocalIpAddress(): String {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            val candidates = interfaces
                .filter { it.isUp && !it.isLoopback }
                .flatMap { it.inetAddresses.toList() }
                .filterIsInstance<Inet4Address>()
                .filter { !it.isLoopbackAddress }
            val siteLocal = candidates.firstOrNull { it.isSiteLocalAddress }
            (siteLocal ?: candidates.firstOrNull())?.hostAddress ?: "127.0.0.1"
        } catch (_: Exception) {
            "127.0.0.1"
        }
    }

    suspend fun start(scope: CoroutineScope): Result<String> = withContext(Dispatchers.IO) {
        try {
            stop()
            val path = context.applicationInfo?.sourceDir
                ?: return@withContext Result.failure(IllegalStateException("APK source not found"))
            val apkFile = File(path)
            if (!apkFile.exists()) {
                return@withContext Result.failure(IllegalStateException("APK file unavailable on device"))
            }

            val socket = try {
                ServerSocket(8765)
            } catch (_: Exception) {
                ServerSocket(0)
            }
            serverSocket = socket
            val port = socket.localPort
            val ip = getLocalIpAddress()
            val downloadUrl = "http://$ip:$port/KatiharFood-v1.0.apk"

            serverJob = scope.launch(Dispatchers.IO) {
                while (isActive && !socket.isClosed) {
                    try {
                        val client = socket.accept()
                        launch(Dispatchers.IO) { handleClient(client, apkFile) }
                    } catch (_: Exception) {
                        break
                    }
                }
            }
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun handleClient(client: Socket, apkFile: File) {
        client.use { socket ->
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val requestLine = reader.readLine() ?: return
            val path = requestLine.split(" ").getOrNull(1) ?: "/"
            val out = socket.getOutputStream()

            if (path.startsWith("/KatiharFood")) {
                val length = apkFile.length()
                val headers = buildString {
                    append("HTTP/1.1 200 OK\r\n")
                    append("Content-Type: application/vnd.android.package-archive\r\n")
                    append("Content-Disposition: attachment; filename=\"KatiharFood-v1.0.apk\"\r\n")
                    append("Content-Length: $length\r\n")
                    append("Connection: close\r\n\r\n")
                }
                out.write(headers.toByteArray(Charsets.UTF_8))
                apkFile.inputStream().use { input ->
                    input.copyTo(out)
                }
                out.flush()
            } else {
                val html = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                      <meta name="viewport" content="width=device-width, initial-scale=1"/>
                      <title>Download Katihar Food APK</title>
                      <style>
                        body{font-family:sans-serif;background:#FFF8F5;color:#1C1917;text-align:center;padding:40px 20px;}
                        .card{max-width:420px;margin:auto;background:#fff;border-radius:20px;padding:28px;box-shadow:0 6px 24px rgba(0,0,0,.08);}
                        h1{color:#E23744;margin-bottom:8px;}
                        .btn{display:inline-block;margin-top:20px;padding:14px 26px;background:#E23744;color:#fff;text-decoration:none;border-radius:12px;font-weight:700;}
                      </style>
                    </head>
                    <body>
                      <div class="card">
                        <h1>KATIHAR FOOD</h1>
                        <p>Tap below to download and install Katihar Food v1.0 on your Android device.</p>
                        <a class="btn" href="/KatiharFood-v1.0.apk">Download APK</a>
                      </div>
                    </body>
                    </html>
                """.trimIndent().toByteArray(Charsets.UTF_8)
                val headers = buildString {
                    append("HTTP/1.1 200 OK\r\n")
                    append("Content-Type: text/html; charset=utf-8\r\n")
                    append("Content-Length: ${html.size}\r\n")
                    append("Connection: close\r\n\r\n")
                }
                out.write(headers.toByteArray(Charsets.UTF_8))
                out.write(html)
                out.flush()
            }
        }
    }

    fun stop() {
        serverJob?.cancel()
        serverJob = null
        try {
            serverSocket?.close()
        } catch (_: Exception) {
        }
        serverSocket = null
    }
}
