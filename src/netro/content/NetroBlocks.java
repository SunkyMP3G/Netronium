package netro.content;

import arc.graphics.*;
import mindustry.content.*;
import mindustry.entities.bullet.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.distribution.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;
import mindustry.world.meta.*;
import netro.graphics.*;
import netro.type.blocks.*;
import netro.type.bullets.*;

import static mindustry.type.ItemStack.*;

/**
 * TODO biomes:
 * <p>Sands: Hard sand, quicksand and Sandstone floors. Sandstone wall.
 * <p>Volcanic: Lava, basalt
 */

public class NetroBlocks{
    public static Block

    //region Contents
    //Env floors
    hardSand, sandstone,
    quicksand,

    //Env walls
    sandstoneWall,

    //Env props
    sandstoneBoulder, sandstoneCluster,

    //Distribution
    mechanicalDuct, mechanicalRouter, mechanicalBridge,

    //Fluids

    //Production

    //Crafting

    //Power
    smallNode, mediumNode, longNode, largeNode,
    smallBattery, bigBattery,
    lightningRod,

    //Turrets
    origin, lockshot, flamethrower,

    //Walls
    dioniteWall, //platedWall, redPlatedWall, spectreWall,

    //Core
    coreShield, coreBarrier, coreAegis,

    //Storage

    //Editor
    cameraSkip, testProtect;
    //endregion Contents

