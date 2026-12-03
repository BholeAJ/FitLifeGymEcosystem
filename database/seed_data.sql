-- ============================================================================
--  FitLife Gym Ecosystem - Seed / demo data
--  Every demo account uses the password:  pass123
--  Hash algorithm: SHA-256( salt || password ), see com.fitlife.util.PasswordUtil
-- ============================================================================
USE fitlife_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE audit_log;
TRUNCATE TABLE work_request;
TRUNCATE TABLE medical_record;
TRUNCATE TABLE training_session;
TRUNCATE TABLE equipment;
TRUNCATE TABLE membership;
TRUNCATE TABLE membership_plan;
TRUNCATE TABLE user_account;
TRUNCATE TABLE person;
TRUNCATE TABLE organization;
TRUNCATE TABLE enterprise;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------- enterprises
INSERT INTO enterprise (enterprise_id, name, enterprise_type, address, contact_email, contact_phone) VALUES
 (1,'FitLife Gym Network','FITNESS','220 Huntington Ave, Boston, MA 02115','ops@fitlife.com','+1-617-555-0110'),
 (2,'MedCheck Sports Clinic','HEALTHCARE','75 Longwood Ave, Boston, MA 02115','care@medcheck.com','+1-617-555-0220'),
 (3,'FitLife Ecosystem Administration','SYSTEM','1 Platform Way, Boston, MA 02120','admin@fitlife.com','+1-617-555-0001');

-- -------------------------------------------------------------- organizations
INSERT INTO organization (organization_id, enterprise_id, name, org_type, description) VALUES
 (1,1,'Membership & Front Desk','MEMBERSHIP','Handles joining, renewals, plan changes and member records'),
 (2,1,'Personal Training Studio','TRAINING','Certified trainers delivering 1:1 and small-group coaching'),
 (3,1,'Facility Maintenance','MAINTENANCE','Keeps gym equipment safe and operational'),
 (4,2,'Medical Clearance Department','MEDICAL_CLEARANCE','Physicians issuing pre-exercise fitness clearance'),
 (5,2,'Physiotherapy & Rehab','PHYSIOTHERAPY','Injury assessment and rehabilitation programmes'),
 (6,3,'Ecosystem Administration','SYSTEM_ADMIN','Platform-wide configuration and user governance');

-- --------------------------------------------------------------------- people
INSERT INTO person (person_id, first_name, last_name, email, phone, date_of_birth, gender, address) VALUES
 (1 ,'Alice'  ,'Morgan'   ,'alice.morgan@fitlife.com'   ,'+1-617-555-1001','1985-04-12','FEMALE','12 Beacon St, Boston, MA'),
 (2 ,'Brian'  ,'Keller'   ,'brian.keller@fitlife.com'   ,'+1-617-555-1002','1982-09-30','MALE'  ,'45 Tremont St, Boston, MA'),
 (3 ,'Priya'  ,'Raman'    ,'priya.raman@medcheck.com'   ,'+1-617-555-1003','1979-01-22','FEMALE','8 Fenwood Rd, Boston, MA'),
 (4 ,'Daniel' ,'Okafor'   ,'daniel.okafor@gmail.com'    ,'+1-617-555-1004','1996-07-18','MALE'  ,'301 Mass Ave, Boston, MA'),
 (5 ,'Sofia'  ,'Alvarez'  ,'sofia.alvarez@gmail.com'    ,'+1-617-555-1005','1999-11-05','FEMALE','77 Hemenway St, Boston, MA'),
 (6 ,'Liam'   ,'Chen'     ,'liam.chen@gmail.com'        ,'+1-617-555-1006','1993-03-27','MALE'  ,'19 Symphony Rd, Boston, MA'),
 (7 ,'Maya'   ,'Thompson' ,'maya.thompson@fitlife.com'  ,'+1-617-555-1007','1991-06-14','FEMALE','210 Columbus Ave, Boston, MA'),
 (8 ,'Jonas'  ,'Weber'    ,'jonas.weber@fitlife.com'    ,'+1-617-555-1008','1988-12-02','MALE'  ,'5 Clearway St, Boston, MA'),
 (9 ,'Elena'  ,'Petrova'  ,'elena.petrova@medcheck.com' ,'+1-617-555-1009','1976-08-09','FEMALE','60 Brookline Ave, Boston, MA'),
 (10,'Omar'   ,'Haddad'   ,'omar.haddad@medcheck.com'   ,'+1-617-555-1010','1981-02-17','MALE'  ,'33 Binney St, Boston, MA'),
 (11,'Grace'  ,'Lindqvist','grace.lindqvist@medcheck.com','+1-617-555-1011','1990-05-21','FEMALE','14 Park Dr, Boston, MA'),
 (12,'Tomas'  ,'Silva'    ,'tomas.silva@medcheck.com'   ,'+1-617-555-1012','1987-10-11','MALE'  ,'9 Jersey St, Boston, MA'),
 (13,'Victor' ,'Ruiz'     ,'victor.ruiz@fitlife.com'    ,'+1-617-555-1013','1984-04-03','MALE'  ,'120 Ruggles St, Boston, MA'),
 (14,'Nina'   ,'Kowalski' ,'nina.kowalski@fitlife.com'  ,'+1-617-555-1014','1995-09-16','FEMALE','88 Gainsborough St, Boston, MA');

