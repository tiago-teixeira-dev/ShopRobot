package com.example.apptwo.ui;

import com.example.station.RobotStationService;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * Back-office option that registers a robot station of the mall (USLP14): ID (the next free one
 * is suggested), name, location chosen by level and place as in USLP13, and capacity.
 */
public class RobotStationUI {

    private final Scanner in;
    private final PrintStream out;
    private final RobotStationService service;

    /**
     * Creates the option.
     *
     * @param in      where the answers are read from (the menu's Scanner)
     * @param out     where the messages are written to
     * @param service the rules and the data of the stations
     */
    public RobotStationUI(Scanner in, PrintStream out, RobotStationService service) {
        this.in = in;
        this.out = out;
        this.service = service;
    }

    /** Shows the stations, asks for the data of the station and registers it. */
    public void run() {
        throw new UnsupportedOperationException("USLP14 in progress: implemented in #311");
    }
}
