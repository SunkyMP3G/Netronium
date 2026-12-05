package netro.ui.difficulty;

import arc.util.*;
import mindustry.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;

public class NetroCampaignRules extends CampaignRules{
    public NetroDifficulty netrodiff = NetroDifficulty.normal;
    public boolean schematicsBanned, noDeconstructRefund, noGhostBlocks;

    public NetroCampaignRules(Planet planet){
        fog = planet.campaignRuleDefaults.fog;
        hideSpawns = planet.campaignRuleDefaults.hideSpawns;
        sectorInvasion = planet.campaignRuleDefaults.sectorInvasion;
        randomWaveAI = planet.campaignRuleDefaults.randomWaveAI;
        rtsAI = planet.campaignRuleDefaults.rtsAI;
        pauseDisabled = planet.campaignRuleDefaults.pauseDisabled;
        clearSectorOnLose = planet.campaignRuleDefaults.clearSectorOnLose;
        schematicsBanned = noDeconstructRefund = noGhostBlocks = false;
    }

    @Override
    public void apply(Planet planet, Rules rules){
        rules.staticFog = rules.fog = fog;
        rules.hideSpawns = hideSpawns;
        rules.randomWaveAI = randomWaveAI;
        rules.pauseDisabled = pauseDisabled;
        rules.objectiveTimerMultiplier = netrodiff.waveTimeMultiplier;
        if(planet.showRtsAIRule){
            boolean enabled = rtsAI && rules.attackMode; //if attackMode becomes false (waves enabled), turn off RTS AI
            boolean swapped = rules.teams.get(rules.waveTeam).rtsAi != enabled;

            rules.teams.get(rules.waveTeam).rtsAi = enabled;
            rules.teams.get(rules.waveTeam).rtsMaxSquad = 15;

            if(swapped && Vars.state.isGame()){
                Groups.unit.each(u -> {
                    if(u.team == rules.waveTeam && !u.isPlayer()){
                        u.resetController();
                    }
                });
            }
        }
        //Modded rules
        rules.schematicsAllowed = !schematicsBanned;
        rules.deconstructRefundMultiplier = noDeconstructRefund ? 0f : 0.5f;
        rules.ghostBlocks = !noGhostBlocks;

        //Stats
        rules.teams.get(rules.waveTeam).blockHealthMultiplier = netrodiff.enemyHealthMultiplier;
        rules.teams.get(rules.waveTeam).unitHealthMultiplier = netrodiff.enemyHealthMultiplier;
        rules.teams.get(rules.waveTeam).unitCostMultiplier = 1f / netrodiff.enemySpawnMultiplier;
        rules.teams.get(rules.waveTeam).unitBuildSpeedMultiplier = netrodiff.enemySpawnMultiplier;

        //Enemy count and wave timers only check for vanilla difficulties, so I had to do this.
        difficulty.enemySpawnMultiplier = netrodiff.enemySpawnMultiplier;
        difficulty.waveTimeMultiplier = netrodiff.waveTimeMultiplier;
    }
}