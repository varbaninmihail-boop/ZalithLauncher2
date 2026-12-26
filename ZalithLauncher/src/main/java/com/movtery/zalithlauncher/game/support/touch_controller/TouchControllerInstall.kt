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

import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.context.copyAssetFile
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.addon.quick.QuickCompatibilitySummary
import com.movtery.zalithlauncher.game.download.addon.quick.QuickDownloadRequest
import com.movtery.zalithlauncher.game.download.addon.quick.downloadQuickForVersions
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import java.io.File
import java.io.IOException

private const val TAG = "TouchControllerInstall"
private const val TOUCH_CONTROLLER_MODRINTH_ID = "U7KwGAnT"
private const val BUNDLED_DIR = "touchcontroller"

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

/**
 * Replaces the official mod with the bundled build of the same version, see touchcontroller/pocketcube.patch.
 * Other versions of the mod are not touched.
 */
fun useBundledTouchController(mod: File) {
    val context = GlobalContext.applicationContext
    val asset = "$BUNDLED_DIR/${mod.name}"
    val temp = File(mod.path + ".tmp")
    try {
        if (mod.name !in context.assets.list(BUNDLED_DIR).orEmpty()) return
        val size = context.assets.open(asset).use { it.available().toLong() }
        if (mod.length() == size) return

        //A half-written jar would break the game, so the mod is swapped only once the copy is complete
        context.copyAssetFile(fileName = asset, output = temp, overwrite = true)
        if (!temp.renameTo(mod)) throw IOException("Failed to replace ${mod.path}")
    } catch (e: IOException) {
        Logger.warning(TAG, "The official TouchController is kept", e)
        temp.delete()
    }
}
