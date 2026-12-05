package net.bigchicken.bigchickenblocks;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;

/**
 * Global on/off switches for the custom block features.
 *
 * <p>1.21.11 moved game rules into the {@code minecraft:game_rule} registry and only exposes them on
 * {@link ServerLevel}. Custom blocks therefore never read a rule on the client: the rule is baked
 * into the placed block state (see {@code CustomBlock#CONNECTS} and {@code WATERLOGGED}) while the
 * block is being placed on the server, and the synced block state is authoritative from then on.
 *
 * <p>Both rules default to {@code true} and are registered in the {@code minecraft} namespace so the
 * {@code /gamerule} command accepts their plain names.
 */
public final class BigChickenGameRules {

    /** Whether custom blocks may hold water. Placed blocks only pick this up on placement. */
    public static final GameRule<Boolean> WATERLOGGING = registerBoolean("custom_block_waterlogging", true);

    /** Whether custom stairs may turn into inner/outer corner shapes. */
    public static final GameRule<Boolean> STAIR_CONNECTING = registerBoolean("custom_block_stair_connecting", true);

    /** Whether entities may ride players via /ride. */
    public static final GameRule<Boolean> PLAYERS_CAN_BE_RIDDEN = registerBoolean("players_can_be_ridden", false);

    private BigChickenGameRules() {
    }

    private static GameRule<Boolean> registerBoolean(String name, boolean defaultValue) {
        return Registry.register(
                BuiltInRegistries.GAME_RULE,
                Identifier.withDefaultNamespace(name),
                new GameRule<>(
                        GameRuleCategory.MISC,
                        GameRuleType.BOOL,
                        BoolArgumentType.bool(),
                        GameRuleTypeVisitor::visitBoolean,
                        Codec.BOOL,
                        value -> value ? 1 : 0,
                        defaultValue,
                        FeatureFlagSet.of()
                ));
    }

    /**
     * Reads the waterlogging rule. Clients have no game rule data, so they always report the
     * default and rely on the server-authoritative block state instead.
     */
    public static boolean waterlogging(LevelAccessor level) {
        return !(level instanceof ServerLevel server) || server.getGameRules().get(WATERLOGGING);
    }

    /** Reads the stair connecting rule, defaulting to {@code true} on the client. */
    public static boolean stairConnecting(LevelAccessor level) {
        return !(level instanceof ServerLevel server) || server.getGameRules().get(STAIR_CONNECTING);
    }

    /** Reads the ridable-players rule, defaulting to {@code false} on the client. */
    public static boolean playersCanBeRidden(LevelAccessor level) {
        return level instanceof ServerLevel server && server.getGameRules().get(PLAYERS_CAN_BE_RIDDEN);
    }

    /** Forces class initialisation so the rules are registered during mod startup. */
    public static void initialize() {
    }
}
