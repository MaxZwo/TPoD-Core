# TPoD-Core

[Absprachen und Updateablauf für neue Chats und Entwickler](AGENTS.md)

Hauptserver-Plugin von MaxZwo mit integrierten Discord-Funktionen. Das SMP-Plugin wird separat gepflegt.

[Releases](https://github.com/MaxZwo/TPoD-Core/releases) · [GitHub Actions](https://github.com/MaxZwo/TPoD-Core/actions) · [Änderungen](CHANGELOG.md)

## Build und Veröffentlichung

GitHub Actions kompiliert mit JDK 26 für Java 25 und Paper 26.3. Gradle baut alle Plugin-Klassen aus den Quellen dieses Commits. Eine ältere Plugin-JAR ist nicht erforderlich.

- `src/main/java` enthält direkt gepflegten Java-Code.
- `src/legacy/java` enthält 769 rekonstruierte Klassen als Java mit ASM-Anweisungen. Der einmalige [Abgleich der Anweisungen](https://github.com/MaxZwo/TPoD-Core/actions/runs/51960668947) erfolgte beim Import. Die Klassen werden bei jedem Build neu erzeugt.
- `recovered/` dient als lesbare Referenz. Die dekompilierten Entwürfe können Fehler enthalten und werden nicht kompiliert. Beim Übertragen einer Klasse nach `src/main/java` die passenden Gen-Dateien einschließlich innerer Klassen entfernen.
- Gradle baut das eingebettete UserShop-Modul separat und bezieht SQLite JDBC über Maven Central.

Für eine neue Version die Änderungen mit dem passenden Abschnitt in CHANGELOG.md und der neuen Version in plugin.yml gemeinsam auf main übernehmen. Bei Packänderungen ZIP und pack.properties zusammen aktualisieren. Die Veröffentlichung erfolgt nach erfolgreichem Build. Vorhandene Releases werden nicht ersetzt.

Keine Serverdaten, Bot-Tokens oder produktiven Konfigurationsdateien einchecken.
