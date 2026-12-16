# Security-checklist voor de deploy

Deze lijst gebruiken we bij stap 10 (Docker/Coolify). Pas live gaan als alles afgevinkt is.

## Achtergrond: waarom sessie-cookie + CSRF (en niet JWT)

- Vue en Spring draaien op hetzelfde domein (`dedycker.dev`). Voor die situatie is een
  **sessie-cookie (`HttpOnly`) + CSRF-token** het aanbevolen model (OWASP, Spring docs).
- **Sessie-cookie:** de server bewaart wie je bent. De browser stuurt de cookie automatisch mee.
  JavaScript kan hem niet lezen (`HttpOnly`), dus XSS kan hem niet stelen.
- **CSRF-token:** omdat de cookie automatisch meegaat, kan een andere site (`evil.com`) requests
  "als jou" laten versturen. Het token zit in een header (`X-CSRF-TOKEN`), en een andere site
  kan het niet kennen (Same-Origin Policy) of meesturen. Zonder geldig token → **403**.
- **JWT in `localStorage`** heeft geen CSRF-probleem, maar XSS kan het token wél stelen, en het
  blijft geldig tot het verloopt. Uitloggen of intrekken is lastig.

## Checklist

### Verplicht vóór livegang

- [ ] **HTTPS overal.** Coolify + Let's Encrypt. HTTP doorsturen naar HTTPS.
      Zonder HTTPS kan iemand op hetzelfde netwerk de sessie-cookie onderscheppen.
- [ ] **Cookie-vlaggen** in `application.properties` (of via env vars in het prod-profiel):
      ```properties
      server.servlet.session.cookie.secure=true
      server.servlet.session.cookie.http-only=true
      server.servlet.session.cookie.same-site=lax
      ```
      - `Secure`: de cookie gaat alleen over HTTPS.
      - `SameSite=Lax`: de browser stuurt de cookie niet mee bij een POST vanaf een andere site
        (tweede verdedigingslaag bovenop CSRF).
- [ ] **Juiste client-IP en schema achter de proxy** (Traefik in Coolify):
      `server.forward-headers-strategy=framework`. Zo weet Spring dat het request via HTTPS
      binnenkwam, en zijn redirects en links (magic link!) correct.
- [ ] **Sterk admin-wachtwoord** via de env var `ADMIN_PASSWORD` (lang, willekeurig, in een
      password manager). Ook `ADMIN_EMAIL` zetten. **Nooit** de default `admin` in productie.
      Idealiter laat de app weigeren te starten met het default-wachtwoord.
- [ ] **Geheimen alleen in Coolify-env vars**, nooit in git: DB-wachtwoord, admin-wachtwoord,
      SMTP-wachtwoord en later de AI API-key.
- [ ] **Sessie-timeout** bewust kiezen, bv. `server.servlet.session.timeout=8h`.

### Brute force en misbruik

- [ ] **Rate limiting op `/api/auth/login`** (en later op het aanvragen van magic links).
      Opties:
      - Traefik-middleware `rateLimit` in Coolify (bv. 5 requests/minuut per IP op `/api/auth/*`).
      - Of in de app: een teller per IP/e-mail met tijdelijke blokkering (bv. Bucket4j).
- [ ] **Magic-link-aanvragen beperken**: max. een paar per e-mail per uur. Altijd hetzelfde
      antwoord geven, of het e-mailadres nu bestaat of niet (geen user enumeration).
- [ ] **Magic-link-tokens**: alleen de hash opslaan (SHA-256), 15 minuten geldig, eenmalig
      bruikbaar. Het token nooit loggen in productie (de logging-sender uit 5B vervangen door e-mail).
- [ ] **Uploadlimieten** blijven op 20MB (`spring.servlet.multipart.*`). Alleen png/jpeg/webp
      (zit al in `DesignManagement`).
- [ ] Optioneel: **fail2ban / Coolify-logs** in het oog houden op veel 401's van hetzelfde IP.

### XSS (want XSS verslaat CSRF-bescherming)

- [ ] **In Vue nooit `v-html`** gebruiken met tekst van klanten (comments!). `{{ }}` escapet
      automatisch.
- [ ] **Security-headers** meesturen (Spring Security zet er al een paar, dus nakijken):
      - `Content-Security-Policy` (bv. `default-src 'self'; img-src 'self' data:; ...`)
      - `X-Content-Type-Options: nosniff` (Spring standaard aan)
      - `Referrer-Policy: same-origin`
      - `Strict-Transport-Security` (HSTS; Spring zet dit alleen over HTTPS)
- [ ] **Geüploade afbeeldingen** serveren met de juiste `Content-Type` (al zo) en
      `X-Content-Type-Options: nosniff`, zodat een "afbeelding" nooit als HTML wordt uitgevoerd.
- [ ] **npm-dependencies** up-to-date houden (`npm audit`).

### Bekende nuances (bewust aanvaard of later)

- [ ] **CSRF-token wordt na het inloggen niet vernieuwd** (onze eigen login-endpoint, in
      tegenstelling tot Springs `formLogin`). Klein risico. Eventueel toevoegen: na het inloggen
      een nieuw token genereren (`CsrfTokenRepository.saveToken(null, ...)` + nieuw token).
- [ ] **Sessies in het geheugen**: na een herstart of deploy moet iedereen opnieuw inloggen.
      Bij meerdere instanties → Spring Session JDBC (sessies in Postgres).
- [ ] **Postgres** niet publiek openzetten: alleen bereikbaar binnen het Docker-netwerk.
- [ ] **Backups** van Postgres én van de uploads-map (`STORAGE_ROOT`, als Docker-volume).
- [ ] **Actuator** (als we het toevoegen): alleen `health` publiek, de rest dicht.

## Snelle test na deploy

```text
curl -I http://dedycker.dev                → redirect naar https
GET  /api/projects (zonder login)          → 401
POST /api/auth/login zonder CSRF-header    → 403
Inloggen in de browser → DevTools → Application → Cookies:
     JSESSIONID heeft HttpOnly ✔, Secure ✔, SameSite=Lax ✔
6x fout wachtwoord na elkaar               → geblokkeerd (429)
Response-headers bekijken                  → CSP, HSTS, nosniff aanwezig
```
