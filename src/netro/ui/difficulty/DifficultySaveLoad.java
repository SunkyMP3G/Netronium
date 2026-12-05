package netro.ui.difficulty;

import arc.struct.*;
import mindustry.content.*;
import mindustry.type.*;

import static arc.Core.*;
import static mindustry.Vars.*;

public class DifficultySaveLoad{
    Seq<PlanetCustomCampaignRules> maps = new Seq<>();

    public void load(){
        for(var p : content.planets()) if (p != Planets.sun){
            String name = p.name + "netrodiff-";
            NetroCampaignRules r = new NetroCampaignRules(p);



            r.netrodiff = NetroDifficulty.all[settings.getInt(name + "D", 2)];


            r.sectorInvasion = settings.getBool(name + "SI", p.campaignRules.sectorInvasion);
            r.fog = settings.getBool(name + "FOG", p.campaignRules.fog);
            r.hideSpawns = settings.getBool(name + "HS", p.campaignRules.hideSpawns);
            r.randomWaveAI = settings.getBool(name + "RWAI", p.campaignRules.randomWaveAI);
            r.rtsAI = settings.getBool(name + "RTSAI", p.campaignRules.randomWaveAI);
            r.clearSectorOnLose = settings.getBool(name + "CSOL", p.clearSectorOnLose);
            r.noDeconstructRefund = settings.getBool(name + "NDR", false);

            //put(new PlanetCustomCampaignRules(p, r));
        }
    }
    public void save(Planet planet, NetroCampaignRules rules){
        PlanetCustomCampaignRules customrules = new PlanetCustomCampaignRules(planet, rules);
        //saveCustomSetting(customrules);
        boolean found = false;
        for(int i = 0; i < maps.size; i++){
            if(maps.get(i).planet == planet){
                maps.set(i, customrules);
                found = true;
                break;
            }
        }
        if(!found){
            maps.add(customrules);
        }
    }

    public static class PlanetCustomCampaignRules{
        public Planet planet;
        public NetroCampaignRules rules;

        public PlanetCustomCampaignRules(Planet planet, NetroCampaignRules rules){
            this.planet = planet;
            this.rules = rules;
        }
    }
}