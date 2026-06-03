package pl.aleksy.rpg;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.MathUtils;
import entity.Hero;

public class MainGame extends ApplicationAdapter {
    private SpriteBatch batch;
    private BitmapFont font;

    private Texture menuBg;
    private Texture arenaBg;

    private Texture txTank;
    private Texture txAssassin;
    private Texture txWarrior;
    private Texture txMage;
    private Texture txPaladin;

    private Texture btnFast;
    private Texture btnClassic;
    private Texture btnFinish;

    private Hero[] bohaterowie;
    private float[] szanseNaWygrana;

    private com.badlogic.gdx.graphics.glutils.ShapeRenderer shapeRenderer;
    private Hero liveA, liveB;

    private float turnTimer = 0;
    private float timeBetweenTurns = 0.8f;
    private float loadingTimer = 0;

    public enum GameState {
        MENU, LOADING, WYNIKI_SZYBKA, GRA_KLASYCZNA, WYNIKI_KLASYCZNA
    }

    private GameState currentState = GameState.MENU;

    @Override
    public void create() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.4f);
        shapeRenderer = new com.badlogic.gdx.graphics.glutils.ShapeRenderer();

        menuBg = new Texture("menu_bg.png");
        arenaBg = new Texture("arena_bg.png");

        txTank = new Texture("tank.png");
        txAssassin = new Texture("assassin.png");
        txWarrior = new Texture("warrior.png");
        txMage = new Texture("mage.png");
        txPaladin = new Texture("paladin.png");

        btnFast = new Texture("btn_fast.png");
        btnClassic = new Texture("btn_classic.png");
        btnFinish = new Texture("btn_finish.png");

        zainicjalizujBazeBohaterów();
        uruchomSymulacjeTurnieju();
        losujNowaWalke();
    }

    private void zainicjalizujBazeBohaterów() {
        bohaterowie = new Hero[20];
        szanseNaWygrana = new float[20];

        bohaterowie[0] = new Hero("Thorin (Tank)", 200, 0, 12, 4, 10, 12);
        bohaterowie[1] = new Hero("Legolas (Zabojca)", 110, 0, 8, 22, 16, 3);
        bohaterowie[2] = new Hero("Gimli (Berzerker)", 160, 0, 18, 6, 18, 5);
        bohaterowie[3] = new Hero("Aragorn (Paladyn)", 150, 0, 14, 10, 12, 8);
        bohaterowie[4] = new Hero("Gandalf (Battlemage)", 120, 50, 10, 12, 20, 4);
        bohaterowie[5] = new Hero("Conan (Barbarzynca)", 180, 0, 20, 8, 14, 2);
        bohaterowie[6] = new Hero("Boromir (Rycerz)", 160, 0, 15, 7, 11, 9);
        bohaterowie[7] = new Hero("Robin (Lucznik)", 115, 0, 9, 19, 14, 4);
        bohaterowie[8] = new Hero("Drizzt (Ranger)", 130, 0, 11, 17, 13, 6);
        bohaterowie[9] = new Hero("Arthur (Krol)", 150, 0, 13, 11, 13, 8);
        bohaterowie[10] = new Hero("Uther (Straznik)", 190, 0, 11, 5, 9, 11);
        bohaterowie[11] = new Hero("Altair (Asasyn)", 105, 0, 9, 21, 17, 2);
        bohaterowie[12] = new Hero("Ragnar (Wiking)", 170, 0, 16, 8, 15, 4);
        bohaterowie[13] = new Hero("Geralt (Wiedzmin)", 140, 0, 13, 15, 14, 6);
        bohaterowie[14] = new Hero("Sauron (Czarnoksieznik)", 140, 60, 12, 9, 22, 5);
        bohaterowie[15] = new Hero("Lancelot (Gladiator)", 145, 0, 14, 13, 12, 7);
        bohaterowie[16] = new Hero("Balian (Krzyzowiec)", 155, 0, 12, 9, 11, 9);
        bohaterowie[17] = new Hero("Garona (Lotr)", 110, 0, 10, 20, 15, 3);
        bohaterowie[18] = new Hero("Spartakus (Niewolnik)", 165, 0, 15, 11, 12, 4);
        bohaterowie[19] = new Hero("Joan (Amazonka)", 135, 0, 12, 14, 13, 6);
    }

    private void uruchomSymulacjeTurnieju() {
        int[] wygrane = new int[20];
        int iloscWalkNaPare = 100;

        int lacznaIloscWalkKażdego = 2 * (20 - 1) * iloscWalkNaPare;

        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 20; j++) {
                if (i == j) continue;

                for (int walka = 0; walka < iloscWalkNaPare; walka++) {
                    bohaterowie[i].reset();
                    bohaterowie[j].reset();

                    int licznikTur = 0;
                    while (bohaterowie[i].isAlive() && bohaterowie[j].isAlive() && licznikTur < 200) {
                        if (MathUtils.randomBoolean()) {
                            bohaterowie[i].takeTurn(bohaterowie[j]);
                        } else {
                            bohaterowie[j].takeTurn(bohaterowie[i]);
                        }
                        licznikTur++;
                    }

                    if (bohaterowie[i].isAlive() && !bohaterowie[j].isAlive()) {
                        wygrane[i]++;
                    } else if (bohaterowie[j].isAlive() && !bohaterowie[i].isAlive()) {
                        wygrane[j]++;
                    }
                }
            }
        }

        for (int i = 0; i < 20; i++) {
            szanseNaWygrana[i] = ((float) wygrane[i] / lacznaIloscWalkKażdego) * 100f;
        }
    }

    private void losujNowaWalke() {
        liveA = bohaterowie[MathUtils.random(0, 19)];
        liveB = bohaterowie[MathUtils.random(0, 19)];
        while (liveA == liveB) {
            liveB = bohaterowie[MathUtils.random(0, 19)];
        }
        liveA.reset();
        liveB.reset();
    }

    private Texture pobierzGrafikeKlasy(Hero h) {
        String n = h.getName().toLowerCase();
        if (n.contains("tank") || n.contains("straznik")) return txTank;
        if (n.contains("zabojca") || n.contains("lotr") || n.contains("asasyn") || n.contains("ranger") || n.contains("lucznik")) return txAssassin;
        if (n.contains("berzerker") || n.contains("barbarzynca") || n.contains("wiking") || n.contains("gladiator") || n.contains("niewolnik")) return txWarrior;
        if (n.contains("battlemage") || n.contains("czarnoksieznik")) return txMage;
        return txPaladin;
    }

    private void drawTextWithThickOutline(String text, float x, float y, Color color) {
        font.setColor(Color.BLACK);
        font.draw(batch, text, x - 2, y);
        font.draw(batch, text, x + 2, y);
        font.draw(batch, text, x, y - 2);
        font.draw(batch, text, x, y + 2);
        font.draw(batch, text, x - 2, y - 2);
        font.draw(batch, text, x + 2, y - 2);
        font.draw(batch, text, x - 2, y + 2);
        font.draw(batch, text, x + 2, y + 2);

        font.setColor(color);
        font.draw(batch, text, x, y);
    }

    @Override
    public void render() {
        float mouseX = Gdx.input.getX();
        float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        boolean kliknieto = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);

        ScreenUtils.clear(0, 0, 0, 1f);

        batch.begin();
        switch (currentState) {
            case MENU:
                batch.draw(menuBg, 0, 0, 1280, 720);
                batch.draw(btnFast, 300, 300, 300, 80);
                batch.draw(btnClassic, 680, 300, 300, 80);
                drawTextWithThickOutline("SYMULATOR ARENY RPG ", 480, 550, Color.GOLD);

                if (kliknieto) {
                    if (mouseX >= 300 && mouseX <= 600 && mouseY >= 300 && mouseY <= 380) {
                        loadingTimer = 0;
                        currentState = GameState.LOADING;
                    }
                    if (mouseX >= 680 && mouseX <= 980 && mouseY >= 300 && mouseY <= 380) {
                        currentState = GameState.GRA_KLASYCZNA;
                    }
                }
                break;

            case LOADING:
                batch.draw(menuBg, 0, 0, 1280, 720);
                loadingTimer += Gdx.graphics.getDeltaTime();
                float progress = MathUtils.clamp(loadingTimer / 2.0f, 0f, 1f);

                drawTextWithThickOutline("TRWA SYLMULACJA WALK W TLE...", 480, 400, Color.WHITE);
                drawTextWithThickOutline(String.format("POSTEP: %d%%", (int)(progress * 100)), 580, 340, Color.GOLD);

                if (progress >= 1f) {
                    currentState = GameState.WYNIKI_SZYBKA;
                }
                break;

            case WYNIKI_SZYBKA:
                batch.draw(menuBg, 0, 0, 1280, 720);
                drawTextWithThickOutline("=== OSTATECZNE WYNIKI SZYBKIEJ SYMULACJI ===", 400, 680, Color.GOLD);

                for (int i = 0; i < 20; i++) {
                    String tekst = String.format("%d. %s -> Wygrane na arenie: %.2f%%", (i + 1), bohaterowie[i].getName(), szanseNaWygrana[i]);
                    float colX = (i < 10) ? 150 : 680;
                    float rowY = 600 - ((i % 10) * 45);
                    drawTextWithThickOutline(tekst, colX, rowY, Color.WHITE);
                }
                drawTextWithThickOutline("KLIKNIJ ESC ABY WROCIC DO MENU", 480, 80, Color.GRAY);
                if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) currentState = GameState.MENU;
                break;

            case GRA_KLASYCZNA:
                batch.draw(arenaBg, 0, 0, 1280, 720);
                batch.draw(btnFinish, 950, 80, 300, 80);

                if (Gdx.input.isKeyJustPressed(Input.Keys.S)) {
                    losujNowaWalke();
                    turnTimer = 0;
                }

                if (kliknieto && mouseX >= 950 && mouseX <= 1250 && mouseY >= 80 && mouseY <= 160) {
                    currentState = GameState.WYNIKI_KLASYCZNA;
                }

                if (liveA.isAlive() && liveB.isAlive()) {
                    turnTimer += Gdx.graphics.getDeltaTime();
                    if (turnTimer >= timeBetweenTurns) {
                        if (MathUtils.randomBoolean()) liveA.takeTurn(liveB);
                        else liveB.takeTurn(liveA);
                        turnTimer = 0;
                    }
                } else {
                    turnTimer += Gdx.graphics.getDeltaTime();
                    if (turnTimer > 2.0f) {
                        losujNowaWalke();
                        turnTimer = 0;
                    }
                }

                if (liveA.isAlive()) batch.draw(pobierzGrafikeKlasy(liveA), 250, 200, 160, 160);
                if (liveB.isAlive()) batch.draw(pobierzGrafikeKlasy(liveB), 650, 200, 160, 160);

                drawTextWithThickOutline(liveA.getName(), 250, 415, Color.WHITE);
                drawTextWithThickOutline(liveB.getName(), 650, 415, Color.WHITE);
                drawTextWithThickOutline("[S] - Nastepna walka", 430, 120, Color.GOLD);

                drawTextWithThickOutline("NA ZYWO:", 1000, 680, Color.RED);
                for (int i = 0; i < 10; i++) {
                    String t = String.format("%s: %.1f%%", bohaterowie[i].getName().split(" ")[0], szanseNaWygrana[i]);
                    drawTextWithThickOutline(t, 1000, 640 - (i * 35), Color.WHITE);
                }
                break;

            case WYNIKI_KLASYCZNA:
                batch.draw(menuBg, 0, 0, 1280, 720);
                drawTextWithThickOutline("=== STATYSTYKI KONCOWE KLASYCZNEJ ARENY ===", 400, 680, Color.GOLD);

                for (int i = 0; i < 20; i++) {
                    String tekst = String.format("%d. %s -> Szansa: %.2f%%", (i + 1), bohaterowie[i].getName(), szanseNaWygrana[i]);
                    float colX = (i < 10) ? 150 : 680;
                    float rowY = 600 - ((i % 10) * 45);
                    drawTextWithThickOutline(tekst, colX, rowY, Color.WHITE);
                }
                drawTextWithThickOutline("KLIKNIJ ESC ABY WROCIC DO MENU", 480, 80, Color.GRAY);
                if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) currentState = GameState.MENU;
                break;
        }
        batch.end();

        if (currentState == GameState.LOADING || currentState == GameState.GRA_KLASYCZNA) {
            shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);

            if (currentState == GameState.LOADING) {
                float progress = MathUtils.clamp(loadingTimer / 2.0f, 0f, 1f);
                shapeRenderer.setColor(Color.BLACK);
                shapeRenderer.rect(390, 270, 500, 30);
                shapeRenderer.setColor(Color.GOLD);
                shapeRenderer.rect(392, 272, progress * 496, 26);
            } else {
                shapeRenderer.setColor(Color.BLACK);
                if (liveA.isAlive()) shapeRenderer.rect(248, 373, 164, 16);
                if (liveB.isAlive()) shapeRenderer.rect(648, 373, 164, 16);

                shapeRenderer.setColor(Color.GREEN);
                if (liveA.isAlive()) shapeRenderer.rect(250, 375, (liveA.getCurrentHp() / (float) liveA.getMaxHp()) * 160, 12);
                if (liveB.isAlive()) shapeRenderer.rect(650, 375, (liveB.getCurrentHp() / (float) liveB.getMaxHp()) * 160, 12);
            }
            shapeRenderer.end();
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
        menuBg.dispose();
        arenaBg.dispose();
        txTank.dispose();
        txAssassin.dispose();
        txWarrior.dispose();
        txMage.dispose();
        txPaladin.dispose();
        btnFast.dispose();
        btnClassic.dispose();
        btnFinish.dispose();
    }
}
