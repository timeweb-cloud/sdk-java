/*
 * Timeweb Cloud API
 * # Введение API Timeweb Cloud позволяет вам управлять ресурсами в облаке программным способом с использованием обычных HTTP-запросов.  Множество функций, которые доступны в панели управления Timeweb Cloud, также доступны через API, что позволяет вам автоматизировать ваши собственные сценарии.  В этой документации сперва будет описан общий дизайн и принципы работы API, а после этого конкретные конечные точки. Также будут приведены примеры запросов к ним.   ## Запросы Запросы должны выполняться по протоколу `HTTPS`, чтобы гарантировать шифрование транзакций. Поддерживаются следующие методы запроса: |Метод|Применение| |--- |--- | |GET|Извлекает данные о коллекциях и отдельных ресурсах.| |POST|Для коллекций создает новый ресурс этого типа. Также используется для выполнения действий с конкретным ресурсом.| |PUT|Обновляет существующий ресурс.| |PATCH|Некоторые ресурсы поддерживают частичное обновление, то есть обновление только части атрибутов ресурса, в этом случае вместо метода PUT будет использован PATCH.| |DELETE|Удаляет ресурс.|  Методы `POST`, `PUT` и `PATCH` могут включать объект в тело запроса с типом содержимого `application/json`.  ### Параметры в запросах Некоторые коллекции поддерживают пагинацию, поиск или сортировку в запросах. В параметрах запроса требуется передать: - `limit` — обозначает количество записей, которое необходимо вернуть  - `offset` — указывает на смещение, относительно начала списка  - `search` — позволяет указать набор символов для поиска  - `sort` — можно задать правило сортировки коллекции  ## Ответы Запросы вернут один из следующих кодов состояния ответа HTTP:  |Статус|Описание| |--- |--- | |200 OK|Действие с ресурсом было выполнено успешно.| |201 Created|Ресурс был успешно создан. При этом ресурс может быть как уже готовым к использованию, так и находиться в процессе запуска.| |204 No Content|Действие с ресурсом было выполнено успешно, и ответ не содержит дополнительной информации в теле.| |400 Bad Request|Был отправлен неверный запрос, например, в нем отсутствуют обязательные параметры и т. д. Тело ответа будет содержать дополнительную информацию об ошибке.| |401 Unauthorized|Ошибка аутентификации.| |403 Forbidden|Аутентификация прошла успешно, но недостаточно прав для выполнения действия.| |404 Not Found|Запрашиваемый ресурс не найден.| |409 Conflict|Запрос конфликтует с текущим состоянием.| |423 Locked|Ресурс из запроса заблокирован от применения к нему указанного метода.| |429 Too Many Requests|Был достигнут лимит по количеству запросов в единицу времени.| |500 Internal Server Error|При выполнении запроса произошла какая-то внутренняя ошибка. Чтобы решить эту проблему, лучше всего создать тикет в панели управления.|  ### Структура успешного ответа Все конечные точки будут возвращать данные в формате `JSON`. Ответы на `GET`-запросы будут иметь на верхнем уровне следующую структуру атрибутов:  |Название поля|Тип|Описание| |--- |--- |--- | |[entity_name]|object, object[], string[], number[], boolean|Динамическое поле, которое будет меняться в зависимости от запрашиваемого ресурса и будет содержать все атрибуты, необходимые для описания этого ресурса. Например, при запросе списка баз данных будет возвращаться поле `dbs`, а при запросе конкретного облачного сервера `server`. Для некоторых конечных точек в ответе может возвращаться сразу несколько ресурсов.| |meta|object|Опционально. Объект, который содержит вспомогательную информацию о ресурсе. Чаще всего будет встречаться при запросе коллекций и содержать поле `total`, которое будет указывать на количество элементов в коллекции.| |response_id|string|Опционально. В большинстве случаев в ответе будет содержаться ID ответа в формате UUIDv4, который однозначно указывает на ваш запрос внутри нашей системы. Если вам потребуется задать вопрос нашей поддержке, приложите к вопросу этот ID— так мы сможем найти ответ на него намного быстрее. Также вы можете использовать этот ID, чтобы убедиться, что это новый ответ на запрос и результат не был получен из кэша.|  Пример запроса на получение списка SSH-ключей: ```     HTTP/2.0 200 OK     {       \"ssh_keys\":[           {             \"body\":\"ssh-rsa AAAAB3NzaC1sdfghjkOAsBwWhs= example@device.local\",             \"created_at\":\"2021-09-15T19:52:27Z\",             \"expired_at\":null,             \"id\":5297,             \"is_default\":false,             \"name\":\"example@device.local\",             \"used_at\":null,             \"used_by\":[]           }       ],       \"meta\":{           \"total\":1       },       \"response_id\":\"94608d15-8672-4eed-8ab6-28bd6fa3cdf7\"     } ```  ### Структура ответа с ошибкой |Название поля|Тип|Описание| |--- |--- |--- | |status_code|number|Короткий числовой идентификатор ошибки.| |error_code|string|Короткий текстовый идентификатор ошибки, который уточняет числовой идентификатор и удобен для программной обработки. Самый простой пример — это код `not_found` для ошибки 404.| |message|string, string[]|Опционально. В большинстве случаев в ответе будет содержаться человекочитаемое подробное описание ошибки или ошибок, которые помогут понять, что нужно исправить.| |response_id|string|Опционально. В большинстве случае в ответе будет содержаться ID ответа в формате UUIDv4, который однозначно указывает на ваш запрос внутри нашей системы. Если вам потребуется задать вопрос нашей поддержке, приложите к вопросу этот ID — так мы сможем найти ответ на него намного быстрее.|  Пример: ```     HTTP/2.0 403 Forbidden     {       \"status_code\": 403,       \"error_code\":  \"forbidden\",       \"message\":     \"You do not have access for the attempted action\",       \"response_id\": \"94608d15-8672-4eed-8ab6-28bd6fa3cdf7\"     } ```  ## Статусы ресурсов Важно учесть, что при создании большинства ресурсов внутри платформы вам будет сразу возвращен ответ от сервера со статусом `200 OK` или `201 Created` и ID созданного ресурса в теле ответа, но при этом этот ресурс может быть ещё в *состоянии запуска*.  Для того чтобы понять, в каком состоянии сейчас находится ваш ресурс, мы добавили поле `status` в ответ на получение информации о ресурсе.  Список статусов будет отличаться в зависимости от типа ресурса. Увидеть поддерживаемый список статусов вы сможете в описании каждого конкретного ресурса.     ## Ограничение скорости запросов (Rate Limiting) Чтобы обеспечить стабильность для всех пользователей, Timeweb Cloud защищает API от всплесков входящего трафика, анализируя количество запросов c каждого аккаунта к каждой конечной точке.  Если ваше приложение отправляет более 20 запросов в секунду на одну конечную точку, то для этого запроса API может вернуть код состояния HTTP `429 Too Many Requests`.   ## Аутентификация Доступ к API осуществляется с помощью JWT-токена. Токенами можно управлять внутри панели управления Timeweb Cloud в разделе *API и Terraform*.  Токен необходимо передавать в заголовке каждого запроса в формате: ```   Authorization: Bearer $TIMEWEB_CLOUD_TOKEN ```  ## Формат примеров API Примеры в этой документации описаны с помощью `curl`, HTTP-клиента командной строки. На компьютерах `Linux` и `macOS` обычно по умолчанию установлен `curl`, и он доступен для загрузки на всех популярных платформах, включая `Windows`.  Каждый пример разделен на несколько строк символом `\\`, который совместим с `bash`. Типичный пример выглядит так: ```   curl -X PATCH      -H \"Content-Type: application/json\"      -H \"Authorization: Bearer $TIMEWEB_CLOUD_TOKEN\"      -d '{\"name\":\"Cute Corvus\",\"comment\":\"Development Server\"}'      \"https://api.timeweb.cloud/api/v1/dedicated/1051\" ``` - Параметр `-X` задает метод запроса. Для согласованности метод будет указан во всех примерах, даже если он явно не требуется для методов `GET`. - Строки `-H` задают требуемые HTTP-заголовки. - Примеры, для которых требуется объект JSON в теле запроса, передают требуемые данные через параметр `-d`.  Чтобы использовать приведенные примеры, не подставляя каждый раз в них свой токен, вы можете добавить токен один раз в переменные окружения в вашей консоли. Например, на `Linux` это можно сделать с помощью команды:  ``` TIMEWEB_CLOUD_TOKEN=\"token\" ```  После этого токен будет автоматически подставляться в ваши запросы.  Обратите внимание, что все значения в этой документации являются примерами. Не полагайтесь на IDы операционных систем, тарифов и т.д., используемые в примерах. Используйте соответствующую конечную точку для получения значений перед созданием ресурсов.   ## Версионирование API построено согласно принципам [семантического версионирования](https://semver.org/lang/ru). Это значит, что мы гарантируем обратную совместимость всех изменений в пределах одной мажорной версии.  Мажорная версия каждой конечной точки обозначается в пути запроса, например, запрос `/api/v1/servers` указывает, что этот метод имеет версию 1.
 *
 * The version of the OpenAPI document: 1.0.0
 * Contact: info@timeweb.cloud
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */


