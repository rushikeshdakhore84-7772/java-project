
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {

    static List<String[]> students = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0);

        server.createContext("/", exchange -> {

            byte[] data = Files.readAllBytes(
                Path.of("index.html"));

            exchange.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8");

            exchange.sendResponseHeaders(200, data.length);
            exchange.getResponseBody().write(data);
            exchange.close();
        });

        server.createContext("/style.css", exchange -> {

            byte[] data = Files.readAllBytes(
                Path.of("style.css"));

            exchange.getResponseHeaders().set(
                "Content-Type", "text/css");

            exchange.sendResponseHeaders(200, data.length);
            exchange.getResponseBody().write(data);
            exchange.close();
        });

        server.createContext("/add", exchange -> {

            String query = exchange.getRequestURI().getRawQuery();

            if (query != null) {
                String[] values = query.split("&");

                String name = decode(values[0]);
                String email = decode(values[1]);
                String course = decode(values[2]);

                students.add(new String[]{
                    name, email, course
                });
            }

            exchange.getResponseHeaders().set(
                "Location", "/");

            exchange.sendResponseHeaders(303, -1);
            exchange.close();
        });

        server.createContext("/students", exchange -> {

            StringBuilder json = new StringBuilder("[");
            
            for (int i = 0; i < students.size(); i++) {
                String[] s = students.get(i);

                if (i > 0) json.append(",");

                json.append("{")
                    .append("\"name\":\"").append(escape(s[0])).append("\",")
                    .append("\"email\":\"").append(escape(s[1])).append("\",")
                    .append("\"course\":\"").append(escape(s[2])).append("\"")
                    .append("}");
            }

            json.append("]");

            byte[] data = json.toString().getBytes(
                StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

            exchange.sendResponseHeaders(200, data.length);
            exchange.getResponseBody().write(data);
            exchange.close();
        });

        server.start();

        System.out.println("Server started!");
        System.out.println("Open http://localhost:8080");
    }

    static String decode(String value) {
        return URLDecoder.decode(
            value.substring(value.indexOf("=") + 1),
            StandardCharsets.UTF_8);
    }

    static String escape(String value) {
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}
