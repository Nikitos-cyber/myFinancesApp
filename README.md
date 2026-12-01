# Сервис управления личными финансами (my-finances)

Веб-приложение на Spring MVC для учёта личных доходов и расходов. Пользователь входит по логину и паролю, добавляет операции, распределяет их по категориям, задаёт бюджет на категории расходов и видит итоговый баланс. Приложение поддерживает несколько пользователей, у каждого свой кошелёк.

Все данные во время работы хранятся в памяти. При остановке приложения они записываются в файл `data.bin`, а при запуске загружаются обратно.

## Содержание

1. [Возможности](#возможности)
2. [Требования](#требования)
3. [Установка и запуск](#установка-и-запуск)
4. [Настройки](#настройки)
5. [Как пользоваться сервисом](#как-пользоваться-сервисом)
6. [Поддерживаемые команды](#поддерживаемые-команды)
7. [Примеры работы](#примеры-работы)
8. [Архитектура и принятые решения](#архитектура-и-принятые-решения)
9. [Тестирование](#тестирование)
10. [Соответствие техническим требованиям](#соответствие-техническим-требованиям)
11. [Частые проблемы](#частые-проблемы)

## Возможности

| Функция | Описание |
|---|---|
| Регистрация и вход | Несколько пользователей, авторизация по логину и паролю |
| Доходы и расходы | Добавление операций с типом, категорией и суммой |
| Категории и бюджет | Бюджет на категорию расходов, контроль лимита |
| Кошелёк | Привязан к пользователю, хранит все операции и текущий баланс |
| Итоги | Общая сумма доходов и расходов, данные по каждой категории, баланс |
| Оповещения | Превышение бюджета категории, расходы больше доходов |
| Валидация | Проверка вводимых данных и понятные сообщения об ошибках |
| Хранение | Данные в памяти, сохранение в файл при остановке и загрузка при запуске |

## Требования

- JDK 17 или новее.
- Apache Tomcat 10.1.x или 11.0.x (Jakarta EE, пакеты `jakarta.*`).
- Современный браузер (Chrome, Firefox, Edge, Safari).
- Для сборки: IntelliJ IDEA либо Maven.

## Установка и запуск

1. **Получите проект** и откройте его в IDE.
2. **Проверьте настройки** в `application.properties` (см. раздел «Настройки»).
3. **Соберите WAR-архив.** В IntelliJ IDEA: Build → Build Artifacts → артефакт `:war`. Если проект собирается Maven, используйте стандартную команду сборки WAR: `mvn clean package`.
4. **Разверните в Tomcat.** Приложение работает в корневом контексте:
   - остановите Tomcat;
   - удалите папку `webapps/ROOT` и всё, что в ней лежит;
   - скопируйте собранный WAR в `webapps` под именем `ROOT.war`.
5. **Запустите Tomcat:**
   - Windows: `bin\catalina.bat run`
   - Linux и macOS: `bin/catalina.sh run`
6. **Откройте** `http://localhost:8080/`. Без входа вас перенаправит на `/login`, после входа откроется `/home`.

Остановка: `bin\catalina.bat stop` (Windows) или `bin/catalina.sh stop`.

> **Важно.** Данные записываются в файл при штатной остановке приложения (метод с `@PreDestroy`). Если завершить процесс Tomcat принудительно (`kill -9`, закрытие окна консоли, падение), изменения с момента последнего запуска будут потеряны. Останавливайте Tomcat командой `stop`.

Чтобы запускать приложение из IDEA, добавьте конфигурацию Tomcat Server → Local и укажите WAR-артефакт на вкладке Deployment.

## Настройки

Файл `application.properties`:

```properties
path.database.key = user.home
file.database.name = data.bin
```

| Ключ | Назначение |
|---|---|
| `path.database.key` | Имя системного свойства Java, в котором лежит папка для данных (`user.home` — домашняя папка пользователя, от имени которого запущен Tomcat) |
| `file.database.name` | Имя файла с данными |

Файл данных лежит по пути `<домашняя папка>/data.bin`. Чтобы сбросить все данные, остановите Tomcat и удалите этот файл.

Значения подставляются через `@Value` в классе `SavingDaoToFile`. Для этого файл настроек должен быть подключён через `@PropertySource`, а в контексте должен быть бин `PropertySourcesPlaceholderConfigurer`.

## Как пользоваться сервисом

### Зарегистрироваться и войти

1. Откройте `/register`, введите логин, пароль и повторите пароль.
2. После успешной регистрации вы сразу окажетесь на главной странице.
3. В следующий раз войдите на странице `/login`.

Если пароли не совпадают или логин занят, сервис вернёт на страницу регистрации с сообщением об ошибке.

### Добавить операцию

1. На главной странице заполните форму: тип (доход или расход), категория, сумма.
2. Для расхода при необходимости укажите бюджет категории.
3. Нажмите кнопку добавления. Операция появится в списке, обновятся суммы и баланс.

Если сумма не является числом, появится сообщение «Укажите число». Если остальные данные некорректны, сервис покажет текст ошибки.

### Оповещения

- **Превышен бюджет категории.** После добавления расхода, который выходит за лимит, над списком появится уведомление.
- **Расходы превысили доходы.** Баланс на главной странице станет отрицательным, сервис предупредит об этом.

### Выйти

Нажмите «Выйти» (адрес `/exit`). Сессия завершится, вы попадёте на страницу входа. Данные кошелька остаются в памяти и записываются в файл при остановке Tomcat.

## Поддерживаемые команды

Все команды работают через браузер или любой HTTP-клиент. Пользователь определяется по `HttpSession`: после входа данные пользователя хранятся в сессии на сервере. После каждого изменяющего запроса сервис отвечает перенаправлением (шаблон Post/Redirect/Get).

| Метод и адрес | Параметры | Что делает |
|---|---|---|
| `GET /` | нет | Перенаправляет на `/home` |
| `GET /home` | нет | Главная страница: операции, доходы и расходы по категориям, общие суммы, баланс, имя пользователя. Без входа перенаправляет на `/login` |
| `POST /add-operation` | `type`, `category`, `amount`, `budget` (необязательный) | Проверяет данные и добавляет операцию. Ошибки и превышение бюджета передаются на `/home` как flash-сообщения |
| `GET /login` | нет | Страница входа |
| `POST /auth` | `login`, `password` | Вход. При успехе перенаправляет на `/home`, при ошибке на `/login` |
| `GET /register` | нет | Страница регистрации |
| `POST /add-user` | `login`, `password`, `passwordRepeat` | Регистрация и автоматический вход. При ошибке перенаправляет на `/register` |
| `GET /exit` | нет | Завершает сессию и перенаправляет на `/login` |

## Примеры работы

Адреса ниже приведены для локального запуска. `-c` и `-b` указывают файл, в котором curl сохраняет данные между запросами, чтобы все команды выполнялись в одной `HttpSession`. В браузере это происходит автоматически.

**1. Зарегистрировать пользователя:**

```bash
curl -i -c session.txt -b session.txt \
  -X POST -d "login=alex&password=secret&passwordRepeat=secret" \
  http://localhost:8080/add-user
```

Ожидаемый ответ: `302` и `Location: /home`.

**2. Войти:**

```bash
curl -i -c session.txt -b session.txt \
  -X POST -d "login=alex&password=secret" \
  http://localhost:8080/auth
```

**3. Добавить доход:**

```bash
curl -i -c session.txt -b session.txt \
  -X POST -d "type=income&category=Зарплата&amount=100000" \
  http://localhost:8080/add-operation
```

Значения параметра `type` смотрите в форме на странице `main-page`.

**4. Добавить расход с бюджетом:**

```bash
curl -i -c session.txt -b session.txt \
  -X POST -d "type=expend&category=Еда&amount=5000&budget=20000" \
  http://localhost:8080/add-operation
```

**5. Посмотреть результат:**

```bash
curl -s -b session.txt http://localhost:8080/home
```

## Архитектура и принятые решения

Классическая слоистая схема на Spring MVC. Корневой пакет `ru.myFinances`.

```
Браузер ── HTTP ──► CommonController ─┬─► AuthorizationService ─► UserDao ───┐
              ▲            │          ├─► OperationsService ────► UserDao ───┤
              │            ▼          │                           BudgetDao ─┤
         JSP-страницы ◄── Model       └─► CountingService ──────► UserDao ───┤
                                                                  BudgetDao ─┘
                                                                       │
                                  SavingDaoToFile ◄── (в память) ◄─────┘
                                  (@PostConstruct: загрузка, @PreDestroy: сохранение)
                                           │
                                       data.bin
```

### Структура пакетов

| Пакет | Классы | Ответственность |
|---|---|---|
| `component` | `Crypt`, `SavingDaoToFile` | `Crypt` — вспомогательный компонент для работы с паролями. `SavingDaoToFile` — загрузка данных из файла при старте и запись при остановке |
| `config` | `ApplicationInitializer`, `WebConfig` | Java-конфигурация: инициализация `DispatcherServlet`, бины, view resolver, подключение `application.properties` |
| `controller` | `CommonController` | Маршруты, проверка сессии, выбор страницы или перенаправления, flash-сообщения |
| `service` | `AuthorizationService` | Регистрация, вход, выход, проверка сессии |
| | `OperationsService` | Валидация и добавление операций, список операций пользователя |
| | `CountingService` | Подсчёт доходов и расходов (общих и по категориям), баланс, состояние бюджета |
| `dao` | `UserDao`, `BudgetDao` | Хранение пользователей с кошельками и бюджетов в памяти |
| `entity` | `User`, `Card`, `Operations`, `Budget` | Модель: пользователь, кошелёк, операция, бюджет категории |
| `entity.dto` | `BudgetDto`, `OperationDto` | Данные для страницы: суммы, баланс, операции |
| `exceptions` | `BudgetLimitException` | Превышение бюджета категории |

### Ключевые решения

- **Хранение в памяти.** Данные лежат в `ConcurrentHashMap` внутри DAO (`UserDao` хранит `User → Card`, `BudgetDao` хранит `логин → Set<Budget>`). Потокобезопасная структура нужна, потому что Tomcat обслуживает запросы в нескольких потоках.
- **Сохранение в файл.** `SavingDaoToFile` через Java-сериализацию записывает обе карты в `data.bin` при остановке (`@PreDestroy`) и читает их при старте (`@PostConstruct`). Поэтому классы `User`, `Card`, `Budget`, `Operations` должны реализовывать `Serializable`. Если файл повреждён или имеет неверный формат, ошибка пишется в `System.err`, а приложение стартует с пустыми данными.
- **Авторизация через `HttpSession`.** Контроллер перед каждым действием вызывает `authorizationService.checkSession(session)`. Если пользователь не вошёл, происходит перенаправление на `/login`.
- **Post/Redirect/Get.** После каждого изменения выполняется перенаправление, поэтому обновление страницы не повторяет отправку формы.
- **Сообщения через `RedirectAttributes`.** Ошибки валидации (`addOperationFail`) и превышение бюджета (`budgetExceeded`) передаются как flash-атрибуты и показываются один раз.
- **Обработка ошибок ввода.** `BudgetLimitException` и `NumberFormatException` обрабатываются отдельно, остальные ошибки показываются текстом исключения.
- **Внедрение зависимостей через конструктор.** Сервисы получают зависимости параметрами конструктора (`@Autowired`). Поля с `@Value` в `SavingDaoToFile` заполняются после создания объекта, поэтому читаются только в `@PostConstruct`, но не в конструкторе.
- **Настройки в `application.properties`.** Папка и имя файла данных меняются без пересборки кода.

## Тестирование

### 1. Ручной сценарий (проверка основных функций)

| № | Шаги | Ожидаемый результат |
|---|---|---|
| 1 | Откройте `http://localhost:8080/` без входа | Перенаправление на `/login` |
| 2 | Зарегистрируйте пользователя с разными паролями в двух полях | Возврат на `/register` с сообщением об ошибке |
| 3 | Зарегистрируйте пользователя с одинаковыми паролями | Переход на `/home`, виден логин |
| 4 | Добавьте доход 100000 | Операция в списке, доходы и баланс обновились |
| 5 | Добавьте расход 5000 в категорию с бюджетом 20000 | Расход учтён, баланс уменьшился |
| 6 | Добавьте расход 20000 в ту же категорию | Появилось уведомление о превышении бюджета |
| 7 | Введите в сумму текст | Сообщение «Укажите число» |
| 8 | Добавьте расходы больше доходов | Баланс отрицательный, есть предупреждение |
| 9 | Выйдите (`/exit`) и войдите вторым пользователем | Список второго пользователя пуст |
| 10 | Остановите Tomcat командой `stop` и запустите снова | В `<домашняя папка>` есть `data.bin`, после входа данные на месте |
| 11 | Войдите с неверным паролем | Возврат на `/login` с сообщением об ошибке |

### 2. Проверка через curl

Команды из раздела «Примеры работы» служат дымовым тестом: каждая изменяющая команда должна вернуть `302`, а `GET /home` в той же сессии показывать результат.

### 3. Автоматические тесты контроллера

Пример проверяет маршруты `CommonController` без запуска Tomcat. Добавьте его в `src/test/java/ru/myFinances/controller/`. Нужны зависимости `junit-jupiter`, `mockito-junit-jupiter` и `spring-test`, а также Servlet API в области `provided` (или `test`).

```java
package ru.myFinances.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.myFinances.entity.dto.BudgetDto;
import ru.myFinances.entity.dto.OperationDto;
import ru.myFinances.exceptions.BudgetLimitException;
import ru.myFinances.service.AuthorizationService;
import ru.myFinances.service.CountingService;
import ru.myFinances.service.OperationsService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class CommonControllerTest {

    @Mock AuthorizationService authorizationService;
    @Mock OperationsService operationsService;
    @Mock CountingService countingService;
    @InjectMocks CommonController controller;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void rootRedirectsToHome() throws Exception {
        mvc.perform(get("/"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/home"));
    }

    @Test
    void homeWithoutSessionRedirectsToLogin() throws Exception {
        when(authorizationService.checkSession(any())).thenReturn(true);

        mvc.perform(get("/home"))
           .andExpect(redirectedUrl("/login"));
    }

    @Test
    void homeShowsMainPage() throws Exception {
        when(authorizationService.checkSession(any())).thenReturn(false);
        when(countingService.findAllBudgets(any())).thenReturn(mock(BudgetDto.class));
        when(operationsService.findAllOperation(any())).thenReturn(mock(OperationDto.class));
        when(authorizationService.getCredentialsLogin(any())).thenReturn("alex");

        mvc.perform(get("/home"))
           .andExpect(status().isOk())
           .andExpect(view().name("main-page"));
    }

    @Test
    void addOperationSavesAndRedirects() throws Exception {
        when(authorizationService.checkSession(any())).thenReturn(false);

        mvc.perform(post("/add-operation")
                   .param("type", "income")
                   .param("category", "Зарплата")
                   .param("amount", "100000"))
           .andExpect(redirectedUrl("/home"));

        verify(operationsService).addOperation(any(), eq("income"), eq("Зарплата"), eq("100000"), any());
    }

    @Test
    void addOperationBudgetExceededSetsFlashMessage() throws Exception {
        when(authorizationService.checkSession(any())).thenReturn(false);
        doThrow(new BudgetLimitException("Бюджет превышен"))
                .when(operationsService).addOperation(any(), any(), any(), any(), any());

        mvc.perform(post("/add-operation")
                   .param("type", "expend")
                   .param("category", "Еда")
                   .param("amount", "99999"))
           .andExpect(redirectedUrl("/home"))
           .andExpect(flash().attribute("budgetExceeded", "Бюджет превышен"));
    }

    @Test
    void addOperationWithTextAmountSetsFlashMessage() throws Exception {
        when(authorizationService.checkSession(any())).thenReturn(false);
        doThrow(new NumberFormatException())
                .when(operationsService).validParam(any(), any(), any(), any());

        mvc.perform(post("/add-operation")
                   .param("type", "expend")
                   .param("category", "Еда")
                   .param("amount", "abc"))
           .andExpect(redirectedUrl("/home"))
           .andExpect(flash().attribute("addOperationFail", "Укажите число"));
    }

    @Test
    void exitEndsSessionAndRedirectsToLogin() throws Exception {
        mvc.perform(get("/exit"))
           .andExpect(redirectedUrl("/login"));

        verify(authorizationService).endOfTheSession(any());
    }
}
```

В импорты нужно добавить `import static org.mockito.ArgumentMatchers.eq;`. Если у `checkSession`, `getCredentialsLogin` или конструктора `BudgetLimitException` другие типы, чем в примере, поправьте соответствующие строки.

Запуск тестов:

```bash
mvn test
```

Либо кнопка запуска слева от класса `CommonControllerTest` в IntelliJ IDEA. Отчёт лежит в `target/surefire-reports`.

## Соответствие техническим требованиям

| Требование | Как реализовано |
|---|---|
| Хранение данных в памяти | `ConcurrentHashMap` в `UserDao` и `BudgetDao` |
| Авторизация, несколько пользователей | `AuthorizationService`, `HttpSession`, страницы `/login` и `/register` |
| Доходы, расходы, категории | `POST /add-operation`, `OperationsService` |
| Бюджет на категорию расходов | `Budget`, `BudgetDao`, параметр `budget` |
| Кошелёк пользователя | `Card` в связке `User → Card`, хранит операции и баланс |
| Вывод информации | `BudgetDto`, `OperationDto`, страница `main-page` |
| Подсчёт доходов и расходов | `CountingService` |
| Проверка ввода | `OperationsService.validParam`, `AuthorizationService.addUser` |
| Оповещения | `BudgetLimitException`, flash-атрибуты `budgetExceeded`, `addOperationFail` |
| Сохранение и загрузка данных | `SavingDaoToFile`: `@PreDestroy` и `@PostConstruct`, файл `data.bin` |
| Постоянная работа и выход | Веб-приложение обрабатывает запросы непрерывно, выход пользователя через `/exit`, остановка сервиса через `catalina stop` |

## Частые проблемы

| Симптом | Причина и решение |
|---|---|
| Приложение не запускается, в логе `NullPointerException` в `SavingDaoToFile.getPath()` | Не подставились значения из `application.properties`. Проверьте ключи `path.database.key` и `file.database.name`, пробелы в конце строк и бин `PropertySourcesPlaceholderConfigurer` |
| `[ERROR]` в консоли при старте | Файл `data.bin` повреждён или создан другой версией классов. Остановите Tomcat и удалите файл |
| `NotSerializableException` при остановке | Один из классов модели (`User`, `Card`, `Budget`, `Operations`) не реализует `Serializable` |
| После перезапуска данных нет | Tomcat был остановлен принудительно, `@PreDestroy` не выполнился. Останавливайте командой `stop`. Проверьте также, что файл лежит в `<домашняя папка>` пользователя, от имени которого запущен Tomcat |
| Каждый раз просит войти заново | `HttpSession` завершена (выход через `/exit`, истёк тайм-аут) или перезапущен Tomcat. Данные при этом остаются, достаточно войти |
| `JasperException` в JSP | Теги `c:` не подключены: нужен URI `jakarta.tags.core` и зависимость JSTL для Jakarta EE |
| Русский текст на странице «кракозябрами» | В начале JSP нужна директива `contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"` |
| Ошибка сборки `invalid target release` | Установлена JDK ниже 17. Поставьте JDK 17+ и выберите её в настройках проекта |

## Запуск Docker

```bash
docker pull ghcr.io/nikitos-cyber/myfinancesapp:latest

docker run -d \
  --name myfinancesapp \
  -p 8080:8080 \
  -v myfinancesapp-data:/home/app/data \
  ghcr.io/nikitos-cyber/myfinancesapp:latest
```

Приложение будет доступно на http://localhost:8080

### Переменные окружения
| Переменная | Описание | По умолчанию |
|------------|----------|--------------|
| `PORT`     | Порт внутри контейнера | `8080` |

### Тома
- `/home/app/data`: постоянные данные

### Проверка происхождения образа
```bash
gh attestation verify oci://ghcr.io/nikitos-cyber/myfinancesapp:latest -R nikitos-cyber/myfinancesapppp
```