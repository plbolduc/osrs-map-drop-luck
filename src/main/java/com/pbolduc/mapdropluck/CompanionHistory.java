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

import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.config.ConfigManager;

/**
 * Brings a character's kill log across from OSRS Map Companion, once.
 *
 * <p>Drop luck began inside the companion, which kept the log under its own config group. A player
 * who installs this plugin has months of kills there, and a card that starts again at zero tells
 * them they have never had a drop they have had. So the first time this plugin reads a character,
 * it copies the companion's log, pin and diary reading for that character into its own group, and
 * never reads the companion's again: the copy is the history, and from then on this plugin keeps
 * its own. It only reads; the companion's values stay exactly as they were.
 *
 * <p>A flag beside the log, rather than "copy whenever ours is empty", because clearing the log
 * empties ours on purpose: an import keyed on emptiness would hand the cleared history straight
 * back. The flag is per character, set whether or not the companion had anything, so a character
 * the companion never saw is asked once and not on every load.
 */
@Singleton
final class CompanionHistory implements ConfigStore
{
	/** The companion's config group, where its log lived. */
	static final String COMPANION_GROUP = "mapcompanion";
	/** The companion's keys this plugin kept the same names for; see {@link LootLog}. */
	static final String[] KEYS = {LootLog.STORE_KEY, LootLog.PIN_KEY, LootLog.KOUREND_EASY_KEY};
	/** Set per character once the companion's log has been looked for. */
	static final String IMPORTED_KEY = "importedFromCompanion";

	private final ConfigStore own;
	private final ConfigStore companion;
	/** A character whose log was just copied, until the plugin has said so once. Any thread. */
	private volatile boolean copied;

	@Inject
	CompanionHistory(ConfigManager configManager)
	{
		this(ConfigStore.forRuneScapeProfile(configManager, DropLuckConfig.GROUP),
			ConfigStore.forRuneScapeProfile(configManager, COMPANION_GROUP));
	}

	CompanionHistory(ConfigStore own, ConfigStore companion)
	{
		this.own = own;
		this.companion = companion;
	}

	/**
	 * Whether a log was copied since this was last asked, so the player is told once that their
	 * history came across. A copy nobody mentions looks like a plugin that somehow knew their kills.
	 */
	boolean takeCopied()
	{
		boolean was = copied;
		copied = false;
		return was;
	}

	@Nullable
	@Override
	public String scopeKey()
	{
		return own.scopeKey();
	}

	@Nullable
	@Override
	public String getScoped(String scope, String key)
	{
		importOnce(scope);
		return own.getScoped(scope, key);
	}

	@Override
	public void setScoped(String scope, String key, String value)
	{
		importOnce(scope);
		own.setScoped(scope, key, value);
	}

	@Override
	public void unsetScoped(String scope, String key)
	{
		importOnce(scope);
		own.unsetScoped(scope, key);
	}

	/**
	 * Copy what this plugin does not have yet. A key already here is kept: it is newer than the
	 * companion's by definition, since nothing writes here before the import.
	 */
	private void importOnce(String scope)
	{
		if (scope == null || own.getScoped(scope, IMPORTED_KEY) != null)
		{
			return;
		}
		for (String key : KEYS)
		{
			String theirs = companion.getScoped(scope, key);
			if (theirs != null && own.getScoped(scope, key) == null)
			{
				own.setScoped(scope, key, theirs);
				copied |= LootLog.STORE_KEY.equals(key);
			}
		}
		own.setScoped(scope, IMPORTED_KEY, "true");
	}
}
