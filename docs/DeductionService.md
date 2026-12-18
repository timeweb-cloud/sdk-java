

# DeductionService

Списания за услугу или ресурс в течение дня.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**serviceType** | **String** | Тип услуги. Например, &#x60;server&#x60; — облачный сервер, &#x60;ip&#x60; — публичный IP-адрес, &#x60;s3_usage&#x60; — исходящий трафик хранилища S3. |  |
|**serviceId** | **String** | Идентификатор ресурса. Возвращается только при &#x60;grouping&#x3D;resource&#x60;. Для разовых списаний и ресурсов, которые не удалось определить, возвращается &#x60;null&#x60;. |  [optional] |
|**name** | **String** | Название ресурса. Возвращается при &#x60;grouping&#x3D;resource&#x60;, если название известно. |  [optional] |
|**parentResource** | [**DeductionServiceParentResource**](DeductionServiceParentResource.md) |  |  [optional] |
|**project** | [**DeductionServiceProject**](DeductionServiceProject.md) |  |  |
|**paymentType** | [**PaymentTypeEnum**](#PaymentTypeEnum) | Тип списания. &#x60;periodical&#x60; — почасовое, &#x60;once&#x60; — разовое. |  |
|**amount** | **String** | Сумма списаний за день для этой группы. |  |



## Enum: PaymentTypeEnum

| Name | Value |
|---- | -----|
| PERIODICAL | &quot;periodical&quot; |
| ONCE | &quot;once&quot; |



