/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.game.support.touch_controller

import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.addon.quick.QuickCompatibilitySummary
import com.movtery.zalithlauncher.game.download.addon.quick.QuickDownloadRequest
import com.movtery.zalithlauncher.game.download.addon.quick.downloadQuickForVersions
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel

private const val TOUCH_CONTROLLER_MODRINTH_ID = "U7KwGAnT"

/**
 * Downloads TouchController and its required libraries into a freshly installed version.
 * Versions without a mod loader are left untouched.
 */
fun installTouchController(
    version: Version,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val info = version.getVersionInfo() ?: return
    if (listOf(ModLoader.FABRIC, ModLoader.FORGE, ModLoader.NEOFORGE).none(info::hasLoader)) return

    downloadQuickForVersions(
        request = QuickDownloadRequest(
            platform = Platform.MODRINTH,
            projectId = TOUCH_CONTROLLER_MODRINTH_ID,
            title = "TouchController",
            classes = PlatformClasses.MOD,
            summary = QuickCompatibilitySummary.Unknown
        ),
        versions = listOf(version),
        submitError = submitError
    )
}
