package com.frontierlights;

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
            424, 402, 424, 558, 505, 558, 505, 615, 530, 615));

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
        final float[] points;
        private final float[] remaining;

        Route(float... points) {
            this.points = points;
            remaining = new float[count()];
            for (int i = count() - 2; i >= 0; i--) {
                remaining[i] = remaining[i + 1] + Math.abs(x(i + 1) - x(i)) + Math.abs(y(i + 1) - y(i));
            }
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

        float distanceLeft(int next, float x, float y) {
            return Math.abs(x(next) - x) + Math.abs(y(next) - y) + remaining[next];
        }
    }
}
