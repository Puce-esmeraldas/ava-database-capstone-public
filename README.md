# Smart Clinic Management System

## Ejecutar en local

Con Java 17 o superior y Maven ya disponibles, ejecuta desde la raíz del repositorio:

```powershell
mvn -f app/pom.xml "-Dspring-boot.run.profiles=local" spring-boot:run
```

Abre [la clínica local](http://127.0.0.1:8091/). El perfil `local` crea la base H2 persistente en `app/target/clinic-local.mv.db` y prepara cuentas sintéticas y una cita para la agenda del día del arranque. El botón **Patient** abre el directorio público. Usa **Login** en el encabezado para entrar al portal del paciente.

| Rol | Usuario |
| --- | --- |
| Administrador | `admin.demo` |
| Médico | `doctor@example.test` |
| Paciente | `patient@example.test` |

Las tres cuentas de demostración usan la contraseña `ClinicDemo2026!`. Un `mvn clean` elimina también la base de demostración de `app/target`.

## Consultas reproducibles con curl en PowerShell

```powershell
$base = 'http://127.0.0.1:8091'
curl.exe -i "$base/doctor"
curl.exe -i "$base/doctor/filter/null/09:00/Cardiologist"

$login = '{"email":"patient@example.test","password":"ClinicDemo2026!"}' |
    curl.exe -sS --fail-with-body --json '@-' "$base/patient/login" | ConvertFrom-Json
$session = curl.exe -sS --fail-with-body "$base/patient/$($login.token)" | ConvertFrom-Json
curl.exe -i "$base/patient/$($session.patient.id)/patient/$($login.token)"
```

Usa `mvn -f app/pom.xml test` para comprobar el arranque con una base H2 en memoria. El perfil local usa H2 también para las recetas. Fuera de ese perfil, configura la conexión a MySQL con `CLINIC_JDBC_URL`, `CLINIC_DB_USER` y `CLINIC_DB_PASSWORD`, y la conexión a MongoDB con `CLINIC_MONGODB_URI`. La autenticación espera contraseñas guardadas como hashes BCrypt. Si se omite `CLINIC_JWT_SECRET`, se genera una clave efímera y las sesiones vencen al reiniciar el proceso.
