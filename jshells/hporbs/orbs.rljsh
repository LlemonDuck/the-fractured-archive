{
	int parent;
	switch (client.getTopLevelInterfaceId())
	{
		case InterfaceID.TOPLEVEL:
			parent = InterfaceID.Toplevel.OVERLAY_HUD;
			break;
		case InterfaceID.TOPLEVEL_OSRS_STRETCH:
			parent = InterfaceID.ToplevelOsrsStretch.OVERLAY_HUD;
			break;
		case InterfaceID.TOPLEVEL_PRE_EOC:
			parent = InterfaceID.ToplevelPreEoc.OVERLAY_HUD;
			break;
		default:
			throw new IllegalStateException("Unsupported client layout");
	}

	int HP_NULL = 0;
	int HP_DEAD = 30;
	int HP_UNAVAILABLE = 31;

	client.setVarbit(VarbitID.TFA_CLIENT_P0, 27);
	client.setVarbit(VarbitID.TFA_CLIENT_P1, 15);
	client.setVarbit(VarbitID.TFA_CLIENT_P2, 1);
	client.setVarbit(VarbitID.TFA_CLIENT_P3, HP_DEAD);
	client.setVarbit(VarbitID.TFA_CLIENT_P4, HP_UNAVAILABLE);
	client.setVarbit(VarbitID.TFA_CLIENT_P5, HP_NULL);
	client.setVarbit(VarbitID.TFA_CLIENT_P6, HP_NULL);
	client.setVarbit(VarbitID.TFA_CLIENT_P7, HP_NULL);
	subscribe(GameTick.class, e -> {
		for (int i = 0; i < 3; i++) {
			int varb = VarbitID.TFA_CLIENT_P0 + i;
			int hp = client.getVarbitValue(varb) + 1;
			if (hp == 0 || hp > 27) hp = 1;
			client.setVarbit(varb, hp);
		}
	});

	// 0: all simulated; 1–8: that slot uses your real HP and displays "Me".
	client.setVarbit(VarbitID.TFA_CLIENT_PARTYSLOT, 1);
	client.setVarbit(VarbitID.TFA_CLIENT_HIDEPLAYERS, 0);
	client.setVarbit(VarbitID.TFA_CLIENT_SPECTATE_MODE, 2);
	client.setVarbit(VarbitID.TFA_CLIENT_SKIP_PHASE_MODE, 1);
	client.setVarbit(VarbitID.TFA_CLIENT_NUM_EXTERNAL_SPECTATORS, 3);

	client.setVarcStrValue(VarClientID.TFA_CLIENT_NAME0, "LlemonDuck");
	client.setVarcStrValue(VarClientID.TFA_CLIENT_NAME1, "Player 2");
	client.setVarcStrValue(VarClientID.TFA_CLIENT_NAME2, "3rd player");
	client.setVarcStrValue(VarClientID.TFA_CLIENT_NAME3, "Dead");
	client.setVarcStrValue(VarClientID.TFA_CLIENT_NAME4, "Left");
	client.setVarcStrValue(VarClientID.TFA_CLIENT_NAME5, "");
	client.setVarcStrValue(VarClientID.TFA_CLIENT_NAME6, "");
	client.setVarcStrValue(VarClientID.TFA_CLIENT_NAME7, "");

	client.openInterface(parent, InterfaceID.TFA_HUD, WidgetModalMode.NON_MODAL);
	cleanup(() -> {
		var node = client.getComponentTable().get((long) parent);
		if (node != null && node.getId() == InterfaceID.TFA_HUD)
		{
			client.closeInterface(node, true);
		}
	});

	client.runScript(
		10031,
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

	log.debug("created hp orbs");
}