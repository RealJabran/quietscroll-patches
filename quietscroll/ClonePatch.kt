// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.patches.tiktok.quietscroll

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tiktok.misc.branding.renameApp
import app.morphe.patches.tiktok.misc.branding.runBesideStoreAppPatch
import app.morphe.patches.tiktok.misc.login.fixgoogle.fixGoogleLoginPatch
import app.morphe.util.releaseResourceTable
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ORIGINAL = "com.zhiliaoapp.musically"
private const val DEFAULT_ID = "app.quietscroll.tiktok"
private const val NAME = "android:name"
private val appId = Regex("[a-zA-Z][a-zA-Z0-9_]*(?:[.][a-zA-Z][a-zA-Z0-9_]*)+")
private fun refuse(message: String): Nothing = throw PatchException("QuietScroll test copy: $message")

@Suppress("unused")
val quietScrollClonePatch = patch(
    name = "QuietScroll test copy",
    description = "Install alongside TikTok as QuietScroll Test with separate app data. Use the same ID and signing key for updates. Select only one clone patch. Sign-in and links may differ.",
    default = false,
) {
    category("Interface")
    dependsOn(runBesideStoreAppPatch, fixGoogleLoginPatch)
    compatibleWith(*AppCompatibilities.tiktok())
    // Manager uses the packageName key and its non-null default to identify a clone.
    val chosenId by stringOption(
        key = "packageName",
        default = DEFAULT_ID,
        title = "Package name",
        description = "Leave app.quietscroll.tiktok for the first copy. Choose an unused Android application ID for each additional copy.",
        required = true,
    )
    finalize {
        val id = chosenId.orEmpty().trim()
        if (id.length > 150 || !appId.matches(id) ||
            id in setOf(ORIGINAL, "$ORIGINAL.go", "com.ss.android.ugc.trill", "com.ss.android.ugc.aweme") ||
            id.startsWith("android.") || id.startsWith("com.android.")) {
            refuse("Use a different, valid Android application ID such as $DEFAULT_ID.")
        }
        document("AndroidManifest.xml").use { xml -> isolateCopy(xml, id) }
        val file = resourceFile("assets/quietscroll-copy.txt")
        file.parentFile?.mkdirs()
        file.writeText(id, Charsets.UTF_8)
        releaseResourceTable()
    }
}

/** Update only identifiers owned by this app. Java class paths and package queries stay intact. */
internal fun isolateCopy(xml: Document, id: String) {
    val root = xml.documentElement
    if (root.getAttribute("package") != ORIGINAL || root.hasAttribute("android:sharedUserId"))
        refuse("Start with the original global APK and disable other clone patches.")
    val application = xml.getElementsByTagName("application").item(0) as? Element
        ?: refuse("Missing application element.")
    val permissions = mutableMapOf<String, String>()
    fun scoped(value: String): String = when {
        value == ORIGINAL -> id
        value.startsWith("$ORIGINAL.") -> id + value.removePrefix(ORIGINAL)
        else -> "$id.$value"
    }
    val tags = xml.getElementsByTagName("*")
    val all = (0 until tags.length).map { tags.item(it) as Element }
    for (tag in all) {
        if (tag.tagName == "permission") {
            val old = tag.getAttribute(NAME)
            if (!old.startsWith("$ORIGINAL.")) refuse("Unexpected permission declaration.")
            permissions[old] = scoped(old)
        }
    }
    val authorities = mutableSetOf<String>()
    for (element in all) {
        if (element.tagName == "provider" && element.parentNode == application) {
            val key = "android:authorities"
            val names = element.getAttribute(key).split(';').map { raw ->
                val value = raw.trim()
                if (value.isEmpty() || value.startsWith('@')) refuse("Unresolved provider authority.")
                val newName = scoped(value)
                if (!authorities.add(newName)) refuse("Duplicate provider authority.")
                newName
            }
            element.setAttribute(key, names.joinToString(";"))
        }
        if (element.tagName in setOf("permission", "uses-permission", "uses-permission-sdk-23")) {
            permissions[element.getAttribute(NAME)]?.let { element.setAttribute(NAME, it) }
        }
        for (attr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
            permissions[element.getAttribute(attr)]?.let { element.setAttribute(attr, it) }
        }
        for (attr in listOf("android:taskAffinity", "android:process")) {
            val value = element.getAttribute(attr)
            if (value == ORIGINAL || value.startsWith("$ORIGINAL.")) element.setAttribute(attr, scoped(value))
        }
    }
    if (permissions.isEmpty() || authorities.isEmpty()) refuse("Could not verify this APK's installation identifiers.")
    // Respect an explicit Change app name label. The original label is a resource reference.
    val label = application.getAttribute("android:label")
    if (label.isEmpty() || label.startsWith('@') || label == "TikTok" || label == "QuietScroll")
        renameApp(xml, "QuietScroll Test")
    root.setAttribute("package", id)
}
