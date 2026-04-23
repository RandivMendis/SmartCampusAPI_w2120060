# Smart Campus Sensor & Room Management API

## 1. Project Overview
The "Smart Campus" API is a high-performance, robust RESTful web service built to manage a university's infrastructure, specifically its Rooms and the diverse array of Sensors (e.g., CO2 monitors, occupancy trackers, temperature sensors) deployed within them. 

Built strictly with **Java and JAX-RS (Jersey)**, this API avoids heavy frameworks like Spring Boot and operates without an external database, utilizing thread-safe in-memory data structures (`ConcurrentHashMap`) to manage state. The system features a logical resource hierarchy, hypermedia discovery, sub-resource locators for historical reading logs, and a resilient, leak-proof error-handling strategy mapping custom exceptions to appropriate HTTP status codes.

---

## 2. Build & Launch Instructions

### Prerequisites
* Java Development Kit (JDK) 8 or higher
* Apache Maven
* Apache Tomcat (or similar Servlet Container)
* An IDE (NetBeans, IntelliJ, or Eclipse)

### Step-by-Step Deployment (via NetBeans & Tomcat)
1. **Clone the Repository:** Clone this project to your local machine using Git.
2. **Open the Project:** Open NetBeans, go to `File > Open Project`, and select the cloned repository folder.
3. **Configure the Server:** Ensure Apache Tomcat is registered in your IDE (`Tools > Servers` in NetBeans). Right-click the project, go to `Properties > Run`, and ensure your Tomcat server is selected.
4. **Build the Project:** Right-click the project root in the Projects pane and select **Clean and Build**. Maven will download the required Jersey and HK2 injection dependencies and package the application into a `.war` file.
5. **Run the Server:** Right-click the project and select **Run**. Tomcat will boot up and deploy the application.
6. **Verify Deployment:** Navigate to `http://localhost:8080/SmartCampusAPI_w2120060/api/v1/` in your browser or Postman. If you see the JSON metadata, the API is successfully running.

---

## 3. Sample cURL Commands

Here are five sample cURL commands demonstrating successful interactions with the core API endpoints:

**1. View API Discovery Endpoint (GET)**
```bash
curl -X GET http://localhost:8080/SmartCampusAPI_w2120060/api/v1/
```

**2. Create a New Room (POST)**
```bash
curl -X POST http://localhost:8080/SmartCampusAPI_w2120060/api/v1/rooms \
-H "Content-Type: application/json" \
-d '{"id":"LIB-301","name":"Library","capacity":50}'
```

**3. Register a New Sensor Linked to the Room (POST)**
```bash
curl -X POST http://localhost:8080/SmartCampusAPI_w2120060/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id":"TEMP-001","type":"Temperature","status":"ACTIVE","roomId":"LIB-301"}'
```

**4. Filter Sensors by Type (GET)**
```bash
curl -X GET http://localhost:8080/SmartCampusAPI_w2120060/api/v1/sensors?type=Temperature
```

**5. Record a Sensor Reading to Sub-Resource (POST)**
```bash
curl -X POST http://localhost:8080/SmartCampusAPI_w2120060/api/v1/sensors/TEMP-001/readings \
-H "Content-Type: application/json" \
-d '{"value":22.5}'
```

---

## 4. Conceptual Report

### Part 1: Service Architecture & Setup
**Q: In your report, explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? Elaborate on how this architectural decision impacts the way you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions.**

JAX-RS handles its operations through a per-request lifecycle system which creates new resource class instances for each incoming HTTP request before destroying them through garbage collection after the request ends. Therefore, standard instance variables do not persist between requests. The coursework requirement prohibits external database usage which requires state data to remain stored in memory. The system employs a Singleton design pattern through its `DataStore` component to control all global state management. The system uses a `ConcurrentHashMap` instead of a standard `HashMap` to achieve data protection and thread safety during simultaneous resource modifications by multiple concurrent requests.

