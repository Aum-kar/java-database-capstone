# Architecture summary

This Spring Boot application follows a layered architecture to manage different parts of the clinic management system. It uses MVC controllers and REST controllers to handle user requests. Thymeleaf is used to display the Admin and Doctor dashboards, while REST APIs handle requests from the other modules.

The application uses two databases to store information. MySQL stores details about patients, doctors, appointments, and administrators, whereas MongoDB is used to store prescription records. The controllers receive user requests and pass them to the service layer, where the required operations are performed. The service layer then communicates with the repository layer to access or update the data in the databases.

The application uses JPA entities to work with MySQL data and document models to work with MongoDB data. This structure keeps the application organized by separating request handling, business logic, and database operations.

# data and control

1. Users interact with the application through the Admin Dashboard, Doctor Dashboard, or other modules such as Appointments, Patient Dashboard, and Patient Records.
2. The user's request is received by the appropriate controller. Thymeleaf Controllers handle requests for web pages, while REST Controllers handle API requests and return JSON responses.
3. The controller forwards the request to the Service Layer, where business logic, validations, and application-specific operations are performed.
4. The Service Layer communicates with the Repository Layer to retrieve, save, update, or delete the required data. It uses MySQL Repositories for relational data and MongoDB Repositories for prescription records.
5. The Repository Layer interacts with the respective databases. MySQL stores structured information such as patients, doctors, appointments, and admin details, while MongoDB stores prescription data in a flexible document format.
6. The retrieved database records are mapped into Java model objects. MySQL data is represented using JPA Entities, while MongoDB data is represented using document models. These objects are then passed back through the application layers.
7. Finally, the controller sends the processed information back to the user. Thymeleaf Controllers use the model data to render dynamic HTML pages, while REST Controllers convert the data into JSON responses for API clients.
