package com.frontierlights;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

final class Defense {
    static final int WAVES = 8;
    static final int MAX_HULL = 12;
    static final int REPAIR_PRICE = 25;

    enum Phase { BUILD, WAVE, WIN, LOSS }

    enum RobotType {
        SCOUT(84, 17, 1, 7),
        WALKER(58, 26, 1, 7),
        HEAVY(38, 54, 2, 11),
        BOSS(41, 1130, MAX_HULL, 35);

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
        TURRET("Турель", "Быстро стреляет по одной цели.", 45, 136),
        SLOW("Ловушка", "Замедляет роботов поблизости.", 30, 106),
        MORTAR("Мортира", "Попадание задевает соседних роботов.", 65, 155),
        RAIL("Рельсотрон", "Бьёт далеко и наносит большой разовый урон.", 75, 216);

        static final Kind[] ALL = values();
        final String name;
        final String description;
        final int cost;
        final float range;

        Kind(String name, String description, int cost, float range) {
            this.name = name;
            this.description = description;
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

        float flashDuration() {
            return kind == Kind.TURRET ? .12f : .25f;
        }
    }

    static final class Robot {
        final Battlefield.Route route;
        final RobotType type;
        final float maxHp;
        int next = 1;
        float x;
        float y;
        float hp;
        float slowed;
        float hitFlash;
        float distanceTraveled;

        Robot(Battlefield.Route route, RobotType type, int wave) {
            this.route = route;
            this.type = type;
            x = route.x(0);
            y = route.y(0);
            maxHp = type.health + wave * 4;
            hp = maxHp;
        }

        Robot escort(RobotType type, int wave) {
            Robot escort = new Robot(route, type, wave);
            escort.next = next;
            escort.x = x;
            escort.y = y;
            escort.distanceTraveled = distanceTraveled;
            return escort;
        }

        void takeHit(float damage) {
            hp -= damage;
            hitFlash = .10f;
        }

        boolean enraged() {
            return type == RobotType.BOSS && hp > 0 && hp <= maxHp * .5f;
        }

        float distanceLeft() {
            return route.distanceLeft(next, x, y);
        }

        boolean move(float dt) {
            slowed = Math.max(0, slowed - dt);
            hitFlash = Math.max(0, hitFlash - dt);
            float speed = type.speed * (enraged() ? 1.60f : 1f);
            float travel = speed * dt * (slowed > 0 ? .50f : 1);
            distanceTraveled += travel;
            while (next < route.count()) {
                float dx = route.x(next) - x;
                float dy = route.y(next) - y;
                float distance = (float) Math.hypot(dx, dy);
                if (travel < distance) {
                    x += dx / distance * travel;
                    y += dy / distance * travel;
                    return false;
                }
                x = route.x(next);
                y = route.y(next++);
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

    final Battlefield field;
    final Tower[] towers;
    final List<Robot> robots = new ArrayList<>();
    final List<Impact> impacts = new ArrayList<>();
    Phase phase = Phase.BUILD;
    Robot boss;
    int wave;
    int hull = MAX_HULL;
    int credits = 100;
    boolean fired;
    private int remaining;
    private int spawned;
    private float spawnDelay;
    private boolean escortsDeployed;

    Defense(Battlefield field) {
        this.field = field;
        towers = new Tower[field.pads.length];
    }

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
        if (phase != Phase.BUILD || credits < REPAIR_PRICE || hull == MAX_HULL) return false;
        credits -= REPAIR_PRICE;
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
            if (tower != null) {
                tower.cooldown = 0;
                tower.flash = 0;
            }
        }
    }

    void update(float dt) {
        fired = false;
        for (int i = impacts.size() - 1; i >= 0; i--) {
            Impact impact = impacts.get(i);
            impact.remaining -= dt;
            if (impact.remaining <= 0) impacts.remove(i);
        }
        if (phase != Phase.WAVE) return;
        spawnDelay -= dt;
        if (remaining > 0 && spawnDelay <= 0) {
            spawn();
            spawnDelay += Math.max(.40f, 1.07f - wave * .07f);
        }

        for (int i = 0; i < towers.length; i++) {
            Tower tower = towers[i];
            if (tower == null) continue;
            tower.flash = Math.max(0, tower.flash - dt);
            tower.cooldown = Math.max(0, tower.cooldown - dt);
            if (tower.cooldown == 0) attack(tower, field.pads[i][0], field.pads[i][1]);
        }
        if (boss != null && boss.enraged() && !escortsDeployed) {
            escortsDeployed = true;
            robots.add(boss.escort(RobotType.SCOUT, wave));
            robots.add(boss.escort(RobotType.WALKER, wave));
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

    private void spawn() {
        int routeIndex = spawned % field.routes.length;
        RobotType type = RobotType.WALKER;
        if (wave == WAVES && remaining == 1) {
            type = RobotType.BOSS;
            routeIndex = field.routes.length - 1;
        } else if (wave >= 3 && spawned % 4 == 2) {
            type = RobotType.HEAVY;
        } else if (wave >= 2 && spawned % 3 == 1) {
            type = RobotType.SCOUT;
        }
        Robot robot = new Robot(field.routes[routeIndex], type, wave);
        if (type == RobotType.BOSS) boss = robot;
        robots.add(robot);
        remaining--;
        spawned++;
    }

    private void attack(Tower tower, float x, float y) {
        float rangeSquared = tower.range() * tower.range();
        Robot target = null;
        float closestToBeacon = Float.POSITIVE_INFINITY;
        for (Robot robot : robots) {
            if (robot.hp <= 0 || distanceSquared(robot, x, y) > rangeSquared) continue;
            float distance = robot.distanceLeft();
            if (distance < closestToBeacon) {
                closestToBeacon = distance;
                target = robot;
            }
        }
        if (target == null) return;

        fired = true;
        tower.targetX = target.x;
        tower.targetY = target.y;
        tower.aimed = true;
        tower.flash = tower.flashDuration();
        switch (tower.kind) {
            case SLOW:
                for (Robot robot : robots) {
                    if (robot.hp > 0 && distanceSquared(robot, x, y) <= rangeSquared) {
                        robot.slowed = .85f + tower.level * .20f;
                        robot.takeHit(3 + tower.level * 2);
                    }
                }
                tower.cooldown = 1.15f;
                break;
            case MORTAR:
                float radius = 39 + tower.level * 6;
                for (Robot robot : robots) {
                    if (robot.hp > 0 && distanceSquared(robot, target.x, target.y) <= radius * radius) {
                        robot.takeHit(17 + tower.level * 8);
                    }
                }
                tower.cooldown = 1.28f;
                break;
            case RAIL:
                target.takeHit(37 + tower.level * 19);
                tower.cooldown = 1.56f - tower.level * .11f;
                break;
            case TURRET:
                target.takeHit(9 + tower.level * 7);
                tower.cooldown = .62f - tower.level * .09f;
                break;
        }
    }

    private float distanceSquared(Robot robot, float x, float y) {
        float dx = robot.x - x;
        float dy = robot.y - y;
        return dx * dx + dy * dy;
    }
}
