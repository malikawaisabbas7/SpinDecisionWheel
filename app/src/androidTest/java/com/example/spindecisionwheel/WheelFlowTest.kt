package com.example.spindecisionwheel

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import org.junit.Rule
import org.junit.Test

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
        compose.onNodeWithText("SPIN THE WHEEL").performScrollTo().performClick()
        compose.onNodeWithText("The wheel decided!").assertExists()
        compose.onNodeWithText("Deal. Decision made.").performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Who does it?").performScrollTo().performClick()
        compose.onNodeWithText("SPIN THE WHEEL").assertIsEnabled()
        compose.onNodeWithText("Last pick").assertDoesNotExist()
    }

    @Test
    fun newPresetCardsOpenTheirOwnWheels() {
        val examples = mapOf(
            "Date night" to "Cocktails, Restaurant, Sunset walk, Home date, Dessert run, Surprise me",
            "Weekend plan" to "Beach, Hike, Brunch, Road trip, Stay home, Try something…",
            "Friends challenge" to "Truth, Dare, Tell a story, Choose the m…, Buy snacks, Pick the next pl…",
        )
        examples.forEach { (name, choices) ->
            compose.onNodeWithText(name).performScrollTo().performClick()
            compose.onNodeWithText("6 choices on the wheel").assertExists()
            compose.onNodeWithContentDescription(choices).assertExists()
            compose.onNodeWithText("Options").assertDoesNotExist()
            compose.onNodeWithContentDescription("Back").performClick()
        }
        compose.onNodeWithText("Who does it?").performScrollTo().performClick()
        compose.onNodeWithText("4 choices on the wheel").assertExists()
        compose.onNodeWithContentDescription("You, Me, Together, Rock-paper…").assertExists()
        compose.onNodeWithText("Read wheel choices").assertDoesNotExist()
        compose.onNodeWithText("4 choices on the wheel").performScrollTo().performClick()
        listOf("You", "Me", "Together", "Rock-paper…").forEachIndexed { index, choice ->
            compose.onNodeWithText("Choice ${index + 1} of 4").assertIsDisplayed()
            compose.onNodeWithText(choice).assertIsDisplayed()
            if (index < 3) compose.onNodeWithText("Next").performClick()
        }
        compose.onNodeWithText("Close").performClick()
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
        compose.onNodeWithText("Save & open wheel").performScrollTo().performClick()
        compose.waitUntil(5000) {
            compose.onAllNodesWithText("SPIN THE WHEEL").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText(name).performScrollTo().performClick()
        compose.onNodeWithContentDescription("Tea, Coffee").assertExists()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithContentDescription("Actions for $name").performScrollTo().performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText(name).fetchSemanticsNodes().isEmpty() }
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
        compose.onNodeWithText("Save & open wheel").performScrollTo().performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("12 choices on the wheel").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Options").assertDoesNotExist()
        compose.onNodeWithText("Read wheel choices").assertDoesNotExist()
        compose.onNodeWithText("12 choices on the wheel").performScrollTo().performClick()
        labels.forEachIndexed { index, label ->
            compose.onNodeWithText("Choice ${index + 1} of 12").assertIsDisplayed()
            compose.onNodeWithText(label).assertIsDisplayed()
            if (index < 11) compose.onNodeWithText("Next").performClick()
        }
        compose.onNodeWithText("Close").performClick()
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
