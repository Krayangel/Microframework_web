# Mini-Framework Web

Proyecto sencillo para crear aplicaciones web en Java de forma rápida

## Cómo funciona

1.  **Registro**: Cuando usas `get("/ruta", ...)` o `staticfiles(...)`, el servidor guarda esa configuración.
2.  **Socket**: Abrimos un `ServerSocket` en el puerto 8080 y esperamos conexiones.
3.  **Procesamiento**: Cada vez que alguien entra a la página leemos la primera línea de la petición HTTP y buscamos si tenemos un servicio registrado para esa ruta o si existe un archivo en la carpeta de archivos estáticos.
4.  **Respuesta**: Enviamos el resultado de vuelta al navegador.

## Para probarlo

1.  **Compilae el proyecto** con Maven:
    ```bash
    mvn clean install
    ```
2.  **Ejecuta la clase** `MathServices`.
3.  **Abre tu navegador** y pruebar:
    -   `http://localhost:8080/App/hello?name=Pedro` (responderá "Hola Pedro")
    -   `http://localhost:8080/App/pi` (responderá el valor de PI)
    -   **Archivos estáticos**: Pon cualquier archivo (ej. `mi_foto.jpg`) en `src/main/resources/webroot` y búscalo como `http://localhost:8080/mi_foto.jpg`.

## Estructura del Proyecto

-   **app.HttpServer**: maneja los sockets y las rutas
-   **app.HttpRequest**: ayuda a leer los parámetros que vienen en la URL
-   **app.WebMethod**: permite usar funciones lambda
-   **src/main/resources/webroot**: Aquí se ponen los archivos estáticos
