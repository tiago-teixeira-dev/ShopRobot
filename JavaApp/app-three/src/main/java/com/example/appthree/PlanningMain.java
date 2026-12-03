package com.example.appthree;

import com.example.appthree.ui.PlanningConsoleUI;

/**
 * Entry point of the Planning application: the menu of the System Planner.
 *
 * <p>Run it from the {@code JavaApp} folder, because the datasets are read from {@code data/esinf}:
 * {@code mvn -pl app-three -am compile exec:java -Dexec.mainClass=com.example.appthree.PlanningMain}</p>
 */
public final class PlanningMain {

    private PlanningMain() {
    }

    public static void main(String[] args) {
        new PlanningConsoleUI(System.in, System.out).start();
    }
}