package org.openapitools.client.api;

import org.openapitools.client.ApiException;
import org.openapitools.client.model.ComponentsSchemasBaseError;
import java.io.File;
import org.openapitools.client.model.GcScansListResponse;
import org.openapitools.client.model.GetAccountDeductions403Response;
import org.openapitools.client.model.GetFinances400Response;
import org.openapitools.client.model.GetFinances401Response;
import org.openapitools.client.model.GetFinances429Response;
import org.openapitools.client.model.GetFinances500Response;
import org.openapitools.client.model.GetImage404Response;
import org.openapitools.client.model.RegistriesResponse;
import org.openapitools.client.model.RegistryEdit;
import org.openapitools.client.model.RegistryIn;
import org.openapitools.client.model.RegistryResponse;
import org.openapitools.client.model.RepositoriesResponse;
import org.openapitools.client.model.RepositoriesTagsResponse;
import org.openapitools.client.model.RetentionRulesListResponse;
import org.openapitools.client.model.RetentionRulesResponse;
import org.openapitools.client.model.SchemasPresetsResponse;
import org.openapitools.client.model.StartGcScanResponse;
import org.openapitools.client.model.UpdateRetentionRulesIn;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * API tests for ContainerRegistryApi
 */
@Disabled
public class ContainerRegistryApiTest {

