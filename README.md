# Pharmacy Expiry and Stock Alert System

## How to run
1. Open XAMPP and start Apache and MySQL.
2. Open http://localhost/phpmyadmin, click Import, choose database/pharmastock.sql, click Go.
   (It creates the pharmastock database for you.)
3. Open this project in NetBeans. If it reports a missing library, right-click
   Libraries > Add JAR/Folder and choose your MySQL Connector/J .jar.
4. Run the project (F6). Login: admin / admin123

If your MySQL root account has a password, change it in src/db/DBconnection.java.
The suppliers, medicines and batches in the SQL file are sample data.

## Accounts
- "Create account" on the login screen shows a recovery code in a pop-up.
- "Forgot password?" uses the username and recovery code to set a new password.
  The old code stops working and a new one is shown.
- The default admin account has no recovery code.
- Already imported the old database? Run database/add_recovery_code.sql once (if it has no recovery column yet),
  then database/add_features.sql once (adds the tables for the features below).

## Extra features
| Screen | What it does |
|--------|--------------|
| Sales | Bundle buttons add a whole kit. "Log missed request" appears when a medicine is out of stock. A red warning and red rows appear when two medicines in the cart interact; "Remove conflict" takes out the one added later, and completing the sale asks if the pharmacist approved. |
| Dashboard | Cards for items to reorder, missed requests this month and slow-moving stock. Click a card to open that screen. |
| Medicines | Location column and a "Show on shelf map" button. |
| Alerts | Slow-moving filter (no sale in 90 days and expires within 6 months), suggested action, "Mark as discounted" and "Request supplier swap" (these are recorded in the stock_actions table; the price itself is not changed). |
| Reports | Missed requests next to the best sellers. |
| Reorder | Smart reorder list: low stock, selling speed (last 28 days) and missed requests give a suggested quantity for about 30 days. Cost is estimated at 70% of the selling price because the system does not store buying cost. "Create purchase order" saves one order per supplier. Items ordered in the last 7 days show "Already ordered". |
| Shelf map | Racks A to D, levels 1 to 4. Find a medicine, see its box highlighted, or set its location. |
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
- Only one account type: anyone who opens the program can create an account.
- No receipt printing.
- Passwords use plain SHA-256, which is enough for a school project only.
