# TPoD-Core

Hauptserver-Plugin von MaxZwo mit integrierten Discord-Funktionen. Das SMP-Plugin wird separat gepflegt.

[Releases](https://github.com/MaxZwo/TPoD-Core/releases) · [GitHub Actions](https://github.com/MaxZwo/TPoD-Core/actions) · [Änderungen](CHANGELOG.md)

## Build und Veröffentlichung

GitHub Actions verwendet JDK 26, Java-Zielversion 25 und Paper 26.3. Der überlieferte Stand enthält nur einen Teil der Quellen. Die JAR in `build-base/` liefert alle übrigen Klassen und Bibliotheken. Die archivierten Java-Dateien in `archive/` sind historische Stände, die bereits durch spätere Patches verändert worden sein können. Nur geprüfte bzw. neu bearbeitete Klassen gehören in `src/main/java/`. Ressourcen in `src/main/resources/` überschreiben gleichnamige Einträge der Basis.

Für eine neue Version die Änderungen mit dem passenden Abschnitt in CHANGELOG.md und der neuen Version in plugin.yml gemeinsam auf main übernehmen. Bei Packänderungen ZIP und pack.properties zusammen aktualisieren. Die Veröffentlichung erfolgt nach erfolgreichem Build. Vorhandene Releases werden nicht ersetzt.

Keine Serverdaten, Bot-Tokens oder produktiven Konfigurationsdateien einchecken.
