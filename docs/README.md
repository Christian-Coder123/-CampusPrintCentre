# Campus Print Centre

## Local XAMPP

1. Start Apache and MySQL. Import `database/schema.sql` in phpMyAdmin; it creates the database and seeds `operator1` and `requester1`, both with password `password`.
2. The API is served from `C:/xampp/htdocs/campusprintcentre/api/`. Its local database settings are in `config.php`. Ensure `api/uploads/` is writable by Apache.
3. Test `http://localhost/campusprintcentre/api/`; it should return the health response.
4. Run the Android app on an emulator. Debug uses `http://10.0.2.2/campusprintcentre/api/`. A physical phone uses the PC's LAN IP, for example `http://192.168.1.20/campusprintcentre/api/`; allow Apache through Windows Firewall.
5. Sign in with `requester1 / password` or `operator1 / password`.

## Go live

Create the database on the host. Export your phpMyAdmin schema and import it there **without the `CREATE DATABASE` and `USE` lines**. Upload the `api` folder to the host's web directory, edit `config.php` with the hosted DB credentials, and make `uploads/` writable by PHP while keeping its access-denial `.htaccess`. In `app/build.gradle.kts`, set the release `API_BASE_URL` to `https://YOUR-DOMAIN-HERE/api/` and rebuild the APK. Debug stays configured for the Android emulator URL.

## Build APKs

Run `gradlew.bat assembleDebug assembleRelease` in Android Studio or from the project root. Outputs are under `app/build/outputs/apk/{debug,release}/`. Release is coursework-signed with the debug keystore.

## Demo walkthrough

1. As `requester1`, submit two jobs with PDFs, edit one while pending, and cancel the other.
2. As `operator1`, confirm the cancelled job is in History, open the active job PDF, and move it Pending, then In Progress, then Ready.
3. Sign in again as `requester1` and confirm the remaining job is Ready.