    public static void load(){
        //region Env floors
        hardSand = new Floor("hard-sand"){{
            variants = 3;
            attributes.set(Attribute.sand, 0.6f);
        }};
        sandstone = new Floor("sandstone"){{
            variants = 5;
            attributes.set(Attribute.sand, 0.4f);
        }};
        quicksand = new Floor("quicksand"){{ //Only works with MODDED units. Goddamn UnitComp.
            variants = 3;
            speedMultiplier = 0.1f; //It will gradually decrease speed to this value.
            dragMultiplier = 5f;
            drownTime = 300f; //How many ticks until the min speed is reached for 1x1 sized units. Units WON'T be destroyed in quicksand.
            drownUpdateEffect = Fx.unitDust;
            isLiquid = true;
            walkEffect = Fx.unitDust;
            walkSound = Sounds.stepMud;
            attributes.set(Attribute.sand, 0.8f);
        }};
        //endregion Env floors

        //region Env walls
        sandstoneWall = new StaticWall("sandstone-wall"){{
            variants = 3;
            hardSand.asFloor().wall = sandstone.asFloor().wall = this;
            attributes.set(Attribute.sand, 0.6f);
        }};
        //endregion Env walls

        //region Env props
        sandstoneBoulder = new Prop("sandstone-boulder"){{
            variants = 3;
            sandstone.asFloor().decoration = hardSand.asFloor().decoration = this;
        }};

        sandstoneCluster = new TallBlock("sandstone-cluster"){{
            variants = 3;
            clipSize = 128f;
        }};
        //endregion Env props

        //region Distribution
        mechanicalDuct = new NetroDuct("mechanical-duct"){{
            requirements(Category.distribution, with(Items.copper, 1));
            health = 70;

            speed = 5f;
        }};
        mechanicalRouter = new DuctRouter("mechanical-router"){{
            requirements(Category.distribution, with(Items.copper, 1));
            health = 80;

            speed = 5f;
        }};
        mechanicalBridge = new DuctBridge("mechanical-bridge"){{
            requirements(Category.distribution, with(Items.copper, 1));
            health = 100;

            speed = 5f;
            ((NetroDuct)mechanicalDuct).bridgeReplacement = this;
        }};
        //endregion Distribution

        //region Power
        smallNode = new PowerNode("small-node"){{
            requirements(Category.power, with(Items.copper, 1));
            health = 120;

            maxNodes = 5;
            laserRange = 5f;
        }};
        mediumNode = new PowerNode("medium-node"){{
            requirements(Category.power, with(Items.copper, 1));
            health = 350;
            size = 2;

            maxNodes = 12;
            laserRange = 12f;
        }};
        longNode = new PowerNode("long-node"){{ //YOUR LONG
            requirements(Category.power, with(Items.copper, 1));
            health = 500;
            size = 2;

            maxNodes = 2;
            laserRange = 30f;
        }};
        largeNode = new PowerNode("large-node"){{
            requirements(Category.power, with(Items.copper, 1));
            health = 800;
            size = 3;

            maxNodes = 25;
            laserRange = 18f;
        }};

        smallBattery = new Battery("small-battery"){{
            requirements(Category.power, with(Items.copper, 1));
            health = 400;
            size = 2;

            consumePowerBuffered(10000f);
            baseExplosiveness = 2f;
        }};
        bigBattery = new Battery("big-battery"){{
            requirements(Category.power, with(Items.copper, 1));
            health = 800;
            size = 3;

            consumePowerBuffered(40000f);
            baseExplosiveness = 5f;
        }};

        lightningRod = new LightningRod("lightning-rod"){{
            requirements(Category.power, with(Items.copper, 1));
            health = 400;
            size = 2;

            strikePower = 750f;
            powerTime = 180f;
            catchRange = 80f;
        }};
        //endregion Power

        //region Turrets
        origin = new ItemTurret("origin"){{
            requirements(Category.turret, with(Items.copper, 1));
            health = 250;
            size = 2;

            range = 120f;
            reload = 40f;
            inaccuracy = 2f;
            shootCone = 3f;
            rotateSpeed = 6f;
            recoil = 1f;
            outlineColor = NetroPal.netroOutline;
            cooldownTime = 15f;
            squareSprite = false;

            ammo(
            NetroItems.dionite,  new BasicBulletType(3f, 25){{
                width = 6f;
                height = 8f;
                lifetime = 40f;
                ammoMultiplier = 2;

                buildingDamageMultiplier = 0.5f;

                hitEffect = despawnEffect = Fx.hitBulletColor;
                frontColor = NetroPal.dioniteBulletFront;
                backColor = hitColor = NetroPal.dioniteBulletBack;
            }});

            drawer = new DrawTurret("netrobase-"){{
                parts.add(new RegionPart("-barrel"){{
                    progress = PartProgress.recoil;
                    under = true;
                    moveY = -1.5f;
                }});
            }};
        }};
        lockshot = new ItemTurret("lockshot"){{
            requirements(Category.turret, with(Items.copper, 1));
            health = 430;
            size = 3;

            float brange = range = 240f;
            reload = 80f;
            minWarmup = 0.96f;
            shootWarmupSpeed = 0.02f;
            warmupMaintainTime = 0f;
            inaccuracy = 0f;
            shootCone = 0.1f;
            rotateSpeed = 3.2f;
            recoil = 2f;
            outlineColor = NetroPal.netroOutline;
            cooldownTime = 15f;
            predictTarget = false;
            targetBlocks = false;
            squareSprite = false;
            shootSound = Sounds.shootBreach;
            shootSoundVolume = 0.5f;
            shootY = 0f;

            drawer = new DrawTurret("netrobase-"){{
                parts.add(new RegionPart("-wing"){{
                    progress = PartProgress.warmup;
                    moveY = 1.8f;
                    moveRot = 15f;
                    mirror = true;
                    layerOffset = -0.001f;
                    moves.add(new PartMove(PartProgress.recoil, 0f, -0.5f, -10f));
                }});
            }};
            ammo(
            NetroItems.dionite, new LaserBulletType(){{
                width = 2f;
                damage = 250f;
                shootEffect = Fx.colorSpark;
                hitEffect = Fx.hitBulletBig;
                length = brange;
                ammoMultiplier = 1;
                ammoPerShot = 3;
                pierce = false;
                pierceCap = 2;
                pierceBuilding = false;
                collidesTiles = false;
                armorMultiplier = 0.5f;
                pierceDamageFactor = 0.3f;
                sideLength = sideWidth = sideAngle = 0f;

                colors = new Color[]{NetroPal.dioniteBulletFront, NetroPal.dioniteBulletFront, NetroPal.dioniteBulletFront};
            }});
        }};
        flamethrower = new LiquidTurret("flamethrower"){{
            requirements(Category.turret, with(Items.copper, 1));
            health = 600;
            size = 3;

            reload = 5f;
            range = 120;
            shootSound = Sounds.shootFlame;
            ammoPerShot = 1;
            velocityRnd = 0.15f;
            rotateSpeed = 2f;
            recoil = 0f;
            shootCone = 20f;
            inaccuracy = 20f;
            liquidCapacity = 40f;

            ammo(
            NetroFluids.gatrideFuel, new FlameBulletType(4f, 14){{
                hitSize = 5f;
                radius = 3f;
                lifetime = 60f;
                armorMultiplier = 2f;
                collidesAir = false;
                collidesTiles = false;
                shootEffect = Fx.shootPyraFlame;
            }}
            );
            drawer = new DrawTurret("netrobase-"){{
                heatColor = Color.valueOf("ff5555");
            }};

            cooldownTime = 80f;
            minWarmup = 0.2f;
            shootWarmupSpeed = 0.1f;
            warmupMaintainTime = 20f;
            squareSprite = false;
            outlineColor = Pal.darkOutline;
            ammoUseEffect = Fx.none;
            targetBlocks = false;
            extinguish = false;
            shootEffect = Fx.shootSmallFlame;
            loopSound = Sounds.none;
        }};
        //endregion Turrets

        //region Walls
        dioniteWall = new Wall("dionite-wall"){{
            requirements(Category.defense,  with(Items.copper, 1));
            health = 400;
        }};
        //endregion Walls

        //region Core
        coreShield = new NetroCoreBlock("core-shield"){{
            requirements(Category.effect, with(Items.copper, 1));
            health = 3000;
            armor = 6f;
            size = 3;

            itemCapacity = 2500;
            unitType = NetroUnits.point;
            unitCapModifier = 12;
            isFirstTier = true;
            requiresCoreZone = true;

            alwaysUnlocked = true;
        }};
        coreBarrier = new NetroCoreBlock("core-barrier"){{
            requirements(Category.effect, with(Items.copper, 1));
            health = 12000;
            armor = 16f;
            size = 4;

            itemCapacity = 5000;
            unitType = NetroUnits.direct;
            unitCapModifier = 16;
        }};
        coreAegis = new NetroCoreBlock("core-aegis"){{
            requirements(Category.effect, with(Items.copper, 1));
            health = 28000;
            armor = 28f;
            size = 5;

            itemCapacity = 12000;
            unitType = NetroUnits.target;
            unitCapModifier = 24;
        }};
        //endregion Core

        //region Editor
        cameraSkip = new Wall("camera-skip"){{ //Only useful when I start making sectors
            requirements(Category.effect, BuildVisibility.hidden, with(Items.copper, 1));
            health = 1;
        }};
        testProtect = new SpecialTargetBlock("test-protect"){{
            requirements(Category.effect, BuildVisibility.sandboxOnly, with(Items.copper, 1));
            health = 20000;
            armor = 0;
            size = 3;
        }};
        //endregion Editor
    }
}