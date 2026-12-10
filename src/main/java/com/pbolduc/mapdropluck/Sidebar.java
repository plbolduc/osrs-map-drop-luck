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

import java.awt.*;
import javax.annotation.Nullable;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import static net.runelite.client.ui.ColorScheme.DARK_GRAY_COLOR;

/**
 * The small set of Swing shapes the Drop luck card is built from.
 *
 * <p>These are OSRS Map Companion's, carried over unchanged with the card, so the card looks the
 * same in either plugin's sidebar and a fix to one is a fix that can be copied to the other. A
 * player who has both open side by side during the move should not be able to tell them apart.
 */
final class Sidebar
{
	private Sidebar()
	{
	}

	/** Sidebar's drawing hints for a hand-painted shape: antialiased, on a copy the caller disposes. */
	static Graphics2D smooth(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		return g2;
	}

	/**
	 * Pin a child to the left edge of the vertical stack.
	 *
	 * <p>A BoxLayout aligns its children by their own alignmentX, and JComponent's default is 0.5 —
	 * centred. Every row here is a left-edge row, so saying so once per child is what keeps the
	 * heading, the rows and the buttons on the same margin instead of each finding its own.
	 */
	static <T extends JComponent> T left(T component)
	{
		component.setAlignmentX(Component.LEFT_ALIGNMENT);
		return component;
	}

	/** A gap on the sidebar's own grey, the one most of them are on. */
	static JPanel gap(int height)
	{
		return gap(height, DARK_GRAY_COLOR);
	}

	static JPanel gap(int height, Color background)
	{
		JPanel spacer = new JPanel();
		spacer.setBackground(background);
		spacer.setPreferredSize(new Dimension(1, height));
		/* A plain panel's FlowLayout asks for 10px at least, and a squeezed column grows a gap to that. */
		spacer.setMinimumSize(new Dimension(0, height));
		return left(capped(spacer));
	}

	/** A vertical stack on the sidebar's own grey, the one most of them are on. */
	static JPanel column()
	{
		return column(DARK_GRAY_COLOR);
	}

	/** A vertical stack whose children keep the left margin — see {@link #left}. */
	static JPanel column(Color background)
	{
		return column(new JPanel(), background);
	}

	/** Makes {@code panel} one of those columns: every sidebar page and card starts as one. */
	static <T extends JPanel> T column(T panel, Color background)
	{
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(background);
		return left(panel);
	}

	/**
	 * A block of the darker grey RuneLite's own panels group things with — the loot tracker's
	 * boxes, the XP tracker's — so a fact and the action that belongs to it read as one thing.
	 */
	static JPanel card()
	{
		JPanel card = column(ColorScheme.DARKER_GRAY_COLOR);
		card.setBorder(new EmptyBorder(7, 8, 7, 8));
		return card;
	}

	/** Buttons side by side, sharing the width equally — however many of them are showing. */
	static JPanel row(Color background, JComponent... items)
	{
		JPanel row = new JPanel(new GridLayout(1, 0, 4, 0));
		row.setBackground(background);
		for (JComponent item : items)
		{
			row.add(item);
		}
		return row;
	}

	/**
	 * A strip of up to three parts as BorderLayout lays them: west and east at their own widths, the centre
	 * taking what is left. A part may be null. They are added west, centre, east, the order every strip
	 * built by hand added them in, so the children keep the order the tests read their words in.
	 */
	static JPanel bar(int gap, Color background, @Nullable Component west, @Nullable Component center, @Nullable Component east)
	{
		JPanel bar = new JPanel(new BorderLayout(gap, 0));
		bar.setBackground(background);
		Component[] parts = {west, center, east};
		String[] places = {BorderLayout.WEST, BorderLayout.CENTER, BorderLayout.EAST};
		for (int i = 0; i < 3; i++)
		{
			if (parts[i] != null)
			{
				bar.add(parts[i], places[i]);
			}
		}
		return bar;
	}

	/** No taller than it asks to be: a vertical BoxLayout stretches any child whose maximum allows it. */
	static <T extends JComponent> T capped(T component)
	{
		component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
		return component;
	}

	/** One component the full width of the column, at its own height. */
	static JPanel fill(JComponent component, Color background)
	{
		JPanel holder = new JPanel(new GridLayout(1, 1));
		holder.setBackground(background);
		holder.add(component);
		return left(capped(holder));
	}

	/**
	 * RuneLite's three faces, each at the one size its pixels were drawn for, as RuneLite's own panels
	 * use them: the small face for the sidebar's words, the regular one where a line stands a step
	 * above them, and the bold one for a heading. Never one of them derived to another size: a glyph is
	 * a grid of whole pixels, and at 11 or 12 the grid is squeezed unevenly, so letters come out at
	 * different widths and "T7 352" runs together.
	 */
	static <T extends Component> T small(T component)
	{
		component.setFont(FontManager.getRunescapeSmallFont());
		return component;
	}

	static <T extends Component> T regular(T component)
	{
		component.setFont(FontManager.getRunescapeFont());
		return component;
	}

	static <T extends Component> T bold(T component)
	{
		component.setFont(FontManager.getRunescapeBoldFont());
		return component;
	}

