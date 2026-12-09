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

import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;

/**
 * The log's storage as a map, for tests: one character, always selected, so every key is that
 * character's. A test that needs a second character or a switch mid-write has its own.
 */
final class TestStore implements ConfigStore, DropLuckPanel.Fold
{
	static final String SCOPE = "test";

	private final Map<String, String> values = new LinkedHashMap<>();

	@Nullable
	@Override
	public String scopeKey()
	{
		return SCOPE;
	}

	@Nullable
	@Override
	public synchronized String getScoped(String scope, String key)
	{
		return values.get(scope + ":" + key);
	}

	@Override
	public synchronized void setScoped(String scope, String key, String value)
	{
		values.put(scope + ":" + key, value);
	}

	@Override
	public synchronized void unsetScoped(String scope, String key)
	{
		values.remove(scope + ":" + key);
	}

	@Nullable
	String get(String key)
	{
		return getScoped(SCOPE, key);
	}

	void set(String key, String value)
	{
		setScoped(SCOPE, key, value);
	}

	@Override
	public boolean folded()
	{
		return Boolean.parseBoolean(get(DropLuckPanel.FOLDED));
	}

	@Override
	public void folded(boolean folded)
	{
		set(DropLuckPanel.FOLDED, Boolean.toString(folded));
	}
}
