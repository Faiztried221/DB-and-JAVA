package gui;

import dao.SiswaDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.Callable;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Siswa;

public class SiswaGUI extends JFrame {
    private static final String[] KOLOM = {
            "ID", "Nama Lengkap", "Email", "Tgl Lahir", "No HP", "Alamat", "Tingkat", "Sekolah"
    };
    private static final String[] TINGKAT = {"SD", "SMP", "SMA"};

    private final SiswaDAO dao = new SiswaDAO();
    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JTextField tfId = new JTextField();
    private final JTextField tfNama = new JTextField();
    private final JTextField tfEmail = new JTextField();
    private final JTextField tfTgl = new JTextField();
    private final JTextField tfTlp = new JTextField();
    private final JTextField tfAlamat = new JTextField();
    private final JComboBox<String> cbTingkat = new JComboBox<>(TINGKAT);
    private final JTextField tfSekolah = new JTextField();

    private final JButton btnMuat = new JButton("Muat");
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnHapus = new JButton("Hapus");
    private final JLabel lblStatus = new JLabel("Siap");

    public SiswaGUI() {
        super("RuangSiswa - Thread & Database (JDBC + Swing)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        tfId.setEditable(false);
        tfId.setFocusable(false);
        tfId.setBackground(new Color(235, 235, 235));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = table.getSelectedRow();
            if (row >= 0) {
                isiForm(row);
            }
        });

        btnMuat.addActionListener(e -> {
            table.clearSelection();
            clearForm();
            loadDataAsync();
        });
        btnSimpan.addActionListener(e -> simpan());
        btnUpdate.addActionListener(e -> update());
        btnHapus.addActionListener(e -> hapus());

