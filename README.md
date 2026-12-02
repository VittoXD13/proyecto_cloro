# Proyecto Cloro

Aplicacion Android para registrar y consultar mediciones de cloro. La app usa Retrofit para conectarse al backend Spring Boot y Room como cache local.

## Ejecutar

1. Inicia el backend Spring desde `C:\Users\Pablo\OneDrive\Documentos\demo\Backend_cloro`:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

2. Abre este proyecto en Android Studio y ejecuta el modulo `app` en un emulador. La URL por defecto es `http://10.0.2.2:8080/api/v1/`.

Para probar desde un dispositivo fisico, compila con la IP local del equipo que ejecuta el backend:

```powershell
.\gradlew.bat -PAPI_BASE_URL=http://192.168.1.10:8080/api/v1/ :app:assembleDebug
```

Reemplaza `192.168.1.10` por la IP del equipo. Asegurate de que ambos dispositivos esten en la misma red y que el firewall permita el puerto 8080.

## Usuarios de prueba

La clave de las cuentas iniciales es `cloro1234`:

- `operario1@demo.cloro`
- `supervisor1@demo.cloro`
- `jefatura1@demo.cloro`

El backend crea los usuarios, las granjas, puntos de control y mediciones de ejemplo en el primer inicio. Las cuentas adicionales siguen el mismo patron (`operario2`, `supervisor2`, `jefatura2`, etc.).
