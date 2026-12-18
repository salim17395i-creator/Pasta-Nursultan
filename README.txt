NURSULTAN LEGIT v6 - Fabric 1.21.4 (Java)
==========================================

ЧТО ЭТО
Меню как у Nursultan-клиента: 5 колонок + Config Manager.
Открывается и закрывается ПРАВЫМ ШИФТОМ (и ESC). Игра НЕ встаёт на паузу.
Все функции - ТОЛЬКО визуальные/информационные, всё реально работает:
  - Хитбоксы с настройками: цвет (8 цветов), прозрачность 20-100%, дальность 8-64.
    Рисуются ТОЛЬКО по прямой видимости (сквозь стены - нет).
  - Target ESP (легит-версия): вращающиеся частицы вокруг ВИДИМЫХ игроков.
    Ушёл за стену - частицы пропали. Информации сквозь блоки нет.
  - Kill Effect: частицы на месте гибели сущности (Hearts / Flames / Explosion).
  - Fullbright: гамма 15, при выключении возвращается прежняя.
  - Zoom: зажми C (или тумблер Zoom в меню).
  - HUD: ватермарк (настоящие FPS и пинг), координаты, броня с прочностью,
    CPS, Sprint, эффекты зелий, график FPS, WASD-индикатор, биом, направление.
  - Auto Jump - переключает ванильную настройку игры.
  - Config Manager: Save Config сохраняет всё в config/nursultan.cfg,
    Reset All сбрасывает. Панели меню перетаскиваются мышкой за заголовок.

ФАЙЛЫ ДЛЯ GITHUB (загружай через Add file -> Create new file,
путь пиши ЦЕЛИКОМ в поле имени файла):
  1. build.gradle
  2. settings.gradle
  3. gradle.properties
  4. src/main/resources/fabric.mod.json
  5. src/main/resources/assets/nursultan/lang/en_us.json
  6. src/main/resources/assets/nursultan/lang/ru_ru.json
  7. src/main/java/com/nursultan/NursultanClient.java
  8. src/main/java/com/nursultan/Config.java
  9. src/main/java/com/nursultan/ClickGuiScreen.java
  10. src/main/java/com/nursultan/HudOverlay.java
  11. src/main/java/com/nursultan/WorldRenderers.java
  12. src/main/java/com/nursultan/Particles.java
  13. src/main/java/com/nursultan/Fullbright.java
  14. src/main/java/com/nursultan/ZoomHandler.java
  15. .github/workflows/build.yml

ВАЖНО: сначала удали из репозитория ВСЕ старые .java файлы прошлых версий
(и старые build.gradle / gradle.properties / fabric.mod.json), потом
загружай эти 15 файлов. Если имена путей совпадают - просто перезапиши.

СБОРКА
Файл .github/workflows/build.yml сам собирает мод в GitHub Actions.
После загрузки последнего файла: вкладка Actions -> ждёшь 3-5 минут ->
зелёная галочка -> открой запуск -> внизу Artifacts -> Nursultan-Mod ->
скачай -> внутри jar.

УСТАНОВКА
1. jar -> папка mods твоего лаунчера (Pojav / FCL).
2. Fabric API для 1.21.4 тоже в mods: https://modrinth.com/mod/fabric-api
3. Ресурспак Nursultan_Pack_1.21.4.zip -> resourcepacks (он отдельный).

УПРАВЛЕНИЕ
  Правый Shift - открыть/закрыть меню
  ESC - закрыть меню
  C (удерживать) - зум
  Панели тянутся за заголовок, позиция сохраняется.

ЕСЛИ Actions КРАСНЫЙ
Скопируй текст ошибки целиком и пришли её - исправим точечно.
