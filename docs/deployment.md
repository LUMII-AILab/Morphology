# Bibliotēkas laidiena sagatavošana

Paredzēts reizi ceturksnī pēc tezaurs.lv ceturkšņa laidiena datu iesaldēšanas sapakot arī Maven Central (https://central.sonatype.com/artifact/lv.ailab.morphology/morphology ) šīs pakas atjauninātu versiju

Versiju numura principi, t.i., ko nozīmē versija `3.202601.0`?
1. pozīcija mainās pie atpakaļnesavietojamām izmaiņām, pāreja no `2` uz `3` notika 2026. gada beigās sakarā ar vairākām būtiskām tagseta izmainām (neoficiālā tagseta versija ir "Tagsets 2027").
2. pozīcija atbilst tēzaura versijai, sastāvot no gada (četri cipari) un ceturkšņa numura (divi cipari pieraduma un uzskatāmības dēļ), piemēram, `202701`
3. pozīcija ir `0` versijām, ko izraisa jaunas tēzaura versijas iznākšana, un `1`, `2`, `3` utt. papildinājumiem starp tēzaura versijām, kas nebojā atpakaļsaviejamību.


## Nepieciešamie datu avoti:

Jaunākie dati no tēzaura – ir pateikts, ka darbaversijas dati ir gatavi ņemšanai, un ir piekļuve (ssh + VPN) darbaversijas datu bāzei.

Jaunākie Treebank dati (https://github.com/LUMII-AILab/Treebank) – atkarībā no situācijas un vienošanās šos datus parasti atjauno vai nu uz Treebank versiju vai uz kādām fundamentālām izmaiņām, piemēram, tagsetā, nevis uz morforīku laidienu.


## Vārdnīcas datu atjaunināšana

Vajag rīku https://github.com/LUMII-AILab/TezaursMorphoDump , kuram `db_config.py` jānorāda strādājoša piekļuve tēzaura darba versijas Postgresql datubāzei:
- Komanda `python -m tezaurs_dump release` vai `python -m tezaurs_dump Latvian release` sagatavos `tezaurs_lexemes.jsonl`.
- Komanda `python -m tezaurs_dump Latgalian release` sagtavps `tezaurs_latgalian.jsonl`.
- Abus šos failus jāieliek morfoloģijas pakā zem `src/main/resources/`.
Šīs komandas sagatavo nomarķēs leksikonus kā Tēzaura versijas. Ja nepieciešams izveidot SNAPSHOT versiju ar leksikonu no starpversiju datubāzes satura, jālieto attiecīgās komandas bez parametra `release`, lai birka leksikona pirmajā rindā neradītu maldīgu iespaidu par būšanu taisītam no stabilās Tēzaura versijas (dokumenta rakstīšanas brīdī Tēzaura datubāze pati nesatur informāciju par to, vai ir stabilā versija vai nav, starpversijas metadatos satur vienkārši nākamās versijas birku, tāpēc šī nianse jāšķir eksporta laikā).

Vajadzētu arī atjaunināt `Statistics.xml` failu. To no vārdnīcas un korpusa datiem (kuru atjaunināšana ir zemāk) uzģenerē skripts `CorpusProcessing.java`, tas to uzģenerēs zem projekta pamatmapes, lai to atjauninātu, tas arī jāieliek zem `src/main/resources/`


## Korpusa datu atjaunināšana (ja ir bijusi jauna koku korpusa versija)

Vajag skriptus no https://github.com/LUMII-AILab/TreebankTools un strādājošu Perl vidi.

Uz Linux:
	```
		sudo apt-get install libxml-libxslt-perl
	```
Uz OS X:
	```
		curl -L https://install.perlbrew.pl | bash   
		source ~/perl5/perlbrew/etc/bashrc
		perlbrew install perl-5.16.0   
		perlbrew switch perl-5.16.0
		sudo cpan -i XML::LibXSLT
	```
Citiem _TreebankTools_ skriptiem var vajadzēt arī `sudo cpan -i XML::Simple`, bet failu savienotājs, ko lieto `preparePOSTagData.sh`, tos šobrīd nesauc.

Palaižam `TreebankTools/Scripts/preparePOSTagData.sh`, kam vajadzētu sakopēt jaunākos datus zem `../morphology/src/main/resources/`


## Versijas atjaunināšana

Izlaiž testus un paskatās vai `MorphoEvaluate` rezultātos nav būtisku procentu kritumu un rupju kļūdu:
- TagSetTest
- MorphologyTest
- LatgalianTest
- MorphoEvaluate
- CacheTest
- ConcurrencyTest

`pom.xml` jāatjaunina laidiena versija, un ar `mvn clean deploy` tas varētu nonākt maven central, ja ir šādi priekšnosacījumi.
- Pareizi piekļuves parametri `~/.m2/settings.xml`:
	- https://central.sonatype.com/ profila sadaļā "View user tokens" poga "Generate Token" iedos XMLu,
	- XMLā `${server}` aizstāj ar `central`
	- attiecīgo XML ieliek `settings.xml` tā, lai sanāk
	 `<settings><servers><server><id>central</id><username>???</username><password>???</password></server></servers></settings>`
- Nopublicēta `gpg` atslēga pakas parakstīšanai:
	- ar komandu `gpg --list-keys` var dabūt visu jau saģenerēto `gpg` atslēgu sarakstu
	- ar komandu `gpg --keyserver keys.openpgp.org --send-keys XXX` nopublisko atslēgu XXX lietošanai pakas parakstīšanai
	- vairāk info https://central.sonatype.org/publish/requirements/gpg/


## Nākamie soļi pēc morfoloģijas versijas atjaunināšanas

**ParRuna-morphotranscriber** (https://github.com/LUMII-AILab/ParRuna-morphotranscriber) versijas publicēšana
- Jāatjaunina `pom.xml` atkarības (2. un 3. versijas pozīcija veidojas pēc tiem pašiem principiem kā Morphology)
- Kādi testi? TODO: atjaunot šo sadaļu, kad būs zināmas nianses
- Uz Maven Central bez atkarībām publicēšana ir `mvn clean deploy`

**Webservices** (https://github.com/LUMII-AILab/Webservices) versijas publicēšana
- Jāatjaunina `pom.xml` atkarības (2. un 3. versijas pozīcija veidojas pēc tiem pašiem principiem kā Morphology)
- Jāizlaiž tests `TezaursInflectResourceTest`
- Uz Maven Central bez atkarībām publicēšana ir `mvn clean deploy`
- Uz `api.tezaurs.lv` kopē `mvn clean install -P with-dep` rezultātu
- `sudo service tezaurs-api restart`
