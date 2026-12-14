# CORPALIV

Aplicación móvil para gestionar la participación, las colaboraciones y las solicitudes dirigidas a CORPALIV. El cliente Android está desarrollado con Kotlin y Jetpack Compose. La persistencia y autenticación se reparten entre dos microservicios Spring Boot.

## Integrantes

- Martín Lara
- Luca Buitano

## Arquitectura

```text
Android (Compose, MVVM)
  Pantallas -> ViewModels -> Repositorios -> Retrofit
                                      |-> usuario-service :8080 -> MySQL corpaliv_usuarios
                                      |-> colaboracion-service :8090 -> MySQL corpaliv_colaboraciones
  DataStore: sesión y caché de solicitudes
  Almacenamiento interno privado: imágenes
```

Android separa presentación, estado y acceso a datos. Los repositorios convierten respuestas HTTP y fallos de conexión en `ResultadoApi`; las solicitudes pueden consultarse desde la caché local cuando el servicio no responde. Los servicios Java aplican validación, reglas de dominio, JWT y persistencia JPA.

## Funcionalidades implementadas

- Registro, inicio y cierre de sesión con roles, validación y persistencia local de la sesión.
- Recuperación con token temporal, hash del código, vencimiento e intentos limitados.
- Consulta y modificación del perfil propio; administración de cuentas y roles reservada a ADMIN.
- Creación, consulta, actualización, cambio de estado y eliminación de solicitudes con autorización por propietario y rol.
- Caché local de solicitudes y almacenamiento local de fotografías de perfil/solicitud.
- Cámara, selector de imágenes y ubicación del dispositivo con gestión de permisos y errores.
- Contenido institucional y frase traducida desde servicios externos. La frase es complementaria y su fallo no bloquea registro ni solicitudes.

El código y las pruebas verifican la lógica de permisos, estados y errores. No se ejecutó una prueba manual en un dispositivo físico; el funcionamiento de cámara, galería y GPS queda pendiente de esa comprobación.

## Roles y permisos

| Rol | Función y permisos |
| --- | --- |
| DONANTE | Único rol de registro público. Crea colaboraciones y consulta las propias. |
| ENCARGADO_EMPRESA | Cuenta interna invitada. Ve solo colaboraciones asignadas a su empresa y registra seguimiento únicamente si hay consentimiento de contacto. |
| COORDINADOR | Cuenta interna invitada. Revisa, asigna colaboraciones a empresas y cambia estados; no administra cuentas. |
| ADMIN | Se crea con seed local protegido o invitación de otro ADMIN. Administra usuarios, empresas, roles e invitaciones. |

Todos usan la pantalla normal de inicio de sesión. El panel cambia según el rol del JWT. El endpoint público ignora cualquier rol que se envíe y crea DONANTE; no se puede registrar públicamente un encargado, coordinador ni administrador. Desde Administración se crean empresas y se envía una invitación de uso único, válida por 48 horas. La cuenta interna se activa desde “Tengo un código de invitación”. Una migración conserva las cuentas VOLUNTARIO y ALIADO existentes y las convierte a DONANTE.

## Endpoints

### `usuario-service` — puerto 8080

| Método y ruta | Acceso |
| --- | --- |
| `POST /api/usuarios/registro` | Público; siempre DONANTE. |
| `POST /api/usuarios/login` | Público. |
| `POST /api/usuarios/invitaciones` | JWT, solo ADMIN; invita a ENCARGADO_EMPRESA, COORDINADOR o ADMIN. |
| `POST /api/usuarios/invitaciones/aceptar` | Público con código válido de un solo uso. |
| `GET /api/empresas` | JWT, ADMIN o COORDINADOR. |
| `POST /api/empresas` | JWT, solo ADMIN. |
| `POST /api/usuarios/recuperacion/solicitar` | Público; genera código temporal. |
| `POST /api/usuarios/recuperacion/confirmar` | Público; confirma el código y la contraseña nueva. |
| `GET /api/usuarios` | JWT, solo ADMIN. |
| `GET /api/usuarios/perfil` | JWT, perfil del actor. |
| `PUT /api/usuarios/{id}` | JWT, actor o ADMIN. |
| `PUT /api/usuarios/{id}/rol` | JWT, solo ADMIN; roles internos se asignan mediante invitación. |
| `DELETE /api/usuarios/{id}` | JWT, solo ADMIN. |

### `colaboracion-service` — puerto 8090

| Método y ruta | Acceso |
| --- | --- |
| `POST /api/solicitudes` | JWT de DONANTE; el propietario se toma del token. |
| `GET /api/solicitudes` | JWT; coordinación/admin ven todas, encargado ve las asignadas a su empresa. |
| `GET /api/solicitudes/propietario/{correo}` | JWT, propietario o coordinación/admin. |
| `PUT /api/solicitudes/{id}` | JWT, propietario o coordinación/admin. |
| `PATCH /api/solicitudes/{id}/estado` | JWT, COORDINADOR o ADMIN. |
| `PATCH /api/solicitudes/{id}/empresa/{empresaId}` | JWT, COORDINADOR o ADMIN. |
| `PATCH /api/solicitudes/{id}/gestion-empresa` | JWT, encargado asignado; requiere consentimiento de contacto. |
| `DELETE /api/solicitudes/{id}` | JWT, propietario o ADMIN. |

Android utiliza estas rutas desde `app/src/main/java/com/example/corpaliv/data/network/UsuarioApi.kt` y `SolicitudApi.kt`. El emulador usa `10.0.2.2`; un dispositivo real necesita la IP accesible del equipo que ejecuta los servicios.
## Bases de datos y almacenamiento

