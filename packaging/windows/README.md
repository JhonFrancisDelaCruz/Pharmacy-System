# Build the PharmacyStock Windows installer

This produces a normal Windows setup wizard named `PharmacyStock-Setup.exe`.
The installed application is launched from its Start Menu shortcut (and optionally
the Desktop shortcut) as `PharmacyStock.exe`. It includes a private Java runtime,
so Java does not need to be installed separately on client PCs.

## Requirements on the build computer

- Windows 10/11, 64-bit
- JDK 26 (the project currently compiles with Java source/target 26). Make sure
  both `java` and `jpackage` are on PATH.
- Apache Ant on PATH (NetBeans may bundle Ant; if the command is unavailable,
  add the NetBeans Ant `bin` directory to PATH).
- Inno Setup 6 installed, with `ISCC.exe` on PATH.
- The MySQL Connector/J library configured in the NetBeans project Libraries.

## Build

1. Open the project in NetBeans once and confirm its Libraries are resolved.
2. Open Command Prompt in the project folder.
3. Run:

   ```cmd
   packaging\windows\build-installer.bat
   ```

4. When it finishes, find the installer at:

   ```
   dist-installer\PharmacyStock-Setup.exe
   ```

The script runs the NetBeans Ant `clean jar` build, packages the JAR and its
`dist\lib` dependencies with `jpackage`, then creates the setup wizard with
Inno Setup. The installed program is under Program Files and has a Start Menu
shortcut. The installer offers an optional Desktop shortcut and a Launch
PharmacyStock checkbox at the end.

## Database and LAN deployment

The installer packages only the desktop application and Java runtime. It does
not install MySQL, XAMPP, or create the pharmacy database. Keep MySQL running on
the designated server computer and configure each client installation to use
that server's LAN IP address. Do not expose MySQL port 3306 to the public
internet. Import or upgrade the database separately using the project's
database scripts.

## Notes

- Build and install on 64-bit Windows.
- The first installer build must be tested on the build computer and one clean
  client PC before distribution.
- Windows may show an unknown-publisher warning because the installer is not
  code-signed. A trusted code-signing certificate is needed to remove that
  warning.
- This project currently uses Java source/target 26 and a machine-specific
  MySQL Connector/J path in NetBeans project properties. Resolve the library
  in NetBeans before building on another computer.
- No physical printer, MySQL server, or LAN connection is tested by this
  packaging script.
