PROJEKTBEZEICHNUNG: TrueMoorhuhn
PROJEKTZWECK: Huehner-Schiessspiel mit der Bibliothek Shapes and Sprites (SaS)
WIE IST DAS PROJEKT ZU STARTEN: Spiel uebersetzen und void main(String[] args) aufrufen,
                                dann ins Fenster klicken, damit es die Tastatur bekommt.

STEUERUNG:
  Pfeiltasten = Fadenkreuz bewegen (wird beim Gedrueckthalten schneller)
  Leertaste   = Schiessen
  R           = Nachladen (1 Sekunde)
  P           = Pause
  Enter       = Start / Neustart

SPIELREGELN:
  90 Sekunden Zeit, 8 Schuss pro Magazin.
  Grosse (nahe) Huehner = 5 Punkte, mittlere = 10, kleine (ferne) = 25.
  Ab und zu guckt ein Huhn unten aus dem Bild = 15 Punkte.
  Die Huehner werden mit der Zeit schneller.
  Am Ende zeigt die Tafel Treffer und Trefferquote.

KLASSEN:
  Spiel       Fenster, Spielschleife, Start-/Endtafel, Pause, Highscore
  Welt        Hintergrund (Himmel, Sonne mit Strahlen, ziehende Wolken, Berge mit Schnee,
              Huegel mit Baeumen und Blumen)
  Huhn        Huhn aus Formen, fliegt auf einer Wellenlinie, faellt bei Treffer
  GuckHuhn    Huhn von vorne, guckt ab und zu unten aus dem Bild
  Federn      Federn fliegen nach einem Treffer auseinander
  Fadenkreuz  Zielen mit den Pfeiltasten, Muendungsblitz beim Schuss
  Munition    Patronen unten rechts, Nachladen
  Anzeige     Punkte, Schuesse und Restzeit unten links

Die SaS-Bibliothek liegt in +libs.
