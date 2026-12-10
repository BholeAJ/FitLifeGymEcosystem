# FitLife Gym Ecosystem

A Java Swing + JDBC/MySQL desktop application that runs a **gym management
ecosystem**: two independent enterprises — a gym chain and a sports clinic —
collaborating through a shared work-request platform.

> INFO 5100 Application Engineering & Development — Final Project
> Apache Ant project · Java 17+ · Swing · JDBC · MySQL 8 in Docker

![Ecosystem dashboard](docs/screenshots/03-admin-dashboard.png)

---

## 1. The problem

A gym cannot safely run high-intensity training without medical sign-off, and
it has no clinicians on staff. A sports clinic has the clinicians but no
pipeline of patients and no visibility of how a member actually trains. Today
the two sides exchange paper forms, phone calls and e-mail: clearances get
lost, injured members keep training, and nobody can tell how long a referral
has been waiting.

**FitLife Gym Ecosystem** replaces that with one auditable platform. Every
interaction — inside a business or between the two businesses — is a *work
request* with a sender, a receiving organization, a priority, a status and a
resolution. Resolving a request does real work in the database: it activates a
membership, books a session, publishes a medical record or returns a machine to
the gym floor.

### Why two enterprises are both essential

| | FitLife Gym Network | MedCheck Sports Clinic |
|---|---|---|
| Brings | Members, trainers, facilities, the training programme | Physicians, physiotherapists, clinical authority |
| Needs from the other | Medical clearance before high-intensity programmes; injury assessment for members who get hurt | A steady, pre-qualified referral stream and the training context behind each injury |
| Cannot do alone | Legally sign off that a member is fit to train | See how the member trains, or act on its own recommendations |

Remove either one and the value disappears: the gym becomes unsafe, and the
clinic becomes a disconnected bystander.

---

## 2. The ecosystem

```
FitLife Gym Ecosystem
│
├── Enterprise 1 — FitLife Gym Network            (FITNESS)
│     ├── Membership & Front Desk                 → membership requests
│     ├── Personal Training Studio                → training requests
│     └── Facility Maintenance                    → equipment requests
│
├── Enterprise 2 — MedCheck Sports Clinic         (HEALTHCARE)
│     ├── Medical Clearance Department            → clearance requests
│     └── Physiotherapy & Rehab                   → referral requests
│
└── Enterprise 3 — FitLife Ecosystem Administration (SYSTEM / platform operator)
      └── Ecosystem Administration                → governance, no business queue
```

### Roles — 3 administrative, 5 operational

| Role | Enterprise | What they do |
|---|---|---|
| **System Administrator** | Platform | Maintains enterprises, organizations and every account; sees the whole ecosystem |
| **Gym Administrator** | Gym | Approves memberships, maintains plans and staff, asks the clinic for clearances |
| **Clinic Administrator** | Clinic | Maintains clinic staff and clinical records |
| Member | Gym | Requests a membership, books training, reports broken machines, reads their own clearance |
| Personal Trainer | Gym | Runs sessions, refers injured members to the clinic, reports faults |
| Physician | Clinic | Issues pre-exercise medical clearance |
| Physiotherapist | Clinic | Assesses injuries and returns a rehab plan |
| Maintenance Staff | Gym | Services equipment and returns it to the floor |

### Work requests — 5 types, 2 of them across the enterprise boundary

| # | Request | From | To | Crosses enterprises | Effect when resolved |
|---|---|---|---|---|---|
| 1 | Membership | Member | Membership & Front Desk | no | Subscription activated, payment recorded |
| 2 | Personal Training | Member | Personal Training Studio | no | Session booked in the trainer's diary |
| 3 | **Medical Clearance** | Gym front desk | Medical Clearance Dept. | **yes** | Clearance record published to the gym |
| 4 | **Physiotherapy Referral** | Trainer | Physiotherapy & Rehab | **yes** | Assessment and rehab plan returned |
| 5 | Equipment Maintenance | Trainer / Member | Facility Maintenance | no | Machine serviced and returned to the floor |

