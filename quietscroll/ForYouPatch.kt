// SPDX-License-Identifier: GPL-3.0-only
// Uses the pinned Hushfeed CommonParamsHandlerFingerprint and commonParamsFill.
package app.morphe.patches.tiktok.quietscroll

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tiktok.misc.spoof.region.CommonParamsHandlerFingerprint
import app.morphe.patches.tiktok.misc.spoof.region.commonParamsFill
import app.morphe.patches.tiktok.misc.settings.settingsPatch
import app.morphe.util.addInstruction
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.implementationOrPatchException

private const val ADAPTER = "Lapp/morphe/extension/tiktok/quietscroll/ForYou;"

@Suppress("unused")
val forYouRegionPatch = bytecodePatch(
    name = "QuietScroll For You region",
    description = "Adds an optional country preference for new For You recommendations. Starts off. Results depend on TikTok. No account or SIM changes.",
    default = true,
) {
    category("Feed")
    compatibleWith(*AppCompatibilities.tiktok())
    dependsOn(settingsPatch)
    execute {
        val handler = CommonParamsHandlerFingerprint.method
        val fill = commonParamsFill(handler) ?: throw PatchException("Could not identify the feed parameter map.")
        val request = handler.implementationOrPatchException("QuietScroll For You region").registerCount - 2
        if (fill.mapRegister !in 0..15 || request !in 0..15 || request == fill.mapRegister)
            throw PatchException("Unsupported feed handler layout.")
        val reg = "v${fill.mapRegister}"
        // The request owns this new map. No global change to locale or device settings.
        handler.addInstruction(fill.fillAt + 1, "invoke-static { $reg }, $ADAPTER->finish(Ljava/util/Map;)V")
        handler.addInstructionsAtControlFlowLabel(fill.mapAt, """
            iget-object $reg, p1, ${fill.requestField}
            iget-object $reg, $reg, ${fill.urlField}
            invoke-virtual { $reg }, ${fill.pathGetter}
            move-result-object $reg
            invoke-static { $reg }, $ADAPTER->begin(Ljava/lang/String;)V
        """)
        val marker = resourceFile("assets/quietscroll-foryou.txt")
        marker.parentFile?.mkdirs()
        marker.writeText("1")
    }
}
