package ru.practice.gametime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.practice.gametime.data.Preferences
import ru.practice.gametime.data.RestGameRepository
import ru.practice.gametime.presentation.GameTimeApp

/**
 * Создаёт зависимости и запускает приложение GaameTime.
 * Дата создания 03-12-2026. Автор Вадим Сантьев, ПР-24.102.
 */
class MainActivity : ComponentActivity() {
    /** Подключает интерфейс и восстанавливает состояние Activity из savedInstanceState. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferences = Preferences(this)
        val repository = RestGameRepository(BuildConfig.API_BASE_URL)
        setContent { GameTimeApp(preferences, repository) }
    }
}
