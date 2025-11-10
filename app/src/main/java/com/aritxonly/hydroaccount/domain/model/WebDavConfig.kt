package com.aritxonly.hydroaccount.domain.model

import java.time.LocalDateTime
import java.time.LocalTime

/**
 * WebDAV 备份配置。
 * 实际密码加密/解密由基础设施层实现。
 */
class WebDavConfig(
    private var serverUrl: String,
    private var username: String,
    private var passwordEnc: String,
    private var autoBackupEnabled: Boolean,
    private var dailyTime: LocalTime,
    private var lastTestOkAt: LocalDateTime? = null
) {

    fun setConfig(
        url: String,
        username: String,
        passwordPlain: String
    ) {
        // TODO: 对 passwordPlain 做加密后赋值给 passwordEnc
        this.serverUrl = url
        this.username = username
        this.passwordEnc = encryptPassword(passwordPlain)
    }

    fun testConnection(): Boolean {
        // TODO: 尝试连接 WebDAV，更新 lastTestOkAt
        throw NotImplementedError("testConnection() not implemented yet")
    }

    fun isAutoBackupEnabled(): Boolean = autoBackupEnabled

    fun setAutoBackupEnabled(enabled: Boolean) {
        autoBackupEnabled = enabled
    }

    fun getDailyTime(): LocalTime = dailyTime

    fun setDailyTime(time: LocalTime) {
        dailyTime = time
    }

    fun getServerUrl(): String = serverUrl

    fun getUsername(): String = username

    fun getEncryptedPassword(): String = passwordEnc

    fun getLastTestOkAt(): LocalDateTime? = lastTestOkAt

    private fun encryptPassword(plain: String): String {
        // TODO: 替换成真正的加密实现
        return plain.reversed()
    }
}