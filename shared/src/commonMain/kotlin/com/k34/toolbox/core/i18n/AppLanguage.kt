package com.k34.toolbox.core.i18n

enum class AppLanguage {
    ES, EN;

    companion object {
        fun fromCode(code: String?): AppLanguage = if (code.equals("en", ignoreCase = true)) EN else ES
    }
}
