package vk.edu.android.app.ui.appdetails

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import vk.edu.android.app.MainDispatcherRule
import vk.edu.android.app.data.AppDetailsRepository
import vk.edu.android.app.model.AppDetails
import vk.edu.android.app.model.AppListItem
import vk.edu.android.app.model.Category


class AppDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AppDetailsRepository>()
    private lateinit var viewModel: AppDetailsViewModel

    private val testAppDetails = AppDetails(
        id = "app-1",
        name = "Test App",
        developer = "Test Developer",
        category = Category.UNKNOWN,
        ageRating = 12,
        size = 25.5f,
        iconUrl = "https://example.com/icon.png",
        screenshotUrlList = listOf(
            "https://example.com/screenshot1.png",
            "https://example.com/screenshot2.png"
        ),
        description = "Test description"
    )

    private val testApps = listOf(
        AppListItem(
            id = "app-1",
            name = "Test App",
            shortDescription = "Current app",
            category = Category.UNKNOWN,
            iconUrl = "https://example.com/icon1.png"
        ),
        AppListItem(
            id = "app-2",
            name = "Similar App 1",
            shortDescription = "Description 1",
            category = Category.UNKNOWN,
            iconUrl = "https://example.com/icon2.png"
        ),
        AppListItem(
            id = "app-3",
            name = "Similar App 2",
            shortDescription = "Description 2",
            category = Category.UNKNOWN,
            iconUrl = "https://example.com/icon3.png"
        )
    )

    @Before
    fun setUp() {
        viewModel = AppDetailsViewModel(repository)
    }

    @Test
    fun `initial state is Loading`() {
        assertEquals(AppDetailsScreenState.Loading, viewModel.screenState.value)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loadAppDetails returns success with currentApp and similarApps`() = runTest {
        coEvery {
            repository.getApps()
        } returns testApps

        coEvery { repository.getAppDetails("app-1") } returns testAppDetails

        viewModel.loadAppDetails("app-1")
        advanceUntilIdle()

        val state = viewModel.screenState.value
        assertTrue(state is AppDetailsScreenState.Success)

        state as AppDetailsScreenState.Success

        assertEquals(testAppDetails, state.app)
        assertEquals(
            testApps.filter { it.id != "app-1" },
            state.similarApps
        )

        coVerify(exactly = 1) { repository.getApps() }
        coVerify(exactly = 1) {
            repository.getAppDetails("app-1")
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loadAppDetails excluded current app from similarApps`() = runTest {
        coEvery {
            repository.getApps()
        } returns testApps

        coEvery { repository.getAppDetails("app-1") } returns testAppDetails

        viewModel.loadAppDetails("app-1")
        advanceUntilIdle()

        val state = viewModel.screenState.value
        assertTrue(state is AppDetailsScreenState.Success)
        state as AppDetailsScreenState.Success

        assertEquals(2, state.similarApps.size)
        assertTrue(state.similarApps.none() { it.id == "app-1" })
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loadAppDetails returns Error when loading apps fails`() = runTest {
        coEvery {
            repository.getApps()
        } throws RuntimeException("Network error")

        viewModel.loadAppDetails("app-1")

        advanceUntilIdle()

        val state = viewModel.screenState.value

        assertEquals(
            AppDetailsScreenState.Error("Network error"),
            state
        )

        coVerify(exactly = 1) { repository.getApps() }
        coVerify(exactly = 0) {
            repository.getAppDetails(any())
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loadAppDetails returns Error when loading details fails`() = runTest {
        coEvery { repository.getApps() } returns testApps
        coEvery {
            repository.getAppDetails("app-1")
        } throws RuntimeException("Details loading error")

        viewModel.loadAppDetails("app-1")

        advanceUntilIdle()

        assertEquals(
            AppDetailsScreenState.Error("Details loading error"),
            viewModel.screenState.value
        )

        coVerify(exactly = 1) { repository.getApps() }
        coVerify(exactly = 1) {
            repository.getAppDetails("app-1")
        }
    }

}