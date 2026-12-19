package model;

public class Siswa {
    private String idPengguna;
    private String namaLengkap;
    private String email;
    private String tglLahir;
    private String noTlp;
    private String alamat;
    private String tingkatSekolah;
    private String namaSekolah;

    public Siswa() {
    }

    public Siswa(String idPengguna, String namaLengkap, String email, String tglLahir,
            String noTlp, String alamat, String tingkatSekolah, String namaSekolah) {
        this.idPengguna = idPengguna;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.tglLahir = tglLahir;
        this.noTlp = noTlp;
        this.alamat = alamat;
        this.tingkatSekolah = tingkatSekolah;
        this.namaSekolah = namaSekolah;
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTglLahir() {
        return tglLahir;
    }

    public void setTglLahir(String tglLahir) {
        this.tglLahir = tglLahir;
    }

    public String getNoTlp() {
        return noTlp;
    }

    public void setNoTlp(String noTlp) {
        this.noTlp = noTlp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getTingkatSekolah() {
        return tingkatSekolah;
    }

    public void setTingkatSekolah(String tingkatSekolah) {
        this.tingkatSekolah = tingkatSekolah;
    }

    public String getNamaSekolah() {
        return namaSekolah;
    }

    public void setNamaSekolah(String namaSekolah) {
        this.namaSekolah = namaSekolah;
    }

    @Override
    public String toString() {
        return idPengguna + " | " + namaLengkap + " | " + email + " | " + tglLahir
                + " | " + noTlp + " | " + alamat + " | " + tingkatSekolah + " | " + namaSekolah;
    }
}
