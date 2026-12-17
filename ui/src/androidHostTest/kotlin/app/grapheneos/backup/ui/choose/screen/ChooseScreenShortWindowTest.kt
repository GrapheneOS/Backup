package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_contacts
import app.grapheneos.backup.ui.resources.choose_action_start
import app.grapheneos.backup.ui.resources.choose_title_device
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w880dp-h412dp-land")
internal class ChooseScreenShortWindowTest {
    @Test
    fun heading_shortWindow_sitsNearTop() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(
                screenModel = screenModel,
                layout = shortExpandedLayout,
            )

            val heading = onNodeWithText(getString(Res.string.choose_title_device))
                .getUnclippedBoundsInRoot()

            assertTrue(actual = heading.top <= 40.dp)
        }
    }

    @Test
    fun categories_shortWindow_sitBesideHeading() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(
                screenModel = screenModel,
                layout = shortExpandedLayout,
            )

            val heading = onNodeWithText(getString(Res.string.choose_title_device))
                .getUnclippedBoundsInRoot()
            val contacts = onNodeWithText(getString(Res.string.cat_contacts))
                .getUnclippedBoundsInRoot()

            assertTrue(actual = contacts.left >= heading.right)
        }
    }

    @Test
    @Config(qualifiers = "w560dp-h412dp-land")
    fun categories_narrowShortWindow_sitBelowHeading() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(
                screenModel = screenModel,
                layout = shortCompactLayout,
            )

            val heading = onNodeWithText(getString(Res.string.choose_title_device))
                .getUnclippedBoundsInRoot()
            val contacts = onNodeWithText(getString(Res.string.cat_contacts))
                .getUnclippedBoundsInRoot()

            assertTrue(actual = contacts.top >= heading.bottom)
        }
    }

    @Test
    fun startTransferButton_shortWindow_fitsInWindow() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(
                screenModel = screenModel,
                layout = shortExpandedLayout,
            )

            val button = onNodeWithText(getString(Res.string.choose_action_start))
                .getUnclippedBoundsInRoot()
            val windowBottom = onRoot().getUnclippedBoundsInRoot().bottom

            assertTrue(actual = button.bottom <= windowBottom)
        }
    }

    @Test
    fun startTransferButton_shortWindow_sitsInCategoryPane() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(
                screenModel = screenModel,
                layout = shortExpandedLayout,
            )

            val button = onNodeWithText(getString(Res.string.choose_action_start))
                .getUnclippedBoundsInRoot()
            val contacts = onNodeWithText(getString(Res.string.cat_contacts))
                .getUnclippedBoundsInRoot()

            assertTrue(actual = button.left >= contacts.left)
        }
    }

    @Test
    fun storageCard_shortWindow_scrollsIntoView() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(
                screenModel = screenModel,
                layout = shortExpandedLayout,
            )

            onNodeWithText("27.9 GB selected").performScrollTo().assertIsDisplayed()
        }
    }
}