**Q: Why is the provision of ”Hypermedia” (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach benefit client developers compared to static documentation?**

The API achieves self-documentation through HATEOAS Hypermedia As The Engine Of Application State which serves as its self-documenting mechanism. The API provides essential navigation links through its JSON response which eliminates the need for client-side developers to create permanent URL links and depend on outside resources for information. This design choice decreases the level of connection between client applications and server systems. Client applications maintain their operation after backend URI structure changes because they use dynamic link traversal instead of permanent endpoint connections.

### Part 2: Room Management
**Q: When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client side processing.**

The system sends back only IDs to the client which results in a smaller network response that uses less bandwidth while delivering faster initial loading times. The main disadvantage exists because the client needs to perform more than one network request to obtain complete room information which results in significant waiting times. The system sends complete room objects to the client which increases initial payload size but enables instant user interface display after one network request, which improves system efficiency.

**Q: Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times.**

The DELETE operation which we have implemented demonstrates strict idempotence. Idempotency dictates that executing identical requests multiple times yields the same final system state as executing it a single time. The first request of the client will successfully delete the resource which results in a `204 No Content` response when the client sends multiple DELETE requests for room "LIB-301". The system will check the data store for the resource and will find it already missing which results in a safe `404 Not Found` response. The server maintains an unchanging final state because the specified room has been deleted in every situation.

### Part 3: Sensor Operations & Linking
**Q: We explicitly use the @Consumes (MediaType.APPLICATION_JSON) annotation on the POST method. Explain the technical consequences if a client attempts to send data in a different format, such as text/plain or application/xml. How does JAX-RS handle this mismatch?**

The POST method uses the `@Consumes(MediaType.APPLICATION_JSON)` annotation to enforce mandatory JSON payload requirements for JAX-RS runtime operation. The framework prevents request processing when a client submits data using `text/plain` or `application/xml` formats which do not match the expected data formats. The system automatically discards the invalid payload while sending a `415 Unsupported Media Type` HTTP error response. This system protects the backend from parsing errors because it operates without needing extra validation requirements.

**Q: You implemented this filtering using @QueryParam. Contrast this with an alternative design where the type is part of the URL path (e.g., /api/v1/sensors/type/CO2). Why is the query parameter approach generally considered superior for filtering and searching collections?**

Path parameters (e.g., `/type/CO2`) are designed to locate one particular resource which exists within a hierarchical structure. Query parameters (e.g., `?type=CO2`), conversely, are utilized to filter, sort, or modify a broader collection without altering the primary endpoint identity. The query parameter approach offers superior flexibility; multiple filters can be seamlessly combined (e.g., `?type=CO2&status=ACTIVE`) using an ampersand. The system creates routing paths which become difficult to manage because they transform into complex and inflexible structures when users attempt to create similar functions through their use of deeply nested path segments.

### Part 4: Deep Nesting with Sub-Resources
**Q: Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path (e.g., sensors/{id}/readings/{rid}) in one massive controller class?**

The Sub-Resource Locator pattern implementation improves both code structure and code organization through its modular design. The main `SensorResource` class operates as a routing system which sends requests to the separate `SensorReadingResource` class instead of building a single controller system that handles all requests for multiple deep nested URIs, including the path `sensors/{id}/readings`. The codebase achieves improved readability and maintainability and testability because each class maintains responsibility for its specific domain context according to the Single Responsibility Principle.

### Part 5: Advanced Error Handling & Logging
**Q: Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?**

The standard `404 Not Found` error message shows that the requested endpoint URI cannot be found. The posting of a new sensor via the valid target URI `/api/v1/sensors` works because the JSON syntax meets all structural requirements which prevents a `400 Bad Request` error. The system should return a `422 Unprocessable Entity` when the provided `roomId` within the payload does not match any existing room. The system informs the client that the server understands the request format and syntax but cannot execute the semantic instructions because of the invalid foreign key reference.

**Q: From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace?**

Exposing raw Java stack traces to external users creates a major security risk for the system. The backend system gets exposed to attackers because stack traces function as complete architectural maps. The stack trace reveals complete information about framework versions used in the system and its directory structure and class organization. Malicious actors can use this exact version information to find existing Common Vulnerabilities and Exposures (CVEs) and launch precise attacks on the server system.

**Q: Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting Logger.info() statements inside every single resource method?**

The use of JAX-RS filters provides better system functionality because it handles all cross-cutting functions from a centralized point. The process of adding `Logger.info()` statements to all endpoints creates problems because it breaks the DRY (Don't Repeat Yourself) rule and enables people to make mistakes by forgetting to add logs to their new functions. The application uses a JAX-RS filter to capture all incoming requests and outgoing responses which it logs at one main point in the system. The system observability process maintains business logic integrity through this abstraction method.