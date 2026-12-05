package netro.ui.difficulty;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import mindustry.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.ui.dialogs.*;

import static mindustry.Vars.ui;

public class NetroCampRulesDialog extends CampaignRulesDialog{
    Planet planet;
    Table current;
    NetroCampaignRules customRule;
    public static DifficultySaveLoad diffSaveLoad = new DifficultySaveLoad();

    public NetroCampRulesDialog(){
        new BaseDialog("@campaign.difficulty");

        hidden(() -> {
            if(planet != null){
                planet.saveRules();

                if(Vars.state.isGame() && Vars.state.isCampaign() && Vars.state.getPlanet() == planet){
                    planet.campaignRules.apply(planet, Vars.state.rules);
                    Call.setRules(Vars.state.rules);
                    diffSaveLoad.save(planet, customRule);
                }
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
        customRule = (NetroCampaignRules)planet.campaignRules;

        cont.top().pane(inner -> {
            inner.top().left().defaults().fillX().left().pad(5);
            current = inner;

            current.table(Tex.button, t -> {
                t.margin(10f);
                var group = new ButtonGroup<>();
                var style = Styles.flatTogglet;

                t.defaults().size(170f, 50f);
                int i = 0;

                for(NetroDifficulty diff : NetroDifficulty.all){
                    t.button(colorDiff(diff) + diff.localized(), style, () -> {
                        customRule.netrodiff = diff;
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
            check("@rules.randomwaveai", b -> customRule.randomWaveAI = b, () -> customRule.randomWaveAI);
            check("@rules.pauseDisabled", b -> customRule.pauseDisabled = b, () -> customRule.pauseDisabled);

            if(planet.showRtsAIRule){
                check("@rules.rtsai.campaign", b -> customRule.rtsAI = b, () -> customRule.rtsAI);
            }
            if(!planet.clearSectorOnLose){
                check("@rules.clearsectoronloss", b -> customRule.clearSectorOnLose = b, () -> customRule.clearSectorOnLose);
            }

            //Modded
            check("@rules.schematicsBanned", b -> customRule.schematicsBanned = b, () -> customRule.schematicsBanned);
            check("@rules.noDeconstructRefund", b -> customRule.noDeconstructRefund = b, () -> customRule.noDeconstructRefund);
            check("@rules.noGhostBlocks", b -> customRule.noGhostBlocks = b, () -> customRule.noGhostBlocks);

            //Useless
            current.add("\n\n" + Core.bundle.get("additional-rules")).row();
            check("[gray]" + Core.bundle.get("rules.hidespawns"), b -> customRule.hideSpawns = b, () -> customRule.hideSpawns);
        }).growY();
    }

    public String colorDiff(NetroDifficulty diff){
        return "[#" + Tmp.c1.set(Color.royal).lerp(Color.scarlet, diff.ordinal() / 5f).toString() + "]";
    }

    @Override
    public void show(Planet planet){
        this.planet = planet;
        //If any sector on this planet is attacked, do not open the menu.
        if(this.planet.sectors.contains(v -> v.isAttacked())){
            customRule = (NetroCampaignRules)planet.campaignRules;
            ui.showInfo(Core.bundle.format("difficulty-change-prohibited", (colorDiff(customRule.netrodiff) + customRule.netrodiff.localized())));
            return;
        }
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