	/** A line in the small face and one ink, its words set later: the shape most of the sidebar's labels start from. */
	static JLabel label(Color colour)
	{
		JLabel label = small(new JLabel());
		label.setForeground(colour);
		return label;
	}

	/** The same with its words, wrapped at {@code width}: see {@link #setWrapped}. */
	static JLabel wrapped(String text, Color colour, int width)
	{
		JLabel label = label(colour);
		setWrapped(label, text, width);
		return label;
	}

	/** A button in the small face, for the actions that sit inside a card or beside a field. */
	static JButton smallButton(String text)
	{
		JButton button = small(new JButton(text));
		button.setMargin(new Insets(1, 6, 1, 6));
		return button;
	}

	/**
	 * One of a few choices, drawn as a tab: its words, and under the chosen one an orange line, as
	 * RuneLite's own tabs mark theirs. A box each drew three buttons where one question was asked.
	 */
	static JButton tab(String text, boolean chosen)
	{
		JButton tab = bare(small(new JButton(text)), 0, 0, 0);
		tab.setHorizontalAlignment(SwingConstants.CENTER);
		tab.setBorder(new CompoundBorder(new MatteBorder(0, 0, 2, 0, chosen ? ColorScheme.BRAND_ORANGE : ColorScheme.DARKER_GRAY_COLOR),
			new EmptyBorder(3, 0, 3, 0)));
		/* bare() stops a border being painted, which here is the line itself. */
		tab.setBorderPainted(true);
		hover(tab, chosen ? Color.WHITE : ColorScheme.LIGHT_GRAY_COLOR, Color.WHITE);
		return tab;
	}

	/** An action seldom wanted and not undone, so not a bar across the page: grey words, red under the pointer. */
	static JButton quietButton(String text)
	{
		JButton button = bare(small(new JButton(text)), 2, 0, 2);
		hover(button, ColorScheme.LIGHT_GRAY_COLOR, ColorScheme.PROGRESS_ERROR_COLOR);
		return button;
	}

	/** Words in {@code out}, and in {@code in} while the pointer is over them. */
	private static void hover(AbstractButton button, Color out, Color in)
	{
		button.setForeground(out);
		button.setRolloverEnabled(true);
		button.getModel().addChangeListener(e -> button.setForeground(button.getModel().isRollover() ? in : out));
	}

	/** A button that reads as a line of text, for a fold's own opener. */
	static JButton linkButton(String text)
	{
		JButton button = small(new JButton(text));
		button.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		button.setHorizontalAlignment(SwingConstants.LEFT);
		return bare(button, 3, 0, 3);
	}

	/** Run {@code edited} on every change to a field's words, whether typed, deleted or pasted. */
	static void onEdit(Document document, Runnable edited)
	{
		document.addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				edited.run();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				edited.run();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				edited.run();
			}
		});
	}

	/** Click a button only as a player could: one in its row and enabled. True when it was pressed. */
	static boolean press(@Nullable JButton button)
	{
		if (button == null || !button.isEnabled())
		{
			return false;
		}
		button.doClick();
		return true;
	}

	/** The markup that wraps {@code text} at {@code width}, escaped: a button's words wrap by it too. */
	static String html(@Nullable String text, int width)
	{
		return "<html><body width='" + width + "'>" + escape(text) + "</body></html>";
	}

	/** Null-safe: a name read from the game can be absent. */
	static String escape(@Nullable String text)
	{
		if (text == null)
		{
			return "";
		}
		return text
			   .replace("&", "&amp;")
			   .replace("<", "&lt;")
			   .replace(">", "&gt;");
	}

	/** A button drawn as only its text or icon, with the hand that says it is one, inset as given. */
	static <T extends AbstractButton> T bare(T button, int top, int left, int bottom)
	{
		button.setBorderPainted(false);
		button.setContentAreaFilled(false);
		button.setBorder(new EmptyBorder(top, left, bottom, 0));
		button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return button;
	}

	/**
	 * Set a label's text so that it wraps, and only when it changed.
	 *
	 * <p>Wrapping a JLabel means handing it HTML, which means the text has to be escaped first.
	 * Monster and item names come from the game and from a search the player types, and Swing's HTML
	 * renderer is a real one: an unescaped image tag would have the client fetch a remote address on
	 * sight. Escaping is what keeps this a label rather than a document.
	 *
	 * <p>The equality check is not for speed. Re-setting identical text still fires a property
	 * change and a repaint, once a second, for as long as the sidebar is open.
	 *
	 * <p>The width is an HTML attribute rather than the CSS {@code style='width:195px'} that this
	 * idiom is usually written with, because the CSS form does not actually constrain the label.
	 * Styled, a line asks for more than its column and the last word is cut off; as an attribute it
	 * asks for exactly the width given. It wraps either way, which is what makes the difference easy
	 * to miss — the text is not obviously broken, just quietly missing its right-hand edge.
	 */
	static void setWrapped(JLabel label, String text, int width)
	{
		String html = html(text, width);
		if (!html.equals(label.getText()))
		{
			label.setText(html);
		}
	}
}
