package ru.practice.gametime.data

import android.content.Context
import ru.practice.gametime.domain.Session

/**
 * Сохраняет пройденное приветствие, последний экран и активную сессию.
 * Дата создания 03-12-2026. Автор Вадим Сантьев, ПР-24.102.
 */
internal class Preferences(context: Context) {
    private val values = context.getSharedPreferences("navigation", Context.MODE_PRIVATE)

    /** Пройдено ли приветствие на этой установке. */
    val onboarded: Boolean get() = values.getBoolean("onboarded", false)

    /** Последний открытый экран. */
    var screen: String?
        get() = values.getString("screen", null)
        set(value) { values.edit().putString("screen", value).apply() }

    /** Экран, с которого пользователь открыл юридический документ. */
    var legalBack: String?
        get() = values.getString("legalBack", null)
        set(value) { values.edit().putString("legalBack", value).apply() }

    /** Индекс последней открытой страницы приветствия. */
    var welcomePage: Int
        get() = values.getInt("welcomePage", 0)
        set(value) { values.edit().putInt("welcomePage", value).apply() }

    /** Черновик события для восстановления формы после запуска. */
    var draft: String?
        get() = values.getString("draft", null)
        set(value) { values.edit().putString("draft", value).apply() }

    /** Содержит ключ сессии, если пользователь входил в приложение. */
    var session: Session?
        get() = values.getString("token", null)?.let { Session(it, values.getString("name", "").orEmpty()) }
        set(value) {
            values.edit().putString("token", value?.token).putString("name", value?.name).apply()
        }

    /** Помечает приветствие пройденным и открывает регистрацию. */
    fun finishOnboarding() {
        values.edit().putBoolean("onboarded", true).putString("screen", "REGISTER").apply()
    }
}
