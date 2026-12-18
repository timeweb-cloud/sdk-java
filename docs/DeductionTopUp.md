

# DeductionTopUp

Пополнение баланса аккаунта.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**createdAt** | **String** | Дата и время пополнения по московскому времени в формате &#x60;YYYY-MM-DD HH:mm:ss.SSS&#x60;. |  |
|**amount** | **String** | Сумма пополнения. |  |
|**paymentMethod** | [**PaymentMethodEnum**](#PaymentMethodEnum) | Способ пополнения баланса. |  |
|**invoiceId** | **String** | Идентификатор счёта или &#x60;null&#x60;, если счёта нет. |  |



## Enum: PaymentMethodEnum

| Name | Value |
|---- | -----|
| PAYMENT | &quot;payment&quot; |
| CARD | &quot;card&quot; |
| FAST_PAYMENT | &quot;fast_payment&quot; |
| BANK_APP | &quot;bank_app&quot; |
| E_WALLET | &quot;e_wallet&quot; |
| GOOGLE_PAY | &quot;google_pay&quot; |
| APPLE_PAY | &quot;apple_pay&quot; |
| BANK_TRANSFER | &quot;bank_transfer&quot; |
| BANK_RECEIPT | &quot;bank_receipt&quot; |
| CASH | &quot;cash&quot; |
| BONUS | &quot;bonus&quot; |
| PARTNER | &quot;partner&quot; |
| INTERNAL | &quot;internal&quot; |
| DEFERRED | &quot;deferred&quot; |
| OTHER | &quot;other&quot; |



