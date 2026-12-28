# Overhead HUD: testaajan ohje

In English: [GUIDE.md](GUIDE.md)

Tämä ohje on testaajille, jotka käynnistävät pluginin lähdekoodista. Kyseessä on testiversio 0.9.4, tekijä Taku-30, eikä RuneLite ole tarkastanut sitä. Se käynnistyy omassa RuneLiten kehitysversiossa eikä muuta tavallista RuneLiteäsi.

## 1. Asenna kerran

1. Asenna IntelliJ IDEA (ilmainen Community-versio riittää): https://www.jetbrains.com/idea/download
2. Asenna Java 11 (Eclipse Temurin): https://adoptium.net/temurin/releases/?version=11
   Voit myös antaa IntelliJ:n ladata sen kohdassa 2.4.

## 2. Avaa projekti

1. Pura zip tavalliseen kansioon, esimerkiksi `Documents\overhead-hud`.
2. IntelliJ: **File > Open** ja valitse kansio, jossa `build.gradle` on.
3. Hyväksy **Trust Project** ja odota, että Gradle lataa RuneLiten. Ensimmäinen kerta kestää pisimpään.
4. Jos Java-versiosta valitetaan: **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JVM** ja valitse 11.

## 3. Käynnistä

- Paina IntelliJ:n oikean reunan norsukuvaketta (Gradle), avaa **Tasks > application** ja kaksoisnapsauta **run**.
- Tai kirjoita IntelliJ:n terminaaliin projektin kansiossa: `.\gradlew.bat run` (Windows) tai `./gradlew run` (Mac ja Linux).

RuneLite aukeaa kehitystilassa. Avaa asetukset jakoavaimesta, hae **Overhead HUD** ja varmista, että se on päällä.

## 4. Kirjaudu

**Jagex-tili:** avaa RuneLiten sivupaneeli, paina Jagex-kirjautumisen kuvaketta ja valitse **Add Jagex Account**. Valitse hahmo ja paina **Play Now**.

Jos sitä ei näy, RuneLiten vanhempi tapa on tämä:

1. Avaa Käynnistä-valikosta **RuneLite (configure)**.
2. Kirjoita kohtaan **Client arguments**: `--insecure-write-credentials` ja tallenna.
3. Käynnistä RuneLite kerran Jagex Launcherista. Se luo tiedoston `.runelite/credentials.properties`.
4. Sulje RuneLite ja käynnistä plugin uudelleen kohdan 3 tavalla.

> **Tilisi turvallisuus:** tuolla tiedostolla pääsee tilillesi ilman salasanaa. Älä jaa sitä kenellekään, ei edes pluginin tekijälle, äläkä lisää sitä GitHubiin. Poista se ja kohdan 2 argumentti, kun et enää testaa.

## 5. Testaa

Kaikkea ei tarvitse käydä läpi. Kymmenen ensimmäistä riviä kertovat jo paljon.

Ota testin ajaksi pois **All Overhead Prayers**, **PlatyPlates** ja muut pluginit, jotka piirtävät samoja asioita hahmon päälle.

Aloita heikosta vihollisesta, esimerkiksi kanasta tai lehmästä.