A request is raised to an **organization**, sits unassigned in that team's
queue, is **claimed** by an individual, and is then **approved**, **rejected**
or **completed** — the hierarchy the brief asks for, modelled explicitly in
`RequestStatus`.

---

## 3. Quick start

### Prerequisites

* JDK 17 or newer (`java -version`)
* Apache Ant 1.10+ (`ant -version`)
* Docker with Compose (for the MySQL server)

### Three commands

```bash
# 1. start MySQL 8 in Docker — the schema and demo data load automatically
ant db-up

# 2. build (downloads MySQL Connector/J into lib/ on first run)
ant jar

# 3. run
ant run
```

`ant db-up` is a wrapper around `database/docker-compose.yml`; you can also run
it by hand:

```bash
cd database && docker compose up -d
```

The container publishes MySQL on `localhost:3306` (`root` / `root`, database
`fitlife_db`) and a browser-based DB viewer, **Adminer**, on
<http://localhost:8080> — handy if MySQL Workbench is not installed.

If the database is empty when the application starts, it creates the schema and
loads the demo data itself (`com.fitlife.db.DatabaseInitializer`), so a fresh
clone works with no manual SQL.

### Connection settings

`src/db.properties` holds the host, port, database, credentials and driver.
Override any value without editing the file:

```bash
ant run -Ddb.host=192.168.1.20 -Ddb.password=secret
```

### Demo accounts

All demo accounts use the password **`pass123`**.

| Username | Role | Username | Role |
|---|---|---|---|
| `admin` | System Administrator | `trainer1`, `trainer2` | Personal Trainer |
| `gymadmin` | Gym Administrator | `doctor1`, `doctor2` | Physician |
| `clinicadmin` | Clinic Administrator | `physio1`, `physio2` | Physiotherapist |
| `member1`, `member2`, `member3` | Member | `maint1`, `maint2` | Maintenance Staff |

Passwords are never stored in clear text: `user_account` holds a per-account
salt and the SHA-256 digest of `salt || password` (`com.fitlife.util.PasswordUtil`).

---

## 4. Ant targets

| Target | What it does |
|---|---|
| `ant` / `ant jar` | Compile and package `dist/FitLifeGymEcosystem.jar` |
| `ant run` | Build and launch the Swing application |
| `ant clean` / `ant rebuild` | Delete / rebuild everything |
| `ant compile` | Compile `src/` into `build/classes` |
| `ant javadoc` | API documentation into `dist/javadoc` |
| `ant resolve-driver` | Download MySQL Connector/J into `lib/` |
| `ant db-up` / `ant db-down` / `ant db-reset` | Start / stop / recreate the MySQL container |
| `ant debug` | Run with a debugger listening on port 5005 |

The project is a standard NetBeans *Java with Ant* project: `build.xml` holds
the project-specific targets and imports the generic logic from
`nbproject/build-impl.xml`, which is driven by `nbproject/project.properties`.

---

## 5. Architecture

```
com.fitlife
├── Main                        entry point: look & feel, DB bootstrap, login window
├── db          DBConnection (singleton), DatabaseInitializer
├── model       BaseEntity, 11 entities, abstract WorkRequest + 5 subclasses,
│               WorkRequestFactory, Auditable / Approvable interfaces
│   └── enums   14 enums (UserRole, RequestType, RequestStatus, …)
├── dao         Dao<T> interface, AbstractDao<T> template, 11 concrete DAOs
├── service     AuthService, UserService, WorkRequestService, MembershipService,
│               TrainingService, EquipmentService, MedicalService,
│               ReportService, AuditService
├── ui          LoginFrame, MainFrame, UITheme, Refreshable
│   ├── panels  13 screens, each a NetBeans form
│   └── components  CrudSupport<T>, ChartPanel (Java2D), StatCard,
│                   EntityTableModel<T>, FormBuilder, Dialogs
└── util        PasswordUtil, Validator, DateUtil, AppLogger
```

### Built with the NetBeans GUI builder

