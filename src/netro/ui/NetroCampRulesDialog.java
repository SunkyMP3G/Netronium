package netro.ui;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.math.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import mindustry.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.ui.dialogs.*;

public class NetroCampRulesDialog extends CampaignRulesDialog{
    Planet planet;
    Table current;
    NetroCampaignRules customRule;

    public NetroCampRulesDialog(){
        new BaseDialog("@campaign.difficulty");

        Events.on(EventType.SaveLoadEvent.class, e -> {
            if(Vars.state.isGame() && Vars.state.isCampaign()){
                Call.setRules(Vars.state.rules);
            }
        });
        Events.on(EventType.SectorLaunchEvent.class, e -> {
            if(Vars.state.isCampaign()){
                Call.setRules(Vars.state.rules);
            }
        });
        hidden(() -> {
            if (this.planet != null && this.planet != Planets.sun) {
                this.planet.saveRules();
            }
        });

        onResize(this::rebuild);
    }

    @Override
    protected void onResize(Runnable run) {
        Events.on(EventType.ResizeEvent.class, (e) -> {
            if (isShown() && Core.scene.getDialog() == this && !Core.input.isShowingTextInput()) {
                rebuild();
            }
        });
    }

    void rebuild(){
        buttons.clear();
        cont.clear();

        cont.top().pane(inner -> {
            inner.top().left().defaults().fillX().left().pad(5);
            current = inner;
            current.add(Core.bundle.get("attackedsectordifficulty")).row();

            current.table(Tex.button, t -> {
                t.margin(10f);
                var group = new ButtonGroup<>();
                var style = Styles.flatTogglet;

                t.defaults().size(140f, 50f);
                int i = 0;

                for(NetroDifficulty diff : NetroDifficulty.all){
                    t.button(colorDiff(diff) + diff.localized(), style, () -> {
                        customRule.netrodiff = diff;
                        rebuild();
                    }).group(group).checked(b -> customRule.netrodiff == diff)
                    .tooltip(diff.info());

                    if(Core.graphics.isPortrait() && (i ++) % 2 == 1){
                        t.row();
                    }
                }
            }).left().fill(false).expand(false, false).row();

            if(planet.allowSectorInvasion){
                check("@rules.invasions", b -> customRule.sectorInvasion = b, () -> customRule.sectorInvasion);
            }

            check("@rules.fog", b -> customRule.fog = b, () -> customRule.fog);
            check("@rules.hidespawns", b -> customRule.hideSpawns = b, () -> customRule.hideSpawns);
            check("@rules.randomwaveai", b -> customRule.randomWaveAI = b, () -> customRule.randomWaveAI);
            check("@rules.pauseDisabled", b -> customRule.pauseDisabled = b, () -> customRule.pauseDisabled);

            if(planet.showRtsAIRule){
                check("@rules.rtsai.campaign", b -> customRule.rtsAI = b, () -> customRule.rtsAI);
            }

            if(!planet.clearSectorOnLose){
                check("@rules.clearsectoronloss", b -> customRule.clearSectorOnLose = b, () -> customRule.clearSectorOnLose);
            }
        }).growY();
    }

    public String colorDiff(NetroDifficulty diff){
        return "[#" + Tmp.c1.set(Color.royal).lerp(Color.scarlet, diff.ordinal() / 5f).toString() + "]";
    }

    @Override
    public void show(Planet planet){
        this.planet = planet;
        customRule = new NetroCampaignRules(planet);
        rebuild();
        show();
    }

    void check(String text, Boolc cons, Boolp prov){
        check(text, cons, prov, () -> true);
    }

    void check(String text, Boolc cons, Boolp prov, Boolp condition){
        String infoText = text.substring(1) + ".info";
        var cell = current.check(text, cons).checked(prov.get()).update(a -> a.setDisabled(!condition.get()));
        if(Core.bundle.has(infoText)){
            cell.tooltip(text + ".info");
        }
        cell.get().left();
        current.row();
    }
}