
package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.model.PassScreenState

/** A3. Логика загрузки и обновления данных пропуска. */
class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val mutableState =
        MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)

    val state: StateFlow<PassScreenState> = mutableState

    private val lock = Any()
    private var hasStarted = false
    private var requestInProgress = false

    fun start() {
        val shouldLoad = synchronized(lock) {
            if (hasStarted || requestInProgress ||
                mutableState.value !is PassScreenState.InitialLoading
            ) {
                false
            } else {
                hasStarted = true
                requestInProgress = true
                true
            }
        }

        if (shouldLoad) {
            load(isInitial = true, previousData = null)
        }
    }

    fun refresh() {
        val previousData = synchronized(lock) {
            if (requestInProgress) {
                null
            } else {
                val current =
                    mutableState.value as? PassScreenState.Content

                if (current == null) {
                    null
                } else {
                    requestInProgress = true
                    mutableState.value = current.copy(
                        isRefreshing = true
                    )
                    current.data
                }
            }
        } ?: return

        load(
            isInitial = false,
            previousData = previousData
        )
    }

    fun retry() {
        val shouldLoad = synchronized(lock) {
            if (requestInProgress ||
                mutableState.value !is PassScreenState.InitialError
            ) {
                false
            } else {
                mutableState.value = PassScreenState.InitialLoading
                requestInProgress = true
                true
            }
        }

        if (shouldLoad) {
            load(isInitial = true, previousData = null)
        }
    }

    private fun load(
        isInitial: Boolean,
        previousData: PassData?
    ) {
        scope.launch {
            try {
                val result = repository.load()

                synchronized(lock) {
                    result.fold(
                        onSuccess = { data ->
                            mutableState.value =
                                PassScreenState.Content(
                                    data = data,
                                    isRefreshing = false,
                                    isOffline = false
                                )
                        },
                        onFailure = { error ->
                            handleFailure(
                                isInitial,
                                previousData,
                                error
                            )
                        }
                    )

                    requestInProgress = false
                }
            } catch (error: CancellationException) {
                synchronized(lock) {
                    requestInProgress = false
                }
                throw error
            } catch (error: Exception) {
                synchronized(lock) {
                    handleFailure(
                        isInitial,
                        previousData,
                        error
                    )
                    requestInProgress = false
                }
            }
        }
    }

    private fun handleFailure(
        isInitial: Boolean,
        previousData: PassData?,
        error: Throwable
    ) {
        if (isInitial) {
            mutableState.value = PassScreenState.InitialError(
                message = error.message
                    ?.takeIf { it.isNotBlank() }
                    ?: "Не удалось загрузить пропуск"
            )
        } else if (previousData != null) {
            mutableState.value = PassScreenState.Content(
                data = previousData,
                isRefreshing = false,
                isOffline = true
            )
        }
    }
}

