# Тестирование сетевого слоя

Приложение хранит список задач в SQLite и ходит в API задач.

- Ветка `qa-kotlin-6-1` — тесты списка задач с mock-объектом хранилища и проверка SQLite.
- Ветка `qa-kotlin-6-2` — тесты API на MockWebServer: GET, POST, DELETE.

Готовый отчёт Allure лежит в `reports/allure-report`: откройте `index.html`.

Собрать его заново:

```bash
./gradlew test
allure generate reports/allure-results -o reports/allure-report --clean
```
