# openapi-java-client

Timeweb Cloud API
- API version: 1.0.0
  - Build date: 2026-12-18T10:09:49.812216Z[Etc/UTC]

# Введение
API Timeweb Cloud позволяет вам управлять ресурсами в облаке программным способом с использованием обычных HTTP-запросов.

Множество функций, которые доступны в панели управления Timeweb Cloud, также доступны через API, что позволяет вам автоматизировать ваши собственные сценарии.

В этой документации сперва будет описан общий дизайн и принципы работы API, а после этого конкретные конечные точки. Также будут приведены примеры запросов к ним.


## Запросы
Запросы должны выполняться по протоколу `HTTPS`, чтобы гарантировать шифрование транзакций. Поддерживаются следующие методы запроса:
|Метод|Применение|
|--- |--- |
|GET|Извлекает данные о коллекциях и отдельных ресурсах.|
|POST|Для коллекций создает новый ресурс этого типа. Также используется для выполнения действий с конкретным ресурсом.|
|PUT|Обновляет существующий ресурс.|
|PATCH|Некоторые ресурсы поддерживают частичное обновление, то есть обновление только части атрибутов ресурса, в этом случае вместо метода PUT будет использован PATCH.|
|DELETE|Удаляет ресурс.|

Методы `POST`, `PUT` и `PATCH` могут включать объект в тело запроса с типом содержимого `application/json`.

### Параметры в запросах
Некоторые коллекции поддерживают пагинацию, поиск или сортировку в запросах. В параметрах запроса требуется передать:
- `limit` — обозначает количество записей, которое необходимо вернуть
 - `offset` — указывает на смещение, относительно начала списка
 - `search` — позволяет указать набор символов для поиска
 - `sort` — можно задать правило сортировки коллекции

## Ответы
Запросы вернут один из следующих кодов состояния ответа HTTP:

|Статус|Описание|
|--- |--- |
|200 OK|Действие с ресурсом было выполнено успешно.|
|201 Created|Ресурс был успешно создан. При этом ресурс может быть как уже готовым к использованию, так и находиться в процессе запуска.|
|204 No Content|Действие с ресурсом было выполнено успешно, и ответ не содержит дополнительной информации в теле.|
|400 Bad Request|Был отправлен неверный запрос, например, в нем отсутствуют обязательные параметры и т. д. Тело ответа будет содержать дополнительную информацию об ошибке.|
|401 Unauthorized|Ошибка аутентификации.|
|403 Forbidden|Аутентификация прошла успешно, но недостаточно прав для выполнения действия.|
|404 Not Found|Запрашиваемый ресурс не найден.|
|409 Conflict|Запрос конфликтует с текущим состоянием.|
|423 Locked|Ресурс из запроса заблокирован от применения к нему указанного метода.|
|429 Too Many Requests|Был достигнут лимит по количеству запросов в единицу времени.|
|500 Internal Server Error|При выполнении запроса произошла какая-то внутренняя ошибка. Чтобы решить эту проблему, лучше всего создать тикет в панели управления.|

### Структура успешного ответа
Все конечные точки будут возвращать данные в формате `JSON`. Ответы на `GET`-запросы будут иметь на верхнем уровне следующую структуру атрибутов: 
|Название поля|Тип|Описание|
|--- |--- |--- |
|[entity_name]|object, object[], string[], number[], boolean|Динамическое поле, которое будет меняться в зависимости от запрашиваемого ресурса и будет содержать все атрибуты, необходимые для описания этого ресурса. Например, при запросе списка баз данных будет возвращаться поле `dbs`, а при запросе конкретного облачного сервера `server`. Для некоторых конечных точек в ответе может возвращаться сразу несколько ресурсов.|
|meta|object|Опционально. Объект, который содержит вспомогательную информацию о ресурсе. Чаще всего будет встречаться при запросе коллекций и содержать поле `total`, которое будет указывать на количество элементов в коллекции.|
|response_id|string|Опционально. В большинстве случаев в ответе будет содержаться ID ответа в формате UUIDv4, который однозначно указывает на ваш запрос внутри нашей системы. Если вам потребуется задать вопрос нашей поддержке, приложите к вопросу этот ID— так мы сможем найти ответ на него намного быстрее. Также вы можете использовать этот ID, чтобы убедиться, что это новый ответ на запрос и результат не был получен из кэша.|

Пример запроса на получение списка SSH-ключей:
```
    HTTP/2.0 200 OK
    {
      \"ssh_keys\":[
          {
            \"body\":\"ssh-rsa AAAAB3NzaC1sdfghjkOAsBwWhs= example@device.local\",
            \"created_at\":\"2021-09-15T19:52:27Z\",
            \"expired_at\":null,
            \"id\":5297,
            \"is_default\":false,
            \"name\":\"example@device.local\",
            \"used_at\":null,
            \"used_by\":[]
          }
      ],
      \"meta\":{
          \"total\":1
      },
      \"response_id\":\"94608d15-8672-4eed-8ab6-28bd6fa3cdf7\"
    }
```

### Структура ответа с ошибкой
|Название поля|Тип|Описание|
|--- |--- |--- |
|status_code|number|Короткий числовой идентификатор ошибки.|
|error_code|string|Короткий текстовый идентификатор ошибки, который уточняет числовой идентификатор и удобен для программной обработки. Самый простой пример — это код `not_found` для ошибки 404.|
|message|string, string[]|Опционально. В большинстве случаев в ответе будет содержаться человекочитаемое подробное описание ошибки или ошибок, которые помогут понять, что нужно исправить.|
|response_id|string|Опционально. В большинстве случае в ответе будет содержаться ID ответа в формате UUIDv4, который однозначно указывает на ваш запрос внутри нашей системы. Если вам потребуется задать вопрос нашей поддержке, приложите к вопросу этот ID — так мы сможем найти ответ на него намного быстрее.|

Пример:
```
    HTTP/2.0 403 Forbidden
    {
      \"status_code\": 403,
      \"error_code\":  \"forbidden\",
      \"message\":     \"You do not have access for the attempted action\",
      \"response_id\": \"94608d15-8672-4eed-8ab6-28bd6fa3cdf7\"
    }
```

## Статусы ресурсов
Важно учесть, что при создании большинства ресурсов внутри платформы вам будет сразу возвращен ответ от сервера со статусом `200 OK` или `201 Created` и ID созданного ресурса в теле ответа, но при этом этот ресурс может быть ещё в *состоянии запуска*.

Для того чтобы понять, в каком состоянии сейчас находится ваш ресурс, мы добавили поле `status` в ответ на получение информации о ресурсе.

Список статусов будет отличаться в зависимости от типа ресурса. Увидеть поддерживаемый список статусов вы сможете в описании каждого конкретного ресурса.

 

## Ограничение скорости запросов (Rate Limiting)
Чтобы обеспечить стабильность для всех пользователей, Timeweb Cloud защищает API от всплесков входящего трафика, анализируя количество запросов c каждого аккаунта к каждой конечной точке.

Если ваше приложение отправляет более 20 запросов в секунду на одну конечную точку, то для этого запроса API может вернуть код состояния HTTP `429 Too Many Requests`.


## Аутентификация
Доступ к API осуществляется с помощью JWT-токена. Токенами можно управлять внутри панели управления Timeweb Cloud в разделе *API и Terraform*.

Токен необходимо передавать в заголовке каждого запроса в формате:
```
  Authorization: Bearer $TIMEWEB_CLOUD_TOKEN
```

## Формат примеров API
Примеры в этой документации описаны с помощью `curl`, HTTP-клиента командной строки. На компьютерах `Linux` и `macOS` обычно по умолчанию установлен `curl`, и он доступен для загрузки на всех популярных платформах, включая `Windows`.

Каждый пример разделен на несколько строк символом `\\`, который совместим с `bash`. Типичный пример выглядит так:
```
  curl -X PATCH 
    -H \"Content-Type: application/json\" 
    -H \"Authorization: Bearer $TIMEWEB_CLOUD_TOKEN\" 
    -d '{\"name\":\"Cute Corvus\",\"comment\":\"Development Server\"}' 
    \"https://api.timeweb.cloud/api/v1/dedicated/1051\"
```
- Параметр `-X` задает метод запроса. Для согласованности метод будет указан во всех примерах, даже если он явно не требуется для методов `GET`.
- Строки `-H` задают требуемые HTTP-заголовки.
- Примеры, для которых требуется объект JSON в теле запроса, передают требуемые данные через параметр `-d`.

Чтобы использовать приведенные примеры, не подставляя каждый раз в них свой токен, вы можете добавить токен один раз в переменные окружения в вашей консоли. Например, на `Linux` это можно сделать с помощью команды:

```
TIMEWEB_CLOUD_TOKEN=\"token\"
```

После этого токен будет автоматически подставляться в ваши запросы.

Обратите внимание, что все значения в этой документации являются примерами. Не полагайтесь на IDы операционных систем, тарифов и т.д., используемые в примерах. Используйте соответствующую конечную точку для получения значений перед созданием ресурсов.


