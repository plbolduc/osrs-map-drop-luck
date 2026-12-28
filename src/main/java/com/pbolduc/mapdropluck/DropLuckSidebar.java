/*
 * Copyright (c) 2026, pbolduc
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.pbolduc.mapdropluck;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;
import static com.pbolduc.mapdropluck.Sidebar.*;
import static net.runelite.client.ui.ColorScheme.DARK_GRAY_COLOR;

/**
 * The sidebar page: Drop luck's heading, the card, and the button that forgets the log.
 *
 * <p>The card is {@link DropLuckPanel}, unchanged from the companion, where it sat as one section of
 * a longer page. Here it is the page, so what the companion's page did around it is done here: the
 * heading, given up while the card's own first row says "Drop luck"; the line saying a world is not
 * counted; and the once-a-second redraw while the page is open.
 *
 * <p>RuneLite scrolls a page through the wrapper {@link PluginPanel} builds round it, so it is built
 * with one: a card, a table shown in full and the list can each be taller than the window.
 */
final class DropLuckSidebar extends PluginPanel
{
	private static final int TEXT_WIDTH = PluginPanel.PANEL_WIDTH - 30;

	private final LootLog log;
	private final DropLuckPanel card;
	private final JLabel heading = sectionHead(DropLuckPanel.HEADING);
	private final JPanel headingGap = gap(3);
	private final JLabel warning = label(ColorScheme.BRAND_ORANGE);
	private final JLabel paused = wrapped(LootLog.PAUSED, ColorScheme.LIGHT_GRAY_COLOR, TEXT_WIDTH);
	/**
	 * The page with nothing counted yet. In the companion the section simply hid; as a page of its
	 * own, hiding leaves a heading over nothing, which reads as broken rather than as empty.
	 */
	private final JLabel empty = wrapped(Words.of("luck.empty"), ColorScheme.LIGHT_GRAY_COLOR, TEXT_WIDTH);
	/** The log belongs to a character, so with none logged in there is nothing to show yet, not nothing counted. */
	private final JLabel loggedOut = wrapped(Words.of("luck.loggedOut"), ColorScheme.LIGHT_GRAY_COLOR, TEXT_WIDTH);
	private final BooleanSupplier loggedIn;
	private final JButton forget = quietButton("Forget kill log");
	/** Everything counted, in a few words: the card shows one monster, and this is the rest. */
	private final JLabel counted = label(ColorScheme.LIGHT_GRAY_COLOR);
	private final JPanel foot = column();

	/**
	 * Started when the page opens and stopped when it closes, never from the constructor: a Swing
	 * timer holds its listener, so one started here would keep this page alive after the plugin was
	 * turned off and go on redrawing it for nobody.
	 */
	private final Timer timer = new Timer(1000, e -> refresh());

	DropLuckSidebar(LootLog log, @Nullable DropLuckPanel.Pictures pictures, DropLuckPanel.Fold fold,
		BooleanSupplier loggedIn, BooleanSupplier confirmForget)
	{
		this.log = log;
		this.loggedIn = loggedIn;
		this.card = new DropLuckPanel(log, pictures, fold);
		setLayout(new BorderLayout());
		setBackground(DARK_GRAY_COLOR);
		setBorder(new EmptyBorder(10, 10, 10, 10));
		JPanel page = column();
		page.add(heading);
		page.add(headingGap);
		page.add(loggedOut);
		page.add(warning);
		page.add(paused);
		page.add(empty);
		page.add(card);
		page.add(gap(10));
		foot.add(counted);
		foot.add(gap(4));
		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		right.setBackground(DARK_GRAY_COLOR);
		right.add(forget);
		foot.add(fill(right, DARK_GRAY_COLOR));
		page.add(foot);
		add(page, BorderLayout.NORTH);
		forget.setToolTipText("Forget this character's kills and drops");
		forget.addActionListener(e ->
		{
			log.forget(confirmForget);
			refresh();
		});
		refresh();
	}

	@Override
	public void onActivate()
	{
		refresh();
		timer.start();
	}

	@Override
	public void onDeactivate()
	{
		timer.stop();
	}

	/** Redraws only when the card's words change, so a click or a search is never painted over. */
	void refresh()
	{
		boolean in = loggedIn.getAsBoolean();
		boolean isPaused = in && log.paused();
		card.refresh();
		loggedOut.setVisible(!in);
		paused.setVisible(isPaused);
		String problem = log.warning();
		warning.setVisible(problem != null);
		if (problem != null)
		{
			setWrapped(warning, problem, TEXT_WIDTH);
		}
		empty.setVisible(in && !isPaused && problem == null && !card.hasContent());
		boolean headed = !isPaused && card.namesItself();
		heading.setVisible(!headed);
		headingGap.setVisible(!headed);
		foot.setVisible(in && log.hasLog());
		counted.setText(countedText(log.monsters()));
	}

	/** Counts in their own units, or attempts where the log spans different activities. */
	static String countedText(java.util.List<LootLog.Monster> monsters)
	{
		if (monsters.isEmpty())
		{
			return "";
		}
		LootLog.Monster first = monsters.get(0);
		long total = LootLog.attempts(monsters);
		boolean mixed = monsters.stream().anyMatch(monster -> !first.unit.equals(monster.unit));
		String count = mixed ? DropOdds.count(total) + " attempts" : DropLuckView.units(first, total);
		if (monsters.size() == 1)
		{
			return count + " counted";
		}
		return count + " across " + DropOdds.count(monsters.size()) + " sources";
	}

	/** A section's name: bold and grey, as RuneLite's own settings name a section. */
	private static JLabel sectionHead(String text)
	{
		JLabel label = bold(new JLabel(text));
		label.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		return label;
	}
}
