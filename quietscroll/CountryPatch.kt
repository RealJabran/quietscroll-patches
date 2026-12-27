// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.patches.tiktok.quietscroll

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tiktok.feedfilter.feedFilterPatch
import java.util.Locale

@Suppress("unused")
val quietScrollCountryPatch = patch(
    name = "QuietScroll country preferences",
    description = "Choose feed countries on first launch or in QuietScroll. Filters new posts by their region. Your TikTok account country stays the same.",
    default = true,
) {
    category("Feed")
    compatibleWith(*AppCompatibilities.tiktokAndLite())
    dependsOn(feedFilterPatch)
    val preference by stringOption(
        key = "postCountries",
        default = "WORLD",
        title = "Post countries",
        description = "WORLD for no extra filter, or ISO codes separated by commas, such as US,GB,PK.",
        required = true,
    )
    execute {
        val value = preference.orEmpty().trim().uppercase(Locale.ROOT)
        val countries = value.split(',').map { it.trim() }.distinct()
        val iso = Locale.getISOCountries().toSet()
        if (value != "WORLD" && (countries.size > 50 || countries.any { it !in iso })) {
            throw PatchException("Use WORLD or up to 50 two-letter country codes, for example US,PK.")
        }
        val marker = resourceFile("assets/quietscroll-countries.txt")
        if (marker.exists()) throw PatchException("QuietScroll is already present. Use the original APK.")
        marker.parentFile?.mkdirs()
        marker.writeText(countries.joinToString(","), Charsets.UTF_8)
    }
}
