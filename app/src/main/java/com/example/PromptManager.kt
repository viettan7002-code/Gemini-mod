package com.example

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class AppVisualTheme(val storageKey: String) {
    CEMENT_ORANGE("cement_orange"),
    COSMIC_GLASS("cosmic_glass"),
    GOOGLE_ORIGINAL("google_original");

    companion object {
        fun fromKey(key: String?): AppVisualTheme {
            return entries.firstOrNull { it.storageKey == key } ?: CEMENT_ORANGE
        }
    }
}

enum class AppAliasOption(
    val storageKey: String,
    val componentClassName: String
) {
    CEMENT_ORANGE("cement", "com.example.alias.CamXiMangAlias"),
    COSMIC_GLASS("cosmic", "com.example.alias.KinhVuTruAlias"),
    MINIMAL("minimal", "com.example.alias.ToiGianAlias");

    companion object {
        fun fromKey(key: String?): AppAliasOption {
            return entries.firstOrNull { it.storageKey == key } ?: CEMENT_ORANGE
        }
    }
}

data class PromptTemplate(
    val id: String,
    val title: String,
    val content: String,
    val isCustom: Boolean = false
)

class PromptManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getPrompts(): List<PromptTemplate> {
        val defaults = defaultPrompts()
        val rawCustom = prefs.getString(KEY_CUSTOM_PROMPTS, null) ?: return defaults
        val customList = mutableListOf<PromptTemplate>()
        try {
            val array = JSONArray(rawCustom)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id", UUID.randomUUID().toString())
                val title = obj.optString("title", "").trim()
                val content = obj.optString("content", "").trim()
                if (title.isNotEmpty() && content.isNotEmpty()) {
                    customList.add(
                        PromptTemplate(
                            id = id,
                            title = title,
                            content = content,
                            isCustom = true
                        )
                    )
                }
            }
        } catch (_: Exception) {
            return defaults
        }
        return defaults + customList
    }

    fun addCustomPrompt(title: String, content: String): List<PromptTemplate> {
        val cleanTitle = title.trim()
        val cleanContent = content.trim()
        if (cleanTitle.isEmpty() || cleanContent.isEmpty()) {
            return getPrompts()
        }
        val existingCustom = getPrompts().filter { it.isCustom }.toMutableList()
        existingCustom.add(
            PromptTemplate(
                id = UUID.randomUUID().toString(),
                title = cleanTitle,
                content = cleanContent,
                isCustom = true
            )
        )
        saveCustomPrompts(existingCustom)
        return getPrompts()
    }

    fun deleteCustomPrompt(id: String): List<PromptTemplate> {
        val remaining = getPrompts().filter { it.isCustom && it.id != id }
        saveCustomPrompts(remaining)
        return getPrompts()
    }

    private fun saveCustomPrompts(customPrompts: List<PromptTemplate>) {
        val array = JSONArray()
        customPrompts.forEach { prompt ->
            val obj = JSONObject()
                .put("id", prompt.id)
                .put("title", prompt.title)
                .put("content", prompt.content)
            array.put(obj)
        }
        prefs.edit().putString(KEY_CUSTOM_PROMPTS, array.toString()).apply()
    }

    fun getSelectedTheme(): AppVisualTheme {
        return AppVisualTheme.fromKey(prefs.getString(KEY_VISUAL_THEME, AppVisualTheme.CEMENT_ORANGE.storageKey))
    }

    fun setSelectedTheme(theme: AppVisualTheme) {
        prefs.edit().putString(KEY_VISUAL_THEME, theme.storageKey).apply()
    }

    fun getChatOpacity(): Float {
        return prefs.getFloat(KEY_CHAT_OPACITY, DEFAULT_CHAT_OPACITY).coerceIn(MIN_OPACITY, MAX_OPACITY)
    }

    fun setChatOpacity(opacity: Float) {
        prefs.edit().putFloat(KEY_CHAT_OPACITY, opacity.coerceIn(MIN_OPACITY, MAX_OPACITY)).apply()
    }

    fun getOrbPosition(): Pair<Float, Float> {
        val x = prefs.getFloat(KEY_ORB_X_FRACTION, DEFAULT_ORB_X).coerceIn(0f, 1f)
        val y = prefs.getFloat(KEY_ORB_Y_FRACTION, DEFAULT_ORB_Y).coerceIn(0f, 1f)
        return x to y
    }

    fun saveOrbPosition(xFraction: Float, yFraction: Float) {
        prefs.edit()
            .putFloat(KEY_ORB_X_FRACTION, xFraction.coerceIn(0f, 1f))
            .putFloat(KEY_ORB_Y_FRACTION, yFraction.coerceIn(0f, 1f))
            .apply()
    }

    fun getSelectedAlias(): AppAliasOption {
        return AppAliasOption.fromKey(prefs.getString(KEY_APP_ALIAS, AppAliasOption.CEMENT_ORANGE.storageKey))
    }

    fun setSelectedAlias(alias: AppAliasOption) {
        prefs.edit().putString(KEY_APP_ALIAS, alias.storageKey).apply()
    }

    private fun defaultPrompts(): List<PromptTemplate> = listOf(
        PromptTemplate(
            id = "default_summarize_vi",
            title = "Tóm tắt & dịch sang tiếng Việt",
            content = "Hãy tóm tắt ngắn gọn các ý chính và dịch toàn bộ nội dung sau sang tiếng Việt tự nhiên, mạch lạc, dễ hiểu:\n\n",
            isCustom = false
        ),
        PromptTemplate(
            id = "default_image_analysis",
            title = "Phân tích ảnh kỹ thuật chi tiết",
            content = "Hãy phân tích chi tiết bức ảnh này theo góc độ kỹ thuật: mô tả bố cục, vật thể, văn bản/số liệu xuất hiện, lỗi cần lưu ý và đề xuất phương án xử lý bằng tiếng Việt.",
            isCustom = false
        ),
        PromptTemplate(
            id = "default_clean_code",
            title = "Viết code sạch & tối ưu",
            content = "Hãy đóng vai kỹ sư phần mềm cao cấp, viết lại đoạn mã sau theo hướng sạch sẽ, dễ bảo trì, tối ưu hiệu năng và giải thích rõ từng điểm cải tiến bằng tiếng Việt:\n\n",
            isCustom = false
        ),
        PromptTemplate(
            id = "default_polish_vi",
            title = "Chỉnh văn phong chuyên nghiệp",
            content = "Hãy hiệu đính và viết lại đoạn văn sau bằng tiếng Việt trang trọng, rõ ràng, súc tích và thuyết phục hơn:\n\n",
            isCustom = false
        ),
        PromptTemplate(
            id = "default_explain_simple",
            title = "Giải thích dễ hiểu có ví dụ",
            content = "Hãy giải thích khái niệm sau thật dễ hiểu bằng tiếng Việt, kèm ví dụ thực tế sinh động và tóm tắt trong 3 gạch đầu dòng:\n\n",
            isCustom = false
        )
    )

    companion object {
        private const val PREFS_NAME = "tro_ly_kinh_preferences"
        private const val KEY_CUSTOM_PROMPTS = "custom_prompts_json"
        private const val KEY_VISUAL_THEME = "visual_theme_mode"
        private const val KEY_CHAT_OPACITY = "chat_surface_opacity"
        private const val KEY_ORB_X_FRACTION = "orb_x_fraction"
        private const val KEY_ORB_Y_FRACTION = "orb_y_fraction"
        private const val KEY_APP_ALIAS = "active_app_alias"

        const val MIN_OPACITY = 0.50f
        const val MAX_OPACITY = 0.95f
        private const val DEFAULT_CHAT_OPACITY = 0.80f
        private const val DEFAULT_ORB_X = 0.94f
        private const val DEFAULT_ORB_Y = 0.68f
    }
}
