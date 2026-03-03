package app;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class HttpServer {

    private static Map<String, WebMethod> services = new HashMap<>();
    private static String staticFilesPath = "target/classes/webroot";
    private static int port = 8080;
    private static String prefix = "";
    private static boolean running = false;

    // carpeta para archivos estáticos.
    public static void staticfiles(String folder) {
        staticFilesPath = "target/classes" + folder;
    }

    // puerto del servidor.
    public static void port(int p) {
        port = p;
    }

    // prefijo a las rutas.
    public static void prefix(String p) {
        prefix = p;
    }

    // servicio GET.
    public static void get(String path, WebMethod method) {
        services.put(prefix + path, method);
        if (!running) {
            new Thread(() -> startServer()).start();
            running = true;
        }
    }

    private static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Servidor iniciado en el puerto: " + port);
            while (true) {
                try (Socket clientSocket = serverSocket.accept()) {
                    handleRequest(clientSocket);
                }
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void handleRequest(Socket clientSocket) throws IOException {
        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

        String firstLine = in.readLine();
        if (firstLine == null)
            return;

        String[] parts = firstLine.split(" ");
        if (parts.length < 2)
            return;

        String fullPath = parts[1];
        String path = fullPath;
        String queryString = null;

        if (fullPath.contains("?")) {
            int queryIdx = fullPath.indexOf("?");
            path = fullPath.substring(0, queryIdx);
            queryString = fullPath.substring(queryIdx + 1);
        }

        if (services.containsKey(path)) {
            String responseBody = services.get(path).execute(new HttpRequest(queryString), new HttpResponse());
            out.println("HTTP/1.1 200 OK");
            out.println("Content-Type: text/html");
            out.println();
            out.println(responseBody);
        } else {
            serveStaticFile(path, clientSocket);
        }
    }

    // Busca y entrega un archivo de la carpeta webroot.
    private static void serveStaticFile(String path, Socket clientSocket) throws IOException {
        File file = new File(staticFilesPath + path);

        if (file.exists() && !file.isDirectory()) {
            String contentType = Files.probeContentType(file.toPath());
            byte[] fileContent = Files.readAllBytes(file.toPath());

            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            out.println("HTTP/1.1 200 OK");
            out.println("Content-Type: " + (contentType != null ? contentType : "text/plain"));
            out.println("Content-Length: " + fileContent.length);
            out.println();
            clientSocket.getOutputStream().write(fileContent);
        } else {
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            out.println("HTTP/1.1 404 Not Found");
            out.println();
            out.println("<h1>No encontrado</h1><p>El recurso " + path
                    + " no existe. Prueba poniendo un archivo en webroot.</p>");
        }
    }
}