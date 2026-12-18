# PaymentsApi

All URIs are relative to *https://api.timeweb.cloud*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**getAccountDeductions**](PaymentsApi.md#getAccountDeductions) | **GET** /api/v1/account/charges | Получение истории списаний |
| [**getFinances**](PaymentsApi.md#getFinances) | **GET** /api/v1/account/finances | Получение платежной информации |
| [**getServicePrices**](PaymentsApi.md#getServicePrices) | **GET** /api/v1/account/services/cost | Получение стоимости сервисов |


<a id="getAccountDeductions"></a>
# **getAccountDeductions**
> GetAccountDeductions200Response getAccountDeductions(dateFrom, dateTo, grouping)

Получение истории списаний

Возвращает списания и пополнения баланса аккаунта по дням. Для запроса нужен доступ к разделу «Финансы».  **История доступна с 1 мая 2026 года.** Если &#x60;date_from&#x60; раньше этой даты, API вернёт данные с 1 мая. Если &#x60;date_to&#x60; тоже раньше этой даты, массив &#x60;deductions&#x60; будет пустым.  Обе даты входят в период. Границы дня определяются по московскому времени (UTC+3). Чтобы получить данные за один день, укажите одинаковые даты. Если &#x60;date_to&#x60; в будущем, период заканчивается текущим днём.  API возвращает только дни со списаниями или пополнениями. Пагинации нет. При ошибке &#x60;too_many_charges&#x60; сократите период запроса.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.PaymentsApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    PaymentsApi apiInstance = new PaymentsApi(defaultClient);
    LocalDate dateFrom = LocalDate.parse("Fri May 01 00:00:00 UTC 2026"); // LocalDate | Начало периода в формате `YYYY-MM-DD`.
    LocalDate dateTo = LocalDate.parse("Sun May 31 00:00:00 UTC 2026"); // LocalDate | Конец периода в формате `YYYY-MM-DD`. Дата должна быть не раньше `date_from`.
    String grouping = "service_type"; // String | Группировка списаний внутри дня. `service_type` объединяет списания по типу услуги, проекту и типу списания. `resource` дополнительно разделяет их по ресурсам. Если ресурс за день сменил проект, списания по каждому проекту возвращаются отдельно.
    try {
      GetAccountDeductions200Response result = apiInstance.getAccountDeductions(dateFrom, dateTo, grouping);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling PaymentsApi#getAccountDeductions");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}
```

### Parameters

| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **dateFrom** | **LocalDate**| Начало периода в формате &#x60;YYYY-MM-DD&#x60;. | |
| **dateTo** | **LocalDate**| Конец периода в формате &#x60;YYYY-MM-DD&#x60;. Дата должна быть не раньше &#x60;date_from&#x60;. | |
| **grouping** | **String**| Группировка списаний внутри дня. &#x60;service_type&#x60; объединяет списания по типу услуги, проекту и типу списания. &#x60;resource&#x60; дополнительно разделяет их по ресурсам. Если ресурс за день сменил проект, списания по каждому проекту возвращаются отдельно. | [optional] [default to service_type] [enum: service_type, resource] |

### Return type

[**GetAccountDeductions200Response**](GetAccountDeductions200Response.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Списания и пополнения по дням. Все денежные суммы передаются в виде десятичных строк. |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **403** | Запрещено |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="getFinances"></a>
# **getFinances**
> GetFinances200Response getFinances()

Получение платежной информации

Чтобы получить платежную информацию, отправьте GET-запрос на &#x60;/api/v1/account/finances&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.PaymentsApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    PaymentsApi apiInstance = new PaymentsApi(defaultClient);
    try {
      GetFinances200Response result = apiInstance.getFinances();
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling PaymentsApi#getFinances");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**GetFinances200Response**](GetFinances200Response.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Объект JSON c ключом &#x60;finances&#x60; |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="getServicePrices"></a>
# **getServicePrices**
> GetServicePrices200Response getServicePrices()

Получение стоимости сервисов

Чтобы получить информацию о стоимости всех активных сервисов аккаунта, отправьте GET-запрос на &#x60;/api/v1/account/services/cost&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.PaymentsApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    PaymentsApi apiInstance = new PaymentsApi(defaultClient);
    try {
      GetServicePrices200Response result = apiInstance.getServicePrices();
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling PaymentsApi#getServicePrices");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**GetServicePrices200Response**](GetServicePrices200Response.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Объект JSON с ключом &#x60;services_costs&#x60; |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

