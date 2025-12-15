package engine;

import model.*;
import policy.*;
import utility.FileUtils;

import java.util.*;
import java.io.*;

public class AdmissionsEngine {

    private List<Applicant> applicants = new ArrayList<>();
    private List<Applicant> originalApplicants = new ArrayList<>();

    private Map<String, Double> weights = new HashMap<>();
    private Map<String, Integer> quotas = new HashMap<>();


    
    public void loadApplicants(String path) throws IOException {
        List<String> lines = FileUtils.read(path);

        if (lines.isEmpty()) {
            throw new IOException("ERROR: applicants.csv is EMPTY!");
        }
        lines.remove(0);

        for (String l : lines) {

            if (l.trim().isEmpty()) continue;

            String[] p = l.split(",");

            if (p.length < 7) {
                throw new IOException("INVALID CSV LINE: " + Arrays.toString(p));
            }

            applicants.add(new GeneralApplicant(
                    p[0].trim(),                     
                    p[1].trim(),                     
                    p[2].trim(),                     
                    Double.parseDouble(p[3].trim()), 
                    Double.parseDouble(p[4].trim()), 
                    Double.parseDouble(p[5].trim()), 
                    Double.parseDouble(p[6].trim())  
            ));
        }

        System.out.println("Applicants loaded = " + applicants.size());
    }


    
    public void loadConfig(String path) throws IOException {
        List<String> lines = FileUtils.read(path);

        for (String l : lines) {

            if (l.trim().isEmpty()) continue;

            if (!l.contains("=")) {
                throw new IOException("Invalid config line: " + l);
            }

            String[] p = l.split("=");

            if (p.length != 2) {
                throw new IOException("Invalid config line: " + l);
            }

            String key = p[0].trim();
            String value = p[1].trim();

            if (key.startsWith("quota_")) {
                quotas.put(key.split("_")[1], Integer.parseInt(value));
            } else {
                weights.put(key, Double.parseDouble(value));
            }
        }

        System.out.println("Weights loaded = " + weights);
        System.out.println("Quotas loaded = " + quotas);
    }


    public void compute() throws Exception {

        if (applicants.isEmpty()) {
            throw new Exception("No applicants loaded! Check applicants.csv");
        }

       
        originalApplicants = new ArrayList<>(applicants);

        // 1. Apply scoring
        new GeneralPolicy(weights).apply(applicants);

        // 2. Sort by score
        applicants.sort((a, b) -> Double.compare(b.getFinalScore(), a.getFinalScore()));

        // 3. Apply quotas
        new QuotaPolicy(quotas).apply(applicants);
    }


   
    // EXPORT MERIT LIST + WAITLIST
    
    public void export(String meritPath, String waitPath) throws IOException {

        System.out.println("\n============================================");
        System.out.println("FINAL SELECTED APPLICANTS (AFTER QUOTA) = " + applicants.size());

        for (Applicant a : applicants) {
            System.out.println(a.id + " | " + a.name + " | Score = " + a.getFinalScore());
        }
        System.out.println("============================================\n");

        // MERIT LIST
        List<String> merit = new ArrayList<>();
        merit.add("id,name,category,finalScore");
        for (Applicant a : applicants) {
            merit.add(a.id + "," + a.name + "," + a.category + "," + a.getFinalScore());
        }
        FileUtils.write(meritPath, merit);


        // WAITLIST
        List<String> wait = new ArrayList<>();
        wait.add("id,name,category,finalScore");

        Set<String> selectedIds = new HashSet<>();
        for (Applicant a : applicants) selectedIds.add(a.id);

        for (Applicant a : originalApplicants) {
            if (!selectedIds.contains(a.id)) {
                wait.add(a.id + "," + a.name + "," + a.category + "," + a.getFinalScore());
            }
        }

        FileUtils.write(waitPath, wait);

        System.out.println("Exported merit_list.csv and waitlist.csv successfully!");
    }
}