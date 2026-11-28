# QuestTree
Basic porgramm for create your quest tree. 

## Запуск

Требуется JDK 21.0.9. Укажите его путь в переменной `JAVA_HOME`.
Gradle Wrapper загрузит Gradle 8.14.3 при первом запуске.

На Linux и macOS запустите `./gradlew run`, на Windows — `gradlew.bat run`.
Для открытия окна нужна графическая сессия.

В текущей облачной среде JDK и кэш Gradle подготовлены заранее.
В графической сессии запустите из корня проекта:

```sh
JAVA_HOME=/workspace/.questtree-tools/jdk-21.0.9 \
GRADLE_USER_HOME=/workspace/.questtree-tools/gradle-user-home \
./gradlew run
```

Этапы разработки, устройство ядра и запуск проверок описаны в [гайде](docs/DEVELOPMENT_GUIDE.md).
