import sas.*;
import java.awt.Color;

public class Spiel
{
    View fenster;
    Welt welt;
    Huhn[] huehner;
    GuckHuhn guckHuhn;
    Federn federn;
    Anzeige anzeige;
    Munition munition;
    Fadenkreuz fadenkreuz;
    Rectangle tafelSchatten, tafelRand, tafel;
    Text titel, zeile1, zeile2, zeile3, zeile4, pauseText, punkteText;

    int punkte, schuesse, treffer, serie, besteSerie, highscore, spielzeit, punkteTextZaehler;
    long startZeit;
    boolean leertasteVorher;

    public static void main(String[] args)
    {
        new Spiel();
    }

    Spiel()
    {
        fenster = new View(1600, 800, "TrueMoorhuhn");
        welt = new Welt();

        // Zuerst das goldene Bonus-Huhn, dann die fernen, zuletzt die nahen Huehner erzeugen,
        // damit die nahen vorne liegen
        Color[] farben = { new Color(170, 95, 40), new Color(240, 240, 235), new Color(75, 70, 70) };
        huehner = new Huhn[13];
        huehner[0] = new Huhn(4, 1, new Color(250, 200, 40));
        for (int i = 1; i < huehner.length; i++)
        {
            int entfernung = 3 - (i - 1) / 4;
            int richtung = (i % 2 == 0) ? 1 : -1;
            huehner[i] = new Huhn(entfernung, richtung, farben[Tools.randomNumber(0, 2)]);
        }
        guckHuhn = new GuckHuhn(farben[Tools.randomNumber(0, 2)]);
        federn = new Federn();

        anzeige = new Anzeige(0, 752);
        munition = new Munition(1396, 732);

        // Tafel fuer Start und Spielende, mit halbdurchsichtigem Schatten und Holzrahmen
        tafelSchatten = new Rectangle(312, 214, 1000, 320, new Color(0, 0, 0, 70));
        tafelRand = new Rectangle(292, 192, 1016, 336, new Color(150, 90, 40));
        tafel = new Rectangle(300, 200, 1000, 320, new Color(255, 250, 230));
        titel = new Text(340, 222, "", Color.red);
        titel.setFontSansSerif(true, 60);
        zeile1 = new Text(340, 310, "", Color.black);
        zeile1.setFontSansSerif(false, 26);
        zeile2 = new Text(340, 350, "", Color.black);
        zeile2.setFontSansSerif(false, 26);
        zeile3 = new Text(340, 390, "", Color.black);
        zeile3.setFontSansSerif(false, 26);
        zeile4 = new Text(340, 450, "", new Color(0, 120, 0));
        zeile4.setFontSansSerif(true, 34);

        pauseText = new Text(560, 330, "Pause - P = weiter", Color.red);
        pauseText.setFontSansSerif(true, 50);
        pauseText.setHidden(true);

        // Punkte steigen nach einem Treffer kurz ueber dem Fadenkreuz auf
        punkteText = new Text(0, 0, "", new Color(200, 30, 30));
        punkteText.setFontSansSerif(true, 36);
        punkteText.setHidden(true);

        fadenkreuz = new Fadenkreuz(800, 400);

        spielzeit = 90;
        highscore = 0;
        anzeige.aktualisiere(0, 0, spielzeit);

        tafelZeigen("TrueMoorhuhn",
                    "Pfeiltasten = Zielen,  Leertaste = Schießen,  R = Nachladen,  P = Pause",
                    "Punkte:  klein 25,  mittel 10,  groß 5,  Guck-Huhn 15,  Gold-Huhn 50",
                    "Treffer in Folge:  ab dem 3. doppelte,  ab dem 6. dreifache Punkte",
                    "Enter = Start");
        while (true)
        {
            spielen();

            String rekord = "Highscore: " + highscore;
            if (punkte > highscore)
            {
                highscore = punkte;
                rekord = "Neuer Highscore!";
            }
            int quote = 0;
            if (schuesse > 0)
                quote = treffer * 100 / schuesse;
            tafelZeigen("Zeit um!  " + punkte + " Punkte",
                        rekord,
                        "Treffer: " + treffer + " von " + schuesse + " Schüssen (" + quote + " %)",
                        "Längste Serie: " + besteSerie + " Treffer in Folge",
                        "Enter = Neustart");
        }
    }

    void spielen()
    {
        punkte = 0;
        schuesse = 0;
        treffer = 0;
        serie = 0;
        besteSerie = 0;
        leertasteVorher = false;
        munition.auffuellen();
        welt.tageszeit(0);

        startZeit = Tools.getStartTime();
        int restZeit = spielzeit;

        while (restZeit > 0)
        {
            fadenkreuz.bewege(fenster);

            // Nur beim Druecken schiessen, nicht solange die Taste gehalten wird
            boolean leertaste = fenster.keyPressed(' ');
            if (leertaste && !leertasteVorher)
                schiessen();
            leertasteVorher = leertaste;

            if (fenster.keyPressed('r'))
                munition.nachladen();
            munition.aktualisiere();

            if (fenster.keyPressed('p'))
                pause();

            // Schwierigkeit: die Huehner werden mit der Zeit schneller, am Ende 1,6-fach.
            // Waehrenddessen geht die Sonne unter.
            float vergangen = Tools.getElapsedTime(startZeit);
            bewegeAlles(1 + vergangen / 150);
            welt.tageszeit(vergangen / spielzeit);

            restZeit = spielzeit - (int) vergangen;
            anzeige.aktualisiere(punkte, schuesse, restZeit);

            fenster.wait(16);
        }
    }

