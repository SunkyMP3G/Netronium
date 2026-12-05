package netro;

import arc.*;
import arc.util.*;
import mindustry.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.mod.*;
import mindustry.type.*;
import netro.content.*;
import netro.gen.*;
import netro.ui.difficulty.*;

@SuppressWarnings("unused")
public class NetroniumTFSMod extends Mod{
    public static DifficultySaveLoad diffSaveLoad = new DifficultySaveLoad();
    @Override
    public void loadContent(){
        EntityRegistry.register();
        NetroItems.load();
        NetroStatuses.load();
        NetroFluids.load();
        NetroWeathers.load();
        NetroUnits.load();
        EntityRegistry.registerUnits();
        NetroBlocks.load();
    }

    @Override
    public void init(){
        Events.run(EventType.ClientLoadEvent.class, () -> {
            //No use right now.
            //ProtectBar protbar = new ProtectBar();
            //protbar.build(ui.hudGroup);

            //Replaces the campaign difficulty system.
            diffSaveLoad.load();
            Vars.ui.campaignRules = new NetroCampRulesDialog();
            for(Planet p : Vars.content.planets()){
                p.campaignRules = p.campaignRuleDefaults = new NetroCampaignRules(p);
            }
        });
        //Enabling it sometimes causes doubled music. Fix it at some point.
        //NetroSoundControl.replace();
    }
}