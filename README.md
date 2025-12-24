# 🧩 Booking Service — Spring Boot

## 📌 Описание проекта
**Booking Service** — это микросервис бронирования туров в системе туристического агентства.

Сервис:
- управляет бронированиями туров
- проверяет пользователей через Auth Service
- проверяет туры через Home (Tour) Service
- использует локальный кэш пользователей и туров
- взаимодействует с другими сервисами через RabbitMQ
- защищён JWT-аутентификацией
- использует AOP-логирование
- готов к запуску в Docker и Kubernetes

Является частью **микросервисной архитектуры**.

---

## ⚙️ Стек технологий
- Java 17+
- Spring Boot
- Spring Security
- JWT (jjwt)
- Spring Data JPA
- Hibernate
- RabbitMQ (AMQP)
- Lombok
- MapStruct
- AOP (AspectJ)
- MySQL
- Docker
- Kubernetes
- Minikube


---

## 🔐 Безопасность

### JWT
- JWT передаётся через:
    - `Authorization: Bearer <token>`
- Содержит:
    - email пользователя
    - роли (`USER`, `ADMIN`)

---

### JwtFilter
- извлекает JWT из `Authorization` header
- валидирует токен
- устанавливает `SecurityContext`

---

### SecurityConfig
- CSRF отключён
- сессии: `STATELESS`
- доступ:
    - `/api/bookings/**` — `USER`, `ADMIN`
    - остальные endpoint — public

---

## 🐰 RabbitMQ

### Exchanges
- `auth.exchange`
- `home.exchange`
- `booking.exchange`
- `log.exchange`

---

### Queues
- `auth.travel.agency.queue`
- `home.travel.agency.queue`
- `booking.travel.agency.queue`
- `log.travel.agency.queue`

---

### Routing keys
- `auth.#`
- `home.#`
- `booking.#`
- `log.#`

---

### Назначение
- 📢 проверка пользователя (Auth Service)
- 📢 проверка тура (Home Service)
- 📢 события создания бронирования
- 📜 централизованное логирование

---

## 🔄 Кэширование данных

### UserCache
- хранит данные пользователей
- используется для уменьшения запросов в Auth Service
- наполняется через RabbitMQ или RPC

### TourCache
- хранит данные туров
- используется для уменьшения запросов в Home Service

---

## 🔁 MapStruct (BookingMapper)
Используется для:
- `Booking ↔ BookingDto`
- преобразования `UUID ↔ String`

---

## 📊 Логирование (AOP)

### LoggingAspect
- логирует вызовы сервисов и контроллеров

### DetailedLoggingAspect
- вложенные вызовы
- параметры и результаты
- время выполнения
- маскирование:
    - token
    - password
    - secret

---

# REST API

## Получить все бронирования
- Method: GET
- Endpoint: /api/bookings

## Получить бронирование по ID
- Method: GET
- Endpoint: /api/bookings/{id}

## Создать бронирование
- Method: POST
- Endpoint: /api/bookings

## Обновить бронирование
- Method: PUT
- Endpoint: /api/bookings/{id}

## Изменить статус бронирования
- Method: PUT
- Endpoint: /api/bookings/{id}/status

## Отменить бронирование
- Method: DELETE
- Endpoint: /api/bookings/{id}


# Docker

- Booking Service упакован в Docker-контейнер
- Изолированная среда выполнения
- Единый runtime для всех окружений
- Готовность к деплою в Kubernetes


# Kubernetes

- Deployment — управление подами
- Service (ClusterIP) — внутренняя коммуникация сервисов
- ConfigMap — конфигурация приложения
- Secret — хранение чувствительных данных
- ReplicaSet — масштабирование и отказоустойчивость


# Minikube

- Используется для локальной разработки
- Тестирование взаимодействия микросервисов
- Проверка работы RabbitMQ
- Проверка безопасности и ролей доступа