Every visual class is a **NetBeans form**: a `.java` file with a matching
`.form` file beside it, editable in the IDE's **Design** tab.

| | |
|---|---|
| Forms | 15 — `LoginFrame`, `MainFrame` and all 13 screens |
| Layouts | `BorderLayout`, `GridBagLayout`, `GridLayout`, `FlowLayout`, `CardLayout` |
| Generated code | inside the `//GEN-BEGIN:initComponents` guarded block, regenerated by the Form Editor |
| Hand-written code | everything outside it — services, validation, workflow |

Two deliberate design decisions keep the Design tab working on every screen:

* **No custom components inside the forms.** The designer can only render
  classes it can load, so the forms use stock Swing components only. The
  gradient behind the sign-in panel is applied at run time as a painted
  `Border` (`UITheme.gradientBackground`), and the six charts on the dashboard
  are added into plain placeholder panels after `initComponents()` runs.
* **Composition instead of an abstract base class.** The designer has to
  instantiate a form's superclass to draw the preview, which rules out an
  abstract parent. So each screen *owns* a `CrudSupport<T>` that
  supplies the table model, loading, selection handling, column sizing and
  error reporting, rather than inheriting them.

Opening any screen in NetBeans shows the component tree in the Navigator and
the editable layout in the Design tab; `Clean and Build` once after cloning.

![Layered architecture](docs/uml/architecture-diagram.png)

### OOP techniques used, and where

| Concept | Where |
|---|---|
| **Abstraction** | `BaseEntity`, `WorkRequest`, `AbstractDao<T>` |
| **Inheritance** | 11 entities extend `BaseEntity`; 5 request types extend `WorkRequest` |
| **Composition** | every screen owns a `CrudSupport<T>` instead of extending a base panel, so the GUI builder can render it |
| **Polymorphism** | `WorkRequestDao.mapRow()` returns the right subclass; the UI resolves all five flows through `Approvable` |
| **Interfaces** | `Dao<T>`, `Auditable`, `Approvable`, `Refreshable` |
| **Encapsulation** | Private fields with accessors throughout; credentials never leave `PasswordUtil` |
| **Generics** | `Dao<T extends BaseEntity>`, `AbstractDao<T>`, `EntityTableModel<T>`, `CrudSupport<T>` |
| **Enums with behaviour** | `RequestType.isCrossEnterprise()`, `RequestStatus.isOpen()`, `UserRole.isAdministrative()` |
| **Design patterns** | Singleton (`DBConnection`, `AuthService`), Factory (`WorkRequestFactory`), Template Method (`AbstractDao`, `AbstractCrudPanel`), DAO, MVC-style layering |
| **Exception design** | Checked `SQLException` wrapped once in `DataAccessException`; `Validator.ValidationException` for user input; a global uncaught-exception handler |

---

## 6. UML

| Diagram | File |
|---|---|
| Domain class diagram | [`docs/uml/class-diagram.png`](docs/uml/class-diagram.png) |
| Use case diagram | [`docs/uml/use-case-diagram.png`](docs/uml/use-case-diagram.png) |
| Layered architecture | [`docs/uml/architecture-diagram.png`](docs/uml/architecture-diagram.png) |
| Database ER model | [`docs/uml/er-diagram.png`](docs/uml/er-diagram.png) |
| Sequence — cross-enterprise clearance | [`docs/uml/sequence-medical-clearance.png`](docs/uml/sequence-medical-clearance.png) |

Each diagram has a PlantUML source (`.puml`) next to it and an `.svg` version.
Re-render them with:

```bash
plantuml -tpng -tsvg docs/uml/*.puml
```

### Class diagram

![Class diagram](docs/uml/class-diagram.png)

### Use case diagram

![Use case diagram](docs/uml/use-case-diagram.png)

---

## 7. Database

MySQL 8, 11 tables, all InnoDB with foreign keys. The schema lives in
[`database/schema.sql`](database/schema.sql) and the demo data in
[`database/seed_data.sql`](database/seed_data.sql).

![ER diagram](docs/uml/er-diagram.png)

