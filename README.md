# DonutHUD (Fabric, Minecraft 26.3)

Client-side mod voor DonutSMP-streamers.

## Features
- **Profit HUD**: ontvangen / betaald / verkocht / gekocht, profit per uur, sessietijd, profit-doel met balk, laatste transacties.
- **Alerts**: animatie-banner met oplopend bedrag + munten-particles + geluid. Bij een grote betaling: **zwaarden-regen** en een gekleurde **sky-boost**.
- **Sky-overlays**: Sunset, Nebula, Toxic, Ice, Blood Moon, Aurora, Starfield (scherm-overlay bovenaan, geen echte sky-vervanging).
- **Menu-kleuren**: 6 thema's + eigen RGB-kleur, optioneel over alle vanilla-menu's.
- **Mini games** (HUD-paneel): **Spin the wheel**, **Horse race**, **Raffle**. Kijkers doen mee met een keyword in je **TikTok live chat**.
- **TikTok chat-feed** in de HUD.

## Bouwen zonder iets te installeren (GitHub)
1. Maak een gratis GitHub-repo en upload de **inhoud** van deze map (inclusief de verborgen map `.github`).
2. Ga naar **Actions** -> workflow **build** -> wacht tot hij groen is.
3. Open de run -> onderaan **Artifacts** -> download `Artifacts`. De jar zonder `-sources` in de naam is de mod.
4. Zet de jar in `.minecraft/mods` samen met **Fabric Loader** en **Fabric API 26.3**. Java 25 is nodig.

Lokaal kan ook: `./gradlew build` -> jar in `build/libs/`.

## Gebruik
- **Right Shift** of `/dhud` opent het menu. Toets aanpasbaar bij Controls.
- `/dhud test`, `/dhud bigtest`, `/dhud reset`, `/dhud add <n>`, `/dhud sub <n>`
- `/dhud game wheel|race|raffle` (lobby open) -> `start` -> `stop`, `fill` (test-kijkers), `add <naam>`

## TikTok koppelen
Een mod kan TikTok niet zelf lezen, daarom is er een klein Node-script (Node 18+):
```
cd tiktok-bridge
npm install
node bridge.mjs jouw_tiktok_naam
```
Doe dit terwijl je live bent en Minecraft draait (menu -> TikTok -> Bridge: ON). De brug luistert alleen op `127.0.0.1`.
Standaard keywords: `!spin`, `!race`, `!raffle` (aanpasbaar). Het eerste keyword opent automatisch een lobby, na de lobby-tijd start het spel vanzelf.

## Let op
- De chat-patronen voor betalingen/verkopen zijn **gokjes** (`"X paid you $1K"`, `"You paid X $1K"`, `"You sold ... for $1K"`, `"You bought ... for $1K"`). Klopt een melding niet, pas de regex aan in `config/donuthud.json` (groep `amt` is verplicht, `name` optioneel).
- Alleen systeemberichten worden gelezen en patronen beginnen aan het begin van de regel, dus spelers kunnen een betaling niet faken in de publieke chat.
- `tiktok-live-connector` is **onofficieel** en gebruikt een externe signing-service. Gebruik is op eigen risico (TikTok-voorwaarden).
- Controleer of DonutSMP client-mods zoals deze toestaat.
