/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package aplikasiagendapribadi;


import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Model yang memegang list entry; bertanggung jawab untuk impor/ekspor CSV.
 */
public class AgendaModel {
    private List<AgendaEntry> entries;
    private int nextId = 1;

    public AgendaModel() {
        entries = new ArrayList<>();
    }

    public List<AgendaEntry> getEntries() {
        return entries;
    }

    public void addEntry(AgendaEntry e) {
        if (e.getId() <= 0) {
            e.setId(nextId++);
        } else {
            if (e.getId() >= nextId) nextId = e.getId() + 1;
        }
        entries.add(e);
    }

    public void updateEntry(int index, AgendaEntry newEntry) {
        if (index >= 0 && index < entries.size()) {
            entries.set(index, newEntry);
        }
    }

    public void removeEntry(int index) {
        if (index >= 0 && index < entries.size()) {
            entries.remove(index);
        }
    }

    public void clearAll() {
        entries.clear();
        nextId = 1;
    }

    // Export to CSV file
    public void exportToCsv(File f) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
            // header
            bw.write("id,title,date,time,description");
            bw.newLine();
            for (AgendaEntry e : entries) {
                bw.write(e.toCsvLine());
                bw.newLine();
            }
            bw.flush();
        }
    }

    // Import from CSV file (overwrites current entries)
    public void importFromCsv(File f) throws IOException {
        List<AgendaEntry> loaded = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String header = br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                AgendaEntry e = AgendaEntry.fromCsvLine(line);
                loaded.add(e);
            }
        }
        // replace entries and update nextId
        this.entries = loaded;
        nextId = 1;
        for (AgendaEntry e : entries) {
            if (e.getId() >= nextId) nextId = e.getId() + 1;
        }
    }
}
