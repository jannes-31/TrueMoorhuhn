import sas.*;
import java.awt.Color;

public class Welt
{
    Rectangle[] himmel;
    Polygon strahlen;
    Circle sonneAussen, sonneInnen;
    Polygon berg1, berg2, berg3, berg4;
    Ellipse huegel1, huegel2, huegel3;
    Rectangle boden;
    Sprite[] wolken;
    Color grasFarbe1, grasFarbe2, grasFarbe3, bergFarbe1, bergFarbe2, wolkenFarbe, wolkenSchatten;
    Color schneeFarbe, baumFarbe1, baumFarbe2, stammFarbe;

    Welt()
    {
        grasFarbe1 = new Color(200, 225, 45);
        grasFarbe2 = new Color(160, 205, 60);
        grasFarbe3 = new Color(125, 185, 70);
        bergFarbe1 = new Color(110, 185, 195);
        bergFarbe2 = new Color(65, 155, 190);
        wolkenFarbe = new Color(250, 248, 215);
        wolkenSchatten = new Color(222, 226, 205);
        schneeFarbe = new Color(245, 250, 255);
        baumFarbe1 = new Color(70, 140, 60);
        baumFarbe2 = new Color(105, 170, 70);
        stammFarbe = new Color(120, 80, 40);

        // Himmel als Farbverlauf aus Streifen
        himmel = new Rectangle[20];
        for (int i = 0; i < himmel.length; i++)
        {
            int r = 105 + i * 4;
            int g = 200 + i;
            int b = 230 - i;
            himmel[i] = new Rectangle(0, i * 40, 1600, 40, new Color(r, g, b));
        }

        // Sonne mit einem Strahlenkranz aus 12 Zacken, der sich langsam dreht
        strahlen = new Polygon(1100, 450, new Color(255, 240, 150, 150));
        for (int i = 1; i < 24; i++)
        {
            double r = 200;
            if (i % 2 == 1)
                r = 140;
            double w = Tools.degreeToRadian(i * 15);
            strahlen.add(r * Math.cos(w) - 200, r * Math.sin(w));
        }
        sonneAussen = new Circle(780, 330, 120, new Color(250, 225, 50));
        sonneInnen = new Circle(830, 380, 70, new Color(255, 240, 120));

        wolken = new Sprite[4];
        wolken[0] = wolke(120, 240, 600);
        wolken[1] = wolke(980, 110, 520);
        wolken[2] = wolke(30, 470, 330);
        wolken[3] = wolke(1080, 450, 400);

        // Berge
        berg1 = new Polygon(0, 700, bergFarbe1);
        berg1.add(220, -190);
        berg1.add(380, -120);
        berg1.add(560, -280);
        berg1.add(800, 0);

        berg2 = new Polygon(700, 700, bergFarbe1);
        berg2.add(260, -250);
        berg2.add(420, -140);
        berg2.add(620, -330);
        berg2.add(900, 0);

        berg3 = new Polygon(300, 700, bergFarbe2);
        berg3.add(280, -160);
        berg3.add(520, 0);

        berg4 = new Polygon(950, 700, bergFarbe2);
        berg4.add(380, -190);
        berg4.add(650, 0);

        // Schnee auf den hohen Gipfeln
        schnee(560, 420, 56, 43, 50);
        schnee(960, 450, 42, 58, 40);
        schnee(1320, 370, 53, 42, 50);

        // Huegel
        huegel1 = new Ellipse(-200, 560, 1100, 400);
        huegel1.setColor(grasFarbe3);

        huegel2 = new Ellipse(700, 590, 1200, 380);
        huegel2.setColor(grasFarbe2);

        huegel3 = new Ellipse(-300, 660, 2200, 400);
        huegel3.setColor(grasFarbe1);

        boden = new Rectangle(0, 760, 1600, 40, grasFarbe1);

        // Baeume auf den hinteren Huegeln
        baum(150, 578, 0.8);
        baum(260, 568, 1.0);
        baum(480, 570, 0.7);
        baum(1180, 598, 0.9);
        baum(1420, 598, 1.1);
        baum(1490, 604, 0.75);

        // Blumen im Vordergrund
        blume(80, 730, Color.white);
        blume(210, 716, new Color(250, 150, 190));
        blume(430, 738, Color.white);
        blume(650, 772, new Color(200, 160, 240));
        blume(790, 745, new Color(250, 150, 190));
        blume(1010, 775, Color.white);
        blume(1150, 728, new Color(200, 160, 240));
        blume(1300, 765, Color.white);
    }

