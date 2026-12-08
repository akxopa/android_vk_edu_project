package vk.edu.android.app.data

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import vk.edu.android.app.data.dto.remote.CatalogItemDto
import vk.edu.android.app.data.mapper.AppRemoteMapper
import vk.edu.android.app.data.remote.AppRemoteDataSource
import vk.edu.android.app.model.AppListItem
import vk.edu.android.app.model.Category

class AppDetailsRepositoryImplTest {

    private lateinit var remoteDataSource: AppRemoteDataSource
    private lateinit var mapper: AppRemoteMapper
    private lateinit var repository: AppDetailsRepositoryImpl

    @Before
    fun setUp() {
        remoteDataSource = mockk()
        mapper = mockk()
        repository = AppDetailsRepositoryImpl(
            remoteDataSource,
            mapper
        )
    }

    @Test
    fun `getApps returns mapped app list`() = runTest{
        // given
        val firstDto = CatalogItemDto(
            id = "app_1",
            name = "FitRiver",
            description = "Fitness application",
            category = "Здоровье и фитнес",
            iconUrl = "icon1.png"
        )

        val secondDto = CatalogItemDto(
            id = "app_2",
            name = "Test App",
            description = "Test description",
            category = "Unknown category",
            iconUrl = "icon2.png"
        )

        val dtoList = listOf(firstDto, secondDto)

        val firstApp = AppListItem(
            id = "app_1",
            name = "FitRiver",
            shortDescription = "Fitness application",
            category = Category.UNKNOWN,
            iconUrl = "icon1.png"
        )

        val secondApp = AppListItem(
            id = "app_2",
            name = "Test App",
            shortDescription = "Test description",
            category = Category.UNKNOWN,
            iconUrl = "icon2.png"
        )

        coEvery {
            remoteDataSource.getCatalog()
        } returns dtoList

        every {
            mapper.mapToAppListItem(firstDto)
        } returns firstApp

        every {
            mapper.mapToAppListItem(secondDto)
        } returns secondApp

        // when
        val result = repository.getApps()

        // then

        assertEquals(listOf(firstApp, secondApp), result)

        coVerify(exactly = 1) {
            remoteDataSource.getCatalog()
        }

        verify(exactly = 1) {
            mapper.mapToAppListItem(firstDto)
        }

        verify(exactly = 1) {
            mapper.mapToAppListItem(secondDto)
        }
    }

    @Test
    fun `getApps returns empty list when catalog is empty`() = runTest {
        // given
        coEvery {
            remoteDataSource.getCatalog()
        } returns emptyList()

        // when
        val result = repository.getApps()

        // then
        assertEquals(emptyList<AppListItem>(), result)

        coVerify(exactly = 1) {
            remoteDataSource.getCatalog()
        }

        verify(exactly = 0) {
            mapper.mapToAppListItem(any())
        }
    }

    @Test
    fun `getApps propagates exception from data source`() = runTest {
        // given
        val exception = RuntimeException("Network error")

        coEvery {
            remoteDataSource.getCatalog()
        } throws exception

        // when
        val result = try {
            repository.getApps()
            null
        } catch (e: RuntimeException) {
            e
        }

        // then
        assertEquals("Network error", result?.message)

        coVerify(exactly = 1) {
            remoteDataSource.getCatalog()
        }

        verify(exactly = 0) {
            mapper.mapToAppListItem(any())
        }
    }

}