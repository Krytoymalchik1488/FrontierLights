package com.frontierlights;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.EarClippingTriangulator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ShortArray;

final class Coast {
    private static final Color SURF = Color.valueOf("245D69");
    private static final Color FOAM = Color.valueOf("5D9090");
    private static final Color BEACH = Color.valueOf("86745A");
    private static final Color GROUND = Color.valueOf("334947");
    private static final Color ROCK = Color.valueOf("293E3E");
    private static final Color REED = Color.valueOf("687861");
    private static final Color ROAD_EDGE = Color.valueOf("252F34");
    private static final Color ROAD = Color.valueOf("667271");
    private static final Color ROAD_MARK = Color.valueOf("B8AD86");
    private static final Color METAL = Color.valueOf("443D3B");
    private static final Color STONE = Color.valueOf("CAC9AD");
    private static final Color LAMP = Color.valueOf("FFD993");
    private static final Color BEACON_STRIPE = Color.valueOf("8C4B41");
    private static final float[] ISLAND = {
        -65, 169, 99, 175, 146, 205, 230, 187, 301, 195, 361, 226, 416, 215,
        461, 258, 446, 322, 503, 344, 541, 408, 526, 455, 557, 513,
        546, 562, 577, 619, 548, 669, 488, 685, 441, 655, 361, 675, 295, 626,
        230, 645, 193, 583, 120, 599, 92, 541, 40, 522, 49, 455,
        -3, 403, 17, 347, -49, 313
    };
    private static final int[][] CRATES = {{219, 251}, {233, 255}, {295, 330}, {290, 317},
        {369, 610}, {354, 599}, {498, 657}, {512, 665}};
    private static final int[][] LAMPS = {{91, 188}, {109, 266}, {156, 354},
        {275, 392}, {354, 491}, {437, 546}, {483, 594}};

    private final ShortArray triangles = new EarClippingTriangulator().computeTriangles(ISLAND);

    void draw(ShapeRenderer shapes, float time) {
        drawWater(shapes, time);
        land(shapes, 1.055f + MathUtils.sin(time * 1.4f) * .006f, SURF);
        land(shapes, 1.035f, FOAM);
        land(shapes, 1.025f, BEACH);
        land(shapes, 1, GROUND);
        drawTerrain(shapes);
        drawRoad(shapes);
        drawBeacon(shapes, time);
    }

    private void drawWater(ShapeRenderer shapes, float time) {
        for (int band = 0; band < 11; band++) {
            float tint = band * .005f;
            shapes.setColor(.035f + tint, .12f + tint, .17f + tint, 1);
            shapes.rect(0, 156 + band * 50, 560, 50);
        }
        shapes.setColor(SURF);
        for (int row = 0; row < 12; row++) {
            for (int column = 0; column < 10; column++) {
                float y = 172 + row * 46 + (column * 13 + row * 7) % 29;
                float x = 56 * column + (row * 23 % 45) - 25;
                x += MathUtils.sin(time * .82f + row + column * .74f) * 13;
                float length = 11 + (column * 17 + row * 13) % 31;
                shapes.rectLine(x, y, x + length, y + 2, 1.4f);
                if ((row + column) % 3 == 0) shapes.rect(x + 8, y - 5, length * .35f, 1);
            }
        }
    }

    private void land(ShapeRenderer shapes, float scale, Color color) {
        shapes.setColor(color);
        for (int i = 0; i < triangles.size; i += 3) {
            int a = triangles.get(i) * 2;
            int b = triangles.get(i + 1) * 2;
            int c = triangles.get(i + 2) * 2;
            shapes.triangle(scaleX(a, scale), scaleY(a, scale), scaleX(b, scale), scaleY(b, scale),
                scaleX(c, scale), scaleY(c, scale));
        }
    }

    private float scaleX(int index, float scale) {
        return 250 + (ISLAND[index] - 250) * scale;
    }

    private float scaleY(int index, float scale) {
        return 428 + (ISLAND[index + 1] - 428) * scale;
    }

    private void drawTerrain(ShapeRenderer shapes) {
        for (int i = 0; i < ISLAND.length; i += 2) {
            float x = scaleX(i, .91f);
            float y = scaleY(i, .91f);
            shapes.setColor(ROCK);
            shapes.triangle(x - 10, y - 4, x + 12, y - 6, x - 1, y + 11);
            shapes.setColor(REED);
            shapes.triangle(x - 9, y - 3, x - 1, y + 11, x + 3, y + 1);
        }

        for (int[] crate : CRATES) {
            float x = crate[0], y = crate[1];
            shapes.setColor(METAL);
            shapes.rect(x - 2, y - 3, 17, 13);
            shapes.setColor(BEACH);
            shapes.rect(x, y, 13, 10);
            shapes.setColor(ROAD_EDGE);
            shapes.rectLine(x + 1, y + 1, x + 11, y + 8, 1.4f);
        }
    }

    private void drawRoad(ShapeRenderer shapes) {
        roadStroke(shapes, 38, ROAD_EDGE);
        roadStroke(shapes, 27, ROAD);
        shapes.setColor(ROAD_MARK);
        for (int i = 1; i < Defense.PATH_X.length; i++) {
            float x = Defense.PATH_X[i - 1], y = Defense.PATH_Y[i - 1];
            float dx = Defense.PATH_X[i] - x, dy = Defense.PATH_Y[i] - y;
            float length = Math.abs(dx) + Math.abs(dy);
            for (float mark = 20; mark + 9 < length - 10; mark += 21) {
                float end = mark + 9;
                shapes.rectLine(x + dx * mark / length, y + dy * mark / length,
                    x + dx * end / length, y + dy * end / length, 1.5f);
            }
        }

        for (int[] lamp : LAMPS) {
            shapes.setColor(ROAD_EDGE);
            shapes.circle(lamp[0], lamp[1], 6, 12);
            shapes.setColor(LAMP);
            shapes.circle(lamp[0], lamp[1] + 1, 2.4f, 10);
        }
    }

    private void roadStroke(ShapeRenderer shapes, float width, Color color) {
        shapes.setColor(color);
        for (int i = 1; i < Defense.PATH_X.length; i++) {
            shapes.rectLine(Defense.PATH_X[i - 1], Defense.PATH_Y[i - 1],
                Defense.PATH_X[i], Defense.PATH_Y[i], width);
            shapes.circle(Defense.PATH_X[i - 1], Defense.PATH_Y[i - 1], width / 2, 18);
        }
    }

    private void drawBeacon(ShapeRenderer shapes, float time) {
        float beam = MathUtils.sin(time * .9f);
        shapes.setColor(1f, .81f, .46f, .16f);
        shapes.triangle(522, 641, 375 + beam * 99, 703, 464 + beam * 77, 703);

        shapes.setColor(ROAD_EDGE);
        shapes.ellipse(494, 593, 57, 17, 24);
        shapes.setColor(STONE);
        shapes.triangle(505, 602, 541, 602, 522, 654);
        shapes.rect(513, 618, 19, 31);
        shapes.setColor(BEACON_STRIPE);
        shapes.rect(509, 611, 26, 7);
        shapes.rect(513, 628, 19, 5);
        shapes.setColor(GROUND);
        shapes.rect(520, 600, 7, 12);
        shapes.rect(509, 635, 27, 16);
        shapes.triangle(505, 651, 540, 651, 522, 667);
        shapes.setColor(LAMP);
        shapes.rect(513, 638, 19, 10);
        shapes.setColor(METAL);
        shapes.rect(522, 636, 2, 13);
    }
}