        add(buildFormPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        setSize(940, 620);
        setLocationRelativeTo(null);
        loadDataAsync();
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 4, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Data Siswa"));
        panel.add(new JLabel("ID (otomatis)"));
        panel.add(tfId);
        panel.add(new JLabel("Nama Lengkap"));
        panel.add(tfNama);
        panel.add(new JLabel("Email"));
        panel.add(tfEmail);
        panel.add(new JLabel("Tgl Lahir (yyyy-MM-dd)"));
        panel.add(tfTgl);
        panel.add(new JLabel("No HP"));
        panel.add(tfTlp);
        panel.add(new JLabel("Alamat"));
        panel.add(tfAlamat);
        panel.add(new JLabel("Tingkat Sekolah"));
        panel.add(cbTingkat);
        panel.add(new JLabel("Nama Sekolah"));
        panel.add(tfSekolah);
        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnMuat);
        buttons.add(btnSimpan);
        buttons.add(btnUpdate);
        buttons.add(btnHapus);

        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));
        bottom.add(lblStatus, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);
        return bottom;
    }

    private void loadDataAsync() {
        setBusy(true, "Memuat...");
        new Thread(() -> {
            try {
                List<Siswa> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Siswa s : list) {
                        model.addRow(new Object[] {
                                s.getIdPengguna(),
                                text(s.getNamaLengkap()),
                                text(s.getEmail()),
                                text(s.getTglLahir()),
                                text(s.getNoTlp()),
                                text(s.getAlamat()),
                                text(s.getTingkatSekolah()),
                                text(s.getNamaSekolah())
                        });
                    }
                    setBusy(false, "Data dimuat: " + list.size() + " siswa");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Gagal memuat: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this,
                            "Gagal memuat data:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "db-loader").start();
    }

    private void simpan() {
        Siswa siswa;
        try {
            siswa = readForm();
        } catch (IllegalArgumentException ex) {
            showInputError(ex.getMessage());
            return;
        }
        runTask("Saving...", () -> {
            String id = dao.create(siswa);
            return "Data berhasil disimpan dengan ID " + id;
        }, () -> {
            table.clearSelection();
            clearForm();
            loadDataAsync();
        });
    }

    private void update() {
        String id = tfId.getText().trim();
        if (id.isEmpty()) {
            showInputError("Pilih data di tabel terlebih dahulu.");
            return;
        }
        Siswa siswa;
        try {
            siswa = readForm();
        } catch (IllegalArgumentException ex) {
            showInputError(ex.getMessage());
            return;
        }
        siswa.setIdPengguna(id);
        runTask("Saving...", () -> {
            if (!dao.update(siswa)) {
                throw new SQLException("Data dengan ID " + id + " tidak ditemukan.");
            }
            return "Data " + id + " berhasil diupdate";
        }, this::loadDataAsync);
    }

    private void hapus() {
        String id = tfId.getText().trim();
        if (id.isEmpty()) {
            showInputError("Pilih data di tabel terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus siswa " + id + " (" + tfNama.getText().trim() + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        runTask("Menghapus...", () -> {
            if (!dao.delete(id)) {
                throw new SQLException("Data dengan ID " + id + " tidak ditemukan.");
            }
            return "Data " + id + " berhasil dihapus";
        }, () -> {
            table.clearSelection();
            clearForm();
            loadDataAsync();
        });
    }

    private void runTask(String busyText, Callable<String> task, Runnable onSuccess) {
        setBusy(true, busyText);
        new Thread(() -> {
            try {
                String message = task.call();
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, message, "Informasi",
                            JOptionPane.INFORMATION_MESSAGE);
                    if (onSuccess != null) {
                        onSuccess.run();
                    } else {
                        setBusy(false, message);
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Gagal: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this,
                            "Terjadi kesalahan:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "db-worker").start();
    }

    private void setBusy(boolean busy, String status) {
        btnMuat.setEnabled(!busy);
        btnSimpan.setEnabled(!busy);
        btnUpdate.setEnabled(!busy);
        btnHapus.setEnabled(!busy);
        lblStatus.setText(status);
        setCursor(busy
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                : Cursor.getDefaultCursor());
    }

    private Siswa readForm() {
        String nama = tfNama.getText().trim();
        if (nama.isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi.");
        }
        if (nama.length() > 100) {
            throw new IllegalArgumentException("Nama lengkap maksimal 100 karakter.");
        }

        String email = tfEmail.getText().trim();
        if (email.isEmpty()) {
            throw new IllegalArgumentException("Email wajib diisi.");
        }
        if (email.length() > 100) {
            throw new IllegalArgumentException("Email maksimal 100 karakter.");
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }

        String tgl = tfTgl.getText().trim();
        if (!tgl.isEmpty()) {
            try {
                LocalDate.parse(tgl);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Tanggal lahir harus berformat yyyy-MM-dd.");
            }
        }

        String tlp = tfTlp.getText().trim();
        if (tlp.length() > 15) {
            throw new IllegalArgumentException("No HP maksimal 15 karakter.");
        }

        String alamat = tfAlamat.getText().trim();
        if (alamat.length() > 255) {
            throw new IllegalArgumentException("Alamat maksimal 255 karakter.");
        }

        String tingkat = (String) cbTingkat.getSelectedItem();
        if (tingkat == null || tingkat.isBlank()) {
            throw new IllegalArgumentException("Tingkat sekolah wajib dipilih.");
        }

        String sekolah = tfSekolah.getText().trim();
        if (sekolah.length() > 100) {
            throw new IllegalArgumentException("Nama sekolah maksimal 100 karakter.");
        }

        return new Siswa(
                null,
                nama,
                email,
                tgl.isEmpty() ? null : tgl,
                tlp.isEmpty() ? null : tlp,
                alamat.isEmpty() ? null : alamat,
                tingkat,
                sekolah.isEmpty() ? null : sekolah);
    }

    private void isiForm(int row) {
        tfId.setText(text(model.getValueAt(row, 0)));
        tfNama.setText(text(model.getValueAt(row, 1)));
        tfEmail.setText(text(model.getValueAt(row, 2)));
        tfTgl.setText(text(model.getValueAt(row, 3)));
        tfTlp.setText(text(model.getValueAt(row, 4)));
        tfAlamat.setText(text(model.getValueAt(row, 5)));
        String tingkat = text(model.getValueAt(row, 6));
        if (!tingkat.isEmpty()) {
            cbTingkat.setSelectedItem(tingkat);
        }
        tfSekolah.setText(text(model.getValueAt(row, 7)));
    }

    private void clearForm() {
        tfId.setText("");
        tfNama.setText("");
        tfEmail.setText("");
        tfTgl.setText("");
        tfTlp.setText("");
        tfAlamat.setText("");
        cbTingkat.setSelectedIndex(0);
        tfSekolah.setText("");
    }

    private void showInputError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validasi",
                JOptionPane.WARNING_MESSAGE);
    }

    private static String text(Object value) {
        return value == null ? "" : value.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SiswaGUI().setVisible(true));
    }
}
