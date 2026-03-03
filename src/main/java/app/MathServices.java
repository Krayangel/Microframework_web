package app;

import static app.HttpServer.*;

public class MathServices {
    public static void main(String[] args) {
        // carpeta de archivos estáticos
        staticfiles("/webroot");

        // prefijo para todos nuestros servicios
        prefix("/App");

        // servicios REST con funciones lambda
        get("/hello", (req, resp) -> "Hola " + req.getValues("name"));

        get("/pi", (req, resp) -> {
            return String.valueOf(Math.PI);
        });

        get("/euler", (req, resp) -> String.valueOf(Math.E));
    }
}
