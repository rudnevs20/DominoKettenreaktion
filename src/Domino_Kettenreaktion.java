import processing.core.PApplet;

public class Domino_Kettenreaktion extends PApplet {

    public static void main(String[] args) {
        PApplet.main("Domino_Kettenreaktion");
    }

    // ---------- Einstellungen ----------
    final int N = 10;
    final int SIM_FPS = 15;
    int SUBSTEPS = 6;
    float dtSim;

    // ---------- Physik ----------
    float m = 5.824F;
    float g = 9.81F;
    float h = 80;   // größer = besser sichtbar
    float w = 12;
    boolean[] hasHit = new boolean[N];
    float beta = 0.9f;   // Impulsübertragungsfaktor (0.85..0.95)


    // Trägheitsmoment um den Fußpunkt:
    // I = I_cm + m*(h/2)^2, I_cm = (m/12)*(h^2 + w^2)
    float I;

    // Stoßparameter
    float omega0 = 2.5f; // Start-Impuls: Winkelgeschwindigkeit für Domino 0

    // ---------- Zustände ----------
    float[] theta = new float[N];
    float[] omega = new float[N];
    float[] xPos  = new float[N];
    float baseY;


    // ---------- Buttons ----------
    float btnW = 110, btnH = 40;

    public void settings() {
        size(900, 500);
    }

    public void setup() {
        frameRate(SIM_FPS); // ✅ Zeichnen und Simulation gleich schnell wie vorher
        dtSim = (1.0f / SIM_FPS) / SUBSTEPS;

        I = (m/12.0f) * (h*h + w*w) + m * (h/2.0f)*(h/2.0f);

        initDominos();
        textSize(16);
    }

    void initDominos() {
        float startX = 140;
        float spacing = w + 35;
        baseY = height - 60;

        for (int i = 0; i < N; i++) {
            theta[i] = 0.0f;
            omega[i] = 0.0f;
            xPos[i] = startX + i * spacing;
            hasHit[i] = false;   // ✅ hier rein
        }

    }

    public void draw() {
        background(230);
        stroke(0);
        line(0, baseY, width, baseY);

        drawButtons();

        for (int s = 0; s < SUBSTEPS; s++) {
            updateMotion(dtSim);
            handleCollisions(); // ✅ fehlt
        }



        for (int i = 0; i < N; i++) drawDomino(i);
    }

    void handleCollisions() {
        for (int i = 0; i < N - 1; i++) {

            // vordere obere Ecke von Domino i
            float xA = xPos[i] + w * cos(theta[i]) + h * sin(theta[i]);

            if (xA < xPos[i + 1]) continue;

            if (!hasHit[i]) {
                // kleine Projektion: verhindere sichtbares Durchdringen
                // wir ziehen den Winkel minimal zurück (sehr klein!)
                float overlap = xA - xPos[i + 1];
                theta[i] -= overlap / h;   // nur geometrischer "Stop"
                if (theta[i] < 0) theta[i] = 0;

                // Impulsweitergabe
                float give = omega[i] * beta;

                if (give > omega[i + 1]) omega[i + 1] = give;
                omega[i] *= (1.0f - beta);

                // erst "fertig", wenn Domino i schon merklich gekippt ist
                if (theta[i] > 0.25f) hasHit[i] = true;

            }
        }
    }

    // 1) Gravitation -> Rotation
    void updateMotion(float dt) {
        for (int i = 0; i < N; i++) {
            float alpha = (m * g * (h/2.0f) * sin(theta[i])) / I;
            omega[i] += alpha * dt;
            theta[i] += omega[i] * dt;

            if (theta[i] > HALF_PI) { theta[i] = HALF_PI; omega[i] = 0; }
            if (theta[i] < 0)       { theta[i] = 0;       omega[i] = 0; }
        }
    }

    void drawDomino(int i) {
        pushMatrix();
        translate(xPos[i], baseY);
        rotate(theta[i]);
        fill(240, 220, 180);
        stroke(0);
        rect(0, -h, w, h);
        popMatrix();
    }

    void drawButtons() {
        fill(0, 200, 0);
        rect(20, 20, btnW, btnH);
        fill(0);
        text("START", 52, 47);

        fill(220, 60, 60);
        rect(150, 20, btnW, btnH);
        fill(0);
        text("RESET", 182, 47);

        fill(0);
        text("dt=" + nf(dtSim, 1, 4) +
                        "  sub=" + SUBSTEPS +
                        "  beta=" + nf(beta, 1, 2) +
                        "  omega0=" + nf(omega0, 1, 2) +
                        "  th0=" + nf(theta[0], 1, 2) +
                        "  w0=" + nf(omega[0], 1, 2),
                300, 47);

    }

    public void mousePressed() {
        if (mouseOver(20, 20, btnW, btnH)) {
            // ✅ Start-Impuls statt Startwinkel
            initDominos();
            omega[0] = omega0;
        }
        if (mouseOver(150, 20, btnW, btnH)) {
            initDominos();
        }
    }

    boolean mouseOver(float x, float y, float w, float h) {
        return mouseX >= x && mouseX <= x + w &&
                mouseY >= y && mouseY <= y + h;
    }
}