-- --------------------------------------------------------------- user accounts
INSERT INTO user_account (user_id, person_id, organization_id, username, salt, password_hash, role, status) VALUES
 (1 ,1 ,6,'admin'      ,'201865fe406be7bcd85e9b81916bcde4','8b9a105745bdba2d0ac46589f2306026923dce63ee2674e79ba5d11246ff6022','SYSTEM_ADMIN'     ,'ACTIVE'),
 (2 ,2 ,1,'gymadmin'   ,'62e1e253e294803b11b7eae748529537','73b6549ca94ea5deef7720329fb45d7fb485f2f265340f5aa12c6048cefedb9d','GYM_ADMIN'        ,'ACTIVE'),
 (3 ,3 ,4,'clinicadmin','050c0d949146c36965986786efdc2156','2548c877b9b5bc4aab3246ac161f4e74114445b62f30a44f73b8cb2946fa4017','CLINIC_ADMIN'     ,'ACTIVE'),
 (4 ,4 ,1,'member1'    ,'4f27ee722e63c11014b37c6311223e76','d4f6bc5f52db461d7b058a7e61518a96500af3c28bac22ab65abaf9ffb90871b','MEMBER'           ,'ACTIVE'),
 (5 ,5 ,1,'member2'    ,'e0619a6d4c2bb240005eef88232a05b7','b385e3774e5ac9170c75f0010ab8da7accf79f63cfe33c8aa615583a4119fb9d','MEMBER'           ,'ACTIVE'),
 (6 ,6 ,1,'member3'    ,'809854b9b047e05c9bbdf8cf6db25b00','00be53f11eeda44929a0c3eca5cd499e80b6e3ed528e207ef6873afeff34b8af','MEMBER'           ,'ACTIVE'),
 (7 ,7 ,2,'trainer1'   ,'e4d482bb89025ec13ee47fbc8c19a5ee','0178ee33bda88d303110e3bdda2cfbf0c2e0605b7306756d80d26d5e34708324','TRAINER'          ,'ACTIVE'),
 (8 ,8 ,2,'trainer2'   ,'eac1fa56bedcda5916058fdd17405afe','6aac51909b2787f9bfd472750fb1d0ca7e28305749825d3f1220784f50fe9ed2','TRAINER'          ,'ACTIVE'),
 (9 ,9 ,4,'doctor1'    ,'8dcd21dab1af32fd38eb109a04e77981','7fd06071fcb33c7cc6923e89ae57d6f370481a8558f26c56d4216463928c9fc7','DOCTOR'           ,'ACTIVE'),
 (10,10,4,'doctor2'    ,'ff58b4fe69d2d13ddfed5310b0e324e3','7e650bb3ebc7987d0bc0f58b1cc521a6e878ad7b75d40ef9f7b82145c11e7aa5','DOCTOR'           ,'ACTIVE'),
 (11,11,5,'physio1'    ,'8d5217d16d2c8f82945a6c8ac8be4a02','204207481b828425b32305d6410e24b6990e8f01343cf1c6b4907104df3b1aa8','PHYSIOTHERAPIST'  ,'ACTIVE'),
 (12,12,5,'physio2'    ,'c7884b2e56920a33ad46e2c194d89ee2','9bbaa5679ccecb5e9710138897358c0970c12ffeb081bc89f0b21a58d1c016ec','PHYSIOTHERAPIST'  ,'ACTIVE'),
 (13,13,3,'maint1'     ,'70dbafb7c256da10f30234db0a09b537','19bc585ba1be37407e12d532802854d02996e020ae2ebd9bcf78ba6e5dc70a71','MAINTENANCE_STAFF','ACTIVE'),
 (14,14,3,'maint2'     ,'97b7d0965c8a5f69595d0e55e0730e09','975d33118f5a3b50b74551bb4dc33b17638a5ebd006129d77780a2dee1cab950','MAINTENANCE_STAFF','ACTIVE');

