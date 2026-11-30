package com.duckblade.osrs.tfa.features.practice;

import com.duckblade.osrs.tfa.TfaConfig;
import com.duckblade.osrs.tfa.module.PluginLifecycleComponent;
import com.duckblade.osrs.tfa.util.RaidState;
import com.duckblade.osrs.tfa.util.RaidStateChanged;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.ChatMessageType;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

@Singleton
public class GuthixRootCounter
	extends OverlayPanel
	implements PluginLifecycleComponent
{

	private static final String MESSAGE_ROOT_CONSUMED = "You take a bite of the root. It grows back immediately.";
	private static final int PHASE_FIGHTING = 1;

	private volatile int consumptions;

	@Inject
	public GuthixRootCounter()
	{
		setPosition(OverlayPosition.ABOVE_CHATBOX_RIGHT);
	}

	@Override
	public boolean isEnabled(TfaConfig config, RaidState raidState)
	{
		return raidState.isInRaid() &&
			raidState.isPractice() &&
			raidState.getCurrentRoom() != null &&
			raidState.getCurrentRoom().isBossRoom() &&
			config.guthixRootCounter();
	}

	@Override
	public void startUp()
	{
		consumptions = 0;
	}

	@Subscribe
	public void onRaidStateChanged(RaidStateChanged e)
	{
		RaidState previous = e.getPreviousState();
		RaidState current = e.getNewState();

		// there's no room-reset when retrying, so we reset the counter from any non-1 phase (i.e. PHASE_UNSTARTED or PHASE_COMPLETED) to phase 1
		// (and same room)
		if (previous.getCurrentRoom() == current.getCurrentRoom() &&
			previous.getPhase() != PHASE_FIGHTING &&
			current.getPhase() == PHASE_FIGHTING)
		{
			consumptions = 0;
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage e)
	{
		if (e.getType() == ChatMessageType.SPAM &&
			MESSAGE_ROOT_CONSUMED.equals(e.getMessage()))
		{
			consumptions++;
		}
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		panelComponent.getChildren().add(
			TitleComponent.builder()
				.text("Practice Mode")
				.color(Color.GREEN)
				.build()
		);
		panelComponent.getChildren().add(
			LineComponent.builder()
				.left("Roots Consumed:")
				.right(String.valueOf(consumptions))
				.build()
		);

		return super.render(graphics);
	}
}
