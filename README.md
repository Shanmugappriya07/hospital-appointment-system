# 🏥 Hospital Appointment System

A full-stack Hospital Appointment System built with **Java Spring Boot**, featuring both **REST API** and **SOAP Web Services**, backed by an **H2 in-memory database**.

---

## 📋 Prerequisites

| Tool | Version |
|------|---------|
| Java JDK | 17 or higher |
| Maven | 3.8 or higher |
| IntelliJ IDEA | 2022+ (Community or Ultimate) |
| Postman | Any recent version |
| SoapUI | 5.7+ (free version) |

---

## 🚀 How to Run in IntelliJ IDEA

### Step 1 — Open the Project
1. Launch **IntelliJ IDEA**
2. Click **File → Open**
3. Browse to and select the `hospital-appointment-system` folder
4. Click **OK**

### Step 2 — Load Maven Dependencies
1. IntelliJ will detect `pom.xml` automatically
2. A popup will appear: click **"Load Maven Project"**
3. Wait for all dependencies to download (watch the progress bar at the bottom)

### Step 3 — Run the Application
1. Navigate to `src/main/java/com/hospital/HospitalApplication.java`
2. Right-click the file → **Run 'HospitalApplication'**
   - OR click the green ▶ play button next to the `main` method
3. Wait for the console to show: **"Hospital Appointment System Started!"**

### Step 4 — Access the Application
| URL | Description |
|-----|-------------|
| http://localhost:8080 | Frontend UI |
| http://localhost:8080/api/appointments | REST API |
| http://localhost:8080/ws/appointments.wsdl | SOAP WSDL |
| http://localhost:8080/h2-console | H2 Database Console |

---

## 🔗 REST API Endpoints

### 1. Book an Appointment
```
POST http://localhost:8080/api/appointments
Content-Type: application/json

{
  "patientName": "Alice Johnson",
  "doctorName": "Dr. Smith",
  "appointmentDate": "2025-06-10 10:00",
  "department": "Cardiology"
}
```
**Success Response (201 Created):**
```json
{
  "appointmentId": 1,
  "patientName": "Alice Johnson",
  "doctorName": "Dr. Smith",
  "appointmentDate": "2025-06-10 10:00",
  "department": "Cardiology",
  "status": "scheduled"
}
```

**curl:**
```bash
curl -X POST http://localhost:8080/api/appointments \
  -H "Content-Type: application/json" \
  -d '{"patientName":"Alice Johnson","doctorName":"Dr. Smith","appointmentDate":"2025-06-10 10:00","department":"Cardiology"}'
```

---

### 2. Get All Appointments
```
GET http://localhost:8080/api/appointments
```
**curl:**
```bash
curl http://localhost:8080/api/appointments
```

---

### 3. Get Appointment by ID
```
GET http://localhost:8080/api/appointments/1
```
**curl:**
```bash
curl http://localhost:8080/api/appointments/1
```
**Error (404):**
```json
{ "error": "Appointment not found with ID: 1" }
```

---

### 4. Update Appointment Status
```
PUT http://localhost:8080/api/appointments/1/status
Content-Type: application/json

{ "status": "completed" }
```
**curl:**
```bash
curl -X PUT http://localhost:8080/api/appointments/1/status \
  -H "Content-Type: application/json" \
  -d '{"status":"completed"}'
```

---

### 5. Cancel an Appointment
```
DELETE http://localhost:8080/api/appointments/1
```
**curl:**
```bash
curl -X DELETE http://localhost:8080/api/appointments/1
```

---

## 📬 Testing with Postman

### Setup
1. Open Postman
2. Create a new **Collection** named `Hospital Appointment System`
3. Set the base URL variable: `{{base_url}}` = `http://localhost:8080`

### Test Cases

| # | Name | Method | URL | Body |
|---|------|--------|-----|------|
| 1 | Book Appointment | POST | `{{base_url}}/api/appointments` | See JSON above |
| 2 | Get All | GET | `{{base_url}}/api/appointments` | — |
| 3 | Get By ID | GET | `{{base_url}}/api/appointments/1` | — |
| 4 | Update Status | PUT | `{{base_url}}/api/appointments/1/status` | `{"status":"completed"}` |
| 5 | Cancel | DELETE | `{{base_url}}/api/appointments/1` | — |

### Error Test Cases

| Test | Expected HTTP Code | Expected Response |
|------|--------------------|-------------------|
| Past date booking | 400 | `{"error":"Appointment date cannot be in the past."}` |
| Duplicate doctor+slot | 409 | `{"error":"Doctor Dr. Smith already has an appointment at..."}` |
| Invalid ID | 404 | `{"error":"Appointment not found with ID: 99"}` |
| Missing fields | 400 | `{"error":"All fields are required..."}` |

---

## 🧼 Testing SOAP with SoapUI

