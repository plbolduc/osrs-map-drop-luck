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

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

/**
 * The plugin's settings, and the group its kill log is kept under.
 *
 * <p>{@link #GROUP} is a wire format: it is where every player's log lives, so renaming it loses
 * every log. It is not the companion's {@code mapcompanion}, which still holds the log this plugin
 * copied its history from; see {@link CompanionHistory}.
 */
@ConfigGroup(DropLuckConfig.GROUP)
public interface DropLuckConfig extends Config
{
	String GROUP = "mapdropluck";

	@ConfigItem(
		keyName = "dropLuckChat",
		name = "Drop luck in chat",
		description = "When a rare drop lands, say in chat how lucky it was.",
		position = 1
	)
	default boolean dropLuckChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "infoBox",
		name = "On-screen box",
		description = "While you kill a monster with rare drops, show the kills since the last one.",
		position = 2
	)
	default boolean infoBox()
	{
		return true;
	}
}
