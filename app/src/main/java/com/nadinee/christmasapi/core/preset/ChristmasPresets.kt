package com.nadinee.christmasapi.core.preset

import com.nadinee.christmasapi.core.model.HttpMethod
import com.nadinee.christmasapi.core.model.PresetCategory
import com.nadinee.christmasapi.core.model.PresetEndpoint

object ChristmasPresets {
    val all: List<PresetEndpoint> = listOf(
        PresetEndpoint(
            id = "holidays_us_2026",
            shortTitle = "Праздники US",
            title = "Праздники США 2026",
            subtitle = "Официальные выходные Nager.Date с Рождеством и Новым годом",
            category = PresetCategory.HOLIDAYS,
            method = HttpMethod.GET,
            url = "https://date.nager.at/api/v3/PublicHolidays/2026/US",
            badge = "JSON • Массив"
        ),
        PresetEndpoint(
            id = "holidays_next_de",
            shortTitle = "Ближайшие DE",
            title = "Ближайшие праздники (DE)",
            subtitle = "Следующие государственные праздники Германии в реальном времени",
            category = PresetCategory.HOLIDAYS,
            method = HttpMethod.GET,
            url = "https://date.nager.at/api/v3/NextPublicHolidays/DE",
            badge = "Live • Nager"
        ),
        PresetEndpoint(
            id = "holidays_world",
            shortTitle = "Весь мир 7д",
            title = "Праздники мира за 7 дней",
            subtitle = "Глобальный календарь праздников на ближайшую неделю",
            category = PresetCategory.HOLIDAYS,
            method = HttpMethod.GET,
            url = "https://date.nager.at/api/v3/NextPublicHolidaysWorldwide",
            badge = "Worldwide"
        ),
        PresetEndpoint(
            id = "lapland_weather",
            shortTitle = "Лапландия",
            title = "Погода в Рованиеми",
            subtitle = "Текущая температура, снег и ветер в деревне Санты (Open-Meteo)",
            category = PresetCategory.WINTER,
            method = HttpMethod.GET,
            url = "https://api.open-meteo.com/v1/forecast?latitude=66.5039&longitude=25.7294&current=temperature_2m,wind_speed_10m,snowfall&timezone=auto",
            badge = "Live • Метео"
        ),
        PresetEndpoint(
            id = "nordic_tromso",
            shortTitle = "Тромсё",
            title = "Погода в Тромсё (Арктика)",
            subtitle = "Северное сияние и арктический прогноз на 3 дня",
            category = PresetCategory.WINTER,
            method = HttpMethod.GET,
            url = "https://api.open-meteo.com/v1/forecast?latitude=69.6492&longitude=18.9553&daily=temperature_2m_max,temperature_2m_min,snowfall_sum&forecast_days=3&timezone=auto",
            badge = "Прогноз 3д"
        ),
        PresetEndpoint(
            id = "christmas_jokes",
            shortTitle = "Шутки",
            title = "Рождественские шутки",
            subtitle = "Подборка безопасных праздничных шуток от JokeAPI v2",
            category = PresetCategory.FUN,
            method = HttpMethod.GET,
            url = "https://v2.jokeapi.dev/joke/Christmas?safe-mode&amount=2",
            badge = "JokeAPI v2"
        ),
        PresetEndpoint(
            id = "day21_todo",
            shortTitle = "Day 21 Todo",
            title = "Запись #21 (JSONPlaceholder)",
            subtitle = "Компактный JSON-объект для быстрой проверки подсветки",
            category = PresetCategory.DEBUG,
            method = HttpMethod.GET,
            url = "https://jsonplaceholder.typicode.com/todos/21",
            badge = "200 OK"
        ),
        PresetEndpoint(
            id = "post_wishlist",
            shortTitle = "POST тест",
            title = "Отправить письмо Санте (POST)",
            subtitle = "Реальный POST-запрос с JSON-телом и ответом 201 Created",
            category = PresetCategory.DEBUG,
            method = HttpMethod.POST,
            url = "https://jsonplaceholder.typicode.com/posts",
            headers = listOf(
                "Accept" to "application/json",
                "Content-Type" to "application/json"
            ),
            body = """{
  "day": 21,
  "sender": "Kotlin Dev",
  "wish": "Zero crashes and fast builds",
  "priority": "high"
}""",
            badge = "201 Created"
        ),
        PresetEndpoint(
            id = "error_404",
            shortTitle = "Тест 404",
            title = "Проверка HTTP 404 Not Found",
            subtitle = "Реальный ответ сервера с ошибкой клиента для теста UI",
            category = PresetCategory.DEBUG,
            method = HttpMethod.GET,
            url = "https://jsonplaceholder.typicode.com/posts/999999",
            badge = "404 Error"
        ),
        PresetEndpoint(
            id = "error_dns",
            shortTitle = "Тест DNS",
            title = "Проверка ошибки сети (DNS)",
            subtitle = "Несуществующий хост для проверки состояния сбоя соединения",
            category = PresetCategory.DEBUG,
            method = HttpMethod.GET,
            url = "https://no-such-host.christmas-explorer.invalid/gift",
            badge = "Network Error"
        )
    )

    val quickChips: List<PresetEndpoint> = listOf(
        all.first { it.id == "lapland_weather" },
        all.first { it.id == "holidays_us_2026" },
        all.first { it.id == "christmas_jokes" },
        all.first { it.id == "post_wishlist" },
        all.first { it.id == "error_404" },
        all.first { it.id == "error_dns" }
    )
}
