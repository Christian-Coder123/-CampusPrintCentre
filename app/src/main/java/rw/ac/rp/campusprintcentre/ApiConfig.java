package rw.ac.rp.campusprintcentre;

/** Change BASE_URL here when switching between emulator, phone, and hosted API. */
public final class ApiConfig {
    // Android emulator: reaches the PC running XAMPP through 10.0.2.2.
    public static final String BASE_URL = "http://campusprintinggcenter.atwebpages.com/api/";

    // Physical phone on the same Wi-Fi: use the PC's current LAN IP instead.
    // Example: "http://172.16.15.140/campusprintcentre/api/"
    // Hosted server: "https://your-domain.example/api/"

    private ApiConfig() { }
}
