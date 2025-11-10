package com.aritxonly.hydroaccount.data.web

import java.io.File

class WebUtils : IWebUtils {

    override fun uploadBackupFile(file: File): Boolean {
        // TODO 使用 OkHttp 或 Ktor 调 WebDAV
        throw NotImplementedError("uploadBackupFile not implemented")
    }

    override fun downloadBackupFile(targetFile: File): Boolean {
        // TODO 从 WebDAV 下载到 targetFile
        throw NotImplementedError("downloadBackupFile not implemented")
    }

    override fun pingWebDav(
        serverUrl: String,
        username: String,
        encryptedPassword: String
    ): Boolean {
        // TODO 发送一个基本请求验证连通性
        throw NotImplementedError("pingWebDav not implemented")
    }
}