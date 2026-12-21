# FilmDex - Backend API

Backend REST e GraphQL per **FilmDex**, applicazione per scoprire e catalogare film, tracciare lo stato di visione (`WatchProgress`), gestire liste personali (`UserList`) e collezioni editoriali curate (`EditorialCollection`), con integrazione di servizi esterni per metadati, valutazioni critiche, immagini ed email.

## Stack Tecnologico

- **Linguaggio:** Java 21
- **Framework:** Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Spring Validation, Spring Security, Spring GraphQL)
- **Database:** PostgreSQL
- **Build tool:** Maven
- **Autenticazione:** JWT stateless (JJWT 0.13.0, HMAC-SHA256, scadenza 24h) + password hashing BCrypt (cost 12)
- **Integrazioni esterne:**
  - **TMDB API** (ricerca live, metadati film, trailer, disponibilità streaming via Unirest)
  - **OMDb API** (IMDb rating e Metascore via Unirest)
  - **Cloudinary** (upload avatar e copertine con validazione lato server e resize on-the-fly)
  - **Mailgun** (notifiche email alla registrazione e al cambio password via Unirest)

## Modello Dati

Il dominio è modellato con **9 entità JPA** mappate su **12 tabelle PostgreSQL** (tutte le relazioni sono unidirezionali, con `FetchType.LAZY` sulle collezioni `@ManyToMany` e pulizia referenziale gestita esplicitamente via `@Transactional` nei Service).

### Entità e tabelle

- `User` (`users`): profilo utente, ruolo (`USER`, `CURATOR`, `ADMIN`), paese di riferimento per lo streaming (`preferredCountry`), provider sottoscritti (`user_providers`)
- `Movie` (`movies`): metadati film, `tmdbId`, `imdbRating`, `metascore`, `criticScore` calcolato, generi (`movie_genres`)
- `Genre` (`genres`): generi cinematografici
- `StreamingProvider` (`streaming_providers`): piattaforme di streaming/noleggio/acquisto
- `MovieAvailability` (`movie_availabilities`): disponibilità per film, provider, paese e tipo (`FLATRATE`, `RENT`, `BUY`)
- `WatchProgress` (`watch_progress`): stato di visione per utente e film (`PLAN_TO_WATCH`, `COMPLETED`)
- `FilmList` (`film_lists`): superclasse astratta per le liste di film (`film_list_movies`)
- `UserList` (`user_lists`): sottoclasse per liste personali e `Watchlist` predefinita
- `EditorialCollection` (`editorial_collections`): sottoclasse per collezioni curate con tema, stato `featured` e copertina

### Ereditarietà `JOINED`

`FilmList` utilizza `@Inheritance(strategy = InheritanceType.JOINED)` con `@DiscriminatorColumn(name = "list_type")`:

- `film_lists` contiene i campi comuni (`id`, `title`, `created_at`, `user_id`, `list_type`) e la tabella di join `film_list_movies` verso `movies`.
- `user_lists` (`list_type = "user_list"`) aggiunge `default_watchlist` e `personal_notes`.
- `editorial_collections` (`list_type = "editorial_collection"`) aggiunge `description`, `theme_category`, `cover_image_url` e `featured`.

## Ruoli e Permessi

| Area / Azione | `USER` | `CURATOR` | `ADMIN` |
| :--- | :---: | :---: | :---: |
| Registrazione e Login (`/auth/**`) | Pubblico | Pubblico | Pubblico |
| Profilo personale (`/users/me/**`, avatar, password, provider) | Proprio | Proprio | Proprio |
| Discovery film (`/movies`, `/movies/{id}`, `/genres`, `/providers`) | Sì | Sì | Sì |
| Ricerca live TMDB (`GET /movies/search/tmdb`) | Sì | Sì | Sì |
| Import film on-demand (`POST /movies/import/{tmdbId}`) | Sì | Sì | Sì |
| Refresh dati esterni film (`POST /movies/{movieId}/sync`) | No | Sì | Sì |
| WatchProgress (`/progress/**`) e statistiche personali (`/stats/me`) | Proprio | Proprio | Proprio |
| Liste personali (`/lists/**`) | Proprie | Proprie | Proprie |
| Lettura collezioni editoriali (`/collections/**`) | Sì | Sì | Sì |
| CRUD collezioni editoriali e upload copertina (`/collections/**`) | No | Solo proprie | Tutte |
| Gestione utenti (`/users`, ruolo, eliminazione) | No | No | Sì |
| Eliminazione film (`DELETE /movies/{movieId}`) e `/admin/stats` | No | No | Sì |
| Query GraphQL (`POST /graphql`, `myWatchProgress` solo proprio) | Sì | Sì | Sì |

## Panoramica API

- **REST (43 endpoint):**
  - `/auth`: registrazione e login
  - `/users`: profilo personale, abbonamenti provider, upload avatar, cambio password, amministrazione utenti
  - `/movies`, `/genres`, `/providers`: ricerca live TMDB, import on-demand, sync, discovery multi-filtro paginata, dettaglio film
  - `/progress`: gestione stato visione per `movieId` o `tmdbId`
  - `/lists`: CRUD liste personali e gestione film al loro interno
  - `/collections`: CRUD collezioni editoriali, copertina Cloudinary, gestione film e statistiche collezione
  - `/stats/me`, `/admin/stats`: aggregazioni JPQL personali e globali
