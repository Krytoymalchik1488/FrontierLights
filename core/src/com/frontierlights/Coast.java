package com.frontierlights;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.EarClippingTriangulator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ShortArray;

final class Coast {
    private static final Color SURF = Color.valueOf("245D69");
    private static final Color FOAM = Color.valueOf("5D9090");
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
    private final ShortArray triangles = new EarClippingTriangulator().computeTriangles(ISLAND);
    private final Color[] ground = new Color[Battlefield.ALL.length];
    private final Color[] beach = new Color[Battlefield.ALL.length];

    Coast() {
        for (Battlefield field : Battlefield.ALL) {
            ground[field.ordinal()] = Color.valueOf(field.ground);
            beach[field.ordinal()] = Color.valueOf(field.beach);
        }
    }

    void draw(ShapeRenderer shapes, Battlefield field, float time) {
        drawWater(shapes, time);
        land(shapes, 1.055f + MathUtils.sin(time * 1.4f) * .006f, SURF);
        land(shapes, 1.035f, FOAM);
        land(shapes, 1.025f, beach[field.ordinal()]);
        land(shapes, 1, ground[field.ordinal()]);
        drawTerrain(shapes, beach[field.ordinal()]);
        for (Battlefield.Route route : field.routes) roadStroke(shapes, route, 38, ROAD_EDGE);
        for (Battlefield.Route route : field.routes) roadStroke(shapes, route, 27, ROAD);
        for (int i = 0; i < field.routes.length; i++) drawRouteMarkers(shapes, field.routes, i);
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

    private void drawTerrain(ShapeRenderer shapes, Color sand) {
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
            shapes.setColor(sand);
            shapes.rect(x, y, 13, 10);
            shapes.setColor(ROAD_EDGE);
            shapes.rectLine(x + 1, y + 1, x + 11, y + 8, 1.4f);
        }
    }

    private void drawRouteMarkers(ShapeRenderer shapes, Battlefield.Route[] routes, int routeIndex) {
        Battlefield.Route route = routes[routeIndex];
        shapes.setColor(ROAD_MARK);
        boolean stripe = false;
        float stripeRemaining = 18;
        for (int i = 1; i < route.count(); i++) {
            if (alreadyMarked(routes, routeIndex, i)) continue;
            float x = route.x(i - 1), y = route.y(i - 1);
            float dx = route.x(i) - x, dy = route.y(i) - y;
            float length = route.segmentLength(i - 1);
            for (float along = 0; along < length - .001f;) {
                float step = Math.min(stripeRemaining, length - along);
                float end = along + step;
                if (stripe) {
                    shapes.rectLine(x + dx * along / length, y + dy * along / length,
                        x + dx * end / length, y + dy * end / length, 1.5f);
                }
                stripeRemaining -= step;
                along = end;
                if (stripeRemaining <= .001f) {
                    stripe = !stripe;
                    stripeRemaining = stripe ? 9 : 12;
                }
            }
        }

        float x = route.x(0), y = route.y(0);
        float dx = Math.signum(route.x(1) - x), dy = Math.signum(route.y(1) - y);
        shapes.setColor(LAMP);
        shapes.triangle(x - dy * 6, y + dx * 6, x + dy * 6, y - dx * 6, x + dx * 9, y + dy * 9);
    }

    private boolean alreadyMarked(Battlefield.Route[] routes, int routeIndex, int end) {
        Battlefield.Route route = routes[routeIndex];
        for (int i = 0; i < routeIndex; i++) {
            Battlefield.Route earlier = routes[i];
            for (int j = 1; j < earlier.count(); j++) {
                if (route.x(end - 1) == earlier.x(j - 1) && route.y(end - 1) == earlier.y(j - 1)
                    && route.x(end) == earlier.x(j) && route.y(end) == earlier.y(j)) return true;
            }
        }
        return false;
    }

    private void roadStroke(ShapeRenderer shapes, Battlefield.Route route, float width, Color color) {
        shapes.setColor(color);
        for (int i = 1; i < route.count(); i++) {
            shapes.rectLine(route.x(i - 1), route.y(i - 1), route.x(i), route.y(i), width);
            shapes.circle(route.x(i - 1), route.y(i - 1), width / 2, 18);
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
        shapes.setColor(ROAD_EDGE);
        shapes.rect(520, 600, 7, 12);
        shapes.rect(509, 635, 27, 16);
        shapes.triangle(505, 651, 540, 651, 522, 667);
        shapes.setColor(LAMP);
        shapes.rect(513, 638, 19, 10);
        shapes.setColor(METAL);
        shapes.rect(522, 636, 2, 13);
    }
}
