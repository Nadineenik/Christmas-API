# Christmas API Explorer 🎄

![Christmas API Explorer](docs/screenshots/banner.png)

**Day 21** — компактный Android-клиент для тестирования HTTP API на **Kotlin** и **Jetpack Compose (Material 3)**. Поддерживает реальные запросы, подсветку JSON, честные состояния загрузки и ошибок, локальную историю и готовую подборку праздничных эндпоинтов без API-ключей.

---

## ✨ Возможности

- **Конструктор запросов:**
  - Методы `GET`, `POST`, `PUT`, `PATCH`, `DELETE`.
  - Редактор заголовков (добавление, редактирование, включение/выключение, удаление).
  - Редактор JSON-тела с живой проверкой синтаксиса, статистикой и кнопками **Формат** / **Сжать**.
  - Автоматическая генерация и копирование команды **cURL**.
- **Инспектор ответа:**
  - Телеметрия: HTTP-статус, время выполнения (`мс` / `с`), размер (`Б` / `КБ` / `МБ`), тип контента и протокол.
  - Вкладки **JSON**, **Raw** и **Headers**.
  - Подсветка синтаксиса (`JetBrains Mono`) с номерами строк, поиском по тексту с подсчётом совпадений, переносом строк и копированием.
  - Защита от зависаний на больших ответах (лимит предпросмотра `512 КБ`, отображение до `1200` строк).
- **Состояния загрузки и ошибок:**
  - **Idle** — стартовый экран с быстрыми кнопками запуска.
  - **Loading** — анимированный скелетон, живой таймер прошедшего времени и реальная кнопка **Отмена** (через `Call.cancel()` в OkHttp).
  - **Error** — диагностика по типу (`HTTP 4xx/5xx`, `DNS`, тайм-аут, `TLS`, сеть, некорректный URL), подсказка и кнопка **Повторить**. Для HTTP-ошибок по-прежнему доступно тело и заголовки ответа.
- **Локальная история (Room):**
  - Автоматическое сохранение последних 100 запросов.
  - Поиск по URL и методу, фильтр **Только избранное**, закладки, удаление отдельных записей и очистка обычной истории с сохранением избранного.
- **Оформление и адаптивность:**
  - Тёмная (*Evergreen Midnight*) и светлая (*Frosted Parchment*) зимние темы с сохранением выбора в **DataStore**.
  - Поддержка `edge-to-edge`, локальные шрифты (`Space Grotesk`, `Inter`, `JetBrains Mono`).
  - Адаптивная навигация: `NavigationBar` на телефонах и `NavigationRail` + двухколоночный экран **Запрос** на широких экранах (`>= 700.dp`).

---

## 🌐 Встроенные открытые API (без ключей)

| Пресет | Метод | Описание |
| --- | --- | --- |
| Праздники США 2026 | `GET` | `date.nager.at/api/v3/PublicHolidays/2026/US` |
| Ближайшие праздники (DE) | `GET` | `date.nager.at/api/v3/NextPublicHolidays/DE` |
| Праздники мира за 7 дней | `GET` | `date.nager.at/api/v3/NextPublicHolidaysWorldwide` |
| Погода в Рованиеми (Лапландия) | `GET` | `api.open-meteo.com` — температура, снег, ветер |
| Погода в Тромсё (Арктика) | `GET` | `api.open-meteo.com` — прогноз на 3 дня |
| Рождественские шутки | `GET` | `v2.jokeapi.dev/joke/Christmas?safe-mode&amount=2` |
| Запись #21 | `GET` | `jsonplaceholder.typicode.com/todos/21` |
| Отправить письмо Санте | `POST` | `jsonplaceholder.typicode.com/posts` (`201 Created`) |
| Проверка HTTP 404 | `GET` | `jsonplaceholder.typicode.com/posts/999999` |
| Проверка ошибки сети (DNS) | `GET` | `no-such-host.christmas-explorer.invalid/gift` |

---

## 🏗 Архитектура

Пакет приложения: `com.nadinee.christmasapi`

