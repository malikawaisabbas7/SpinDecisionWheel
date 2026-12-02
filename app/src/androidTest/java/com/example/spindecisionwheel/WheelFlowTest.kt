package com.example.spindecisionwheel

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.espresso.Espresso.pressBack
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals

class WheelFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun presetShowsConfirmationAndCanSpinAfterDismissal() {
        compose.onNodeWithText("Who does it?").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Spin from wheel center").performClick()
        compose.onNodeWithText("The wheel decided!").assertExists()
        compose.onNodeWithText("Spin Again").assertDoesNotExist()
        compose.onNodeWithText("Remove Winner").assertDoesNotExist()
        compose.onNodeWithText("Deal. Decision made.").performClick()
        compose.onNodeWithText("Last pick").assertExists()
        compose.onNodeWithText("Remove Winner").assertDoesNotExist()
        compose.onNodeWithText("SPIN THE WHEEL").assertIsDisplayed().performClick()
        compose.onNodeWithText("The wheel decided!").assertExists()
        compose.onNodeWithText("Deal. Decision made.").performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Who does it?").performScrollTo().performClick()
        compose.onNodeWithText("SPIN THE WHEEL").assertIsEnabled()
        compose.onNodeWithText("Last pick").assertDoesNotExist()
    }

    @Test
    fun spinActionAndWheelStayPutAcrossConsecutiveSpins() {
        compose.onNodeWithText("What should we eat?").performScrollTo().performClick()
        val action = compose.onNodeWithTag("spin-action")
        val wheel = compose.onNodeWithTag("wheel-artwork")
        val idleAction = action.getUnclippedBoundsInRoot()
        val idleWheel = wheel.getUnclippedBoundsInRoot()
        action.performClick()
        compose.onNodeWithText("Deal. Decision made.").performClick()
        val lastPick = compose.onNodeWithText("Last pick")
        val previous = lastPick.fetchSemanticsNode().config[SemanticsProperties.Text].last().text
        assertEquals(idleAction, action.getUnclippedBoundsInRoot())
        assertEquals(idleWheel, wheel.getUnclippedBoundsInRoot())
        compose.mainClock.autoAdvance = false
        try {
            action.performClick()
            compose.mainClock.advanceTimeBy(150)
            compose.onNodeWithText("Spinning…").assertIsDisplayed().assertIsNotEnabled()
            compose.onNodeWithText("The wheel decided!").assertDoesNotExist()
            compose.onNodeWithText("Deal. Decision made.").assertDoesNotExist()
            lastPick.assertTextContains(previous)
            assertEquals(idleAction, action.getUnclippedBoundsInRoot())
            assertEquals(idleWheel, wheel.getUnclippedBoundsInRoot())
        } finally {
            compose.mainClock.autoAdvance = true
        }
        compose.onNodeWithText("Deal. Decision made.").performClick()
        lastPick.assertExists()
        assertEquals(idleAction, action.getUnclippedBoundsInRoot())
        assertEquals(idleWheel, wheel.getUnclippedBoundsInRoot())
    }

    @Test
    fun newPresetCardsOpenTheirOwnWheels() {
        val defaultFontSize = compose.activity.resources.configuration.fontScale <= 1f
        val examples = mapOf(
            "What should we eat?" to "Pizza, Sushi, Burger, Asian, Pasta, Street food",
            "Movie night" to "Comedy, Action, Thriller, Romance, Animation, Random classic",
            "Date night" to "Cocktails, Restaurant, Sunset walk, Home date, Dessert run, Surprise me",
            "Weekend plan" to "Beach, Hike, Brunch, Road trip, Stay home, Try something…",
            "Friends challenge" to "Truth, Dare, Tell a story, Choose the m…, Buy snacks, Pick the next pl…",
        )
        examples.forEach { (name, choices) ->
            compose.onNodeWithText(name).performScrollTo().performClick()
            compose.onNodeWithText("6 choices on the wheel").assertExists()
            compose.onNodeWithContentDescription(choices).assertExists()
            if (defaultFontSize && name == "Weekend plan") {
                compose.onNodeWithText("Show number key").assertDoesNotExist()
            }
            compose.onNodeWithText("Options").assertDoesNotExist()
            compose.onNodeWithContentDescription("Back").performClick()
        }
        compose.onNodeWithText("Who does it?").performScrollTo().performClick()
        compose.onNodeWithText("4 choices on the wheel").assertExists()
        compose.onNodeWithContentDescription("You, Me, Together, Rock-paper…").assertExists()
        compose.onNodeWithText("Read wheel choices").assertDoesNotExist()
        if (defaultFontSize) compose.onNodeWithText("Show number key").assertDoesNotExist()
        compose.onNodeWithText("4 choices on the wheel").assert(!hasClickAction())
    }

    @Test
    fun createAndReopenCustomWheel() {
        val name = "Local wheel ${System.nanoTime()}"
        compose.onNodeWithText("Create my own wheel").performScrollTo().performClick()
        compose.onNodeWithText("Save").assertIsDisplayed().performClick()
        compose.onNodeWithText("Add a category name and at least 2 options.").assertIsDisplayed()
        compose.onNode(hasSetTextAction() and hasContentDescription("Category name")).performScrollTo().performTextInput(name)
        compose.onNode(hasSetTextAction() and hasContentDescription("Option 1")).performScrollTo().performTextInput("Tea")
        compose.onNode(hasSetTextAction() and hasContentDescription("Option 2")).performScrollTo().performTextInput("Coffee")
        compose.onNodeWithContentDescription("Tea, Coffee").assertExists()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithContentDescription("Tea, Coffee").assertExists()
        compose.onNodeWithText("Save & open wheel").assertIsDisplayed().performClick()
        compose.waitUntil(5000) {
            compose.onAllNodesWithText("SPIN THE WHEEL").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText(name).performScrollTo().performClick()
        compose.onNodeWithContentDescription("Tea, Coffee").assertExists()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithContentDescription("Actions for $name").performScrollTo().performClick()
        compose.onNodeWithText("Edit").performClick()
        compose.onNodeWithContentDescription("Category name").performScrollTo().assertTextContains(name)
        val editSave = compose.onNodeWithTag("editor-save").assertIsDisplayed()
        val editBounds = editSave.getUnclippedBoundsInRoot()
        compose.onNodeWithText("Add option").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Option 3").assertIsDisplayed()
        assertEquals(editBounds, editSave.getUnclippedBoundsInRoot())
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithContentDescription("Actions for $name").performScrollTo().performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText(name).fetchSemanticsNodes().isEmpty() }
    }

    @Test
    fun spinRemainsVisiblePastTheOldShortDurationWithoutFeedbackControls() {
        compose.onNodeWithContentDescription("Feedback settings").assertDoesNotExist()
        compose.onNodeWithText("What should we eat?").performScrollTo().performClick()
        val hub = compose.onNodeWithContentDescription("Spin from wheel center").assertIsDisplayed()
        compose.mainClock.autoAdvance = false
        try {
            hub.performClick()
            compose.mainClock.advanceTimeBy(850)
            compose.onNodeWithText("Spinning…").assertIsDisplayed()
            compose.onNodeWithText("The wheel decided!").assertDoesNotExist()
        } finally {
            compose.mainClock.autoAdvance = true
        }
        compose.onNodeWithText("Deal. Decision made.").performClick()
    }

    @Test
    fun toolbarSaveReturnsHomeAndKeepsTheNewWheel() {
        val name = "Toolbar save ${System.nanoTime()}"
        compose.onNodeWithText("Create my own wheel").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Category name").performScrollTo().performTextInput(name)
        compose.onNodeWithContentDescription("Option 1").performScrollTo().performTextInput("Tea")
        compose.onNodeWithContentDescription("Option 2").performScrollTo().performTextInput("Coffee")
        compose.onNodeWithText("Save", ignoreCase = false).assertIsDisplayed().performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Quick picks").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("SPIN THE WHEEL").assertDoesNotExist()
        compose.onNodeWithText(name).performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Actions for $name").performScrollTo().performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText(name).fetchSemanticsNodes().isEmpty() }
    }

    @Test
    fun editorSaveStaysFixedWhileOptionsAndScrollPositionChange() {
        compose.onNodeWithText("Create my own wheel").performScrollTo().performClick()
        val save = compose.onNodeWithTag("editor-save").assertIsDisplayed()
        val add = compose.onNodeWithText("Add option")
        fun remove(index: Int) = compose.onNodeWithContentDescription("Remove option $index")
        remove(4).performScrollTo().performClick()
        remove(3).performScrollTo().performClick()
        remove(2).performScrollTo().assertIsNotEnabled()
        val bounds = save.getUnclippedBoundsInRoot()
        for (count in 2..12) {
            if (count > 2) add.performScrollTo().performClick()
            compose.onNodeWithContentDescription("Option $count").assertIsDisplayed()
            assertEquals("At $count options", bounds, save.getUnclippedBoundsInRoot())
            if (count in listOf(2, 6, 12)) android.util.Log.i("EditorSaveBounds", "$count options: $bounds")
        }
        compose.onNodeWithContentDescription("Category name").performScrollTo().assertIsDisplayed()
        assertEquals(bounds, save.getUnclippedBoundsInRoot())
        add.performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        assertEquals(bounds, save.getUnclippedBoundsInRoot())
        for (count in 12 downTo 3) {
            remove(count).performScrollTo().performClick()
            assertEquals("After removing option $count", bounds, save.getUnclippedBoundsInRoot())
        }
        remove(2).performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun editorStopsAtTwelveAndCanRemoveARow() {
        compose.onNodeWithText("Create my own wheel").performScrollTo().performClick()
        val add = compose.onNodeWithText("Add option")
        repeat(8) { add.performScrollTo().performClick() }
        add.assertIsNotEnabled()
        compose.onNodeWithText("12/12").assertExists()
        compose.onNodeWithContentDescription("Remove option 12").performScrollTo().performClick()
        add.performScrollTo().assertIsEnabled()
        compose.onNodeWithText("11/12").assertExists()
        add.performClick()
        val name = "Label check ${System.nanoTime()}"
        val labels = List(12) { "Option ${it + 1} with a long label that wraps across multiple lines" }
        compose.onNodeWithContentDescription("Category name").performScrollTo().performTextInput(name)
        labels.forEachIndexed { index, label ->
            compose.onNodeWithContentDescription("Option ${index + 1}").performScrollTo().performTextInput(label)
        }
        compose.onNodeWithText("Save & open wheel").assertIsDisplayed().performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("12 choices on the wheel").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Options").assertDoesNotExist()
        compose.onNodeWithText("Read wheel choices").assertDoesNotExist()
        compose.onNodeWithText("12 choices on the wheel").assert(!hasClickAction())
        compose.onNodeWithContentDescription(labels.joinToString(", ")).assertExists()
        compose.onNodeWithText("Show number key").performScrollTo().performClick()
        labels.forEachIndexed { index, label ->
            compose.onNodeWithText("${index + 1}. $label").assertExists()
        }
        compose.onNodeWithText("Hide number key").performScrollTo().performClick()
        compose.onNodeWithText("SPIN THE WHEEL").assertIsDisplayed().performClick()
        var fullWinner = hasText(labels.first())
        labels.drop(1).forEach { fullWinner = fullWinner or hasText(it) }
        compose.onNode(hasText("The wheel decided!") and fullWinner).assertExists()
        compose.onNodeWithText("Deal. Decision made.").performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithContentDescription("Actions for $name").performScrollTo().performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Delete").performClick()
    }

    @Test
    fun backLeavesUnsavedEditorAndReopeningStartsFresh() {
        val create = compose.onNodeWithText("Create my own wheel")
        create.performScrollTo().performClick()
        val add = compose.onNodeWithText("Add option")
        add.performScrollTo().performClick()
        compose.onNodeWithText("5/12").assertExists()
        pressBack()
        compose.onNodeWithText("Quick picks").assertExists()
        create.performScrollTo().performClick()
        compose.onNodeWithText("4/12").assertExists()
        add.performScrollTo().performClick()
        compose.onNodeWithContentDescription("Back").assertIsDisplayed().performClick()
        compose.onNodeWithText("Quick picks").assertExists()
    }
}
