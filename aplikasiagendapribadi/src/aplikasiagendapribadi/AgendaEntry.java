/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package aplikasiagendapribadi;

import java.io.Serializable;

/**
 * Model data untuk satu entry agenda.
 */
public class AgendaEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String title;
    private String date;      // format bebas: "YYYY-MM-DD" atau "dd/MM/yyyy"
    private String time;      // contoh: "14:30"
    private String description;

    public AgendaEntry(int id, String title, String date, String time, String description) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.time = time;
        this.description = description;
    }

    // Getter / Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // Representasi singkat untuk JList
    @Override
    public String toString() {
        // tampilkan id + title + date
        return String.format("[%d] %s (%s %s)", id, title, date == null ? "" : date, time == null ? "" : time);
    }

    // Export to CSV line (escape quotes)
    public String toCsvLine() {
        return csvEscape(String.valueOf(id)) + "," +
               csvEscape(title) + "," +
               csvEscape(date) + "," +
               csvEscape(time) + "," +
               csvEscape(description);
    }

    public static AgendaEntry fromCsvLine(String line) {
        // sederhana: split by comma but handle quoted values
        String[] parts = CsvUtil.parseCsvLine(line);
        int id = 0;
        try { id = Integer.parseInt(parts[0]); } catch (Exception e) {}
        String title = parts.length > 1 ? parts[1] : "";
        String date = parts.length > 2 ? parts[2] : "";
        String time = parts.length > 3 ? parts[3] : "";
        String desc = parts.length > 4 ? parts[4] : "";
        return new AgendaEntry(id, title, date, time, desc);
    }

    private String csvEscape(String s) {
        if (s == null) return "\"\"";
        String escaped = s.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
