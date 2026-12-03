package ru.practice.gametime.domain

import java.time.LocalDateTime

/**
 * Профиль и ключ активной сессии.
 * Дата создания 03-12-2026. Автор Вадим Сантьев, ПР-24.102.
 */
internal data class Session(val token: String, val name: String)

/**
 * Данные нового игрового события.
 * Дата создания 03-12-2026. Автор Вадим Сантьев, ПР-24.102.
 */
internal data class GameDraft(
    val title: String,
    val category: String,
    val prize: String,
    val from: LocalDateTime,
    val until: LocalDateTime,
    val description: String,
    val reminder: Boolean,
)

/**
 * Операции приложения, которым требуется сервер.
 * Дата создания 03-12-2026. Автор Вадим Сантьев, ПР-24.102.
 */
internal interface GameRepository {
    /** Регистрирует пользователя и возвращает открытую сессию. */
    suspend fun register(name: String, username: String, phone: String, email: String, password: String): Session

    /** Открывает сессию по электронной почте и паролю. */
    suspend fun login(email: String, password: String): Session

    /** Сохраняет событие для пользователя с указанным ключом и возвращает его ID. */
    suspend fun publish(token: String, draft: GameDraft): Long
}

internal fun isValidEmail(email: String): Boolean =
    email.matches(Regex("[a-z0-9]+@[a-z0-9]+\\.ru"))
