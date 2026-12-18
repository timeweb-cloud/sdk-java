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
import org.openapitools.client.model.CreateDomainMailbox201Response;
import org.openapitools.client.model.CreateDomainMailboxRequest;
import org.openapitools.client.model.CreateDomainMailboxV2201Response;
import org.openapitools.client.model.CreateDomainMailboxV2Request;
import org.openapitools.client.model.CreateMultipleDomainMailboxes201Response;
import org.openapitools.client.model.CreateMultipleDomainMailboxesRequest;
import org.openapitools.client.model.CreateMultipleDomainMailboxesV2201Response;
import org.openapitools.client.model.CreateMultipleDomainMailboxesV2RequestInner;
import org.openapitools.client.model.GetAccountDeductions403Response;
import org.openapitools.client.model.GetAllMailboxesV2200Response;
import org.openapitools.client.model.GetDomainMailInfo200Response;
import org.openapitools.client.model.GetFinances400Response;
import org.openapitools.client.model.GetFinances401Response;
import org.openapitools.client.model.GetFinances429Response;
import org.openapitools.client.model.GetFinances500Response;
import org.openapitools.client.model.GetImage404Response;
import org.openapitools.client.model.GetMailboxes200Response;
import org.openapitools.client.model.UpdateDatabaseInstance409Response;
import org.openapitools.client.model.UpdateDomainMailInfoRequest;
import org.openapitools.client.model.UpdateMailbox;
import org.openapitools.client.model.UpdateMailboxV2;
import org.openapitools.client.model.UpdateMailboxV2200Response;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * API tests for MailApi
 */
@Disabled
public class MailApiTest {

    private final MailApi api = new MailApi();

