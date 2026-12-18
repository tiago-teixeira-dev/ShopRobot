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
3. Open http://localhost:8080. Another port can be chosen with the variable `WEB_PORT`.

The server only listens on `localhost`. When the page is opened somewhere else (for example the published prototype), it cannot reach `/api` and shows the sample data, as before.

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
