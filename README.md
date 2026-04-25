# Users API tests

This project tests `GET /users` with WireMock.

Filter by age and gender. 
Sort by age (asc or desc).

Results saved in SQLite (`test_results.db`).

# Used

Java 17, Maven, TestNG, RestAssured, WireMock, Gson, Lombok, SQLite.

# Run tests

If Docker is running, WireMock runs in a container. If not, WireMock runs inside the JVM. Both ways use the same `mocks` folder.

