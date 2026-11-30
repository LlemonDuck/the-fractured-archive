package com.duckblade.osrs.tfa.features.moia;

import com.duckblade.osrs.tfa.TfaConfig;
import com.duckblade.osrs.tfa.module.PluginLifecycleComponent;
import com.duckblade.osrs.tfa.util.RaidRoom;
import com.duckblade.osrs.tfa.util.RaidState;
import com.google.common.annotations.VisibleForTesting;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.RequiredArgsConstructor;
import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.api.Player;
import net.runelite.api.Tile;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.client.eventbus.Subscribe;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RemoveMoiaWalkSceneryTiles
	implements PluginLifecycleComponent
{

	private static final String ENTRY_WALK_HERE = "Walk here";

	@VisibleForTesting
	static final WorldArea WALKABLE_ARENA = new WorldArea(4059, 5659, 9, 9, 0);

	private final Client client;

	@Override
	public boolean isEnabled(TfaConfig config, RaidState raidState)
	{
		return raidState.getCurrentRoom() == RaidRoom.MOIA &&
			config.moiaRemoveWalkSceneryTiles();
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked e)
	{
		if (!isWalkHere(e.getMenuAction(), e.getMenuOption()))
		{
			return;
		}

		WorldPoint player = playerPoint();
		WorldPoint target = hoveredPoint();
		if (player != null && target != null && shouldRemove(player, target))
		{
			e.consume();
		}
	}

	@VisibleForTesting
	static boolean isWalkHere(MenuAction type, String option)
	{
		return type == MenuAction.WALK && ENTRY_WALK_HERE.equals(option);
	}

	@VisibleForTesting
	static boolean shouldRemove(WorldPoint player, WorldPoint target)
	{
		// only when player is in the fight area + tile is not
		return WALKABLE_ARENA.contains(player) && !WALKABLE_ARENA.contains(target);
	}

	private WorldPoint playerPoint()
	{
		Player p = client.getLocalPlayer();
		LocalPoint lp = p == null ? null : p.getLocalLocation();
		return lp == null ? null : WorldPoint.fromLocalInstance(client, lp);
	}

	private WorldPoint hoveredPoint()
	{
		Tile t = client.getTopLevelWorldView().getSelectedSceneTile();
		LocalPoint lp = t == null ? null : t.getLocalLocation();
		return lp == null ? null : WorldPoint.fromLocalInstance(client, lp);
	}
}
