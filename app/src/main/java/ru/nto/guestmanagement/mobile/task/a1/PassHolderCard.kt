
package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.model.PassDetails
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

private fun entryWord(number: Int): String {
    val lastTwo = number % 100
    val last = number % 10

    return when {
        lastTwo in 11..14 -> "проходов"
        last == 1 -> "проход"
        last in 2..4 -> "прохода"
        else -> "проходов"
    }
}

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val visitor = pass.visitor
    val from = pass.validFrom
    val to = pass.validTo

    val validPeriod = if (from.toLocalDate() == to.toLocalDate()) {
        "Действует ${from.format(dateFormatter)}, " +
            "${from.format(timeFormatter)}–${to.format(timeFormatter)}"
    } else {
        "Действует с ${from.format(dateTimeFormatter)} " +
            "по ${to.format(dateTimeFormatter)}"
    }

    val entriesLimit = if (pass.maxEntries == 1) {
        "Разовый пропуск"
    } else {
        "Лимит: ${pass.maxEntries} ${entryWord(pass.maxEntries)}"
    }

    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = visitor.fullName,
                modifier = Modifier.testTag("pass_holder"),
                style = MaterialTheme.typography.titleLarge
            )

            visitor.organization
                ?.takeIf { it.isNotBlank() }
                ?.let { organization ->
                    Text(
                        text = organization,
                        modifier = Modifier.testTag("pass_organization"),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

            Text(
                text = validPeriod,
                modifier = Modifier.testTag("pass_valid_period"),
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = entriesLimit,
                modifier = Modifier.testTag("pass_entries_limit"),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
