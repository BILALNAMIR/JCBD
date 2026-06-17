# JCBD

## Busqueda de equipos de futbol catalanes

Se ha anadido un CLI para buscar clubes en las clasificaciones oficiales de la FCF
(Lliga Elit, Primera Catalana, Segona Catalana y Tercera Catalana) y, si se desea,
extraer datos adicionales de la ficha del equipo.

### Ejemplos

```bash
cd sports_maven2/sports
mvn -q exec:java -Dexec.mainClass=dam.m6.uf2.FootballClubSearchCli -Dexec.args="--query gava --category segona-catalana --include-details"
```

```bash
cd sports_maven2/sports
mvn -q exec:java -Dexec.mainClass=dam.m6.uf2.FootballClubSearchCli -Dexec.args="--category tercera-catalana --group 10 --limit 5 --format json"
```

### Opciones principales

- `--query <texto>`: filtra por nombre del club.
- `--category <slug>`: `lliga-elit`, `primera-catalana`, `segona-catalana`, `tercera-catalana`.
- `--group <n>`: limita la busqueda a un grupo concreto.
- `--include-details`: extrae campo y horarios desde la ficha del club.
- `--format json`: devuelve salida JSON.
