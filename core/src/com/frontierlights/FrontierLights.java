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

public final class FrontierLights extends ApplicationAdapter {
    private enum Page { HOME, GUIDE, SETTINGS, MAPS, GAME }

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
    private static final Color ORANGE = Color.valueOf("F6A373");
    private static final Color BLUE = Color.valueOf("99D3FF");
    private static final int BUILD_Y = 78;
    private static final int BUILD_HEIGHT = 46;
    private static final int BUILD_WIDTH = 123;
    private static final int MAP_BUTTON_GAP = 8;
    private static final int MAP_BUTTON_WIDTH = (516 - (Battlefield.ALL.length - 1) * MAP_BUTTON_GAP)
        / Battlefield.ALL.length;
    private static final int ACTION_WIDTH = 180;
    private static final int START_X = 212;
    private static final int START_WIDTH = 326;
    private static final int HOME_X = 39;
    private static final int HOME_WIDTH = 482;
    private static final int PLAY_Y = 129;
    private static final int GUIDE_Y = 56;
    private static final int HOME_BUTTON_HEIGHT = 58;
    private static final int SECONDARY_WIDTH = 234;
    private static final int SETTINGS_X = 287;
    private static final int AUDIO_ROW_X = 64;
    private static final int AUDIO_ROW_WIDTH = 432;
    private static final int AUDIO_ROW_HEIGHT = 76;
    private static final int MUSIC_Y = 460;
    private static final int EFFECTS_Y = 357;

    private final FitViewport viewport = new FitViewport(WIDTH, HEIGHT);
    private final Vector2 touch = new Vector2();
    private final GlyphLayout labelLayout = new GlyphLayout();
    private final Coast coast = new Coast();
    private final HarborTitle harborTitle = new HarborTitle();
    private final RobotArt robotArt = new RobotArt();
    private Defense game = new Defense(Battlefield.COAST);
    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;
    private BitmapFont titleFont;
    private GameAudio audio;
    private Defense.Kind buildKind = Defense.Kind.TURRET;
    private int selected = -1;
    private boolean paused;
    private boolean confirmExit;
    private Page page = Page.HOME;
    private float mapTime;
    private String notice = "";