- **GraphQL (`POST /graphql`, autenticato con Bearer JWT):**
  - `movies(page, size, sortBy)`: catalogo paginato e ordinabile con risoluzione di `genres` e `availabilities`
  - `movieById(id)`: dettaglio completo di un film
  - `editorialCollections(page, size)`: collezioni editoriali paginate con i relativi film
  - `myWatchProgress`: avanzamento visione dell'utente autenticato

## Configurazione Ambiente

1. Crea un database PostgreSQL locale (es. `filmdex`).
2. Crea un file `env.properties` nella root del progetto (allo stesso livello di `pom.xml`) copiando la struttura di `env.properties.example` e inserendo le tue credenziali e API key:

```properties
SERVER_PORT=3001
PG_DB_NAME=nome_db
PG_USERNAME=postgres
PG_PASSWORD=tua_password
JWT_SECRET=chiave_segreta_casuale_almeno_32_caratteri_256_bit_sicura
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000
CLOUDINARY_NAME=your_cloud_name
CLOUDINARY_KEY=your_api_key
CLOUDINARY_SECRET=your_api_secret
MAILGUN_DOMAIN=sandboxXXXX.mailgun.org
MAILGUN_API_KEY=your_mailgun_key
MAILGUN_SENDER=Mailgun Sandbox <postmaster@sandboxXXXX.mailgun.org>
TMDB_API_TOKEN=your_tmdb_bearer_token
OMDB_API_KEY=your_omdb_api_key
```

> `env.properties` è escluso da Git tramite `.gitignore` e non va mai committato. `JWT_SECRET` deve essere lunga almeno 32 caratteri (256 bit per HS256).

## Avvio Applicazione e Dati Iniziali (`DataSeeder`)

Avvia `FilmdexApplication` direttamente dal tuo IDE (es. IntelliJ IDEA), oppure da terminale nella root del progetto (`filmdex/`):

```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows
.\mvnw.cmd spring-boot:run
```

Il server risponde di default su `http://localhost:3001`.

Al primo avvio su database vuoto, `DataSeeder` popola automaticamente:
- **3 account demo locali** (ciascuno con la propria `Watchlist` predefinita):
  - **USER:** `user@demo.it` / `DemoUser1!`
  - **CURATOR:** `curator@demo.it` / `DemoCurator1!`
  - **ADMIN:** `admin@demo.it` / `DemoAdmin1!`
- **9 film iniziali** importati da TMDB e OMDb con generi e disponibilità streaming.
- **3 collezioni editoriali** create dall'account `CURATOR` (*Storie di Pista & Motorsport*, *Avventura & Sopravvivenza*, *Operazioni Speciali*).

## Test con Postman

La collection completa (schema Postman v2.1, **9 cartelle**, **49 richieste**: 43 endpoint REST con 3 login demo separati, più 4 query GraphQL) si trova in:

```text
postman/filmdex.postman_collection.json
```

### Procedura rapida

1. Importa `postman/filmdex.postman_collection.json` in Postman.
2. Verifica nella tab **Variables** della collection che `baseUrl` sia `http://localhost:3001`.
3. Esegui le richieste di login nella cartella `01 - Auth` (`Login USER`, `Login CURATOR`, `Login ADMIN`) e incolla i rispettivi `accessToken` nelle variabili secret `userToken`, `curatorToken` e `adminToken` (l'autenticazione Bearer è ereditata automaticamente dalle cartelle).
4. Per gli endpoint con ID dinamici, inserisci nella tab **Variables** gli **UUID interni del database** (campo `id` nelle risposte JSON, **non** il `tmdbId` numerico di TMDB):
   - `movieId`: campo `id` restituito da `Discover Movies` (`GET /movies`) o `Import Movie by TMDB ID` (`POST /movies/import/{tmdbId}`)
   - `genreId`: campo `id` restituito da `Get All Genres` (`GET /genres`)
   - `providerId`: campo `id` restituito da `Get All Providers` (`GET /providers`)
   - `listId`: campo `id` restituito da `Get My Lists` (`GET /lists`) o `Create User List` (`POST /lists`)
   - `collectionId`: campo `id` restituito da `Get All Collections` (`GET /collections`) o `Create Editorial Collection` (`POST /collections`)
   - `userId`: campo `id` restituito da `Get All Users` (`GET /users`, con `adminToken`) o dalla risposta di `Register` (`POST /auth/register`)
5. Per `Upload My Avatar` (`02 - Users & Profile`) e `Upload Collection Cover` (`06 - Editorial Collections`), seleziona un file immagine locale (`JPEG`, `PNG` o `WEBP`, max 5 MB) nel campo `form-data`.

## Attribuzioni API Esterne

- **TMDB & JustWatch:** This product uses the TMDB API but is not endorsed or certified by TMDB. I dati sulla disponibilità streaming per paese e piattaforma sono forniti da JustWatch tramite le API TMDB.
- **OMDb:** I dati di valutazione (IMDb rating e Metascore) sono ottenuti tramite [OMDb API](https://www.omdbapi.com/), distribuiti sotto licenza **CC BY-NC 4.0**.
