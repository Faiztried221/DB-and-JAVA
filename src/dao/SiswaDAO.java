package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Siswa;

public class SiswaDAO {
    private static final String BASE_SELECT = """
            SELECT p.id_pengguna, p.nama_lengkap, p.email, p.tgl_lahir,
                   p.no_tlp, p.alamat, s.tingkat_sekolah, s.nama_sekolah
            FROM siswa s
            JOIN pengguna p ON s.id_siswa = p.id_pengguna
            """;

    public List<Siswa> getAll() throws SQLException {
        List<Siswa> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY p.id_pengguna";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Siswa getById(String id) throws SQLException {
        String sql = BASE_SELECT + " WHERE p.id_pengguna = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    public String create(Siswa s) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String id = nextId(conn);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pengguna (id_pengguna, nama_lengkap, email, tgl_lahir, no_tlp, alamat) "
                                + "VALUES (?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, id);
                    setPenggunaFields(ps, 2, s);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO siswa (id_siswa, tingkat_sekolah, nama_sekolah) VALUES (?, ?, ?)")) {
                    ps.setString(1, id);
                    setSiswaFields(ps, 2, s);
                    ps.executeUpdate();
                }
                conn.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(conn, e);
                throw e;
            }
        }
    }

    public boolean update(Siswa s) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!exists(conn, s.getIdPengguna())) {
                    conn.rollback();
                    return false;
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE pengguna SET nama_lengkap = ?, email = ?, tgl_lahir = ?, "
                                + "no_tlp = ?, alamat = ? WHERE id_pengguna = ?")) {
                    setPenggunaFields(ps, 1, s);
                    ps.setString(6, s.getIdPengguna());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE siswa SET tingkat_sekolah = ?, nama_sekolah = ? WHERE id_siswa = ?")) {
                    setSiswaFields(ps, 1, s);
                    ps.setString(3, s.getIdPengguna());
                    ps.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(conn, e);
                throw e;
            }
        }
    }

    public boolean delete(String id) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!exists(conn, id)) {
                    conn.rollback();
                    return false;
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM siswa WHERE id_siswa = ?")) {
                    ps.setString(1, id);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM pengguna WHERE id_pengguna = ?")) {
                    ps.setString(1, id);
                    ps.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(conn, e);
                throw e;
            }
        }
    }

    private static boolean exists(Connection conn, String id) throws SQLException {
        String sql = "SELECT 1 FROM siswa s JOIN pengguna p ON p.id_pengguna = s.id_siswa "
                + "WHERE p.id_pengguna = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static String nextId(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(id_pengguna, 4) AS UNSIGNED)), 0) + 1 "
                + "FROM pengguna WHERE id_pengguna LIKE 'PGN%'";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("PGN%03d", rs.getInt(1));
        }
    }

    private static void setPenggunaFields(PreparedStatement ps, int start, Siswa s)
            throws SQLException {
        ps.setString(start, s.getNamaLengkap());
        ps.setString(start + 1, s.getEmail());
        setTanggal(ps, start + 2, s.getTglLahir());
        setNullableString(ps, start + 3, s.getNoTlp());
        setNullableString(ps, start + 4, s.getAlamat());
    }

    private static void setSiswaFields(PreparedStatement ps, int start, Siswa s)
            throws SQLException {
        ps.setString(start, s.getTingkatSekolah());
        setNullableString(ps, start + 1, s.getNamaSekolah());
    }

    private static void setTanggal(PreparedStatement ps, int index, String tglLahir)
            throws SQLException {
        if (tglLahir == null || tglLahir.isBlank()) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(LocalDate.parse(tglLahir)));
        }
    }

    private static void setNullableString(PreparedStatement ps, int index, String value)
            throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    private static Siswa mapRow(ResultSet rs) throws SQLException {
        Date tgl = rs.getDate("tgl_lahir");
        String tglLahir = tgl == null ? null : tgl.toLocalDate().toString();
        return new Siswa(
                rs.getString("id_pengguna"),
                rs.getString("nama_lengkap"),
                rs.getString("email"),
                tglLahir,
                rs.getString("no_tlp"),
                rs.getString("alamat"),
                rs.getString("tingkat_sekolah"),
                rs.getString("nama_sekolah"));
    }

    private static void rollbackQuietly(Connection conn, Throwable original) {
        try {
            conn.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }
}
