package io.github.sebaseliens.phonedoctor.feature.battery

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.sebaseliens.phonedoctor.core.data.SampleScenario
import io.github.sebaseliens.phonedoctor.core.data.sample.SamplePhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.ChargeEnd
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BatteryViewModelTest {
    private val repository = SamplePhoneHealthRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `first launch shows the learning state`() =
        runTest {
            repository.setScenario(SampleScenario.FIRST_LAUNCH)
            BatteryViewModel(repository).uiState.test {
                assertThat(
                    awaitItem(),
                ).isEqualTo(BatteryUiState.Learning(chargesLogged = 0, chargesForFirstEstimate = 5))
            }
        }

    @Test
    fun `after three weeks shows the capacity range, the limit question and newest sessions first`() =
        runTest {
            BatteryViewModel(repository).uiState.test {
                val state = awaitItem() as BatteryUiState.Logged
                val capacity = checkNotNull(state.capacity)
                assertThat(capacity.lowMah).isEqualTo(3720)
                assertThat(capacity.highMah).isEqualTo(4360)
                assertThat(capacity.widthMah).isEqualTo(640)
                assertThat(capacity.needsMoreData).isTrue()
                assertThat(state.chargeLimit)
                    .isEqualTo(
                        ChargeLimitUi(levelPercent = 80, stoppedAtLevel = 6, totalSessions = 9, userSetLimit = null),
                    )
                assertThat(state.sessions).hasSize(9)
                assertThat(state.sessions.map { it.startedAtEpochMillis }).isInOrder(Comparator.reverseOrder<Long>())
                assertThat(state.sessions.count { it.end == ChargeEnd.CAPPED_BY_LIMIT }).isEqualTo(6)
                assertThat(state.daysLogged).isEqualTo(13)
                assertThat(state.openSession).isNull()
            }
        }

    @Test
    fun `answering yes collapses the question to a confirmation`() =
        runTest {
            val viewModel = BatteryViewModel(repository)
            viewModel.uiState.test {
                assertThat((awaitItem() as BatteryUiState.Logged).chargeLimit?.userSetLimit).isNull()
                viewModel.answerChargeLimit(true)
                assertThat((awaitItem() as BatteryUiState.Logged).chargeLimit?.userSetLimit).isTrue()
            }
        }

    @Test
    fun `answering no keeps watching`() =
        runTest {
            val viewModel = BatteryViewModel(repository)
            viewModel.uiState.test {
                skipItems(1)
                viewModel.answerChargeLimit(false)
                assertThat((awaitItem() as BatteryUiState.Logged).chargeLimit?.userSetLimit).isFalse()
            }
        }

    @Test
    fun `opening a session shows it in the sheet until closed`() =
        runTest {
            val viewModel = BatteryViewModel(repository)
            viewModel.uiState.test {
                skipItems(1)
                viewModel.openSession(7)
                val open = (awaitItem() as BatteryUiState.Logged).openSession
                assertThat(open?.end).isEqualTo(ChargeEnd.FULL)
                assertThat(open?.countsAgainstPort).isFalse()
                viewModel.closeSession()
                assertThat((awaitItem() as BatteryUiState.Logged).openSession).isNull()
            }
        }
}
