package com.duckblade.osrs.tfa.features.hporbs;

import com.duckblade.osrs.tfa.TfaConfig;
import com.duckblade.osrs.tfa.util.RaidState;
import net.runelite.api.Client;
import net.runelite.api.HashTable;
import net.runelite.api.WidgetNode;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetModalMode;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.callback.ClientThread;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SingleColumnHpOrbsTest
{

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

	private final Client client = mock(Client.class);
	private final ClientThread clientThread = mock(ClientThread.class);
	private final SingleColumnHpOrbs feature = new SingleColumnHpOrbs(client, clientThread);
	private final Geometry content = new Geometry();
	private final Geometry names = new Geometry();
	private final Geometry spectators = new Geometry();
	private final Geometry[] orbs = new Geometry[8];
	private final Geometry button1 = new Geometry();
	private final Geometry button2 = new Geometry();
	private final Geometry buttonSprite = new Geometry();

	@BeforeEach
	void setUp()
	{
		doAnswer(invocation ->
		{
			invocation.<Runnable>getArgument(0).run();
			return null;
		}).when(clientThread).invokeLater(any(Runnable.class));
		when(client.getWidget(InterfaceID.TfaHud.CONTENT)).thenReturn(content.widget);
		when(client.getWidget(InterfaceID.TfaHud.CONTENT_NAMES)).thenReturn(names.widget);
		when(client.getWidget(InterfaceID.TfaHud.CONTENT_SPECTATORS)).thenReturn(spectators.widget);
		for (int i = 0; i < ORB_IDS.length; i++)
		{
			orbs[i] = new Geometry();
			orbs[i].x = 0;
			orbs[i].y = (i / 2) * 35;
			orbs[i].xMode = i % 2 == 0 ? 0 : 2;
			when(client.getWidget(ORB_IDS[i])).thenReturn(orbs[i].widget);
		}
		when(button1.widget.getType()).thenReturn(WidgetType.LAYER);
		when(button2.widget.getType()).thenReturn(WidgetType.LAYER);
		when(buttonSprite.widget.getType()).thenReturn(WidgetType.GRAPHIC);
		when(content.widget.getChildren()).thenReturn(new Widget[]{
			button1.widget, buttonSprite.widget, button2.widget
		});
	}

	private void nativeLayout(int count)
	{
		nativeLayout(count, 34, 34, 1);
	}

	private void nativeLayout(int count, int orbWidth, int orbHeight, int gap)
	{
		int rows = (count + 1) / 2;
		names.width = 2 * orbWidth + gap;
		names.height = rows * orbHeight + (rows - 1) * gap;
		content.height = 366;
		button1.y = button2.y = 38 + names.height + 5;
		spectators.y = button1.y + 38;
		for (int i = 0; i < orbs.length; i++)
		{
			orbs[i].hidden = i >= count;
			orbs[i].width = orbWidth;
			orbs[i].height = orbHeight;
		}
	}

	private void assertSingleColumn(int count)
	{
		int height = count * 35 - 1;
		int delta = height - (((count + 1) / 2) * 35 - 1);
		assertEquals(34, names.width);
		assertEquals(height, names.height);
		assertEquals(366 + delta, content.height);
		assertEquals(38 + height + 5, button1.y);
		assertEquals(button1.y, button2.y);
		assertEquals(button1.y + 38, spectators.y);
		assertEquals(0, buttonSprite.y);
		for (int i = 0; i < count; i++)
		{
			assertEquals(0, orbs[i].x);
			assertEquals(0, orbs[i].xMode);
			assertEquals(i * 35, orbs[i].y);
		}
	}

	@Test
	void resizesClippingContainerAndMovesControlsForEveryPartySize()
	{
		for (int count = 1; count <= 8; count++)
		{
			nativeLayout(count);
			feature.onScriptPostFired(new ScriptPostFired(10034));
			assertSingleColumn(count);
		}
	}

	@Test
	void genericMaxProcedureDoesNotRelayoutTheHud()
	{
		nativeLayout(5);
		feature.onScriptPostFired(new ScriptPostFired(10031));
		feature.onScriptPostFired(new ScriptPostFired(1045));
		assertEquals(69, names.width);
		assertEquals(104, names.height);
		assertEquals(147, button1.y);

		feature.onScriptPostFired(new ScriptPostFired(10034));
		assertSingleColumn(5);
	}

	@Test
	void repeatedUpdatesAndRosterChangesDoNotAccumulateOffsets()
	{
		for (int count : new int[]{5, 5, 8, 1, 5})
		{
			nativeLayout(count);
			feature.onScriptPostFired(new ScriptPostFired(10034));
			assertSingleColumn(count);
		}
	}

	@Test
	void hiddenMiddleSlotsDoNotLeaveGaps()
	{
		nativeLayout(4);
		orbs[1].hidden = true;
		orbs[4].hidden = false;

		feature.onScriptPostFired(new ScriptPostFired(10034));

		assertEquals(139, names.height);
		assertEquals(0, orbs[0].y);
		assertEquals(35, orbs[2].y);
		assertEquals(70, orbs[3].y);
		assertEquals(105, orbs[4].y);
		assertEquals(182, button1.y);
		assertEquals(220, spectators.y);
	}

	@Test
	void derivesDimensionsAndGapFromTheFirstVisibleOrb()
	{
		nativeLayout(4, 40, 28, 3);
		orbs[0].hidden = true;
		orbs[0].width = 0;
		orbs[0].height = 0;
		orbs[4].hidden = false;

		feature.onScriptPostFired(new ScriptPostFired(10034));

		assertEquals(40, names.width);
		assertEquals(121, names.height);
		assertEquals(428, content.height);
		assertEquals(164, button1.y);
		assertEquals(164, button2.y);
		assertEquals(202, spectators.y);
		for (int i = 1; i <= 4; i++)
		{
			assertEquals(0, orbs[i].x);
			assertEquals((i - 1) * 31, orbs[i].y);
			assertEquals(40, orbs[i].width);
			assertEquals(28, orbs[i].height);
		}
	}

	@Test
	void nativeHiddenOrbsKeepTheirContainerCollapsed()
	{
		nativeLayout(5);
		names.hidden = true;
		names.width = 0;
		names.height = 0;

		feature.onScriptPostFired(new ScriptPostFired(10034));

		assertEquals(0, names.width);
		assertEquals(0, names.height);
		assertEquals(366, content.height);
		assertEquals(147, button1.y);
		assertEquals(147, button2.y);
		assertEquals(185, spectators.y);
	}

	@Test
	void singleColumnOrbsStayVisibleAndDoNotEnableTheBarOverlay()
	{
		TfaConfig config = mock(TfaConfig.class);
		RaidState inRaid = RaidState.builder().inRaid(true).build();
		when(config.hpOrbsMode()).thenReturn(HpOrbMode.ORBS);
		when(config.hpBarsSingleColumn()).thenReturn(true);

		assertTrue(feature.isEnabled(config, inRaid));
		assertFalse(new HealthBarsOverlay(client).isEnabled(config, inRaid));
		assertFalse(feature.isEnabled(config, RaidState.builder().build()));
		when(config.hpBarsSingleColumn()).thenReturn(false);
		assertFalse(feature.isEnabled(config, inRaid));

		when(config.hpOrbsMode()).thenReturn(HpOrbMode.HEALTH_BARS);
		assertFalse(feature.isEnabled(config, inRaid));
		assertTrue(new HealthBarsOverlay(client).isEnabled(config, inRaid));
	}

	@Test
	@SuppressWarnings("unchecked")
	void disablingReloadsTheNativeTwoColumnGeometryInEachClientLayout()
	{
		int[] parents = {
			InterfaceID.Toplevel.OVERLAY_HUD,
			InterfaceID.ToplevelOsrsStretch.OVERLAY_HUD,
			InterfaceID.ToplevelPreEoc.OVERLAY_HUD
		};
		for (int parent : parents)
		{
			nativeLayout(5);
			feature.onScriptPostFired(new ScriptPostFired(10034));
			assertSingleColumn(5);

			Widget universe = mock(Widget.class);
			when(universe.getParentId()).thenReturn(parent);
			when(client.getWidget(InterfaceID.TfaHud.UNIVERSE)).thenReturn(universe);
			WidgetNode node = mock(WidgetNode.class);
			when(node.getId()).thenReturn(InterfaceID.TFA_HUD);
			when(node.getModalMode()).thenReturn(WidgetModalMode.NON_MODAL);
			HashTable<WidgetNode> table = mock(HashTable.class);
			when(table.get(parent)).thenReturn(node);
			when(client.getComponentTable()).thenReturn(table);

			Geometry freshNames = new Geometry();
			Geometry freshSecondOrb = new Geometry();
			boolean[] unloaded = {false};
			doAnswer(invocation ->
			{
				unloaded[0] = invocation.getArgument(1);
				return null;
			}).when(client).closeInterface(eq(node), anyBoolean());
			when(client.openInterface(parent, InterfaceID.TFA_HUD, WidgetModalMode.NON_MODAL))
				.thenAnswer(invocation ->
				{
					if (unloaded[0])
					{
						freshNames.width = 69;
						freshNames.height = 104;
						freshSecondOrb.xMode = 2;
						when(client.getWidget(InterfaceID.TfaHud.CONTENT_NAMES))
							.thenReturn(freshNames.widget);
						when(client.getWidget(InterfaceID.TfaHud._1_CONTAINER))
							.thenReturn(freshSecondOrb.widget);
					}
					return mock(WidgetNode.class);
				});

			feature.shutDown();

			assertNotSame(names.widget, client.getWidget(InterfaceID.TfaHud.CONTENT_NAMES));
			assertEquals(69, client.getWidget(InterfaceID.TfaHud.CONTENT_NAMES).getOriginalWidth());
			assertEquals(104, client.getWidget(InterfaceID.TfaHud.CONTENT_NAMES).getOriginalHeight());
			assertSame(freshSecondOrb.widget, client.getWidget(InterfaceID.TfaHud._1_CONTAINER));
			assertEquals(2, client.getWidget(InterfaceID.TfaHud._1_CONTAINER).getXPositionMode());

			when(client.getWidget(InterfaceID.TfaHud.CONTENT_NAMES)).thenReturn(names.widget);
			when(client.getWidget(InterfaceID.TfaHud._1_CONTAINER)).thenReturn(orbs[1].widget);
		}
	}

	@Test
	@SuppressWarnings("unchecked")
	void queuedCleanupLeavesClosedOrReplacedInterfacesAlone()
	{
		int parent = InterfaceID.Toplevel.OVERLAY_HUD;
		Widget universe = mock(Widget.class);
		when(universe.getParentId()).thenReturn(parent);
		when(client.getWidget(InterfaceID.TfaHud.UNIVERSE)).thenReturn(universe);
		HashTable<WidgetNode> table = mock(HashTable.class);
		when(client.getComponentTable()).thenReturn(table);
		WidgetNode originalNode = mock(WidgetNode.class);
		when(originalNode.getId()).thenReturn(InterfaceID.TFA_HUD);
		WidgetNode replacementNode = mock(WidgetNode.class);
		when(replacementNode.getId()).thenReturn(InterfaceID.TFA_HUD + 1);
		Runnable[] pending = {null};
		doAnswer(invocation ->
		{
			pending[0] = invocation.getArgument(0);
			return null;
		}).when(clientThread).invokeLater(any(Runnable.class));

		for (WidgetNode currentNode : new WidgetNode[]{null, replacementNode})
		{
			when(table.get(parent)).thenReturn(originalNode);
			feature.shutDown();
			when(table.get(parent)).thenReturn(currentNode);

			pending[0].run();

			verify(client, never()).closeInterface(any(WidgetNode.class), anyBoolean());
			verify(client, never()).openInterface(anyInt(), anyInt(), anyInt());
		}
	}

	private static class Geometry
	{
		private final Widget widget = mock(Widget.class);
		private int x;
		private int y;
		private int width;
		private int height;
		private int xMode;
		private boolean hidden;

		private Geometry()
		{
			when(widget.getOriginalX()).thenAnswer(invocation -> x);
			when(widget.getOriginalY()).thenAnswer(invocation -> y);
			when(widget.getXPositionMode()).thenAnswer(invocation -> xMode);
			when(widget.getOriginalWidth()).thenAnswer(invocation -> width);
			when(widget.getOriginalHeight()).thenAnswer(invocation -> height);
			when(widget.isSelfHidden()).thenAnswer(invocation -> hidden);
			doAnswer(invocation ->
			{
				x = invocation.getArgument(0);
				return widget;
			})
				.when(widget).setOriginalX(anyInt());
			doAnswer(invocation ->
			{
				y = invocation.getArgument(0);
				return widget;
			})
				.when(widget).setOriginalY(anyInt());
			doAnswer(invocation ->
			{
				width = invocation.getArgument(0);
				return widget;
			})
				.when(widget).setOriginalWidth(anyInt());
			doAnswer(invocation ->
			{
				height = invocation.getArgument(0);
				return widget;
			})
				.when(widget).setOriginalHeight(anyInt());
			doAnswer(invocation ->
			{
				xMode = invocation.getArgument(0);
				return widget;
			})
				.when(widget).setXPositionMode(anyInt());
		}
	}

}