| Testi | Pitäisi näkyä |
|---|---|
| Seiso paikallasi ilman prayeria | Ei mitään |
| Laita Protect from Melee päälle | Prayer-palkki ja kuvake |
| Visibility: "Prayer bar" = In combat ja "Prayer icons" = In combat | Prayer-palkki ja kuvake katoavat taistelun ulkopuolella |
| Visibility: HP, Prayer ja Spec = Always, Attack timer ja style = In combat | Palkit näkyvät aina, laatikot vain taistelussa |
| "HP bar" = Combat or not full, HP vajaa taistelun jälkeen | Palkki näkyy, kunnes HP on täynnä |
| "Attack timer" ja "Attack style" = Never | Laatikot eivät näy taistelussakaan |
| Hyökkää 4 tickin aseella | Vihreä 1 iskulla, sitten 4, 3, 2 ja taas vihreä 1 |
| Vaihda ranged-tyyli rapidiin | Laskuri lyhenee yhdellä |
| Syö ruokaa kesken laskurin | Laskuriin tulee 3 tickiä lisää (karambwan 2) |
| Syö samalla tickillä ruoka ja karambwan (members) | Laskuriin tulee 5 tickiä lisää |
| Vie hiiri ruoan päälle, HP vajaa | HP-palkissa haalean vihreä osa näyttää parannuksen |
| Sama, kun ruoka parantaa yli | Osa on vaalea |
| Vie hiiri prayer potionin tai super restoren päälle (members) | Prayer-palkissa näkyy palautuva määrä |
| Vie hiiri Surge potionin päälle (members) | Spec-palkissa näkyy 25 % lisää |
| Frame: "Corner rounding" 8, "Border thickness" 0 ja 3 | Palkit pyöristyvät yhtenä kokonaisuutena, reuna katoaa ja paksunee |
| Frame: "Border thickness" 0, "Line between bars" 1-3 | Reunaa ei ole, mutta palkkien välissä on viiva |
| Juokse taistelun ulkopuolella | Stamina-palkki tulee näkyviin ja katoaa noin 2 s pysähtymisen jälkeen |
| Visibility: "Stamina in combat" = Always, paina juoksunappia | Palkin väri vaihtuu |
| Visibility: "Stamina in combat" = When run is on | Palkki näkyy vain, kun juoksu on päällä |
| Vie hiiri energy tai stamina potionin päälle palkin näkyessä | Palautuva määrä näkyy, vaalea jos yli |
| Bar order: vaihda Bar 1-4 paikkoja, yksi None | Järjestys vaihtuu, None jättää palkin pois |
| Attack timer: "Distance from bars" 0 | Laatikko liittyy palkkeihin yhdellä yhteisellä reunalla |
| Vaihda hyökkäystyyliä taistelusta | Ikoni tai teksti vaihtuu (Stab, Slash, Crush, Magic) |
| Vaihda ranged-asetta, "Display" = Icon | Heittoase: dart (Light), jousi: nuolet (Standard), varsijousi: vasamat (Heavy) |
| Vaihda ajastimen "Number size", "Match bar height" päällä | Numero muuttuu, laatikko ei |
| Vihollinen lyö sinua kesken laskurin | Laskuri ei ala alusta |
| Vaihda asetta | Spec-palkin jako ja määrä muuttuvat |
| Lyö vihollista | Vihollisen HP laskee ja väri liukuu |
| Kokeile kaikki viisi tekstikokoa | Teksti on terävä ja palkin keskellä; liian iso teksti pienenee itse |
| "Prayer text" = Both, prayer päällä | Pisteet vasemmalla, aika oikealla |
| "Other prayers side" ja "stacking" | Protect pysyy keskellä, muut siirtyvät valitulle puolelle |
| Stretched Mode päällä, "Counter Stretched Mode" päälle ja pois | Palkit pienenevät ja suurenevat |
| Seiso aivan vihollisen vieressä, "Overlap" = Avoid | Vihollisen palkki nousee omien palkkiesi yläpuolelle |
| Sama, "Overlap" = Enemy on top ja Enemy behind | Vihollisen palkki piirtyy omien päälle tai taakse |
| Enemy bar: "Same as" = HP | Koko, tekstikoko ja värit ovat samat kuin omassa HP-palkissa |
| "Same as" = Prayer, Special attack tai Stamina | Koko ja tekstikoko vaihtuvat, värit pysyvät vihollispalkin omina |
| Spec-ase kädessä pankissa (members) | Jako ja speccien määrä vastaavat asetta |
| Muuta palkkien korkeutta, "Match bar height" päällä | Ajastin on yhtä korkea kuin palkit yhteensä |
| Laita mikä tahansa prayer päälle, "Show prayers" = All | Kuvake on HP-palkin yläpuolella |
| Juokse True Tile Movement päällä, "Follow" = Automatic | Palkit seuraavat liikkuvaa hahmoa, eivät jälkeen jäävää ääriviivaa |
| Sama, "Follow" = True tile (smooth) | Palkit liukuvat true tileltä toiselle |
| Sama, "Follow" = True tile | Palkit hyppäävät ruudusta toiseen kerran tickissä |
| Katso eri tasoisia vihollisia | Oma taso tai alle vihreä, 1-9 yli keltainen, 10 tai enemmän yli punainen |
| "Hide game health bars" päälle, lyö vihollista | Pelin vihreä-punaiset palkit katoavat kaikilta |
| Sama asetus pois, tai koko plugin pois | Pelin palkit palaavat |
| Lopeta taistelu | Palkit katoavat noin 9 s viimeisestä iskusta (4 s + piilotusviive 5 s) |