    // Bewegt alles, was sich von selbst bewegt, auch hinter Start- und Endtafel
    void bewegeAlles(double pTempo)
    {
        welt.bewege();
        for (int i = 0; i < huehner.length; i++)
        {
            huehner[i].bewege(pTempo);
            if (huehner[i].istRaus())
                huehner[i].neuStarten();
        }
        guckHuhn.bewege();
        federn.bewege();

        if (punkteTextZaehler > 0)
        {
            punkteText.move(0, -1);
            punkteTextZaehler--;
            if (punkteTextZaehler == 0)
                punkteText.setHidden(true);
        }
    }

    // Von hinten durchs Array, damit das vorderste (naechste) Huhn getroffen wird.
    // Ein Fehlschuss beendet die Serie.
    void schiessen()
    {
        if (!munition.schiessen())
            return;
        schuesse++;
        fadenkreuz.blitzen();

        // Das Guck-Huhn liegt vor allen anderen, deshalb zuerst pruefen
        if (guckHuhn.trifft(fadenkreuz.gibTreffpunkt()))
        {
            guckHuhn.abschiessen();
            getroffen(guckHuhn.gibPunkte());
            return;
        }

        for (int i = huehner.length - 1; i >= 0; i--)
        {
            if (huehner[i].trifft(fadenkreuz.gibTreffpunkt()))
            {
                huehner[i].abschiessen();
                getroffen(huehner[i].gibPunkte());
                return;
            }
        }

        serie = 0;
    }

    // Zaehlt den Treffer, laesst Federn fliegen und blendet die Punkte ueber dem Fadenkreuz ein.
    // Serie: ab dem 3. Treffer in Folge gibt es doppelte, ab dem 6. dreifache Punkte.
    void getroffen(int pPunkte)
    {
        treffer++;
        serie++;
        if (serie > besteSerie)
            besteSerie = serie;

        int bonus = 1;
        if (serie >= 6)
            bonus = 3;
        else if (serie >= 3)
            bonus = 2;
        punkte = punkte + pPunkte * bonus;

        if (bonus > 1)
            punkteText.setText("+" + pPunkte * bonus + " (x" + bonus + ")");
        else
            punkteText.setText("+" + pPunkte);

        // Die Einblendung bleibt im Fenster, auch wenn am Rand getroffen wird
        double textX = Math.min(fadenkreuz.gibX() + 20, 1400);
        double textY = Math.max(fadenkreuz.gibY() - 70, 0);
        punkteText.moveTo(textX, textY);
        punkteText.setHidden(false);
        punkteTextZaehler = 45;

        federn.starten(fadenkreuz.gibX(), fadenkreuz.gibY());
    }

    // Wartet, bis P losgelassen, nochmal gedrueckt und wieder losgelassen wird.
    // Die Pausenzeit wird auf die Startzeit aufgeschlagen, damit sie nicht zaehlt.
    void pause()
    {
        long pauseStart = Tools.getStartTime();
        pauseText.setHidden(false);

        while (fenster.keyPressed('p'))
            fenster.wait(16);
        while (!fenster.keyPressed('p'))
            fenster.wait(16);
        while (fenster.keyPressed('p'))
            fenster.wait(16);

        pauseText.setHidden(true);
        startZeit = startZeit + (Tools.getStartTime() - pauseStart);
    }

    // Zeigt die Tafel und wartet auf Enter. Dahinter fliegen die Huehner weiter.
    void tafelZeigen(String pTitel, String pZeile1, String pZeile2, String pZeile3, String pZeile4)
    {
        titel.setText(pTitel);
        zeile1.setText(pZeile1);
        zeile2.setText(pZeile2);
        zeile3.setText(pZeile3);
        zeile4.setText(pZeile4);
        tafelSichtbar(true);

        while (!fenster.keyEnterPressed())
        {
            bewegeAlles(1);
            fenster.wait(16);
        }

        tafelSichtbar(false);
    }

    void tafelSichtbar(boolean pSichtbar)
    {
        tafelSchatten.setHidden(!pSichtbar);
        tafelRand.setHidden(!pSichtbar);
        tafel.setHidden(!pSichtbar);
        titel.setHidden(!pSichtbar);
        zeile1.setHidden(!pSichtbar);
        zeile2.setHidden(!pSichtbar);
        zeile3.setHidden(!pSichtbar);
        zeile4.setHidden(!pSichtbar);
        fadenkreuz.sichtbar(!pSichtbar);
    }
}
