# Smart Clinic architecture

## Architecture summary

The Smart Clinic Management System is a Spring Boot application with MVC and REST controllers. Thymeleaf renders the administrator and doctor dashboards, while REST endpoints serve the other modules. Controllers delegate business operations to a shared service layer, which validates requests and calls the appropriate repositories.

The persistence layer combines MySQL for structured data such as users, roles and appointments with MongoDB for flexible prescription documents. Spring Data JPA maps relational records to entities, while Spring Data MongoDB maps documents to Java models.

## Flow of data and control

1. A user interacts with a dashboard or a client sends a request to a REST endpoint.
2. The matching MVC or REST controller receives the request and delegates the operation to the service layer.
3. The service applies business rules and validation, such as checking a doctor's availability before an appointment is booked.
4. The service calls the relevant Spring Data repository for the required read or write.
5. The repository accesses MySQL for relational records or MongoDB for prescription documents.
6. Database results are bound to Java models: JPA entities for MySQL and document models for MongoDB.
7. The controller returns the result as a rendered Thymeleaf page for MVC requests or as JSON for REST requests.