    private final ContainerRegistryApi api = new ContainerRegistryApi();

    /**
     * Создание реестра
     *
     * Чтобы создать реестр, отправьте POST-запрос на &#x60;/api/v1/container-registry&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void createRegistryTest() throws ApiException {
        RegistryIn registryIn = null;
        RegistryResponse response = api.createRegistry(registryIn);
        // TODO: test validations
    }

    /**
     * Удаление реестра
     *
     * Чтобы удалить реестр, отправьте DELETE-запрос в &#x60;/api/v1/container-registry/{registry_id}&#x60;
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void deleteRegistryTest() throws ApiException {
        Integer registryId = null;
        api.deleteRegistry(registryId);
        // TODO: test validations
    }

    /**
     * Получение списка реестров контейнеров
     *
     * Чтобы получить список реестров, отправьте GET-запрос на &#x60;/api/v1/container-registry&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getRegistriesTest() throws ApiException {
        RegistriesResponse response = api.getRegistries();
        // TODO: test validations
    }

    /**
     * Получение информации о реестре
     *
     * Чтобы получить информацию о реестре, отправьте GET-запрос в &#x60;/api/v1/container-registry/{registry_id}&#x60;
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getRegistryTest() throws ApiException {
        Integer registryId = null;
        RegistryResponse response = api.getRegistry(registryId);
        // TODO: test validations
    }

    /**
     * Скачивание текстового отчёта сканирования реестра
     *
     * Чтобы скачать &#x60;.txt&#x60;-отчёт по выбранному сканированию с перечнем тегов к удалению, отправьте GET-запрос на &#x60;/api/v1/container-registry/{registry_id}/gc-scans/{scan_id}/report&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getRegistryGcScanReportTest() throws ApiException {
        Integer registryId = null;
        Integer scanId = null;
        String lang = null;
        String tz = null;
        File response = api.getRegistryGcScanReport(registryId, scanId, lang, tz);
        // TODO: test validations
    }

    /**
     * Получение истории сканирований реестра
     *
     * Чтобы получить пагинированный список завершённых ручных сканирований реестра контейнеров и флаг текущего выполнения &#x60;is_running&#x60;, отправьте GET-запрос на &#x60;/api/v1/container-registry/{registry_id}/gc-scans&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getRegistryGcScansTest() throws ApiException {
        Integer registryId = null;
        Integer limit = null;
        Integer offset = null;
        GcScansListResponse response = api.getRegistryGcScans(registryId, limit, offset);
        // TODO: test validations
    }

    /**
     * Получение списка тарифов
     *
     * Чтобы получить список тарифов, отправьте GET-запрос в &#x60;/api/v1/container-registry/presets&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getRegistryPresetsTest() throws ApiException {
        SchemasPresetsResponse response = api.getRegistryPresets();
        // TODO: test validations
    }

    /**
     * Получение списка репозиториев
     *
     * Чтобы получить список репозиториев, отправьте GET-запрос в &#x60;/api/v1/container-registry/{registry_id}/repositories&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getRegistryRepositoriesTest() throws ApiException {
        Integer registryId = null;
        RepositoriesResponse response = api.getRegistryRepositories(registryId);
        // TODO: test validations
    }

    /**
     * Получение списка репозиториев и их тегов
     *
     * Чтобы получить облегчённый список репозиториев и имён их тегов без метаданных манифестов, отправьте GET-запрос на &#x60;/api/v1/container-registry/{registry_id}/repositories/tags&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getRegistryRepositoriesTagsTest() throws ApiException {
        Integer registryId = null;
        RepositoriesTagsResponse response = api.getRegistryRepositoriesTags(registryId);
        // TODO: test validations
    }

    /**
     * Получение правил политики удаления образов
     *
     * Чтобы получить список правил политики удаления (GC) реестра контейнеров, отправьте GET-запрос на &#x60;/api/v1/container-registry/{registry_id}/retention-rules&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getRegistryRetentionRulesTest() throws ApiException {
        Integer registryId = null;
        RetentionRulesListResponse response = api.getRegistryRetentionRules(registryId);
        // TODO: test validations
    }

    /**
     * Запуск ручного сканирования реестра
     *
     * Чтобы асинхронно запустить пробное (&#x60;dry-run&#x60;) сканирование реестра без удаления образов, отправьте POST-запрос на &#x60;/api/v1/container-registry/{registry_id}/gc-scans&#x60;. Статус завершения можно отслеживать через GET-запрос на &#x60;/api/v1/container-registry/{registry_id}/gc-scans&#x60; по полю &#x60;is_running&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void startRegistryGcScanTest() throws ApiException {
        Integer registryId = null;
        StartGcScanResponse response = api.startRegistryGcScan(registryId);
        // TODO: test validations
    }

    /**
     * Обновление информации о реестре
     *
     * Чтобы обновить информацию о реестре, отправьте PATCH-запрос в &#x60;/api/v1/container-registry/{registry_id}&#x60;
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void updateRegistryTest() throws ApiException {
        Integer registryId = null;
        RegistryEdit registryEdit = null;
        RegistryResponse response = api.updateRegistry(registryId, registryEdit);
        // TODO: test validations
    }

    /**
     * Сохранение правил политики удаления образов
     *
     * Чтобы полностью обновить правила политики удаления (GC) реестра контейнеров, отправьте PUT-запрос на &#x60;/api/v1/container-registry/{registry_id}/retention-rules&#x60;. Передача пустого массива &#x60;rules: []&#x60; удаляет все правила.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void updateRegistryRetentionRulesTest() throws ApiException {
        Integer registryId = null;
        UpdateRetentionRulesIn updateRetentionRulesIn = null;
        RetentionRulesResponse response = api.updateRegistryRetentionRules(registryId, updateRetentionRulesIn);
        // TODO: test validations
    }

}