    // Wolke mit etwas dunklerem Schatten an der Unterseite
    Sprite wolke(double pX, double pY, double pBreite)
    {
        double h = pBreite / 4;
        Sprite wolke = new Sprite(new Ellipse(pX + pBreite * 0.05, pY + h * 0.75, pBreite * 0.9, h * 0.8, wolkenSchatten));
        wolke.add(new Ellipse(pX, pY + h * 0.6, pBreite, h * 0.8, wolkenFarbe));
        wolke.add(new Circle(pX + pBreite * 0.15, pY + h * 0.2, h * 0.5, wolkenFarbe));
        wolke.add(new Circle(pX + pBreite * 0.35, pY - h * 0.3, h * 0.75, wolkenFarbe));
        wolke.add(new Circle(pX + pBreite * 0.6, pY, h * 0.6, wolkenFarbe));
        return wolke;
    }

    // Schneekappe von der Spitze pX, pY aus: pLinks und pRechts zur Seite, pTiefe nach unten, unten gezackt
    void schnee(double pX, double pY, double pLinks, double pRechts, double pTiefe)
    {
        Polygon kappe = new Polygon(pX, pY, schneeFarbe);
        kappe.add(pRechts, pTiefe);
        kappe.add(pRechts * 0.5, pTiefe * 0.75);
        kappe.add(pRechts * 0.1, pTiefe * 1.05);
        kappe.add(-pLinks * 0.3, pTiefe * 0.7);
        kappe.add(-pLinks * 0.6, pTiefe);
        kappe.add(-pLinks, pTiefe);
    }

    // Runder Laubbaum, pX = Mitte, pBoden = Fuss des Stamms
    void baum(double pX, double pBoden, double pGroesse)
    {
        double g = pGroesse;
        new Rectangle(pX - 4 * g, pBoden - 30 * g, 8 * g, 30 * g, stammFarbe);
        new Circle(pX - 30 * g, pBoden - 50 * g, 16 * g, baumFarbe1);
        new Circle(pX + 2 * g, pBoden - 52 * g, 16 * g, baumFarbe1);
        new Circle(pX - 24 * g, pBoden - 64 * g, 24 * g, baumFarbe1);
        new Circle(pX - 18 * g, pBoden - 60 * g, 10 * g, baumFarbe2);
    }

    // Blume aus vier Bluetenblaettern und gelber Mitte, pX, pY = Mitte
    void blume(double pX, double pY, Color pFarbe)
    {
        new Circle(pX - 6, pY - 12, 6, pFarbe);
        new Circle(pX - 6, pY, 6, pFarbe);
        new Circle(pX - 12, pY - 6, 6, pFarbe);
        new Circle(pX, pY - 6, 6, pFarbe);
        new Circle(pX - 4, pY - 4, 4, new Color(250, 200, 30));
    }

    // pAnteil = 0 (Mittag) bis 1 (Abend): Der Himmel faerbt sich abendlich
    // und die Sonne wird orange und geht hinter den Bergen unter
    void tageszeit(double pAnteil)
    {
        for (int i = 0; i < himmel.length; i++)
        {
            int r = (int) (105 + i * 4 + (i * 4 - 10) * pAnteil);
            int g = (int) (200 + i + (i * 2 - 95) * pAnteil);
            int b = (int) (230 - i - (i * 3 + 45) * pAnteil);
            himmel[i].setColor(new Color(r, g, b));
        }

        sonneAussen.setColor(new Color(250, (int) (225 - 75 * pAnteil), 50));
        sonneInnen.setColor(new Color(255, (int) (240 - 60 * pAnteil), (int) (120 - 40 * pAnteil)));

        double dy = 330 + 220 * pAnteil - sonneAussen.getShapeY();
        sonneAussen.move(0, dy);
        sonneInnen.move(0, dy);
        strahlen.move(0, dy);
    }

    // Die Wolken ziehen langsam nach rechts, kleine Wolken langsamer als grosse.
    // Der Strahlenkranz der Sonne dreht sich.
    void bewege()
    {
        for (int i = 0; i < wolken.length; i++)
        {
            wolken[i].move(wolken[i].getShapeWidth() / 1500, 0);
            if (wolken[i].getShapeX() > 1600)
                wolken[i].moveTo(-wolken[i].getShapeWidth(), wolken[i].getShapeY());
        }
        strahlen.turn(0.2);
    }
}
