package com.frontierlights;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

final class RobotArt {
    private static final Color TRACK = Color.valueOf("263139");
    private static final Color STEEL = Color.valueOf("97ACA6");
    private static final Color SCOUT = Color.valueOf("E1BE78");
    private static final Color ARMOR = Color.valueOf("C47964");
    private static final Color OPTIC = Color.valueOf("FF916E");
    private static final Color SLOW = Color.valueOf("9EE6C7");

    void draw(ShapeRenderer shapes, Defense.Robot robot) {
        float bar = robot.type == Defense.RobotType.HEAVY ? 15 : 11;
        if (robot.slowed > 0) {
            shapes.setColor(.57f, .9f, .76f, .38f);
            shapes.circle(robot.x, robot.y, bar + 6, 24);
        }

        shapes.translate(robot.x, robot.y, 0);
        float dx = Defense.PATH_X[robot.next] - Defense.PATH_X[robot.next - 1];
        float dy = Defense.PATH_Y[robot.next] - Defense.PATH_Y[robot.next - 1];
        float angle = MathUtils.atan2(dy, dx) * MathUtils.radDeg;
        if (angle != 0) shapes.rotate(0, 0, 1, angle);
        switch (robot.type) {
            case SCOUT:
                hoverScout(shapes, robot);
                break;
            case WALKER:
                walker(shapes, robot);
                break;
            case HEAVY:
                heavy(shapes, robot);
                break;
        }
        shapes.identity();

        if (robot.hp < robot.maxHp) {
            shapes.setColor(TRACK);
            shapes.rect(robot.x - bar, robot.y + bar + 5, bar * 2, 4);
            shapes.setColor(robot.slowed > 0 ? SLOW : OPTIC);
            shapes.rect(robot.x - bar, robot.y + bar + 5, bar * 2 * robot.hp / robot.maxHp, 4);
        }
    }

    void drawImpact(ShapeRenderer shapes, Defense.Impact impact) {
        float fade = impact.remaining / Defense.Impact.DURATION;
        float radius = 4 + (1 - fade) * (impact.beaconHit ? 40 : 25);
        Color glow = impact.beaconHit ? OPTIC : SCOUT;
        shapes.setColor(glow.r, glow.g, glow.b, fade * .28f);
        shapes.circle(impact.x, impact.y, radius, 20);
        shapes.setColor(glow.r, glow.g, glow.b, fade);
        for (int spark = 0; spark < 8; spark++) {
            float angle = spark * 45f + 12;
            float x = MathUtils.cosDeg(angle);
            float y = MathUtils.sinDeg(angle);
            shapes.rectLine(impact.x + x * radius * .75f, impact.y + y * radius * .75f,
                impact.x + x * radius, impact.y + y * radius, 1.8f);
        }
    }

    private void hoverScout(ShapeRenderer shapes, Defense.Robot robot) {
        float wake = 4 * MathUtils.sin(robot.distanceTraveled * .34f);
        shapes.setColor(SCOUT);
        shapes.triangle(-7, -4, -7, 4, -23 - wake, 0);
        shapes.setColor(TRACK);
        shapes.triangle(-12, -9, -12, 9, 15, 0);
        shapes.setColor(robot.hitFlash > 0 ? Color.WHITE : SCOUT);
        shapes.triangle(-9, -6, -9, 6, 11, 0);
        shapes.setColor(OPTIC);
        shapes.circle(2, 0, 2.2f, 9);
    }

    private void walker(ShapeRenderer shapes, Defense.Robot robot) {
        float stride = MathUtils.sin(robot.distanceTraveled * .22f) * 4;
        shapes.setColor(TRACK);
        shapes.rectLine(-5 - stride, -4, -6 + stride, -13, 4);
        shapes.rectLine(5 + stride, -4, 8 - stride, -11, 4);
        shapes.rectLine(-5 + stride, 4, -6 - stride, 13, 4);
        shapes.rectLine(5 - stride, 4, 8 + stride, 11, 4);
        shapes.setColor(robot.hitFlash > 0 ? Color.WHITE : STEEL);
        shapes.rect(-9, -7, 17, 14);
        shapes.setColor(TRACK);
        shapes.rect(2, -6, 8, 12);
        shapes.setColor(OPTIC);
        shapes.rect(6, -4, 3, 8);
    }

    private void heavy(ShapeRenderer shapes, Defense.Robot robot) {
        shapes.setColor(TRACK);
        shapes.rect(-15, -14, 30, 7);
        shapes.rect(-15, 7, 30, 7);
        shapes.setColor(STEEL);
        float shift = robot.distanceTraveled % 6;
        for (int i = 0; i < 4; i++) {
            float x = -13 + i * 6 + shift;
            shapes.rect(x, -13, 2, 4);
            shapes.rect(x, 9, 2, 4);
        }
        shapes.setColor(robot.hitFlash > 0 ? Color.WHITE : ARMOR);
        shapes.rect(-11, -9, 23, 18);
        shapes.setColor(TRACK);
        shapes.rect(-3, -6, 11, 12);
        shapes.setColor(OPTIC);
        shapes.rect(8, -4, 8, 2);
        shapes.rect(8, 2, 8, 2);
    }
}
