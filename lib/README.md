# lib/

Third-party JARs used at compile and run time.

The project depends on exactly one external library:

| Library | Version | Purpose |
|---|---|---|
| MySQL Connector/J (`mysql-connector-j-9.1.0.jar`) | 9.1.0 | JDBC driver used by `com.fitlife.db.DBConnection` |

The JAR is **not committed to git** (see `.gitignore`) so the repository stays
small. It is downloaded automatically the first time you build:

```bash
ant resolve-driver     # or simply: ant jar / ant run
```

If the machine has no internet access, download
`mysql-connector-j-9.1.0.jar` from
<https://dev.mysql.com/downloads/connector/j/> (choose *Platform Independent*)
and drop it into this folder manually. Any `.jar` placed here is picked up
automatically by `build.xml`.

> The MariaDB Connector/J driver also works — the application reads the driver
> class name and JDBC URL from `src/db.properties`, so no code change is needed.
