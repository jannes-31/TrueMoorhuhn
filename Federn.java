import sas.*;
import java.awt.Color;

public class Federn
{
    Ellipse[] federn;
    double[] tempoX, tempoY;
    int zaehler;

    // Nach einem Treffer fliegen 8 Federn auseinander und trudeln langsam nach unten
    Federn()
    {
        federn = new Ellipse[8];
        tempoX = new double[8];
        tempoY = new double[8];
        zaehler = 0;

        for (int i = 0; i < federn.length; i++)
        {
            Color farbe = Color.white;
            if (i % 2 == 1)
                farbe = new Color(210, 160, 100);
            federn[i] = new Ellipse(0, 0, 10, 24, farbe);
            federn[i].setHidden(true);
        }
    }

    // pX, pY = Trefferpunkt. Jede Feder fliegt etwas anders schnell und in eine etwas andere Richtung.
    void starten(double pX, double pY)
    {
        for (int i = 0; i < federn.length; i++)
        {
            double w = Tools.degreeToRadian(i * 45 + Tools.randomNumber(-20, 20));
            double tempo = Tools.randomNumber(40, 80) / 10.0;
            tempoX[i] = Math.cos(w) * tempo;
            tempoY[i] = Math.sin(w) * tempo - 2;
            federn[i].moveTo(pX - 5, pY - 12);
            federn[i].setHidden(false);
        }
        zaehler = 50;
    }

    // Luftwiderstand bremst die Federn, die Schwerkraft zieht sie langsam nach unten
    void bewege()
    {
        if (zaehler == 0)
            return;

        zaehler--;
        for (int i = 0; i < federn.length; i++)
        {
            tempoX[i] = tempoX[i] * 0.92;
            tempoY[i] = tempoY[i] * 0.92 + 0.1;
            federn[i].move(tempoX[i], tempoY[i]);
            federn[i].turn(6);
            if (zaehler == 0)
                federn[i].setHidden(true);
        }
    }
}