-- ------------------------------------------------------------ membership plans
INSERT INTO membership_plan (plan_id, plan_name, price, duration_months, description, active) VALUES
 (1,'Basic Monthly'     , 39.99, 1,'Gym floor access, 6am-10pm, no classes',TRUE),
 (2,'Standard Quarterly',109.99, 3,'Gym floor + group classes + locker',TRUE),
 (3,'Premium Annual'    ,399.99,12,'All access, 4 PT sessions per month, sauna',TRUE),
 (4,'Student Monthly'   , 24.99, 1,'Discounted access with valid student ID',TRUE);

-- ---------------------------------------------------------------- memberships
INSERT INTO membership (membership_id, member_user_id, plan_id, start_date, end_date, status, amount_paid) VALUES
 (1,4,3,'2026-02-01','2027-01-31','ACTIVE'  ,399.99),
 (2,5,1,'2026-11-01','2026-11-30','ACTIVE'  , 39.99),
 (3,6,2,'2026-12-01','2027-02-28','PENDING' ,  0.00);

-- ------------------------------------------------------------------- equipment
INSERT INTO equipment (equipment_id, organization_id, name, category, serial_no, purchase_date, status, last_service_date) VALUES
 (1,3,'Treadmill T-900'      ,'Cardio'   ,'TRD-900-001','2024-03-15','OPERATIONAL'      ,'2026-09-10'),
 (2,3,'Treadmill T-900'      ,'Cardio'   ,'TRD-900-002','2024-03-15','UNDER_MAINTENANCE','2026-11-28'),
 (3,3,'Rowing Machine R-5'   ,'Cardio'   ,'ROW-005-001','2023-08-02','OPERATIONAL'      ,'2026-07-22'),
 (4,3,'Smith Machine SM-2'   ,'Strength' ,'SMT-002-001','2022-11-19','OPERATIONAL'      ,'2026-06-30'),
 (5,3,'Leg Press LP-400'     ,'Strength' ,'LEG-400-001','2023-01-27','OUT_OF_SERVICE'   ,'2026-10-05'),
 (6,2,'Adjustable Bench AB-1','Strength' ,'BNC-001-004','2025-05-11','OPERATIONAL'      ,'2026-08-14'),
 (7,2,'Spin Bike SB-300'     ,'Cardio'   ,'SPN-300-007','2025-05-11','OPERATIONAL'      ,'2026-08-14'),
 (8,3,'Cable Crossover CC-7' ,'Strength' ,'CBL-007-001','2021-06-08','RETIRED'          ,'2025-12-01');

-- ------------------------------------------------------------ training sessions
INSERT INTO training_session (session_id, trainer_user_id, member_user_id, session_date, duration_minutes, focus_area, status, notes) VALUES
 (1,7,4,'2026-12-02 09:00:00',60,'Upper body strength','COMPLETED','Good progress on bench press form'),
 (2,7,5,'2026-12-05 18:30:00',45,'HIIT conditioning'  ,'COMPLETED','Member reported mild knee discomfort'),
 (3,8,4,'2026-12-12 07:30:00',60,'Deadlift technique' ,'SCHEDULED',NULL),
 (4,8,6,'2026-12-15 17:00:00',60,'Onboarding assessment','SCHEDULED',NULL);

-- ------------------------------------------------------------- medical records
INSERT INTO medical_record (record_id, member_user_id, clinician_user_id, record_type, clearance_status,
                            blood_pressure, heart_rate, height_cm, weight_kg, bmi, diagnosis, recommendation, record_date) VALUES
 (1,4,9 ,'CLEARANCE'        ,'CLEARED'                 ,'118/76',64,181.0,84.5,25.80,'No cardiovascular risk factors identified','Cleared for unrestricted high-intensity training','2026-01-28 10:15:00'),
 (2,5,10,'CLEARANCE'        ,'CLEARED_WITH_RESTRICTIONS','132/85',78,165.0,71.2,26.15,'Stage 1 hypertension, well controlled','Avoid maximal lifts; keep heart rate below 160 bpm','2026-10-30 14:40:00'),
 (3,5,11,'PHYSIO_ASSESSMENT','PENDING'                 ,'128/82',74,165.0,71.2,26.15,'Suspected patellofemoral pain syndrome (left knee)','Awaiting gait analysis before rehab plan is issued','2026-12-06 11:00:00');

