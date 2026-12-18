

# DailyDeduction

Операции по балансу аккаунта за один день.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**date** | **LocalDate** | Дата операций по московскому времени. |  |
|**amount** | **String** | Общая сумма списаний за день. Пополнения в неё не входят. |  |
|**services** | [**List&lt;DeductionService&gt;**](DeductionService.md) | Списания за день по убыванию суммы. Если за день были только пополнения, массив пуст. |  |
|**topUps** | [**List&lt;DeductionTopUp&gt;**](DeductionTopUp.md) | Пополнения баланса за день, начиная с последнего. |  |



