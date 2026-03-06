package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class Main extends ApplicationAdapter {

    Texture fondoMenu;
    Texture fondoJuego;
    float dificultad = 1f;
    float dificultadTimer = 0f;
    Texture dropManzana, dropPera, dropUva, dropMandarina;
    Texture dropManzanaN, dropPeraN, dropUvaN, dropMandarinaN;

    Texture cestaTexture;

    Sprite cestaSprite;

    Array<Sprite> dropSprites;
    Array<Float> dropVelocities;
    Array<String> dropTypes;

    Rectangle cestaRectangle;

    FitViewport viewport;
    SpriteBatch spriteBatch;

    Vector2 touchpos;

    Sound pickupSound;
    Music menuMusic;

    int score = 0;
    int vidas = 3;
    BitmapFont font;
    float dropTimer = 0;

    final int MENU = 0;
    final int GAME = 1;
    final int GAME_OVER = 2;

    int gameState = MENU;

    @Override
    public void create() {

        dropManzana = new Texture("manzana.png");
        dropPera = new Texture("pera.png");
        dropUva = new Texture("uva.png");
        dropMandarina = new Texture("mandarina.png");

        dropManzanaN = new Texture("manzanaN.png");
        dropPeraN = new Texture("peraN.png");
        dropUvaN = new Texture("uvaN.png");
        dropMandarinaN = new Texture("mandarinaN.png");

        fondoMenu = new Texture("fotoinicio.png");
        fondoJuego = new Texture("background.png");

        cestaTexture = new Texture("cesta.png");

        cestaSprite = new Sprite(cestaTexture);
        cestaSprite.setSize(1,1);

        viewport = new FitViewport(8,5);
        spriteBatch = new SpriteBatch();

        touchpos = new Vector2();

        dropSprites = new Array<>();
        dropVelocities = new Array<>();
        dropTypes = new Array<>();

        cestaRectangle = new Rectangle();

        cestaSprite.setPosition(
            viewport.getWorldWidth()/2 - cestaSprite.getWidth()/2,
            0
        );
        font = new BitmapFont();
        font.getData().setScale(0.08f);
        pickupSound = Gdx.audio.newSound(Gdx.files.internal("fruta.mp3"));

        menuMusic = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));
        menuMusic.setLooping(true);
        menuMusic.play();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width,height,true);
    }

    @Override
    public void render() {

        if(gameState == MENU){
            menuInput();
            drawMenu();
        }

        if(gameState == GAME){
            input();
            logic();
            draw();
        }

        if(gameState == GAME_OVER){
            gameOverInput();
            drawGameOver();
        }
    }

    public void input(){

        float speed = 4f;
        float delta = Gdx.graphics.getDeltaTime();

        if(Gdx.input.isKeyPressed(Input.Keys.RIGHT))
            cestaSprite.translateX(speed*delta);

        if(Gdx.input.isKeyPressed(Input.Keys.LEFT))
            cestaSprite.translateX(-speed*delta);

        if(Gdx.input.isTouched()){
            touchpos.set(Gdx.input.getX(),Gdx.input.getY());
            viewport.unproject(touchpos);
            cestaSprite.setCenterX(touchpos.x);
        }
    }

    public void logic(){

        float delta = Gdx.graphics.getDeltaTime();

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        cestaSprite.setX(MathUtils.clamp(
            cestaSprite.getX(),
            0,
            worldWidth - cestaSprite.getWidth()
        ));

        cestaRectangle.set(
            cestaSprite.getX(),
            cestaSprite.getY(),
            cestaSprite.getWidth(),
            cestaSprite.getHeight()
        );

        for(int i = dropSprites.size - 1; i >= 0; i--){

            Sprite sprite = dropSprites.get(i);
            float speed = dropVelocities.get(i);
            String type = dropTypes.get(i);

            sprite.translateY(-speed * dificultad * delta);

            Rectangle fruitRect = new Rectangle(
                sprite.getX(),
                sprite.getY(),
                sprite.getWidth(),
                sprite.getHeight()
            );

            // fruta perdida
            if(sprite.getY() < -0.5f){

                if(!type.contains("N")){
                    vidas--;
                }

                dropSprites.removeIndex(i);
                dropVelocities.removeIndex(i);
                dropTypes.removeIndex(i);

                if(vidas <= 0){
                    gameState = GAME_OVER;
                }

                continue;
            }

            // colisión cesta
            if(cestaRectangle.overlaps(fruitRect)){

                if(type.contains("N")){
                    score -= 10;
                }else{
                    score += 10;
                }

                pickupSound.play();

                dropSprites.removeIndex(i);
                dropVelocities.removeIndex(i);
                dropTypes.removeIndex(i);
            }
        }

        // GENERADOR DE FRUTAS
        dropTimer += delta;

        if(dropTimer > 1f){
            dropTimer = 0;
            spawnRandomFruit();
        }
        dificultadTimer += delta;

        if(dificultadTimer > 5f){   // cada 10 segundos
            dificultadTimer = 0;
            dificultad += 0.2f;      // aumenta velocidad
        }
    }

    private void spawnRandomFruit(){

        int random = MathUtils.random(7);

        switch(random){

            case 0: createFruit(dropManzana,"manzana",2f); break;
            case 1: createFruit(dropPera,"pera",2f); break;
            case 2: createFruit(dropMandarina,"mandarina",2f); break;
            case 3: createFruit(dropUva,"uva",2f); break;

            case 4: createFruit(dropManzanaN,"manzanaN",3f); break;
            case 5: createFruit(dropPeraN,"peraN",3f); break;
            case 6: createFruit(dropMandarinaN,"mandarinaN",3f); break;
            case 7: createFruit(dropUvaN,"uvaN",3f); break;
        }
    }

    private void createFruit(Texture texture,String type,float speed){

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        Sprite sprite = new Sprite(texture);

        sprite.setSize(1,1);
        sprite.setX(MathUtils.random(0,worldWidth-1));
        sprite.setY(worldHeight);

        dropSprites.add(sprite);
        dropVelocities.add(speed);
        dropTypes.add(type);
    }

    public void draw(){

        ScreenUtils.clear(Color.BLACK);

        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);

        spriteBatch.begin();

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        spriteBatch.draw(fondoJuego,0,0,worldWidth,worldHeight);

        cestaSprite.draw(spriteBatch);

        for(Sprite sprite : dropSprites)
            sprite.draw(spriteBatch);
        font.draw(spriteBatch, "s: " + score, 0.2f, viewport.getWorldHeight() - 0.2f);
        font.draw(spriteBatch, "v: " + vidas, 0.2f, viewport.getWorldHeight() - 1f);
        spriteBatch.end();
    }

    public void drawMenu(){

        ScreenUtils.clear(Color.BLACK);

        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);

        spriteBatch.begin();

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        spriteBatch.draw(fondoMenu,0,0,worldWidth,worldHeight);

        spriteBatch.end();
    }

    public void drawGameOver(){

        ScreenUtils.clear(Color.BLACK);

        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);

        spriteBatch.begin();

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        spriteBatch.draw(fondoMenu,0,0,worldWidth,worldHeight);

        spriteBatch.end();
    }

    public void menuInput(){

        if(Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)){

            menuMusic.stop();

            score = 0;
            vidas = 3;

            dropSprites.clear();
            dropVelocities.clear();
            dropTypes.clear();

            gameState = GAME;
        }
    }

    public void gameOverInput(){

        if(Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)){

            gameState = MENU;

            menuMusic.play();
        }
    }

    @Override
    public void dispose(){

        spriteBatch.dispose();

        fondoMenu.dispose();
        fondoJuego.dispose();

        dropManzana.dispose();
        dropPera.dispose();
        dropUva.dispose();
        dropMandarina.dispose();

        dropManzanaN.dispose();
        dropPeraN.dispose();
        dropUvaN.dispose();
        dropMandarinaN.dispose();

        cestaTexture.dispose();

        pickupSound.dispose();
        menuMusic.dispose();
    }
}
