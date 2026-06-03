package entity;

import com.badlogic.gdx.math.MathUtils;


public class Hero {

    private String name;
    private int maxHp;
    private int currentHp;
    private int maxMp;
    private int currentMp;
    private int strength;
    private int agility;
    private int fatigue;
    private int weaponDamage;
    private int armorValue;
    private boolean alive = true;

    public Hero(String name, int maxHp, int maxMp, int strength, int agility, int
        weaponDamage, int armorValue) {

        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.maxMp = maxMp;
        this.currentMp = maxMp;
        this.strength = strength;
        this.agility = agility;
        this.fatigue = 0;
        this.weaponDamage = weaponDamage;
        this.armorValue = armorValue;

    }

    public int calculateDamage() {

        int baseDamage = strength + weaponDamage;
        int fatiguePenalty = fatigue / 2;
        int finalDamage = MathUtils.clamp(baseDamage - fatiguePenalty, 5, 200);

        this.fatigue += 3;

        return finalDamage;

    }

    public void takeDamage(int damage) {
        int reducedDamage = MathUtils.clamp(damage - armorValue, 1, damage);

        this.currentHp -= reducedDamage;

        if (this.currentHp <= 0) {

            this.currentHp = 0;
            this.alive = false;

        }
    }

    public void rest() {
        this.fatigue = MathUtils.clamp(this.fatigue - 10, 0, 100);
        this.currentHp = MathUtils.clamp(this.currentHp + 5, 0, maxHp);

    }

    public void takeTurn(Hero opponent) {
        if (this.fatigue > 70) {
            rest();
            return;

        }

        int dmg = calculateDamage();
        opponent.takeDamage(dmg);

    }

    //Gettery
    public boolean isAlive() {
        return alive;
    }

    public String getName() {
        return name;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getFatigue() {
        return fatigue;
    }

    public void reset() {
        this.currentHp = this.maxHp;
        this.fatigue = 0;
        this.alive = true;
    }
}
