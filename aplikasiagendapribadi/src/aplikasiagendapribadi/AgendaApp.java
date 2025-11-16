/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package aplikasiagendapribadi;


import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;

/**
 * GUI utama aplikasi agenda.
 */
public class AgendaApp extends JFrame {
    private AgendaModel model;
    private DefaultListModel<AgendaEntry> listModel;
    private JList<AgendaEntry> jList;
    private JTextField tfTitle, tfDate, tfTime, tfSearch;
    private JTextArea taDescription;
    private JButton btnAdd, btnEdit, btnDelete, btnImport, btnExport, btnClear, btnSearch;

    public AgendaApp() {
        super("Aplikasi Agenda Pribadi - UTS PBO");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        model = new AgendaModel();
        initComponents();
    }

    private void initComponents() {
        // Layout utama
        JPanel root = new JPanel(new BorderLayout(8,8));
        root.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        getContentPane().add(root);

        // Kiri: list entri
        listModel = new DefaultListModel<>();
        jList = new JList<>(listModel);
        jList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spList = new JScrollPane(jList);
        spList.setPreferredSize(new Dimension(320, 0));
        root.add(spList, BorderLayout.WEST);

        // Kanan: detail dan controls
        JPanel right = new JPanel(new BorderLayout(8,8));
        root.add(right, BorderLayout.CENTER);

        // Form entry
        JPanel form = new JPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Judul:"), c);
        tfTitle = new JTextField(); c.gridx = 1; c.weightx = 1.0; form.add(tfTitle, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0; form.add(new JLabel("Tanggal:"), c);
        tfDate = new JTextField(); c.gridx = 1; form.add(tfDate, c);

        c.gridx = 0; c.gridy = 2; form.add(new JLabel("Waktu:"), c);
        tfTime = new JTextField(); c.gridx = 1; form.add(tfTime, c);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; form.add(new JLabel("Deskripsi:"), c);
        c.gridy = 4; taDescription = new JTextArea(6, 20); JScrollPane spDesc = new JScrollPane(taDescription);
        c.weighty = 1.0; c.fill = GridBagConstraints.BOTH; form.add(spDesc, c);

        right.add(form, BorderLayout.CENTER);

        // Tombol aksi
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAdd = new JButton("Tambah");
        btnEdit = new JButton("Ubah");
        btnDelete = new JButton("Hapus");
        btnClear = new JButton("Bersihkan Form");
        actions.add(btnAdd); actions.add(btnEdit); actions.add(btnDelete); actions.add(btnClear);
        right.add(actions, BorderLayout.SOUTH);

        // Top: import/export + search
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnImport = new JButton("Impor (.csv)");
        btnExport = new JButton("Ekspor (.csv)");
        tfSearch = new JTextField(20);
        btnSearch = new JButton("Cari");
        top.add(btnImport); top.add(btnExport);
        top.add(new JLabel("Cari judul:")); top.add(tfSearch); top.add(btnSearch);
        root.add(top, BorderLayout.NORTH);

        // Event handlers
        btnAdd.addActionListener(e -> onAdd());
        btnEdit.addActionListener(e -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
        btnClear.addActionListener(e -> clearForm());
        jList.addListSelectionListener(e -> onSelectList());
        btnExport.addActionListener(e -> onExport());
        btnImport.addActionListener(e -> onImport());
        btnSearch.addActionListener(e -> onSearch());

        // Shortcuts: double-click to edit
        jList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onEdit();
                }
            }
        });
    }

    private void refreshList() {
        listModel.clear();
        for (AgendaEntry a : model.getEntries()) {
            listModel.addElement(a);
        }
    }

    private void onAdd() {
        String title = tfTitle.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String date = tfDate.getText().trim();
        String time = tfTime.getText().trim();
        String desc = taDescription.getText().trim();
        AgendaEntry e = new AgendaEntry(0, title, date, time, desc);
        model.addEntry(e);
        refreshList();
        clearForm();
    }

    private void onEdit() {
        int idx = jList.getSelectedIndex();
        if (idx == -1) {
            JOptionPane.showMessageDialog(this, "Pilih entri yang ingin diubah.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        AgendaEntry selected = listModel.get(idx);
        // Ambil data dari form (jika kosong, isi dengan current dulu)
        String title = tfTitle.getText().trim();
        if (title.isEmpty()) title = selected.getTitle();
        String date = tfDate.getText().trim();
        if (date.isEmpty()) date = selected.getDate();
        String time = tfTime.getText().trim();
        if (time.isEmpty()) time = selected.getTime();
        String desc = taDescription.getText().trim();
        if (desc.isEmpty()) desc = selected.getDescription();

        AgendaEntry updated = new AgendaEntry(selected.getId(), title, date, time, desc);
        model.updateEntry(idx, updated);
        refreshList();
    }

    private void onDelete() {
        int idx = jList.getSelectedIndex();
        if (idx == -1) {
            JOptionPane.showMessageDialog(this, "Pilih entri yang ingin dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus entri ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            model.removeEntry(idx);
            refreshList();
            clearForm();
        }
    }

    private void onSelectList() {
        int idx = jList.getSelectedIndex();
        if (idx >= 0) {
            AgendaEntry e = listModel.get(idx);
            tfTitle.setText(e.getTitle());
            tfDate.setText(e.getDate());
            tfTime.setText(e.getTime());
            taDescription.setText(e.getDescription());
        }
    }

    private void clearForm() {
        tfTitle.setText("");
        tfDate.setText("");
        tfTime.setText("");
        taDescription.setText("");
        jList.clearSelection();
    }

    private void onExport() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan ke CSV");
        int res = fc.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            // ensure extension .csv
            if (!f.getName().toLowerCase().endsWith(".csv")) {
                f = new File(f.getAbsolutePath() + ".csv");
            }
            try {
                model.exportToCsv(f);
                JOptionPane.showMessageDialog(this, "Berhasil mengekspor data ke: " + f.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onImport() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Buka CSV");
        int res = fc.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            try {
                model.importFromCsv(f);
                refreshList();
                JOptionPane.showMessageDialog(this, "Berhasil mengimpor data dari: " + f.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengimpor: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onSearch() {
        String q = tfSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            refreshList();
            return;
        }
        DefaultListModel<AgendaEntry> filtered = new DefaultListModel<>();
        for (AgendaEntry e : model.getEntries()) {
            if (e.getTitle() != null && e.getTitle().toLowerCase().contains(q)) {
                filtered.addElement(e);
            }
        }
        jList.setModel(filtered);
    }

    public static void main(String[] args) {
        // Jalankan GUI di EDT
        SwingUtilities.invokeLater(() -> {
            new AgendaApp().setVisible(true);
        });
    }
}

