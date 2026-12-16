; PharmacyStock Windows installer
; AppSource and OutputFolder are supplied by build-installer.bat.

#ifndef AppSource
  #error AppSource was not provided. Run packaging\windows\build-installer.bat.
#endif
#ifndef OutputFolder
  #define OutputFolder "..\..\dist-installer"
#endif

#define MyAppName "PharmacyStock"
#define MyAppVersion "1.0.0"
#define MyAppPublisher "PharmacyStock"
#define MyAppExeName "PharmacyStock.exe"

[Setup]
AppId={{B8F7F6D2-3A41-4E52-9E65-2B1B4A9D7310}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
DefaultDirName={autopf}\PharmacyStock
DefaultGroupName=PharmacyStock
DisableProgramGroupPage=yes
OutputDir={#OutputFolder}
OutputBaseFilename=PharmacyStock-Setup
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
PrivilegesRequired=admin
UninstallDisplayName=PharmacyStock
Uninstallable=yes
ArchitecturesInstallIn64BitMode=x64
ArchitecturesAllowed=x64
CloseApplications=yes

[Tasks]
Name: "desktopicon"; Description: "Create a desktop shortcut"; GroupDescription: "Additional shortcuts:"; Flags: unchecked

[Files]
Source: "{#AppSource}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{autoprograms}\PharmacyStock"; Filename: "{app}\PharmacyStock.exe"; WorkingDir: "{app}"
Name: "{autodesktop}\PharmacyStock"; Filename: "{app}\PharmacyStock.exe"; WorkingDir: "{app}"; Tasks: desktopicon

[Run]
Filename: "{app}\PharmacyStock.exe"; Description: "Launch PharmacyStock"; Flags: postinstall nowait skipifsilent
