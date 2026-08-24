# A LAS MALAS - Boveda Tactica de Ahorro

Version en Java (Spring Boot + JPA/Hibernate + MySQL) del prototipo
`a_las_malas.html`. El backend queda completamente implementado y el
frontend (servido por el propio Spring Boot en `src/main/resources/static/index.html`)
ya habla con la API en vez de guardar todo en memoria del navegador.

## Estructura

```
src/main/java/com/alasmalas/bovedatactica/
  model/            Entidades JPA: Usuario, Contrato, Mision, LogEvento, FraseCastigo
  model/enums/       Rol, Tolerancia, Compromiso, TipoLog, EstadoMision
  repository/        Interfaces Spring Data JPA
  dto/               Objetos de entrada/salida de la API (incluye EstadoDTO, la
                     "fotografia" completa del contrato que consume el frontend)
  service/           Logica de negocio (equivalente a las funciones del <script>
                     del prototipo): AuthService, ContratoService, MisionService,
                     AdminService, FraseCastigoService, LogService, EstadoService
                     y MisionScheduler (tarea programada que reemplaza el
                     setInterval(tick,1000) del HTML original)
  controller/         Endpoints REST (/api/auth, /api/contratos, /api/misiones,
                     /api/admin, /api/frases)
  exception/          Manejo centralizado de errores (404/401/400/409 con JSON)
  bootstrap/          DataSeeder: crea los usuarios demo al arrancar

src/main/resources/
  application.properties   Conexion a MySQL (AJUSTA usuario/password aqui)
  static/index.html         El frontend (mismo diseño del prototipo, conectado
                            a la API por fetch())

database/alasmalas_schema.sql   Script de referencia (no obligatorio, ver abajo)
```

## Como correrlo

1. Instala JDK 17+ y ten MySQL corriendo en `localhost:3306`.
2. Abre `src/main/resources/application.properties` y cambia
   `spring.datasource.username` / `spring.datasource.password` por tus
   credenciales reales de MySQL. La base `alasmalas_db` se crea sola gracias a
   `createDatabaseIfNotExist=true` en la URL (necesitas que el usuario tenga
   permiso para crear bases), y las tablas se crean solas gracias a
   `spring.jpa.hibernate.ddl-auto=update`. El script `database/alasmalas_schema.sql`
   es solo un respaldo por si prefieres crear todo a mano.
3. Desde la carpeta del proyecto:
   ```
   mvn spring-boot:run
   ```
   o abre la carpeta como proyecto Maven en tu IDE (IntelliJ / Eclipse / VS Code)
   y corre la clase `AlasMalasApplication`.
4. Abre `http://localhost:8080` en el navegador. Ahi mismo esta servido el
   frontend (no hace falta abrir el .html por separado).
5. Al arrancar por primera vez, `DataSeeder` crea automaticamente los dos
   usuarios demo (los mismos del prototipo):
   - Operativo: `usuario` / `1234`
   - Administrador: `admin` / `admin1234`

## Flujo de la app

1. El administrador inicia sesion, pasa por el wizard de 4 pasos (objetivo,
   multa/plazo, misiones, tolerancia) y firma el contrato -> `POST /api/contratos`.
2. Desde ahi, tanto el admin como el operativo ven el Centro de mando, la
   Boveda y (solo el admin) el Panel Admin, todo alimentado por
   `GET /api/contratos/estado`.
3. Cuando una mision obligatoria vence sin validarse, `MisionScheduler`
   (una tarea `@Scheduled` que corre cada 30 segundos en el servidor) aplica
   la multa automaticamente: mueve el dinero de `liquidez` a `boveda` y lo
   registra en el log — exactamente igual que el `tick()` del prototipo, pero
   ahora corriendo en el servidor y persistido en la base de datos en vez de
   solo en la pestaña del navegador.
4. El frontend hace polling cada 15 segundos para refrescar el estado (por si
   el scheduler aplico una multa o el admin hizo cambios desde otra sesion), y
   ademas calcula los conteos regresivos segundo a segundo del lado del
   cliente para que se vea fluido, igual que el original.

## Notas

- Las contrasenas de los usuarios demo se guardan y comparan en texto plano,
  igual que en el prototipo. Es intencional para mantenerlo simple; NO lo
  hagas asi en una aplicacion real (usa `BCryptPasswordEncoder`).
- El modelo asume un solo contrato activo por instalacion (un admin
  configurando a un operativo), igual que el prototipo original solo manejaba
  un "state" compartido entre las dos sesiones de demo.
- Si quieres verificar tu propia copia antes de correrla, puedes compilar con
  `mvn compile` (necesitas acceso a Maven Central) para confirmar que todo
  compila en tu maquina.
