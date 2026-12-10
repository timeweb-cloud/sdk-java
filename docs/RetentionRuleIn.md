

# RetentionRuleIn


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **Integer** | ID существующего правила (опускается для нового правила) |  [optional] |
|**name** | **String** | Название правила |  |
|**allRepositories** | **Boolean** | Применять правило ко всем репозиториям реестра |  |
|**repositories** | **List&lt;String&gt;** | Список имён репозиториев (пустой, если all_repositories &#x3D; true) |  |
|**keepLast** | **Integer** | Количество последних образов, которые необходимо сохранить |  [optional] |
|**keepWithin** | **RetentionRulePeriod** |  |  [optional] |
|**protectTags** | **List&lt;String&gt;** | Список тегов, защищённых от удаления |  |