```text
app/src/main/java/com/nadinee/christmasapi/
├── MainActivity.kt                  # Edge-to-edge, адаптивная навигация (Bar / Rail)
├── core/                            # Чистый Kotlin без Android-зависимостей (KMP-ready)
│   ├── model/ApiModels.kt           # Модели запросов, ответов, пресетов и RequestUiState
│   ├── json/JsonProcessor.kt        # Рекурсивный парсер, форматтер, минификатор и токенизатор JSON
│   ├── preset/ChristmasPresets.kt   # Подборка открытых API и быстрых чипов
│   └── util/ApiHelpers.kt           # UrlValidator, CurlBuilder, форматтеры
├── data/
│   ├── local/                       # Room (RequestHistoryEntity, Dao, Database) + DataStore (ThemePreferences)
│   ├── remote/OkHttpApiClient.kt    # Отменяемый OkHttp-клиент с замером времени и классификацией ошибок
│   └── repository/ApiExplorerRepository.kt
└── ui/
    ├── state/MainViewModel.kt       # StateFlow, запуск/отмена запросов, история и настройки
    ├── screens/                     # ExplorerScreen, PresetsScreen, HistoryScreen
    ├── components/                  # ApiBadges, JsonViewer, RequestEditors, ResponseStateViews
    └── theme/                       # Color, Type, Theme (Material 3 + токены подсветки JSON)
```

Слой `core/` не содержит импортов Android SDK и готов к выносу в `commonMain` при переходе на Kotlin Multiplatform.

---

## 🛠 Стек

- **Kotlin** + **Coroutines / Flow**
- **Jetpack Compose** + **Material 3**
- **OkHttp** — HTTP-запросы с отменой и диагностикой ошибок
- **Room (KSP)** — локальный журнал запросов и избранное
- **DataStore Preferences** — тёмная/светлая тема и перенос строк в JSON
- **Локальные шрифты (`res/font/`):** `space_grotesk.ttf`, `inter.ttf`, `jetbrains_mono.ttf`
- **Тесты:** JUnit 4 + Robolectric (`CoreLogicUnitTest`, `ExampleRobolectricTest`)

---

## 🚀 Запуск локально

### Разрешения
В `app/src/main/AndroidManifest.xml` используются только обычные install-time разрешения:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### Команды
```bash
# Сборка debug APK
./gradlew :app:assembleDebug

# Запуск unit-тестов ядра
./gradlew :app:testDebugUnitTest --tests com.nadinee.christmasapi.CoreLogicUnitTest
```

### Примечание по версиям Android Studio / Gradle
Облачная сборка проекта использует `AGP 9.1.1`, `Gradle 9.3.1`, `Kotlin 2.4.21` и `compileSdk = 37`.  
При открытии в **Android Studio Narwhal 3 (2025.1.3)** сохраните совместимый локальный стек:
- `Gradle 8.13`, `AGP 8.13.2`, `compileSdk = 36`
- `Kotlin 2.0.21`, `KSP 2.0.21-1.0.28`
- `core-ktx 1.16.0`, `lifecycle-* 2.8.7`, `activity-compose 1.10.1`, `compose-bom 2024.09.00`
- `room 2.7.0`, `datastore-preferences 1.1.7`, `okhttp 4.10.0`, `kotlinx-coroutines 1.10.2`

При переносе исходников в другой проект не забудьте скопировать папки `app/src/main/res/font/` и `app/src/main/res/drawable/` (баннер `img_winter_header_*.jpg` и ресурсы иконки).

---

## 📱 Скриншоты

| Готово к отправке | Ответ 200 OK (JSON) | Подборка API | История (Room) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/screen_idle.png" alt="Экран Запрос — ожидание" width="210" /> | <img src="docs/screenshots/screen_json_response.png" alt="Экран Запрос — JSON 200 OK" width="210" /> | <img src="docs/screenshots/screen_presets.png" alt="Экран Подборка API" width="210" /> | <img src="docs/screenshots/screen_history.png" alt="Экран История запросов" width="210" /> |

## 📄 Ресурсы

- Адаптивная иконка: `res/drawable/ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `res/mipmap-*/ic_launcher*.png`
- Баннер главного экрана: `res/drawable/img_winter_header_1797859963004.jpg`
- Тесты ядра (`JSON`, токенизатор, валидатор URL, `cURL`): `app/src/test/java/com/nadinee/christmasapi/CoreLogicUnitTest.kt`
