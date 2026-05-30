# Hotel Booking System (demo)

Αυτό το repository περιέχει ένα μικρό Spring Boot BE για διαχείριση καταχωρήσεων ακινήτων και κρατήσεων (hotel/booking system). Το project περιλαμβάνει JWT-based authentication, persistence με JPA/ PostgreSQL και βασικές REST API διαδρομές για χρήστες, ακίνητα και κρατήσεις.

## Περιεχόμενα
- `src/main/java` — κώδικας εφαρμογής (controllers, services, entities, repositories, security)
- `src/main/resources/application.properties` — βασική ρύθμιση (θύρα, datasource, jwt secret)
- `pom.xml` — Maven configuration

## Χαρακτηριστικά
- Δημιουργία χρήστη (registration)
- Authentication με JWT
- CRUD για ακίνητα (properties)
- Δημιουργία κρατήσεων (bookings)
- Έλεγχος για overlapping κρατήσεων
- PostgreSQL ως βάση δεδομένων

## Απαιτήσεις
- Java 17
- Maven (ή το bundled `mvnw`/`mvnw.cmd`)
- (Προαιρετικά) Docker για εύκολη εκκίνηση PostgreSQL

## Βασικές ρυθμίσεις (από `application.properties`)
- server.port=9799
- spring.datasource.url=jdbc:postgresql://localhost:5452/my_hotel_booking_db
- spring.datasource.username=postgres
- spring.datasource.password=postgres
- spring.private.token=my_super_secret_key_123456_extra_characters_for_security

Σημείωση: Αν θέλετε να αλλάξετε τη βάση δεδομένων ή τις μεταβλητές, τροποποιήστε το `application.properties` ή περάστε τις μέσω environment variables/command-line.

## Εκτέλεση (τοπικά)
1) Εκκίνηση PostgreSQL με Docker (προσαρμόζει το host port στο `application.properties` - 5452):

```powershell
# Τρέχει ένα container Postgres με βάση δεδομένων my_hotel_booking_db
docker run --name my-postgres-hotelb-ms -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=my_hotel_booking_db -p 5452:5432 -d postgres

# Για να μπείτε στο container και να χρησιμοποιήσετε psql (προαιρετικό)
docker exec -it my-postgres-hotelb-ms psql -U postgres -d my_hotel_booking_db
```

2) Εκτέλεση της εφαρμογής (Windows PowerShell):

```powershell
# Από το φάκελο demo
.\mvnw.cmd spring-boot:run
# ή προς παραγωγή/πακέτο
.\mvnw.cmd -DskipTests package
java -jar target\demo-0.0.1-SNAPSHOT.jar
```

3) Η εφαρμογή τρέχει στο http://localhost:9799

## Endpoints (προεπισκόπηση)
Σημαντικές REST διαδρομές (base path `http://localhost:9799`):

- Authentication
  - POST /auth/register
    - Request: `LoginRequestDTO` (email, password)
    - Response: `LoginResponseDTO` με `token` (JWT) και `role`

- Users
  - POST /api/users/register — εγγραφή νέου χρήστη
  - PATCH /api/users/{userId}/role?role=ROLE_NAME — ανάθεση ρόλου
  - GET /api/users?email={email} — λήψη χρήστη κατά email

- Properties
  - POST /api/properties — δημιουργία ακινήτου (Authenticated)
    - Εύχρηστο body: `CreatePropertyRequestDTO` (name, location, pricePerNight, ...)
  - GET /api/properties/my — λίστα ακινήτων ιδιοκτήτη (Authenticated, pageable)

- Bookings
  - POST /api/bookings — δημιουργία κράτησης (Authenticated)
    - Request: `CreateBookingRequestDTO` (propertyId, startDate, endDate, ...)
  - POST /api/bookings/{propertyId}/overlap?startDate={ISO_DATETIME}&endDate={ISO_DATETIME}
    - Επιστρέφει boolean για overlap
    - Παράδειγμα: `/api/bookings/0f8fad5b-d9cb-469f-a165-70867728950e/overlap?startDate=2026-05-30T12:00:00&endDate=2026-06-02T12:00:00`
  - GET /api/bookings/my — λήψη κρατήσεων χρήστη (Authenticated)
  - GET /api/bookings/property/{propertyId} — λήψη κρατήσεων για ένα ακίνητο
  - GET /api/bookings/status?status=CONFIRMED — φιλτράρισμα κατά κατάσταση

Σημείωση: τα endpoints που απαιτούν authentication πρέπει να στέλνουν header `Authorization: Bearer <JWT_TOKEN>`.

## Παράδειγμα ροής (register -> login -> create property -> create booking)
1) Εγγραφή / Σύνδεση

```bash
# Register / login (εξαρτάται από την εφαρμογή controller):
curl -X POST "http://localhost:9799/auth/register" -H "Content-Type: application/json" -d '{"email":"user@example.com","password":"pass123"}'
# Αποθηκεύετε το token που επιστρέφεται
```

2) Δημιουργία property

```bash
curl -X POST "http://localhost:9799/api/properties" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{"name":"Sea View Apartment","location":"Athens","pricePerNight":100}'
```

3) Έλεγχος overlap (παράδειγμα)

```bash
curl -X POST "\
http://localhost:9799/api/bookings/{PROPERTY_ID}/overlap?startDate=2026-05-30T12:00:00&endDate=2026-06-02T12:00:00"
```

## Configuration & Secrets
- Τρέχουσα `JWT secret` είναι στο `application.properties` ως `spring.private.token` — σε παραγωγή αποθηκεύστε το σε ασφαλές secret store ή ως environment variable.
- Αν θέλετε να χρησιμοποιήσετε διαφορετικό DB host/port: αλλάξτε `spring.datasource.url` ή περάστε `-Dspring.datasource.url=...` κατά την εκτέλεση.

## Tests
Υπάρχει βασικός test αρχείο. Για να τρέξετε τα tests:

```powershell
.\mvnw.cmd test
```

## Άλλες Σημειώσεις
- Η εφαρμογή χρησιμοποιεί Lombok — βεβαιωθείτε ότι το IDE σας έχει το Lombok plugin ενεργό.
- Ο κώδικας περιλαμβάνει JWT generation & validation (`JwtService`) και custom security configuration (`SecurityConfig`).

## Συνεισφορά
Ανοικτό για βελτιώσεις: καλύτερο error handling, integration tests με Testcontainers, API documentation (Swagger/OpenAPI), validation DTOs.



