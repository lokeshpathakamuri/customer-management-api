# customer-management-api
Spring Boot project to learn GitHub Copilot and Cloud Agent

Annotations we have used in our porject:
@Valid : it will trigger the validation rules which we have in DTO/POJO classes.
@RequestBody : converts Json request into Java Object
@GetMapping : Maps HTTP GET requests to controller methods
@PostMapping : to create the object or customers
@PutMapping : to update the record
@DeleteMapping : to delete the records
@PathVariable : Extracts values from URL paths
@Transactional: Manages database transaction boundaries
@Entity : tell JPA that this Java class represents a database entity
@Table : represents which database table this entity maps to
@Column : Specifies how a Java field maps to a database column and its constraints.
@Id : Identifies the primary key of the database table.
@GeneratedValue : ells JPA how the primary key should be generated
@PrePersist : executes before a new entity is inserted into the database
@PreUpdate : This executes before JPA updates an existing entity in the database