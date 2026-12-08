package vk.edu.android.app.ui.applist

import android.util.Log
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import vk.edu.android.app.MainDispatcherRule
import vk.edu.android.app.data.AppDetailsRepository
import vk.edu.android.app.model.AppListItem
import vk.edu.android.app.model.Category

class AppListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AppDetailsRepository>()
    private lateinit var viewModel: AppListViewModel

    private val testListApp = listOf<AppListItem>(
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
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    // кейсы:
    // начальное состояние -> состояние загрузки
    // успешная загрузка
    // список приложений загрузился, но он пустой
    // ошибка загрузки
    // проверка onToolbarClick

    @Test
    fun `initial state is Loading`() {
        coEvery { repository.getApps() } returns emptyList()

        viewModel = AppListViewModel(repository)

        assertEquals(AppListScreenState.Loading, viewModel.screenStateAppList.value)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loadApps returns success with testListApp`() = runTest {
        coEvery { repository.getApps() } returns testListApp

        viewModel = AppListViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.screenStateAppList.value
        assertTrue(state is AppListScreenState.Success)

        state as AppListScreenState.Success

        assertEquals(testListApp, state.apps)
        coVerify(exactly = 1) { repository.getApps() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loadApps returns error when list is empty`() = runTest {
        coEvery { repository.getApps() } returns emptyList()

        viewModel = AppListViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.screenStateAppList.value
        assertTrue(state is AppListScreenState.Error)
        state as AppListScreenState.Error

        assertEquals("Список приложений пуст", state.message)
        coVerify(exactly = 1) { repository.getApps() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loadApps returns error when repository throws exception`() = runTest {
        val errorMessage = "Нет подключения к интернету"
        coEvery { repository.getApps() } throws RuntimeException(errorMessage)

        viewModel = AppListViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.screenStateAppList.value
        assertTrue(state is AppListScreenState.Error)
        state as AppListScreenState.Error

        assertEquals("Не удалось загрузить данные: $errorMessage", state.message)
        coVerify(exactly = 1) { repository.getApps() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onToolbarClick sends ShowSnackbar event`() = runTest {
        coEvery { repository.getApps() } returns testListApp
        viewModel = AppListViewModel(repository)
        advanceUntilIdle()

        viewModel.onToolbarClick()

        // Читаем первое событие из Flow (Channel)
        val event = viewModel.uiEvent.first()
        assertEquals(AppListUiEvent.ShowSnackbar("Toolbar"), event)
    }
}