### Step 1 — Create a New SOAP Project
1. Open SoapUI
2. Click **File → New SOAP Project**
3. Set **Project Name**: `HospitalSOAP`
4. Set **Initial WSDL**: `http://localhost:8080/ws/appointments.wsdl`
5. Check **"Create Requests"** → Click **OK**

### Step 2 — Test BookAppointment

In SoapUI, expand `AppointmentsPort` → `BookAppointment` → `Request 1`

Replace the body with:
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:app="http://hospital.com/appointments">
   <soapenv:Header/>
   <soapenv:Body>
      <app:BookAppointmentRequest>
         <app:patientName>Bob Williams</app:patientName>
         <app:doctorName>Dr. Kumar</app:doctorName>
         <app:appointmentDate>2025-07-15 09:00</app:appointmentDate>
         <app:department>Neurology</app:department>
      </app:BookAppointmentRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

**Expected Response:**
```xml
<SOAP-ENV:Envelope ...>
  <SOAP-ENV:Body>
    <ns2:BookAppointmentResponse xmlns:ns2="http://hospital.com/appointments">
      <ns2:appointmentId>1</ns2:appointmentId>
      <ns2:status>scheduled</ns2:status>
      <ns2:message>Appointment booked successfully for Bob Williams with Dr. Kumar on 2025-07-15 09:00</ns2:message>
    </ns2:BookAppointmentResponse>
  </SOAP-ENV:Body>
</SOAP-ENV:Envelope>
```

---

### Step 3 — Test GetAppointmentDetails

Expand `GetAppointmentDetails` → `Request 1`

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:app="http://hospital.com/appointments">
   <soapenv:Header/>
   <soapenv:Body>
      <app:GetAppointmentDetailsRequest>
         <app:appointmentId>1</app:appointmentId>
      </app:GetAppointmentDetailsRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

**Expected Response:**
```xml
<SOAP-ENV:Envelope ...>
  <SOAP-ENV:Body>
    <ns2:GetAppointmentDetailsResponse xmlns:ns2="http://hospital.com/appointments">
      <ns2:appointmentId>1</ns2:appointmentId>
      <ns2:patientName>Bob Williams</ns2:patientName>
      <ns2:doctorName>Dr. Kumar</ns2:doctorName>
      <ns2:appointmentDate>2025-07-15 09:00</ns2:appointmentDate>
      <ns2:department>Neurology</ns2:department>
      <ns2:status>scheduled</ns2:status>
    </ns2:GetAppointmentDetailsResponse>
  </SOAP-ENV:Body>
</SOAP-ENV:Envelope>
```

---

## 🗄️ H2 Database Console

1. Open: http://localhost:8080/h2-console
2. Fill in:
   - **JDBC URL**: `jdbc:h2:mem:hospitaldb`
   - **Username**: `sa`
   - **Password**: *(leave blank)*
3. Click **Connect**
4. Run SQL: `SELECT * FROM APPOINTMENTS;`

---

## ✅ Full Test Case Summary

| Test Case | Method | Expected Result |
|-----------|--------|-----------------|
| Book valid appointment | POST | 201 + appointment object |
| Book with past date | POST | 400 + error message |
| Book duplicate slot | POST | 409 + conflict error |
| Book missing fields | POST | 400 + error message |
| Get all appointments | GET | 200 + array |
| Get by valid ID | GET | 200 + appointment |
| Get by invalid ID | GET | 404 + error |
| Update status to completed | PUT | 200 + updated appointment |
| Cancel appointment | DELETE | 200 + cancelled appointment |
| Cancel already cancelled | DELETE | 200 (idempotent) |
| SOAP book appointment | SOAP | appointmentId + success message |
| SOAP get details | SOAP | Full appointment details |
| SOAP get invalid ID | SOAP | Error in status field |

---

## 📁 Project Structure

```
hospital-appointment-system/
├── pom.xml
└── src/
    └── main/
        ├── java/com/hospital/
        │   ├── HospitalApplication.java         ← Entry point
        │   ├── model/
        │   │   └── Appointment.java             ← JPA Entity
        │   ├── repository/
        │   │   └── AppointmentRepository.java   ← Data access
        │   ├── service/
        │   │   └── AppointmentService.java      ← Business logic
        │   ├── controller/
        │   │   └── AppointmentController.java   ← REST endpoints
        │   └── soap/
        │       ├── AppointmentEndpoint.java     ← SOAP operations
        │       └── WebServiceConfig.java        ← SOAP configuration
        └── resources/
            ├── application.properties           ← Config
            ├── appointments.xsd                 ← SOAP schema
            └── static/
                └── index.html                  ← Frontend UI
```

---

## ⚠️ Common Issues

| Issue | Fix |
|-------|-----|
| Port 8080 already in use | Change `server.port=8081` in `application.properties` |
| Maven not recognized | Install Maven or use IntelliJ's built-in Maven (View → Tool Windows → Maven) |
| WSDL not loading in SoapUI | Make sure the Spring Boot app is running first |
| H2 console blocked | Ensure `spring.h2.console.enabled=true` in properties |
