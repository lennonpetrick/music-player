package com.lennonpetrick.musicplayer.testing

import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.test.platform.app.InstrumentationRegistry
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckResultUtils.matchesCheck
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckResultUtils.matchesElements
import com.google.android.apps.common.testing.accessibility.framework.checks.TouchTargetSizeCheck
import com.google.android.apps.common.testing.accessibility.framework.integrations.espresso.AccessibilityValidator
import com.google.android.apps.common.testing.accessibility.framework.uielement.ViewHierarchyElement
import com.lennonpetrick.musicplayer.R
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.Description
import org.hamcrest.TypeSafeMatcher

/**
 * Runs Google's Accessibility Test Framework on every interaction.
 * The only exception is the touch target of the bottom sheet's drag handle: it keeps the
 * design's 14dp height, and Compose already widens touches on it to 48dp, which the check
 * doesn't take into account.
 * Material wraps the handle in a button and a tooltip anchor of the same size, so both are excepted.
 */
internal fun AndroidComposeTestRule<*, *>.enableAppAccessibilityChecks() {
    val dragHandle =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.design_drag_handle)
    enableAccessibilityChecks(
        AccessibilityValidator()
            .setRunChecksFromRootView(true)
            .setSuppressingResultMatcher(
                allOf(
                    matchesCheck(TouchTargetSizeCheck::class.java),
                    matchesElements(isOn(dragHandle)),
                ),
            ),
    )
}

/** Matches the element labeled [contentDescription], and any other element with its same bounds. */
private fun isOn(contentDescription: String) = object : TypeSafeMatcher<ViewHierarchyElement>() {

    override fun matchesSafely(element: ViewHierarchyElement): Boolean =
        element.window.allViews.any { view ->
            view.contentDescription?.toString() == contentDescription &&
                    view.boundsInScreen == element.boundsInScreen
        }

    override fun describeTo(description: Description) {
        description.appendText("is on the element with content description \"$contentDescription\"")
    }
}
