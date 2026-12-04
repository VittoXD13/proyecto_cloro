# Proyecto Cloro

Aplicacion Android para registrar y consultar mediciones de cloro. La app usa Retrofit para conectarse al backend Spring Boot y Room como cache local. Tambien consulta Open-Meteo para mostrar el clima actual de la ciudad elegida; este dato externo es solo contexto y no sustituye las mediciones de agua.

## Ejecutar

1. Inicia el backend independiente desde el repositorio hermano:

   ```powershell
   Set-Location ..\demo\Backend_cloro
   .\mvnw.cmd spring-boot:run
   ```

2. Abre la carpeta principal en Android Studio y ejecuta el modulo `app` en un emulador. La URL por defecto es `http://10.0.2.2:8080/api/v1/`.

Para probar desde un dispositivo fisico, compila con la IP local del equipo que ejecuta el backend:

```powershell
.\gradlew.bat -PAPI_BASE_URL=http://192.168.1.10:8080/api/v1/ :app:assembleDebug
```

Reemplaza `192.168.1.10` por la IP del equipo. Asegurate de que ambos dispositivos esten en la misma red y que el firewall permita el puerto 8080.

Los builds debug permiten HTTP para desarrollo local. Los builds release bloquean HTTP: configura `API_BASE_URL` con una URL HTTPS y despliega el backend detras de TLS. La app conserva el JWT solo en memoria y lo envia como `Authorization: Bearer`; al cerrar sesion lo elimina.

## Arquitectura del backend

El backend se organiza por capas en `..\demo\Backend_cloro\src\main\kotlin\com\cloro\backendcloro`:

- `api/controller`: controladores REST separados para puntos, mediciones, acciones y autenticacion.
- `api/dto`, `api/mapper`, `api/error` y `api/security`: contratos HTTP, conversion de respuestas, errores y validacion del token.
- `application`: casos de uso, reglas de negocio, autorizacion por rol/granja y errores de aplicacion.
- `infrastructure/persistence`: entidades JPA, repositorios Spring Data y datos de demostracion.
- `infrastructure/security`: emision y validacion de JWT firmados en el backend.

Los controladores traducen HTTP a comandos y delegan la logica en servicios; estos encapsulan las operaciones transaccionales y usan repositorios. Las rutas `/api/v1` y los formatos JSON existentes se mantienen para no romper la app Android.

## Pruebas y cobertura

Ejecuta `.\gradlew.bat :app:testDebugUnitTest jacocoDebugUnitTestCoverage`. El informe de JaCoCo queda en `app/build/reports/jacoco/jacocoDebugUnitTestReport/html/index.html` y verifica al menos 80% de cobertura de lineas en las reglas de dominio y validaciones.

Para validar el backend, ejecuta desde `..\demo\Backend_cloro`: `.\mvnw.cmd clean test`.

## APK release firmado

No guardes la clave privada ni contraseñas en Git. Genera tu propio keystore local con `keytool`, copia `keystore.properties.example` a `keystore.properties`, y configura sus cuatro valores:

```powershell
New-Item -ItemType Directory -Force app/keystore
keytool -genkeypair -v -keystore app/keystore/proyecto-cloro-release.jks -alias proyecto-cloro -keyalg RSA -keysize 2048 -validity 10000
Copy-Item keystore.properties.example keystore.properties
```

Reemplaza `REEMPLAZAR` por la contraseña elegida para el almacén y la clave. Luego genera el APK firmado:

```powershell
.\gradlew.bat :app:assembleRelease
```

El APK se genera en `app/build/outputs/apk/release/app-release.apk`. Conserva el `.jks` y sus contraseñas en un lugar privado; son necesarios para futuras actualizaciones.

## Usuarios de prueba

La clave de las cuentas iniciales es `cloro1234`:

- `operario1@demo.cloro`
- `supervisor1@demo.cloro`
- `jefatura1@demo.cloro`

El backend crea los usuarios, las granjas, puntos de control y mediciones de ejemplo en el primer inicio. Las cuentas adicionales siguen el mismo patron (`operario2`, `supervisor2`, `jefatura2`, etc.).
