package com.frontierlights;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

final class HarborTitle {
    private static final Color SKY_TOP = Color.valueOf("071923");
    private static final Color SKY_HORIZON = Color.valueOf("30485A");
    private static final Color SEA_TOP = Color.valueOf("254C56");
    private static final Color SEA_BOTTOM = Color.valueOf("0A202A");
    private static final Color STAR = Color.valueOf("A4C2C5");
    private static final Color ROCK = Color.valueOf("192D32");
    private static final Color ROCK_FACE = Color.valueOf("304647");
    private static final Color ASH = Color.valueOf("D5DBC9");
    private static final Color WALL_SHADE = Color.valueOf("84979A");
    private static final Color RUST = Color.valueOf("A65546");
    private static final Color DARK_RUST = Color.valueOf("733F39");
    private static final Color LAMP = Color.valueOf("FFE0A1");
    private static final Color LAMP_CORE = Color.valueOf("FAF1C9");

    void draw(ShapeRenderer shapes, float time) {
        shapes.rect(0, 426, 560, 374, SKY_HORIZON, SKY_HORIZON, SKY_TOP, SKY_TOP);
        shapes.rect(0, 0, 560, 426, SEA_BOTTOM, SEA_BOTTOM, SEA_TOP, SEA_TOP);

        for (int i = 0; i < 53; i++) {
            float x = 14 + i * 101 % 531;
            float y = 436 + (i * 43 + i * i * 7) % 347;
            float opacity = .35f + .30f * MathUtils.sin(time * .65f + i);
            shapes.setColor(STAR.r, STAR.g, STAR.b, opacity);
            float size = i % 9 == 0 ? 2 : 1;
            shapes.rect(x, y, size, size);
        }

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 10; column++) {
                float offset = MathUtils.sin(time + row * .54f + column) * 11;
                float x = column * 59 + (row * 53 + column * 17) % 38 - 15 + offset;
                float y = 193 + row * 28 + (column * 17 + row * 11) % 16;
                shapes.setColor(.39f, .63f, .65f, .20f + (row % 3) * .06f);
                shapes.rectLine(x, y, x + 13 + (row * 11 + column * 7) % 37, y + 1, 1.4f);
            }
        }

        float beamDrop = MathUtils.sin(time * .70f) * 40;
        shapes.setColor(1f, .83f, .53f, .095f);
        shapes.triangle(363, 550, 0, 635 + beamDrop, 0, 487 + beamDrop);
        shapes.setColor(1f, .86f, .60f, .12f);
        shapes.triangle(363, 550, 0, 596 + beamDrop, 0, 527 + beamDrop);

        drawBreakwater(shapes);
        drawLighthouse(shapes);
    }

    private void drawBreakwater(ShapeRenderer shapes) {
        shapes.setColor(ROCK_FACE);
        shapes.triangle(96, 296, 227, 326, 239, 285);
        shapes.triangle(155, 296, 292, 367, 294, 273);
        shapes.triangle(224, 294, 324, 377, 477, 319);
        shapes.triangle(306, 346, 425, 362, 462, 299);
        shapes.triangle(405, 318, 560, 327, 560, 285);
        shapes.setColor(ROCK);
        shapes.triangle(73, 291, 232, 313, 213, 273);
        shapes.triangle(175, 282, 286, 341, 343, 268);
        shapes.triangle(218, 283, 343, 268, 477, 301);
        shapes.triangle(287, 274, 477, 301, 560, 270);
        shapes.triangle(477, 301, 560, 270, 560, 311);
        shapes.setColor(.48f, .75f, .72f, .34f);
        shapes.rectLine(96, 279, 196, 275, 1.6f);
        shapes.rectLine(242, 265, 348, 263, 1.4f);
        shapes.rectLine(427, 270, 496, 269, 1.8f);
    }

    private void drawLighthouse(ShapeRenderer shapes) {
        shapes.setColor(WALL_SHADE);
        trapezoid(shapes, 309, 419, 331, 394, 347, 534);
        shapes.setColor(ASH);
        trapezoid(shapes, 309, 374, 331, 369, 347, 534);
        shapes.setColor(RUST);
        trapezoid(shapes, 315, 373, 320, 372, 392, 423);
        trapezoid(shapes, 324, 371, 327, 370, 466, 493);
        shapes.setColor(DARK_RUST);
        trapezoid(shapes, 373, 411, 372, 407, 392, 423);
        trapezoid(shapes, 371, 401, 370, 398, 466, 493);
        shapes.setColor(ROCK);
        shapes.rect(343, 348, 24, 37);
        shapes.rect(348, 435, 9, 20);
        shapes.rect(346, 499, 9, 17);
        shapes.setColor(LAMP);
        shapes.rect(348, 509, 9, 7);
        shapes.setColor(ROCK);
        shapes.rect(319, 526, 86, 10);
        shapes.rect(328, 534, 68, 34);
        shapes.triangle(321, 569, 401, 569, 362, 601);
        shapes.rect(359, 597, 5, 14);
        shapes.setColor(LAMP);
        shapes.rect(334, 538, 55, 24);
        shapes.setColor(RUST);
        shapes.rect(349, 538, 4, 24);
        shapes.rect(373, 538, 4, 24);
        shapes.setColor(LAMP_CORE);
        shapes.rect(354, 543, 16, 13);
    }

    private void trapezoid(ShapeRenderer shapes, float bottomLeft, float bottomRight,
                           float topLeft, float topRight, float bottom, float top) {
        shapes.triangle(bottomLeft, bottom, bottomRight, bottom, topLeft, top);
        shapes.triangle(bottomRight, bottom, topRight, top, topLeft, top);
    }
}
