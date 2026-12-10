

# RetentionRuleOut


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **Integer** | ID правила |  |
|**registryId** | **Integer** | ID реестра контейнеров |  |
|**name** | **String** | Название правила |  |
|**allRepositories** | **Boolean** | Применять ко всем репозиториям |  |
|**repositories** | **List&lt;String&gt;** | Список имён репозиториев |  |
|**keepLast** | **Integer** | Количество последних сохраняемых образов |  |
|**keepWithin** | **RetentionRulePeriod** |  |  |
|**protectTags** | **List&lt;String&gt;** | Список тегов, защищённых от удаления |  |
|**createdAt** | **OffsetDateTime** | Дата и время создания правила в формате ISO8601 |  |
|**updatedAt** | **OffsetDateTime** | Дата и время обновления правила в формате ISO8601 |  |