    @Override public void create() {
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        createFonts();
        audio = new GameAudio();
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
                if (key == Input.Keys.ESCAPE || key == Input.Keys.BACK) {
                    if (page == Page.GUIDE || page == Page.MAPS || page == Page.SETTINGS) page = Page.HOME;
                    else if (page == Page.GAME && confirmExit) confirmExit = false;
                    else if (page == Page.GAME && game.phase == Defense.Phase.WAVE) paused = !paused;
                    else if (page == Page.HOME) Gdx.app.exit();
                    return true;
                }
                if (key == Input.Keys.P && page == Page.GAME && game.phase == Defense.Phase.WAVE) {
                    if (confirmExit) confirmExit = false;
                    else paused = !paused;
                    return true;
                }
                return false;
            }
        });
    }

    private void createFonts() {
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
            font = generator.generateFont(style);
            style.size = 72;
            style.characters = " ОГНИРУБЕЖА";
            titleFont = generator.generateFont(style);
        } finally {
            generator.dispose();
        }
    }

    private void tap(float x, float y) {
        if (page == Page.HOME) {
            if (inside(x, y, HOME_X, PLAY_Y, HOME_WIDTH, HOME_BUTTON_HEIGHT)) page = Page.MAPS;
            else if (inside(x, y, HOME_X, GUIDE_Y, SECONDARY_WIDTH, HOME_BUTTON_HEIGHT)) page = Page.GUIDE;
            else if (inside(x, y, SETTINGS_X, GUIDE_Y, SECONDARY_WIDTH, HOME_BUTTON_HEIGHT)) page = Page.SETTINGS;
            return;
        }
        if (page == Page.GUIDE) {
            if (inside(x, y, HOME_X, GUIDE_Y, HOME_WIDTH, HOME_BUTTON_HEIGHT)) page = Page.HOME;
            return;
        }
        if (page == Page.SETTINGS) {
            if (inside(x, y, AUDIO_ROW_X, MUSIC_Y, AUDIO_ROW_WIDTH, AUDIO_ROW_HEIGHT)) audio.toggleMusic();
            else if (inside(x, y, AUDIO_ROW_X, EFFECTS_Y, AUDIO_ROW_WIDTH, AUDIO_ROW_HEIGHT)) audio.toggleEffects();
            else if (inside(x, y, HOME_X, GUIDE_Y, HOME_WIDTH, HOME_BUTTON_HEIGHT)) page = Page.HOME;
            return;
        }
        if (page == Page.MAPS) {
            for (Battlefield field : Battlefield.ALL) {
                if (inside(x, y, mapButtonX(field), BUILD_Y, MAP_BUTTON_WIDTH, BUILD_HEIGHT)) {
                    if (game.field != field) game = new Defense(field);
                    return;
                }
            }
            if (inside(x, y, START_X, 18, START_WIDTH, 46)) page = Page.GAME;
            else if (inside(x, y, 22, 18, ACTION_WIDTH, 46)) page = Page.HOME;
            return;
        }
        if (game.phase == Defense.Phase.WIN || game.phase == Defense.Phase.LOSS) {
            if (inside(x, y, 84, 313, 170, 57) || inside(x, y, 266, 313, 210, 57)) {
                resetMatch(x < 260 ? Page.HOME : Page.MAPS);
            }
            return;
        }
        if (paused) {
            if (inside(x, y, 84, 313, 170, 57)) {
                if (confirmExit) confirmExit = false;
                else confirmExit = true;
            } else if (inside(x, y, 266, 313, 210, 57)) {
                if (confirmExit) resetMatch(Page.HOME);
                else paused = false;
            }
            return;
        }
        if (game.phase == Defense.Phase.WAVE) {
            if (inside(x, y, 457, 739, 81, 43)) paused = true;
            return;
        }

        for (Defense.Kind kind : Defense.Kind.ALL) {
            if (inside(x, y, buildButtonX(kind), BUILD_Y, BUILD_WIDTH, BUILD_HEIGHT)) {
                buildKind = kind;
                selected = -1;
                notice = kind.description;
                return;
            }
        }
        if (inside(x, y, 22, 18, ACTION_WIDTH, 46)) {
            if (selected >= 0) {
                boolean upgraded = game.upgrade(selected);
                if (upgraded) audio.placed();
                notice = upgraded ? "Улучшение установлено." : "Улучшение недоступно.";
            } else {
                boolean repaired = game.repair();
                if (repaired) audio.placed();
                notice = repaired ? "Маяк отремонтирован." : "Ремонт повреждённого маяка стоит 25 деталей.";
            }
        } else if (inside(x, y, START_X, 18, START_WIDTH, 46)) {
            notice = "";
            selected = -1;
            game.startWave();
            audio.waveStarted();
        } else {
            for (int i = 0; i < game.field.pads.length; i++) {
                float dx = game.field.pads[i][0] - x;
                float dy = game.field.pads[i][1] - y;
                if (dx * dx + dy * dy > 30 * 30) continue;
                if (game.towers[i] == null) {
                    boolean placed = game.place(i, buildKind);
                    if (placed) audio.placed();
                    notice = placed ? "Установка готова." : "Не хватает деталей.";
                }
                selected = game.towers[i] == null ? -1 : i;
                return;
            }
            selected = -1;
        }
    }

    private void resetMatch(Page nextPage) {
        game = new Defense(game.field);
        page = nextPage;
        paused = false;
        confirmExit = false;
        buildKind = Defense.Kind.TURRET;
        selected = -1;
        notice = "";
    }

    private int mapButtonX(Battlefield field) {
        return 22 + field.ordinal() * (MAP_BUTTON_WIDTH + MAP_BUTTON_GAP);
    }

    private void drawFrontPage() {
        harborTitle.draw(shapes, mapTime);
        shapes.setColor(SEA);
        shapes.rect(0, 0, WIDTH, 220);
        if (page == Page.HOME) {
            button(HOME_X, PLAY_Y, HOME_WIDTH, HOME_BUTTON_HEIGHT, MINT);
            button(HOME_X, GUIDE_Y, SECONDARY_WIDTH, HOME_BUTTON_HEIGHT, PATH);
            button(SETTINGS_X, GUIDE_Y, SECONDARY_WIDTH, HOME_BUTTON_HEIGHT, PATH);
        } else if (page == Page.SETTINGS) {
            shapes.setColor(PANEL);
            shapes.rect(HOME_X, 295, HOME_WIDTH, 355);
            audioRow(MUSIC_Y, audio.musicEnabled());
            audioRow(EFFECTS_Y, audio.effectsEnabled());
            button(HOME_X, GUIDE_Y, HOME_WIDTH, HOME_BUTTON_HEIGHT, MINT);
        } else {
            shapes.setColor(PANEL);
            shapes.rect(HOME_X, 150, HOME_WIDTH, 580);
            button(HOME_X, GUIDE_Y, HOME_WIDTH, HOME_BUTTON_HEIGHT, MINT);
        }
    }

    private void audioRow(int y, boolean enabled) {
        shapes.setColor(PATH);
        shapes.rect(AUDIO_ROW_X, y, AUDIO_ROW_WIDTH, AUDIO_ROW_HEIGHT);
        shapes.setColor(enabled ? MINT : SEA);
        shapes.rect(393, y + 20, 86, 36);
    }

    private void drawFrontPageLabels() {
        if (page == Page.HOME) {
            label(titleFont, "ОГНИ", HOME_X, 771, HOME_WIDTH, Align.left, 1, INK);
            label(titleFont, "РУБЕЖА", HOME_X, 701, HOME_WIDTH, Align.left, 1, GOLD);
            label("Защити маяк от роботов", HOME_X + 2, 626, HOME_WIDTH - 4, Align.left, 1.15f, INK);
            label("ИГРАТЬ", HOME_X, PLAY_Y + 38, HOME_WIDTH, Align.center, 1.55f, SEA);
            label("КАК ИГРАТЬ", HOME_X, GUIDE_Y + 37, SECONDARY_WIDTH, Align.center, 1.26f, INK);
            label("НАСТРОЙКИ", SETTINGS_X, GUIDE_Y + 37, SECONDARY_WIDTH, Align.center, 1.26f, INK);
            return;
        }

        if (page == Page.SETTINGS) {
            label("НАСТРОЙКИ", HOME_X, 614, HOME_WIDTH, Align.center, 1.9f, INK);
            audioLabel("МУЗЫКА", "Фоновая музыка", MUSIC_Y, audio.musicEnabled());
            audioLabel("ЗВУКИ", "Выстрелы и игровые сигналы", EFFECTS_Y, audio.effectsEnabled());
            label("В ГЛАВНОЕ МЕНЮ", HOME_X, GUIDE_Y + 37, HOME_WIDTH, Align.center, 1.25f, SEA);
            return;
        }

        label("КАК ИГРАТЬ", HOME_X, 696, HOME_WIDTH, Align.center, 1.9f, INK);
        guideStep("Построй оборону", "Выбери установку и нажми на свободную",
            "площадку вдоль маршрута.", 618);
        guideStep("Начни волну", "Установки атакуют сами. Останови роботов,",
            "пока они не добрались до маяка.", 508);
        guideStep("Трать детали между волнами", "За уничтоженных роботов дают детали.",
            "Улучшай установки или ремонтируй маяк.", 398);
        guideStep("Дойди до восьмой волны", "Победи Бастиона. При половине прочности",
            "он ускоряется и зовёт подкрепление.", 288);
        label("В ГЛАВНОЕ МЕНЮ", HOME_X, GUIDE_Y + 37, HOME_WIDTH, Align.center, 1.25f, SEA);
    }

    private void audioLabel(String title, String detail, int y, boolean enabled) {
        label(title, 82, y + 57, 295, Align.left, 1.2f, INK);
        label(detail, 82, y + 30, 295, Align.left, .92f, INK);
        label(enabled ? "ВКЛ." : "ВЫКЛ.", 393, y + 46, 86, Align.center, 1.05f, enabled ? SEA : INK);
    }

    private void guideStep(String heading, String lineOne, String lineTwo, int top) {
        int x = HOME_X + 25;
        int width = HOME_WIDTH - 50;
        label(heading, x, top, width, Align.left, 1.25f, GOLD);
        label(lineOne, x, top - 36, width, Align.left, 1.04f, INK);
        label(lineTwo, x, top - 62, width, Align.left, 1.04f, INK);
    }

    private int buildButtonX(Defense.Kind kind) {
        return 22 + kind.ordinal() * 131;
    }

    private Color towerColor(Defense.Kind kind) {
        switch (kind) {
            case SLOW: return MINT;
            case MORTAR: return ORANGE;
            case RAIL: return BLUE;
            default: return GOLD;
        }
    }

    private boolean inside(float x, float y, int left, int bottom, int width, int height) {
        return x >= left && x <= left + width && y >= bottom && y <= bottom + height;
    }

    @Override public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void pause() {
        audio.pause();
        if (page == Page.GAME && game.phase == Defense.Phase.WAVE) paused = true;
    }

    @Override public void resume() {
        audio.resume();
    }

    @Override public void render() {
        if (!paused) {
            float delta = Math.min(Gdx.graphics.getDeltaTime(), .05f);
            audio.update(delta);
            if (page == Page.GAME) {
                int hull = game.hull;
                game.update(delta);
                if (game.fired) audio.fired();
                if (game.hull < hull) audio.beaconHit();
            }
            mapTime = (mapTime + delta) % 600;
        }
        audio.setBattleMix(page == Page.GAME && game.phase == Defense.Phase.WAVE && !paused);
        ScreenUtils.clear(SEA.r, SEA.g, SEA.b, 1);
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        boolean frontPage = page == Page.HOME || page == Page.GUIDE || page == Page.SETTINGS;
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (frontPage) {
            drawFrontPage();
        } else {
            coast.draw(shapes, game.field, mapTime);
            drawSelectedRange();
            drawTowers();
            for (Defense.Robot robot : game.robots) robotArt.draw(shapes, robot);
            for (Defense.Impact impact : game.impacts) robotArt.drawImpact(shapes, impact);
            drawControls();
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        if (frontPage) drawFrontPageLabels();
        else drawLabels();
        batch.end();

        if (page == Page.GAME && (paused || game.phase == Defense.Phase.WIN || game.phase == Defense.Phase.LOSS)) {
            drawOverlay();
        }
    }

    private void drawSelectedRange() {
        if (selected < 0 || game.phase != Defense.Phase.BUILD) return;
        Defense.Tower tower = game.towers[selected];
        Color rangeColor = towerColor(tower.kind);
        shapes.setColor(rangeColor.r, rangeColor.g, rangeColor.b, .15f);
        shapes.circle(game.field.pads[selected][0], game.field.pads[selected][1], tower.range(), 48);
    }

    private void drawTowers() {
        for (int i = 0; i < game.field.pads.length; i++) {
            Defense.Tower tower = game.towers[i];
            float x = game.field.pads[i][0], y = game.field.pads[i][1];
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

            Color color = towerColor(tower.kind);
            shapes.setColor(color);
            if (tower.kind == Defense.Kind.SLOW) {
                shapes.triangle(x - 12, y - 8, x + 12, y - 8, x, y + 13);
                if (tower.flash > 0) {
                    float radius = 20 + (1f - tower.flash / tower.flashDuration()) * tower.range();
                    for (int dot = 0; dot < 16; dot++) {
                        double angle = dot * Math.PI / 8;
                        shapes.circle(x + (float) Math.cos(angle) * radius,
                            y + (float) Math.sin(angle) * radius, 2, 8);
                    }
                }
            } else {
                shapes.circle(x, y, 11, tower.kind == Defense.Kind.TURRET ? 16 : 6);
                float dx = tower.targetX - x;
                float dy = tower.targetY - y;
                float length = (float) Math.hypot(dx, dy);
                if (tower.aimed && length > .01f) {
                    float barrel = tower.kind == Defense.Kind.RAIL ? 25 : 20;
                    shapes.rectLine(x, y, x + dx / length * barrel, y + dy / length * barrel, 6);
                    if (tower.flash > 0) {
                        float fade = tower.flash / tower.flashDuration();
                        shapes.setColor(color.r, color.g, color.b, fade);
                        if (tower.kind == Defense.Kind.MORTAR) {
                            shapes.circle(tower.targetX, tower.targetY, 7 + (1 - fade) * 44, 24);
                        } else {
                            float beam = tower.kind == Defense.Kind.RAIL ? 5 : 2.5f;
                            shapes.rectLine(x, y, tower.targetX, tower.targetY, beam);
                        }
                        shapes.setColor(color);
                    }
                } else {
                    shapes.rect(x - 3, y + 5, 6, 12);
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

        if (page == Page.MAPS) {
            for (Battlefield field : Battlefield.ALL) {
                button(mapButtonX(field), BUILD_Y, MAP_BUTTON_WIDTH, BUILD_HEIGHT, field == game.field ? GOLD : PATH);
            }
            button(22, 18, ACTION_WIDTH, 46, PATH);
            button(START_X, 18, START_WIDTH, 46, MINT);
        } else if (game.phase == Defense.Phase.BUILD) {
            for (Defense.Kind kind : Defense.Kind.ALL) {
                button(buildButtonX(kind), BUILD_Y, BUILD_WIDTH, BUILD_HEIGHT, buildKind == kind ? towerColor(kind) : PATH);
            }
            button(22, 18, ACTION_WIDTH, 46, PATH);
            button(START_X, 18, START_WIDTH, 46, MINT);
        } else if (game.phase == Defense.Phase.WAVE) {
            button(457, 739, 81, 43, PATH);
            if (bossVisible()) {
                shapes.setColor(SEA);
                shapes.rect(68, 34, 424, 13);
                shapes.setColor(game.boss.enraged() ? ORANGE : RED);
                shapes.rect(68, 34, 424 * (game.boss.hp / game.boss.maxHp), 13);
            }
        }
    }

    private boolean bossVisible() {
        return game.boss != null && game.boss.hp > 0;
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
        String header = page == Page.MAPS ? game.field.name : "ВОЛНА  " + game.wave + "/" + Defense.WAVES;
        label(header, 321, 741, page == Page.MAPS ? 215 : 120, Align.left, 1.15f, INK);
        label("МАЯК", 467, 585, 100, Align.center, 1f, INK);

        if (page == Page.MAPS) {
            label(game.field.description, 22, 148, 516, Align.center, 1.05f, INK);
            for (Battlefield field : Battlefield.ALL) {
                label(field.name, mapButtonX(field) + 4, 108, MAP_BUTTON_WIDTH - 8, Align.center, 1.05f,
                    field == game.field ? SEA : INK);
            }
            label("НАЗАД", 22, 49, ACTION_WIDTH, Align.center, 1.12f, INK);
            label("ИГРАТЬ НА ЭТОЙ КАРТЕ", START_X + 5, 49, START_WIDTH - 10, Align.center, 1.15f, SEA);
            return;
        }

        if (game.phase == Defense.Phase.WAVE) {
            label("ПАУЗА", 457, 767, 81, Align.center, 1f, INK);
            label("РОБОТОВ ОСТАЛОСЬ  " + game.enemiesLeft(), 22, 113, 516, Align.center, 1.4f, MINT);
            String status = game.wave == Defense.WAVES ? "Бастион идёт в последней группе." :
                "Стройте и улучшайте оборону между волнами.";
            if (game.boss != null) {
                status = !bossVisible() ? "Бастион уничтожен." :
                    game.boss.enraged() ? "БАСТИОН  •  УСКОРЕНИЕ" : "БАСТИОН";
            }
            label(status, 22, 76, 516, Align.center, 1.1f, bossVisible() ? ORANGE : MUTED);
            return;
        }

        if (game.phase != Defense.Phase.BUILD) return;
        String help = notice.isEmpty() ? "Выберите установку и свободную площадку." : notice;
        label(help, 22, 148, 516, Align.center, 1.05f, INK);
        for (Defense.Kind kind : Defense.Kind.ALL) {
            int x = buildButtonX(kind);
            Color color = buildKind == kind ? SEA : INK;
            label(kind.name, x + 5, 116, BUILD_WIDTH - 10, Align.center, 1.05f, color);
            label(Integer.toString(kind.cost), x + 5, 94, BUILD_WIDTH - 10, Align.center, .89f, color);
        }

        Defense.Tower tower = selected < 0 ? null : game.towers[selected];
        String action = tower == null ? "РЕМОНТ  25" :
            tower.level == 3 ? "МАКС. УРОВЕНЬ" : "УЛУЧШИТЬ  " + tower.upgradePrice();
        label(action, 26, 48, ACTION_WIDTH - 8, Align.center, 1.05f, INK);
        String nextWave = game.wave == Defense.WAVES - 1 ? "ВОЛНА 8  •  БАСТИОН" : "НАЧАТЬ ВОЛНУ " + (game.wave + 1);
        label(nextWave, START_X + 5, 49, START_WIDTH - 10, Align.center, 1.25f, SEA);
    }

    private void drawOverlay() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0, 0, 0, .66f);
        shapes.rect(0, 0, WIDTH, HEIGHT);
        shapes.setColor(PANEL);
        shapes.rect(66, 284, 428, 227);
        button(84, 313, 170, 57, PATH);
        button(266, 313, 210, 57, confirmExit ? RED : MINT);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        String title = confirmExit ? "ВЫЙТИ ИЗ ПАРТИИ?" : paused ? "ПАУЗА" :
            game.phase == Defense.Phase.WIN ? "МАЯК ЗАЩИЩЁН" : "МАЯК ПОТЕРЯН";
        label(title, 66, 463, 428, Align.center, 1.85f, INK);
        String subtitle = confirmExit ? "Текущая партия завершится." : paused ? "Волна продолжится с этого места." :
            game.phase == Defense.Phase.WIN ? "Все восемь волн отражены." : "Поражение. Волна " + game.wave + ".";
        label(subtitle, 66, 416, 428, Align.center, 1.15f, MUTED);
        label(confirmExit ? "ОТМЕНА" : "В МЕНЮ", 88, 348, 162, Align.center, 1.1f, INK);
        String action = confirmExit ? "ВЫЙТИ" : paused ? "ПРОДОЛЖИТЬ" : "К ВЫБОРУ КАРТЫ";
        label(action, 271, 348, 200, Align.center, 1.1f, SEA);
        batch.end();
    }

    private void label(String text, float x, float y, float width, int alignment, float size, Color color) {
        label(font, text, x, y, width, alignment, size, color);
    }

    private void label(BitmapFont typeface, String text, float x, float y, float width,
                       int alignment, float size, Color color) {
        typeface.getData().setScale(size);
        labelLayout.setText(typeface, text, color, 0, Align.left, false);
        if (labelLayout.width > width) {
            typeface.getData().setScale(size * width / labelLayout.width);
            labelLayout.setText(typeface, text, color, 0, Align.left, false);
        }
        float left = alignment == Align.center ? x + (width - labelLayout.width) / 2f : x;
        typeface.draw(batch, labelLayout, left, y);
    }

    @Override public void dispose() {
        audio.dispose();
        titleFont.dispose();
        font.dispose();
        batch.dispose();
        shapes.dispose();
    }
}
