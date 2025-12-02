# RON Game Catalog - Android App

Android-приложение для каталога игр RON на Java с MVVM архитектурой.

## Требования

- Android Studio Arctic Fox или новее
- JDK 8+
- Android SDK (API 21+)
- Запущенный Backend сервер (Node.js + PostgreSQL)

## Структура проекта

```
app/
├── src/main/
│   ├── java/com/ron/gamecatalog/
│   │   ├── data/
│   │   │   ├── model/          # Модели данных
│   │   │   │   ├── Game.java
│   │   │   │   ├── User.java
│   │   │   │   ├── Review.java
│   │   │   │   └── ...
│   │   │   └── api/            # Retrofit API
│   │   │       ├── ApiService.java
│   │   │       ├── RetrofitClient.java
│   │   │       └── AuthInterceptor.java
│   │   ├── ui/                 # Activities & ViewModels
│   │   │   ├── splash/
│   │   │   ├── auth/
│   │   │   ├── main/
│   │   │   ├── details/
│   │   │   ├── profile/
│   │   │   └── admin/
│   │   ├── utils/              # Утилиты
│   │   │   ├── Constants.java
│   │   │   └── PreferenceManager.java
│   │   └── GameCatalogApplication.java
│   ├── res/
│   │   ├── layout/             # XML layouts
│   │   ├── values/             # Ресурсы
│   │   │   ├── strings.xml
│   │   │   ├── colors.xml
│   │   │   └── themes.xml
│   │   └── drawable/           # Изображения
│   └── AndroidManifest.xml
└── build.gradle
```

## Установка и настройка

### 1. Откройте проект в Android Studio

Откройте папку `android` в Android Studio.

### 2. Настройте API URL

В файле `app/build.gradle` измените URL вашего Backend:

```gradle
buildConfigField "String", "API_BASE_URL", "\"http://10.0.2.2:3000/api/\""
```

**Примечание:**
- `10.0.2.2` - это специальный IP для эмулятора Android, который указывает на localhost хост-машины
- Если используете реальное устройство, используйте IP вашего компьютера в локальной сети

### 3. Синхронизируйте Gradle

Android Studio автоматически предложит синхронизировать Gradle. Нажмите "Sync Now".

### 4. Настройте Google OAuth (опционально)

Для Google Sign-In:

1. Перейдите в [Google Cloud Console](https://console.cloud.google.com/)
2. Создайте OAuth 2.0 Client ID для Android
3. Получите `google-services.json`
4. Поместите его в `app/`

### 5. Запустите Backend

Убедитесь, что Backend сервер запущен:

```bash
cd ../backend
npm run dev
```

### 6. Запустите приложение

Нажмите Run (▶️) в Android Studio или:

```bash
./gradlew installDebug
```

## Основные библиотеки

| Библиотека | Версия | Назначение |
|-----------|--------|------------|
| Retrofit | 2.9.0 | REST API клиент |
| Glide | 4.16.0 | Загрузка изображений |
| ExoPlayer | 2.19.1 | Воспроизведение видео |
| ViewPager2 | 1.0.0 | Карусель игр |
| Room | 2.6.1 | Локальное кеширование |
| Material Components | 1.11.0 | UI компоненты |
| Google Play Services Auth | 20.7.0 | Google OAuth |

## Основные функции

### Реализовано:
✅ Структура проекта (MVVM)
✅ Модели данных
✅ Retrofit API Service
✅ JWT авторизация
✅ Конфигурация Gradle
✅ AndroidManifest.xml
✅ Ресурсы (strings, colors, themes)

### Нужно реализовать:
- [ ] Activity классы (Splash, Login, Main, Details, Profile, Admin)
- [ ] ViewModel классы
- [ ] XML Layouts
- [ ] Адаптеры для RecyclerView
- [ ] ExoPlayer интеграция
- [ ] 3D карусель (ViewPager2 transformer)
- [ ] Google OAuth интеграция
- [ ] Room Database для кеширования

## Следующие шаги разработки

1. **Создать SplashActivity** - загрузочный экран
2. **Создать LoginActivity** - экран авторизации
3. **Создать MainActivity** - главный экран с каруселью
4. **Создать GameDetailsActivity** - детали игры
5. **Создать ProfileActivity** - личный кабинет
6. **Реализовать ViewModels** для каждого экрана
7. **Создать XML layouts** для всех экранов
8. **Интегрировать ExoPlayer** для видео-трейлеров
9. **Создать 3D carousel transformer**
10. **Добавить Google OAuth**

## API Endpoints

Приложение использует следующие endpoints Backend:

- `POST /api/auth/register` - Регистрация
- `POST /api/auth/login` - Вход
- `POST /api/auth/google` - Google OAuth
- `GET /api/games` - Список игр
- `GET /api/games/:id` - Детали игры
- `POST /api/reviews/games/:gameId/reviews` - Создать отзыв
- `GET /api/user/history` - История просмотра
- И другие...

## Troubleshooting

### Ошибка подключения к API
- Проверьте что Backend запущен
- Проверьте правильность API_BASE_URL
- Для эмулятора используйте `10.0.2.2` вместо `localhost`
- Для реального устройства используйте IP компьютера

### Gradle sync failed
- File → Invalidate Caches / Restart
- Удалите `.gradle` и `.idea` папки
- Синхронизируйте заново

### Build failed
- Проверьте версию JDK (нужен JDK 8+)
- Обновите Android SDK через SDK Manager

## Полезные команды

```bash
# Сборка Debug APK
./gradlew assembleDebug

# Сборка Release APK
./gradlew assembleRelease

# Установка на устройство
./gradlew installDebug

# Очистка проекта
./gradlew clean
```

## Лицензия

ISC
