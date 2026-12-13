# Каталог статей

Веб-приложение для многопользовательского каталога научных статей в формате PDF.
Пользователи загружают файлы, ведут библиографические метаданные, ищут статьи
по реквизитам и по полному тексту PDF, открывают доступ коллегам к приватным материалам.

Курсовая работа по теме «Web-каталог статей с поиском по библиографическим данным»,
расширенная версия (оценка 5).

## Возможности

**Базовые**
- регистрация и вход на cookies (сессионная cookie + «запомнить меня»)
- загрузка PDF с метаданными: название, авторы, год, ключевые слова
- просмотр каталога: свои и чужие статьи, с указанием владельца
- скачивание PDF под исходным именем файла
- редактирование метаданных и удаление — **только владельцем**
- поиск по названию, авторам, ключевым словам и году (комбинируется)
- сохранение данных между перезапусками

**Расширенные**
- Spring Boot + Spring MVC, DI через `@Controller` / `@Service` / `@Repository`
- сборка Maven, исходники на GitHub, развёртывание через Docker
- PostgreSQL + Flyway-миграции
- полнотекстовый поиск внутри PDF: Apache PDFBox + PostgreSQL FTS (русская морфология, GIN-индекс)
- роли USER / ADMIN, админ-панель, блокировка пользователей
- приватные статьи и персональный доступ (шаринг)
- интерфейс Glass Dark на Thymeleaf, без внешних CDN

## Стек

| Слой | Технология |
|---|---|
| Язык | Java 21 |
| Каркас | Spring Boot 3.5.16 (Spring MVC) |
| Сборка | Maven |
| Шаблоны | Thymeleaf + собственный CSS |
| БД | PostgreSQL 17, Spring Data JPA / Hibernate |
| Миграции | Flyway |
| Безопасность | Spring Security, BCrypt |
| PDF | Apache PDFBox 3.0.4 |
| Тесты | JUnit 5, Mockito, AssertJ |
| Развёртывание | Docker, docker compose |

## Быстрый старт (Docker)

Требуется только Docker Desktop / Docker Engine с плагином compose.

```bash
cp .env.example .env
docker compose up -d --build
```

Приложение: <http://localhost:8080>

Первая сборка занимает несколько минут. Приложение стартует после того,
как PostgreSQL пройдёт healthcheck, и само применяет миграции Flyway.

Остановка:

```bash
docker compose down          # данные сохраняются в volumes
docker compose down -v       # полный сброс: БД и загруженные файлы
```

Логи приложения:

```bash
docker compose logs -f app
```

## Локальный запуск (разработка)

```bash
docker compose up -d postgres     # только база
./mvnw spring-boot:run
```

Приложение подключится к `localhost:5432` со значениями по умолчанию из `application.yml`.
Файлы сохраняются в `./uploads`.

## Демо-доступы

При `DEMO_ENABLED=true` и пустом каталоге создаются:

| Логин | Пароль | Роль |
|---|---|---|
| `admin` | `admin12345` (или `ADMIN_PASSWORD` из `.env`) | ADMIN |
| `ivanov` | `demo12345` | USER |
| `petrov` | `demo12345` | USER |

и четыре статьи, одна из которых приватная и открыта пользователю `ivanov`.

## Переменные окружения

| Переменная | По умолчанию | Назначение |
|---|---|---|
| `DB_HOST` | `localhost` | хост PostgreSQL (в compose — `postgres`) |
| `DB_PORT` | `5432` | порт PostgreSQL |
| `DB_NAME` | `articles_db` | имя базы |
| `DB_USER` | `articles_user` | пользователь БД |
| `DB_PASSWORD` | `articles_pass` | пароль БД |
| `APP_PORT` | `8080` | порт приложения на хосте |
| `APP_UPLOAD_DIR` | `./uploads` | каталог хранения PDF |
| `ADMIN_LOGIN` | `admin` | логин администратора |
| `ADMIN_PASSWORD` | `admin12345` | пароль администратора |
| `REMEMBER_ME_KEY` | `article-catalog-remember-me-key` | ключ подписи cookie |
| `DEMO_ENABLED` | `false` | создавать демо-данные при пустом каталоге |
| `TZ` | `Europe/Moscow` | часовой пояс |

Пароль БД применяется только при инициализации пустого volume.
Чтобы сменить его после первого запуска: `docker compose down -v`.

## Структура проекта

```
com.articlecatalog
├── model/        User, Article, Role
├── repository/   UserRepository, ArticleRepository, ArticleSpecifications
├── service/      UserService, ArticleService, ArticleAccessService,
│                 FileStorageService, PdfTextExtractorService
├── controller/   Login, Register, ListArticles, ViewArticle, UploadArticle,
│                 DownloadArticle, EditArticle, DeleteArticle, Search,
│                 ShareArticle, Admin, AppError, GlobalExceptionHandler
├── security/     AppUserPrincipal, ActiveUserFilter, SecurityUtils
├── config/       AppConfig, SecurityConfig, AdminInitializer, DemoDataInitializer
├── dto/          RegisterForm, ArticleForm, ArticleSearchForm,
│                 ArticleSearchCriteria, AdminUserRow
├── exception/    ArticleNotFound, UserNotFound, LoginAlreadyExists,
│                 InvalidFile, FileStorage
└── util/         FileUtil
```

Схема работы: `Browser → Controller → Service → Repository → PostgreSQL / файловая система`

## Основные маршруты

| Метод | Адрес | Назначение |
|---|---|---|
| GET | `/login`, `/register` | вход и регистрация |
| GET | `/articles` | каталог |
| GET | `/articles/search` | поиск по 4 полям + текст PDF |
| GET | `/articles/{id}` | просмотр статьи |
| GET | `/articles/{id}/download` | скачивание PDF |
| GET/POST | `/articles/new`, `/articles` | загрузка |
| GET/POST | `/articles/{id}/edit` | редактирование метаданных |
| POST | `/articles/{id}/delete` | удаление |
| POST | `/articles/{id}/visibility` | публичная / приватная |
| POST | `/articles/{id}/shares` | открыть доступ |
| GET | `/admin`, `/admin/users`, `/admin/articles` | админ-панель |

## Тесты

```bash
./mvnw test
```

41 модульный тест: модель `Article`, права доступа, сервисный слой
(редактирование/удаление только своих, шаринг), построение условий поиска,
извлечение текста из PDF, регистрация и аутентификация, редиректы контроллеров.

## Хранение данных

- метаданные и пользователи — PostgreSQL, схема управляется Flyway (`V1`–`V3`)
- PDF — каталог `uploads/`, имена файлов — UUID, исходное имя хранится в БД
- в Docker данные живут в именованных volumes `pgdata` и `uploads`

## Соответствие ТЗ

Базовая версия (п. 11) — пункты 1–11 выполнены.
Расширенная версия (п. 11.1) — выполнены все 10 дополнений.