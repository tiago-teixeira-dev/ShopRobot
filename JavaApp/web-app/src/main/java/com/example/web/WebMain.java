package com.example.web;

import com.example.dao.DatabaseConfig;
import com.example.dao.JdbcCartDao;
import com.example.dao.JdbcCustomerDao;
import com.example.dao.JdbcDeliverySpotDao;
import com.example.dao.JdbcOrderDao;
import com.example.dao.JdbcOrderProcessingDao;
import com.example.dao.JdbcProductDao;
import com.example.dao.JdbcRobotDao;
import com.example.dao.JdbcRobotStationDao;
import com.example.domain.CartService;
import com.example.domain.CheckoutService;
import com.example.domain.CustomerService;
import com.example.domain.DeliverySpotService;
import com.example.notification.FileEmailSender;
import com.example.station.RobotStationService;

import javax.sql.DataSource;
import java.time.Clock;

/** Starts the ShopRobot web page on http://localhost:8080, connected to the Oracle database. */
public final class WebMain {

    static final int DEFAULT_PORT = 8080;

    private WebMain() {
    }

    /** Checks the database, builds the services as the console apps do and starts the server. */
    public static void main(String[] args) throws Exception {
        DatabaseConfig.checkConnection();
        DataSource ds = DatabaseConfig.getDataSource();
        CartService carts = new CartService(new JdbcCartDao(ds), new JdbcRobotDao(ds));
        ShopRobotApi api = new ShopRobotApi(
                new JdbcProductDao(ds),
                new CustomerService(new JdbcCustomerDao(ds)),
                carts,
                new DeliverySpotService(new JdbcDeliverySpotDao(ds)),
                new CheckoutService(carts, new JdbcDeliverySpotDao(ds), new JdbcOrderDao(ds),
                        new FileEmailSender(FileEmailSender.DEFAULT_OUTBOX), Clock.systemDefaultZone()),
                new JdbcRobotDao(ds),
                new RobotStationService(new JdbcRobotStationDao(ds), new JdbcDeliverySpotDao(ds)),
                new JdbcOrderProcessingDao(ds));
        WebServer server = new WebServer(api);
        int port = port(System.getenv("WEB_PORT"));
        server.start(port);
        System.out.println("ShopRobot web page: http://localhost:" + server.port() + "  (Ctrl+C to stop)");
    }

    /** Port from WEB_PORT, or 8080 when it is missing or not a number. */
    static int port(String value) {
        try {
            return value == null || value.isBlank() ? DEFAULT_PORT : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return DEFAULT_PORT;
        }
    }
}
