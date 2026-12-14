import sas.*;
import java.awt.Color;

public class GuckHuhn
{
    Sprite huhn;
    int phase, zaehler, punkte;
    boolean getroffen;

    // Huhn von vorne, das ab und zu unten aus dem Bild guckt
    // phase: 0 = versteckt, 1 = kommt hoch, 2 = guckt, 3 = geht wieder runter
    GuckHuhn(Color pFarbe)
    {
        punkte = 15;
        getroffen = false;

        Color dunkel = pFarbe.darker();
        Color hell = new Color(245, 230, 200);
        Color rot = new Color(220, 30, 30);
        Color orange = new Color(250, 160, 20);

        // Koerper mit Fluegeln und Bauch
        huhn = new Sprite(new Ellipse(0, 60, 120, 110, pFarbe));
        huhn.add(new Ellipse(-12, 80, 30, 60, dunkel));
        huhn.add(new Ellipse(102, 80, 30, 60, dunkel));
        huhn.add(new Ellipse(25, 85, 70, 70, hell));

        // Kopf mit Kamm, Augen, Kehllappen und Schnabel
        huhn.add(new Circle(39, -7, 9, rot));
        huhn.add(new Circle(51, -13, 9, rot));
        huhn.add(new Circle(63, -7, 9, rot));
        huhn.add(new Circle(25, 5, 35, pFarbe));
        huhn.add(new Circle(36, 22, 11, Color.white));
        huhn.add(new Circle(62, 22, 11, Color.white));
        huhn.add(new Circle(43, 30, 5, Color.black));
        huhn.add(new Circle(69, 30, 5, Color.black));
        huhn.add(new Ellipse(56, 58, 8, 14, rot));
        Polygon schnabel = new Polygon(52, 48, orange);
        schnabel.add(16, 0);
        schnabel.add(8, 14);
        huhn.add(schnabel);

        verstecken();
    }

    void bewege()
    {
        if (phase == 0)
        {
            // Warten, dann an zufaelliger Stelle zwischen Anzeige und Munition auftauchen
            zaehler--;
            if (zaehler <= 0)
            {
                huhn.moveTo(Tools.randomNumber(600, 1160), 800);
                phase = 1;
            }
        }
        else if (phase == 1)
        {
            huhn.move(0, -4);
            if (huhn.getShapeY() <= 650)
            {
                phase = 2;
                zaehler = 90;
            }
        }
        else if (phase == 2)
        {
            // 1,5 Sekunden gucken
            zaehler--;
            if (zaehler <= 0)
                phase = 3;
        }
        else
        {
            // Getroffen geht es kopfueber und schneller nach unten
            if (getroffen)
                huhn.move(0, 8);
            else
                huhn.move(0, 4);
            if (huhn.getShapeY() >= 800)
                verstecken();
        }
    }

    // Unter dem Fensterrand 3 bis 8 Sekunden warten
    void verstecken()
    {
        if (getroffen)
        {
            huhn.turn(180);
            getroffen = false;
        }
        huhn.moveTo(huhn.getShapeX(), 800);
        phase = 0;
        zaehler = Tools.randomNumber(180, 480);
    }

    int gibPunkte()
    {
        return punkte;
    }

    // Nur treffbar, solange es zu sehen ist und noch nicht getroffen wurde.
    // Wie beim Huhn zaehlt zusaetzlich die Ellipse in der Mitte, weil sich in SaS
    // ueberlappende Formen eines Sprites aufheben (z. B. Bauch auf Koerper).
    boolean trifft(Circle pTreffpunkt)
    {
        double dx = (pTreffpunkt.getCenterX() - huhn.getCenterX()) / (huhn.getShapeWidth() / 2);
        double dy = (pTreffpunkt.getCenterY() - huhn.getCenterY()) / (huhn.getShapeHeight() / 2);
        boolean inDerMitte = dx * dx + dy * dy <= 0.6;
        return phase != 0 && !getroffen && (inDerMitte || huhn.intersects(pTreffpunkt));
    }

    void abschiessen()
    {
        getroffen = true;
        phase = 3;
        huhn.turn(180);
    }
}
