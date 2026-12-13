# Pharmacy Expiry and Stock Alert System

## How to run
1. Open XAMPP and start Apache and MySQL.
2. Open http://localhost/phpmyadmin, click Import, choose database/pharmastock.sql, click Go.
   (It creates the pharmastock database for you.)
3. Open this project in NetBeans. If it reports a missing library, right-click
   Libraries > Add JAR/Folder and choose your MySQL Connector/J .jar.
4. Run the project (F6). The first launch shows the **Admin Setup** screen (there is no default login).

If your MySQL root account has a password, change it in src/db/DBconnection.java.
The suppliers, medicines and batches in the SQL file are sample data.

## Accounts, roles and recovery
- **First launch:** no Admin exists yet, so the Admin Setup screen opens instead of Login. Enter a name and
  password; an 8-digit Recovery PIN (like 4829-7310) is shown. Save it as a .TXT or write it down, tick the box,
  then click Complete Setup. The screen never appears again. Only one Admin can ever exist (checked in the
  program and enforced by a unique key in the database).
- **Login:** pick a Role, then the Account name, then type the password. "Admin" fills in and locks the name.
  There is no Sign Up; the Admin creates staff on the **Users** screen (Admin only).
- **Temporary passwords:** a new or reset Pharmacist/Cashier gets a generated password. At first login they must
  choose their own before the main window opens.
- **Forgot Password?** Pharmacist/Cashier see a notice to contact the Store Admin. The Admin enters the Recovery
  PIN, chooses a new password, and must confirm a brand-new PIN (the old one stops working) before anything is saved.
- **Lock-outs:** 5 wrong passwords lock that account for 5 minutes; 5 wrong Recovery PINs lock recovery for 15 minutes.
- Passwords and PINs are stored as salted PBKDF2 hashes.

| Role | Screens |
|------|---------|
| Admin | Everything, including Users, Reports, Settings |
| Pharmacist | Dashboard, Alerts, Medicines, Shelf map, Reorder, Suppliers, Sales (Rx / interaction approvals), Bundles, Settings (appearance + profile). No Users, Reports |
| Cashier | Sales (POS, Senior/PWD discounts) and Settings (appearance + profile) |

Screens a role may not open are not created at all, and have no sidebar button.

### Upgrading an older database
Run database/add_recovery_code.sql first if your users table has no recovery_hash column, then
database/add_auth_roles.sql once. Old accounts (including the demo admin/admin123) are switched off but kept so past
sales still show who made them; the Setup screen then appears. The new Admin can re-activate an old account on the
Users screen (this issues a temporary password).

## Extra features
| Screen | What it does |
|--------|--------------|
| Sales | Bundle buttons add a whole kit. "Log missed request" appears when a medicine is out of stock. A red warning and red rows appear when two medicines in the cart interact; "Remove conflict" takes out the one added later, and completing the sale asks if the pharmacist approved. |
| Dashboard | Cards for items to reorder, missed requests this month and slow-moving stock. Click a card to open that screen. |
| Medicines | Location column and a "Show on shelf map" button. |
| Alerts | Slow-moving filter (no sale in 90 days and expires within 6 months), suggested action, "Mark as discounted" and "Request supplier swap" (these are recorded in the stock_actions table; the price itself is not changed). |
| Reports | Missed requests next to the best sellers. |
| Reorder | Smart reorder list: low stock, selling speed (last 28 days) and missed requests give a suggested quantity for about 30 days. Cost is estimated at 70% of the selling price because the system does not store buying cost. "Create purchase order" saves one order per supplier. Items ordered in the last 7 days show "Already ordered". |
| Shelf map | Every shelf has a name such as A1, A2 or B3. Find a medicine, see its shelf highlighted, set its shelf, or use "Add shelf" / "Remove shelf". (Older databases: run database/add_shelves.sql once, or just start the program, which creates the table itself.) |
| Search boxes | Medicines, Suppliers, Sales and Shelf map search while you type. Type several words in any order (for example "pain A2"). Esc or the round x clears the box. |
| Sales discount | Choose Senior citizen 20%, PWD 20% or a custom percent and the prices are worked out for you. A batch marked "Discounted N%" on the Alerts screen is sold that much cheaper automatically. Each item gets the bigger of the two discounts (they are not added together). |
| Reorder export | "Save as file" saves the ticked items (or the whole list) as Word (.docx), text (.txt) or Excel/CSV (.csv). |
| Bundles | Create, edit and delete the kits shown on the Sales screen. |

The drug interaction pairs in the SQL file are SAMPLE data for the demo. Have a pharmacist
confirm them and add more rows to the drug_interactions table (part of the name is enough,
for example Ibuprofen matches "Ibuprofen 400 mg").

## Where the OOP principles are (for your presentation)
| Principle     | Where to look |
|---------------|---------------|
| Encapsulation | Private fields with getters/setters: model/Product.java |
| Constructors  | Every class in model/ |
| Inheritance   | Medicine and NonMedicine extend Product |
| Polymorphism  | canSell() and requiresExpiry() are overridden; used in dao/SaleDAO.java |
| Abstraction   | abstract class Product; interface util/Refreshable |

## Design
The colors, buttons, inputs and tables are styled in src/util/Theme.java.
The screens are arranged by code when the program runs, so the NetBeans Design tab
still shows the older layout (for example the sidebar form shows 6 buttons; the program adds Reorder, Shelf map and Bundles when it runs). The Shelf map screen class is named Sheft_map, as in your NetBeans files. Run the project to see the real design.

## Packages
- screens: the pages      - components: sidebar and pop-up forms
- model: OOP classes      - dao: SQL with PreparedStatement
- db: connection          - util: validation and helpers

## Rules the system follows
- Near expiry means 90 days or less.
- Sales use the batch that expires first. Expired batches are never sold.
- Deleting a medicine hides it and clears its stock; old sales stay in reports.
- A supplier with stock records cannot be deleted.
- Adding an existing medicine name adds a new batch.
- Expired stock loss is computed at selling price.

## Known limitations
- Receiving a purchase order does not add stock automatically; add the new batch on the Medicines screen.
- There is no Settings screen yet; the Admin-only rule for it is already in model/Role.java.
- If the Admin loses both the password and the Recovery PIN, the Admin account cannot be recovered from inside the program (a database administrator would have to reset it).
- No receipt printing.
- A Recovery PIN has only 8 digits, so protect the saved .TXT; the attempt lock-out limits guessing inside the program but not against a copied database.


## User Management, Logout and Settings
| Screen | What it does |
|--------|--------------|
| Users (Admin) | Table of staff with Name, Role, Status (Active / Inactive / Pending Password Reset). **+ Add Staff** opens a form for full name, Pharmacist or Cashier role only, and a temporary password with a one-click **Generate** button. **Reset Password** issues a new temporary password and marks the account Pending Password Reset. The single Admin account is never listed and cannot be deleted or deactivated. |
| Logout | Sidebar Logout asks "Are you sure you want to log out?" before returning to the Login screen. |
| Settings | Tabs: **Appearance** (Light/Dark mode, applied live and remembered), **Account & Profile** (display name, change password, circular profile picture via file picker), **Discount & Tax** (Admin: Senior/PWD %, VAT-exempt note, promo presets used on Sales), **Pharmacy & Inventory** (Admin: store name/address/contact for receipts, low-stock threshold, near-expiry warning days). Settings values are stored under `~/.pharmastock/`. |
