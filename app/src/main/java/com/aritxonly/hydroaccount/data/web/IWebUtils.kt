package com.aritxonly.hydroaccount.data.web

import java.io.File

/**
 * 对 HTTP/WebDAV 的抽象。
 */
interface IWebUtils {

    fun uploadBackupFile(file: File): Boolean

    fun downloadBackupFile(targetFile: File): Boolean

    fun pingWebDav(serverUrl: String, username: String, encryptedPassword: String): Boolean
}