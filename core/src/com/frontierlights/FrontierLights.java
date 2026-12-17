package com.frontierlights;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import static com.frontierlights.Defense.PADS;

public final class FrontierLights extends ApplicationAdapter {
    private static final int WIDTH = 560;
    private static final int HEIGHT = 800;
    private static final Color SEA = Color.valueOf("0A202A");
    private static final Color PANEL = Color.valueOf("102D36");
    private static final Color PATH = Color.valueOf("345259");
    private static final Color INK = Color.valueOf("E2F3ED");
    private static final Color MUTED = Color.valueOf("9CBABD");
    private static final Color MINT = Color.valueOf("9BE4B5");
    private static final Color GOLD = Color.valueOf("FFCE77");
    private static final Color RED = Color.valueOf("F59380");

    private final FitViewport viewport = new FitViewport(WIDTH, HEIGHT);
    private final Vector2 touch = new Vector2();
    private final GlyphLayout labelLayout = new GlyphLayout();
    private final Coast coast = new Coast();
    private final RobotArt robotArt = new RobotArt();
    private Defense game = new Defense();
    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;
    private Defense.Kind buildKind = Defense.Kind.TURRET;
    private int selected = -1;
    private boolean paused;
    private float mapTime;
    private String notice = "";

    @Override public void create() {
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = createFont();
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchUp(int x, int y, int pointer, int button) {
                if (pointer != 0) return false;
                viewport.unproject(touch.set(x, y));
                if (touch.x < 0 || touch.x > WIDTH || touch.y < 0 || touch.y > HEIGHT) return false;
                tap(touch.x, touch.y);
                return true;
            }

            @Override public boolean keyDown(int key) {
                if (key == Input.Keys.P || key == Input.Keys.ESCAPE || key == Input.Keys.BACK) {
                    if (game.phase == Defense.Phase.WAVE) paused = !paused;
                    return true;
                }
                return false;
            }
        });
    }

    private BitmapFont createFont() {
        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("fonts/GolosText.ttf"));
        try {
            FreeTypeFontGenerator.FreeTypeFontParameter style =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
            style.size = 21;
            style.characters +=
                "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя";
            style.minFilter = Texture.TextureFilter.Linear;
            style.magFilter = Texture.TextureFilter.Linear;
            return generator.generateFont(style);
        } finally {
            generator.dispose();
        }
    }

    private void tap(float x, float y) {
        if (game.phase == Defense.Phase.WIN || game.phase == Defense.Phase.LOSS) {
            if (inside(x, y, 132, 313, 296, 57)) {
                game = new Defense();
                selected = -1;
                notice = "";
            }
            return;
        }
        if (game.phase == Defense.Phase.WAVE) {
            if (paused || inside(x, y, 457, 739, 81, 43)) paused = !paused;
            return;
        }

        if (inside(x, y, 22, 79, 159, 49)) {
            buildKind = Defense.Kind.TURRET;
            selected = -1;
            notice = "Нажмите на свободную площадку.";
        } else if (inside(x, y, 190, 79, 159, 49)) {
            buildKind = Defense.Kind.SLOW;
            selected = -1;
            notice = "Ловушки замедляют роботов поблизости.";
        } else if (inside(x, y, 358, 79, 180, 49)) {
            if (selected >= 0) {
                notice = game.upgrade(selected) ? "Улучшение установлено." : "Улучшение недоступно.";
            } else {
                notice = game.repair() ? "Маяк отремонтирован." : "Ремонт повреждённого маяка стоит 25 деталей.";
            }
        } else if (inside(x, y, 22, 18, 516, 46)) {
            notice = "";
            selected = -1;
            game.startWave();
        } else {
            for (int i = 0; i < PADS.length; i++) {
                float dx = PADS[i][0] - x;
                float dy = PADS[i][1] - y;
                if (dx * dx + dy * dy > 30 * 30) continue;
                if (game.towers[i] == null) {
                    notice = game.place(i, buildKind) ? "Установка готова." : "Не хватает деталей.";
                }
                selected = game.towers[i] == null ? -1 : i;
                return;
            }
            selected = -1;
        }
    }

    private boolean inside(float x, float y, int left, int bottom, int width, int height) {
        return x >= left && x <= left + width && y >= bottom && y <= bottom + height;
    }

    @Override public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void pause() {
        if (game.phase == Defense.Phase.WAVE) paused = true;
    }

    @Override public void render() {
        if (!paused) {
            float delta = Math.min(Gdx.graphics.getDeltaTime(), .05f);
            game.update(delta);
            mapTime = (mapTime + delta) % 600;
        }
        ScreenUtils.clear(SEA.r, SEA.g, SEA.b, 1);
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        coast.draw(shapes, mapTime);
        drawSelectedRange();
        drawTowers();
        for (Defense.Robot robot : game.robots) robotArt.draw(shapes, robot);
        for (Defense.Impact impact : game.impacts) robotArt.drawImpact(shapes, impact);
        drawControls();
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        drawLabels();
        batch.end();

        if (paused || game.phase == Defense.Phase.WIN || game.phase == Defense.Phase.LOSS) drawOverlay();
    }

    private void drawSelectedRange() {
        if (selected < 0 || game.phase != Defense.Phase.BUILD) return;
        Defense.Tower tower = game.towers[selected];
        Color rangeColor = tower.kind == Defense.Kind.TURRET ? GOLD : MINT;
        shapes.setColor(rangeColor.r, rangeColor.g, rangeColor.b, .15f);
        shapes.circle(PADS[selected][0], PADS[selected][1], tower.range(), 48);
    }

    private void drawTowers() {
        for (int i = 0; i < PADS.length; i++) {
            Defense.Tower tower = game.towers[i];
            float x = PADS[i][0], y = PADS[i][1];
            shapes.setColor(selected == i ? INK : PATH);
            shapes.circle(x, y, 23, 24);
            shapes.setColor(PANEL);
            shapes.circle(x, y, 20, 24);
            if (tower == null) {
                shapes.setColor(MUTED);
                shapes.rect(x - 7, y - 1, 14, 2);
                shapes.rect(x - 1, y - 7, 2, 14);
                continue;
            }

            Color color = tower.kind == Defense.Kind.TURRET ? GOLD : MINT;
            shapes.setColor(color);
            if (tower.kind == Defense.Kind.TURRET) {
                shapes.circle(x, y, 11, 16);
                float dx = tower.targetX - x;
                float dy = tower.targetY - y;
                float length = (float) Math.hypot(dx, dy);
                if (tower.aimed && length > .01f) {
                    shapes.rectLine(x, y, x + dx / length * 20, y + dy / length * 20, 6);
                    if (tower.flash > 0) {
                        shapes.setColor(1f, .77f, .43f, tower.flash / .12f);
                        shapes.rectLine(x, y, tower.targetX, tower.targetY, 2.5f);
                        shapes.setColor(color);
                    }
                } else {
                    shapes.rect(x - 3, y + 5, 6, 12);
                }
            } else {
                shapes.triangle(x - 12, y - 8, x + 12, y - 8, x, y + 13);
                if (tower.flash > 0) {
                    float radius = 20 + (1f - tower.flash / .25f) * tower.range();
                    for (int dot = 0; dot < 16; dot++) {
                        double angle = dot * Math.PI / 8;
                        shapes.circle(x + (float) Math.cos(angle) * radius,
                            y + (float) Math.sin(angle) * radius, 2, 8);
                    }
                }
            }
            for (int level = 0; level < tower.level; level++) shapes.rect(x - 9 + level * 7, y - 17, 4, 3);
        }
    }

    private void drawControls() {
        shapes.setColor(PANEL);
        shapes.rect(0, 705, WIDTH, 95);
        shapes.rect(0, 0, WIDTH, 155);
        shapes.setColor(PATH);
        shapes.rect(0, 704, WIDTH, 2);
        shapes.rect(0, 154, WIDTH, 2);
        shapes.setColor(game.hull > 4 ? MINT : RED);
        shapes.rect(22, 714, 150 * game.hull / (float) Defense.MAX_HULL, 3);

        if (game.phase == Defense.Phase.BUILD) {
            button(22, 79, 159, 49, buildKind == Defense.Kind.TURRET ? GOLD : PATH);
            button(190, 79, 159, 49, buildKind == Defense.Kind.SLOW ? MINT : PATH);
            button(358, 79, 180, 49, PATH);
            button(22, 18, 516, 46, MINT);
        } else if (game.phase == Defense.Phase.WAVE) {
            button(457, 739, 81, 43, PATH);
        }
    }

    private void button(int x, int y, int width, int height, Color color) {
        shapes.setColor(SEA);
        shapes.rect(x, y - 3, width, height);
        shapes.setColor(color);
        shapes.rect(x, y, width, height);
    }

    private void drawLabels() {
        label("ОГНИ РУБЕЖА", 22, 782, 420, Align.left, 1.65f, INK);
        label("МАЯК  " + game.hull + "/" + Defense.MAX_HULL, 22, 741, 150, Align.left, 1.15f, INK);
        label("ДЕТАЛИ  " + game.credits, 184, 741, 120, Align.left, 1.15f, GOLD);
        label("ВОЛНА  " + game.wave + "/" + Defense.WAVES,
            321, 741, 120, Align.left, 1.15f, INK);
        label("МАЯК", 467, 585, 100, Align.center, 1f, INK);

        if (game.phase == Defense.Phase.WAVE) {
            label("ПАУЗА", 457, 767, 81, Align.center, 1f, INK);
            label("РОБОТОВ ОСТАЛОСЬ  " + game.enemiesLeft(), 22, 101, 516, Align.center, 1.4f, MINT);
            label("Стройте и улучшайте оборону между волнами.", 22, 67, 516, Align.center, 1f, MUTED);
            return;
        }

        if (game.phase != Defense.Phase.BUILD) return;
        String help = notice.isEmpty() ? "Выберите установку и свободную площадку." : notice;
        label(help, 22, 148, 516, Align.center, 1.05f, INK);
        label("ТУРЕЛЬ  45", 22, 110, 159, Align.center, 1.13f,
            buildKind == Defense.Kind.TURRET ? SEA : INK);
        label("ЛОВУШКА  30", 190, 110, 159, Align.center, 1.13f,
            buildKind == Defense.Kind.SLOW ? SEA : INK);

        Defense.Tower tower = selected < 0 ? null : game.towers[selected];
        String action = tower == null ? "РЕМОНТ  25" :
            tower.level == 3 ? "МАКС. УРОВЕНЬ" : "УЛУЧШИТЬ  " + tower.upgradePrice();
        label(action, 358, 110, 180, Align.center, 1.10f, INK);
        label("НАЧАТЬ ВОЛНУ " + (game.wave + 1), 22, 49, 516, Align.center, 1.25f, SEA);
    }

    private void drawOverlay() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0, 0, 0, .66f);
        shapes.rect(0, 0, WIDTH, HEIGHT);
        shapes.setColor(PANEL);
        shapes.rect(66, 284, 428, 227);
        button(132, 313, 296, 57, MINT);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        String title = paused ? "ПАУЗА" : game.phase == Defense.Phase.WIN ? "МАЯК ЗАЩИЩЁН" : "МАЯК ПОТЕРЯН";
        label(title, 66, 463, 428, Align.center, 1.85f, INK);
        String subtitle = paused ? "Нажмите, чтобы вернуться в игру." :
            game.phase == Defense.Phase.WIN ? "Все восемь волн отражены." : "Поражение. Волна " + game.wave + ".";
        label(subtitle, 66, 416, 428, Align.center, 1.15f, MUTED);
        label(paused ? "ПРОДОЛЖИТЬ" : "ИГРАТЬ СНОВА", 132, 348, 296, Align.center, 1.3f, SEA);
        batch.end();
    }

    private void label(String text, float x, float y, float width, int alignment, float size, Color color) {
        font.getData().setScale(size);
        labelLayout.setText(font, text, color, 0, Align.left, false);
        if (labelLayout.width > width) {
            font.getData().setScale(size * width / labelLayout.width);
            labelLayout.setText(font, text, color, 0, Align.left, false);
        }
        float left = alignment == Align.center ? x + (width - labelLayout.width) / 2f : x;
        font.draw(batch, labelLayout, left, y);
    }

    @Override public void dispose() {
        font.dispose();
        batch.dispose();
        shapes.dispose();
    }
}
