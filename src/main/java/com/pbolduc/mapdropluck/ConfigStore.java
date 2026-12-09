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
import net.runelite.client.config.ConfigManager;

/**
 * The key-value storage the kill log keeps its state in.
 *
 * <p>{@code ConfigManager} has no constructor anything outside RuneLite can call, so a log that
 * wrote to it directly could not be built in a test at all. Naming the calls it makes is what lets
 * a test hand it a map instead. Package-private on purpose: it is a seam, not an API.
 *
 * <p>The log is scoped to the RuneScape save profile, not to RuneLite's settings profile: a
 * different account on the same RuneLite profile must not inherit a previous account's kills. So
 * every read and write names the scope it was loaded under, and a character switch between the two
 * cannot write one character's log under another's name.
 */
interface ConfigStore
{
	/** Null means no character is selected. */
	@Nullable
	String scopeKey();

	@Nullable
	String getScoped(String scope, String key);

	void setScoped(String scope, String key, String value);

	void unsetScoped(String scope, String key);

	/** RuneLite's settings, under {@code group} and the RuneScape profile that is open. */
	static ConfigStore forRuneScapeProfile(ConfigManager configManager, String group)
	{
		return new ConfigStore()
		{
			@Nullable
			@Override
			public String scopeKey()
			{
				return configManager.getRSProfileKey();
			}

			@Nullable
			@Override
			public String getScoped(String scope, String key)
			{
				return configManager.getConfiguration(group, scope, key);
			}

			@Override
			public void setScoped(String scope, String key, String value)
			{
				configManager.setConfiguration(group, scope, key, value);
			}

			@Override
			public void unsetScoped(String scope, String key)
			{
				configManager.unsetConfiguration(group, scope, key);
			}
		};
	}
}
