# ShopRobot web page (web-app)

Web version of the ShopRobot interface, connected to the shared Oracle XE database. It is only for the final presentation and is outside Sprint 3 (#515).

The module has no external libraries: the server is the JDK `com.sun.net.httpserver` and the JSON is written by `Json`. Every route of the API calls the services and DAO of `shared-library`, so the rules and the data are the same as in the console applications.

## How to start

1. Set the database variables, as for the other applications: `DB_URL`, `DB_USER` and `DB_PASSWORD` (see `doc/NFR06/setup-guide.md`).
2. From the `JavaApp/` folder:

   ```sh
   mvn -pl web-app -am compile exec:java -Dexec.mainClass=com.example.web.WebMain
   ```

   In IntelliJ: run `com.example.web.WebMain` with the working directory `JavaApp`.

   On Windows, if `mvn` is not on the PATH, use the Maven that comes with IntelliJ, in a Command Prompt:

   ```bat
   set MVN="C:\Program Files\JetBrains\IntelliJ IDEA <version>\plugins\maven\lib\maven3\bin\mvn.cmd"
   %MVN% -pl web-app -am compile exec:java -Dexec.mainClass=com.example.web.WebMain
   ```

   `where /r "C:\Program Files\JetBrains" mvn.cmd` shows the exact path. Set `JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8` so that the accents are shown correctly.
3. Open http://localhost:8080. Another port can be chosen with the variable `WEB_PORT`.

The server only listens on `localhost`. When the page is opened somewhere else (for example the published prototype), it cannot reach `/api` and shows the sample data, as before.

## Screenshots

Taken on 19/12/2026 with the server connected to the Oracle XE database of the project (desktop, 1440 × 900). The shops, products, places, robots and order numbers come from the database.

| | |
| :--- | :--- |
| ![Start page with the four profiles](doc/01-home.jpg) | **Start page.** The user chooses a profile: customer, operator, planner or maintenance. |
| ![Shops by level](doc/02-shops.jpg) | **Shops.** The shops of each level with their number of products and of cold products. Shops without products are hidden. |
| ![Products of a shop and the cart](doc/03-shop-cart.jpg) | **Shop and cart.** The products of FNAC with price, weight and volume; the cart on the right says how many robots the delivery needs. |
| ![Choosing the delivery spot on the map](doc/04-delivery-spot.jpg) | **Delivery spot.** The customer chooses the place nearest to them, on the floor plan or in the list (places of `GET /api/places`). |
| ![Cart before the order](doc/05-cart.jpg) | **Cart.** Lines, load of each robot (normal and refrigerated), delivery spot, estimated time and total, before the order is confirmed. |
| ![Order confirmed](doc/06-order-confirmed.jpg) | **Order confirmed.** The order number (O00010) is the one created in the database by `CheckoutService`. |
| ![Delivery tracking](doc/07-tracking.jpg) | **Tracking.** The robot shown (R0013, station S003) is a real READY robot of the fleet; its movement on the map is simulated. |
| ![Operator orders](doc/08-operator.jpg) | **Operator.** The orders to process and their lines, from `GET /api/orders`. |

## What comes from the database

| Screen | Data | Route |
| :--- | :--- | :--- |
| Customer: sign in / create account | customer by email, new customer | `POST /api/login`, `POST /api/register` |
| Customer: shops and products, search | shops, products with price, weight, volume, cooling and stock | `GET /api/catalogue` |
| Customer: cart | lines, total, robots and delivery time of `CartService` | `GET /api/cart`, `POST /api/cart/add`, `/cart/set`, `/cart/remove` |
| Customer: delivery spot | places of each level, spot of the customer | `GET /api/places`, `GET /api/spot`, `POST /api/spot` |
| Customer: confirm order | order created by `CheckoutService` (same steps as the Shopping app, earliest time) | `POST /api/checkout` |
| Operator: orders | orders to process and their lines | `GET /api/orders` |
| Maintenance and planner: robots and stations | fleet and stations | `GET /api/robots`, `GET /api/stations` |

The catalogue needs one database call per product, so the server keeps it in memory; `GET /api/catalogue?refresh=1` reads it again (a new order also clears it).

## What stays simulated

- The robot moving on the map while an order is delivered (its position is not in the database).
- The history of the customer's orders, the back-office actions "send to maintenance" and "import CSV", and the planner's network and cleaning route figures.
- The positions of the places on the floor plan: a place of the plan is linked to the database by its name; a place that is not in the database cannot be chosen.

## Tests

`mvn -pl web-app -am test` runs `ShopRobotApiTest` (every route over an in-memory database made of fake DAO) and `WebServerTest` (parameters, JSON and port). They do not need Oracle.
