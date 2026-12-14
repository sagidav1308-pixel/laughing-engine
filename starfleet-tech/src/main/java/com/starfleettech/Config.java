package com.starfleettech;

import net.minecraftforge.common.ForgeConfigSpec;

/** Balance settings. Edit config/starfleet_tech-common.toml (changes apply on the next game start). */
public final class Config {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue REWARD_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue CRYSTAL_ENERGY;
    public static final ForgeConfigSpec.IntValue TRANSPORTER_COST;
    public static final ForgeConfigSpec.IntValue SENSOR_COST;
    public static final ForgeConfigSpec.IntValue HABITAT_COST;
    public static final ForgeConfigSpec.IntValue CARRY_RADIUS;
    public static final ForgeConfigSpec.IntValue ARRIVAL_CLEARANCE;
    public static final ForgeConfigSpec.BooleanValue HAZARDS_ENABLED;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("balance");
        REWARD_MULTIPLIER = builder.comment("Multiplier for mission reward amounts (rounded up, minimum 1).")
                .defineInRange("rewardMultiplier", 0.5, 0.0, 10.0);
        CRYSTAL_ENERGY = builder.comment("Energy a Dilithium Crystal gives a Fusion Reactor (capacity is 12000).")
                .defineInRange("crystalEnergy", 3000, 100, 12000);
        TRANSPORTER_COST = builder.comment("Energy per transporter beam.")
                .defineInRange("transporterCost", 300, 0, 12000);
        SENSOR_COST = builder.comment("Energy per sensor sweep.")
                .defineInRange("sensorCost", 100, 0, 12000);
        HABITAT_COST = builder.comment("Energy a Habitat Module uses each time it refills your air.")
                .defineInRange("habitatCost", 5, 0, 1000);
        CARRY_RADIUS = builder.comment("Players within this many blocks of the Warp Console travel with the ship.")
                .defineInRange("carryRadius", 16, 1, 64);
        ARRIVAL_CLEARANCE = builder.comment("How many blocks above the ground the ship arrives after a warp.")
                .defineInRange("arrivalClearance", 20, 5, 100);
        HAZARDS_ENABLED = builder.comment("Turn planet hazards (heat, cold, toxic air) on or off.")
                .define("hazardsEnabled", true);
        builder.pop();
        SPEC = builder.build();
    }

    private Config() {}
}
