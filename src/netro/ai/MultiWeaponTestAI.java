package netro.ai;

import arc.math.*;
import arc.math.geom.*;
import arc.util.*;
import mindustry.ai.types.*;
import mindustry.entities.*;
import mindustry.gen.*;
import mindustry.type.*;
import netro.type.*;

import static netro.type.abilities.NetroAbility.*;

public class MultiWeaponTestAI extends GroundAI{
    public String currentAttackName = "";

    public MultiWeaponTestAI(){}

    @Override
    public void updateWeapons(){
        float rotation = unit.rotation - 90;
        boolean ret = retarget();

        if(ret){
            target = findMainTarget(unit.x, unit.y, unit.range(), unit.type.targetAir, unit.type.targetGround);
        }

        noTargetTime += Time.delta;

        if(invalid(target)){
            if(target instanceof Healthc h && !h.isValid()){
                targetInvalidated();
            }
            target = null;
        }else{
            noTargetTime = 0f;
        }

        unit.isShooting = false;

        for(var mount : unit.mounts){
            Weapon w = mount.weapon;
            if(!(w instanceof NetroWeapon weapon)) continue;

            float wrange = weapon.range();

            //let uncontrollable weapons do their own thing
            if(!weapon.controllable || weapon.noAttack) continue;

            if(!weapon.aiControllable){
                mount.rotate = false;
                continue;
            }

            float mountX = unit.x + Angles.trnsx(rotation, weapon.x, weapon.y),
            mountY = unit.y + Angles.trnsy(rotation, weapon.x, weapon.y);

            if(unit.type.singleTarget){
                mount.target = target;
            }else{
                if(ret){
                    mount.target = findTarget(mountX, mountY, wrange, weapon.bullet.collidesAir, weapon.bullet.collidesGround);
                }

                if(checkTarget(mount.target, mountX, mountY, wrange)){
                    mount.target = null;
                }
            }

            boolean shoot = false;

            if(mount.target != null){
                //If target is far, dashes to it
                if(!mount.target.within(unit.x, unit.y, 40f)){
                    currentAttackName = "dash";
                }
                //If target is close, spits
                else{
                    currentAttackName = "spit";
                }
                //On erad+, if health is below 50%, explodes
                if((isErad() || isUnreason()) && unit.healthf() < 0.5f){
                    //If target is not near enough for the explosion, dashes to it
                    if(!mount.target.within(unit.x, unit.y, 40f)){
                        currentAttackName = "dash";
                    }else{
                        currentAttackName = "erad-explode";
                    }
                }

                shoot = currentAttackName.equals(weapon.groupName) && shouldShoot();

                Vec2 to = Predict.intercept(unit, mount.target, weapon.bullet);
                mount.aimX = to.x;
                mount.aimY = to.y;
            }

            mount.shoot = mount.rotate = shoot;
            if(!shouldFire()){
                mount.shoot = false;
            }

            unit.isShooting |= mount.shoot;

            if(mount.target == null && !shoot && !Angles.within(mount.rotation, mount.weapon.baseRotation, 0.01f) && noTargetTime >= rotateBackTimer){
                mount.rotate = true;
                Tmp.v1.trns(unit.rotation + mount.weapon.baseRotation, 5f);
                mount.aimX = mountX + Tmp.v1.x;
                mount.aimY = mountY + Tmp.v1.y;
            }

            if(shoot){
                unit.aimX = mount.aimX;
                unit.aimY = mount.aimY;
            }
        }
    }
}