-- --------------------------------------------------------------- work requests
-- Types 1,2,5 are INTRA-enterprise (inside FitLife Gym Network).
-- Types 3,4 are INTER-enterprise (FitLife Gym Network <-> MedCheck Sports Clinic).
INSERT INTO work_request (request_id, request_type, subject, message, sender_user_id, receiver_user_id,
                          sender_org_id, receiver_org_id, status, priority, resolution, related_entity_id,
                          created_date, updated_date, resolved_date) VALUES
 (1,'MEMBERSHIP','Enrolment request - Premium Annual','Please activate my Premium Annual membership.',
    4,2,1,1,'APPROVED','MEDIUM','Membership activated and payment of $399.99 recorded.',3,
    '2026-01-25 09:12:00','2026-01-26 10:00:00','2026-01-26 10:00:00'),
 (2,'MEMBERSHIP','Enrolment request - Standard Quarterly','New joiner, awaiting front desk approval.',
    6,NULL,1,1,'PENDING','MEDIUM',NULL,2,
    '2026-12-01 16:45:00',NULL,NULL),
 (3,'MEDICAL_CLEARANCE','Pre-exercise clearance for Daniel Okafor','Premium member requires physician clearance before high-intensity programme.',
    2,9,1,4,'COMPLETED','HIGH','Clearance issued: CLEARED. Medical record #1 created.',4,
    '2026-01-26 11:00:00','2026-01-28 10:15:00','2026-01-28 10:15:00'),
 (4,'MEDICAL_CLEARANCE','Pre-exercise clearance for Sofia Alvarez','Member declared hypertension on the health questionnaire.',
    2,10,1,4,'COMPLETED','URGENT','Clearance issued: CLEARED_WITH_RESTRICTIONS. Medical record #2 created.',5,
    '2026-10-28 09:30:00','2026-10-30 14:40:00','2026-10-30 14:40:00'),
 (5,'PERSONAL_TRAINING','Deadlift technique session','Requesting a 60 minute session on deadlift technique.',
    4,8,1,2,'APPROVED','LOW','Booked for 12 Dec 2026 07:30.',3,
    '2026-12-03 20:10:00','2026-12-04 08:05:00','2026-12-04 08:05:00'),
 (6,'PHYSIO_REFERRAL','Knee pain referral - Sofia Alvarez','Member reported left knee discomfort during HIIT. Requesting assessment.',
    7,11,2,5,'IN_PROGRESS','HIGH',NULL,5,
    '2026-12-05 19:20:00','2026-12-06 11:00:00',NULL),
 (7,'EQUIPMENT_MAINTENANCE','Treadmill TRD-900-002 belt slipping','Belt slips under load above 10 km/h. Taken out of rotation.',
    7,13,2,3,'IN_PROGRESS','HIGH',NULL,2,
    '2026-11-27 07:50:00','2026-11-28 09:00:00',NULL),
 (8,'EQUIPMENT_MAINTENANCE','Leg press LP-400 safety catch jammed','Safety catch will not release. Equipment marked out of service.',
    8,NULL,2,3,'PENDING','URGENT',NULL,5,
    '2026-12-07 12:05:00',NULL,NULL),
 (9,'PERSONAL_TRAINING','Onboarding assessment for new member','New member requests an onboarding assessment session.',
    6,8,1,2,'APPROVED','MEDIUM','Booked for 15 Dec 2026 17:00.',4,
    '2026-12-06 10:00:00','2026-12-06 15:30:00','2026-12-06 15:30:00'),
 (10,'PHYSIO_REFERRAL','Post-rehab return-to-training plan','Requesting a graded return-to-training plan for a recovering member.',
    8,NULL,2,5,'PENDING','MEDIUM',NULL,NULL,
    '2026-12-08 08:15:00',NULL,NULL),
 (11,'MEDICAL_CLEARANCE','Pre-exercise clearance for Liam Chen','New joiner on the Standard Quarterly plan; clearance needed before induction.',
    2,NULL,1,4,'PENDING','HIGH',NULL,6,
    '2026-12-08 11:30:00',NULL,NULL),
 (12,'PERSONAL_TRAINING','Weekly conditioning block','Looking for a recurring Tuesday conditioning session.',
    5,NULL,1,2,'PENDING','MEDIUM',NULL,NULL,
    '2026-12-09 07:40:00',NULL,NULL);

-- -------------------------------------------------------------------- audit log
INSERT INTO audit_log (username, action, entity_name, entity_id, details, log_time) VALUES
 ('gymadmin','LOGIN' ,'UserAccount',2,'Successful login','2026-12-08 08:02:00'),
 ('gymadmin','UPDATE','Membership' ,1,'Status changed PENDING -> ACTIVE','2026-01-26 10:00:00'),
 ('doctor1' ,'CREATE','MedicalRecord',1,'Clearance record created for member Daniel Okafor','2026-01-28 10:15:00'),
 ('trainer1','CREATE','WorkRequest',6,'Physiotherapy referral raised to MedCheck Sports Clinic','2026-12-05 19:20:00'),
 ('maint1'  ,'UPDATE','Equipment'  ,2,'Status changed OPERATIONAL -> UNDER_MAINTENANCE','2026-11-28 09:00:00');
