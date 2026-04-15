package com.newsbrief.util

import java.net.InetAddress
import java.net.URI

object UrlValidator {
    fun validate(url: String) {
        resolveAndValidate(url)
    }

    fun resolveAndValidate(url: String): InetAddress {
        val uri = URI(url)
        require(uri.scheme in listOf("http", "https")) { "Only http/https URLs allowed" }
        val host = uri.host ?: throw IllegalArgumentException("URL must have a host")
        val addr = InetAddress.getByName(host)
        require(!addr.isLoopbackAddress && !addr.isLinkLocalAddress && !addr.isSiteLocalAddress) {
            "URLs pointing to private/local addresses are not allowed"
        }
        return addr
    }
}
