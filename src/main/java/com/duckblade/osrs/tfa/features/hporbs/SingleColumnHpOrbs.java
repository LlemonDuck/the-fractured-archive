package com.duckblade.osrs.tfa.features.hporbs;

import com.duckblade.osrs.tfa.TfaConfig;
import com.duckblade.osrs.tfa.module.PluginLifecycleComponent;
import com.duckblade.osrs.tfa.util.RaidState;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.RequiredArgsConstructor;
import net.runelite.api.Client;
import net.runelite.api.WidgetNode;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetPositionMode;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.Subscribe;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SingleColumnHpOrbs
	implements PluginLifecycleComponent
{

	private static final int SCRIPT_ID_BUILD_HUD = 10031;
	private static final int SCRIPT_ID_UPDATE_HUD = 10034;
	private static final int[] ORB_IDS = {
		InterfaceID.TfaHud._0_CONTAINER,
		InterfaceID.TfaHud._1_CONTAINER,
		InterfaceID.TfaHud._2_CONTAINER,
		InterfaceID.TfaHud._3_CONTAINER,
		InterfaceID.TfaHud._4_CONTAINER,
		InterfaceID.TfaHud._5_CONTAINER,
		InterfaceID.TfaHud._6_CONTAINER,
		InterfaceID.TfaHud._7_CONTAINER
	};

	private final Client client;
	private final ClientThread clientThread;

	@Override
	public boolean isEnabled(TfaConfig config, RaidState raidState)
	{
		return raidState.isInRaid() &&
			config.hpOrbsMode() == HpOrbMode.ORBS &&
			config.hpBarsSingleColumn();
	}

	@Override
	public void startUp()
	{
		clientThread.invokeLater(this::rebuildHud);
	}

	@Override
	public void shutDown()
	{
		clientThread.invokeLater(this::rebuildHud);
	}

	@Subscribe
	public void onScriptPostFired(ScriptPostFired event)
	{
		if (event.getScriptId() != SCRIPT_ID_UPDATE_HUD)
		{
			return;
		}

		Widget content = client.getWidget(InterfaceID.TfaHud.CONTENT);
		Widget names = client.getWidget(InterfaceID.TfaHud.CONTENT_NAMES);
		Widget spectators = client.getWidget(InterfaceID.TfaHud.CONTENT_SPECTATORS);
		if (content == null || names == null || spectators == null || names.isHidden())
		{
			return;
		}

		Widget referenceOrb = client.getWidget(ORB_IDS[0]);
		if (referenceOrb == null || referenceOrb.isHidden())
		{
			return;
		}

		// figure out how many orbs need to be moved (used for container height calculations)
		int count = 0;
		for (int orbId : ORB_IDS)
		{
			Widget orb = client.getWidget(orbId);
			if (orb != null && !orb.isHidden())
			{
				count++;
			}
		}

		// compute new placements
		int orbWidth = referenceOrb.getOriginalWidth();
		int gap = names.getOriginalWidth() - 2 * orbWidth;
		int spacing = referenceOrb.getOriginalHeight() + gap;

		// move the orbs to their new spots
		for (int i = 0; i < count; i++)
		{
			int id = ORB_IDS[i];
			Widget orb = client.getWidget(id);
			if (orb != null && !orb.isHidden())
			{
				orb.setXPositionMode(WidgetPositionMode.ABSOLUTE_LEFT);
				orb.setYPositionMode(WidgetPositionMode.ABSOLUTE_TOP);
				orb.setOriginalX(0);
				orb.setOriginalY(id * spacing);
			}
		}

		// grow the parent for the new vertical space we took up
		int height = count * spacing - gap;
		int delta = height - names.getOriginalHeight();
		names.setOriginalWidth(orbWidth);
		names.setOriginalHeight(height);

		// spectator buttons are the only dynamic children
		Widget[] children = content.getDynamicChildren();
		if (children != null)
		{
			for (Widget child : children)
			{
				child.setOriginalY(child.getOriginalY() + delta);
			}
		}

		spectators.setOriginalY(spectators.getOriginalY() + delta);
		content.setOriginalHeight(content.getOriginalHeight() + delta);
		content.revalidate();
	}

	private void rebuildHud()
	{
		Widget universe = client.getWidget(InterfaceID.TfaHud.UNIVERSE);
		if (universe == null)
		{
			return;
		}

		int parent = universe.getParentId();
		WidgetNode node = client.getComponentTable().get(parent);
		if (node == null || node.getId() != InterfaceID.TFA_HUD)
		{
			return;
		}

		int modalMode = node.getModalMode();
		// Script 10031 initializes dynamic content but does not restore static widget geometry.
		client.closeInterface(node, true);
		client.openInterface(parent, InterfaceID.TFA_HUD, modalMode);
		client.runScript(
			SCRIPT_ID_BUILD_HUD,
			InterfaceID.TfaHud.UNIVERSE,
			InterfaceID.TfaHud.CONTENT,
			InterfaceID.TfaHud.DODGER,
			InterfaceID.TfaHud.CONTENT_NAMES,
			InterfaceID.TfaHud._0_CONTAINER,
			InterfaceID.TfaHud._0_FILLER,
			InterfaceID.TfaHud._1_CONTAINER,
			InterfaceID.TfaHud._1_FILLER,
			InterfaceID.TfaHud._2_CONTAINER,
			InterfaceID.TfaHud._2_FILLER,
			InterfaceID.TfaHud._3_CONTAINER,
			InterfaceID.TfaHud._3_FILLER,
			InterfaceID.TfaHud._4_CONTAINER,
			InterfaceID.TfaHud._4_FILLER,
			InterfaceID.TfaHud._5_CONTAINER,
			InterfaceID.TfaHud._5_FILLER,
			InterfaceID.TfaHud._6_CONTAINER,
			InterfaceID.TfaHud._6_FILLER,
			InterfaceID.TfaHud._7_CONTAINER,
			InterfaceID.TfaHud._7_FILLER,
			InterfaceID.TfaHud.TOOLTIP,
			InterfaceID.TfaHud.CONTENT_DETAILS,
			InterfaceID.TfaHud.CONTENT_SPECTATORS
		);
	}

}