Jos pelin oma HP-palkki tai prayer-kuvake jää HUDin alle, säädä **Height offset** -asetusta.

## 6. Muutosten tekeminen

Muokkaa koodia, sulje kehitysversio ja paina `run` uudelleen. Logiikan testit ajetaan komennolla `gradlew.bat test`.

| Mitä | Missä |
|---|---|
| Speccien hinnat | `SpecCosts.java` |
| Animaatiot, jotka eivät ole iskuja | `NOT_ATTACKS`, `OverheadHudPlugin.java` |
| Loitsujen animaatiot | `SPELL_CASTS`, `OverheadHudPlugin.java` |
| Prayer-kuvakkeet | `HudPrayer.java` |
| Valikko | `OverheadHudConfig.java` |

## 7. Tunnetut puutteet

- **Attack-ajastin** päättelee iskun animaatiosta. Syömisen viive luetaan pelin "You eat" -viestistä, joten viini ja muut juotavat eivät ole mukana. Erikoistapaukset (esim. harmonised staff) puuttuvat.
- **Ruoan ja prayer-juomien esikatselu** käyttää RuneLiten omaa Item Stats -pluginia.
- **Hyökkäystyyli** tulee aseen tyypin taulukosta. Uusimmat asetyypit puuttuvat siitä, ja niille näytetään aseen paras hyökkäysbonus.
- **Staminan aika** on arvio siitä, kauanko energia riittää yhtäjaksoiseen juoksuun. Se olettaa stamina potionin vaikutuksen kestävän loppuun asti eikä huomioi ring of endurancea.
- **Surge potionin esikatselu** ei tiedä juoman viiden minuutin odotusaikaa.
- **Speccien hinnat** ovat käsin kirjoitettu lista, jota ei ole tarkistettu kokonaan. Puuttuva ase näyttää "No spec".
- **Zeal** näkyy tekstinä, koska kuvakkeen numero puuttuu. **Mystic Vigourin** numero 1423 on oletus.
- **Vihollisen HP** on arvio, koska peli lähettää vain palkin pituuden.
- **Pelin HP-palkkien piilotus** koskee kaikkia pelaajia ja vihollisia, koska peli ei anna piilottaa vain yhtä. Erikoiset palkit (esim. joidenkin raidien) jäävät näkyviin. Wildernessissä ja PvP-alueilla piilotus ei ole käytössä.

## 8. Lähetä palaute

Kopioi tämä ja täytä:

```
Versio: 0.9.4
Mitä tein:
Mitä piti tapahtua:
Mitä tapahtui:
Ase, vihollinen ja paikka:
Stretched Mode päällä (kyllä/ei):
Muut pluginit hahmon päällä:
Kuva tai video:
```

Jos plugin ei käynnisty, kopioi IntelliJ:n **Run**- tai **Build**-ikkunasta ensimmäinen virherivi ja noin 20 riviä sen jälkeen. Älä lähetä `credentials.properties`-tiedostoa.
