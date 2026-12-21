# Student API

A simple API for the Student class using HTTP methods.
It uses Java's built-in `HttpServer`, so no extra library is needed.

## How to run

```
cd src
javac *.java
java StudentApi
```

The server runs on `http://localhost:8080/students`.

## Endpoints

| Method | URL | Description |
|---|---|---|
| GET | /students | Get all students |
| GET | /students/{id} | Get one student |
| POST | /students | Add a new student |
| PUT | /students/{id} | Update a student |
| DELETE | /students/{id} | Delete a student |

## Examples (with curl)

Get all students:
```
curl http://localhost:8080/students
```

Get one student:
```
curl http://localhost:8080/students/20230001
```

Add a new student:
```
curl -X POST -d "studentId=20230003&name=Mehmet&surname=Kaya&email=mehmet@mail.com&department=Computer Engineering&year=1" http://localhost:8080/students
```

Update a student:
```
curl -X PUT -d "year=4" http://localhost:8080/students/20230001
```

Delete a student:
```
curl -X DELETE http://localhost:8080/students/20230002
```

## Status codes

| Code | Meaning |
|---|---|
| 200 | OK |
| 201 | Student created |
| 400 | Missing or wrong fields |
| 404 | Student not found |
| 405 | Method not allowed |
| 409 | Student already exists |
