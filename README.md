
# VozKarte

Web aplikacija za rezervaciju i kupovinu voznih karata.

Projekat je radjen u okviru akademskog rada i strucne prakse u Schneider Electric-u. Ideja je bila da se napravi sistem koji omogucava korisnicima kupovinu karata, administratorima upravljanje rutama i linijama, a kondukterima proveru karata pomocu QR kodova.

## Koriscene tehnologije

- Java
- Spring Boot
- Spring Security
- Angular
- PostgreSQL
- JWT
- Stripe
- QR Code

## Funkcionalnosti

Korisnici mogu da se registruju, prijave, pregledaju dostupne linije i kupuju karte. Placanje je implementirano preko Stripe servisa. Nakon uspesne kupovine generise se QR kod koji korisnik moze da vidi u delu sa kupljenim kartama.

Administratori mogu da dodaju i menjaju rute i linije, upravljaju korisnicima i pregledaju kupljene karte. Prilikom dodavanja ruta i linija postoje provere koje sprecavaju nelogicne unose, dupliranje i preklapanje.

Kondukteri imaju posebnu stranicu za skeniranje QR kodova. Nakon skeniranja, podaci se salju na backend gde se proverava stanje karte. Ako je karta validna, oznacava se kao iskoriscena i ne moze ponovo da se upotrebi.

## Raspodela sedista

Jedna od bitnijih stvari u projektu je raspodela sedista po segmentima putovanja.

Na primer, ako voz ide od stanice A do E preko stanica B, C i D, putnik koji kupi kartu od B do D ne zauzima sediste na delu A-B i D-E. To omogucava da isto sediste koriste razliciti putnici na razlicitim delovima iste rute.

## Bezbednost

Za autentifikaciju i kontrolu pristupa koriste se Spring Security i JWT. Postoje razlicite korisnicke uloge (korisnik, administrator i kondukter).

Lozinke se ne cuvaju u obicnom tekstualnom formatu, a email adrese se maskiraju prilikom prikazivanja korisnicima.

## Struktura projekta

- Backend - Spring Boot aplikacija
- Frontend/voz - Angular aplikacija
