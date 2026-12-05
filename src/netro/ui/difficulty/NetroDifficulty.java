package netro.ui.difficulty;

import arc.*;

@SuppressWarnings("NonFinalFieldInEnum")
public enum NetroDifficulty{
    //Enemy amount buff translated to health buff for Hard+
    casual(0.7f, 0.7f, 1.6f),
    easy(1f, 0.8f, 1.3f),
    normal(1f, 1f, 1f),
    hard(1.6f, 1f, 0.8f),
    eradication(2.2f, 1f, 0.55f),
    unreasonable(3f, 1f, 0.4f);

    public static final NetroDifficulty[] all = values();

    public float enemyHealthMultiplier, enemySpawnMultiplier, waveTimeMultiplier;

    NetroDifficulty(float enemyHealthMultiplier, float enemySpawnMultiplier, float waveTimeMultiplier){
        this.enemySpawnMultiplier = enemySpawnMultiplier;
        this.waveTimeMultiplier = waveTimeMultiplier;
        this.enemyHealthMultiplier = enemyHealthMultiplier;
    }

    public String info(){
        String res =
        (Core.bundle.get(this.name() + ".description") + "\n\n") +
        (enemyHealthMultiplier == 1f ? "" : Core.bundle.format("difficulty.enemyHealthMultiplier", percentStat(enemyHealthMultiplier)) + "\n") +
        (enemySpawnMultiplier == 1f ? "" : Core.bundle.format("difficulty.enemySpawnMultiplier", percentStat(enemySpawnMultiplier)) + "\n") +
        (waveTimeMultiplier == 1f ? "" : Core.bundle.format("difficulty.waveTimeMultiplier", percentStatNeg(waveTimeMultiplier)));

        return enemyHealthMultiplier == 1f && enemySpawnMultiplier == 1f ?
        Core.bundle.get(this.name() + ".description") + "\n\n" + Core.bundle.get("difficulty.nomodifiers") : res;
    }

    public String localized(){
        return Core.bundle.get("difficulty." + name());
    }

    static String percentStat(float val){
        return ((int)(val * 100 - 100) > 0 ? "[negstat]+" : "[stat]") + (int)(val * 100 - 100) + "%[]";
    }

    static String percentStatNeg(float val){
        return ((int)(val * 100 - 100) > 0 ? "[stat]+" : "[negstat]") + (int)(val * 100 - 100) + "%[]";
    }
}