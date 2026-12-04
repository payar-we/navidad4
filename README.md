# Axiom Navidad (Fabric 1.21.1)

Comandos (cliente):
- /axiom navidad         -> activa nieve, brillitos en hojas y luces navideñas alrededor
- /axiom navidad parar   -> apaga todo (nieve, brillitos, luces y música)
- /axiom sonido <nombre> -> reproduce la canción (ej: /axiom sonido carol_of_the_bells)

Música: pon los .ogg en src/main/resources/assets/axiomnavidad/sounds/ (ver LEEME.txt).
Volumen de la música: VOLUMEN_MUSICA en AxiomNavidadClient.java (0.25 por defecto).

Compilar: necesitas Java 21. Desde esta carpeta:
  gradle wrapper      (solo la primera vez, si no existe gradlew)
  ./gradlew build
El .jar sale en build/libs/. Ponlo en la carpeta mods junto con Fabric API.
