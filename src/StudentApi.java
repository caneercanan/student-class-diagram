import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;

// Simple REST API for the Student class
// GET    /students       -> list all students
// GET    /students/{id}  -> get one student
// POST   /students       -> add a new student
// PUT    /students/{id}  -> update a student
// DELETE /students/{id}  -> delete a student
public class StudentApi {

    private static ArrayList<Student> students = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        // some sample data
        students.add(new Student("Ali", "Yilmaz", "ali@mail.com", "20230001", "Computer Engineering", 3));
        students.add(new Student("Ayse", "Demir", "ayse@mail.com", "20230002", "Software Engineering", 2));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/students", StudentApi::handleRequest);
        server.start();
        System.out.println("Server is running on http://localhost:8080/students");
    }

    private static void handleRequest(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // find the id in the path, for example /students/20230001
        String id = null;
        String[] parts = path.split("/");
        if (parts.length > 2) {
            id = parts[2];
        }

        if (method.equals("GET")) {
            if (id == null) {
                getAllStudents(exchange);
            } else {
                getStudent(exchange, id);
            }
        } else if (method.equals("POST") && id == null) {
            addStudent(exchange);
        } else if (method.equals("PUT") && id != null) {
            updateStudent(exchange, id);
        } else if (method.equals("DELETE") && id != null) {
            deleteStudent(exchange, id);
        } else {
            sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
        }
    }

    // GET /students
    private static void getAllStudents(HttpExchange exchange) throws IOException {
        String json = "[";
        for (int i = 0; i < students.size(); i++) {
            json += toJson(students.get(i));
            if (i < students.size() - 1) {
                json += ", ";
            }
        }
        json += "]";
        sendResponse(exchange, 200, json);
    }

    // GET /students/{id}
    private static void getStudent(HttpExchange exchange, String id) throws IOException {
        Student s = findStudent(id);
        if (s == null) {
            sendResponse(exchange, 404, "{\"error\": \"Student not found\"}");
            return;
        }
        sendResponse(exchange, 200, toJson(s));
    }

    // POST /students
    private static void addStudent(HttpExchange exchange) throws IOException {
        HashMap<String, String> data = readBody(exchange);

        String studentId = data.get("studentId");
        String name = data.get("name");
        String surname = data.get("surname");
        String email = data.get("email");
        String department = data.get("department");
        String year = data.get("year");

        if (studentId == null || name == null || surname == null || email == null
                || department == null || year == null) {
            sendResponse(exchange, 400, "{\"error\": \"Missing fields\"}");
            return;
        }
        if (findStudent(studentId) != null) {
            sendResponse(exchange, 409, "{\"error\": \"Student already exists\"}");
            return;
        }

        int yearNumber;
        try {
            yearNumber = Integer.parseInt(year);
        } catch (NumberFormatException e) {
            sendResponse(exchange, 400, "{\"error\": \"Year must be a number\"}");
            return;
        }

        Student s = new Student(name, surname, email, studentId, department, yearNumber);
        students.add(s);
        sendResponse(exchange, 201, toJson(s));
    }

    // PUT /students/{id}
    private static void updateStudent(HttpExchange exchange, String id) throws IOException {
        Student s = findStudent(id);
        if (s == null) {
            sendResponse(exchange, 404, "{\"error\": \"Student not found\"}");
            return;
        }

        HashMap<String, String> data = readBody(exchange);

        // only change the fields that are sent
        if (data.get("name") != null) {
            s.setName(data.get("name"));
        }
        if (data.get("surname") != null) {
            s.setSurname(data.get("surname"));
        }
        if (data.get("email") != null) {
            s.setEmail(data.get("email"));
        }
        if (data.get("department") != null) {
            s.setDepartment(data.get("department"));
        }
        if (data.get("year") != null) {
            try {
                s.setYear(Integer.parseInt(data.get("year")));
            } catch (NumberFormatException e) {
                sendResponse(exchange, 400, "{\"error\": \"Year must be a number\"}");
                return;
            }
        }

        sendResponse(exchange, 200, toJson(s));
    }

    // DELETE /students/{id}
    private static void deleteStudent(HttpExchange exchange, String id) throws IOException {
        Student s = findStudent(id);
        if (s == null) {
            sendResponse(exchange, 404, "{\"error\": \"Student not found\"}");
            return;
        }
        students.remove(s);
        sendResponse(exchange, 200, "{\"message\": \"Student deleted\"}");
    }

    private static Student findStudent(String id) {
        for (Student s : students) {
            if (s.getStudentId().equals(id)) {
                return s;
            }
        }
        return null;
    }

    // reads a body like: name=Ali&surname=Yilmaz&year=3
    private static HashMap<String, String> readBody(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        HashMap<String, String> data = new HashMap<>();
        if (body.isEmpty()) {
            return data;
        }
        for (String pair : body.split("&")) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8);
                data.put(key, value);
            }
        }
        return data;
    }

    private static String toJson(Student s) {
        return "{\"studentId\": \"" + s.getStudentId() + "\", "
                + "\"name\": \"" + s.getName() + "\", "
                + "\"surname\": \"" + s.getSurname() + "\", "
                + "\"email\": \"" + s.getEmail() + "\", "
                + "\"department\": \"" + s.getDepartment() + "\", "
                + "\"year\": " + s.getYear() + "}";
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
}
