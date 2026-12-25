package com.pbwa.app.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSData
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSMutableURLRequest
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequestReloadIgnoringLocalCacheData
import platform.Foundation.NSURLSession
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataTaskWithRequest
import platform.Foundation.dataUsingEncoding
import platform.Foundation.setHTTPBody
import platform.Foundation.setHTTPMethod
import platform.Foundation.setValue
import kotlin.coroutines.resume

actual val defaultMockServerBaseUrl: String = "http://127.0.0.1:8080"

@OptIn(ExperimentalForeignApi::class)
actual suspend fun httpRequest(
    method: String,
    url: String,
    jsonBody: String?,
    timeoutMs: Int
): HttpResult {
    val nsUrl = NSURL.URLWithString(url)
        ?: return HttpResult(statusCode = 0, body = "", error = "Invalid URL: $url")

    val request = NSMutableURLRequest.requestWithURL(
        URL = nsUrl,
        cachePolicy = NSURLRequestReloadIgnoringLocalCacheData,
        timeoutInterval = timeoutMs / 1000.0
    ).apply {
        setHTTPMethod(method)
        setValue("application/json", forHTTPHeaderField = "Accept")
        if (jsonBody != null) {
            setValue("application/json; charset=UTF-8", forHTTPHeaderField = "Content-Type")
            val bodyData: NSData? = NSString.create(string = jsonBody).dataUsingEncoding(NSUTF8StringEncoding)
            setHTTPBody(bodyData)
        }
    }

    return suspendCancellableCoroutine { cont ->
        val task = NSURLSession.sharedSession.dataTaskWithRequest(request) { data, response, error ->
            if (error != null) {
                cont.resume(
                    HttpResult(
                        statusCode = 0,
                        body = "",
                        error = error.localizedDescription
                    )
                )
                return@dataTaskWithRequest
            }
            val code = (response as? NSHTTPURLResponse)?.statusCode?.toInt() ?: 0
            val text = if (data != null && data.length.toLong() > 0L) {
                NSString.create(data = data, encoding = NSUTF8StringEncoding) as String? ?: ""
            } else {
                ""
            }
            cont.resume(HttpResult(statusCode = code, body = text))
        }
        cont.invokeOnCancellation { task.cancel() }
        task.resume()
    }
}
