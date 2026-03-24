![img.png](img.png)
# Starten des Programms
Nach dem Ausführen der Main-Methode wird eine Datenbankverbindung hergestellt, der HL7-Server gestartet und die GUI öffnet sich. Um sich einzuloggen, muss ein Benutzername und ein Passwort eingegeben werden. Hierfür können folgende Daten verwendet werden:
- User-ID: 101040
- Passwort: 1

# Versenden von Nachrichten
Um eine Nachricht an einen anderen Server zu schicken, muss eine Zieladresse und ein Port eingegeben, sowie der zu verschickende Patient ausgewählt werden. Bei der Zieladresse handelt es sich um die IP-Adresse des Empfängers und beim Port muss der Port des Empfängerservers eingegeben werden.  
Um eine Nachricht zu empfangen, müssen beim Sender die rechts angegeben Serverdetails genutzt werden.

# Weitere Hinweise
- Als Datenbank wird pmiw24ops_v02 verwendet und nicht pmiw24ops_v01.
- Die Situation einer Notfallaufnahme ist insofern abgedeckt, als dass alle Werte außer die Patienten ID Null sein dürfen.

# Alerts:
Nicht alle möglichen Situationen wurden mit Alerts als Warnung bei z. B. falscher Datentypeingabe abgedeckt. Repräsentativ stehen dafür jedoch folgende Situationen:
    - Fall soll in "Pat.-Auswahl" erstellt werden und es wurde kein Patient in der ComboBox ausgewählt
    - Eine Operation soll storniert werden, die bereits storniert ist.
    - Ein Patient soll storniert werden und der User wird aufgefordert, die Stornierung zu bestätigen, da dies auch alle zu dem     
      Patienten gehörigen Datenbankeinträge storniert.
    - HL7 Nachricht konnte nicht gesendet werden.