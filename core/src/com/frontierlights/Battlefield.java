package com.frontierlights;

import java.util.ArrayList;
import java.util.List;

enum Battlefield {
    COAST("Старый берег", "Один подход к маяку. Удобно для первой игры.", "334947", "86745A",
        new float[][]{{75, 290}, {190, 218}, {203, 315}, {250, 430}, {390, 285},
            {390, 445}, {404, 591}, {509, 470}, {520, 550}},
        new Route(32, 212, 132, 212, 132, 375, 332, 375, 332, 528, 462, 528, 462, 615, 530, 615)),
    HARBOR("Двойная гавань", "Два пути сходятся перед маяком.", "335158", "7C8D78",
        new float[][]{{69, 329}, {174, 280}, {178, 385}, {233, 346}, {297, 429},
            {327, 542}, {407, 411}, {417, 570}, {521, 525}},
        new Route(32, 244, 111, 244, 111, 420, 242, 420, 242, 490, 365, 490, 470, 490,
            470, 615, 530, 615),
        new Route(279, 222, 279, 311, 365, 311, 365, 490, 470, 490, 470, 615, 530, 615)),
    BREAKWATER("Северный мол", "Длинная дорога с поворотами и обратным изгибом.", "474D59", "887A8A",
        new float[][]{{46, 422}, {135, 408}, {136, 520}, {239, 513}, {252, 375},
            {363, 475}, {474, 466}, {376, 596}, {536, 508}},
        new Route(32, 365, 78, 365, 78, 475, 190, 475, 190, 558, 308, 558, 308, 402,
            424, 402, 424, 558, 505, 558, 505, 615, 530, 615)),
    COVE("Извилистая бухта", "Длинный маршрут с плавными поворотами.", "35584D", "9C8B66",
        new float[][]{{55, 299}, {163, 249}, {163, 368}, {185, 477}, {285, 365},
            {327, 472}, {434, 387}, {422, 559}, {519, 543}},
        Route.rounded(32, 32, 230, 109, 230, 109, 421, 233, 421, 233, 318,
            385, 318, 385, 505, 470, 505, 470, 615, 530, 615));

    static final Battlefield[] ALL = values();
    final String name;
    final String description;
    final String ground;
    final String beach;
    final float[][] pads;
    final Route[] routes;

    Battlefield(String name, String description, String ground, String beach, float[][] pads, Route... routes) {
        this.name = name;
        this.description = description;
        this.ground = ground;
        this.beach = beach;
        this.pads = pads;
        this.routes = routes;
    }

    static final class Route {
        private static final int CURVE_STEPS = 12;
        private final float[] points;
        private final float[] segmentLengths;
        private final float[] remaining;

        Route(float... points) {
            this.points = points;
            segmentLengths = new float[count() - 1];
            remaining = new float[count()];
            for (int i = count() - 2; i >= 0; i--) {
                segmentLengths[i] = (float) Math.hypot(x(i + 1) - x(i), y(i + 1) - y(i));
                remaining[i] = remaining[i + 1] + segmentLengths[i];
            }
        }

        static Route rounded(float maxRadius, float... corners) {
            List<Float> points = new ArrayList<>();
            addPoint(points, corners[0], corners[1]);
            for (int i = 2; i < corners.length - 2; i += 2) {
                float x = corners[i], y = corners[i + 1];
                float inX = x - corners[i - 2], inY = y - corners[i - 1];
                float outX = corners[i + 2] - x, outY = corners[i + 3] - y;
                float inLength = (float) Math.hypot(inX, inY);
                float outLength = (float) Math.hypot(outX, outY);
                inX /= inLength;
                inY /= inLength;
                outX /= outLength;
                outY /= outLength;
                float turn = inX * outY - inY * outX;
                float radius = Math.min(maxRadius, Math.min(inLength, outLength) * .45f);
                float centerX = x - inX * radius + outX * radius;
                float centerY = y - inY * radius + outY * radius;
                double startAngle = Math.atan2(-outY, -outX);
                addPoint(points, x - inX * radius, y - inY * radius);
                for (int step = 1; step < CURVE_STEPS; step++) {
                    double angle = startAngle + turn * Math.PI / 2 * step / CURVE_STEPS;
                    addPoint(points, centerX + radius * (float) Math.cos(angle),
                        centerY + radius * (float) Math.sin(angle));
                }
                addPoint(points, x + outX * radius, y + outY * radius);
            }
            addPoint(points, corners[corners.length - 2], corners[corners.length - 1]);
            float[] sampled = new float[points.size()];
            for (int i = 0; i < sampled.length; i++) sampled[i] = points.get(i);
            return new Route(sampled);
        }

        private static void addPoint(List<Float> points, float x, float y) {
            points.add(x);
            points.add(y);
        }

        int count() {
            return points.length / 2;
        }

        float x(int i) {
            return points[i * 2];
        }

        float y(int i) {
            return points[i * 2 + 1];
        }

        float segmentLength(int segment) {
            return segmentLengths[segment];
        }

        float distanceLeft(int next, float x, float y) {
            return (float) Math.hypot(x(next) - x, y(next) - y) + remaining[next];
        }
    }
}