    /**
     * Создание почтового ящика
     *
     * Чтобы создать почтовый ящик, отправьте POST-запрос на &#x60;/api/v1/mail/domains/{domain}&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void createDomainMailboxTest() throws ApiException {
        String domain = null;
        CreateDomainMailboxRequest createDomainMailboxRequest = null;
        CreateDomainMailbox201Response response = api.createDomainMailbox(domain, createDomainMailboxRequest);
        // TODO: test validations
    }

    /**
     * Создание почтового ящика
     *
     * Чтобы создать почтовый ящик, отправьте POST-запрос на &#x60;/api/v2/mail/domains/{domain}&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void createDomainMailboxV2Test() throws ApiException {
        String domain = null;
        CreateDomainMailboxV2Request createDomainMailboxV2Request = null;
        CreateDomainMailboxV2201Response response = api.createDomainMailboxV2(domain, createDomainMailboxV2Request);
        // TODO: test validations
    }

    /**
     * Множественное создание почтовых ящиков
     *
     * Чтобы создать почтовый ящики, отправьте POST-запрос на &#x60;/api/v1/mail/domains/{domain}/batch&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void createMultipleDomainMailboxesTest() throws ApiException {
        String domain = null;
        CreateMultipleDomainMailboxesRequest createMultipleDomainMailboxesRequest = null;
        CreateMultipleDomainMailboxes201Response response = api.createMultipleDomainMailboxes(domain, createMultipleDomainMailboxesRequest);
        // TODO: test validations
    }

    /**
     * Множественное создание почтовых ящиков
     *
     * Чтобы создать несколько почтовых ящиков одновременно, отправьте POST-запрос на &#x60;/api/v2/mail/domains/{domain}/batch&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void createMultipleDomainMailboxesV2Test() throws ApiException {
        String domain = null;
        List<CreateMultipleDomainMailboxesV2RequestInner> createMultipleDomainMailboxesV2RequestInner = null;
        CreateMultipleDomainMailboxesV2201Response response = api.createMultipleDomainMailboxesV2(domain, createMultipleDomainMailboxesV2RequestInner);
        // TODO: test validations
    }

    /**
     * Удаление почтового ящика
     *
     * Чтобы удалить почтовый ящик, отправьте DELETE-запрос на &#x60;/api/v1/mail/domains/{domain}/mailboxes/{mailbox}&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void deleteMailboxTest() throws ApiException {
        String domain = null;
        String mailbox = null;
        api.deleteMailbox(domain, mailbox);
        // TODO: test validations
    }

    /**
     * Получение списка всех почтовых ящиков аккаунта
     *
     * Чтобы получить список всех почтовых ящиков, отправьте GET-запрос на &#x60;/api/v2/mail&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getAllMailboxesV2Test() throws ApiException {
        Integer limit = null;
        Integer offset = null;
        String search = null;
        GetAllMailboxesV2200Response response = api.getAllMailboxesV2(limit, offset, search);
        // TODO: test validations
    }

    /**
     * Получение почтовой информации о домене
     *
     * Чтобы получить почтовую информацию о домене, отправьте GET-запрос на &#x60;/api/v1/mail/domains/{domain}/info&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getDomainMailInfoTest() throws ApiException {
        String domain = null;
        GetDomainMailInfo200Response response = api.getDomainMailInfo(domain);
        // TODO: test validations
    }

    /**
     * Получение списка почтовых ящиков домена
     *
     * Чтобы получить список почтовых ящиков домена, отправьте GET-запрос на &#x60;/api/v1/mail/domains/{domain}&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getDomainMailboxesTest() throws ApiException {
        String domain = null;
        Integer limit = null;
        Integer offset = null;
        String search = null;
        GetMailboxes200Response response = api.getDomainMailboxes(domain, limit, offset, search);
        // TODO: test validations
    }

    /**
     * Получение почтового ящика
     *
     * Чтобы получить почтовый ящик, отправьте GET-запрос на &#x60;/api/v1/mail/domains/{domain}/mailboxes/{mailbox}&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getMailboxTest() throws ApiException {
        String domain = null;
        String mailbox = null;
        CreateDomainMailbox201Response response = api.getMailbox(domain, mailbox);
        // TODO: test validations
    }

    /**
     * Получение почтового ящика
     *
     * Чтобы получить почтовый ящик, отправьте GET-запрос на &#x60;/api/v2/mail/domains/{domain}/mailboxes/{mailbox}&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getMailboxV2Test() throws ApiException {
        String domain = null;
        String mailbox = null;
        CreateDomainMailboxV2201Response response = api.getMailboxV2(domain, mailbox);
        // TODO: test validations
    }

    /**
     * Получение списка почтовых ящиков аккаунта
     *
     * Чтобы получить список почтовых ящиков аккаунта, отправьте GET-запрос на &#x60;/api/v1/mail&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void getMailboxesTest() throws ApiException {
        Integer limit = null;
        Integer offset = null;
        String search = null;
        GetMailboxes200Response response = api.getMailboxes(limit, offset, search);
        // TODO: test validations
    }

    /**
     * Изменение почтовой информации о домене
     *
     * Чтобы изменить почтовую информацию о домене, отправьте PATCH-запрос на &#x60;/api/v1/mail/domains/{domain}/info&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void updateDomainMailInfoTest() throws ApiException {
        String domain = null;
        UpdateDomainMailInfoRequest updateDomainMailInfoRequest = null;
        GetDomainMailInfo200Response response = api.updateDomainMailInfo(domain, updateDomainMailInfoRequest);
        // TODO: test validations
    }

    /**
     * Изменение почтового ящика
     *
     * Чтобы изменить почтовый ящик, отправьте PATCH-запрос на &#x60;/api/v1/mail/domains/{domain}/mailboxes/{mailbox}&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void updateMailboxTest() throws ApiException {
        String domain = null;
        String mailbox = null;
        UpdateMailbox updateMailbox = null;
        CreateDomainMailbox201Response response = api.updateMailbox(domain, mailbox, updateMailbox);
        // TODO: test validations
    }

    /**
     * Изменение почтового ящика
     *
     * Чтобы изменить почтовый ящик, отправьте PATCH-запрос на &#x60;/api/v2/mail/domains/{domain}/mailboxes/{mailbox}&#x60;.
     *
     * @throws ApiException if the Api call fails
     */
    @Test
    public void updateMailboxV2Test() throws ApiException {
        String domain = null;
        String mailbox = null;
        UpdateMailboxV2 updateMailboxV2 = null;
        UpdateMailboxV2200Response response = api.updateMailboxV2(domain, mailbox, updateMailboxV2);
        // TODO: test validations
    }

}
