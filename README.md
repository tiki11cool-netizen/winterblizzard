# Winter Blizzard — Fabric, Minecraft 1.21.11

Постоянная метель под открытым небом, настоящие сугробы (minecraft:snow, 1–7 слоёв)
и следы на снегу. Команда `/blizzard [toggle|on|off]`, экран настроек в Mod Menu,
состояние хранится в `config/winterblizzard.properties` (`enabled=true/false`).

## Сборка
1. Нужен JDK 21.
2. В архиве нет `gradlew` и `gradle/wrapper/gradle-wrapper.jar` (их нельзя создать офлайн).
   Получите их одним из способов:
   - установлен Gradle: в папке проекта `gradle wrapper --gradle-version 9.2.1`;
   - или скопируйте `gradlew`, `gradlew.bat` и `gradle/wrapper/gradle-wrapper.jar`
     из шаблона https://fabricmc.net/develop/template
3. `./gradlew build` (Windows: `gradlew.bat build`).
4. Готовый мод: `build/libs/winterblizzard-1.0.0.jar` (не `*-sources.jar`).
5. Положите jar в `.minecraft/mods` вместе с Fabric API. Mod Menu — по желанию (экран настроек).
