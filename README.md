# ShopRobot

ShopRobot is a proof of concept of autonomous robots that collect a customer's purchases in the shops of a shopping centre and deliver them to a delivery spot.

It covers the whole path of an order: the customer fills a cart, the back office splits the order between robots, the planner works on the network of the building, and a RISC-V program simulates each trip and shows the robot's state on real LEDs.

Integrative Project of the 3rd semester of the Informatics Engineering degree (LEI) at ISEP, 2026/27, team 2DH04.

![Shop and cart in the web app](./JavaApp/web-app/doc/03-shop-cart.jpg)

More screenshots in the [web app readme](./JavaApp/web-app/README.md).

## Architecture

![Architecture diagram](./doc/architecture/architecture.svg)

| Part | Technology | What it does |
| :--- | :--- | :--- |
| `database/` | Oracle XE, PL/SQL | Tables, base data and the PL/SQL functions used by the applications |
| `JavaApp/shared-library` | Java 21, JDBC | Domain classes, services and data access |
| `JavaApp/app-one` | Java, console | Shopping app for the customer |
| `JavaApp/app-two` | Java, console | Back office: imports the shopping centre, robots and products, processes orders and exports CSV files |
| `JavaApp/app-three` | Java, console | Planning app: delivery route, cleaning route, cable plan, maximum flow and reduced graph |
| `JavaApp/web-app` | Java HTTP server, HTML | Web version of the interface, made for the final presentation |
| `ARQCP/` | C, RISC-V assembly (RV32), QEMU | Robot control app: simulates and replays the trips |
| `ARQCP/pico/` | Raspberry Pi Pico W, Arduino C++ | Reads temperature and humidity and controls the indicator LEDs |

## Run it

### 1. Database

Follow the [setup guide](./doc/NFR06/setup-guide.md) to install Oracle XE and create the `SHOPROBOT` user. Then run these scripts in SQL\*Plus, from the root of the repository and in this order:

```sql
@database/02-schema.sql
@database/03-base-data.sql
@database/04-functions.sql
```

`02-schema.sql` removes the existing tables before creating them again.

### 2. Java applications

You need JDK 21 and Maven. The connection is read from environment variables, so there is no password in the code:

```sh
export DB_URL="jdbc:oracle:thin:@localhost:1521/XEPDB1"
export DB_USER="SHOPROBOT"
export DB_PASSWORD="your-password"
```

Run everything from the `JavaApp/` folder, because the input files are read from `data/`:

```sh
cd JavaApp
mvn -B clean verify

# Shopping app
mvn -pl app-one -am compile exec:java -Dexec.mainClass=com.example.appone.Main

# Back office
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main

# Planning app
mvn -pl app-three -am compile exec:java -Dexec.mainClass=com.example.appthree.PlanningMain

# Web app, on http://localhost:8080
mvn -pl web-app -am compile exec:java -Dexec.mainClass=com.example.web.WebMain
```

### 3. Robot control app

You need `qemu-riscv32` and a RISC-V 32-bit Linux toolchain (`riscv32-linux-gcc`). The path of the toolchain is set in the `Makefile`.

```sh
cd ARQCP
make run      # tests
make app      # robot control app
make batch    # batch simulation of a set of trips
```

The Pico is used for the sensor readings and the LEDs. The wiring, the firmware and the serial commands are in the [Pico readme](./doc/PICO/readme.md).

## Documentation

- [Technical documentation](./doc/readme.md): glossary, domain model, who did what, and one folder per user story
- [Generative AI usage log](./doc/ai-usage-log.md)

The diagrams are written in PlantUML, with the `.puml` and `.svg` files side by side in `doc/`. To generate them again, put the PlantUML jar in `lib/plantuml.jar` and run `./generate-diagrams.sh`.

## Limitations

- This is a proof of concept: there are no real robots, and the trips are simulated.
- In the web app, the movement of the robot on the map and some back-office actions are simulated. The [web app readme](./JavaApp/web-app/README.md) lists what comes from the database.

## Team

Carlos Pires, Gonçalo Leite, João Teixeira and Tiago Teixeira.

The project was developed in three sprints with Scrum. Each user story was reviewed by a team member other than its developer.
