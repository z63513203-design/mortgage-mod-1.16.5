Сборка мода в .jar для папки mods (Minecraft 1.16.5 Forge):
1. Установите JDK 8 (или 17 с поддержкой toolchain Java 8).
2. Распакуйте этот архив.
3. В терминале внутри папки проекта выполните:
   Windows: gradlew build
   Linux/macOS: ./gradlew build
   (Если gradlew отсутствует, скачайте официальный Forge MDK 1.16.5, перенесите туда папку src и выполните gradlew build.)
4. Готовый .jar появится в build/libs/mortgagemod-1.16.5-1.0.0.jar
5. Скопируйте его в .minecraft/mods/
