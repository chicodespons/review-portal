# Voortgang review-portal

Laatst bijgewerkt: 23 december 2026 (einde stap 6B).

## Waar we staan

| Stap | Wat | Status |
|---|---|---|
| 1 | Scaffold: Vue 3 + Spring Boot 4.2 / Java 25 / Gradle KTS | ✅ |
| 2 | Module-skelet + `ModularityTests` (Spring Modulith) | ✅ |
| 3 | `projects`-module: projecten aanmaken/opvragen | ✅ |
| 4 | Designs uploaden + `storage`-module (`FileStorage`) | ✅ |
| 5A | `security`-module: sessie-login admin, CSRF, 401/403 | ✅ |
| 5B | `clients`-module: klanten + magic-link-login (`ROLE_CLIENT`) | ✅ |
| 6A | Vue: API-helper met CSRF, auth-store, router-guards, login/verify | ✅ |
| 6B | Vue: admin-schermen projecten, klanten, design-upload met preview | ✅ |
| 6C | Vue: reviewscherm, design groot tonen, klikken = pin plaatsen | ⏭ volgende |
| 7 | `reviews`-module: design delen met klant, comments/threads op pins, events | |
| 8 | `notifications`: e-mail via events (+ echte `MagicLinkSender` met e-mail) | |
| 9 | Spring AI: feedback samenvatten / vertalen | |
| 10 | Docker + Coolify deploy (zie `docs/deploy-security-checklist.md`) | |

Tests: 15 backend-tests groen (`ModularityTests`, `ReviewApplicationTests`,
`SecurityTests`, `MagicLinkTests`, `LocalFileStorageTest`). Frontend: `npm run type-check` groen.

## Afspraken / conventies

- **Modulith-structuur (optie B):** publieke `XxxManagement`-service + records (`XxxDetails`,
  `XxxId` met `@JsonValue`) in het top-package van de module; entities, repositories,
  controllers in `internal/`. Interfaces alleen bij een echte reden (`FileStorage`,
  `MagicLinkSender`).
- Entities: zelf toegekende UUID, protected no-arg constructor, geen setters, andere
  aggregates via ID (geen `@ManyToOne` over modules heen), geen foreign keys tussen modules.
- Flyway: `V<n>__naam.sql` (dubbele underscore), toegepaste migraties nooit wijzigen.
  Volgende migratie is **V5**.
- Security: sessie-cookie + CSRF-token (header `X-CSRF-TOKEN`, op te halen via
  `GET /api/auth/csrf`). `/api/auth/**` open, `/api/**` alleen `ROLE_ADMIN`.
  Klant-endpoints komen in stap 7 (bv. `/api/client/**` met `hasRole("CLIENT")`).
- Een ingelogde klant heeft als principal-naam zijn **client-id** (UUID).
- Frontend: alle calls via `src/api/http.ts` (`api<T>()`), foutteksten via
  `src/api/errors.ts`, ingelogde gebruiker in de Pinia-store `src/stores/auth.ts`.
  Routes zijn standaard beveiligd; `meta.public` / `meta.admin`.

## Volgende stappen

1. **6C – reviewscherm (frontend):** route `/projects/:id/designs/:designId`, design groot
   tonen, klik op de afbeelding = pin op relatieve positie (x/y in % zodat het schaalt),
   pins voorlopig lokaal in state. Wordt in stap 7 aan de backend gekoppeld.
2. **7 – reviews-module (backend):** `Review` = design gedeeld met een klant; `Comment`
   met positie (x%, y%) en threads (antwoorden). Klant-endpoints die alleen gedeelde
   designs tonen. Events zoals `CommentAdded` publiceren (Spring Modulith, tabel
   `event_publication` bestaat al via V1).
3. **8 – notifications:** listener op events → e-mail. `EmailMagicLinkSender` vervangt
   `LoggingMagicLinkSender` (token **niet** via een persisted event sturen).
4. **9 – Spring AI**, **10 – deploy** (checklist afwerken).

## Verder werken op de Mac

```bash
git clone https://github.com/chicodespons/review-portal.git   # of: git pull
cd review-portal
docker compose up -d                 # Postgres 17 op poort 5432 (standaard in application.properties)
```

- **Backend:** open `backend/review` in IntelliJ (JDK 25), run `ReviewApplication`.
  Zet in de run-configuratie *Working directory* op `$MODULE_WORKING_DIR$`
  (anders komen uploads in `review-portal/data/`).
  Admin-login: `admin@dedycker.dev` / `admin` (overschrijfbaar met `ADMIN_EMAIL` /
  `ADMIN_PASSWORD`).
- **Frontend:** `cd frontend && npm install && npm run dev` → http://localhost:5173
  (Vite-proxy stuurt `/api` naar `localhost:8080`).
- **HTTP-tests:** `backend/review/http/*.http` — eerst `auth.http` stap 1 en 2.
- **Magic link testen:** klant aanmaken → op de loginpagina tab *Klant* → de link staat in
  de console van de backend.
- Een nieuwe, lege database betekent: opnieuw klanten/projecten aanmaken en designs uploaden.
- De Windows-specifieke zaken (poort 5433, `review-env.ps1`, Windows-ROOT truststore) zijn
  op de Mac **niet** nodig.
