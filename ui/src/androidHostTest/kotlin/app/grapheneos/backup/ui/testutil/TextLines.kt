package app.grapheneos.backup.ui.testutil

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult

internal fun ComposeUiTest.textLines(text: String): List<String> {
    val results = mutableListOf<TextLayoutResult>()

    onNodeWithText(text = text, useUnmergedTree = true)
        .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read -> read(results) }

    val result = results.single()

    return List(result.lineCount) { line ->
        text.substring(
            startIndex = result.getLineStart(line),
            endIndex = result.getLineEnd(line),
        ).trim()
    }
}
