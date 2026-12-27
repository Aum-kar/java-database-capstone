# Database Design – Smart Clinic Management System

## 1. MySQL Database Design

MySQL is used to store structured information about patients, doctors, appointments, and administrators. These records have clearly defined fields and relationships with one another.

### Table: patients

This table stores the personal and contact information of patients registered with the clinic.

| Column | Data Type | Constraints |
|---|---|---|
| id | INT | Primary Key, Auto Increment |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | UNIQUE, NOT NULL |
| phone | VARCHAR(15) | NOT NULL |
| date_of_birth | DATE | NOT NULL |
| gender | VARCHAR(20) | |
| address | VARCHAR(255) | |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

### Table: doctors

This table stores information about doctors working at the clinic, including their specialization and contact details.

| Column | Data Type | Constraints |
|---|---|---|
| id | INT | Primary Key, Auto Increment |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | UNIQUE, NOT NULL |
| phone | VARCHAR(15) | NOT NULL |
| specialization | VARCHAR(100) | NOT NULL |
| qualification | VARCHAR(150) | |
| experience_years | INT | |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

### Table: appointments

This table keeps track of appointments booked by patients with doctors. It connects patients and doctors using foreign keys.

| Column | Data Type | Constraints |
|---|---|---|
| id | INT | Primary Key, Auto Increment |
| patient_id | INT | Foreign Key → patients(id), NOT NULL |
| doctor_id | INT | Foreign Key → doctors(id), NOT NULL |
| appointment_time | DATETIME | NOT NULL |
| reason | TEXT | |
| status | INT | NOT NULL, DEFAULT 0 |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

**Appointment Status:**
- 0 = Scheduled
- 1 = Completed
- 2 = Cancelled

### Table: admin

This table stores the login and account information of clinic administrators who manage the system.

| Column | Data Type | Constraints |
|---|---|---|
| id | INT | Primary Key, Auto Increment |
| username | VARCHAR(100) | UNIQUE, NOT NULL |
| email | VARCHAR(150) | UNIQUE, NOT NULL |
| password | VARCHAR(255) | NOT NULL |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

**Database Relationships and Constraints:**

- One patient can have multiple appointments, but each appointment belongs to one patient.
- One doctor can have multiple appointments, but each appointment is assigned to one doctor.
- The `patient_id` and `doctor_id` columns in the appointments table are foreign keys.
- Patient and doctor records should not be deleted if they have existing appointment records. This helps preserve appointment history.
- Email addresses must be unique to avoid duplicate accounts.
- Appointment status is stored as an integer to represent whether an appointment is scheduled, completed, or cancelled.
- Passwords must be stored as secure hashes rather than plain text.
- The application should validate appointment availability to prevent a doctor from receiving overlapping appointments.


## 2. MongoDB Collection Design

MongoDB is used to store prescription information. Unlike MySQL tables, MongoDB stores data as flexible JSON-like documents. This makes it suitable for prescription records that may contain different medications, dosage instructions, and additional doctor notes.

### Collection: prescriptions

The prescriptions collection stores prescription details associated with patient appointments.

**Example Document:**

```json
{
  "_id": "64abc123456789abcdef0001",
  "patientId": 101,
  "doctorId": 201,
  "appointmentId": 501,
  "prescriptionDate": "2026-12-27",
  "medications": [
    {
      "name": "Paracetamol",
      "dosage": "500mg",
      "frequency": "Twice a day",
      "duration": "5 days"
    },
    {
      "name": "Vitamin C",
      "dosage": "500mg",
      "frequency": "Once a day",
      "duration": "7 days"
    }
  ],
  "doctorNotes": "Take the medicines after meals and get enough rest.",
  "refillCount": 0,
  "status": "Active",
  "createdAt": "2026-12-27T10:30:00Z"
}
```

**Explanation of the Document:**

- `_id`: Unique identifier automatically assigned to each prescription document.
- `patientId`: Identifies the patient associated with the prescription.
- `doctorId`: Identifies the doctor who created the prescription.
- `appointmentId`: Links the prescription to the related appointment in MySQL.
- `prescriptionDate`: Date on which the prescription was created.
- `medications`: An array containing the prescribed medicines, their dosages, frequency, and duration.
- `doctorNotes`: Additional instructions or comments from the doctor.
- `refillCount`: Tracks how many times the prescription has been refilled.
- `status`: Indicates whether the prescription is active or inactive.
- `createdAt`: Records when the prescription document was created.

**Why MongoDB for Prescriptions?**

Prescriptions may contain different numbers of medicines and different instructions depending on the patient's treatment. MongoDB allows us to store this information in a flexible document structure without requiring a fixed set of columns for every prescription.

Instead of duplicating complete patient and doctor records in MongoDB, we store their IDs. This keeps the data consistent and allows prescription records to be linked to the corresponding information in MySQL.


## 3. Summary

The Smart Clinic Management System uses MySQL and MongoDB together to manage its data efficiently.

- **MySQL** stores structured information such as patients, doctors, appointments, and administrators.
- **MongoDB** stores flexible prescription documents containing medication details and doctor notes.
- Foreign keys in MySQL maintain relationships between patients, doctors, and appointments.
- MongoDB documents use patient, doctor, and appointment IDs to reference related MySQL records.

This database design provides a clear structure for storing and managing clinic information and can be used as a foundation for implementing the application's Java models and database operations.