`work_request` uses **single-table inheritance**: `request_type` is the
discriminator that `WorkRequestDao` hands to `WorkRequestFactory` to build the
matching Java subclass. `related_entity_id` points at the row the request is
about — a plan, a session, a member or a machine, depending on the type.

Every statement in the DAO layer is a `PreparedStatement`, so the application
is not open to SQL injection.

### CRUD evidence

`docs/database/` contains captured MySQL output showing the state of the
database **before and after** each operation performed through the
application, together with the `audit_log` rows the application wrote itself:

| File | Shows |
|---|---|
| `01-schema-and-row-counts.png` | The 11 tables and their row counts |
| `02-create.png` | CREATE — `INSERT` into `person` + `user_account` |
| `03-update.png` | UPDATE — phone, address and status changed |
| `04-work-request-workflow.png` | A maintenance job and a cross-enterprise clearance, end to end |
| `05-delete.png` | DELETE — account and person both removed |
| `06-audit-trail.png` | The audit trail of everything above |

![CRUD workflow evidence](docs/database/04-work-request-workflow.png)

---

## 8. Screens

51 screenshots covering every screen of every role are in
[`docs/screenshots/`](docs/screenshots/). A few of them:

| | |
|---|---|
| ![Login](docs/screenshots/01-login.png) | ![All work requests](docs/screenshots/07-admin-all-work-requests.png) |
| ![Member home](docs/screenshots/31-member1-my-fitlife.png) | ![Physician work queue](docs/screenshots/42-doctor1-work-queue.png) |

---

## 9. Suggested demo script (10–15 minutes)

1. **`gymadmin`** — Dashboard. Six live figures and six charts, all computed by
   `GROUP BY` in MySQL.
2. **`member3`** — *My Requests → Raise a request → Membership*, pick
   *Standard Quarterly*. Show the request leaving for the front desk.
3. **`gymadmin`** — *Work Queue → Resolve*. The subscription is activated;
   show the new `membership` row in MySQL Workbench / Adminer.
4. **`gymadmin`** — raise a **Medical Clearance** request for that member.
   Point out the *Cross-enterprise* column: it is now in another company's queue.
5. **`doctor1`** — *Work Queue → Claim → Resolve*. Enter the vitals; the BMI is
   computed and a `medical_record` row is written.
6. **`member3`** — *My Medical Records*: the clearance written by the other
   enterprise is visible to the member.
7. **`trainer1`** — report a faulty machine, then **`maint1`** resolves it and
   the equipment status flips back to `OPERATIONAL`.
8. **`admin`** — *Audit Trail*: every step above, recorded as it happened.

---

## 10. Project layout

```
FitLifeGymEcosystem/
├── build.xml                  Ant build (project targets)
├── manifest.mf
├── nbproject/                 NetBeans project + generic build logic
├── src/                       Java sources, 15 .form files + db.properties
├── lib/                       JDBC driver (downloaded by the build)
├── database/
│   ├── docker-compose.yml     MySQL 8 + Adminer
│   ├── schema.sql             11 tables
│   └── seed_data.sql          3 enterprises, 6 orgs, 14 users, 12 requests …
├── docs/
│   ├── uml/                   5 diagrams (.puml + .png + .svg)
│   ├── screenshots/           51 application screenshots
│   └── database/              CRUD evidence captured from MySQL
└── README.md
```

---

## 11. Troubleshooting

| Symptom | Fix |
|---|---|
| *"FitLife could not reach MySQL"* on start-up | `ant db-up`, wait ~15 s for the container's health check, then `ant run` |
| `ant jar` fails on the driver download | Download `mysql-connector-j-9.1.0.jar` from <https://dev.mysql.com/downloads/connector/j/> into `lib/` |
| Port 3306 already in use | Stop the local MySQL service, or change the port in `database/docker-compose.yml` **and** `src/db.properties` |
| Want to start from clean data | `ant db-reset` |
| Login rejected | All demo passwords are `pass123`; accounts are listed in §3 |
