import processing.core.PApplet;

public class Domino_Kettenreaktion extends PApplet {

    public static void main(String[] args) {
        PApplet.main("Domino_Kettenreaktion");
    }

    float m = 5.824F;
    float g = 9.81F;
    float h = 40;
    float w = 7;
    float dt = 1.0f / 15.0f;

    float theta = 0.08f;
    float omega = 0;

    float r = sqrt((w/2)*(w/2) + (h/2)*(h/2));
    float I = (m/12.0f) * (w*w+h*h) + m * ((w/2)*(w/2) + (h/2)*(h/2));

    public void settings() {
        size(800, 800);
    }

    int startDelay = 1500;
    boolean started = false;

    public void draw() {
        background(220);

        if (!started && millis() > startDelay) {
            started = true;
        }

        if (started) {
            float alpha = (m * g * r * sin(theta)) / I;
            omega += alpha * dt;
            theta += omega * dt;

            if (theta > Math.PI / 2) {
                theta = (float) (Math.PI / 2);
                omega = 0;
            }
        }




            pushMatrix();
            translate(width / 2, height / 2);
            rotate(theta);

            rect(0, -h, w, h);
            popMatrix();


    }
}
