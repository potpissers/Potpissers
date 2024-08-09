package com.memeasaur.potpissersdefault.Util.Constants.Cubecore;

import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.GRAPPLE_CD;

public class Cooldowns {
    public static final int GAPPLE_CD = 30; public static final int tickGAPPLE_CD = GAPPLE_CD * 20; // /harming cd
    public static final byte ARROW_CD = 16;
    public static final byte PEARL_CD = 16; public static final int tickPEARL_CD = PEARL_CD * 20;
    public static final byte CHORUS_CD = 8; public static final int tickCHORUS_CD = CHORUS_CD * 20;
    public static final byte ELYTRA_CD = 4; //public static final int tickELYTRA_CD = ELYTRA_CD * 20;
    public static final byte RIPTIDE_CD = GRAPPLE_CD; //public static final int tickRIPTIDE_CD = RIPTIDE_CD * 20;
    public static final byte BOOST_CD = 24; public static final int tickBOOST_CD = BOOST_CD * 20;
    public static final int ANTIDOTE_MILK_CD = 300;
    public final static byte CLASS_HOLD_EFFECT_DURATION = 120;
    public final static byte BARD_HOLD_EFFECT_DURATION = 80;
    public final static int CLASS_ACTIVE_EFFECT_DURATION = 100;
    public final static int BARD_ACTIVE_EFFECT_DURATION = 80;
    public final static int CLASS_EXTENDED_ACTIVE_DURATION = 2400;
    public final static int BARD_EXTENDED_ACTIVE_DURATION = 1800;
    public final static int CLASS_ACTIVE_CD = 60;
    public final static int BARD_ACTIVE_CD = 30;
    public final static int CLASS_EXTENDED_ACTIVE_CD = 240;
    public static final int RALLY_TIMER = 30; public static final int RALLY_TIMER_TICK = RALLY_TIMER * 20;
    public static final int CLASS_HIT_TICKER = 2;
    public static final int CLASS_HIT_TIMER = 6;
    public static final int CLASS_HIT_CAP = 4; // melees do double
    public static final float CLASS_HIT_MULTIPLIER = .5F / CLASS_HIT_CAP;
//    public static final byte ARCHER_DISTANCE_CD = 12;
//    public static final byte CUBECORE_ARCHER_DISTANCE_CD = ARCHER_DISTANCE_CD / 2;
    public static final byte ARCHER_DOUBLE_DAMAGE_DISTANCE = 25;
    public static final int DEFAULT_ITEM_TICKS_LIVED = 4800;
}
