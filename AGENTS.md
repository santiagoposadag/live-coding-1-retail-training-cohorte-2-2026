# Ejecutar el proyecto

## Estructura Java

Maven (`mvn`) gestiona dependencias y construye el proyecto. El `pom.xml` de la
raiz es el agregador: lista los modulos que pertenecen al proyecto:

- `domain`: modelo y reglas de negocio, independiente de Spring.
- `application`: casos de uso y puerto `CustomerRepository`; depende de `domain`.
- `infrastructure`: API Spring Boot, adaptador JDBC/PostgreSQL y publicacion de
  mensajes en RabbitMQ; depende de `application`.
- `consumer`: aplicacion Spring Boot aparte que recibe los mensajes de RabbitMQ y
  los imprime. No depende de los otros modulos: solo comparte el JSON del mensaje.

El reactor Maven es el mecanismo que construye juntos los modulos listados en el
POM agregador y determina su orden a partir de sus dependencias. En este proyecto
construye `domain`, despues `application` y finalmente `infrastructure`. La
direccion de dependencias del codigo es `infrastructure -> application ->
domain`: `application` declara el puerto `CustomerRepository` y el adaptador
PostgreSQL de `infrastructure` lo implementa; Spring conecta ambos.

## Empaquetado y ejecucion

Al ejecutar `mvn clean verify` desde la raiz, Maven lee el POM agregador y
construye cada modulo en el orden del reactor. `clean` borra el `target` de cada
modulo. `verify` recorre las fases anteriores del ciclo Maven: compila los
`.java` a `.class` en `modulo/target/classes`, ejecuta las pruebas disponibles,
crea los JAR y completa la verificacion. En este proyecto, los artefactos quedan
en `domain/target/domain-0.0.1-SNAPSHOT.jar`,
`application/target/application-0.0.1-SNAPSHOT.jar` e
`infrastructure/target/infrastructure-0.0.1-SNAPSHOT.jar`.

Los POM declaran las dependencias entre modulos: `application` depende de
`domain`, e `infrastructure` depende de `application`. El plugin de Spring Boot
reempaca el JAR de infraestructura como ejecutable. En ese JAR, las clases y
recursos propios de infraestructura quedan en `BOOT-INF/classes`. Los JAR de
`application` y `domain`, junto con las dependencias externas, quedan anidados
en `BOOT-INF/lib`. Cada JAR de modulo ya contiene sus clases compiladas y sus
recursos de `src/main/resources`; el cargador de Spring Boot hace accesibles esos
JAR anidados a la JVM sin copiar manualmente los archivos ni instalar los
modulos.

Por eso se ejecuta con `java -jar`: la JVM inicia el cargador incluido por Spring
Boot, que prepara el classpath con `BOOT-INF/classes` y `BOOT-INF/lib`. PostgreSQL
y React no forman parte de ese JAR: Docker Compose levanta la base y Vite sirve
el frontend por separado.

Desde la raiz, en cuatro terminales:

```bash
docker compose -f docker/compose.yaml up -d
```

```bash
mvn clean verify
java -jar infrastructure/target/infrastructure-0.0.1-SNAPSHOT.jar
```

El consumer crea las colas, asi que debe arrancar antes de publicar mensajes:

```bash
java -jar consumer/target/consumer-0.0.1-SNAPSHOT.jar
```

```bash
cd frontend
npm install
npm run dev
```

```bash
open http://localhost:8081
open http://localhost:15672   # RabbitMQ: guest / guest
open http://localhost:5173
```

```bash
curl --fail http://localhost:8080/api/customers/42
curl --fail -X POST http://localhost:8080/api/customers \
  -H 'Content-Type: application/json' \
  -d '{"id":"100","name":"Grace Hopper"}'
curl --fail http://localhost:8080/api/customers/100
```

```bash
docker compose -f docker/compose.yaml down
```
