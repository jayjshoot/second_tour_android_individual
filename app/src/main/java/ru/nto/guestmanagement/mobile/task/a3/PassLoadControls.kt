
package ru.nto.guestmanagement.mobile.task.a3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.model.PassScreenState

@Composable
fun PassLoadControls(
    state: PassScreenState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        is PassScreenState.InitialLoading -> {
            CircularProgressIndicator(
                modifier = modifier.testTag("pass_loading")
            )
        }

        is PassScreenState.InitialError -> {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = state.message,
                    modifier = Modifier.testTag("pass_error")
                )

                Button(
                    onClick = onRetry,
                    modifier = Modifier.testTag("pass_retry")
                ) {
                    Text("Повторить")
                }
            }
        }

        is PassScreenState.Content -> {
            if (state.isRefreshing) {
                Row(
                    modifier = modifier,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.testTag("pass_loading")
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.testTag("pass_refresh")
                    ) {
                        Text("Обновить")
                    }
                }
            } else {
                Column(
                    modifier = modifier,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("pass_refresh")
                    ) {
                        Text("Обновить")
                    }

                    if (state.isOffline) {
                        Text(
                            text = "Нет связи",
                            modifier = Modifier.testTag("pass_offline")
                        )
                    }
                }
            }
        }
    }
}

