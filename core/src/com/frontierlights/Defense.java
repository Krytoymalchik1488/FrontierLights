package com.frontierlights;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

final class Defense {
    static final int WAVES = 8;
    static final int MAX_HULL = 12;
    static final float[] PATH_X = {32, 132, 132, 332, 332, 462, 462, 530};
    static final float[] PATH_Y = {212, 212, 375, 375, 528, 528, 615, 615};
    static final float[][] PADS = {
        {75, 290}, {190, 218}, {203, 315}, {250, 430},
        {390, 285}, {390, 445}, {404, 591}, {509, 470}, {520, 550}
    };

    enum Phase { BUILD, WAVE, WIN, LOSS }

    enum RobotType {
        SCOUT(84, 17, 1, 7),
        WALKER(58, 26, 1, 7),
        HEAVY(38, 54, 2, 11);

        final float speed;
        final int health;
        final int damage;
        final int reward;

        RobotType(float speed, int health, int damage, int reward) {
            this.speed = speed;
            this.health = health;
            this.damage = damage;
            this.reward = reward;
        }
    }

    enum Kind {
        TURRET(45, 136), SLOW(30, 106);

        final int cost;
        final float range;

        Kind(int cost, float range) {
            this.cost = cost;
            this.range = range;
        }
    }

    static final class Tower {
        final Kind kind;
        int level = 1;
        float cooldown;
        float flash;
        float targetX;
        float targetY;
        boolean aimed;

        Tower(Kind kind) {
            this.kind = kind;
        }

        int upgradePrice() {
            return kind.cost / 2 + level * 10;
        }

        float range() {
            return kind.range + 15 * (level - 1);
        }
    }

    static final class Robot {
        float x = PATH_X[0];
        float y = PATH_Y[0];
        int next = 1;
        final RobotType type;
        final float maxHp;
        float hp;
        float slowed;
        float hitFlash;
        float distanceTraveled;

        Robot(int wave, int index) {
            if (wave >= 3 && index % 4 == 2) type = RobotType.HEAVY;
            else if (wave >= 2 && index % 3 == 1) type = RobotType.SCOUT;
            else type = RobotType.WALKER;
            maxHp = type.health + wave * 4;
            hp = maxHp;
        }

        void takeHit(float damage) {
            hp -= damage;
            hitFlash = .10f;
        }

        boolean move(float dt) {
            slowed = Math.max(0, slowed - dt);
            hitFlash = Math.max(0, hitFlash - dt);
            float travel = type.speed * dt * (slowed > 0 ? .50f : 1);
            distanceTraveled += travel;
            while (next < PATH_X.length) {
                float dx = PATH_X[next] - x;
                float dy = PATH_Y[next] - y;
                float distance = Math.abs(dx) + Math.abs(dy);
                if (travel < distance) {
                    x += dx / distance * travel;
                    y += dy / distance * travel;
                    return false;
                }
                x = PATH_X[next];
                y = PATH_Y[next++];
                travel -= distance;
            }
            return true;
        }
    }

    static final class Impact {
        static final float DURATION = .42f;
        final float x;
        final float y;
        final boolean beaconHit;
        float remaining = DURATION;

        Impact(float x, float y, boolean beaconHit) {
            this.x = x;
            this.y = y;
            this.beaconHit = beaconHit;
        }
    }

    final Tower[] towers = new Tower[PADS.length];
    final List<Robot> robots = new ArrayList<>();
    final List<Impact> impacts = new ArrayList<>();
    Phase phase = Phase.BUILD;
    int wave;
    int hull = MAX_HULL;
    int credits = 100;
    private int remaining;
    private int spawned;
    private float spawnDelay;

    int enemiesLeft() {
        return remaining + robots.size();
    }

    boolean place(int slot, Kind kind) {
        if (phase != Phase.BUILD || towers[slot] != null || credits < kind.cost) return false;
        towers[slot] = new Tower(kind);
        credits -= kind.cost;
        return true;
    }

    boolean upgrade(int slot) {
        Tower tower = towers[slot];
        if (phase != Phase.BUILD || tower == null || tower.level == 3 || credits < tower.upgradePrice()) {
            return false;
        }
        credits -= tower.upgradePrice();
        tower.level++;
        return true;
    }

    boolean repair() {
        if (phase != Phase.BUILD || credits < 25 || hull == MAX_HULL) return false;
        credits -= 25;
        hull = Math.min(MAX_HULL, hull + 3);
        return true;
    }

    void startWave() {
        if (phase != Phase.BUILD) return;
        phase = Phase.WAVE;
        wave++;
        remaining = 5 + wave;
        spawned = 0;
        spawnDelay = .30f;
        for (Tower tower : towers) {
            if (tower != null) tower.cooldown = 0;
        }
    }

    void update(float dt) {
        for (int i = impacts.size() - 1; i >= 0; i--) {
            Impact impact = impacts.get(i);
            impact.remaining -= dt;
            if (impact.remaining <= 0) impacts.remove(i);
        }
        if (phase != Phase.WAVE) return;
        spawnDelay -= dt;
        if (remaining > 0 && spawnDelay <= 0) {
            robots.add(new Robot(wave, spawned++));
            remaining--;
            spawnDelay += Math.max(.40f, 1.07f - wave * .07f);
        }

        for (int i = 0; i < towers.length; i++) {
            Tower tower = towers[i];
            if (tower == null) continue;
            tower.flash = Math.max(0, tower.flash - dt);
            tower.cooldown = Math.max(0, tower.cooldown - dt);
            if (tower.cooldown == 0) attack(tower, PADS[i][0], PADS[i][1]);
        }

        Iterator<Robot> enemies = robots.iterator();
        while (enemies.hasNext()) {
            Robot robot = enemies.next();
            if (robot.hp <= 0) {
                credits += robot.type.reward;
                impacts.add(new Impact(robot.x, robot.y, false));
                enemies.remove();
            } else if (robot.move(dt)) {
                hull = Math.max(0, hull - robot.type.damage);
                impacts.add(new Impact(robot.x, robot.y, true));
                enemies.remove();
                if (hull == 0) {
                    phase = Phase.LOSS;
                    return;
                }
            }
        }

        if (remaining == 0 && robots.isEmpty()) {
            if (wave == WAVES) {
                phase = Phase.WIN;
            } else {
                credits += 30 + wave * 3;
                phase = Phase.BUILD;
            }
        }
    }

    private void attack(Tower tower, float x, float y) {
        float rangeSquared = tower.range() * tower.range();
        Robot target = null;
        for (Robot robot : robots) {
            float dx = robot.x - x;
            float dy = robot.y - y;
            if (robot.hp > 0 && dx * dx + dy * dy <= rangeSquared) {
                if (target == null || robot.distanceTraveled > target.distanceTraveled) target = robot;
            }
        }
        if (target == null) return;

        if (tower.kind == Kind.SLOW) {
            for (Robot robot : robots) {
                float dx = robot.x - x;
                float dy = robot.y - y;
                if (dx * dx + dy * dy <= rangeSquared) {
                    robot.slowed = .85f + tower.level * .20f;
                    robot.takeHit(3 + tower.level * 2);
                }
            }
            tower.cooldown = 1.15f;
            tower.flash = .25f;
        } else {
            target.takeHit(9 + tower.level * 7);
            tower.targetX = target.x;
            tower.targetY = target.y;
            tower.aimed = true;
            tower.cooldown = .62f - tower.level * .09f;
            tower.flash = .12f;
        }
    }
}