## Версионирование
API построено согласно принципам [семантического версионирования](https://semver.org/lang/ru). Это значит, что мы гарантируем обратную совместимость всех изменений в пределах одной мажорной версии.

Мажорная версия каждой конечной точки обозначается в пути запроса, например, запрос `/api/v1/servers` указывает, что этот метод имеет версию 1.


*Automatically generated by the [OpenAPI Generator](https://openapi-generator.tech)*


## Requirements

Building the API client library requires:
1. Java 1.8+
2. Maven (3.8.3+)/Gradle (7.2+)

## Installation

To install the API client library to your local Maven repository, simply execute:

```shell
mvn clean install
```

To deploy it to a remote Maven repository instead, configure the settings of the repository and execute:

```shell
mvn clean deploy
```

Refer to the [OSSRH Guide](http://central.sonatype.org/pages/ossrh-guide.html) for more information.

### Maven users

Add this dependency to your project's POM:

```xml
<dependency>
  <groupId>org.openapitools</groupId>
  <artifactId>openapi-java-client</artifactId>
  <version>1.0.0</version>
  <scope>compile</scope>
</dependency>
```

### Gradle users

Add this dependency to your project's build file:

```groovy
  repositories {
    mavenCentral()     // Needed if the 'openapi-java-client' jar has been published to maven central.
    mavenLocal()       // Needed if the 'openapi-java-client' jar has been published to the local maven repo.
  }

  dependencies {
     implementation "org.openapitools:openapi-java-client:1.0.0"
  }
```

### Others

At first generate the JAR by executing:

```shell
mvn clean package
```

Then manually install the following JARs:

* `target/openapi-java-client-1.0.0.jar`
* `target/lib/*.jar`

## Getting Started

Please follow the [installation](#installation) instruction and execute the following Java code:

```java

// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.AccountApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    AccountApi apiInstance = new AccountApi(defaultClient);
    AddCountriesToAllowedListRequest addCountriesToAllowedListRequest = new AddCountriesToAllowedListRequest(); // AddCountriesToAllowedListRequest | 
    try {
      AddCountriesToAllowedList201Response result = apiInstance.addCountriesToAllowedList(addCountriesToAllowedListRequest);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling AccountApi#addCountriesToAllowedList");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}

```

## Documentation for API Endpoints

All URIs are relative to *https://api.timeweb.cloud*

Class | Method | HTTP request | Description
------------ | ------------- | ------------- | -------------
*AccountApi* | [**addCountriesToAllowedList**](docs/AccountApi.md#addCountriesToAllowedList) | **POST** /api/v1/auth/access/countries | Добавление стран в список разрешенных
*AccountApi* | [**addIPsToAllowedList**](docs/AccountApi.md#addIPsToAllowedList) | **POST** /api/v1/auth/access/ips | Добавление IP-адресов в список разрешенных
*AccountApi* | [**deleteCountriesFromAllowedList**](docs/AccountApi.md#deleteCountriesFromAllowedList) | **DELETE** /api/v1/auth/access/countries | Удаление стран из списка разрешенных
*AccountApi* | [**deleteIPsFromAllowedList**](docs/AccountApi.md#deleteIPsFromAllowedList) | **DELETE** /api/v1/auth/access/ips | Удаление IP-адресов из списка разрешенных
*AccountApi* | [**getAccountStatus**](docs/AccountApi.md#getAccountStatus) | **GET** /api/v1/account/status | Получение статуса аккаунта
*AccountApi* | [**getAuthAccessSettings**](docs/AccountApi.md#getAuthAccessSettings) | **GET** /api/v1/auth/access | Получить информацию о ограничениях авторизации пользователя
*AccountApi* | [**getCountries**](docs/AccountApi.md#getCountries) | **GET** /api/v1/auth/access/countries | Получение списка стран
*AccountApi* | [**getNotificationSettings**](docs/AccountApi.md#getNotificationSettings) | **GET** /api/v1/account/notification-settings | Получение настроек уведомлений аккаунта
*AccountApi* | [**updateAuthRestrictionsByCountries**](docs/AccountApi.md#updateAuthRestrictionsByCountries) | **POST** /api/v1/auth/access/countries/enabled | Включение/отключение ограничений по стране
*AccountApi* | [**updateAuthRestrictionsByIP**](docs/AccountApi.md#updateAuthRestrictionsByIP) | **POST** /api/v1/auth/access/ips/enabled | Включение/отключение ограничений по IP-адресу
*AccountApi* | [**updateNotificationSettings**](docs/AccountApi.md#updateNotificationSettings) | **PATCH** /api/v1/account/notification-settings | Изменение настроек уведомлений аккаунта
*AiAgentIntegrationsApi* | [**createAgentBotMaxBot**](docs/AiAgentIntegrationsApi.md#createAgentBotMaxBot) | **POST** /api/v1/cloud-ai/max-bots | Подключение бота MAX к агенту
*AiAgentIntegrationsApi* | [**createAgentBotTelegramBot**](docs/AiAgentIntegrationsApi.md#createAgentBotTelegramBot) | **POST** /api/v1/cloud-ai/bots | Подключение Telegram-бота к агенту
*AiAgentIntegrationsApi* | [**createAgentIntegrationCrisp**](docs/AiAgentIntegrationsApi.md#createAgentIntegrationCrisp) | **POST** /api/v1/cloud-ai/agent/{agent_id}/crisp | Подключение агента к Crisp
*AiAgentIntegrationsApi* | [**createAgentIntegrationJivo**](docs/AiAgentIntegrationsApi.md#createAgentIntegrationJivo) | **POST** /api/v1/cloud-ai/agent/{agent_id}/jivo | Подключение агента к Jivo
*AiAgentIntegrationsApi* | [**deleteAgentBotMaxBot**](docs/AiAgentIntegrationsApi.md#deleteAgentBotMaxBot) | **DELETE** /api/v1/cloud-ai/max-bots/{bot_id} | Отключение бота MAX
*AiAgentIntegrationsApi* | [**deleteAgentBotTelegramBot**](docs/AiAgentIntegrationsApi.md#deleteAgentBotTelegramBot) | **DELETE** /api/v1/cloud-ai/bots/{bot_id} | Отключение Telegram-бота
*AiAgentIntegrationsApi* | [**deleteAgentIntegrationCrisp**](docs/AiAgentIntegrationsApi.md#deleteAgentIntegrationCrisp) | **DELETE** /api/v1/cloud-ai/agent/{agent_id}/crisp | Отключение агента от Crisp
*AiAgentIntegrationsApi* | [**deleteAgentIntegrationJivo**](docs/AiAgentIntegrationsApi.md#deleteAgentIntegrationJivo) | **DELETE** /api/v1/cloud-ai/agent/{agent_id}/jivo | Отключение агента от Jivo
*AiAgentIntegrationsApi* | [**getAgentBotMaxBot**](docs/AiAgentIntegrationsApi.md#getAgentBotMaxBot) | **GET** /api/v1/cloud-ai/max-bots/{bot_id} | Получение информации о боте MAX
*AiAgentIntegrationsApi* | [**getAgentBotMaxBots**](docs/AiAgentIntegrationsApi.md#getAgentBotMaxBots) | **GET** /api/v1/cloud-ai/max-bots | Получение списка ботов MAX
*AiAgentIntegrationsApi* | [**getAgentBotMaxBotsByAgent**](docs/AiAgentIntegrationsApi.md#getAgentBotMaxBotsByAgent) | **GET** /api/v1/cloud-ai/agents/{agent_id}/max-bots | Получение списка ботов MAX агента
*AiAgentIntegrationsApi* | [**getAgentBotTelegramBot**](docs/AiAgentIntegrationsApi.md#getAgentBotTelegramBot) | **GET** /api/v1/cloud-ai/bots/{bot_id} | Получение информации о Telegram-боте
*AiAgentIntegrationsApi* | [**getAgentBotTelegramBots**](docs/AiAgentIntegrationsApi.md#getAgentBotTelegramBots) | **GET** /api/v1/cloud-ai/bots | Получение списка Telegram-ботов
*AiAgentIntegrationsApi* | [**getAgentBotTelegramBotsByAgent**](docs/AiAgentIntegrationsApi.md#getAgentBotTelegramBotsByAgent) | **GET** /api/v1/cloud-ai/agents/{agent_id}/bots | Получение списка Telegram-ботов агента
*AiAgentIntegrationsApi* | [**getAgentIntegrationCrisp**](docs/AiAgentIntegrationsApi.md#getAgentIntegrationCrisp) | **GET** /api/v1/cloud-ai/agent/{agent_id}/crisp | Получение интеграции агента с Crisp
*AiAgentIntegrationsApi* | [**getAgentIntegrationJivo**](docs/AiAgentIntegrationsApi.md#getAgentIntegrationJivo) | **GET** /api/v1/cloud-ai/agent/{agent_id}/jivo | Получение интеграции агента с Jivo
*AiAgentIntegrationsApi* | [**updateAgentBotMaxBot**](docs/AiAgentIntegrationsApi.md#updateAgentBotMaxBot) | **PATCH** /api/v1/cloud-ai/max-bots/{bot_id} | Изменение бота MAX
*AiAgentIntegrationsApi* | [**updateAgentBotTelegramBot**](docs/AiAgentIntegrationsApi.md#updateAgentBotTelegramBot) | **PATCH** /api/v1/cloud-ai/bots/{bot_id} | Изменение Telegram-бота
*AiAgentSkillsApi* | [**applyAgentSkillCatalogUpdate**](docs/AiAgentSkillsApi.md#applyAgentSkillCatalogUpdate) | **POST** /api/v1/cloud-ai/skills/{skill_id}/apply-catalog-update | Применение обновления навыка из каталога
*AiAgentSkillsApi* | [**connectAgentSkillsToAgent**](docs/AiAgentSkillsApi.md#connectAgentSkillsToAgent) | **POST** /api/v1/cloud-ai/agents/{agent_id}/skills/connect | Подключение нескольких навыков к агенту
*AiAgentSkillsApi* | [**createAgentSkill**](docs/AiAgentSkillsApi.md#createAgentSkill) | **POST** /api/v1/cloud-ai/skills | Создание навыка
*AiAgentSkillsApi* | [**deleteAgentSkill**](docs/AiAgentSkillsApi.md#deleteAgentSkill) | **DELETE** /api/v1/cloud-ai/skills/{skill_id} | Удаление навыка
*AiAgentSkillsApi* | [**disconnectAgentSkillFromAgent**](docs/AiAgentSkillsApi.md#disconnectAgentSkillFromAgent) | **DELETE** /api/v1/cloud-ai/agents/{agent_id}/skills/{skill_id} | Отключение навыка от агента
*AiAgentSkillsApi* | [**duplicateAgentSkill**](docs/AiAgentSkillsApi.md#duplicateAgentSkill) | **POST** /api/v1/cloud-ai/skills/{skill_id}/duplicate | Копирование навыка
*AiAgentSkillsApi* | [**getAgentSkill**](docs/AiAgentSkillsApi.md#getAgentSkill) | **GET** /api/v1/cloud-ai/skills/{skill_id} | Получение навыка
*AiAgentSkillsApi* | [**getAgentSkillCatalog**](docs/AiAgentSkillsApi.md#getAgentSkillCatalog) | **GET** /api/v1/cloud-ai/skill-catalog | Получение каталога навыков
*AiAgentSkillsApi* | [**getAgentSkillLibrary**](docs/AiAgentSkillsApi.md#getAgentSkillLibrary) | **GET** /api/v1/cloud-ai/skills | Получение списка навыков
*AiAgentSkillsApi* | [**getAgentSkillVersion**](docs/AiAgentSkillsApi.md#getAgentSkillVersion) | **GET** /api/v1/cloud-ai/skills/{skill_id}/versions/{version} | Получение версии навыка
*AiAgentSkillsApi* | [**getAgentSkillVersions**](docs/AiAgentSkillsApi.md#getAgentSkillVersions) | **GET** /api/v1/cloud-ai/skills/{skill_id}/versions | Получение истории версий навыка
*AiAgentSkillsApi* | [**getAgentSkillsForAgent**](docs/AiAgentSkillsApi.md#getAgentSkillsForAgent) | **GET** /api/v1/cloud-ai/agents/{agent_id}/skills | Получение навыков агента
*AiAgentSkillsApi* | [**installAgentSkillFromCatalog**](docs/AiAgentSkillsApi.md#installAgentSkillFromCatalog) | **POST** /api/v1/cloud-ai/skill-catalog/{catalog_item_id}/install | Установка навыка из каталога
*AiAgentSkillsApi* | [**installAndConnectAgentSkill**](docs/AiAgentSkillsApi.md#installAndConnectAgentSkill) | **POST** /api/v1/cloud-ai/agents/{agent_id}/skills/install-and-connect | Установка навыка из каталога и включение у агента
*AiAgentSkillsApi* | [**rollbackAgentSkillVersion**](docs/AiAgentSkillsApi.md#rollbackAgentSkillVersion) | **POST** /api/v1/cloud-ai/skills/{skill_id}/versions/{version}/rollback | Переключение навыка на версию из истории
*AiAgentSkillsApi* | [**setAgentSkillForAgent**](docs/AiAgentSkillsApi.md#setAgentSkillForAgent) | **PUT** /api/v1/cloud-ai/agents/{agent_id}/skills/{skill_id} | Включение и выключение навыка у агента
*AiAgentSkillsApi* | [**syncAgentSkillAgentsVersions**](docs/AiAgentSkillsApi.md#syncAgentSkillAgentsVersions) | **POST** /api/v1/cloud-ai/skills/{skill_id}/agents/sync-versions | Перевод всех агентов навыка на текущую версию
*AiAgentSkillsApi* | [**syncAgentSkillVersionsForAgent**](docs/AiAgentSkillsApi.md#syncAgentSkillVersionsForAgent) | **POST** /api/v1/cloud-ai/agents/{agent_id}/skills/sync-versions | Перевод всех навыков агента на текущие версии
*AiAgentSkillsApi* | [**updateAgentSkill**](docs/AiAgentSkillsApi.md#updateAgentSkill) | **PATCH** /api/v1/cloud-ai/skills/{skill_id} | Изменение навыка
*AiAgentSkillsApi* | [**updateAgentSkillVersionForAgent**](docs/AiAgentSkillsApi.md#updateAgentSkillVersionForAgent) | **POST** /api/v1/cloud-ai/agents/{agent_id}/skills/{skill_id}/update-version | Перевод агента на текущую версию навыка
*AiAgentsApi* | [**addAdditionalTokenPackage**](docs/AiAgentsApi.md#addAdditionalTokenPackage) | **POST** /api/v1/cloud-ai/agents/{id}/add-additional-token-package | Добавление дополнительного пакета токенов
*AiAgentsApi* | [**changeAgentModel**](docs/AiAgentsApi.md#changeAgentModel) | **PATCH** /api/v1/cloud-ai/agents/{id}/model | Смена модели AI агента
*AiAgentsApi* | [**createAgent**](docs/AiAgentsApi.md#createAgent) | **POST** /api/v1/cloud-ai/agents | Создание AI агента
*AiAgentsApi* | [**createAgentEntityLimit**](docs/AiAgentsApi.md#createAgentEntityLimit) | **POST** /api/v1/cloud-ai/agents/{id}/entity-limits | Создание лимита агента
*AiAgentsApi* | [**createAgentV2**](docs/AiAgentsApi.md#createAgentV2) | **POST** /api/v2/cloud-ai/agents | Создание AI агента
*AiAgentsApi* | [**deleteAgent**](docs/AiAgentsApi.md#deleteAgent) | **DELETE** /api/v1/cloud-ai/agents/{id} | Удаление AI агента
*AiAgentsApi* | [**deleteAgentEntityLimit**](docs/AiAgentsApi.md#deleteAgentEntityLimit) | **DELETE** /api/v1/cloud-ai/agents/{id}/entity-limits/{limit_id} | Удаление лимита агента
*AiAgentsApi* | [**exportAgentChatsCsv**](docs/AiAgentsApi.md#exportAgentChatsCsv) | **GET** /api/v1/cloud-ai/agents/{id}/chats/docs | Выгрузка чатов агента в CSV
*AiAgentsApi* | [**getAgent**](docs/AiAgentsApi.md#getAgent) | **GET** /api/v1/cloud-ai/agents/{id} | Получение AI агента
*AiAgentsApi* | [**getAgentChatList**](docs/AiAgentsApi.md#getAgentChatList) | **GET** /api/v1/cloud-ai/agents/{id}/chat-list | Получение списка чатов агента
*AiAgentsApi* | [**getAgentChatMessages**](docs/AiAgentsApi.md#getAgentChatMessages) | **GET** /api/v1/cloud-ai/agents/{id}/chat-list/{chat_id}/messages | Получение сообщений чата агента
*AiAgentsApi* | [**getAgentEntityLimit**](docs/AiAgentsApi.md#getAgentEntityLimit) | **GET** /api/v1/cloud-ai/agents/{id}/entity-limits/{limit_id} | Получение лимита агента
*AiAgentsApi* | [**getAgentEntityLimits**](docs/AiAgentsApi.md#getAgentEntityLimits) | **GET** /api/v1/cloud-ai/agents/{id}/entity-limits | Получение лимитов агента
*AiAgentsApi* | [**getAgentStatistics**](docs/AiAgentsApi.md#getAgentStatistics) | **GET** /api/v1/cloud-ai/agents/{id}/statistic | Получение статистики использования токенов агента
*AiAgentsApi* | [**getAgentV3**](docs/AiAgentsApi.md#getAgentV3) | **GET** /api/v3/cloud-ai/agents/{id} | Получение AI агента (v3)
*AiAgentsApi* | [**getAgents**](docs/AiAgentsApi.md#getAgents) | **GET** /api/v1/cloud-ai/agents | Получение списка AI агентов
*AiAgentsApi* | [**getAgentsV3**](docs/AiAgentsApi.md#getAgentsV3) | **GET** /api/v3/cloud-ai/agents | Получение списка AI агентов (v3)
*AiAgentsApi* | [**syncAgentEntityLimits**](docs/AiAgentsApi.md#syncAgentEntityLimits) | **PUT** /api/v1/cloud-ai/agents/{id}/entity-limits/sync | Синхронизация лимитов агента за период
*AiAgentsApi* | [**updateAgent**](docs/AiAgentsApi.md#updateAgent) | **PATCH** /api/v1/cloud-ai/agents/{id} | Обновление AI агента
*AiAgentsApi* | [**updateAgentEntityLimit**](docs/AiAgentsApi.md#updateAgentEntityLimit) | **PATCH** /api/v1/cloud-ai/agents/{id}/entity-limits/{limit_id} | Изменение лимита агента
*AiGatewayApi* | [**createAiKey**](docs/AiGatewayApi.md#createAiKey) | **POST** /api/v1/cloud-ai/ai-keys | Создание ключа AI Gateway
*AiGatewayApi* | [**createAiKeyLimit**](docs/AiGatewayApi.md#createAiKeyLimit) | **POST** /api/v1/cloud-ai/ai-keys/{key_id}/entity-limits | Создание лимита ключа AI Gateway
*AiGatewayApi* | [**deleteAiKey**](docs/AiGatewayApi.md#deleteAiKey) | **DELETE** /api/v1/cloud-ai/ai-keys/{key_id} | Удаление ключа AI Gateway
*AiGatewayApi* | [**deleteAiKeyLimit**](docs/AiGatewayApi.md#deleteAiKeyLimit) | **DELETE** /api/v1/cloud-ai/ai-keys/{key_id}/entity-limits/{limit_id} | Удаление лимита ключа AI Gateway
*AiGatewayApi* | [**getAiKeyCallsStatistic**](docs/AiGatewayApi.md#getAiKeyCallsStatistic) | **GET** /api/v1/cloud-ai/ai-keys/statistic/calls | Получение статистики запросов ключа AI Gateway
*AiGatewayApi* | [**getAiKeyLimit**](docs/AiGatewayApi.md#getAiKeyLimit) | **GET** /api/v1/cloud-ai/ai-keys/{key_id}/entity-limits/{limit_id} | Получение лимита ключа AI Gateway
*AiGatewayApi* | [**getAiKeyLimits**](docs/AiGatewayApi.md#getAiKeyLimits) | **GET** /api/v1/cloud-ai/ai-keys/{key_id}/entity-limits | Получение списка лимитов ключа AI Gateway
*AiGatewayApi* | [**getAiKeyModelsStatistic**](docs/AiGatewayApi.md#getAiKeyModelsStatistic) | **GET** /api/v1/cloud-ai/ai-keys/statistic/models | Получение списка моделей, использованных ключом AI Gateway
*AiGatewayApi* | [**getAiKeyTokenUsageStatistic**](docs/AiGatewayApi.md#getAiKeyTokenUsageStatistic) | **GET** /api/v1/cloud-ai/ai-keys/statistic/token-usage | Получение статистики расхода токенов ключа AI Gateway
*AiGatewayApi* | [**getAiKeys**](docs/AiGatewayApi.md#getAiKeys) | **GET** /api/v1/cloud-ai/ai-keys | Получение списка ключей AI Gateway
*AiGatewayApi* | [**regenerateAiKey**](docs/AiGatewayApi.md#regenerateAiKey) | **PUT** /api/v1/cloud-ai/ai-keys/{key_id}/regenerate | Перевыпуск ключа AI Gateway
*AiGatewayApi* | [**syncAiKeyLimits**](docs/AiGatewayApi.md#syncAiKeyLimits) | **PUT** /api/v1/cloud-ai/ai-keys/{key_id}/entity-limits/sync | Синхронизация лимитов ключа AI Gateway
*AiGatewayApi* | [**updateAiKey**](docs/AiGatewayApi.md#updateAiKey) | **PATCH** /api/v1/cloud-ai/ai-keys/{key_id} | Изменение ключа AI Gateway
*AiGatewayApi* | [**updateAiKeyLimit**](docs/AiGatewayApi.md#updateAiKeyLimit) | **PATCH** /api/v1/cloud-ai/ai-keys/{key_id}/entity-limits/{limit_id} | Изменение лимита ключа AI Gateway
*AiGatewayInferenceApi* | [**cancelAiGatewayBatch**](docs/AiGatewayInferenceApi.md#cancelAiGatewayBatch) | **POST** /v1/batches/{batch_id}/cancel | Отмена батча
*AiGatewayInferenceApi* | [**cancelAiGatewayResponse**](docs/AiGatewayInferenceApi.md#cancelAiGatewayResponse) | **POST** /v1/responses/{response_id}/cancel | Отмена фонового ответа (Responses API)
*AiGatewayInferenceApi* | [**createAiGatewayBatch**](docs/AiGatewayInferenceApi.md#createAiGatewayBatch) | **POST** /v1/batches | Создание батча
*AiGatewayInferenceApi* | [**createAiGatewayChatCompletion**](docs/AiGatewayInferenceApi.md#createAiGatewayChatCompletion) | **POST** /v1/chat/completions | Генерация ответа в диалоге (Chat Completions)
*AiGatewayInferenceApi* | [**createAiGatewayCompletion**](docs/AiGatewayInferenceApi.md#createAiGatewayCompletion) | **POST** /v1/completions | Продолжение текста (Completions)
*AiGatewayInferenceApi* | [**createAiGatewayEmbedding**](docs/AiGatewayInferenceApi.md#createAiGatewayEmbedding) | **POST** /v1/embeddings | Получение эмбеддингов
*AiGatewayInferenceApi* | [**createAiGatewayImage**](docs/AiGatewayInferenceApi.md#createAiGatewayImage) | **POST** /v1/images/generations | Генерация изображений
*AiGatewayInferenceApi* | [**createAiGatewayImageEdit**](docs/AiGatewayInferenceApi.md#createAiGatewayImageEdit) | **POST** /v1/images/edits | Редактирование изображений
*AiGatewayInferenceApi* | [**createAiGatewayResponse**](docs/AiGatewayInferenceApi.md#createAiGatewayResponse) | **POST** /v1/responses | Создание ответа (Responses API)
*AiGatewayInferenceApi* | [**createAiGatewaySpeech**](docs/AiGatewayInferenceApi.md#createAiGatewaySpeech) | **POST** /v1/audio/speech | Синтез речи
*AiGatewayInferenceApi* | [**createAiGatewayTranscription**](docs/AiGatewayInferenceApi.md#createAiGatewayTranscription) | **POST** /v1/audio/transcriptions | Распознавание речи
*AiGatewayInferenceApi* | [**deleteAiGatewayFile**](docs/AiGatewayInferenceApi.md#deleteAiGatewayFile) | **DELETE** /v1/files/{file_id} | Удаление файла
*AiGatewayInferenceApi* | [**deleteAiGatewayResponse**](docs/AiGatewayInferenceApi.md#deleteAiGatewayResponse) | **DELETE** /v1/responses/{response_id} | Удаление ответа (Responses API)
*AiGatewayInferenceApi* | [**downloadAiGatewayFileContent**](docs/AiGatewayInferenceApi.md#downloadAiGatewayFileContent) | **GET** /v1/files/{file_id}/content | Скачивание файла
*AiGatewayInferenceApi* | [**getAiGatewayBatch**](docs/AiGatewayInferenceApi.md#getAiGatewayBatch) | **GET** /v1/batches/{batch_id} | Получение батча
*AiGatewayInferenceApi* | [**getAiGatewayBatches**](docs/AiGatewayInferenceApi.md#getAiGatewayBatches) | **GET** /v1/batches | Получение списка батчей
*AiGatewayInferenceApi* | [**getAiGatewayFile**](docs/AiGatewayInferenceApi.md#getAiGatewayFile) | **GET** /v1/files/{file_id} | Получение информации о файле
*AiGatewayInferenceApi* | [**getAiGatewayModels**](docs/AiGatewayInferenceApi.md#getAiGatewayModels) | **GET** /v1/models | Получение списка моделей AI Gateway
*AiGatewayInferenceApi* | [**getAiGatewayResponse**](docs/AiGatewayInferenceApi.md#getAiGatewayResponse) | **GET** /v1/responses/{response_id} | Получение ответа (Responses API)
*AiGatewayInferenceApi* | [**uploadAiGatewayFile**](docs/AiGatewayInferenceApi.md#uploadAiGatewayFile) | **POST** /v1/files | Загрузка файла
*AiModelsApi* | [**getAgentsTokenPackages**](docs/AiModelsApi.md#getAgentsTokenPackages) | **GET** /api/v1/cloud-ai/token-packages/agents | Получение списка пакетов токенов для агентов
*AiModelsApi* | [**getAiModelParameters**](docs/AiModelsApi.md#getAiModelParameters) | **GET** /api/v3/cloud-ai/model-parameters | Получение справочника характеристик моделей
*AiModelsApi* | [**getAiModelTokenPackages**](docs/AiModelsApi.md#getAiModelTokenPackages) | **GET** /api/v1/cloud-ai/models/{id}/token-packages | Получение пакетов токенов модели
*AiModelsApi* | [**getAiProvider**](docs/AiModelsApi.md#getAiProvider) | **GET** /api/v1/cloud-ai/providers/{id} | Получение провайдера моделей
*AiModelsApi* | [**getAiProviders**](docs/AiModelsApi.md#getAiProviders) | **GET** /api/v1/cloud-ai/providers | Получение списка провайдеров моделей
*AiModelsApi* | [**getKnowledgebasesTokenPackages**](docs/AiModelsApi.md#getKnowledgebasesTokenPackages) | **GET** /api/v1/cloud-ai/token-packages/knowledge-bases | Получение списка пакетов токенов для баз знаний
*AiModelsApi* | [**getModels**](docs/AiModelsApi.md#getModels) | **GET** /api/v1/cloud-ai/models | Получение списка моделей (v1)
*AiModelsApi* | [**getModelsV3**](docs/AiModelsApi.md#getModelsV3) | **GET** /api/v3/cloud-ai/models | Получение списка моделей
*AiSolutionsApi* | [**addAiSolutionTelegramBot**](docs/AiSolutionsApi.md#addAiSolutionTelegramBot) | **POST** /api/v1/cloud-ai/solutions/{solution_id}/telegram/bots | Подключение Telegram-бота к AI-решению
*AiSolutionsApi* | [**approveAiSolutionTelegramPairing**](docs/AiSolutionsApi.md#approveAiSolutionTelegramPairing) | **POST** /api/v1/cloud-ai/solutions/{solution_id}/telegram/bots/{account_key}/pairing/approve | Подтверждение владельца Telegram-бота AI-решения
*AiSolutionsApi* | [**createAiSolution**](docs/AiSolutionsApi.md#createAiSolution) | **POST** /api/v1/cloud-ai/solutions | Создание AI-решения
*AiSolutionsApi* | [**deleteAiSolution**](docs/AiSolutionsApi.md#deleteAiSolution) | **DELETE** /api/v1/cloud-ai/solutions/{solution_id} | Удаление AI-решения
*AiSolutionsApi* | [**getAiSolution**](docs/AiSolutionsApi.md#getAiSolution) | **GET** /api/v1/cloud-ai/solutions/{solution_id} | Получение AI-решения
*AiSolutionsApi* | [**getAiSolutionChatFullHistory**](docs/AiSolutionsApi.md#getAiSolutionChatFullHistory) | **GET** /api/v1/cloud-ai/solutions/{solution_id}/chat/history | Получение всей истории чата AI-решения
*AiSolutionsApi* | [**getAiSolutionChatHistory**](docs/AiSolutionsApi.md#getAiSolutionChatHistory) | **GET** /api/v1/cloud-ai/solutions/{solution_id}/chat/conversations/{conversation_id}/messages | Получение истории разговора AI-решения
*AiSolutionsApi* | [**getAiSolutionChatStatus**](docs/AiSolutionsApi.md#getAiSolutionChatStatus) | **GET** /api/v1/cloud-ai/solutions/{solution_id}/chat/status | Получение статуса чата AI-решения
*AiSolutionsApi* | [**getAiSolutionMainChatHistory**](docs/AiSolutionsApi.md#getAiSolutionMainChatHistory) | **GET** /api/v1/cloud-ai/solutions/{solution_id}/chat/messages | Получение истории основного разговора AI-решения
*AiSolutionsApi* | [**listAiSolutionConversations**](docs/AiSolutionsApi.md#listAiSolutionConversations) | **GET** /api/v1/cloud-ai/solutions/{solution_id}/chat/conversations | Получение списка разговоров AI-решения
*AiSolutionsApi* | [**listAiSolutionTelegramBots**](docs/AiSolutionsApi.md#listAiSolutionTelegramBots) | **GET** /api/v1/cloud-ai/solutions/{solution_id}/telegram/bots | Получение списка Telegram-ботов AI-решения
*AiSolutionsApi* | [**listAiSolutionTypes**](docs/AiSolutionsApi.md#listAiSolutionTypes) | **GET** /api/v1/cloud-ai/solutions/types | Получение списка типов AI-решений
*AiSolutionsApi* | [**listAiSolutions**](docs/AiSolutionsApi.md#listAiSolutions) | **GET** /api/v1/cloud-ai/solutions | Получение списка AI-решений
*AiSolutionsApi* | [**regenerateAiSolutionAiKey**](docs/AiSolutionsApi.md#regenerateAiSolutionAiKey) | **POST** /api/v1/cloud-ai/solutions/{solution_id}/ai-key/regenerate | Перевыпуск ключа AI Gateway решения
*AiSolutionsApi* | [**removeAiSolutionTelegramBot**](docs/AiSolutionsApi.md#removeAiSolutionTelegramBot) | **DELETE** /api/v1/cloud-ai/solutions/{solution_id}/telegram/bots/{account_key} | Отключение Telegram-бота от AI-решения
*AiSolutionsApi* | [**resetAiSolutionChat**](docs/AiSolutionsApi.md#resetAiSolutionChat) | **POST** /api/v1/cloud-ai/solutions/{solution_id}/chat/reset | Сброс контекста разговора AI-решения
*AiSolutionsApi* | [**sendAiSolutionMessage**](docs/AiSolutionsApi.md#sendAiSolutionMessage) | **POST** /api/v1/cloud-ai/solutions/{solution_id}/chat/messages | Отправка сообщения агенту AI-решения
*AiSolutionsApi* | [**shutdownAiSolution**](docs/AiSolutionsApi.md#shutdownAiSolution) | **POST** /api/v1/cloud-ai/solutions/{solution_id}/shutdown | Выключение AI-решения
*AiSolutionsApi* | [**startAiSolution**](docs/AiSolutionsApi.md#startAiSolution) | **POST** /api/v1/cloud-ai/solutions/{solution_id}/start | Запуск AI-решения
*AiSolutionsApi* | [**stopAiSolutionChat**](docs/AiSolutionsApi.md#stopAiSolutionChat) | **POST** /api/v1/cloud-ai/solutions/{solution_id}/chat/stop | Остановка хода агента AI-решения
*AiSolutionsApi* | [**streamAiSolutionChat**](docs/AiSolutionsApi.md#streamAiSolutionChat) | **POST** /api/v1/cloud-ai/solutions/{solution_id}/chat/stream | Отправка сообщения агенту AI-решения с потоковым ответом
*AiSolutionsApi* | [**updateAiSolution**](docs/AiSolutionsApi.md#updateAiSolution) | **PATCH** /api/v1/cloud-ai/solutions/{solution_id} | Изменение AI-решения
*AppsApi* | [**addProvider**](docs/AppsApi.md#addProvider) | **POST** /api/v1/vcs-provider | Привязка vcs провайдера
*AppsApi* | [**createApp**](docs/AppsApi.md#createApp) | **POST** /api/v1/apps | Создание приложения
*AppsApi* | [**createAppV2**](docs/AppsApi.md#createAppV2) | **POST** /api/v2/apps | Создание приложения (v2)
*AppsApi* | [**createDeploy**](docs/AppsApi.md#createDeploy) | **POST** /api/v1/apps/{app_id}/deploy | Запуск деплоя приложения
*AppsApi* | [**deleteApp**](docs/AppsApi.md#deleteApp) | **DELETE** /api/v1/apps/{app_id} | Удаление приложения
*AppsApi* | [**deleteProvider**](docs/AppsApi.md#deleteProvider) | **DELETE** /api/v1/vcs-provider/{provider_id} | Отвязка vcs провайдера от аккаунта
*AppsApi* | [**deployAction**](docs/AppsApi.md#deployAction) | **POST** /api/v1/apps/{app_id}/deploy/{deploy_id}/stop | Остановка деплоя приложения
*AppsApi* | [**getApp**](docs/AppsApi.md#getApp) | **GET** /api/v1/apps/{app_id} | Получение приложения по id
*AppsApi* | [**getAppDeploys**](docs/AppsApi.md#getAppDeploys) | **GET** /api/v1/apps/{app_id}/deploys | Получение списка деплоев приложения
*AppsApi* | [**getAppLogs**](docs/AppsApi.md#getAppLogs) | **GET** /api/v1/apps/{app_id}/logs | Получение логов приложения
*AppsApi* | [**getAppStatistics**](docs/AppsApi.md#getAppStatistics) | **GET** /api/v1/apps/{app_id}/statistics | Получение статистики приложения
*AppsApi* | [**getApps**](docs/AppsApi.md#getApps) | **GET** /api/v1/apps | Получение списка приложений
*AppsApi* | [**getAppsPresets**](docs/AppsApi.md#getAppsPresets) | **GET** /api/v1/presets/apps | Получение списка доступных тарифов для приложения
*AppsApi* | [**getBranches**](docs/AppsApi.md#getBranches) | **GET** /api/v1/vcs-provider/{provider_id}/repository/{repository_id} | Получение списка веток репозитория
*AppsApi* | [**getCommits**](docs/AppsApi.md#getCommits) | **GET** /api/v1/vcs-provider/{provider_id}/repository/{repository_id}/branch | Получение списка коммитов ветки репозитория
*AppsApi* | [**getDeployLogs**](docs/AppsApi.md#getDeployLogs) | **GET** /api/v1/apps/{app_id}/deploy/{deploy_id}/logs | Получение логов деплоя приложения
*AppsApi* | [**getDeploySettings**](docs/AppsApi.md#getDeploySettings) | **GET** /api/v1/deploy-settings/apps | Получение списка дефолтных настроек деплоя для приложения
*AppsApi* | [**getFrameworks**](docs/AppsApi.md#getFrameworks) | **GET** /api/v1/frameworks/apps | Получение списка доступных фреймворков для приложения
*AppsApi* | [**getProviders**](docs/AppsApi.md#getProviders) | **GET** /api/v1/vcs-provider | Получение списка vcs провайдеров
*AppsApi* | [**getRepositories**](docs/AppsApi.md#getRepositories) | **GET** /api/v1/vcs-provider/{provider_id} | Получение списка репозиториев vcs провайдера
*AppsApi* | [**updateAppSettings**](docs/AppsApi.md#updateAppSettings) | **PATCH** /api/v1/apps/{app_id} | Изменение настроек приложения
*AppsApi* | [**updateAppState**](docs/AppsApi.md#updateAppState) | **PATCH** /api/v1/apps/{app_id}/action/{action} | Изменение состояния приложения
*BalancersApi* | [**addIPsToBalancer**](docs/BalancersApi.md#addIPsToBalancer) | **POST** /api/v1/balancers/{balancer_id}/ips | Добавление IP-адресов к балансировщику
*BalancersApi* | [**createBalancer**](docs/BalancersApi.md#createBalancer) | **POST** /api/v1/balancers | Создание бaлансировщика
*BalancersApi* | [**createBalancerRule**](docs/BalancersApi.md#createBalancerRule) | **POST** /api/v1/balancers/{balancer_id}/rules | Создание правила для балансировщика
*BalancersApi* | [**deleteBalancer**](docs/BalancersApi.md#deleteBalancer) | **DELETE** /api/v1/balancers/{balancer_id} | Удаление балансировщика
*BalancersApi* | [**deleteBalancerRule**](docs/BalancersApi.md#deleteBalancerRule) | **DELETE** /api/v1/balancers/{balancer_id}/rules/{rule_id} | Удаление правила для балансировщика
*BalancersApi* | [**deleteIPsFromBalancer**](docs/BalancersApi.md#deleteIPsFromBalancer) | **DELETE** /api/v1/balancers/{balancer_id}/ips | Удаление IP-адресов из балансировщика
*BalancersApi* | [**getBalancer**](docs/BalancersApi.md#getBalancer) | **GET** /api/v1/balancers/{balancer_id} | Получение бaлансировщика
*BalancersApi* | [**getBalancerIPs**](docs/BalancersApi.md#getBalancerIPs) | **GET** /api/v1/balancers/{balancer_id}/ips | Получение списка IP-адресов балансировщика
*BalancersApi* | [**getBalancerRules**](docs/BalancersApi.md#getBalancerRules) | **GET** /api/v1/balancers/{balancer_id}/rules | Получение правил балансировщика
*BalancersApi* | [**getBalancers**](docs/BalancersApi.md#getBalancers) | **GET** /api/v1/balancers | Получение списка всех бaлансировщиков
*BalancersApi* | [**getBalancersPresets**](docs/BalancersApi.md#getBalancersPresets) | **GET** /api/v1/presets/balancers | Получение списка тарифов для балансировщика
*BalancersApi* | [**updateBalancer**](docs/BalancersApi.md#updateBalancer) | **PATCH** /api/v1/balancers/{balancer_id} | Обновление балансировщика
*BalancersApi* | [**updateBalancerRule**](docs/BalancersApi.md#updateBalancerRule) | **PATCH** /api/v1/balancers/{balancer_id}/rules/{rule_id} | Обновление правила для балансировщика
*CdnApi* | [**addCdnCertificate**](docs/CdnApi.md#addCdnCertificate) | **POST** /api/v1/cdn/certificates | Загрузка собственного сертификата CDN
*CdnApi* | [**archiveCdnCertificateTask**](docs/CdnApi.md#archiveCdnCertificateTask) | **POST** /api/v1/cdn/certificates/tasks/{task_id}/archive | Архивация задачи на выпуск сертификата
*CdnApi* | [**clearCdnResourceCache**](docs/CdnApi.md#clearCdnResourceCache) | **POST** /api/v1/cdn/http-resources/{resource_id}/clear-cache | Очистка кэша CDN-ресурса
*CdnApi* | [**createCdnResource**](docs/CdnApi.md#createCdnResource) | **POST** /api/v1/cdn/http-resources | Создание CDN-ресурса
*CdnApi* | [**deleteCdnCertificate**](docs/CdnApi.md#deleteCdnCertificate) | **DELETE** /api/v1/cdn/certificates/{certificate_id} | Удаление сертификата CDN
*CdnApi* | [**deleteCdnResource**](docs/CdnApi.md#deleteCdnResource) | **DELETE** /api/v1/cdn/http-resources/{resource_id} | Удаление CDN-ресурса
*CdnApi* | [**getCdnCertificateTasks**](docs/CdnApi.md#getCdnCertificateTasks) | **GET** /api/v1/cdn/certificates/tasks | Получение списка задач на выпуск сертификатов
*CdnApi* | [**getCdnCertificates**](docs/CdnApi.md#getCdnCertificates) | **GET** /api/v1/cdn/certificates | Получение списка сертификатов CDN
*CdnApi* | [**getCdnOriginNodes**](docs/CdnApi.md#getCdnOriginNodes) | **GET** /api/v1/cdn/nodes/origin | Получение списка подсетей узлов CDN
*CdnApi* | [**getCdnPresets**](docs/CdnApi.md#getCdnPresets) | **GET** /api/v1/cdn/presets | Получение списка тарифов CDN
*CdnApi* | [**getCdnResource**](docs/CdnApi.md#getCdnResource) | **GET** /api/v1/cdn/http-resources/{resource_id} | Получение CDN-ресурса
*CdnApi* | [**getCdnResourceConfiguration**](docs/CdnApi.md#getCdnResourceConfiguration) | **GET** /api/v1/cdn/http-resources/{resource_id}/configuration | Получение конфигурации CDN-ресурса
*CdnApi* | [**getCdnResourceNodes**](docs/CdnApi.md#getCdnResourceNodes) | **GET** /api/v1/cdn/nodes/http-resources/{resource_id} | Получение списка раздающих узлов CDN-ресурса
*CdnApi* | [**getCdnResourceStatistics**](docs/CdnApi.md#getCdnResourceStatistics) | **GET** /api/v1/cdn/http-resources/{resource_id}/statistics | Получение статистики CDN-ресурса
*CdnApi* | [**getCdnResources**](docs/CdnApi.md#getCdnResources) | **GET** /api/v1/cdn/http-resources | Получение списка CDN-ресурсов
*CdnApi* | [**issueCdnCertificate**](docs/CdnApi.md#issueCdnCertificate) | **POST** /api/v1/cdn/certificates/issue | Выпуск сертификата Let&#39;s Encrypt для CDN-ресурса
*CdnApi* | [**preloadCdnResourceCache**](docs/CdnApi.md#preloadCdnResourceCache) | **POST** /api/v1/cdn/http-resources/{resource_id}/preload-cache | Предварительная загрузка кэша CDN-ресурса
*CdnApi* | [**resumeCdnResource**](docs/CdnApi.md#resumeCdnResource) | **POST** /api/v1/cdn/http-resources/{resource_id}/resume | Возобновление раздачи CDN-ресурса
*CdnApi* | [**suspendCdnResource**](docs/CdnApi.md#suspendCdnResource) | **POST** /api/v1/cdn/http-resources/{resource_id}/suspend | Приостановка раздачи CDN-ресурса
*CdnApi* | [**updateCdnResource**](docs/CdnApi.md#updateCdnResource) | **PATCH** /api/v1/cdn/http-resources/{resource_id} | Изменение CDN-ресурса
*ContainerRegistryApi* | [**createRegistry**](docs/ContainerRegistryApi.md#createRegistry) | **POST** /api/v1/container-registry | Создание реестра
*ContainerRegistryApi* | [**deleteRegistry**](docs/ContainerRegistryApi.md#deleteRegistry) | **DELETE** /api/v1/container-registry/{registry_id} | Удаление реестра
*ContainerRegistryApi* | [**getRegistries**](docs/ContainerRegistryApi.md#getRegistries) | **GET** /api/v1/container-registry | Получение списка реестров контейнеров
*ContainerRegistryApi* | [**getRegistry**](docs/ContainerRegistryApi.md#getRegistry) | **GET** /api/v1/container-registry/{registry_id} | Получение информации о реестре
*ContainerRegistryApi* | [**getRegistryGcScanReport**](docs/ContainerRegistryApi.md#getRegistryGcScanReport) | **GET** /api/v1/container-registry/{registry_id}/gc-scans/{scan_id}/report | Скачивание текстового отчёта сканирования реестра
*ContainerRegistryApi* | [**getRegistryGcScans**](docs/ContainerRegistryApi.md#getRegistryGcScans) | **GET** /api/v1/container-registry/{registry_id}/gc-scans | Получение истории сканирований реестра
*ContainerRegistryApi* | [**getRegistryPresets**](docs/ContainerRegistryApi.md#getRegistryPresets) | **GET** /api/v1/container-registry/presets | Получение списка тарифов
*ContainerRegistryApi* | [**getRegistryRepositories**](docs/ContainerRegistryApi.md#getRegistryRepositories) | **GET** /api/v1/container-registry/{registry_id}/repositories | Получение списка репозиториев
*ContainerRegistryApi* | [**getRegistryRepositoriesTags**](docs/ContainerRegistryApi.md#getRegistryRepositoriesTags) | **GET** /api/v1/container-registry/{registry_id}/repositories/tags | Получение списка репозиториев и их тегов
*ContainerRegistryApi* | [**getRegistryRetentionRules**](docs/ContainerRegistryApi.md#getRegistryRetentionRules) | **GET** /api/v1/container-registry/{registry_id}/retention-rules | Получение правил политики удаления образов
*ContainerRegistryApi* | [**startRegistryGcScan**](docs/ContainerRegistryApi.md#startRegistryGcScan) | **POST** /api/v1/container-registry/{registry_id}/gc-scans | Запуск ручного сканирования реестра
*ContainerRegistryApi* | [**updateRegistry**](docs/ContainerRegistryApi.md#updateRegistry) | **PATCH** /api/v1/container-registry/{registry_id} | Обновление информации о реестре
*ContainerRegistryApi* | [**updateRegistryRetentionRules**](docs/ContainerRegistryApi.md#updateRegistryRetentionRules) | **PUT** /api/v1/container-registry/{registry_id}/retention-rules | Сохранение правил политики удаления образов
*DatabasesApi* | [**createDatabaseBackup**](docs/DatabasesApi.md#createDatabaseBackup) | **POST** /api/v1/dbs/{db_id}/backups | Создание бэкапа базы данных
*DatabasesApi* | [**createDatabaseBackupDownloadUrl**](docs/DatabasesApi.md#createDatabaseBackupDownloadUrl) | **POST** /api/v1/dbs/{db_id}/backups/{backup_id}/download-url | Получение ссылки для скачивания бэкапа базы данных
*DatabasesApi* | [**createDatabaseCluster**](docs/DatabasesApi.md#createDatabaseCluster) | **POST** /api/v1/databases | Создание кластера базы данных
*DatabasesApi* | [**createDatabaseInstance**](docs/DatabasesApi.md#createDatabaseInstance) | **POST** /api/v1/databases/{db_cluster_id}/instances | Создание инстанса базы данных
*DatabasesApi* | [**createDatabaseS3Backup**](docs/DatabasesApi.md#createDatabaseS3Backup) | **POST** /api/v2/databases/{db_id}/backups | Создание S3-бэкапа базы данных
*DatabasesApi* | [**createDatabaseUser**](docs/DatabasesApi.md#createDatabaseUser) | **POST** /api/v1/databases/{db_cluster_id}/admins | Создание пользователя базы данных
*DatabasesApi* | [**deleteDatabaseBackup**](docs/DatabasesApi.md#deleteDatabaseBackup) | **DELETE** /api/v1/dbs/{db_id}/backups/{backup_id} | Удаление бэкапа базы данных
*DatabasesApi* | [**deleteDatabaseCluster**](docs/DatabasesApi.md#deleteDatabaseCluster) | **DELETE** /api/v1/databases/{db_cluster_id} | Удаление кластера базы данных
*DatabasesApi* | [**deleteDatabaseInstance**](docs/DatabasesApi.md#deleteDatabaseInstance) | **DELETE** /api/v1/databases/{db_cluster_id}/instances/{instance_id} | Удаление инстанса базы данных
*DatabasesApi* | [**deleteDatabaseS3Backup**](docs/DatabasesApi.md#deleteDatabaseS3Backup) | **DELETE** /api/v2/databases/{db_id}/backups/{backup_id} | Удаление S3-бэкапа базы данных
*DatabasesApi* | [**deleteDatabaseUser**](docs/DatabasesApi.md#deleteDatabaseUser) | **DELETE** /api/v1/databases/{db_cluster_id}/admins/{admin_id} | Удаление пользователя базы данных
*DatabasesApi* | [**getDatabaseAutoBackupsSettings**](docs/DatabasesApi.md#getDatabaseAutoBackupsSettings) | **GET** /api/v1/dbs/{db_id}/auto-backups | Получение настроек автобэкапов базы данных
*DatabasesApi* | [**getDatabaseBackup**](docs/DatabasesApi.md#getDatabaseBackup) | **GET** /api/v1/dbs/{db_id}/backups/{backup_id} | Получение бэкапа базы данных
*DatabasesApi* | [**getDatabaseBackups**](docs/DatabasesApi.md#getDatabaseBackups) | **GET** /api/v1/dbs/{db_id}/backups | Список бэкапов базы данных
*DatabasesApi* | [**getDatabaseCluster**](docs/DatabasesApi.md#getDatabaseCluster) | **GET** /api/v1/databases/{db_cluster_id} | Получение кластера базы данных
*DatabasesApi* | [**getDatabaseClusterReplicas**](docs/DatabasesApi.md#getDatabaseClusterReplicas) | **GET** /api/v1/databases/{db_cluster_id}/replicas | Получение списка реплик кластера базы данных
*DatabasesApi* | [**getDatabaseClusterTypes**](docs/DatabasesApi.md#getDatabaseClusterTypes) | **GET** /api/v1/database-types | Получение списка типов кластеров баз данных
*DatabasesApi* | [**getDatabaseClusters**](docs/DatabasesApi.md#getDatabaseClusters) | **GET** /api/v1/databases | Получение списка кластеров баз данных
*DatabasesApi* | [**getDatabaseConfigurators**](docs/DatabasesApi.md#getDatabaseConfigurators) | **GET** /api/v1/configurator/databases | Получение списка конфигураторов баз данных
*DatabasesApi* | [**getDatabaseDefaultParameters**](docs/DatabasesApi.md#getDatabaseDefaultParameters) | **GET** /api/v1/dbs/default-parameters | Получение рекомендуемых значений параметров баз данных
*DatabasesApi* | [**getDatabaseInstance**](docs/DatabasesApi.md#getDatabaseInstance) | **GET** /api/v1/databases/{db_cluster_id}/instances/{instance_id} | Получение инстанса базы данных
*DatabasesApi* | [**getDatabaseInstances**](docs/DatabasesApi.md#getDatabaseInstances) | **GET** /api/v1/databases/{db_cluster_id}/instances | Получение списка инстансов баз данных
*DatabasesApi* | [**getDatabaseParameters**](docs/DatabasesApi.md#getDatabaseParameters) | **GET** /api/v1/dbs/parameters | Получение списка параметров баз данных
*DatabasesApi* | [**getDatabasePreset**](docs/DatabasesApi.md#getDatabasePreset) | **GET** /api/v2/dbs/presets/{preset_id} | Получение тарифа для базы данных
*DatabasesApi* | [**getDatabasePrivileges**](docs/DatabasesApi.md#getDatabasePrivileges) | **GET** /api/v1/databases/{db_cluster_id}/privileges | Получение привилегий кластера базы данных
*DatabasesApi* | [**getDatabaseS3Backup**](docs/DatabasesApi.md#getDatabaseS3Backup) | **GET** /api/v2/databases/{db_id}/backups/{backup_id} | Получение S3-бэкапа базы данных
*DatabasesApi* | [**getDatabaseS3Backups**](docs/DatabasesApi.md#getDatabaseS3Backups) | **GET** /api/v2/databases/{db_id}/backups | Список S3-бэкапов базы данных
*DatabasesApi* | [**getDatabaseUser**](docs/DatabasesApi.md#getDatabaseUser) | **GET** /api/v1/databases/{db_cluster_id}/admins/{admin_id} | Получение пользователя базы данных
*DatabasesApi* | [**getDatabaseUsers**](docs/DatabasesApi.md#getDatabaseUsers) | **GET** /api/v1/databases/{db_cluster_id}/admins | Получение списка пользователей базы данных
*DatabasesApi* | [**getDatabasesPresets**](docs/DatabasesApi.md#getDatabasesPresets) | **GET** /api/v2/presets/dbs | Получение списка тарифов для баз данных
*DatabasesApi* | [**performDatabaseClusterAction**](docs/DatabasesApi.md#performDatabaseClusterAction) | **POST** /api/v1/databases/{db_cluster_id}/action | Выполнение действия над кластером базы данных
*DatabasesApi* | [**restoreDatabaseFromBackup**](docs/DatabasesApi.md#restoreDatabaseFromBackup) | **PUT** /api/v1/dbs/{db_id}/backups/{backup_id} | Восстановление базы данных из бэкапа
*DatabasesApi* | [**updateDatabaseAutoBackupsSettings**](docs/DatabasesApi.md#updateDatabaseAutoBackupsSettings) | **PATCH** /api/v1/dbs/{db_id}/auto-backups | Изменение настроек автобэкапов базы данных
*DatabasesApi* | [**updateDatabaseBackup**](docs/DatabasesApi.md#updateDatabaseBackup) | **PATCH** /api/v1/dbs/{db_id}/backups/{backup_id} | Изменение комментария к бэкапу базы данных
*DatabasesApi* | [**updateDatabaseCluster**](docs/DatabasesApi.md#updateDatabaseCluster) | **PATCH** /api/v1/databases/{db_cluster_id} | Изменение кластера базы данных
*DatabasesApi* | [**updateDatabaseClusterV2**](docs/DatabasesApi.md#updateDatabaseClusterV2) | **PATCH** /api/v2/databases/{db_cluster_id} | Изменение кластера базы данных (v2)
*DatabasesApi* | [**updateDatabaseInstance**](docs/DatabasesApi.md#updateDatabaseInstance) | **PATCH** /api/v1/databases/{db_cluster_id}/instances/{instance_id} | Изменение инстанса базы данных
*DatabasesApi* | [**updateDatabaseS3Backup**](docs/DatabasesApi.md#updateDatabaseS3Backup) | **PATCH** /api/v2/databases/{db_id}/backups/{backup_id} | Изменение комментария S3-бэкапа базы данных
*DatabasesApi* | [**updateDatabaseUser**](docs/DatabasesApi.md#updateDatabaseUser) | **PATCH** /api/v1/databases/{db_cluster_id}/admins/{admin_id} | Изменение пользователя базы данных
*DedicatedServersApi* | [**createDedicatedServer**](docs/DedicatedServersApi.md#createDedicatedServer) | **POST** /api/v1/dedicated-servers | Создание выделенного сервера
*DedicatedServersApi* | [**deleteDedicatedServer**](docs/DedicatedServersApi.md#deleteDedicatedServer) | **DELETE** /api/v1/dedicated-servers/{dedicated_id} | Удаление выделенного сервера
*DedicatedServersApi* | [**getDedicatedServer**](docs/DedicatedServersApi.md#getDedicatedServer) | **GET** /api/v1/dedicated-servers/{dedicated_id} | Получение выделенного сервера
*DedicatedServersApi* | [**getDedicatedServerPresetAdditionalServices**](docs/DedicatedServersApi.md#getDedicatedServerPresetAdditionalServices) | **GET** /api/v1/presets/dedicated-servers/{preset_id}/additional-services | Получение дополнительных услуг для выделенного сервера
*DedicatedServersApi* | [**getDedicatedServers**](docs/DedicatedServersApi.md#getDedicatedServers) | **GET** /api/v1/dedicated-servers | Получение списка выделенных серверов
*DedicatedServersApi* | [**getDedicatedServersPresets**](docs/DedicatedServersApi.md#getDedicatedServersPresets) | **GET** /api/v1/presets/dedicated-servers | Получение списка тарифов для выделенного сервера
*DedicatedServersApi* | [**updateDedicatedServer**](docs/DedicatedServersApi.md#updateDedicatedServer) | **PATCH** /api/v1/dedicated-servers/{dedicated_id} | Обновление выделенного сервера
*DomainsApi* | [**addDomain**](docs/DomainsApi.md#addDomain) | **POST** /api/v1/add-domain/{fqdn} | Добавление домена на аккаунт
*DomainsApi* | [**addSubdomain**](docs/DomainsApi.md#addSubdomain) | **POST** /api/v1/domains/{fqdn}/subdomains/{subdomain} | Добавление поддомена
*DomainsApi* | [**checkDomain**](docs/DomainsApi.md#checkDomain) | **GET** /api/v1/check-domain/{fqdn} | Проверить, доступен ли домен для регистрации
*DomainsApi* | [**createDomainDNSRecord**](docs/DomainsApi.md#createDomainDNSRecord) | **POST** /api/v1/domains/{fqdn}/dns-records | Добавить информацию о DNS-записи для домена или поддомена
*DomainsApi* | [**createDomainDNSRecordV2**](docs/DomainsApi.md#createDomainDNSRecordV2) | **POST** /api/v2/domains/{fqdn}/dns-records | Добавить информацию о DNS-записи для домена или поддомена
*DomainsApi* | [**createDomainRequest**](docs/DomainsApi.md#createDomainRequest) | **POST** /api/v1/domains-requests | Создание заявки на регистрацию/продление/трансфер домена
*DomainsApi* | [**createPerson**](docs/DomainsApi.md#createPerson) | **POST** /api/v1/persons | Создание администратора доменов
*DomainsApi* | [**deleteDomain**](docs/DomainsApi.md#deleteDomain) | **DELETE** /api/v1/domains/{fqdn} | Удаление домена
*DomainsApi* | [**deleteDomainDNSRecord**](docs/DomainsApi.md#deleteDomainDNSRecord) | **DELETE** /api/v1/domains/{fqdn}/dns-records/{record_id} | Удалить информацию о DNS-записи для домена или поддомена
*DomainsApi* | [**deleteDomainDNSRecordV2**](docs/DomainsApi.md#deleteDomainDNSRecordV2) | **DELETE** /api/v2/domains/{fqdn}/dns-records/{record_id} | Удалить информацию о DNS-записи для домена или поддомена
*DomainsApi* | [**deletePerson**](docs/DomainsApi.md#deletePerson) | **DELETE** /api/v1/persons/{person_id} | Удаление администратора доменов
*DomainsApi* | [**deleteSubdomain**](docs/DomainsApi.md#deleteSubdomain) | **DELETE** /api/v1/domains/{fqdn}/subdomains/{subdomain} | Удаление поддомена
*DomainsApi* | [**getDomain**](docs/DomainsApi.md#getDomain) | **GET** /api/v1/domains/{fqdn} | Получение информации о домене
*DomainsApi* | [**getDomainDNSRecords**](docs/DomainsApi.md#getDomainDNSRecords) | **GET** /api/v1/domains/{fqdn}/dns-records | Получить информацию обо всех пользовательских DNS-записях домена или поддомена
*DomainsApi* | [**getDomainDNSRecordsV2**](docs/DomainsApi.md#getDomainDNSRecordsV2) | **GET** /api/v2/domains/{fqdn}/dns-records | Получить информацию обо всех пользовательских DNS-записях домена или поддомена
*DomainsApi* | [**getDomainDefaultDNSRecords**](docs/DomainsApi.md#getDomainDefaultDNSRecords) | **GET** /api/v1/domains/{fqdn}/default-dns-records | Получить информацию обо всех DNS-записях по умолчанию домена или поддомена
*DomainsApi* | [**getDomainNameServers**](docs/DomainsApi.md#getDomainNameServers) | **GET** /api/v1/domains/{fqdn}/name-servers | Получение списка name-серверов домена
*DomainsApi* | [**getDomainRequest**](docs/DomainsApi.md#getDomainRequest) | **GET** /api/v1/domains-requests/{request_id} | Получение заявки на регистрацию/продление/трансфер домена
*DomainsApi* | [**getDomainRequests**](docs/DomainsApi.md#getDomainRequests) | **GET** /api/v1/domains-requests | Получение списка заявок на регистрацию/продление/трансфер домена
*DomainsApi* | [**getDomains**](docs/DomainsApi.md#getDomains) | **GET** /api/v1/domains | Получение списка всех доменов
*DomainsApi* | [**getPerson**](docs/DomainsApi.md#getPerson) | **GET** /api/v1/persons/{person_id} | Получение администратора доменов
*DomainsApi* | [**getPersons**](docs/DomainsApi.md#getPersons) | **GET** /api/v1/persons | Получение списка администраторов доменов
*DomainsApi* | [**getTLD**](docs/DomainsApi.md#getTLD) | **GET** /api/v1/tlds/{tld_id} | Получить информацию о доменной зоне по ID
*DomainsApi* | [**getTLDs**](docs/DomainsApi.md#getTLDs) | **GET** /api/v1/tlds | Получить информацию о доменных зонах
*DomainsApi* | [**updateDomainAutoProlongation**](docs/DomainsApi.md#updateDomainAutoProlongation) | **PATCH** /api/v1/domains/{fqdn} | Включение/выключение автопродления домена
*DomainsApi* | [**updateDomainDNSRecord**](docs/DomainsApi.md#updateDomainDNSRecord) | **PATCH** /api/v1/domains/{fqdn}/dns-records/{record_id} | Обновить информацию о DNS-записи домена или поддомена
*DomainsApi* | [**updateDomainDNSRecordV2**](docs/DomainsApi.md#updateDomainDNSRecordV2) | **PATCH** /api/v2/domains/{fqdn}/dns-records/{record_id} | Обновить информацию о DNS-записи домена или поддомена
*DomainsApi* | [**updateDomainNameServers**](docs/DomainsApi.md#updateDomainNameServers) | **PUT** /api/v1/domains/{fqdn}/name-servers | Изменение name-серверов домена
*DomainsApi* | [**updateDomainRequest**](docs/DomainsApi.md#updateDomainRequest) | **PATCH** /api/v1/domains-requests/{request_id} | Оплата/обновление заявки на регистрацию/продление/трансфер домена
*DomainsApi* | [**updatePerson**](docs/DomainsApi.md#updatePerson) | **PUT** /api/v1/persons/{person_id} | Обновление контактных данных администратора доменов
*FirewallApi* | [**addResourceToGroup**](docs/FirewallApi.md#addResourceToGroup) | **POST** /api/v1/firewall/groups/{group_id}/resources/{resource_id} | Линковка ресурса в firewall group
*FirewallApi* | [**createGroup**](docs/FirewallApi.md#createGroup) | **POST** /api/v1/firewall/groups | Создание группы правил
*FirewallApi* | [**createGroupRule**](docs/FirewallApi.md#createGroupRule) | **POST** /api/v1/firewall/groups/{group_id}/rules | Создание firewall правила
*FirewallApi* | [**deleteGroup**](docs/FirewallApi.md#deleteGroup) | **DELETE** /api/v1/firewall/groups/{group_id} | Удаление группы правил
*FirewallApi* | [**deleteGroupRule**](docs/FirewallApi.md#deleteGroupRule) | **DELETE** /api/v1/firewall/groups/{group_id}/rules/{rule_id} | Удаление firewall правила
*FirewallApi* | [**deleteResourceFromGroup**](docs/FirewallApi.md#deleteResourceFromGroup) | **DELETE** /api/v1/firewall/groups/{group_id}/resources/{resource_id} | Отлинковка ресурса из firewall group
*FirewallApi* | [**getGroup**](docs/FirewallApi.md#getGroup) | **GET** /api/v1/firewall/groups/{group_id} | Получение информации о группе правил
*FirewallApi* | [**getGroupResources**](docs/FirewallApi.md#getGroupResources) | **GET** /api/v1/firewall/groups/{group_id}/resources | Получение слинкованных ресурсов
*FirewallApi* | [**getGroupRule**](docs/FirewallApi.md#getGroupRule) | **GET** /api/v1/firewall/groups/{group_id}/rules/{rule_id} | Получение информации о правиле
*FirewallApi* | [**getGroupRules**](docs/FirewallApi.md#getGroupRules) | **GET** /api/v1/firewall/groups/{group_id}/rules | Получение списка правил
*FirewallApi* | [**getGroups**](docs/FirewallApi.md#getGroups) | **GET** /api/v1/firewall/groups | Получение групп правил
*FirewallApi* | [**getRulesForResource**](docs/FirewallApi.md#getRulesForResource) | **GET** /api/v1/firewall/service/{resource_type}/{resource_id} | Получение групп правил для ресурса
*FirewallApi* | [**updateGroup**](docs/FirewallApi.md#updateGroup) | **PATCH** /api/v1/firewall/groups/{group_id} | Обновление группы правил
*FirewallApi* | [**updateGroupRule**](docs/FirewallApi.md#updateGroupRule) | **PATCH** /api/v1/firewall/groups/{group_id}/rules/{rule_id} | Обновление firewall правила
*FloatingIpApi* | [**bindFloatingIp**](docs/FloatingIpApi.md#bindFloatingIp) | **POST** /api/v1/floating-ips/{floating_ip_id}/bind | Привязать IP к сервису
*FloatingIpApi* | [**createFloatingIp**](docs/FloatingIpApi.md#createFloatingIp) | **POST** /api/v1/floating-ips | Создание плавающего IP
*FloatingIpApi* | [**deleteFloatingIP**](docs/FloatingIpApi.md#deleteFloatingIP) | **DELETE** /api/v1/floating-ips/{floating_ip_id} | Удаление плавающего IP по ID
*FloatingIpApi* | [**getFloatingIp**](docs/FloatingIpApi.md#getFloatingIp) | **GET** /api/v1/floating-ips/{floating_ip_id} | Получение плавающего IP
*FloatingIpApi* | [**getFloatingIps**](docs/FloatingIpApi.md#getFloatingIps) | **GET** /api/v1/floating-ips | Получение списка плавающих IP
*FloatingIpApi* | [**unbindFloatingIp**](docs/FloatingIpApi.md#unbindFloatingIp) | **POST** /api/v1/floating-ips/{floating_ip_id}/unbind | Отвязать IP от сервиса
*FloatingIpApi* | [**updateFloatingIP**](docs/FloatingIpApi.md#updateFloatingIP) | **PATCH** /api/v1/floating-ips/{floating_ip_id} | Изменение плавающего IP по ID
*ImagesApi* | [**createImage**](docs/ImagesApi.md#createImage) | **POST** /api/v1/images | Создание образа
*ImagesApi* | [**createImageDownloadUrl**](docs/ImagesApi.md#createImageDownloadUrl) | **POST** /api/v1/images/{image_id}/download-url | Создание ссылки на скачивание образа
*ImagesApi* | [**deleteImage**](docs/ImagesApi.md#deleteImage) | **DELETE** /api/v1/images/{image_id} | Удаление образа
*ImagesApi* | [**deleteImageDownloadURL**](docs/ImagesApi.md#deleteImageDownloadURL) | **DELETE** /api/v1/images/{image_id}/download-url/{image_url_id} | Удаление ссылки на образ
*ImagesApi* | [**getImage**](docs/ImagesApi.md#getImage) | **GET** /api/v1/images/{image_id} | Получение информации о образе
*ImagesApi* | [**getImageDownloadURL**](docs/ImagesApi.md#getImageDownloadURL) | **GET** /api/v1/images/{image_id}/download-url/{image_url_id} | Получение информации о ссылке на скачивание образа
*ImagesApi* | [**getImageDownloadURLs**](docs/ImagesApi.md#getImageDownloadURLs) | **GET** /api/v1/images/{image_id}/download-url | Получение информации о ссылках на скачивание образов
*ImagesApi* | [**getImages**](docs/ImagesApi.md#getImages) | **GET** /api/v1/images | Получение списка образов
*ImagesApi* | [**updateImage**](docs/ImagesApi.md#updateImage) | **PATCH** /api/v1/images/{image_id} | Обновление информации о образе
*ImagesApi* | [**uploadImage**](docs/ImagesApi.md#uploadImage) | **POST** /api/v1/images/{image_id} | Загрузка образа
*KnowledgeBasesApi* | [**addAdditionalTokenPackageToKnowledgebase**](docs/KnowledgeBasesApi.md#addAdditionalTokenPackageToKnowledgebase) | **POST** /api/v1/cloud-ai/knowledge-bases/{id}/add-additional-token-package | Покупка дополнительных пакетов токенов
*KnowledgeBasesApi* | [**createKnowledgebase**](docs/KnowledgeBasesApi.md#createKnowledgebase) | **POST** /api/v1/cloud-ai/knowledge-bases | Создание базы знаний
*KnowledgeBasesApi* | [**createKnowledgebaseDocument**](docs/KnowledgeBasesApi.md#createKnowledgebaseDocument) | **POST** /api/v1/cloud-ai/knowledge-bases/{id}/documents | Добавление документа по ссылке
*KnowledgeBasesApi* | [**deleteDocument**](docs/KnowledgeBasesApi.md#deleteDocument) | **DELETE** /api/v1/cloud-ai/knowledge-bases/{id}/documents/{document_id} | Удаление документа из базы знаний
*KnowledgeBasesApi* | [**deleteKnowledgebase**](docs/KnowledgeBasesApi.md#deleteKnowledgebase) | **DELETE** /api/v1/cloud-ai/knowledge-bases/{id} | Удаление базы знаний
*KnowledgeBasesApi* | [**downloadDocument**](docs/KnowledgeBasesApi.md#downloadDocument) | **GET** /api/v1/cloud-ai/knowledge-bases/{id}/documents/{document_id}/download | Скачивание файла документа
*KnowledgeBasesApi* | [**getKnowledgebase**](docs/KnowledgeBasesApi.md#getKnowledgebase) | **GET** /api/v1/cloud-ai/knowledge-bases/{id} | Получение базы знаний со списком документов
*KnowledgeBasesApi* | [**getKnowledgebaseDocumentsV2**](docs/KnowledgeBasesApi.md#getKnowledgebaseDocumentsV2) | **GET** /api/v2/cloud-ai/knowledge-bases/{id}/documents | Получение списка документов базы знаний
*KnowledgeBasesApi* | [**getKnowledgebaseV3**](docs/KnowledgeBasesApi.md#getKnowledgebaseV3) | **GET** /api/v3/cloud-ai/knowledge-bases/{id} | Получение базы знаний
*KnowledgeBasesApi* | [**getKnowledgebases**](docs/KnowledgeBasesApi.md#getKnowledgebases) | **GET** /api/v1/cloud-ai/knowledge-bases | Получение списка баз знаний (v1)
*KnowledgeBasesApi* | [**getKnowledgebasesV2**](docs/KnowledgeBasesApi.md#getKnowledgebasesV2) | **GET** /api/v2/cloud-ai/knowledge-bases | Получение списка баз знаний (v2)
*KnowledgeBasesApi* | [**getKnowledgebasesV3**](docs/KnowledgeBasesApi.md#getKnowledgebasesV3) | **GET** /api/v3/cloud-ai/knowledge-bases | Получение списка баз знаний
*KnowledgeBasesApi* | [**linkKnowledgebaseToAgent**](docs/KnowledgeBasesApi.md#linkKnowledgebaseToAgent) | **POST** /api/v1/cloud-ai/knowledge-bases/{id}/link/{agent_id} | Привязка базы знаний к агенту
*KnowledgeBasesApi* | [**reindexDocument**](docs/KnowledgeBasesApi.md#reindexDocument) | **POST** /api/v1/cloud-ai/knowledge-bases/{id}/documents/{document_id}/reindex | Переиндексация документа
*KnowledgeBasesApi* | [**unlinkKnowledgebaseFromAgent**](docs/KnowledgeBasesApi.md#unlinkKnowledgebaseFromAgent) | **DELETE** /api/v1/cloud-ai/knowledge-bases/{id}/link/{agent_id} | Отвязка базы знаний от агента
*KnowledgeBasesApi* | [**updateKnowledgebase**](docs/KnowledgeBasesApi.md#updateKnowledgebase) | **PATCH** /api/v1/cloud-ai/knowledge-bases/{id} | Изменение базы знаний
*KnowledgeBasesApi* | [**updateKnowledgebaseAgentLink**](docs/KnowledgeBasesApi.md#updateKnowledgebaseAgentLink) | **PATCH** /api/v1/cloud-ai/knowledge-bases/{id}/link/{agent_id} | Изменение режима поиска по базе знаний для агента
*KnowledgeBasesApi* | [**updateKnowledgebaseDocument**](docs/KnowledgeBasesApi.md#updateKnowledgebaseDocument) | **PATCH** /api/v1/cloud-ai/knowledge-bases/{id}/documents/{document_id} | Изменение документа
*KnowledgeBasesApi* | [**uploadFilesToKnowledgebase**](docs/KnowledgeBasesApi.md#uploadFilesToKnowledgebase) | **POST** /api/v1/cloud-ai/knowledge-bases/{id}/upload | Загрузка файлов в базу знаний
*KubernetesApi* | [**createCluster**](docs/KubernetesApi.md#createCluster) | **POST** /api/v1/k8s/clusters | Создание кластера
*KubernetesApi* | [**createClusterNodeGroup**](docs/KubernetesApi.md#createClusterNodeGroup) | **POST** /api/v1/k8s/clusters/{cluster_id}/groups | Создание группы нод
*KubernetesApi* | [**deleteCluster**](docs/KubernetesApi.md#deleteCluster) | **DELETE** /api/v1/k8s/clusters/{cluster_id} | Удаление кластера
*KubernetesApi* | [**deleteClusterNode**](docs/KubernetesApi.md#deleteClusterNode) | **DELETE** /api/v1/k8s/clusters/{cluster_id}/nodes/{node_id} | Удаление ноды
*KubernetesApi* | [**deleteClusterNodeGroup**](docs/KubernetesApi.md#deleteClusterNodeGroup) | **DELETE** /api/v1/k8s/clusters/{cluster_id}/groups/{group_id} | Удаление группы нод
*KubernetesApi* | [**deleteKubernetesAddons**](docs/KubernetesApi.md#deleteKubernetesAddons) | **DELETE** /api/v1/k8s/clusters/{cluster_id}/addons/{addon_id} | Удаление дополнения
*KubernetesApi* | [**getCluster**](docs/KubernetesApi.md#getCluster) | **GET** /api/v1/k8s/clusters/{cluster_id} | Получение информации о кластере
*KubernetesApi* | [**getClusterKubeconfig**](docs/KubernetesApi.md#getClusterKubeconfig) | **GET** /api/v1/k8s/clusters/{cluster_id}/kubeconfig | Получение файла kubeconfig
*KubernetesApi* | [**getClusterNodeGroup**](docs/KubernetesApi.md#getClusterNodeGroup) | **GET** /api/v1/k8s/clusters/{cluster_id}/groups/{group_id} | Получение информации о группе нод
*KubernetesApi* | [**getClusterNodeGroups**](docs/KubernetesApi.md#getClusterNodeGroups) | **GET** /api/v1/k8s/clusters/{cluster_id}/groups | Получение групп нод кластера
*KubernetesApi* | [**getClusterNodes**](docs/KubernetesApi.md#getClusterNodes) | **GET** /api/v1/k8s/clusters/{cluster_id}/nodes | Получение списка нод
*KubernetesApi* | [**getClusterNodesFromGroup**](docs/KubernetesApi.md#getClusterNodesFromGroup) | **GET** /api/v1/k8s/clusters/{cluster_id}/groups/{group_id}/nodes | Получение списка нод, принадлежащих группе
*KubernetesApi* | [**getClusters**](docs/KubernetesApi.md#getClusters) | **GET** /api/v1/k8s/clusters | Получение списка кластеров
*KubernetesApi* | [**getK8SNetworkDrivers**](docs/KubernetesApi.md#getK8SNetworkDrivers) | **GET** /api/v1/k8s/network-drivers | Получение списка сетевых драйверов k8s
*KubernetesApi* | [**getK8SVersions**](docs/KubernetesApi.md#getK8SVersions) | **GET** /api/v1/k8s/k8s-versions | Получение списка версий k8s
*KubernetesApi* | [**getKubernetesAddons**](docs/KubernetesApi.md#getKubernetesAddons) | **GET** /api/v1/k8s/clusters/{cluster_id}/addons | Получение списка установленных дополнений
*KubernetesApi* | [**getKubernetesAddonsConfig**](docs/KubernetesApi.md#getKubernetesAddonsConfig) | **GET** /api/v1/k8s/clusters/{cluster_id}/addons-configs | Получение списка конфигураций дополнений
*KubernetesApi* | [**getKubernetesPresets**](docs/KubernetesApi.md#getKubernetesPresets) | **GET** /api/v1/presets/k8s | Получение списка тарифов
*KubernetesApi* | [**increaseCountOfNodesInGroup**](docs/KubernetesApi.md#increaseCountOfNodesInGroup) | **POST** /api/v1/k8s/clusters/{cluster_id}/groups/{group_id}/nodes | Увеличение количества нод в группе на указанное количество
*KubernetesApi* | [**postKubernetesAddons**](docs/KubernetesApi.md#postKubernetesAddons) | **POST** /api/v1/k8s/clusters/{cluster_id}/addons | Установка дополнения
*KubernetesApi* | [**postKubernetesAddonsUpdate**](docs/KubernetesApi.md#postKubernetesAddonsUpdate) | **POST** /api/v1/k8s/clusters/{cluster_id}/addons/{addon_id} | Изменение конфигурации дополнения
*KubernetesApi* | [**reduceCountOfNodesInGroup**](docs/KubernetesApi.md#reduceCountOfNodesInGroup) | **DELETE** /api/v1/k8s/clusters/{cluster_id}/groups/{group_id}/nodes | Уменьшение количества нод в группе на указанное количество
*KubernetesApi* | [**updateCluster**](docs/KubernetesApi.md#updateCluster) | **PATCH** /api/v1/k8s/clusters/{cluster_id} | Обновление информации о кластере
*KubernetesApi* | [**updateClusterVersion**](docs/KubernetesApi.md#updateClusterVersion) | **PATCH** /api/v1/k8s/clusters/{cluster_id}/versions/update | Обновление версии кластера
*LocationsApi* | [**getLocations**](docs/LocationsApi.md#getLocations) | **GET** /api/v2/locations | Получение списка локаций
*MailApi* | [**createDomainMailbox**](docs/MailApi.md#createDomainMailbox) | **POST** /api/v1/mail/domains/{domain} | Создание почтового ящика
*MailApi* | [**createDomainMailboxV2**](docs/MailApi.md#createDomainMailboxV2) | **POST** /api/v2/mail/domains/{domain} | Создание почтового ящика
*MailApi* | [**createMultipleDomainMailboxes**](docs/MailApi.md#createMultipleDomainMailboxes) | **POST** /api/v1/mail/domains/{domain}/batch | Множественное создание почтовых ящиков
*MailApi* | [**createMultipleDomainMailboxesV2**](docs/MailApi.md#createMultipleDomainMailboxesV2) | **POST** /api/v2/mail/domains/{domain}/batch | Множественное создание почтовых ящиков
*MailApi* | [**deleteMailbox**](docs/MailApi.md#deleteMailbox) | **DELETE** /api/v1/mail/domains/{domain}/mailboxes/{mailbox} | Удаление почтового ящика
*MailApi* | [**getAllMailboxesV2**](docs/MailApi.md#getAllMailboxesV2) | **GET** /api/v2/mail | Получение списка всех почтовых ящиков аккаунта
*MailApi* | [**getDomainMailInfo**](docs/MailApi.md#getDomainMailInfo) | **GET** /api/v1/mail/domains/{domain}/info | Получение почтовой информации о домене
*MailApi* | [**getDomainMailboxes**](docs/MailApi.md#getDomainMailboxes) | **GET** /api/v1/mail/domains/{domain} | Получение списка почтовых ящиков домена
*MailApi* | [**getMailbox**](docs/MailApi.md#getMailbox) | **GET** /api/v1/mail/domains/{domain}/mailboxes/{mailbox} | Получение почтового ящика
*MailApi* | [**getMailboxV2**](docs/MailApi.md#getMailboxV2) | **GET** /api/v2/mail/domains/{domain}/mailboxes/{mailbox} | Получение почтового ящика
*MailApi* | [**getMailboxes**](docs/MailApi.md#getMailboxes) | **GET** /api/v1/mail | Получение списка почтовых ящиков аккаунта
*MailApi* | [**updateDomainMailInfo**](docs/MailApi.md#updateDomainMailInfo) | **PATCH** /api/v1/mail/domains/{domain}/info | Изменение почтовой информации о домене
*MailApi* | [**updateMailbox**](docs/MailApi.md#updateMailbox) | **PATCH** /api/v1/mail/domains/{domain}/mailboxes/{mailbox} | Изменение почтового ящика
*MailApi* | [**updateMailboxV2**](docs/MailApi.md#updateMailboxV2) | **PATCH** /api/v2/mail/domains/{domain}/mailboxes/{mailbox} | Изменение почтового ящика
*McpApi* | [**connectAgentToolToAgent**](docs/McpApi.md#connectAgentToolToAgent) | **POST** /api/v1/cloud-ai/agents/{agent_id}/tools | Подключение MCP-инструмента к агенту
*McpApi* | [**createAgentTool**](docs/McpApi.md#createAgentTool) | **POST** /api/v1/cloud-ai/tools | Подключение собственного MCP-сервера
*McpApi* | [**deleteAgentTool**](docs/McpApi.md#deleteAgentTool) | **DELETE** /api/v1/cloud-ai/tools/{id} | Удаление MCP-инструмента
*McpApi* | [**deleteMcpSearchSession**](docs/McpApi.md#deleteMcpSearchSession) | **DELETE** /api/v1/mcp/search | Завершение сессии сервера MCP с поиском инструментов
*McpApi* | [**deleteMcpSession**](docs/McpApi.md#deleteMcpSession) | **DELETE** /api/v1/mcp | Завершение сессии сервера MCP
*McpApi* | [**disconnectAgentToolFromAgent**](docs/McpApi.md#disconnectAgentToolFromAgent) | **DELETE** /api/v1/cloud-ai/agents/{agent_id}/tools/{tool_id} | Отключение MCP-инструмента от агента
*McpApi* | [**getAgentTool**](docs/McpApi.md#getAgentTool) | **GET** /api/v1/cloud-ai/tools/{id} | Получение MCP-инструмента
*McpApi* | [**getAgentToolOAuth2AuthorizeUrl**](docs/McpApi.md#getAgentToolOAuth2AuthorizeUrl) | **GET** /api/v1/cloud-ai/tools/oauth2/authorize-url/{tool_id} | Получение ссылки на OAuth2-авторизацию инструмента
*McpApi* | [**getAgentToolTemplatePrices**](docs/McpApi.md#getAgentToolTemplatePrices) | **GET** /api/v1/cloud-ai/tools/templates/prices | Получение цен системных инструментов
*McpApi* | [**getAgentToolTemplates**](docs/McpApi.md#getAgentToolTemplates) | **GET** /api/v1/cloud-ai/tools/templates/marketplace | Получение шаблонов MCP-инструментов из маркетплейса
*McpApi* | [**getAgentTools**](docs/McpApi.md#getAgentTools) | **GET** /api/v1/cloud-ai/tools | Получение списка MCP-инструментов
*McpApi* | [**getAgentToolsByAgent**](docs/McpApi.md#getAgentToolsByAgent) | **GET** /api/v1/cloud-ai/agents/{agent_id}/tools | Получение MCP-инструментов агента
*McpApi* | [**installAgentToolFromTemplate**](docs/McpApi.md#installAgentToolFromTemplate) | **POST** /api/v1/cloud-ai/tools/install | Установка MCP-инструмента из маркетплейса
*McpApi* | [**openMcpSearchStream**](docs/McpApi.md#openMcpSearchStream) | **GET** /api/v1/mcp/search | Открытие потока событий сервера MCP с поиском инструментов
*McpApi* | [**openMcpStream**](docs/McpApi.md#openMcpStream) | **GET** /api/v1/mcp | Открытие потока событий сервера MCP
*McpApi* | [**refreshAgentToolMethods**](docs/McpApi.md#refreshAgentToolMethods) | **POST** /api/v1/cloud-ai/tools/{id}/refresh-methods | Обновление списка методов MCP-инструмента
*McpApi* | [**sendMcpMessage**](docs/McpApi.md#sendMcpMessage) | **POST** /api/v1/mcp | Отправка JSON-RPC-сообщения серверу MCP
*McpApi* | [**sendMcpSearchMessage**](docs/McpApi.md#sendMcpSearchMessage) | **POST** /api/v1/mcp/search | Отправка JSON-RPC-сообщения серверу MCP с поиском инструментов
*McpApi* | [**updateAgentTool**](docs/McpApi.md#updateAgentTool) | **PUT** /api/v1/cloud-ai/tools/{id} | Изменение MCP-инструмента
*McpApi* | [**updateAgentToolConnection**](docs/McpApi.md#updateAgentToolConnection) | **PUT** /api/v1/cloud-ai/agents/{agent_id}/tools/{tool_id} | Изменение разрешённых методов MCP-инструмента у агента
*NetworkDrivesApi* | [**createNetworkDrive**](docs/NetworkDrivesApi.md#createNetworkDrive) | **POST** /api/v1/network-drives | Создание сетевого диска
*NetworkDrivesApi* | [**deleteNetworkDrive**](docs/NetworkDrivesApi.md#deleteNetworkDrive) | **DELETE** /api/v1/network-drives/{network_drive_id} | Удаление сетевого диска по идентификатору
*NetworkDrivesApi* | [**getNetworkDrive**](docs/NetworkDrivesApi.md#getNetworkDrive) | **GET** /api/v1/network-drives/{network_drive_id} | Получение сетевого диска
*NetworkDrivesApi* | [**getNetworkDrives**](docs/NetworkDrivesApi.md#getNetworkDrives) | **GET** /api/v1/network-drives | Получение списка cетевых дисков
*NetworkDrivesApi* | [**getNetworkDrivesAvailableResources**](docs/NetworkDrivesApi.md#getNetworkDrivesAvailableResources) | **GET** /api/v1/network-drives/available-resources | Получение списка сервисов доступных для подключения диска
*NetworkDrivesApi* | [**getNetworkDrivesPresets**](docs/NetworkDrivesApi.md#getNetworkDrivesPresets) | **GET** /api/v1/presets/network-drives | Получение списка доступных тарифов для сетевого диска
*NetworkDrivesApi* | [**mountNetworkDrive**](docs/NetworkDrivesApi.md#mountNetworkDrive) | **POST** /api/v1/network-drives/{network_drive_id}/mount | Подключить сетевой диск к сервису
*NetworkDrivesApi* | [**unmountNetworkDrive**](docs/NetworkDrivesApi.md#unmountNetworkDrive) | **POST** /api/v1/network-drives/{network_drive_id}/unmount | Отключить сетевой диск от сервиса
*NetworkDrivesApi* | [**updateNetworkDrive**](docs/NetworkDrivesApi.md#updateNetworkDrive) | **PATCH** /api/v1/network-drives/{network_drive_id} | Изменение сетевого диска по ID
*PaymentsApi* | [**getAccountDeductions**](docs/PaymentsApi.md#getAccountDeductions) | **GET** /api/v1/account/charges | Получение истории списаний
*PaymentsApi* | [**getFinances**](docs/PaymentsApi.md#getFinances) | **GET** /api/v1/account/finances | Получение платежной информации
*PaymentsApi* | [**getServicePrices**](docs/PaymentsApi.md#getServicePrices) | **GET** /api/v1/account/services/cost | Получение стоимости сервисов
*ProjectsApi* | [**addBalancerToProject**](docs/ProjectsApi.md#addBalancerToProject) | **POST** /api/v1/projects/{project_id}/resources/balancers | Добавление балансировщика в проект
*ProjectsApi* | [**addClusterToProject**](docs/ProjectsApi.md#addClusterToProject) | **POST** /api/v1/projects/{project_id}/resources/clusters | Добавление кластера в проект
*ProjectsApi* | [**addDatabaseToProject**](docs/ProjectsApi.md#addDatabaseToProject) | **POST** /api/v1/projects/{project_id}/resources/databases | Добавление базы данных в проект
*ProjectsApi* | [**addDedicatedServerToProject**](docs/ProjectsApi.md#addDedicatedServerToProject) | **POST** /api/v1/projects/{project_id}/resources/dedicated | Добавление выделенного сервера в проект
*ProjectsApi* | [**addServerToProject**](docs/ProjectsApi.md#addServerToProject) | **POST** /api/v1/projects/{project_id}/resources/servers | Добавление сервера в проект
*ProjectsApi* | [**addStorageToProject**](docs/ProjectsApi.md#addStorageToProject) | **POST** /api/v1/projects/{project_id}/resources/buckets | Добавление хранилища в проект
*ProjectsApi* | [**createProject**](docs/ProjectsApi.md#createProject) | **POST** /api/v1/projects | Создание проекта
*ProjectsApi* | [**deleteProject**](docs/ProjectsApi.md#deleteProject) | **DELETE** /api/v1/projects/{project_id} | Удаление проекта
*ProjectsApi* | [**getAccountBalancers**](docs/ProjectsApi.md#getAccountBalancers) | **GET** /api/v1/projects/resources/balancers | Получение списка всех балансировщиков на аккаунте
*ProjectsApi* | [**getAccountClusters**](docs/ProjectsApi.md#getAccountClusters) | **GET** /api/v1/projects/resources/clusters | Получение списка всех кластеров на аккаунте
*ProjectsApi* | [**getAccountDatabases**](docs/ProjectsApi.md#getAccountDatabases) | **GET** /api/v1/projects/resources/databases | Получение списка всех баз данных на аккаунте
*ProjectsApi* | [**getAccountDedicatedServers**](docs/ProjectsApi.md#getAccountDedicatedServers) | **GET** /api/v1/projects/resources/dedicated | Получение списка всех выделенных серверов на аккаунте
*ProjectsApi* | [**getAccountServers**](docs/ProjectsApi.md#getAccountServers) | **GET** /api/v1/projects/resources/servers | Получение списка всех серверов на аккаунте
*ProjectsApi* | [**getAccountStorages**](docs/ProjectsApi.md#getAccountStorages) | **GET** /api/v1/projects/resources/buckets | Получение списка всех хранилищ на аккаунте
*ProjectsApi* | [**getAllProjectResources**](docs/ProjectsApi.md#getAllProjectResources) | **GET** /api/v1/projects/{project_id}/resources | Получение всех ресурсов проекта
*ProjectsApi* | [**getProject**](docs/ProjectsApi.md#getProject) | **GET** /api/v1/projects/{project_id} | Получение проекта по ID
*ProjectsApi* | [**getProjectBalancers**](docs/ProjectsApi.md#getProjectBalancers) | **GET** /api/v1/projects/{project_id}/resources/balancers | Получение списка балансировщиков проекта
*ProjectsApi* | [**getProjectClusters**](docs/ProjectsApi.md#getProjectClusters) | **GET** /api/v1/projects/{project_id}/resources/clusters | Получение списка кластеров проекта
*ProjectsApi* | [**getProjectDatabases**](docs/ProjectsApi.md#getProjectDatabases) | **GET** /api/v1/projects/{project_id}/resources/databases | Получение списка баз данных проекта
*ProjectsApi* | [**getProjectDedicatedServers**](docs/ProjectsApi.md#getProjectDedicatedServers) | **GET** /api/v1/projects/{project_id}/resources/dedicated | Получение списка выделенных серверов проекта
*ProjectsApi* | [**getProjectServers**](docs/ProjectsApi.md#getProjectServers) | **GET** /api/v1/projects/{project_id}/resources/servers | Получение списка серверов проекта
*ProjectsApi* | [**getProjectStorages**](docs/ProjectsApi.md#getProjectStorages) | **GET** /api/v1/projects/{project_id}/resources/buckets | Получение списка хранилищ проекта
*ProjectsApi* | [**getProjects**](docs/ProjectsApi.md#getProjects) | **GET** /api/v1/projects | Получение списка проектов
*ProjectsApi* | [**transferResourceToAnotherProject**](docs/ProjectsApi.md#transferResourceToAnotherProject) | **PUT** /api/v1/projects/{project_id}/resources/transfer | Перенести ресурс в другой проект
*ProjectsApi* | [**updateProject**](docs/ProjectsApi.md#updateProject) | **PUT** /api/v1/projects/{project_id} | Изменение проекта
*RoutersApi* | [**addNetworks**](docs/RoutersApi.md#addNetworks) | **POST** /api/v1/routers/{router_id}/networks | Подключение сетей к роутеру
*RoutersApi* | [**createRouter**](docs/RoutersApi.md#createRouter) | **POST** /api/v1/routers | Создание роутера
*RoutersApi* | [**deleteDnat**](docs/RoutersApi.md#deleteDnat) | **DELETE** /api/v1/routers/{router_id}/dnat-rules/{dnat_id} | Удаление правила проброса портов
*RoutersApi* | [**deleteRouter**](docs/RoutersApi.md#deleteRouter) | **DELETE** /api/v1/routers/{router_id} | Удаление роутера
*RoutersApi* | [**deleteRouterNat**](docs/RoutersApi.md#deleteRouterNat) | **DELETE** /api/v1/routers/{router_id}/networks/{network_name}/nat | Выключение NAT для сети
*RoutersApi* | [**deleteRouterNetwork**](docs/RoutersApi.md#deleteRouterNetwork) | **DELETE** /api/v1/routers/{router_id}/networks/{network_name} | Удаление сети из роутера
*RoutersApi* | [**deleteStaticRoute**](docs/RoutersApi.md#deleteStaticRoute) | **DELETE** /api/v1/routers/{router_id}/static-routes/{static_route_id} | Удаление статического маршрута
*RoutersApi* | [**getAvailableStaticRoutes**](docs/RoutersApi.md#getAvailableStaticRoutes) | **GET** /api/v1/routers/{router_id}/static-routes/available | Получение доступных подсетей для статических маршрутов
*RoutersApi* | [**getDnat**](docs/RoutersApi.md#getDnat) | **GET** /api/v1/routers/{router_id}/dnat-rules | Получение списка правил проброса портов
*RoutersApi* | [**getDnatRule**](docs/RoutersApi.md#getDnatRule) | **GET** /api/v1/routers/{router_id}/dnat-rules/{dnat_id} | Получение правила проброса портов
*RoutersApi* | [**getNetworks**](docs/RoutersApi.md#getNetworks) | **GET** /api/v1/routers/{router_id}/networks | Получение списка сетей роутера
*RoutersApi* | [**getRouter**](docs/RoutersApi.md#getRouter) | **GET** /api/v1/routers/{router_id} | Получение информации о роутере
*RoutersApi* | [**getRouterAvailableNetworks**](docs/RoutersApi.md#getRouterAvailableNetworks) | **GET** /api/v1/routers/networks/available | Получение списка доступных сетей
*RoutersApi* | [**getRouterPresets**](docs/RoutersApi.md#getRouterPresets) | **GET** /api/v1/presets/routers | Получение списка тарифов роутеров
*RoutersApi* | [**getRouterStatistics**](docs/RoutersApi.md#getRouterStatistics) | **GET** /api/v1/routers/{router_id}/statistics/{time_from}/{period}/{keys} | Получение статистики роутера
*RoutersApi* | [**getRouters**](docs/RoutersApi.md#getRouters) | **GET** /api/v1/routers | Получение списка роутеров
*RoutersApi* | [**getStaticRoutes**](docs/RoutersApi.md#getStaticRoutes) | **GET** /api/v1/routers/{router_id}/static-routes | Получение списка статических маршрутов
*RoutersApi* | [**patchNetwork**](docs/RoutersApi.md#patchNetwork) | **PATCH** /api/v1/routers/{router_id}/networks/{network_name} | Обновление информации о сети
*RoutersApi* | [**patchNetworks**](docs/RoutersApi.md#patchNetworks) | **PATCH** /api/v1/routers/{router_id}/networks | Обновление сетей роутера
*RoutersApi* | [**postDnat**](docs/RoutersApi.md#postDnat) | **POST** /api/v1/routers/{router_id}/dnat-rules | Добавление правила проброса портов
*RoutersApi* | [**postStaticRoute**](docs/RoutersApi.md#postStaticRoute) | **POST** /api/v1/routers/{router_id}/static-routes | Добавление статического маршрута
*RoutersApi* | [**updateRouter**](docs/RoutersApi.md#updateRouter) | **PATCH** /api/v1/routers/{router_id} | Обновление информации о роутере
*RoutersApi* | [**updateRouterNat**](docs/RoutersApi.md#updateRouterNat) | **PATCH** /api/v1/routers/{router_id}/networks/{network_name}/nat | Включение NAT для сети
*S3Api* | [**addStorageSubdomainCertificate**](docs/S3Api.md#addStorageSubdomainCertificate) | **POST** /api/v1/storages/certificates/generate | Добавление сертификата для поддомена хранилища
*S3Api* | [**addStorageSubdomains**](docs/S3Api.md#addStorageSubdomains) | **POST** /api/v1/storages/buckets/{bucket_id}/subdomains | Добавление поддоменов для хранилища
*S3Api* | [**createStorage**](docs/S3Api.md#createStorage) | **POST** /api/v1/storages/buckets | Создание хранилища
*S3Api* | [**deleteStorage**](docs/S3Api.md#deleteStorage) | **DELETE** /api/v1/storages/buckets/{bucket_id} | Удаление хранилища на аккаунте
*S3Api* | [**deleteStorageSubdomains**](docs/S3Api.md#deleteStorageSubdomains) | **DELETE** /api/v1/storages/buckets/{bucket_id}/subdomains | Удаление поддоменов хранилища
*S3Api* | [**getStorage**](docs/S3Api.md#getStorage) | **GET** /api/v1/storages/buckets/{bucket_id} | Получение хранилища по ID
*S3Api* | [**getStorageSubdomains**](docs/S3Api.md#getStorageSubdomains) | **GET** /api/v1/storages/buckets/{bucket_id}/subdomains | Получение списка поддоменов хранилища
*S3Api* | [**getStorageTransferStatus**](docs/S3Api.md#getStorageTransferStatus) | **GET** /api/v1/storages/buckets/{bucket_id}/transfer-status | Получение статуса переноса хранилища от стороннего S3 в Timeweb Cloud
*S3Api* | [**getStorageUsers**](docs/S3Api.md#getStorageUsers) | **GET** /api/v1/storages/users | Получение списка пользователей хранилищ аккаунта
*S3Api* | [**getStorages**](docs/S3Api.md#getStorages) | **GET** /api/v1/storages/buckets | Получение списка хранилищ аккаунта
*S3Api* | [**getStoragesPresets**](docs/S3Api.md#getStoragesPresets) | **GET** /api/v1/presets/storages | Получение списка тарифов для хранилищ
*S3Api* | [**transferStorage**](docs/S3Api.md#transferStorage) | **POST** /api/v1/storages/transfer | Перенос хранилища от стороннего провайдера S3 в Timeweb Cloud
*S3Api* | [**updateStorage**](docs/S3Api.md#updateStorage) | **PATCH** /api/v1/storages/buckets/{bucket_id} | Изменение хранилища на аккаунте
*S3Api* | [**updateStorageUser**](docs/S3Api.md#updateStorageUser) | **PATCH** /api/v1/storages/users/{user_id} | Изменение пароля пользователя-администратора хранилища
*ServersApi* | [**addServerIP**](docs/ServersApi.md#addServerIP) | **POST** /api/v1/servers/{server_id}/ips | Добавление IP-адреса сервера
*ServersApi* | [**cloneServer**](docs/ServersApi.md#cloneServer) | **POST** /api/v1/servers/{server_id}/clone | Клонирование сервера
*ServersApi* | [**commitRestorePoint**](docs/ServersApi.md#commitRestorePoint) | **POST** /api/v1/restore-points/{vds_id}/commit | Фиксация снапшота
*ServersApi* | [**createRestorePoint**](docs/ServersApi.md#createRestorePoint) | **POST** /api/v1/restore-points/{vds_id}/create | Создание снапшота
*ServersApi* | [**createServer**](docs/ServersApi.md#createServer) | **POST** /api/v1/servers | Создание сервера
*ServersApi* | [**createServerDisk**](docs/ServersApi.md#createServerDisk) | **POST** /api/v1/servers/{server_id}/disks | Создание диска сервера
*ServersApi* | [**createServerDiskBackup**](docs/ServersApi.md#createServerDiskBackup) | **POST** /api/v1/servers/{server_id}/disks/{disk_id}/backups | Создание бэкапа диска сервера
*ServersApi* | [**createServerDiskBackupDownloadUrl**](docs/ServersApi.md#createServerDiskBackupDownloadUrl) | **POST** /api/v1/servers/{server_id}/disks/{disk_id}/backups/{backup_id}/download-url | Получение ссылки для скачивания бэкапа диска сервера
*ServersApi* | [**deleteServer**](docs/ServersApi.md#deleteServer) | **DELETE** /api/v1/servers/{server_id} | Удаление сервера
*ServersApi* | [**deleteServerDisk**](docs/ServersApi.md#deleteServerDisk) | **DELETE** /api/v1/servers/{server_id}/disks/{disk_id} | Удаление диска сервера
*ServersApi* | [**deleteServerDiskBackup**](docs/ServersApi.md#deleteServerDiskBackup) | **DELETE** /api/v1/servers/{server_id}/disks/{disk_id}/backups/{backup_id} | Удаление бэкапа диска сервера
*ServersApi* | [**deleteServerIP**](docs/ServersApi.md#deleteServerIP) | **DELETE** /api/v1/servers/{server_id}/ips | Удаление IP-адреса сервера
*ServersApi* | [**getConfigurators**](docs/ServersApi.md#getConfigurators) | **GET** /api/v1/configurator/servers | Получение списка конфигураторов серверов
*ServersApi* | [**getOsList**](docs/ServersApi.md#getOsList) | **GET** /api/v1/os/servers | Получение списка операционных систем
*ServersApi* | [**getRestorePoint**](docs/ServersApi.md#getRestorePoint) | **GET** /api/v1/restore-points/{vds_id} | Получение снапшота сервера
*ServersApi* | [**getRestorePoints**](docs/ServersApi.md#getRestorePoints) | **GET** /api/v1/restore-points | Получение списка снапшотов
*ServersApi* | [**getServer**](docs/ServersApi.md#getServer) | **GET** /api/v1/servers/{server_id} | Получение сервера
*ServersApi* | [**getServerDisk**](docs/ServersApi.md#getServerDisk) | **GET** /api/v1/servers/{server_id}/disks/{disk_id} | Получение диска сервера
*ServersApi* | [**getServerDiskAutoBackupSettings**](docs/ServersApi.md#getServerDiskAutoBackupSettings) | **GET** /api/v1/servers/{server_id}/disks/{disk_id}/auto-backups | Получить настройки автобэкапов диска сервера
*ServersApi* | [**getServerDiskBackup**](docs/ServersApi.md#getServerDiskBackup) | **GET** /api/v1/servers/{server_id}/disks/{disk_id}/backups/{backup_id} | Получение бэкапа диска сервера
*ServersApi* | [**getServerDiskBackups**](docs/ServersApi.md#getServerDiskBackups) | **GET** /api/v1/servers/{server_id}/disks/{disk_id}/backups | Получение списка бэкапов диска сервера
*ServersApi* | [**getServerDisks**](docs/ServersApi.md#getServerDisks) | **GET** /api/v1/servers/{server_id}/disks | Получение списка дисков сервера
*ServersApi* | [**getServerIPs**](docs/ServersApi.md#getServerIPs) | **GET** /api/v1/servers/{server_id}/ips | Получение списка IP-адресов сервера
*ServersApi* | [**getServerLogs**](docs/ServersApi.md#getServerLogs) | **GET** /api/v1/servers/{server_id}/logs | Получение списка логов сервера
*ServersApi* | [**getServerStatistics**](docs/ServersApi.md#getServerStatistics) | **GET** /api/v1/servers/{server_id}/statistics | Получение статистики сервера
*ServersApi* | [**getServerStatisticsNew**](docs/ServersApi.md#getServerStatisticsNew) | **GET** /api/v1/servers/{server_id}/statistics/{time_from}/{period}/{keys} | Получение статистики сервера
*ServersApi* | [**getServers**](docs/ServersApi.md#getServers) | **GET** /api/v1/servers | Получение списка серверов
*ServersApi* | [**getServersPresets**](docs/ServersApi.md#getServersPresets) | **GET** /api/v1/presets/servers | Получение списка тарифов серверов
*ServersApi* | [**getSoftware**](docs/ServersApi.md#getSoftware) | **GET** /api/v1/software/servers | Получение списка ПО из маркетплейса
*ServersApi* | [**hardShutdownServer**](docs/ServersApi.md#hardShutdownServer) | **POST** /api/v1/servers/{server_id}/hard-shutdown | Принудительное выключение сервера
*ServersApi* | [**imageUnmountAndServerReload**](docs/ServersApi.md#imageUnmountAndServerReload) | **POST** /api/v1/servers/{server_id}/image-unmount | Отмонтирование ISO образа и перезагрузка сервера
*ServersApi* | [**performActionOnBackup**](docs/ServersApi.md#performActionOnBackup) | **POST** /api/v1/servers/{server_id}/disks/{disk_id}/backups/{backup_id}/action | Выполнение действия над бэкапом диска сервера
*ServersApi* | [**performActionOnServer**](docs/ServersApi.md#performActionOnServer) | **POST** /api/v1/servers/{server_id}/action | Выполнение действия над сервером
*ServersApi* | [**rebootServer**](docs/ServersApi.md#rebootServer) | **POST** /api/v1/servers/{server_id}/reboot | Перезагрузка сервера
*ServersApi* | [**rebootServerHard**](docs/ServersApi.md#rebootServerHard) | **POST** /api/v1/servers/{server_id}/hard-reboot | Принудительная перезагрузка сервера
*ServersApi* | [**resetServerPassword**](docs/ServersApi.md#resetServerPassword) | **POST** /api/v1/servers/{server_id}/reset-password | Сброс пароля сервера
*ServersApi* | [**rollbackRestorePoint**](docs/ServersApi.md#rollbackRestorePoint) | **POST** /api/v1/restore-points/{vds_id}/rollback | Откат к снапшоту
*ServersApi* | [**shutdownServer**](docs/ServersApi.md#shutdownServer) | **POST** /api/v1/servers/{server_id}/shutdown | Выключение сервера
*ServersApi* | [**startServer**](docs/ServersApi.md#startServer) | **POST** /api/v1/servers/{server_id}/start | Запуск сервера
*ServersApi* | [**updateServer**](docs/ServersApi.md#updateServer) | **PATCH** /api/v1/servers/{server_id} | Изменение сервера
*ServersApi* | [**updateServerDisk**](docs/ServersApi.md#updateServerDisk) | **PATCH** /api/v1/servers/{server_id}/disks/{disk_id} | Изменение параметров диска сервера
*ServersApi* | [**updateServerDiskAutoBackupSettings**](docs/ServersApi.md#updateServerDiskAutoBackupSettings) | **PATCH** /api/v1/servers/{server_id}/disks/{disk_id}/auto-backups | Изменение настроек автобэкапов диска сервера
*ServersApi* | [**updateServerDiskBackup**](docs/ServersApi.md#updateServerDiskBackup) | **PATCH** /api/v1/servers/{server_id}/disks/{disk_id}/backups/{backup_id} | Изменение бэкапа диска сервера
*ServersApi* | [**updateServerIP**](docs/ServersApi.md#updateServerIP) | **PATCH** /api/v1/servers/{server_id}/ips | Изменение IP-адреса сервера
*ServersApi* | [**updateServerNAT**](docs/ServersApi.md#updateServerNAT) | **PATCH** /api/v1/servers/{server_id}/local-networks/nat-mode | Изменение правил маршрутизации трафика сервера (NAT)
*ServersApi* | [**updateServerOSBootMode**](docs/ServersApi.md#updateServerOSBootMode) | **POST** /api/v1/servers/{server_id}/boot-mode | Выбор типа загрузки операционной системы сервера
*SshApi* | [**addKeyToServer**](docs/SshApi.md#addKeyToServer) | **POST** /api/v1/servers/{server_id}/ssh-keys | Добавление SSH-ключей на сервер
*SshApi* | [**createKey**](docs/SshApi.md#createKey) | **POST** /api/v1/ssh-keys | Создание SSH-ключа
*SshApi* | [**deleteKey**](docs/SshApi.md#deleteKey) | **DELETE** /api/v1/ssh-keys/{ssh_key_id} | Удаление SSH-ключа по ID
*SshApi* | [**deleteKeyFromServer**](docs/SshApi.md#deleteKeyFromServer) | **DELETE** /api/v1/servers/{server_id}/ssh-keys/{ssh_key_id} | Удаление SSH-ключей с сервера
*SshApi* | [**getKey**](docs/SshApi.md#getKey) | **GET** /api/v1/ssh-keys/{ssh_key_id} | Получение SSH-ключа по ID
*SshApi* | [**getKeys**](docs/SshApi.md#getKeys) | **GET** /api/v1/ssh-keys | Получение списка SSH-ключей
*SshApi* | [**updateKey**](docs/SshApi.md#updateKey) | **PATCH** /api/v1/ssh-keys/{ssh_key_id} | Изменение SSH-ключа по ID
*VpcApi* | [**createVPC**](docs/VpcApi.md#createVPC) | **POST** /api/v2/vpcs | Создание VPC
*VpcApi* | [**deleteVPC**](docs/VpcApi.md#deleteVPC) | **DELETE** /api/v1/vpcs/{vpc_id} | Удаление VPC по ID сети
*VpcApi* | [**getVPC**](docs/VpcApi.md#getVPC) | **GET** /api/v2/vpcs/{vpc_id} | Получение VPC
*VpcApi* | [**getVPCPorts**](docs/VpcApi.md#getVPCPorts) | **GET** /api/v1/vpcs/{vpc_id}/ports | Получение списка портов для VPC
*VpcApi* | [**getVPCServices**](docs/VpcApi.md#getVPCServices) | **GET** /api/v2/vpcs/{vpc_id}/services | Получение списка сервисов в VPC
*VpcApi* | [**getVPCs**](docs/VpcApi.md#getVPCs) | **GET** /api/v2/vpcs | Получение списка VPCs
*VpcApi* | [**updateVPCs**](docs/VpcApi.md#updateVPCs) | **PATCH** /api/v2/vpcs/{vpc_id} | Изменение VPC по ID сети


## Documentation for Models

 - [AddAiSolutionTelegramBot201Response](docs/AddAiSolutionTelegramBot201Response.md)
 - [AddBalancerToProject200Response](docs/AddBalancerToProject200Response.md)
 - [AddBalancerToProjectRequest](docs/AddBalancerToProjectRequest.md)
 - [AddBitbucket](docs/AddBitbucket.md)
 - [AddCdnCertificate422Response](docs/AddCdnCertificate422Response.md)
 - [AddCertificate](docs/AddCertificate.md)
 - [AddClusterToProjectRequest](docs/AddClusterToProjectRequest.md)
 - [AddCountries](docs/AddCountries.md)
 - [AddCountriesToAllowedList201Response](docs/AddCountriesToAllowedList201Response.md)
 - [AddCountriesToAllowedListRequest](docs/AddCountriesToAllowedListRequest.md)
 - [AddDatabaseToProjectRequest](docs/AddDatabaseToProjectRequest.md)
 - [AddDedicatedServerToProjectRequest](docs/AddDedicatedServerToProjectRequest.md)
 - [AddGit](docs/AddGit.md)
 - [AddGithub](docs/AddGithub.md)
 - [AddGitlab](docs/AddGitlab.md)
 - [AddIPsToAllowedList201Response](docs/AddIPsToAllowedList201Response.md)
 - [AddIPsToAllowedListRequest](docs/AddIPsToAllowedListRequest.md)
 - [AddIPsToBalancerRequest](docs/AddIPsToBalancerRequest.md)
 - [AddIps](docs/AddIps.md)
 - [AddKeyToServerRequest](docs/AddKeyToServerRequest.md)
 - [AddProvider201Response](docs/AddProvider201Response.md)
 - [AddServerIP201Response](docs/AddServerIP201Response.md)
 - [AddServerIPRequest](docs/AddServerIPRequest.md)
 - [AddServerToProjectRequest](docs/AddServerToProjectRequest.md)
 - [AddStorageSubdomainCertificateRequest](docs/AddStorageSubdomainCertificateRequest.md)
 - [AddStorageSubdomains200Response](docs/AddStorageSubdomains200Response.md)
 - [AddStorageSubdomainsRequest](docs/AddStorageSubdomainsRequest.md)
 - [AddStorageToProjectRequest](docs/AddStorageToProjectRequest.md)
 - [AddSubdomain201Response](docs/AddSubdomain201Response.md)
 - [AddTokenPackage](docs/AddTokenPackage.md)
 - [AddedSubdomain](docs/AddedSubdomain.md)
 - [AddonConfigOut](docs/AddonConfigOut.md)
 - [AddonOut](docs/AddonOut.md)
 - [AddonsConfigResponse](docs/AddonsConfigResponse.md)
 - [AddonsResponse](docs/AddonsResponse.md)
 - [Agent](docs/Agent.md)
 - [AgentAdditionalModel](docs/AgentAdditionalModel.md)
 - [AgentEntityLimit](docs/AgentEntityLimit.md)
 - [AgentModelSettings](docs/AgentModelSettings.md)
 - [AgentSettings](docs/AgentSettings.md)
 - [AgentSkill](docs/AgentSkill.md)
 - [AgentTokenStatistic](docs/AgentTokenStatistic.md)
 - [AgentToolsInner](docs/AgentToolsInner.md)
 - [AgentV3](docs/AgentV3.md)
 - [AgentV3KnowledgeBasesInner](docs/AgentV3KnowledgeBasesInner.md)
 - [AgentWidgetSettings](docs/AgentWidgetSettings.md)
 - [AiGatewayBatch](docs/AiGatewayBatch.md)
 - [AiGatewayBatchCreateRequest](docs/AiGatewayBatchCreateRequest.md)
 - [AiGatewayBatchList](docs/AiGatewayBatchList.md)
 - [AiGatewayBatchRequestCounts](docs/AiGatewayBatchRequestCounts.md)
 - [AiGatewayChatCompletion](docs/AiGatewayChatCompletion.md)
 - [AiGatewayChatCompletionChoicesInner](docs/AiGatewayChatCompletionChoicesInner.md)
 - [AiGatewayChatCompletionChunk](docs/AiGatewayChatCompletionChunk.md)
 - [AiGatewayChatCompletionChunkChoicesInner](docs/AiGatewayChatCompletionChunkChoicesInner.md)
 - [AiGatewayChatCompletionRequest](docs/AiGatewayChatCompletionRequest.md)
 - [AiGatewayChatCompletionRequestStreamOptions](docs/AiGatewayChatCompletionRequestStreamOptions.md)
 - [AiGatewayChatMessage](docs/AiGatewayChatMessage.md)
 - [AiGatewayCompletion](docs/AiGatewayCompletion.md)
 - [AiGatewayCompletionChoicesInner](docs/AiGatewayCompletionChoicesInner.md)
 - [AiGatewayCompletionRequest](docs/AiGatewayCompletionRequest.md)
 - [AiGatewayEmbeddingList](docs/AiGatewayEmbeddingList.md)
 - [AiGatewayEmbeddingListDataInner](docs/AiGatewayEmbeddingListDataInner.md)
 - [AiGatewayEmbeddingListUsage](docs/AiGatewayEmbeddingListUsage.md)
 - [AiGatewayEmbeddingRequest](docs/AiGatewayEmbeddingRequest.md)
 - [AiGatewayError](docs/AiGatewayError.md)
 - [AiGatewayErrorError](docs/AiGatewayErrorError.md)
 - [AiGatewayFile](docs/AiGatewayFile.md)
 - [AiGatewayFileDeleted](docs/AiGatewayFileDeleted.md)
 - [AiGatewayImageGenerationRequest](docs/AiGatewayImageGenerationRequest.md)
 - [AiGatewayImagesResponse](docs/AiGatewayImagesResponse.md)
 - [AiGatewayImagesResponseDataInner](docs/AiGatewayImagesResponseDataInner.md)
 - [AiGatewayModel](docs/AiGatewayModel.md)
 - [AiGatewayModelList](docs/AiGatewayModelList.md)
 - [AiGatewayResponse](docs/AiGatewayResponse.md)
 - [AiGatewayResponseCreateRequest](docs/AiGatewayResponseCreateRequest.md)
 - [AiGatewayResponseCreateRequestReasoning](docs/AiGatewayResponseCreateRequestReasoning.md)
 - [AiGatewayResponseDeleted](docs/AiGatewayResponseDeleted.md)
 - [AiGatewayResponseIncompleteDetails](docs/AiGatewayResponseIncompleteDetails.md)
 - [AiGatewayResponseUsage](docs/AiGatewayResponseUsage.md)
 - [AiGatewaySpeechRequest](docs/AiGatewaySpeechRequest.md)
 - [AiGatewayToolCall](docs/AiGatewayToolCall.md)
 - [AiGatewayToolCallFunction](docs/AiGatewayToolCallFunction.md)
 - [AiGatewayTranscription](docs/AiGatewayTranscription.md)
 - [AiGatewayUsage](docs/AiGatewayUsage.md)
 - [AiGatewayUsageCompletionTokensDetails](docs/AiGatewayUsageCompletionTokensDetails.md)
 - [AiGatewayUsagePromptTokensDetails](docs/AiGatewayUsagePromptTokensDetails.md)
 - [AiGatewayValidationError](docs/AiGatewayValidationError.md)
 - [AiKey](docs/AiKey.md)
 - [AiKeyCallsStatisticPoint](docs/AiKeyCallsStatisticPoint.md)
 - [AiKeyLimit](docs/AiKeyLimit.md)
 - [AiKeyTokenStatisticPoint](docs/AiKeyTokenStatisticPoint.md)
 - [AiProvider](docs/AiProvider.md)
 - [AiSolution](docs/AiSolution.md)
 - [AiSolutionAiKey](docs/AiSolutionAiKey.md)
 - [AiSolutionChatMessage](docs/AiSolutionChatMessage.md)
 - [AiSolutionChatReply](docs/AiSolutionChatReply.md)
 - [AiSolutionChatStatus](docs/AiSolutionChatStatus.md)
 - [AiSolutionConversation](docs/AiSolutionConversation.md)
 - [AiSolutionTelegramBot](docs/AiSolutionTelegramBot.md)
 - [AiSolutionType](docs/AiSolutionType.md)
 - [AiSolutionTypeRequirements](docs/AiSolutionTypeRequirements.md)
 - [App](docs/App.md)
 - [AppConfiguration](docs/AppConfiguration.md)
 - [AppDiskStatus](docs/AppDiskStatus.md)
 - [AppDomainsInner](docs/AppDomainsInner.md)
 - [AppProvider](docs/AppProvider.md)
 - [AppV2](docs/AppV2.md)
 - [AppV2Configuration](docs/AppV2Configuration.md)
 - [AppV2DiskStatus](docs/AppV2DiskStatus.md)
 - [AppV2DomainsInner](docs/AppV2DomainsInner.md)
 - [AppV2Provider](docs/AppV2Provider.md)
 - [ApproveTelegramPairing](docs/ApproveTelegramPairing.md)
 - [AppsPresets](docs/AppsPresets.md)
 - [AppsPresetsBackendPresetsInner](docs/AppsPresetsBackendPresetsInner.md)
 - [AppsPresetsFrontendPresetsInner](docs/AppsPresetsFrontendPresetsInner.md)
 - [AuthorizeUrl](docs/AuthorizeUrl.md)
 - [AutoBackup](docs/AutoBackup.md)
 - [AutoReplyIsDisabled](docs/AutoReplyIsDisabled.md)
 - [AutoReplyIsEnabled](docs/AutoReplyIsEnabled.md)
 - [AutoreplyIsDisabled](docs/AutoreplyIsDisabled.md)
 - [AutoreplyIsEnabled](docs/AutoreplyIsEnabled.md)
 - [AvailabilityZone](docs/AvailabilityZone.md)
 - [AvailableFrameworks](docs/AvailableFrameworks.md)
 - [AvailableFrameworksBackendFrameworksInner](docs/AvailableFrameworksBackendFrameworksInner.md)
 - [AvailableFrameworksFrontendFrameworksInner](docs/AvailableFrameworksFrontendFrameworksInner.md)
 - [AvailableNetwork](docs/AvailableNetwork.md)
 - [AvailableNetworksResponse](docs/AvailableNetworksResponse.md)
 - [AvailableStaticRoute](docs/AvailableStaticRoute.md)
 - [AvailableStaticRouteSubnetsInner](docs/AvailableStaticRouteSubnetsInner.md)
 - [AvailableStaticRoutesResponse](docs/AvailableStaticRoutesResponse.md)
 - [Backup](docs/Backup.md)
 - [BackupDownloadUrl](docs/BackupDownloadUrl.md)
 - [BackupDownloadUrlRequest](docs/BackupDownloadUrlRequest.md)
 - [Balancer](docs/Balancer.md)
 - [BalancerNetworksInner](docs/BalancerNetworksInner.md)
 - [BalancerNetworksInnerIpsInner](docs/BalancerNetworksInnerIpsInner.md)
 - [BaseError](docs/BaseError.md)
 - [BindFloatingIp](docs/BindFloatingIp.md)
 - [Bonus](docs/Bonus.md)
 - [Bot](docs/Bot.md)
 - [Branch](docs/Branch.md)
 - [Bucket](docs/Bucket.md)
 - [BucketDiskStats](docs/BucketDiskStats.md)
 - [BucketUser](docs/BucketUser.md)
 - [BucketWebsiteConfig](docs/BucketWebsiteConfig.md)
 - [BucketWebsiteConfigErrorPagesInner](docs/BucketWebsiteConfigErrorPagesInner.md)
 - [Certificate](docs/Certificate.md)
 - [CertificateTask](docs/CertificateTask.md)
 - [ChangeAgentModel](docs/ChangeAgentModel.md)
 - [Chat](docs/Chat.md)
 - [ChatFirstMessage](docs/ChatFirstMessage.md)
 - [ChatListMetrics](docs/ChatListMetrics.md)
 - [ChatMessage](docs/ChatMessage.md)
 - [ChatMessageFile](docs/ChatMessageFile.md)
 - [ChatsCsv](docs/ChatsCsv.md)
 - [CheckDomain200Response](docs/CheckDomain200Response.md)
 - [ClearCache](docs/ClearCache.md)
 - [Clickhouse](docs/Clickhouse.md)
 - [ClusterAction](docs/ClusterAction.md)
 - [ClusterEdit](docs/ClusterEdit.md)
 - [ClusterEditOidcProvider](docs/ClusterEditOidcProvider.md)
 - [ClusterIn](docs/ClusterIn.md)
 - [ClusterIn1](docs/ClusterIn1.md)
 - [ClusterInClusterNetworkCidr](docs/ClusterInClusterNetworkCidr.md)
 - [ClusterInConfiguration](docs/ClusterInConfiguration.md)
 - [ClusterInMaintenanceSlot](docs/ClusterInMaintenanceSlot.md)
 - [ClusterInOidcProvider](docs/ClusterInOidcProvider.md)
 - [ClusterOut](docs/ClusterOut.md)
 - [ClusterResponse](docs/ClusterResponse.md)
 - [ClusterVersionEdit](docs/ClusterVersionEdit.md)
 - [Clusterk8s](docs/Clusterk8s.md)
 - [ClustersResponse](docs/ClustersResponse.md)
 - [Commit](docs/Commit.md)
 - [ComponentsSchemasBaseError](docs/ComponentsSchemasBaseError.md)
 - [ComponentsSchemasMeta](docs/ComponentsSchemasMeta.md)
 - [ConfigAccess](docs/ConfigAccess.md)
 - [ConfigCache](docs/ConfigCache.md)
 - [ConfigCacheAlwaysOnline](docs/ConfigCacheAlwaysOnline.md)
 - [ConfigCacheBrowser](docs/ConfigCacheBrowser.md)
 - [ConfigCacheCdn](docs/ConfigCacheCdn.md)
 - [ConfigCacheCdnTtl](docs/ConfigCacheCdnTtl.md)
 - [ConfigCacheQueryArgs](docs/ConfigCacheQueryArgs.md)
 - [ConfigDelivery](docs/ConfigDelivery.md)
 - [ConfigDeliveryPackaging](docs/ConfigDeliveryPackaging.md)
 - [ConfigDeliveryPackagingMp4](docs/ConfigDeliveryPackagingMp4.md)
 - [ConfigDomains](docs/ConfigDomains.md)
 - [ConfigHttpHeaders](docs/ConfigHttpHeaders.md)
 - [ConfigHttpHeadersCors](docs/ConfigHttpHeadersCors.md)
 - [ConfigOrigin](docs/ConfigOrigin.md)
 - [ConfigOriginAws](docs/ConfigOriginAws.md)
 - [ConfigRobots](docs/ConfigRobots.md)
 - [ConfigSecurity](docs/ConfigSecurity.md)
 - [ConfigSecuritySecureToken](docs/ConfigSecuritySecureToken.md)
 - [ConnectAgentTool](docs/ConnectAgentTool.md)
 - [ConnectSkillItem](docs/ConnectSkillItem.md)
 - [ConnectSkills](docs/ConnectSkills.md)
 - [ConnectTelegram](docs/ConnectTelegram.md)
 - [ContainerRegistryPresetsInner](docs/ContainerRegistryPresetsInner.md)
 - [ContainerRegistryRepositoriesInner](docs/ContainerRegistryRepositoriesInner.md)
 - [ContainerRegistryRepositoriesTagsInner](docs/ContainerRegistryRepositoriesTagsInner.md)
 - [CreateAdmin](docs/CreateAdmin.md)
 - [CreateAgent](docs/CreateAgent.md)
 - [CreateAgent201Response](docs/CreateAgent201Response.md)
 - [CreateAgentBotTelegramBot201Response](docs/CreateAgentBotTelegramBot201Response.md)
 - [CreateAgentEntityLimit](docs/CreateAgentEntityLimit.md)
 - [CreateAgentEntityLimit201Response](docs/CreateAgentEntityLimit201Response.md)
 - [CreateAgentSkill201Response](docs/CreateAgentSkill201Response.md)
 - [CreateAgentTool201Response](docs/CreateAgentTool201Response.md)
 - [CreateAgentV2](docs/CreateAgentV2.md)
 - [CreateAiKey](docs/CreateAiKey.md)
 - [CreateAiKey201Response](docs/CreateAiKey201Response.md)
 - [CreateAiKeyLimit](docs/CreateAiKeyLimit.md)
 - [CreateAiKeyLimit201Response](docs/CreateAiKeyLimit201Response.md)
 - [CreateAiSolution](docs/CreateAiSolution.md)
 - [CreateAiSolution201Response](docs/CreateAiSolution201Response.md)
 - [CreateApp](docs/CreateApp.md)
 - [CreateApp201Response](docs/CreateApp201Response.md)
 - [CreateAppV2](docs/CreateAppV2.md)
 - [CreateAppV2201Response](docs/CreateAppV2201Response.md)
 - [CreateAppV2Configuration](docs/CreateAppV2Configuration.md)
 - [CreateAppV2Network](docs/CreateAppV2Network.md)
 - [CreateBalancer](docs/CreateBalancer.md)
 - [CreateBalancer200Response](docs/CreateBalancer200Response.md)
 - [CreateBalancerCertificates](docs/CreateBalancerCertificates.md)
 - [CreateBalancerRule200Response](docs/CreateBalancerRule200Response.md)
 - [CreateBot](docs/CreateBot.md)
 - [CreateCdnResource201Response](docs/CreateCdnResource201Response.md)
 - [CreateCluster](docs/CreateCluster.md)
 - [CreateClusterAdmin](docs/CreateClusterAdmin.md)
 - [CreateClusterBackupSchedule](docs/CreateClusterBackupSchedule.md)
 - [CreateClusterConfiguration](docs/CreateClusterConfiguration.md)
 - [CreateClusterDiskAutoscaling](docs/CreateClusterDiskAutoscaling.md)
 - [CreateClusterInstance](docs/CreateClusterInstance.md)
 - [CreateClusterMaintenanceSlot](docs/CreateClusterMaintenanceSlot.md)
 - [CreateCrispIntegration](docs/CreateCrispIntegration.md)
 - [CreateDatabaseBackup201Response](docs/CreateDatabaseBackup201Response.md)
 - [CreateDatabaseBackupDownloadUrl201Response](docs/CreateDatabaseBackupDownloadUrl201Response.md)
 - [CreateDatabaseCluster201Response](docs/CreateDatabaseCluster201Response.md)
 - [CreateDatabaseInstance201Response](docs/CreateDatabaseInstance201Response.md)
 - [CreateDatabaseS3Backup201Response](docs/CreateDatabaseS3Backup201Response.md)
 - [CreateDatabaseUser201Response](docs/CreateDatabaseUser201Response.md)
 - [CreateDbAutoBackups](docs/CreateDbAutoBackups.md)
 - [CreateDedicatedServer](docs/CreateDedicatedServer.md)
 - [CreateDedicatedServer201Response](docs/CreateDedicatedServer201Response.md)
 - [CreateDeploy201Response](docs/CreateDeploy201Response.md)
 - [CreateDeployRequest](docs/CreateDeployRequest.md)
 - [CreateDns](docs/CreateDns.md)
 - [CreateDnsV2](docs/CreateDnsV2.md)
 - [CreateDocument](docs/CreateDocument.md)
 - [CreateDomainDNSRecord201Response](docs/CreateDomainDNSRecord201Response.md)
 - [CreateDomainDNSRecordV2201Response](docs/CreateDomainDNSRecordV2201Response.md)
 - [CreateDomainMailbox201Response](docs/CreateDomainMailbox201Response.md)
 - [CreateDomainMailboxRequest](docs/CreateDomainMailboxRequest.md)
 - [CreateDomainMailboxV2201Response](docs/CreateDomainMailboxV2201Response.md)
 - [CreateDomainMailboxV2Request](docs/CreateDomainMailboxV2Request.md)
 - [CreateDomainRequest201Response](docs/CreateDomainRequest201Response.md)
 - [CreateFloatingIp](docs/CreateFloatingIp.md)
 - [CreateFloatingIp201Response](docs/CreateFloatingIp201Response.md)
 - [CreateHttpResource](docs/CreateHttpResource.md)
 - [CreateInstance](docs/CreateInstance.md)
 - [CreateJivoIntegration](docs/CreateJivoIntegration.md)
 - [CreateKey201Response](docs/CreateKey201Response.md)
 - [CreateKeyRequest](docs/CreateKeyRequest.md)
 - [CreateKnowledgebase](docs/CreateKnowledgebase.md)
 - [CreateKnowledgebase201Response](docs/CreateKnowledgebase201Response.md)
 - [CreateKnowledgebaseDocument201Response](docs/CreateKnowledgebaseDocument201Response.md)
 - [CreateMaxBot](docs/CreateMaxBot.md)
 - [CreateMultipleDomainMailboxes201Response](docs/CreateMultipleDomainMailboxes201Response.md)
 - [CreateMultipleDomainMailboxesRequest](docs/CreateMultipleDomainMailboxesRequest.md)
 - [CreateMultipleDomainMailboxesRequestMailboxesInner](docs/CreateMultipleDomainMailboxesRequestMailboxesInner.md)
 - [CreateMultipleDomainMailboxesV2201Response](docs/CreateMultipleDomainMailboxesV2201Response.md)
 - [CreateMultipleDomainMailboxesV2RequestInner](docs/CreateMultipleDomainMailboxesV2RequestInner.md)
 - [CreateNetworkDrive](docs/CreateNetworkDrive.md)
 - [CreateNetworkDrive201Response](docs/CreateNetworkDrive201Response.md)
 - [CreatePerson201Response](docs/CreatePerson201Response.md)
 - [CreateProject](docs/CreateProject.md)
 - [CreateProject201Response](docs/CreateProject201Response.md)
 - [CreateRule](docs/CreateRule.md)
 - [CreateS3Backup](docs/CreateS3Backup.md)
 - [CreateServer](docs/CreateServer.md)
 - [CreateServer201Response](docs/CreateServer201Response.md)
 - [CreateServerConfiguration](docs/CreateServerConfiguration.md)
 - [CreateServerDisk201Response](docs/CreateServerDisk201Response.md)
 - [CreateServerDiskBackup201Response](docs/CreateServerDiskBackup201Response.md)
 - [CreateServerDiskBackupDownloadUrl201Response](docs/CreateServerDiskBackupDownloadUrl201Response.md)
 - [CreateServerDiskBackupRequest](docs/CreateServerDiskBackupRequest.md)
 - [CreateServerDiskRequest](docs/CreateServerDiskRequest.md)
 - [CreateServerNetwork](docs/CreateServerNetwork.md)
 - [CreateSkill](docs/CreateSkill.md)
 - [CreateStorage201Response](docs/CreateStorage201Response.md)
 - [CreateStorageRequest](docs/CreateStorageRequest.md)
 - [CreateStorageRequestConfigurator](docs/CreateStorageRequestConfigurator.md)
 - [CreateTool](docs/CreateTool.md)
 - [CreateVPC201Response](docs/CreateVPC201Response.md)
 - [CreateVpc](docs/CreateVpc.md)
 - [CrispIntegration](docs/CrispIntegration.md)
 - [DailyDeduction](docs/DailyDeduction.md)
 - [DatabaseAdmin](docs/DatabaseAdmin.md)
 - [DatabaseAdminInstancesInner](docs/DatabaseAdminInstancesInner.md)
 - [DatabaseCluster](docs/DatabaseCluster.md)
 - [DatabaseClusterChildServicesInner](docs/DatabaseClusterChildServicesInner.md)
 - [DatabaseClusterDisk](docs/DatabaseClusterDisk.md)
 - [DatabaseClusterDiskAutoscaling](docs/DatabaseClusterDiskAutoscaling.md)
 - [DatabaseClusterDomainsInner](docs/DatabaseClusterDomainsInner.md)
 - [DatabaseClusterMaintenanceSlot](docs/DatabaseClusterMaintenanceSlot.md)
 - [DatabaseClusterNetworksInner](docs/DatabaseClusterNetworksInner.md)
 - [DatabaseClusterNetworksInnerIpsInner](docs/DatabaseClusterNetworksInnerIpsInner.md)
 - [DatabaseClusterParentServicesInner](docs/DatabaseClusterParentServicesInner.md)
 - [DatabaseClusterReplicaListInner](docs/DatabaseClusterReplicaListInner.md)
 - [DatabaseClusterReplicaListInnerDisk](docs/DatabaseClusterReplicaListInnerDisk.md)
 - [DatabaseConfigurator](docs/DatabaseConfigurator.md)
 - [DatabaseConfiguratorPrices](docs/DatabaseConfiguratorPrices.md)
 - [DatabaseConfiguratorRequirements](docs/DatabaseConfiguratorRequirements.md)
 - [DatabaseExtensions](docs/DatabaseExtensions.md)
 - [DatabaseInstance](docs/DatabaseInstance.md)
 - [DatabaseType](docs/DatabaseType.md)
 - [DatabaseTypeRequirements](docs/DatabaseTypeRequirements.md)
 - [Db](docs/Db.md)
 - [DbDiskStats](docs/DbDiskStats.md)
 - [DbExtension](docs/DbExtension.md)
 - [DbParametersByType](docs/DbParametersByType.md)
 - [DbPrivilegeGroup](docs/DbPrivilegeGroup.md)
 - [DbReplication](docs/DbReplication.md)
 - [DbType](docs/DbType.md)
 - [DbsCreateBackup](docs/DbsCreateBackup.md)
 - [DbsUpdateBackup](docs/DbsUpdateBackup.md)
 - [DedicatedServer](docs/DedicatedServer.md)
 - [DedicatedServerAdditionalService](docs/DedicatedServerAdditionalService.md)
 - [DedicatedServerPreset](docs/DedicatedServerPreset.md)
 - [DedicatedServerPresetCpu](docs/DedicatedServerPresetCpu.md)
 - [DedicatedServerPresetDisk](docs/DedicatedServerPresetDisk.md)
 - [DedicatedServerPresetMemory](docs/DedicatedServerPresetMemory.md)
 - [DeductionService](docs/DeductionService.md)
 - [DeductionServiceParentResource](docs/DeductionServiceParentResource.md)
 - [DeductionServiceProject](docs/DeductionServiceProject.md)
 - [DeductionTopUp](docs/DeductionTopUp.md)
 - [DeleteAgent](docs/DeleteAgent.md)
 - [DeleteBalancer200Response](docs/DeleteBalancer200Response.md)
 - [DeleteCluster200Response](docs/DeleteCluster200Response.md)
 - [DeleteCountriesFromAllowedList200Response](docs/DeleteCountriesFromAllowedList200Response.md)
 - [DeleteCountriesFromAllowedListRequest](docs/DeleteCountriesFromAllowedListRequest.md)
 - [DeleteDatabaseCluster200Response](docs/DeleteDatabaseCluster200Response.md)
 - [DeleteDatabaseCluster200ResponseDatabaseDelete](docs/DeleteDatabaseCluster200ResponseDatabaseDelete.md)
 - [DeleteIPsFromAllowedList200Response](docs/DeleteIPsFromAllowedList200Response.md)
 - [DeleteIPsFromAllowedListRequest](docs/DeleteIPsFromAllowedListRequest.md)
 - [DeleteServer200Response](docs/DeleteServer200Response.md)
 - [DeleteServerIPRequest](docs/DeleteServerIPRequest.md)
 - [DeleteServiceResponse](docs/DeleteServiceResponse.md)
 - [DeleteStorage200Response](docs/DeleteStorage200Response.md)
 - [Deploy](docs/Deploy.md)
 - [DeploySettingsInner](docs/DeploySettingsInner.md)
 - [DeployStatus](docs/DeployStatus.md)
 - [DnatIn](docs/DnatIn.md)
 - [DnatInLocal](docs/DnatInLocal.md)
 - [DnatInPublic](docs/DnatInPublic.md)
 - [DnatRuleOut](docs/DnatRuleOut.md)
 - [DnatRuleResponse](docs/DnatRuleResponse.md)
 - [DnatRulesResponse](docs/DnatRulesResponse.md)
 - [DnsRecord](docs/DnsRecord.md)
 - [DnsRecordData](docs/DnsRecordData.md)
 - [DnsRecordV2](docs/DnsRecordV2.md)
 - [DnsRecordV2Data](docs/DnsRecordV2Data.md)
 - [Document](docs/Document.md)
 - [DocumentStatusInfo](docs/DocumentStatusInfo.md)
 - [DocumentStatusInfoDetails](docs/DocumentStatusInfoDetails.md)
 - [Domain](docs/Domain.md)
 - [DomainAllowedBuyPeriodsInner](docs/DomainAllowedBuyPeriodsInner.md)
 - [DomainInfo](docs/DomainInfo.md)
 - [DomainNameServer](docs/DomainNameServer.md)
 - [DomainNameServerItemsInner](docs/DomainNameServerItemsInner.md)
 - [DomainPaymentPeriod](docs/DomainPaymentPeriod.md)
 - [DomainPrimeType](docs/DomainPrimeType.md)
 - [DomainProlong](docs/DomainProlong.md)
 - [DomainRegister](docs/DomainRegister.md)
 - [DomainRequest](docs/DomainRequest.md)
 - [DomainTransfer](docs/DomainTransfer.md)
 - [ErrorResponse](docs/ErrorResponse.md)
 - [ExportAgentChatsCsv200Response](docs/ExportAgentChatsCsv200Response.md)
 - [Finances](docs/Finances.md)
 - [FirewallGroup](docs/FirewallGroup.md)
 - [FirewallGroupInAPI](docs/FirewallGroupInAPI.md)
 - [FirewallGroupOutResponse](docs/FirewallGroupOutResponse.md)
 - [FirewallGroupResource](docs/FirewallGroupResource.md)
 - [FirewallGroupResourceOutResponse](docs/FirewallGroupResourceOutResponse.md)
 - [FirewallGroupResourcesOutResponse](docs/FirewallGroupResourcesOutResponse.md)
 - [FirewallGroupsOutResponse](docs/FirewallGroupsOutResponse.md)
 - [FirewallRule](docs/FirewallRule.md)
 - [FirewallRuleDirection](docs/FirewallRuleDirection.md)
 - [FirewallRuleInAPI](docs/FirewallRuleInAPI.md)
 - [FirewallRuleOutResponse](docs/FirewallRuleOutResponse.md)
 - [FirewallRuleProtocol](docs/FirewallRuleProtocol.md)
 - [FirewallRulesOutResponse](docs/FirewallRulesOutResponse.md)
 - [FloatingIp](docs/FloatingIp.md)
 - [ForwardIsDisabled](docs/ForwardIsDisabled.md)
 - [ForwardIsEnabled](docs/ForwardIsEnabled.md)
 - [ForwardingIncomingIsDisabled](docs/ForwardingIncomingIsDisabled.md)
 - [ForwardingIncomingIsEnabled](docs/ForwardingIncomingIsEnabled.md)
 - [ForwardingOutgoingIsDisabled](docs/ForwardingOutgoingIsDisabled.md)
 - [ForwardingOutgoingIsEnabled](docs/ForwardingOutgoingIsEnabled.md)
 - [Frameworks](docs/Frameworks.md)
 - [Free](docs/Free.md)
 - [GcScanOut](docs/GcScanOut.md)
 - [GcScansListResponse](docs/GcScansListResponse.md)
 - [GetAccountDeductions200Response](docs/GetAccountDeductions200Response.md)
 - [GetAccountDeductions200ResponseMeta](docs/GetAccountDeductions200ResponseMeta.md)
 - [GetAccountDeductions403Response](docs/GetAccountDeductions403Response.md)
 - [GetAccountStatus200Response](docs/GetAccountStatus200Response.md)
 - [GetAgentBotMaxBots200Response](docs/GetAgentBotMaxBots200Response.md)
 - [GetAgentBotMaxBots200ResponseMeta](docs/GetAgentBotMaxBots200ResponseMeta.md)
 - [GetAgentBotMaxBotsByAgent200Response](docs/GetAgentBotMaxBotsByAgent200Response.md)
 - [GetAgentBotMaxBotsByAgent200ResponseMeta](docs/GetAgentBotMaxBotsByAgent200ResponseMeta.md)
 - [GetAgentBotTelegramBots200Response](docs/GetAgentBotTelegramBots200Response.md)
 - [GetAgentBotTelegramBots200ResponseMeta](docs/GetAgentBotTelegramBots200ResponseMeta.md)
 - [GetAgentBotTelegramBotsByAgent200Response](docs/GetAgentBotTelegramBotsByAgent200Response.md)
 - [GetAgentBotTelegramBotsByAgent200ResponseMeta](docs/GetAgentBotTelegramBotsByAgent200ResponseMeta.md)
 - [GetAgentChatList200Response](docs/GetAgentChatList200Response.md)
 - [GetAgentChatList200ResponseMeta](docs/GetAgentChatList200ResponseMeta.md)
 - [GetAgentChatMessages200Response](docs/GetAgentChatMessages200Response.md)
 - [GetAgentChatMessages200ResponseMeta](docs/GetAgentChatMessages200ResponseMeta.md)
 - [GetAgentEntityLimits200Response](docs/GetAgentEntityLimits200Response.md)
 - [GetAgentEntityLimits200ResponseMeta](docs/GetAgentEntityLimits200ResponseMeta.md)
 - [GetAgentIntegrationCrisp200Response](docs/GetAgentIntegrationCrisp200Response.md)
 - [GetAgentIntegrationJivo200Response](docs/GetAgentIntegrationJivo200Response.md)
 - [GetAgentSkill200Response](docs/GetAgentSkill200Response.md)
 - [GetAgentSkillCatalog200Response](docs/GetAgentSkillCatalog200Response.md)
 - [GetAgentSkillCatalog200ResponseMeta](docs/GetAgentSkillCatalog200ResponseMeta.md)
 - [GetAgentSkillLibrary200Response](docs/GetAgentSkillLibrary200Response.md)
 - [GetAgentSkillLibrary200ResponseMeta](docs/GetAgentSkillLibrary200ResponseMeta.md)
 - [GetAgentSkillVersion200Response](docs/GetAgentSkillVersion200Response.md)
 - [GetAgentSkillVersions200Response](docs/GetAgentSkillVersions200Response.md)
 - [GetAgentSkillVersions200ResponseMeta](docs/GetAgentSkillVersions200ResponseMeta.md)
 - [GetAgentSkillsForAgent200Response](docs/GetAgentSkillsForAgent200Response.md)
 - [GetAgentSkillsForAgent200ResponseMeta](docs/GetAgentSkillsForAgent200ResponseMeta.md)
 - [GetAgentStatistics200Response](docs/GetAgentStatistics200Response.md)
 - [GetAgentStatistics200ResponseMeta](docs/GetAgentStatistics200ResponseMeta.md)
 - [GetAgentToolTemplatePrices200Response](docs/GetAgentToolTemplatePrices200Response.md)
 - [GetAgentToolTemplates200Response](docs/GetAgentToolTemplates200Response.md)
 - [GetAgentToolTemplates200ResponseMeta](docs/GetAgentToolTemplates200ResponseMeta.md)
 - [GetAgentTools200Response](docs/GetAgentTools200Response.md)
 - [GetAgentTools200ResponseMeta](docs/GetAgentTools200ResponseMeta.md)
 - [GetAgentToolsByAgent200Response](docs/GetAgentToolsByAgent200Response.md)
 - [GetAgentToolsByAgent200ResponseMeta](docs/GetAgentToolsByAgent200ResponseMeta.md)
 - [GetAgentV3200Response](docs/GetAgentV3200Response.md)
 - [GetAgents200Response](docs/GetAgents200Response.md)
 - [GetAgents200ResponseMeta](docs/GetAgents200ResponseMeta.md)
 - [GetAgentsTokenPackages200Response](docs/GetAgentsTokenPackages200Response.md)
 - [GetAgentsTokenPackages200ResponseMeta](docs/GetAgentsTokenPackages200ResponseMeta.md)
 - [GetAgentsV3200Response](docs/GetAgentsV3200Response.md)
 - [GetAiKeyCallsStatistic200Response](docs/GetAiKeyCallsStatistic200Response.md)
 - [GetAiKeyLimits200Response](docs/GetAiKeyLimits200Response.md)
 - [GetAiKeyLimits200ResponseMeta](docs/GetAiKeyLimits200ResponseMeta.md)
 - [GetAiKeyModelsStatistic200Response](docs/GetAiKeyModelsStatistic200Response.md)
 - [GetAiKeyModelsStatistic200ResponseMeta](docs/GetAiKeyModelsStatistic200ResponseMeta.md)
 - [GetAiKeyTokenUsageStatistic200Response](docs/GetAiKeyTokenUsageStatistic200Response.md)
 - [GetAiKeyTokenUsageStatistic200ResponseMeta](docs/GetAiKeyTokenUsageStatistic200ResponseMeta.md)
 - [GetAiKeys200Response](docs/GetAiKeys200Response.md)
 - [GetAiKeys200ResponseMeta](docs/GetAiKeys200ResponseMeta.md)
 - [GetAiModelParameters200Response](docs/GetAiModelParameters200Response.md)
 - [GetAiModelParameters200ResponseMeta](docs/GetAiModelParameters200ResponseMeta.md)
 - [GetAiModelTokenPackages200Response](docs/GetAiModelTokenPackages200Response.md)
 - [GetAiModelTokenPackages200ResponseMeta](docs/GetAiModelTokenPackages200ResponseMeta.md)
 - [GetAiProvider200Response](docs/GetAiProvider200Response.md)
 - [GetAiProviders200Response](docs/GetAiProviders200Response.md)
 - [GetAiProviders200ResponseMeta](docs/GetAiProviders200ResponseMeta.md)
 - [GetAiSolutionChatStatus200Response](docs/GetAiSolutionChatStatus200Response.md)
 - [GetAiSolutionMainChatHistory200Response](docs/GetAiSolutionMainChatHistory200Response.md)
 - [GetAllMailboxesV2200Response](docs/GetAllMailboxesV2200Response.md)
 - [GetAllProjectResources200Response](docs/GetAllProjectResources200Response.md)
 - [GetAppDeploys200Response](docs/GetAppDeploys200Response.md)
 - [GetAppLogs200Response](docs/GetAppLogs200Response.md)
 - [GetApps200Response](docs/GetApps200Response.md)
 - [GetAuthAccessSettings200Response](docs/GetAuthAccessSettings200Response.md)
 - [GetAuthAccessSettings200ResponseWhiteList](docs/GetAuthAccessSettings200ResponseWhiteList.md)
 - [GetBalancerIPs200Response](docs/GetBalancerIPs200Response.md)
 - [GetBalancerRules200Response](docs/GetBalancerRules200Response.md)
 - [GetBalancers200Response](docs/GetBalancers200Response.md)
 - [GetBalancersPresets200Response](docs/GetBalancersPresets200Response.md)
 - [GetBranches200Response](docs/GetBranches200Response.md)
 - [GetCdnCertificateTasks200Response](docs/GetCdnCertificateTasks200Response.md)
 - [GetCdnCertificates200Response](docs/GetCdnCertificates200Response.md)
 - [GetCdnOriginNodes200Response](docs/GetCdnOriginNodes200Response.md)
 - [GetCdnPresets200Response](docs/GetCdnPresets200Response.md)
 - [GetCdnResourceConfiguration200Response](docs/GetCdnResourceConfiguration200Response.md)
 - [GetCdnResourceNodes200Response](docs/GetCdnResourceNodes200Response.md)
 - [GetCdnResourceStatistics200Response](docs/GetCdnResourceStatistics200Response.md)
 - [GetCdnResources200Response](docs/GetCdnResources200Response.md)
 - [GetCommits200Response](docs/GetCommits200Response.md)
 - [GetConfigurators200Response](docs/GetConfigurators200Response.md)
 - [GetCountries200Response](docs/GetCountries200Response.md)
 - [GetDatabaseAutoBackupsSettings200Response](docs/GetDatabaseAutoBackupsSettings200Response.md)
 - [GetDatabaseBackup200Response](docs/GetDatabaseBackup200Response.md)
 - [GetDatabaseBackups200Response](docs/GetDatabaseBackups200Response.md)
 - [GetDatabaseClusterReplicas200Response](docs/GetDatabaseClusterReplicas200Response.md)
 - [GetDatabaseClusterTypes200Response](docs/GetDatabaseClusterTypes200Response.md)
 - [GetDatabaseClusters200Response](docs/GetDatabaseClusters200Response.md)
 - [GetDatabaseConfigurators200Response](docs/GetDatabaseConfigurators200Response.md)
 - [GetDatabaseDefaultParameters200Response](docs/GetDatabaseDefaultParameters200Response.md)
 - [GetDatabaseDefaultParameters200ResponseConfigParams](docs/GetDatabaseDefaultParameters200ResponseConfigParams.md)
 - [GetDatabaseInstances200Response](docs/GetDatabaseInstances200Response.md)
 - [GetDatabasePreset200Response](docs/GetDatabasePreset200Response.md)
 - [GetDatabasePrivileges200Response](docs/GetDatabasePrivileges200Response.md)
 - [GetDatabaseS3Backups200Response](docs/GetDatabaseS3Backups200Response.md)
 - [GetDatabaseUsers200Response](docs/GetDatabaseUsers200Response.md)
 - [GetDatabasesPresets200Response](docs/GetDatabasesPresets200Response.md)
 - [GetDedicatedServerPresetAdditionalServices200Response](docs/GetDedicatedServerPresetAdditionalServices200Response.md)
 - [GetDedicatedServers200Response](docs/GetDedicatedServers200Response.md)
 - [GetDedicatedServersPresets200Response](docs/GetDedicatedServersPresets200Response.md)
 - [GetDeployLogs200Response](docs/GetDeployLogs200Response.md)
 - [GetDeploySettings200Response](docs/GetDeploySettings200Response.md)
 - [GetDomain200Response](docs/GetDomain200Response.md)
 - [GetDomainDNSRecords200Response](docs/GetDomainDNSRecords200Response.md)
 - [GetDomainDNSRecordsV2200Response](docs/GetDomainDNSRecordsV2200Response.md)
 - [GetDomainMailInfo200Response](docs/GetDomainMailInfo200Response.md)
 - [GetDomainNameServers200Response](docs/GetDomainNameServers200Response.md)
 - [GetDomainRequests200Response](docs/GetDomainRequests200Response.md)
 - [GetDomains200Response](docs/GetDomains200Response.md)
 - [GetFinances200Response](docs/GetFinances200Response.md)
 - [GetFinances400Response](docs/GetFinances400Response.md)
 - [GetFinances401Response](docs/GetFinances401Response.md)
 - [GetFinances429Response](docs/GetFinances429Response.md)
 - [GetFinances500Response](docs/GetFinances500Response.md)
 - [GetFloatingIps200Response](docs/GetFloatingIps200Response.md)
 - [GetImage404Response](docs/GetImage404Response.md)
 - [GetKey200Response](docs/GetKey200Response.md)
 - [GetKeys200Response](docs/GetKeys200Response.md)
 - [GetKnowledgebaseDocumentsV2200Response](docs/GetKnowledgebaseDocumentsV2200Response.md)
 - [GetKnowledgebaseDocumentsV2200ResponseMeta](docs/GetKnowledgebaseDocumentsV2200ResponseMeta.md)
 - [GetKnowledgebaseV3200Response](docs/GetKnowledgebaseV3200Response.md)
 - [GetKnowledgebases200Response](docs/GetKnowledgebases200Response.md)
 - [GetKnowledgebasesTokenPackages200Response](docs/GetKnowledgebasesTokenPackages200Response.md)
 - [GetKnowledgebasesTokenPackages200ResponseMeta](docs/GetKnowledgebasesTokenPackages200ResponseMeta.md)
 - [GetKnowledgebasesV2200Response](docs/GetKnowledgebasesV2200Response.md)
 - [GetKnowledgebasesV3200Response](docs/GetKnowledgebasesV3200Response.md)
 - [GetKnowledgebasesV3200ResponseMeta](docs/GetKnowledgebasesV3200ResponseMeta.md)
 - [GetLocations200Response](docs/GetLocations200Response.md)
 - [GetMailboxes200Response](docs/GetMailboxes200Response.md)
 - [GetModels200Response](docs/GetModels200Response.md)
 - [GetModelsV3200Response](docs/GetModelsV3200Response.md)
 - [GetModelsV3200ResponseMeta](docs/GetModelsV3200ResponseMeta.md)
 - [GetNetworkDrives200Response](docs/GetNetworkDrives200Response.md)
 - [GetNetworkDrivesAvailableResources200Response](docs/GetNetworkDrivesAvailableResources200Response.md)
 - [GetNetworkDrivesPresets200Response](docs/GetNetworkDrivesPresets200Response.md)
 - [GetNotificationSettings200Response](docs/GetNotificationSettings200Response.md)
 - [GetOsList200Response](docs/GetOsList200Response.md)
 - [GetPersons200Response](docs/GetPersons200Response.md)
 - [GetProjectBalancers200Response](docs/GetProjectBalancers200Response.md)
 - [GetProjectClusters200Response](docs/GetProjectClusters200Response.md)
 - [GetProjectDatabases200Response](docs/GetProjectDatabases200Response.md)
 - [GetProjectDedicatedServers200Response](docs/GetProjectDedicatedServers200Response.md)
 - [GetProjectServers200Response](docs/GetProjectServers200Response.md)
 - [GetProjectStorages200Response](docs/GetProjectStorages200Response.md)
 - [GetProjects200Response](docs/GetProjects200Response.md)
 - [GetProviders200Response](docs/GetProviders200Response.md)
 - [GetRepositories200Response](docs/GetRepositories200Response.md)
 - [GetRestorePoint200Response](docs/GetRestorePoint200Response.md)
 - [GetRestorePoints200Response](docs/GetRestorePoints200Response.md)
 - [GetServerDiskBackup200Response](docs/GetServerDiskBackup200Response.md)
 - [GetServerDiskBackups200Response](docs/GetServerDiskBackups200Response.md)
 - [GetServerDisks200Response](docs/GetServerDisks200Response.md)
 - [GetServerIPs200Response](docs/GetServerIPs200Response.md)
 - [GetServerLogs200Response](docs/GetServerLogs200Response.md)
 - [GetServerStatistics200Response](docs/GetServerStatistics200Response.md)
 - [GetServerStatistics200ResponseCpuInner](docs/GetServerStatistics200ResponseCpuInner.md)
 - [GetServerStatistics200ResponseDiskInner](docs/GetServerStatistics200ResponseDiskInner.md)
 - [GetServerStatistics200ResponseNetworkTrafficInner](docs/GetServerStatistics200ResponseNetworkTrafficInner.md)
 - [GetServerStatistics200ResponseRamInner](docs/GetServerStatistics200ResponseRamInner.md)
 - [GetServerStatisticsNew200Response](docs/GetServerStatisticsNew200Response.md)
 - [GetServers200Response](docs/GetServers200Response.md)
 - [GetServersPresets200Response](docs/GetServersPresets200Response.md)
 - [GetServicePrices200Response](docs/GetServicePrices200Response.md)
 - [GetServicePrices200ResponseMeta](docs/GetServicePrices200ResponseMeta.md)
 - [GetSoftware200Response](docs/GetSoftware200Response.md)
 - [GetStorageSubdomains200Response](docs/GetStorageSubdomains200Response.md)
 - [GetStorageTransferStatus200Response](docs/GetStorageTransferStatus200Response.md)
 - [GetStorageUsers200Response](docs/GetStorageUsers200Response.md)
 - [GetStoragesPresets200Response](docs/GetStoragesPresets200Response.md)
 - [GetTLD200Response](docs/GetTLD200Response.md)
 - [GetTLDs200Response](docs/GetTLDs200Response.md)
 - [GetVPCPorts200Response](docs/GetVPCPorts200Response.md)
 - [GetVPCServices200Response](docs/GetVPCServices200Response.md)
 - [GetVPCs200Response](docs/GetVPCs200Response.md)
 - [HttpResource](docs/HttpResource.md)
 - [HttpResourceConfig](docs/HttpResourceConfig.md)
 - [Image](docs/Image.md)
 - [ImageDownload](docs/ImageDownload.md)
 - [ImageDownloadResponse](docs/ImageDownloadResponse.md)
 - [ImageDownloadsResponse](docs/ImageDownloadsResponse.md)
 - [ImageInAPI](docs/ImageInAPI.md)
 - [ImageOutResponse](docs/ImageOutResponse.md)
 - [ImageStatus](docs/ImageStatus.md)
 - [ImageUpdateAPI](docs/ImageUpdateAPI.md)
 - [ImageUrlAuth](docs/ImageUrlAuth.md)
 - [ImageUrlIn](docs/ImageUrlIn.md)
 - [ImagesOutResponse](docs/ImagesOutResponse.md)
 - [IncreaseNodes](docs/IncreaseNodes.md)
 - [IndexingSchedule](docs/IndexingSchedule.md)
 - [InfoServicePrice](docs/InfoServicePrice.md)
 - [InitializeParams](docs/InitializeParams.md)
 - [InitializeParamsClientInfo](docs/InitializeParamsClientInfo.md)
 - [InitializeResult](docs/InitializeResult.md)
 - [InitializeResultServerInfo](docs/InitializeResultServerInfo.md)
 - [InstallAgentSkillFromCatalog200Response](docs/InstallAgentSkillFromCatalog200Response.md)
 - [InstallAgentSkillFromCatalog200ResponseMeta](docs/InstallAgentSkillFromCatalog200ResponseMeta.md)
 - [InstallAndConnectAgentSkill200Response](docs/InstallAndConnectAgentSkill200Response.md)
 - [InstallAndConnectSkill](docs/InstallAndConnectSkill.md)
 - [InstallTool](docs/InstallTool.md)
 - [Invoice](docs/Invoice.md)
 - [Ip](docs/Ip.md)
 - [IssueCertificate](docs/IssueCertificate.md)
 - [JivoIntegration](docs/JivoIntegration.md)
 - [JsonRpcError](docs/JsonRpcError.md)
 - [JsonRpcErrorResponse](docs/JsonRpcErrorResponse.md)
 - [JsonRpcNotification](docs/JsonRpcNotification.md)
 - [JsonRpcRequest](docs/JsonRpcRequest.md)
 - [JsonRpcResultResponse](docs/JsonRpcResultResponse.md)
 - [K8SVersionsResponse](docs/K8SVersionsResponse.md)
 - [Kafka](docs/Kafka.md)
 - [KafkaConfigParameters](docs/KafkaConfigParameters.md)
 - [Knowledgebase](docs/Knowledgebase.md)
 - [KnowledgebaseAddTokenPackage](docs/KnowledgebaseAddTokenPackage.md)
 - [KnowledgebaseV2](docs/KnowledgebaseV2.md)
 - [KnowledgebaseV3](docs/KnowledgebaseV3.md)
 - [LinkKnowledgebase](docs/LinkKnowledgebase.md)
 - [ListAiSolutionConversations200Response](docs/ListAiSolutionConversations200Response.md)
 - [ListAiSolutionTelegramBots200Response](docs/ListAiSolutionTelegramBots200Response.md)
 - [ListAiSolutionTypes200Response](docs/ListAiSolutionTypes200Response.md)
 - [ListAiSolutions200Response](docs/ListAiSolutions200Response.md)
 - [Location](docs/Location.md)
 - [LocationDto](docs/LocationDto.md)
 - [Mailbox](docs/Mailbox.md)
 - [MailboxAutoReply](docs/MailboxAutoReply.md)
 - [MailboxForwardingIncoming](docs/MailboxForwardingIncoming.md)
 - [MailboxForwardingOutgoing](docs/MailboxForwardingOutgoing.md)
 - [MailboxResponse](docs/MailboxResponse.md)
 - [MailboxSpamFilter](docs/MailboxSpamFilter.md)
 - [MailboxV2](docs/MailboxV2.md)
 - [MailboxesBatchV2](docs/MailboxesBatchV2.md)
 - [MasterPresetOutApi](docs/MasterPresetOutApi.md)
 - [Meta](docs/Meta.md)
 - [Meta1](docs/Meta1.md)
 - [Meta2](docs/Meta2.md)
 - [Model](docs/Model.md)
 - [ModelBatch](docs/ModelBatch.md)
 - [ModelParamInfo](docs/ModelParamInfo.md)
 - [ModelParameter](docs/ModelParameter.md)
 - [ModelPriceTier](docs/ModelPriceTier.md)
 - [ModelV3](docs/ModelV3.md)
 - [Mongodb](docs/Mongodb.md)
 - [MountNetworkDrive](docs/MountNetworkDrive.md)
 - [Mysql](docs/Mysql.md)
 - [NatIn](docs/NatIn.md)
 - [Network](docs/Network.md)
 - [NetworkDrive](docs/NetworkDrive.md)
 - [NetworkDriveAvailableResource](docs/NetworkDriveAvailableResource.md)
 - [NetworkDrivePreset](docs/NetworkDrivePreset.md)
 - [NetworkDrivePresetRead](docs/NetworkDrivePresetRead.md)
 - [NetworkDrivePresetWrite](docs/NetworkDrivePresetWrite.md)
 - [NetworkDriveServiceListInner](docs/NetworkDriveServiceListInner.md)
 - [NetworkDriversResponse](docs/NetworkDriversResponse.md)
 - [NetworkEdit](docs/NetworkEdit.md)
 - [NetworkIn](docs/NetworkIn.md)
 - [NetworkOut](docs/NetworkOut.md)
 - [NetworkResponse](docs/NetworkResponse.md)
 - [NetworksResponse](docs/NetworksResponse.md)
 - [NodeGroupIn](docs/NodeGroupIn.md)
 - [NodeGroupInConfiguration](docs/NodeGroupInConfiguration.md)
 - [NodeGroupOut](docs/NodeGroupOut.md)
 - [NodeGroupResponse](docs/NodeGroupResponse.md)
 - [NodeGroupsResponse](docs/NodeGroupsResponse.md)
 - [NodeOut](docs/NodeOut.md)
 - [NodesResponse](docs/NodesResponse.md)
 - [NotificationSetting](docs/NotificationSetting.md)
 - [NotificationSettingChannel](docs/NotificationSettingChannel.md)
 - [NotificationSettingChannels](docs/NotificationSettingChannels.md)
 - [NotificationSettingType](docs/NotificationSettingType.md)
 - [OS](docs/OS.md)
 - [Opensearch](docs/Opensearch.md)
 - [Org](docs/Org.md)
 - [OriginNode](docs/OriginNode.md)
 - [OriginServer](docs/OriginServer.md)
 - [OutgoingIsDisabled](docs/OutgoingIsDisabled.md)
 - [OutgoingIsEnabled](docs/OutgoingIsEnabled.md)
 - [PerformActionOnBackupRequest](docs/PerformActionOnBackupRequest.md)
 - [PerformActionOnServerRequest](docs/PerformActionOnServerRequest.md)
 - [Person](docs/Person.md)
 - [Person2](docs/Person2.md)
 - [Policy](docs/Policy.md)
 - [Postgres](docs/Postgres.md)
 - [Postgresql](docs/Postgresql.md)
 - [PreloadCache](docs/PreloadCache.md)
 - [Preset](docs/Preset.md)
 - [PresetsBalancer](docs/PresetsBalancer.md)
 - [PresetsDbs](docs/PresetsDbs.md)
 - [PresetsResponse](docs/PresetsResponse.md)
 - [PresetsStorage](docs/PresetsStorage.md)
 - [Project](docs/Project.md)
 - [ProjectResource](docs/ProjectResource.md)
 - [PropertiesMysql](docs/PropertiesMysql.md)
 - [PropertiesValkey](docs/PropertiesValkey.md)
 - [Provider](docs/Provider.md)
 - [Providers](docs/Providers.md)
 - [Rabbitmq](docs/Rabbitmq.md)
 - [ReduceNodes](docs/ReduceNodes.md)
 - [RegenerateAiSolutionAiKey200Response](docs/RegenerateAiSolutionAiKey200Response.md)
 - [RegistriesResponse](docs/RegistriesResponse.md)
 - [RegistryEdit](docs/RegistryEdit.md)
 - [RegistryIn](docs/RegistryIn.md)
 - [RegistryInConfiguration](docs/RegistryInConfiguration.md)
 - [RegistryOut](docs/RegistryOut.md)
 - [RegistryOutDiskStats](docs/RegistryOutDiskStats.md)
 - [RegistryResponse](docs/RegistryResponse.md)
 - [RemoveCountries](docs/RemoveCountries.md)
 - [RemoveIps](docs/RemoveIps.md)
 - [Replica](docs/Replica.md)
 - [ReplicaDisk](docs/ReplicaDisk.md)
 - [RepositoriesResponse](docs/RepositoriesResponse.md)
 - [RepositoriesTagsResponse](docs/RepositoriesTagsResponse.md)
 - [Repository](docs/Repository.md)
 - [ResetAiSolutionChat](docs/ResetAiSolutionChat.md)
 - [ResetAiSolutionChat200Response](docs/ResetAiSolutionChat200Response.md)
 - [Resource](docs/Resource.md)
 - [ResourceTransfer](docs/ResourceTransfer.md)
 - [ResourceType](docs/ResourceType.md)
 - [ResourcesListResult](docs/ResourcesListResult.md)
 - [ResourcesReadParams](docs/ResourcesReadParams.md)
 - [ResourcesReadResult](docs/ResourcesReadResult.md)
 - [ResourcesReadResultContentsInner](docs/ResourcesReadResultContentsInner.md)
 - [RestorePoint](docs/RestorePoint.md)
 - [RetentionRuleIn](docs/RetentionRuleIn.md)
 - [RetentionRuleOut](docs/RetentionRuleOut.md)
 - [RetentionRulePeriod](docs/RetentionRulePeriod.md)
 - [RetentionRulesListResponse](docs/RetentionRulesListResponse.md)
 - [RetentionRulesResponse](docs/RetentionRulesResponse.md)
 - [RetrievalMode](docs/RetrievalMode.md)
 - [RetrievalModeRef](docs/RetrievalModeRef.md)
 - [RouterEdit](docs/RouterEdit.md)
 - [RouterIn](docs/RouterIn.md)
 - [RouterInIpsInner](docs/RouterInIpsInner.md)
 - [RouterInIpsInnerNat](docs/RouterInIpsInnerNat.md)
 - [RouterInNetworksInner](docs/RouterInNetworksInner.md)
 - [RouterInParentService](docs/RouterInParentService.md)
 - [RouterNetworkMeta](docs/RouterNetworkMeta.md)
 - [RouterNetworkMetaDhcp](docs/RouterNetworkMetaDhcp.md)
 - [RouterOut](docs/RouterOut.md)
 - [RouterOutIpsInner](docs/RouterOutIpsInner.md)
 - [RouterOutIpsInnerNat](docs/RouterOutIpsInnerNat.md)
 - [RouterOutNodesInner](docs/RouterOutNodesInner.md)
 - [RouterOutParentServicesInner](docs/RouterOutParentServicesInner.md)
 - [RouterPreset](docs/RouterPreset.md)
 - [RouterPresetsResponse](docs/RouterPresetsResponse.md)
 - [RouterResponse](docs/RouterResponse.md)
 - [RouterStatistic](docs/RouterStatistic.md)
 - [RouterStatisticListInner](docs/RouterStatisticListInner.md)
 - [RouterStatisticMeta](docs/RouterStatisticMeta.md)
 - [RouterStatisticsResponse](docs/RouterStatisticsResponse.md)
 - [RoutersResponse](docs/RoutersResponse.md)
 - [Rule](docs/Rule.md)
 - [S3Backup](docs/S3Backup.md)
 - [S3Subdomain](docs/S3Subdomain.md)
 - [SchemasBaseError](docs/SchemasBaseError.md)
 - [SchemasMeta](docs/SchemasMeta.md)
 - [SchemasPresetsResponse](docs/SchemasPresetsResponse.md)
 - [SendAiSolutionMessage](docs/SendAiSolutionMessage.md)
 - [SendAiSolutionMessage200Response](docs/SendAiSolutionMessage200Response.md)
 - [ServerBackup](docs/ServerBackup.md)
 - [ServerBackupDownloadUrl](docs/ServerBackupDownloadUrl.md)
 - [ServerBackupDownloadUrlRequest](docs/ServerBackupDownloadUrlRequest.md)
 - [ServerDisk](docs/ServerDisk.md)
 - [ServerIp](docs/ServerIp.md)
 - [ServerLog](docs/ServerLog.md)
 - [ServersConfigurator](docs/ServersConfigurator.md)
 - [ServersConfiguratorRequirements](docs/ServersConfiguratorRequirements.md)
 - [ServersOs](docs/ServersOs.md)
 - [ServersOsRequirements](docs/ServersOsRequirements.md)
 - [ServersPreset](docs/ServersPreset.md)
 - [ServersSoftware](docs/ServersSoftware.md)
 - [ServersSoftwareRequirements](docs/ServersSoftwareRequirements.md)
 - [ServersStatistics](docs/ServersStatistics.md)
 - [ServersStatisticsListInner](docs/ServersStatisticsListInner.md)
 - [ServersStatisticsMeta](docs/ServersStatisticsMeta.md)
 - [ServiceCostType](docs/ServiceCostType.md)
 - [ServicePrice](docs/ServicePrice.md)
 - [ServicePriceConfiguration](docs/ServicePriceConfiguration.md)
 - [ServicePriceType](docs/ServicePriceType.md)
 - [ServiceServicePrice](docs/ServiceServicePrice.md)
 - [ServiceServicePriceNodeGroupsInner](docs/ServiceServicePriceNodeGroupsInner.md)
 - [SetAgentSkill](docs/SetAgentSkill.md)
 - [SetAgentSkillForAgent200Response](docs/SetAgentSkillForAgent200Response.md)
 - [SetLabels](docs/SetLabels.md)
 - [SettingCondition](docs/SettingCondition.md)
 - [Skill](docs/Skill.md)
 - [SkillAgent](docs/SkillAgent.md)
 - [SkillCatalogItem](docs/SkillCatalogItem.md)
 - [SkillSaveMeta](docs/SkillSaveMeta.md)
 - [SkillScript](docs/SkillScript.md)
 - [SkillScriptInput](docs/SkillScriptInput.md)
 - [SkillVersion](docs/SkillVersion.md)
 - [SpamFilterIsDisabled](docs/SpamFilterIsDisabled.md)
 - [SpamFilterIsEnabled](docs/SpamFilterIsEnabled.md)
 - [SpamProtectionIsDisabled](docs/SpamProtectionIsDisabled.md)
 - [SpamProtectionIsEnabled](docs/SpamProtectionIsEnabled.md)
 - [SshKey](docs/SshKey.md)
 - [SshKeyUsedByInner](docs/SshKeyUsedByInner.md)
 - [StartGcScanResponse](docs/StartGcScanResponse.md)
 - [StaticRouteIn](docs/StaticRouteIn.md)
 - [StaticRouteOut](docs/StaticRouteOut.md)
 - [StaticRouteResponse](docs/StaticRouteResponse.md)
 - [StaticRoutesResponse](docs/StaticRoutesResponse.md)
 - [Statistics](docs/Statistics.md)
 - [StatisticsRequestsInner](docs/StatisticsRequestsInner.md)
 - [StatisticsTrafficInner](docs/StatisticsTrafficInner.md)
 - [Status](docs/Status.md)
 - [StatusCompanyInfo](docs/StatusCompanyInfo.md)
 - [StopAiSolutionChat](docs/StopAiSolutionChat.md)
 - [StreamError](docs/StreamError.md)
 - [Subdomain](docs/Subdomain.md)
 - [SyncAgentEntityLimits](docs/SyncAgentEntityLimits.md)
 - [SyncAgentEntityLimitsLimitsInner](docs/SyncAgentEntityLimitsLimitsInner.md)
 - [SyncAgentSkillAgentsVersions200Response](docs/SyncAgentSkillAgentsVersions200Response.md)
 - [SyncAgentSkillAgentsVersions200ResponseMeta](docs/SyncAgentSkillAgentsVersions200ResponseMeta.md)
 - [SyncAgentSkillVersionsForAgent200Response](docs/SyncAgentSkillVersionsForAgent200Response.md)
 - [SyncAiKeyLimits](docs/SyncAiKeyLimits.md)
 - [SyncAiKeyLimitsLimitsInner](docs/SyncAiKeyLimitsLimitsInner.md)
 - [Tags](docs/Tags.md)
 - [TextContent](docs/TextContent.md)
 - [TokenPackage](docs/TokenPackage.md)
 - [Tool](docs/Tool.md)
 - [Tool2](docs/Tool2.md)
 - [Tool2Annotations](docs/Tool2Annotations.md)
 - [ToolAuthData](docs/ToolAuthData.md)
 - [ToolAuthDataParams](docs/ToolAuthDataParams.md)
 - [ToolConfigField](docs/ToolConfigField.md)
 - [ToolMethod](docs/ToolMethod.md)
 - [ToolPrice](docs/ToolPrice.md)
 - [ToolTemplate](docs/ToolTemplate.md)
 - [ToolTemplateConfigSchema](docs/ToolTemplateConfigSchema.md)
 - [ToolsCallParams](docs/ToolsCallParams.md)
 - [ToolsCallResult](docs/ToolsCallResult.md)
 - [ToolsListResult](docs/ToolsListResult.md)
 - [TopLevelDomain](docs/TopLevelDomain.md)
 - [TopLevelDomainAllowedBuyPeriodsInner](docs/TopLevelDomainAllowedBuyPeriodsInner.md)
 - [TrafficUsage](docs/TrafficUsage.md)
 - [TransferStatus](docs/TransferStatus.md)
 - [TransferStatusErrorsInner](docs/TransferStatusErrorsInner.md)
 - [TransferStorageRequest](docs/TransferStorageRequest.md)
 - [URLType](docs/URLType.md)
 - [UpdateAdmin](docs/UpdateAdmin.md)
 - [UpdateAgent](docs/UpdateAgent.md)
 - [UpdateAgentEntityLimit](docs/UpdateAgentEntityLimit.md)
 - [UpdateAgentTool](docs/UpdateAgentTool.md)
 - [UpdateAiKey](docs/UpdateAiKey.md)
 - [UpdateAiKey200Response](docs/UpdateAiKey200Response.md)
 - [UpdateAiKeyLimit](docs/UpdateAiKeyLimit.md)
 - [UpdateAiSolution](docs/UpdateAiSolution.md)
 - [UpdateAppSettings200Response](docs/UpdateAppSettings200Response.md)
 - [UpdateAuthRestrictionsByCountriesRequest](docs/UpdateAuthRestrictionsByCountriesRequest.md)
 - [UpdateAutoBackup](docs/UpdateAutoBackup.md)
 - [UpdateBalancer](docs/UpdateBalancer.md)
 - [UpdateBot](docs/UpdateBot.md)
 - [UpdateCluster](docs/UpdateCluster.md)
 - [UpdateClusterConfiguration](docs/UpdateClusterConfiguration.md)
 - [UpdateClusterV2](docs/UpdateClusterV2.md)
 - [UpdateClusterV2DiskAutoscaling](docs/UpdateClusterV2DiskAutoscaling.md)
 - [UpdateClusterV2MaintenanceSlot](docs/UpdateClusterV2MaintenanceSlot.md)
 - [UpdateDatabaseCluster200Response](docs/UpdateDatabaseCluster200Response.md)
 - [UpdateDatabaseInstance409Response](docs/UpdateDatabaseInstance409Response.md)
 - [UpdateDedicatedServerRequest](docs/UpdateDedicatedServerRequest.md)
 - [UpdateDocument](docs/UpdateDocument.md)
 - [UpdateDomain](docs/UpdateDomain.md)
 - [UpdateDomainAutoProlongation200Response](docs/UpdateDomainAutoProlongation200Response.md)
 - [UpdateDomainMailInfoRequest](docs/UpdateDomainMailInfoRequest.md)
 - [UpdateDomainNameServers](docs/UpdateDomainNameServers.md)
 - [UpdateDomainNameServersNameServersInner](docs/UpdateDomainNameServersNameServersInner.md)
 - [UpdateFloatingIp](docs/UpdateFloatingIp.md)
 - [UpdateHttpResource](docs/UpdateHttpResource.md)
 - [UpdateInstance](docs/UpdateInstance.md)
 - [UpdateKafkaConfigParameters](docs/UpdateKafkaConfigParameters.md)
 - [UpdateKeyRequest](docs/UpdateKeyRequest.md)
 - [UpdateKnowledgebase](docs/UpdateKnowledgebase.md)
 - [UpdateMailbox](docs/UpdateMailbox.md)
 - [UpdateMailboxV2](docs/UpdateMailboxV2.md)
 - [UpdateMailboxV2200Response](docs/UpdateMailboxV2200Response.md)
 - [UpdateMaxBot](docs/UpdateMaxBot.md)
 - [UpdateNetworkDrive](docs/UpdateNetworkDrive.md)
 - [UpdateNotificationSettingsRequest](docs/UpdateNotificationSettingsRequest.md)
 - [UpdateNotificationSettingsRequestSettingsInner](docs/UpdateNotificationSettingsRequestSettingsInner.md)
 - [UpdateNotificationSettingsRequestSettingsInnerChannels](docs/UpdateNotificationSettingsRequestSettingsInnerChannels.md)
 - [UpdatePerson](docs/UpdatePerson.md)
 - [UpdateProject](docs/UpdateProject.md)
 - [UpdateRetentionRulesIn](docs/UpdateRetentionRulesIn.md)
 - [UpdateRule](docs/UpdateRule.md)
 - [UpdateS3Backup](docs/UpdateS3Backup.md)
 - [UpdateServer](docs/UpdateServer.md)
 - [UpdateServerConfigurator](docs/UpdateServerConfigurator.md)
 - [UpdateServerDiskBackupRequest](docs/UpdateServerDiskBackupRequest.md)
 - [UpdateServerDiskRequest](docs/UpdateServerDiskRequest.md)
 - [UpdateServerIPRequest](docs/UpdateServerIPRequest.md)
 - [UpdateServerNATRequest](docs/UpdateServerNATRequest.md)
 - [UpdateServerOSBootModeRequest](docs/UpdateServerOSBootModeRequest.md)
 - [UpdateSettings](docs/UpdateSettings.md)
 - [UpdateSkill](docs/UpdateSkill.md)
 - [UpdateStorageRequest](docs/UpdateStorageRequest.md)
 - [UpdateStorageRequestConfigurator](docs/UpdateStorageRequestConfigurator.md)
 - [UpdateStorageUser200Response](docs/UpdateStorageUser200Response.md)
 - [UpdateStorageUserRequest](docs/UpdateStorageUserRequest.md)
 - [UpdateTool](docs/UpdateTool.md)
 - [UpdateVpc](docs/UpdateVpc.md)
 - [UploadResult](docs/UploadResult.md)
 - [UploadSuccessful](docs/UploadSuccessful.md)
 - [UploadSuccessfulResponse](docs/UploadSuccessfulResponse.md)
 - [UrlStatus](docs/UrlStatus.md)
 - [Use](docs/Use.md)
 - [UserNode](docs/UserNode.md)
 - [Valkey](docs/Valkey.md)
 - [Vds](docs/Vds.md)
 - [VdsDisksInner](docs/VdsDisksInner.md)
 - [VdsImage](docs/VdsImage.md)
 - [VdsNetworksInner](docs/VdsNetworksInner.md)
 - [VdsNetworksInnerIpsInner](docs/VdsNetworksInnerIpsInner.md)
 - [VdsOs](docs/VdsOs.md)
 - [VdsSoftware](docs/VdsSoftware.md)
 - [Vpc](docs/Vpc.md)
 - [VpcPort](docs/VpcPort.md)
 - [VpcPortService](docs/VpcPortService.md)
 - [VpcService](docs/VpcService.md)
 - [WorkerPresetOutApi](docs/WorkerPresetOutApi.md)


<a id="documentation-for-authorization"></a>
## Documentation for Authorization


Authentication schemes defined for the API:
<a id="Bearer"></a>
### Bearer

- **Type**: HTTP Bearer Token authentication (JWT)

<a id="AiGatewayKey"></a>
### AiGatewayKey

- **Type**: HTTP Bearer Token authentication


## Recommendation

It's recommended to create an instance of `ApiClient` per thread in a multithreaded environment to avoid any potential issues.

## Author

info@timeweb.cloud

