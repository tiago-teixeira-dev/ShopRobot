# 📖 Project Glossary

Quick reference guide for the business concepts of ShopRobot, a service that lets shoppers order products from the stores of a shopping location and have them collected and delivered by autonomous robots.

It is kept in sync with the [domain model](../domain-model/domain-model.svg): every concept below exists in the model, and every concept of the model is defined here.

## 💼 Domain & Business Terms

### A - C

* **Area**
  * **Definition:** A delimited space on a level of a shopping location, such as a shop, a corridor, a toilet or a parking. It is drawn as a polygon of at least three vertices, has an area type and is located by its point on surface. Areas are also where orders are delivered and where the stops of a delivery take place.

* **Area Category**
  * **Definition:** A group of area types used to classify the spaces of a shopping location, such as amenity, indoor or shop.

* **Area Type**
  * **Definition:** The kind of space an area is, within one area category. For example, toilets, food court and parking (amenity), corridor and room (indoor), or clothes and sports (shop).

* **Cart Item**
  * **Definition:** A product that a customer has added to the shopping cart, together with the quantity wanted.

* **Customer**
  * **Also called:** User
  * **Definition:** A person who uses the shopping application to browse the stores and products and to order products to be delivered by a robot inside the shopping location. A customer registers with a first and a last name and an email that no other customer uses, and is identified by that email before doing anything in the application. A customer has at most one shopping cart and can place any number of orders.

### E - L

* **Elevator**
  * **Definition:** A lift of the shopping location that connects its levels. Robots must use elevators to change floors, so an elevator is associated with at least two areas.

* **Level**
  * **Definition:** A floor of a shopping location, identified by its number and optionally named. A shopping location has at least one level, and each level holds its areas and can have robot stations.

### M

* **Maintenance Operator**
  * **Definition:** A person of the shopping location who looks after the robots using the control terminal of a robot station: checks its capacity, the parked robots and their state, changes the state of a robot (for example, sets it in maintenance) and views the schedule of robot movements.

* **Merchant**
  * **Definition:** The person responsible for one or more shops that joined ShopRobot. The merchant defines the products available to buy through ShopRobot, which may differ from those sold directly in the shop.

* **Movement Type**
  * **Definition:** The direction of a station movement: ENTRY when a robot enters a robot station and EXIT when it leaves it.

### O - P

* **Order**
  * **Also called:** Purchase order
  * **Definition:** A purchase requested by a customer when confirming the shopping cart, with the delivery time and the delivery location (an area). It is delivered by one or more robots, through its sub-orders, and has an order status.

* **Order Item**
  * **Definition:** A product of an order, with the quantity ordered and the unit price charged. It is grouped in the sub-order that is delivered by a robot.

* **Order Status**
  * **Definition:** The stage of an order: PENDING (placed, waiting for robots), ASSIGNED (robots assigned), IN_DELIVERY (being collected and delivered), DELIVERED (handed to the customer) and CANCELLED (will not be delivered).

* **Point on Surface**
  * **Definition:** The point that represents the location of an area, such as a shop, an amenity or an elevator. It is always inside the polygon of the area, even when the area has an irregular shape, so the area can be shown on a map and distances can be calculated from one point. It is calculated when the areas of the GeoJSON file are imported.

* **Product**
  * **Definition:** An item that a shop makes available to order through ShopRobot. Its weight, volume and need for refrigeration determine which robots can carry it, and it can be marked as unavailable. It has a price and a **stock**, the number of units the shop has available to order. The products of a shop form its **product catalogue**; the test catalogue of a shop is imported from the orders file, with a price of 10 euros and a stock of 5 units.

### R

* **Retailer Administrator**
  * **Definition:** A person of a retailer company who manages the shopping locations of that company and defines the stores available in the system.

* **Retailer Company**
  * **Definition:** The company that owns shopping locations (it may own several) and has at least one retailer administrator.

* **Robot**
  * **Definition:** An autonomous electric unit that collects the products of an order in the shops and delivers them to the customer inside the shopping location. Each robot has a unique identification, a name (for example "ShopRobot 2" for the robot R0002, given when the fleet is imported), a maximum volume and weight it can carry, whether it is a refrigerated unit, a battery level and a state. A robot belongs to one shopping location and, when not in use, can be parked at a robot station.

* **Robot State**
  * **Definition:** What a robot is doing: READY (idle at a robot station, available for an order), BUSY (in use, delivering an order), CHARGING (charging its battery at a robot station) and MAINTENANCE (under maintenance, not available).

* **Robot Station**
  * **Also called:** Parking station
  * **Definition:** The place of a shopping location where robots park when not in use. Robots charge their batteries there, and the station can also be used for maintenance. It has a capacity (the number of robots it can hold) and a control terminal for the maintenance operator. A level of the shopping location can have robot stations. Each station has an ID ("S" and three digits, for example S007), a unique name and an even capacity from 6 to 12 spots; it is registered near a place of the map, whose level and point it takes (USLP14).

### S - V

* **Shop**
  * **Also called:** Store
  * **Definition:** A store of the shopping location that joined ShopRobot, so its products can be ordered through the application. It can be active or not, is managed by a merchant and occupies one or more areas of the shopping location. Not every store of a shopping location is a shop of ShopRobot.

* **Shopping Cart**
  * **Definition:** The virtual cart where a customer collects the products to buy (cart items) before confirming the purchase. Confirming it creates an order.

* **Shopping Location**
  * **Definition:** The physical site where customers shop and where ShopRobot operates, such as an outlet, a shopping center (e.g., NorteShopping) or a large hypermarket. It is a volume with several levels, owned by a retailer company, and includes areas, elevators, robot stations and robots. Several shopping locations can be registered in the system.

* **Station Movement**
  * **Definition:** The entry or exit of a robot in a robot station, with its scheduled time and, once it happens, its actual time. The maintenance operator uses the movements to view the schedule of robots entering or leaving the station.

* **Stop**
  * **Definition:** One stop planned in the route of a sub-order, in an area (for example, a shop to collect products or the delivery spot), with its place in the sequence and an estimated arrival time.

* **Sub-Order**
  * **Definition:** A part of an order intended for delivery by a robot. It can be assigned to a robot as part of delivery planning. An order is divided into sub-orders only when no single robot can carry it, because of its weight or volume, or because its refrigerated items need a robot with cooling that cannot carry the whole order. A sub-order groups order items and has the stops the robot makes. It is refrigerated when at least one of its items needs cooling, and then it goes to a robot with cooling; a refrigerated sub-order may also carry items that do not need cooling. Every order has at least one sub-order.

* **Vertex**
  * **Definition:** One corner of the polygon that draws an area, given by its latitude and longitude and its position in the sequence of the polygon.
