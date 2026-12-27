/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.util;

import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

public enum BBEModCompat
{
	;
	
	private static final DefaultArtifactVersion FIRST_BROKEN =
		new DefaultArtifactVersion("1.3.2");
	private static final DefaultArtifactVersion FIRST_FIXED =
		new DefaultArtifactVersion("1.3.4");
	
	public static boolean isBrokenBBEInstalled()
	{
		return ModUtils.getVersion("betterblockentities")
			.map(DefaultArtifactVersion::new)
			.map(version -> version.compareTo(FIRST_BROKEN) >= 0
				&& version.compareTo(FIRST_FIXED) < 0)
			.orElse(false);
	}
}
