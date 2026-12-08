# Тексты для Google Play Console

Что вставлять в формы Play Console для MaxCare (`uz.maxcare.parent`) и MaxCare Kids (`uz.maxcare.kids`).

- Ответы в формах — на английском: их читают проверяющие Google.
- Пояснения для нас — на русском.
- Источник фактов — код и политика конфиденциальности `deploy/site/privacy/index.html`. Если код меняется, правим и этот файл, и политику.

Адрес политики для обоих приложений: `https://maxcare.dexx.uz/privacy/`

---

## 1. Раздел «Содержание приложения» (App content), оба приложения

| Пункт | Ответ |
|---|---|
| Privacy policy | `https://maxcare.dexx.uz/privacy/` |
| Ads | **No**, the app does not contain ads |
| App access | MaxCare: **All or some functionality is restricted** → тестовый логин родителя (см. ниже). MaxCare Kids: то же, плюс код подключения из MaxCare |
| Content rating | Категория **Utility, Productivity, Communication, or Other**. На все вопросы о насилии, сексуальном контенте, азартных играх и т. п. — **No**. На вопрос «Do users interact / share content» — **No** |
| Target audience | Оба приложения: только **18 and over** (решение 2026-12-08). На вопрос «Could your app unintentionally appeal to children?» для Kids — **No**: приложение ставит и настраивает родитель, интерфейс рассчитан на взрослого |
| News app | No |
| Government app | No |
| Financial features | **My app doesn't provide any financial features** (подписка через Google Play — это не финансовая функция) |
| Health | No |
| Data safety | раздел 3 |

**App access, инструкция для проверяющего.** Логин и пароль вписываем **только в форму Play Console**, в git их не храним. Аккаунт — тестовый, данные — только синтетические.

```
MaxCare (parent app): sign in with the test parent account below.
Email: <test parent email>
Password: <test parent password>

MaxCare Kids (child app) must be paired with a parent account:
1. Sign in to MaxCare with the test account above.
2. In MaxCare open "Children" → "Add child" and tap "Get a code" (the name is optional).
3. Within 10 minutes open MaxCare Kids, enter the code and grant the permissions on the "Permissions" screen.
All data in the test account is synthetic.
```

---

## 2. Декларации разрешений — MaxCare Kids

### 2.1. Accessibility API

На вопрос «Is your app an accessibility tool (isAccessibilityTool)?» — **No**.

**Описание (Describe how your app uses the AccessibilityService API):**

```
MaxCare Kids is a parental control app installed by a parent or legal guardian on their child's phone. Its core purpose is to protect the child from harmful content and to apply the screen-time limits set by the parent. The accessibility service is required for this core functionality:

1. Content filter: it reads text on the screen and in search fields, and (on Android 11+) takes screenshots, to detect pornography, violence and other harmful content and to hide it with a blocking screen. The analysis runs only on the device, in memory, using on-device models. Screen text and screenshots are never stored, logged or sent off the device. The parent only receives an event: what kind of content was blocked and when.
2. Screen-time limits: it detects which app is in the foreground to apply the daily limits the parent set in the MaxCare app, and shows a "time is up" screen.
3. Removal protection: it detects when the child opens the settings screens that would uninstall MaxCare Kids or turn off its protection, and closes them unless the parent password is entered.

Before the service is turned on, the app shows a prominent in-app disclosure explaining exactly this, and the user must tap "I agree, open settings". The app never hides: a permanent notification and the app icon are always visible to the child. The app does not perform any action on behalf of the user other than closing blocked screens.
```

### 2.2. Location permissions (фоновая геолокация)

**Feature that uses background location:** `Parental control / family safety: share the child's location with the parent`

**Описание:**

```
MaxCare Kids lets a parent see where their child is. The child's phone sends its location to the parent's MaxCare app about every 15 minutes, including when MaxCare Kids is closed, so the parent can see the child's current position and route on a map. This is the core feature of a family-safety app and cannot work with foreground-only location, because the child does not keep MaxCare Kids open.

Before requesting the permission, the app shows a prominent in-app disclosure: "MaxCare Kids sends this phone's location to you — periodically and in the background, even when the app is closed — so you can see where your child is." Location data is sent only to the MaxCare server over TLS, is visible only to the child's parent, is never sold or used for advertising, and is deleted when the parent removes the child or the account.
```

**Video link:** видео №2 (раздел 5).

### 2.3. VpnService

**Core functionality:** `Parental control`

```
MaxCare Kids uses VpnService to create a local, on-device VPN that filters websites for the child. Only DNS queries (site names) are processed: they are checked, encrypted (DNS over HTTPS), with the family DNS service Cloudflare for Families, which blocks adult and malicious sites. Web traffic itself is not routed through any remote server and page contents are not inspected. The VPN does not collect personal data; when a site is blocked, the parent receives an event with the blocked site's address and the time. The child always sees the VPN key icon and the permanent MaxCare notification.
```

### 2.4. Foreground service types

Сервис `ProtectionService` объявлен с типами `location` и `specialUse`.

**location:**

```
Shares the child's location with the parent periodically in the background (see the location declaration). The foreground service keeps location updates running while MaxCare Kids is not open; its permanent notification tells the child that location sharing is on.
```

**specialUse** (тот же текст, что в манифесте `PROPERTY_SPECIAL_USE_FGS_SUBTYPE`):

```
Parental control: a persistent notification shows the child that MaxCare Kids protection is active, as required for monitoring apps. The service keeps the protection running (website filter, screen-time limits, removal protection) and must not be stopped by the system while the phone is in use. No other foreground service type fits this use case.
```

**Video link:** Play Console может попросить видео: подойдёт видео №1, в нём видно постоянное уведомление.

