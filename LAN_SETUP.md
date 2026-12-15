# LAN / Hotspot deployment

## Network layout
- One laptop is the database host. Install XAMPP and keep the PharmaStock database on that laptop.
- All client laptops must join the same Wi-Fi network or the host laptop's mobile hotspot.
- The host must remain powered on while clients use the application.
- This application uses one shared MySQL database; each laptop does not create a separate local copy.

## Host laptop (one-time setup)
1. Import `database/pharmastock.sql` in phpMyAdmin. Back up an existing database first.
2. In `xampp/mysql/bin/my.ini`, set the MySQL server bind address to `0.0.0.0` (or remove a localhost-only bind setting), then restart MySQL in XAMPP.
3. In Windows Defender Firewall, allow inbound TCP port 3306 only on the Private network profile. Limit the rule to the trusted local subnet.
4. Create a dedicated database account instead of exposing the XAMPP root account. In phpMyAdmin SQL, run:

```sql
CREATE USER IF NOT EXISTS 'pharmastock_app'@'%' IDENTIFIED BY 'REPLACE_WITH_A_LONG_UNIQUE_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, DROP
ON pharmastock.* TO 'pharmastock_app'@'%';
FLUSH PRIVILEGES;
```

5. Launch PharmaStock on the host. On Windows, the application checks common XAMPP locations and starts `mysqld.exe` if it is not already listening.

## Client laptops
- Connect to the same Wi-Fi/hotspot as the host, then launch PharmaStock.
- The application checks the saved `%USERPROFILE%\.pharmastock\server_ip.properties` address. If it is unreachable, it scans the local IPv4 /24 subnet for TCP port 3306 and saves the discovered address.
- If discovery is blocked by the router/hotspot, set the host IP manually in `server_ip.properties`:

```properties
server_ip=192.168.1.100
```

- For a client laptop that also has XAMPP installed, add this JVM option in NetBeans Run > VM Options: `-Ddb.server=false`.
- Configure the database credentials in NetBeans Run > VM Options on each laptop:

```
-Ddb.user=pharmastock_app -Ddb.password=REPLACE_WITH_A_LONG_UNIQUE_PASSWORD
```

## Important limitations
- Automatic discovery only scans the local IPv4 /24 network. Networks using another subnet size, guest Wi-Fi, AP/client isolation, VPN routing, or blocked port 3306 may prevent discovery. Use the manual server IP in those cases.
- Do not expose MySQL port 3306 to the public internet. Use a trusted private LAN/hotspot only.
- The first application launch opens one-time Admin Setup. The Admin creates Staff accounts from User Management. There is no public sign-up link.
- Existing legacy PHARMACIST/CASHIER roles are migrated: the earliest legacy PHARMACIST becomes Admin if no Admin exists; all remaining legacy accounts become Staff.
- This is a direct JDBC LAN design. It is suitable only for a trusted local network; MySQL traffic is not encrypted by this application configuration.
