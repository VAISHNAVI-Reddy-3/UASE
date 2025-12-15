package main;

import engine.AdmissionsEngine;

public class Main {
    public static void main(String[] args) {
        try {
            AdmissionsEngine engine = new AdmissionsEngine();

            engine.loadApplicants("C:/Users/vyshu/Downloads/applicants.csv/");

            engine.loadConfig("C:/Users/vyshu/Downloads/weights.cfg");


            engine.compute();

            engine.export("output/merit_list.csv", "output/waitlist.csv");

            System.out.println("Completed. Check output folder!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
