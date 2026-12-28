package com.mmmut.wifiautologin.update

import java.io.File

data class UpdateManifest(
    val versionCode: Int,
    val versionName: String,
    val releaseNotes: String,
    val apkUrl: String,
    val sha256: String? = null
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val manifest: UpdateManifest) : UpdateState
    data class Downloading(val manifest: UpdateManifest, val progress: Float?) : UpdateState
    data class ReadyToInstall(val manifest: UpdateManifest, val apkFile: File) : UpdateState
    data class PermissionRequired(val manifest: UpdateManifest, val apkFile: File) : UpdateState
    data class Error(val message: String) : UpdateState
}
