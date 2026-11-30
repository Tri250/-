package com.smalljelly.batterydata.data

import android.content.Context

/**
 * 用户手动设置（SharedPreferences 持久化）。
 */
class BatterySettings(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 手动指定的设计容量，未设置时返回 null。 */
    fun manualDesignCapacityMah(): Float? =
        prefs.getFloat(KEY_MANUAL_DESIGN_MAH, 0f).takeIf { it > 0f }

    /** 设置 / 清除（传 null 恢复自动识别）。 */
    fun setManualDesignCapacityMah(mah: Float?) {
        prefs.edit().apply {
            if (mah == null) {
                remove(KEY_MANUAL_DESIGN_MAH)
            } else {
                putFloat(KEY_MANUAL_DESIGN_MAH, mah)
            }
        }.apply()
    }

    /** 顶栏模糊自检：不过滤、不淡出，直接贴内容副本（排查"看不见模糊"用） */
    fun topBlurSelfTest(): Boolean = prefs.getBoolean(KEY_TOP_BLUR_SELF_TEST, false)

    fun setTopBlurSelfTest(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TOP_BLUR_SELF_TEST, enabled).apply()
    }

    /** 更新源：auto / github / gitee，默认自动（两个源都查） */
    fun updateSource(): String = prefs.getString(KEY_UPDATE_SOURCE, "auto") ?: "auto"

    fun setUpdateSource(value: String) {
        prefs.edit().putString(KEY_UPDATE_SOURCE, value).apply()
    }

    /** NexioUI 材质档：soft / liquid / frosted / none，默认柔和 */
    fun materialLevel(): String = prefs.getString(KEY_MATERIAL_LEVEL, "soft") ?: "soft"

    fun setMaterialLevel(value: String) {
        prefs.edit().putString(KEY_MATERIAL_LEVEL, value).apply()
    }

    /** 超级岛 / 流体云：充电时在顶部岛（小米 HyperOS）或流体云胶囊（OPPO ColorOS 16+）显示电量/功率，默认开启（不支持的设备自动 no-op） */
    fun islandEnabled(): Boolean = prefs.getBoolean(KEY_ISLAND_ENABLED, true)

    fun setIslandEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ISLAND_ENABLED, enabled).apply()
    }

    /**
     * 默认在线机型库：仓库托管的 update/battery_models.json（与内置库同格式），
     * 三个镜像按顺序回退——前两个是 GitHub raw 的国内反代（实时），jsDelivr 有 12h 缓存但更稳。
     */
    private val DEFAULT_REMOTE_DB_URLS = listOf(
        "https://ghfast.top/https://raw.githubusercontent.com/Tri250/-/main/update/battery_models.json",
        "https://gh-proxy.com/https://raw.githubusercontent.com/Tri250/-/main/update/battery_models.json",
        "https://cdn.jsdelivr.net/gh/Tri250/-@main/update/battery_models.json",
    )

    /** 自定义在线机型库地址（未设置返回 null，走默认源） */
    fun remoteModelDbUrl(): String? =
        prefs.getString(KEY_REMOTE_MODEL_DB_URL, null)?.takeIf { it.isNotBlank() }

    /** 在线机型库是否被用户停用（只用系统节点 / 内置库 / 手动值） */
    fun isRemoteModelDbDisabled(): Boolean =
        prefs.getBoolean(KEY_REMOTE_MODEL_DB_DISABLED, false)

    /** 实际生效的在线库地址列表：自定义 > 默认源；停用返回空 */
    fun remoteModelDbUrls(): List<String> = when {
        isRemoteModelDbDisabled() -> emptyList()
        remoteModelDbUrl() != null -> listOfNotNull(remoteModelDbUrl())
        else -> DEFAULT_REMOTE_DB_URLS
    }

    fun isUsingDefaultRemoteDb(): Boolean =
        !isRemoteModelDbDisabled() && remoteModelDbUrl() == null

    fun setRemoteModelDbUrl(url: String?) {
        prefs.edit().apply {
            if (url.isNullOrBlank()) {
                remove(KEY_REMOTE_MODEL_DB_URL)
            } else {
                putString(KEY_REMOTE_MODEL_DB_URL, url.trim())
            }
        }.apply()
    }

    fun setRemoteModelDbDisabled(disabled: Boolean) {
        prefs.edit().putBoolean(KEY_REMOTE_MODEL_DB_DISABLED, disabled).apply()
    }

    private companion object {
        const val PREFS_NAME = "battery_settings"
        const val KEY_MANUAL_DESIGN_MAH = "manual_design_capacity_mah"
        const val KEY_TOP_BLUR_SELF_TEST = "top_blur_self_test"
        const val KEY_UPDATE_SOURCE = "update_source"
        const val KEY_MATERIAL_LEVEL = "material_level"
        const val KEY_ISLAND_ENABLED = "island_enabled"
        const val KEY_REMOTE_MODEL_DB_URL = "remote_model_db_url"
        const val KEY_REMOTE_MODEL_DB_DISABLED = "remote_model_db_disabled"
    }
}
