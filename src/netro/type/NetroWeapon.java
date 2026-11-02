package netro.type;

import mindustry.type.*;

/** Currently allows making weapon groups. */
public class NetroWeapon extends Weapon{
    public NetroWeapon(String name){
        this.name = name;
    }

    /** Weapon group id. If unit uses separate attacks, weapons from one group will be used at once. */
    public String groupName = "none";
}