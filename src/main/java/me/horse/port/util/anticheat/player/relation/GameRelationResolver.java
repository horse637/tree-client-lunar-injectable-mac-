package me.horse.port.util.anticheat.player.relation;

import me.horse.port.util.anticheat.player.TabPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import me.horse.port.Engine;
import me.horse.port.hypixel.HypixelGame;
import net.minecraft.scoreboard.Team;

public final class GameRelationResolver extends RelationResolver {
    public Object field4;
    @Override public PlayerRelation resolve(RelationCache player, ScorePlayerTeam team) {
        if (team.nameTagVisibility == Team.EnumVisible.NEVER) return PlayerRelation.NO_ACTION;
        return player.info.getResponseTime() != 0 || Engine.gameStateTracker.state.game == HypixelGame.DUELS
                ? PlayerRelation.VALID_PLAYER : PlayerRelation.NO_ACTION;
    }
}