| Servicio | Puerto | MySQL |
| --- | ---: | --- |
| `usuario-service` | 8080 | `corpaliv_usuarios` |
| `colaboracion-service` | 8090 | `corpaliv_colaboraciones` |

Las URL incluyen `createDatabaseIfNotExist=true`; MySQL crea las bases si faltan cuando el usuario de conexión tiene permiso `CREATE DATABASE`. `spring.jpa.hibernate.ddl-auto=update` crea y actualiza las tablas al arrancar. Esto no instala MySQL ni crea usuarios/permisos de MySQL. Los roles antiguos se migran conservando las cuentas.

MySQL guarda cuentas, roles, empresas y solicitudes. Android DataStore guarda localmente la sesión y la caché JSON de solicitudes. Las fotografías quedan en almacenamiento privado del dispositivo y no se copian a MySQL.

## Configuración y ejecución

1. Copia `.env.example` a `.env`, configura `DB_USERNAME`, `DB_PASSWORD`, `DB_URL_USUARIOS`, `DB_URL_COLABORACIONES` y el mismo `JWT_SECRET` de al menos 32 caracteres para ambos servicios. No compartas `.env`.
2. Para crear el primer ADMIN (y opcionalmente el primer COORDINADOR), habilita `CORPALIV_SEED_ENABLED` y define sus correos/contraseñas en variables de entorno locales; el seed está desactivado por defecto. Los siguientes usuarios internos se invitan desde el panel ADMIN.
3. Inicia usuario-service y colaboracion-service en terminales separadas:

   ```powershell
   cd microservicios/usuario-service
   .\mvnw.cmd spring-boot:run
   ```

   ```powershell
   cd microservicios/colaboracion-service
   .\mvnw.cmd spring-boot:run
   ```

4. Abre en Android Studio o construye el APK debug: `.\gradlew.bat :app:assembleDebug`. Se genera en `app/build/outputs/apk/debug/app-debug.apk`.
## Pruebas y cobertura

Ejecuta las pruebas Android:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Genera los informes HTML y XML:

```powershell
.\gradlew.bat :app:jacocoDebugUnitTestReport
.\gradlew.bat :app:jacocoCoreLogicReport
```

El primer informe incluye todas las clases Android. El segundo muestra el alcance de lógica (`Repository`, `data`, `model`, `ui/viewmodel` y `validation`); deja fuera pantallas, navegación, componentes y tema Compose, que permanecen incluidos en el informe completo. Los porcentajes y ambos alcances se documentan en `docs/INFORME_AUDITORIA.md`. Los informes se generan bajo `app/build/reports/jacoco/`.

Ejecuta las pruebas de cada servicio desde su carpeta:

```powershell
.\mvnw.cmd test
```

Los tests de contexto de ambos servicios usan H2 en memoria; no dependen de MySQL y no alteran las bases locales. La configuración productiva de ambos servicios sigue apuntando a MySQL. Los tests backend ejecutados y sus conteos están en el informe de auditoría.

## APK release y firma

La configuración release acepta el JKS y las claves mediante estas variables de proceso:

- `CORPALIV_KEYSTORE_PATH`
- `CORPALIV_KEYSTORE_PASSWORD`
- `CORPALIV_KEY_ALIAS`
- `CORPALIV_KEY_PASSWORD`

No se incluyeron contraseñas ni un keystore en el repositorio. Para validar y construir un APK release firmado, con las variables preparadas en la sesión local:

```powershell
.\gradlew.bat :app:assembleSignedRelease
```

Consulta `docs/APK_FIRMA.md` para crear y proteger el JKS y verificar la firma con `apksigner`. El APK debug usa la clave debug local de Android y no sustituye una firma release de distribución.

## Programación orientada a objetos

- `Usuario` y `SolicitudColaboracion` heredan de `EntidadAuditable` en sus respectivos servicios y reutilizan fechas/callbacks de persistencia.
- `ValidadorCampo<T>` define un contrato; `ValidadorTextoBase` centraliza reglas comunes y los validadores especializados sobrescriben el formato.
- `ContenidoInformativo` agrupa `ProgramaInstitucional` e `HistoriaImpacto`; `ParticipanteCorpaliv` se especializa en usuario y solicitud.
- `SesionLocalStorage`, `SolicitudesLocalCache`, `AlmacenamientoFotos` y las interfaces API separan contratos de implementaciones.

La defensa individual de 15 minutos y ejemplos de autorización están en `docs/DEFENSA_15_MINUTOS.md`.

## Seguridad del repositorio

`.gitignore` excluye `.env`, `local.properties`, cachés/build, JKS, keystores y propiedades locales de firma. `.env.example` contiene nombres de variables sin secretos.

Consulta `docs/ARCHIVOS_NUEVOS.md` para saber qué hacen el Gradle Wrapper, los archivos Kotlin/Java de esta fase, las pruebas y cuáles son necesarios para el APK o para desarrollo.

DB_USERNAME=root
DB_PASSWORD=5044tata
DB_URL_USUARIOS=jdbc:mysql://localhost:3306/corpaliv_usuarios?serverTimezone=UTC&createDatabaseIfNotExist=true
DB_URL_COLABORACIONES=jdbc:mysql://localhost:3306/corpaliv_colaboraciones?serverTimezone=UTC&createDatabaseIfNotExist=true
JWT_SECRET=cShBBHFrxpzOiC6t7srI/kIeuQfEQMsEseGxbYR0gQM=
CORPALIV_SEED_ENABLED=true
CORPALIV_ADMIN_EMAIL=lu.buitano@duocuc.cl
CORPALIV_ADMIN_PASSWORD=5044tata
