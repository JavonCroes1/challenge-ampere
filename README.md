# Ampère

Ampère is een desktopapp (JavaFX) voor een appartementencomplex. De app houdt het stroomverbruik van het gebouw in de gaten en pauzeert laadpunten als het verbruik boven een limiet komt.

## Regels

- Geen wachtwoorden in Git.
- Code staat alleen in GitHub.

## Data gebruiken in je scherm

Alle data komt uit de interface `AmpereData` (map `nl.ampere.data`). Nu zit daar `NepData` achter, later de database. Je scherm merkt daar niets van.

- **Altijd `Data.get()`, nooit `new NepData()`.** Anders werkt jouw scherm met een eigen kopie en ziet Billy niet wat Melik heeft aangepast.
  ```java
  AmpereData data = Data.get();
  ```
- **Ingelogde gebruiker:** `Sessie.getGebruiker()`. Voorlopig is dat altijd Thijs (beheerder), tot het inlogscherm af is. Wil je de bewonerskant testen, zet dan in `Sessie` tijdelijk `"jan"` (niet committen).
- **Privacy:** gebruik in een scherm altijd de `...Van(gebruiker)`-methoden, bijvoorbeeld `data.getApparatenVan(Sessie.getGebruiker())`. Een bewoner ziet dan alleen zijn eigen woning, een beheerder alles.
- `getApparaten()` en `getAfschakelingen()` zijn **ongefilterd** en alleen voor de scheduler en de seriële koppeling, **nooit in een scherm**.
- Methoden met `door` (`wijzigInstelling`, `getInstellingswijzigingen`, `getGebruikers`) zijn alleen voor een beheerder. Bij een bewoner volgt een `IllegalStateException`.
- Lijsten die je krijgt zijn kopieën: je kunt ze niet aanpassen. Pauzes en wijzigingen komen nieuwste eerst, metingen van oud naar nieuw.

### Wie gebruikt wat

| Wie | Methoden |
|---|---|
| Billy (Dashboard) | `getGebouw()`, `getLaatsteMeting()`, `getMetingen(van, tot)`, `getApparatenVan(...)`, `isGepauzeerd(...)` |
| Naoufal (Beslissingen) | `getAfschakelingenVan(...)` |
| Melik (Beheer/Instellingen) | `getGebouw()`, `wijzigInstelling(...)`, `getInstellingswijzigingen(Sessie.getGebruiker())`, `getApparatenVan(Sessie.getGebruiker())` (een beheerder krijgt daarmee alles) |
| Daniel (Inloggen) | `zoekGebruiker(...)`, `Sessie.setGebruiker(...)` |
| Daniel (Scheduler) | `getApparaten()`, `getLaatsteMeting()`, `isGepauzeerd(...)`, `startAfschakeling(...)`, `beeindigAfschakeling(...)` |

### Goed om te weten

- **Het nepverhaal eindigt altijd op "nu".** De laatste meting (18:14 in het verhaal) valt op het moment dat de app start, en alle andere tijden schuiven mee. Zet dus geen vaste tijden in je scherm: "Laatste 2 uur" is `getMetingen(nu.minusHours(2), nu)`, en de as van de grafiek volgt uit die tijden.
- **`getMetingen(van, tot)`:** `van` telt mee, `tot` niet.
- **Max. voorrang staat in minuten** (`getMaxVoorrangsduurMin()`). Het scherm toont uren, dus reken in het scherm ×60 / ÷60.
- **`wijzigInstelling`** kent `"Limiet"`, `"Weer aan onder"` en `"Max. voorrang"`. Bij een ongeldige waarde volgt een `IllegalArgumentException` met een melding die je kunt tonen (waarde 0 of lager, "weer aan onder" niet onder de limiet, of geen hele minuten).
- **Pauzeduur:** `afschakeling.getDuur()` rekent tot nu als de pauze nog loopt (`isOpen()`).