### 2.5. Что декларировать не нужно

- `QUERY_ALL_PACKAGES` — в приложении **нет** (видимость приложений через `<queries>`).
- `PACKAGE_USAGE_STATS` (доступ к статистике использования), Device Admin — декларации в Play Console не требуют. Описываем их в Data safety и в тексте магазина.
- Доступ к фото и видео (`READ_MEDIA_*`) — в приложении **нет**, декларацию пропускаем, если Play Console её не потребует.

### 2.6. Мониторинг детей (Stalkerware policy)

В манифесте Kids уже есть `IsMonitoringTool = child_monitoring`. Требования политики, которые мы выполняем: постоянное уведомление, видимая иконка, нет скрытого режима, раскрытие в приложении и в описании магазина. В описании магазина нужно прямо написать, что это приложение родительского контроля для мониторинга ребёнка (раздел 4).

---

## 3. Data safety

Общие ответы для обоих приложений:
- Does your app collect or share any of the required user data types? — **Yes**
- Is all of the user data collected by your app encrypted in transit? — **Yes**
- Do you provide a way for users to request that their data is deleted? — **Yes**
- Delete account URL (спросят для MaxCare): `https://maxcare.dexx.uz/privacy/` (раздел 8 политики описывает удаление в приложении и по почте)

«Shared» везде — **No**. Передача поставщикам услуг (UzCloud, Backblaze, RevenueCat, Cloudflare for Families) по определению Google не считается «sharing».

### 3.1. MaxCare (родитель)

| Тип данных | Collected | Обязательно? | Цели |
|---|---|---|---|
| Personal info → Email address | Yes | Required | Account management, App functionality |
| Personal info → User IDs (ID аккаунта Google при входе через Google, ID семьи) | Yes | Required | Account management, App functionality |
| Financial info → Purchase history (статус подписки) | Yes | Required | App functionality |
| App info and performance | **No** (нет аналитики и отчётов о сбоях) | — | — |

Данные ребёнка, которые родитель видит в приложении (место, события, время в приложениях), собирает **MaxCare Kids**. Поэтому они указаны в анкете Kids, а не здесь.

### 3.2. MaxCare Kids (ребёнок)

| Тип данных | Collected | Обязательно? | Цели |
|---|---|---|---|
| Location → Precise location | Yes | Required | App functionality |
| Location → Approximate location | Yes | Required | App functionality |
| Personal info → Name (имя ребёнка, если родитель его ввёл) | Yes | Optional | App functionality |
| App activity → App interactions (сколько минут в день каждое приложение было на экране) | Yes | Required | App functionality |
| App activity → Installed apps (названия приложений для отчёта и лимитов) | Yes | Required | App functionality |
| Web browsing → Web browsing history (только адреса **заблокированных** сайтов) | Yes | Required | App functionality |
| Device or other IDs (ID устройства, выданный сервером MaxCare; модель телефона) | Yes | Required | App functionality |
| App activity → Other actions (события защиты: отключение администратора, выключение телефона, попытка удаления, найденный опасный контент — только тип и время) | Yes | Required | App functionality |

**Ephemeral processing.** Текст и картинки с экрана обрабатываются только на телефоне, в памяти, и с телефона не уходят. По правилам Google это не считается сбором, в анкете их не указываем.

**Messages, Photos and videos, Contacts, Audio, Calendar, Files, Health, Financial** — **No**.

---

## 4. Карточка магазина (кратко, полный текст — отдельно на ru/uz/en)

Обязательные мысли для описания Kids:
- «MaxCare Kids is the child's part of the MaxCare parental control app. A parent installs it on their child's phone to monitor and protect the child.»
- Перечислить, что видит родитель: местоположение, заблокированный контент, время в приложениях, попытки отключить защиту.
- «The app is always visible: a permanent notification and the app icon cannot be hidden.»
- «Requires the MaxCare app on the parent's phone.»

---

## 5. Сценарии видео

Требования для обоих видео:
- Снимать на A52 **релизной сборкой из Play**.
- Только тестовый родитель и ребёнок «Test child».
- Запись экрана — встроенной функцией Samsung.
- Длина 1–2 минуты, без звука можно.
- Загрузить на YouTube с доступом «по ссылке».

### Видео №1 — служба доступности

1. Открыть MaxCare Kids на экране «Разрешения», нажать кнопку → на шаге службы доступности показать **окно согласия** с полным текстом, подержать 3–4 секунды, нажать «I agree, open settings».
2. В Настройках: «Установленные приложения» → MaxCare Kids → включить службу.
3. Показать **постоянное уведомление** MaxCare в шторке.
4. Открыть Chrome, ввести в поиск синтетический опасный запрос из словаря (например, «porn») → поле очищается, появляется экран-заглушка MaxCare.
5. На телефоне родителя задать для Chrome ограничение 1 минута → на телефоне ребёнка через минуту экран «Время вышло».
6. Попытка удалить MaxCare Kids через Настройки → экран закрывается, просит пароль родителя.

### Видео №2 — фоновая геолокация

1. MaxCare Kids, «Разрешения» → на шаге местоположения показать **окно согласия** с текстом про фон, нажать «I agree».
2. Системный запрос → «При использовании» → затем «Разрешать всегда».
3. Закрыть MaxCare Kids (свайп из недавних), выйти на улицу или подождать 15–20 минут.
4. На телефоне родителя открыть ребёнка → карта с текущим положением и маршрутом.

---

## 6. Открытые решения

- **Целевая аудитория** — решено 2026-12-08: оба приложения «18+». В описании Kids прямо пишем, что его устанавливает родитель.
- **Закрытое тестирование.** Аккаунт личный: 12 тестировщиков 14 дней подряд, только после этого откроется доступ к рабочей версии.
