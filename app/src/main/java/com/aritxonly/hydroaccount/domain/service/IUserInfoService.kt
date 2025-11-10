package com.aritxonly.hydroaccount.domain.service

import android.net.Uri
import com.aritxonly.hydroaccount.domain.model.UserInfo
import java.io.File

/**
 * 用户信息相关的领域服务接口。
 * 具体实现可以基于本地存储 / 远端接口 / WebDAV 等。
 */
interface IUserInfoService {

    fun getUserInfo(): UserInfo

    fun updateNickname(nickname: String): UserInfo

    /**
     * 上传头像文件，返回新的头像 Uri。
     */
    fun uploadAvatar(image: File): Uri

    /**
     * 获取当前头像 Uri（可能为 null）。
     */
    fun getAvatarUri(): Uri?
}