# Reference prayer timetables

Test data only; nothing here ships. Each `.tsv` file has a first line of latitude, longitude, time zone, method and Asr convention, then one line per date: Fajr, Dhuhr, Asr, Maghrib, Isha in local time.

Taken from `Shared/Times` of https://github.com/batoulapps/adhan-kotlin at commit `1efb865`, read on 2026-12-29, and converted to this layout (times in 24 hours, sunrise left out). That repository is MIT; its licence is in `LICENSE-adhan.txt`. The source named there for each table is below. **Those pages were not read for this repository**, so the figures are the library authors' transcription of them, and their own terms are unchecked.

| File | Source named by the library | Kind | Rows |
| --- | --- | --- | --- |
| Dubai | https://www.awqaf.gov.ae/prayer-times | official, 2026 | 150 |
| Singapore | http://www.muis.gov.sg | official, 2020 | 366 |
| Makkah | http://www.ummulqura.org.sa/Index.aspx | official, 2016 | 12 |
| Doha | http://www.islam.gov.qa/ | official, 2016 | 12 |
| London | http://www.moonsighting.com/pray.php | the method's publisher, 2016 | 12 |
| Ankara | https://www.yenisafak.com/en/ankara-prayer-times-01.01.2019 | newspaper, 2019 | 24 |
| KuwaitCity | https://itunes.apple.com/us/app/kuwait-prayer-times/id723108544 | phone app, 2016 | 12 |
