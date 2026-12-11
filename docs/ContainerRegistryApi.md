# ContainerRegistryApi

All URIs are relative to *https://api.timeweb.cloud*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**createRegistry**](ContainerRegistryApi.md#createRegistry) | **POST** /api/v1/container-registry | Создание реестра |
| [**deleteRegistry**](ContainerRegistryApi.md#deleteRegistry) | **DELETE** /api/v1/container-registry/{registry_id} | Удаление реестра |
| [**getRegistries**](ContainerRegistryApi.md#getRegistries) | **GET** /api/v1/container-registry | Получение списка реестров контейнеров |
| [**getRegistry**](ContainerRegistryApi.md#getRegistry) | **GET** /api/v1/container-registry/{registry_id} | Получение информации о реестре |
| [**getRegistryGcScanReport**](ContainerRegistryApi.md#getRegistryGcScanReport) | **GET** /api/v1/container-registry/{registry_id}/gc-scans/{scan_id}/report | Скачивание текстового отчёта сканирования реестра |
| [**getRegistryGcScans**](ContainerRegistryApi.md#getRegistryGcScans) | **GET** /api/v1/container-registry/{registry_id}/gc-scans | Получение истории сканирований реестра |
| [**getRegistryPresets**](ContainerRegistryApi.md#getRegistryPresets) | **GET** /api/v1/container-registry/presets | Получение списка тарифов |
| [**getRegistryRepositories**](ContainerRegistryApi.md#getRegistryRepositories) | **GET** /api/v1/container-registry/{registry_id}/repositories | Получение списка репозиториев |
| [**getRegistryRepositoriesTags**](ContainerRegistryApi.md#getRegistryRepositoriesTags) | **GET** /api/v1/container-registry/{registry_id}/repositories/tags | Получение списка репозиториев и их тегов |
| [**getRegistryRetentionRules**](ContainerRegistryApi.md#getRegistryRetentionRules) | **GET** /api/v1/container-registry/{registry_id}/retention-rules | Получение правил политики удаления образов |
| [**startRegistryGcScan**](ContainerRegistryApi.md#startRegistryGcScan) | **POST** /api/v1/container-registry/{registry_id}/gc-scans | Запуск ручного сканирования реестра |
| [**updateRegistry**](ContainerRegistryApi.md#updateRegistry) | **PATCH** /api/v1/container-registry/{registry_id} | Обновление информации о реестре |
| [**updateRegistryRetentionRules**](ContainerRegistryApi.md#updateRegistryRetentionRules) | **PUT** /api/v1/container-registry/{registry_id}/retention-rules | Сохранение правил политики удаления образов |


<a id="createRegistry"></a>
# **createRegistry**
> RegistryResponse createRegistry(registryIn)

Создание реестра

Чтобы создать реестр, отправьте POST-запрос на &#x60;/api/v1/container-registry&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    RegistryIn registryIn = new RegistryIn(); // RegistryIn | 
    try {
      RegistryResponse result = apiInstance.createRegistry(registryIn);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#createRegistry");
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
| **registryIn** | [**RegistryIn**](RegistryIn.md)|  | |

### Return type

[**RegistryResponse**](RegistryResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Информация о реестре |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="deleteRegistry"></a>
# **deleteRegistry**
> deleteRegistry(registryId)

Удаление реестра

Чтобы удалить реестр, отправьте DELETE-запрос в &#x60;/api/v1/container-registry/{registry_id}&#x60;

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    Integer registryId = 56; // Integer | ID реестра
    try {
      apiInstance.deleteRegistry(registryId);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#deleteRegistry");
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
| **registryId** | **Integer**| ID реестра | |

### Return type

null (empty response body)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **204** | Реестр удален |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **403** | Запрещено |  -  |
| **404** | Не найдено |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="getRegistries"></a>
# **getRegistries**
> RegistriesResponse getRegistries()

Получение списка реестров контейнеров

Чтобы получить список реестров, отправьте GET-запрос на &#x60;/api/v1/container-registry&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    try {
      RegistriesResponse result = apiInstance.getRegistries();
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#getRegistries");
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

[**RegistriesResponse**](RegistriesResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Список реестров |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="getRegistry"></a>
# **getRegistry**
> RegistryResponse getRegistry(registryId)

Получение информации о реестре

Чтобы получить информацию о реестре, отправьте GET-запрос в &#x60;/api/v1/container-registry/{registry_id}&#x60;

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    Integer registryId = 56; // Integer | ID реестра
    try {
      RegistryResponse result = apiInstance.getRegistry(registryId);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#getRegistry");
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
| **registryId** | **Integer**| ID реестра | |

### Return type

[**RegistryResponse**](RegistryResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Информация о реестре |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **403** | Запрещено |  -  |
| **404** | Не найдено |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="getRegistryGcScanReport"></a>
# **getRegistryGcScanReport**
> File getRegistryGcScanReport(registryId, scanId, lang, tz)

Скачивание текстового отчёта сканирования реестра

Чтобы скачать &#x60;.txt&#x60;-отчёт по выбранному сканированию с перечнем тегов к удалению, отправьте GET-запрос на &#x60;/api/v1/container-registry/{registry_id}/gc-scans/{scan_id}/report&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    Integer registryId = 1; // Integer | ID реестра контейнеров
    Integer scanId = 1; // Integer | ID сканирования
    String lang = "RU"; // String | Язык отчёта
    String tz = "Europe/Moscow"; // String | IANA-таймзона для форматирования даты в отчёте
    try {
      File result = apiInstance.getRegistryGcScanReport(registryId, scanId, lang, tz);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#getRegistryGcScanReport");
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
| **registryId** | **Integer**| ID реестра контейнеров | |
| **scanId** | **Integer**| ID сканирования | |
| **lang** | **String**| Язык отчёта | [optional] [default to RU] [enum: RU, EN] |
| **tz** | **String**| IANA-таймзона для форматирования даты в отчёте | [optional] [default to Europe/Moscow] |

### Return type

[**File**](File.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: text/plain, application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | TXT-файл отчёта сканирования реестра |  * Content-Type - MIME-тип файла <br>  * Content-Disposition - &#x60;attachment&#x60; с именем файла отчёта <br>  * Content-Length - Размер файла в байтах <br>  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **404** | Не найдено |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="getRegistryGcScans"></a>
# **getRegistryGcScans**
> GcScansListResponse getRegistryGcScans(registryId, limit, offset)

Получение истории сканирований реестра

Чтобы получить пагинированный список завершённых ручных сканирований реестра контейнеров и флаг текущего выполнения &#x60;is_running&#x60;, отправьте GET-запрос на &#x60;/api/v1/container-registry/{registry_id}/gc-scans&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    Integer registryId = 1; // Integer | ID реестра контейнеров
    Integer limit = 10; // Integer | Размер страницы
    Integer offset = 0; // Integer | Смещение страницы
    try {
      GcScansListResponse result = apiInstance.getRegistryGcScans(registryId, limit, offset);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#getRegistryGcScans");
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
| **registryId** | **Integer**| ID реестра контейнеров | |
| **limit** | **Integer**| Размер страницы | [optional] [default to 10] |
| **offset** | **Integer**| Смещение страницы | [optional] [default to 0] |

### Return type

[**GcScansListResponse**](GcScansListResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Список завершённых сканирований и статус текущего прогона |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **404** | Не найдено |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="getRegistryPresets"></a>
# **getRegistryPresets**
> SchemasPresetsResponse getRegistryPresets()

Получение списка тарифов

Чтобы получить список тарифов, отправьте GET-запрос в &#x60;/api/v1/container-registry/presets&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    try {
      SchemasPresetsResponse result = apiInstance.getRegistryPresets();
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#getRegistryPresets");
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

[**SchemasPresetsResponse**](SchemasPresetsResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Список тарифов |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="getRegistryRepositories"></a>
# **getRegistryRepositories**
> RepositoriesResponse getRegistryRepositories(registryId)

Получение списка репозиториев

Чтобы получить список репозиториев, отправьте GET-запрос в &#x60;/api/v1/container-registry/{registry_id}/repositories&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    Integer registryId = 56; // Integer | ID реестра
    try {
      RepositoriesResponse result = apiInstance.getRegistryRepositories(registryId);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#getRegistryRepositories");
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
| **registryId** | **Integer**| ID реестра | |

### Return type

[**RepositoriesResponse**](RepositoriesResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Список репозиториев |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="getRegistryRepositoriesTags"></a>
# **getRegistryRepositoriesTags**
> RepositoriesTagsResponse getRegistryRepositoriesTags(registryId)

Получение списка репозиториев и их тегов

Чтобы получить облегчённый список репозиториев и имён их тегов без метаданных манифестов, отправьте GET-запрос на &#x60;/api/v1/container-registry/{registry_id}/repositories/tags&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    Integer registryId = 1; // Integer | ID реестра контейнеров
    try {
      RepositoriesTagsResponse result = apiInstance.getRegistryRepositoriesTags(registryId);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#getRegistryRepositoriesTags");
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
| **registryId** | **Integer**| ID реестра контейнеров | |

### Return type

[**RepositoriesTagsResponse**](RepositoriesTagsResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Список репозиториев и их тегов |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **404** | Не найдено |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |
| **502** | Ошибка получения списка репозиториев или тегов из реестра |  -  |
| **504** | Превышено время ожидания ответа от реестра |  -  |

<a id="getRegistryRetentionRules"></a>
# **getRegistryRetentionRules**
> RetentionRulesListResponse getRegistryRetentionRules(registryId)

Получение правил политики удаления образов

Чтобы получить список правил политики удаления (GC) реестра контейнеров, отправьте GET-запрос на &#x60;/api/v1/container-registry/{registry_id}/retention-rules&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    Integer registryId = 1; // Integer | ID реестра контейнеров
    try {
      RetentionRulesListResponse result = apiInstance.getRegistryRetentionRules(registryId);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#getRegistryRetentionRules");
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
| **registryId** | **Integer**| ID реестра контейнеров | |

### Return type

[**RetentionRulesListResponse**](RetentionRulesListResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Список правил политики удаления |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **404** | Не найдено |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="startRegistryGcScan"></a>
# **startRegistryGcScan**
> StartGcScanResponse startRegistryGcScan(registryId)

Запуск ручного сканирования реестра

Чтобы асинхронно запустить пробное (&#x60;dry-run&#x60;) сканирование реестра без удаления образов, отправьте POST-запрос на &#x60;/api/v1/container-registry/{registry_id}/gc-scans&#x60;. Статус завершения можно отслеживать через GET-запрос на &#x60;/api/v1/container-registry/{registry_id}/gc-scans&#x60; по полю &#x60;is_running&#x60;.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    Integer registryId = 1; // Integer | ID реестра контейнеров
    try {
      StartGcScanResponse result = apiInstance.startRegistryGcScan(registryId);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#startRegistryGcScan");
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
| **registryId** | **Integer**| ID реестра контейнеров | |

### Return type

[**StartGcScanResponse**](StartGcScanResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **202** | Сканирование запущено |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **403** | Запрещено |  -  |
| **404** | Не найдено |  -  |
| **409** | Реестр не в статусе started или сканирование уже выполняется |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |
| **502** | Ошибка запуска сканирования |  -  |

<a id="updateRegistry"></a>
# **updateRegistry**
> RegistryResponse updateRegistry(registryId, registryEdit)

Обновление информации о реестре

Чтобы обновить информацию о реестре, отправьте PATCH-запрос в &#x60;/api/v1/container-registry/{registry_id}&#x60;

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    Integer registryId = 56; // Integer | ID реестра
    RegistryEdit registryEdit = new RegistryEdit(); // RegistryEdit | 
    try {
      RegistryResponse result = apiInstance.updateRegistry(registryId, registryEdit);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#updateRegistry");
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
| **registryId** | **Integer**| ID реестра | |
| **registryEdit** | [**RegistryEdit**](RegistryEdit.md)|  | |

### Return type

[**RegistryResponse**](RegistryResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Информация о реестре |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **403** | Запрещено |  -  |
| **404** | Не найдено |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |

<a id="updateRegistryRetentionRules"></a>
# **updateRegistryRetentionRules**
> RetentionRulesResponse updateRegistryRetentionRules(registryId, updateRetentionRulesIn)

Сохранение правил политики удаления образов

Чтобы полностью обновить правила политики удаления (GC) реестра контейнеров, отправьте PUT-запрос на &#x60;/api/v1/container-registry/{registry_id}/retention-rules&#x60;. Передача пустого массива &#x60;rules: []&#x60; удаляет все правила.

### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.auth.*;
import org.openapitools.client.models.*;
import org.openapitools.client.api.ContainerRegistryApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.timeweb.cloud");
    
    // Configure HTTP bearer authorization: Bearer
    HttpBearerAuth Bearer = (HttpBearerAuth) defaultClient.getAuthentication("Bearer");
    Bearer.setBearerToken("BEARER TOKEN");

    ContainerRegistryApi apiInstance = new ContainerRegistryApi(defaultClient);
    Integer registryId = 1; // Integer | ID реестра контейнеров
    UpdateRetentionRulesIn updateRetentionRulesIn = new UpdateRetentionRulesIn(); // UpdateRetentionRulesIn | 
    try {
      RetentionRulesResponse result = apiInstance.updateRegistryRetentionRules(registryId, updateRetentionRulesIn);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling ContainerRegistryApi#updateRegistryRetentionRules");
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
| **registryId** | **Integer**| ID реестра контейнеров | |
| **updateRetentionRulesIn** | [**UpdateRetentionRulesIn**](UpdateRetentionRulesIn.md)|  | |

### Return type

[**RetentionRulesResponse**](RetentionRulesResponse.md)

### Authorization

[Bearer](../README.md#Bearer)

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Обновлённый список правил политики удаления |  -  |
| **400** | Некорректный запрос |  -  |
| **401** | Не авторизован |  -  |
| **403** | Запрещено |  -  |
| **404** | Не найдено |  -  |
| **409** | Конфликт правил, реестр не запущен или уже выполняется синхронизация политик |  -  |
| **429** | Слишком много запросов |  -  |
| **500** | Внутренняя ошибка сервера |  -  |
| **502** | Ошибка синхронизации политик удаления |  -  |
| **504** | Превышено время ожидания синхронизации политик удаления |  -  |

