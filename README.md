
# SmartBooking - Aplicación Android

## Descripción

SmartBooking es una aplicación móvil desarrollada en Java para la gestión de reservas de salas de coworking.

La aplicación permite a los usuarios registrarse, iniciar sesión, consultar salas disponibles, crear y administrar sus reservas y consultar su perfil. Los administradores cuentan con funcionalidades adicionales para gestionar usuarios y reservas.

La aplicación se comunica con un backend desarrollado en Django REST Framework mediante una API REST.

## Tecnologías utilizadas

- Java.
- Android Studio.
- Android SDK.
- Retrofit 2.9.0.
- Gson.
- OkHttp.
- Django REST Framework.
- JWT (JSON Web Token).
- Railway para el despliegue del backend.

## Requisitos

- Android Studio.
- JDK compatible con el proyecto.
- Android SDK 33.
- Dispositivo o emulador con Android 7.0 (API 24) o superior.
- Conexión a Internet.

## Configuración e instalación

1. Clonar el repositorio:

   git clone https://github.com/GuadalupeTurri/smartbooking-app.git

2. Abrir la carpeta del proyecto desde Android Studio.

3. Esperar a que Gradle sincronice las dependencias.

4. Verificar la conexión con el backend.

5. Ejecutar la aplicación desde Android Studio en un dispositivo o emulador.

## Conexión con el backend

La aplicación utiliza la siguiente URL base:

https://smartbooking-backend-production.up.railway.app/

La comunicación se realiza mediante Retrofit y Gson.

Las peticiones protegidas utilizan autenticación JWT mediante el encabezado:

Authorization: Bearer {access_token}

La aplicación almacena los tokens de acceso y renovación en SharedPreferences.

Cuando el access token vence, OkHttp intenta renovarlo utilizando el refresh token. Si la renovación falla por credenciales inválidas o vencidas, se eliminan los tokens y se vuelve al inicio de sesión.

## Funcionalidades

### Usuarios

- Registro de usuarios.
- Inicio y cierre de sesión.
- Validación de contraseña.
- Consulta del perfil.
- Autenticación mediante JWT.

### Reservas

- Consulta de salas.
- Creación de reservas.
- Consulta de reservas.
- Visualización del detalle.
- Modificación y cancelación de reservas.

### Administradores

- Consulta de usuarios.
- Gestión de usuarios.
- Gestión de reservas según los permisos del rol.

### Otras funcionalidades

- Pantalla Splash.
- Sala multimedia.
- Pantalla de contacto.
- Navegación entre actividades.

## Estructura del proyecto

- `api/`: clases para la comunicación con el backend, modelos y servicios.
- `MainActivity.java`: pantalla principal.
- `LoginActivity.java`: inicio de sesión.
- `RegistroActivity.java`: registro.
- `ReservasActivity.java`: listado de reservas.
- `NuevaReservaActivity.java`: creación de reservas.
- `ReservaDetalleActivity.java`: detalle y gestión de reservas.
- `PerfilActivity.java`: perfil del usuario.
- `UsuariosActivity.java`: administración de usuarios.
- `SplashActivity.java`: pantalla inicial.

## Rama de desarrollo

Durante el desarrollo se utiliza la rama `develop` y ramas de funcionalidades con el formato `feature/*`.

La rama `main` se reserva para la versión final del proyecto.

## Descargar aplicación Android

La versión 1.0.0 está disponible para descargar e instalar:

[Descargar SmartBooking APK](https://github.com/GuadalupeTurri/smartbooking-app/releases/download/v1.0.0/app-debug.apk)

También podés consultar la [página de Releases](https://github.com/GuadalupeTurri/smartbooking-app/releases).

## Repositorio

https://github.com/GuadalupeTurri/smartbooking-app

## Estado del proyecto

Versión 1.0.0 publicada. Proyecto académico desarrollado para la Tecnicatura Superior en Desarrollo Web y Aplicaciones Digitales.
