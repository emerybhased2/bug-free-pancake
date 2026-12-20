# mope.io archive viewer (Java)

Picks **one random 2021 capture of mope.io** from [Arquivo.pt](https://arquivo.pt) (the Portuguese web archive),
saves it under `capture/<timestamp>/` and serves it at http://localhost:8080. Assets are fetched from the
same capture on first request and cached on disk. Pure JDK 17, no dependencies.

```
mvn package
java -jar target/mopeio-archive-1.0.jar                       # random 2021 capture
java -jar target/mopeio-archive-1.0.jar --timestamp 20210114134629 --port 9000
```

2021 captures available: 01‑01, 01‑03, 01‑04, 01‑14, 03‑10, 06‑04, 06‑12.

Note: the archive only preserves the landing page and static files. The actual game needs mope.io's live
websocket servers, which aren't archived, so the game cannot be played from a capture.
