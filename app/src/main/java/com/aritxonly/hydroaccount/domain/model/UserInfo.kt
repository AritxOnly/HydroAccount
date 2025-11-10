package com.aritxonly.hydroaccount.domain.model

import android.net.Uri
import java.time.OffsetDateTime
import java.util.UUID

data class UserInfo(
    val id: UUID,
    val nickname: String,
    val avatarUri: Uri?,
    val updatedAt: OffsetDateTime
)