package com.example.apptwo.ui;

import com.example.apptwo.importer.RobotCsvReader;
import com.example.dao.RobotDao;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * Back-office option that imports the robot fleet from robots.csv (USLP08).
 */
public class RobotImportUI {

    private final Scanner in;
    private final PrintStream out;
    private final RobotCsvReader reader;
    private final RobotDao dao;

    public RobotImportUI(Scanner in, PrintStream out, RobotCsvReader reader, RobotDao dao) {
        this.in = in;
        this.out = out;
        this.reader = reader;
        this.dao = dao;
    }

    /** Asks for the file, imports the robots and shows the errors and the fleet. */
    public void run() {
        throw new UnsupportedOperationException("Not implemented yet: USLP08 (#133)");
    }
}
