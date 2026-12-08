package vk.edu.android.app.data.mapper

import org.junit.Assert.assertEquals
import org.junit.Test
import vk.edu.android.app.data.dto.remote.AppDetailsDto
import vk.edu.android.app.data.dto.remote.CatalogItemDto
import vk.edu.android.app.model.Category
import vk.edu.android.app.model.toDisplayName


class AppRemoteMapperImplTest {
    private val mapper = AppRemoteMapperImpl()

    private val knownCategory = Category.entries.firstOrNull {
        it != Category.UNKNOWN
    } ?: Category.UNKNOWN

    @Test
    fun `mapToAppDetails maps all fields correctly`() {
        val dto = AppDetailsDto(
            id = "app-1",
            name = "Test App",
            developer = "Test Developer",
            category = knownCategory.toDisplayName(),
            ageRating = 12,
            size = 25.5,
            iconUrl = "https://example.com/icon.png",
            screenshotUrlList = listOf(
                "https://example.com/screenshot1.png",
                "https://example.com/screenshot2.png"
            ),
            description = "Test description"
        )

        val result = mapper.mapToAppDetails(dto)

        assertEquals(dto.id, result.id)
        assertEquals(dto.name, result.name)
        assertEquals(dto.developer, result.developer)
        assertEquals(knownCategory, result.category)
        assertEquals(dto.ageRating, result.ageRating)
        assertEquals(dto.size.toFloat(), result.size)
        assertEquals(dto.iconUrl, result.iconUrl)
        assertEquals(dto.screenshotUrlList, result.screenshotUrlList)
        assertEquals(dto.description, result.description)
    }

    @Test
    fun `mapToAppDetails maps unknown category to UNKNOWN`() {
        val dto = AppDetailsDto(
            id = "app-1",
            name = "Test App",
            developer = "Test Developer",
            category = "Unknown Category",
            ageRating = 12,
            size = 25.5,
            iconUrl = "https://example.com/icon.png",
            screenshotUrlList = emptyList(),
            description = "Test description"
        )

        val result = mapper.mapToAppDetails(dto)

        assertEquals(Category.UNKNOWN, result.category)
    }

    @Test
    fun `mapToAppListItem maps all fields correctly`() {
        val dto = CatalogItemDto(
            id = "app-2",
            name = "Another App",
            description = "Short description",
            category = knownCategory.toDisplayName(),
            iconUrl = "https://example.com/icon.png"
        )

        val result = mapper.mapToAppListItem(dto)

        assertEquals(dto.id, result.id)
        assertEquals(dto.name, result.name)
        assertEquals(dto.description, result.shortDescription)
        assertEquals(knownCategory, result.category)
        assertEquals(dto.iconUrl, result.iconUrl)
    }

    @Test
    fun `mapToAppListItem maps unknown category to UNKNOWN`() {
        val dto = CatalogItemDto(
            id = "app-3",
            name = "Unknown App",
            description = "Description",
            category = "Some Unknown Category",
            iconUrl = "https://example.com/icon.png"
        )

        val result = mapper.mapToAppListItem(dto)

        assertEquals(Category.UNKNOWN, result.category)
    }

    @Test
    fun `mapper recognizes category ignoring case`() {
        val categoryName = knownCategory.toDisplayName()
            .lowercase()

        val dto = CatalogItemDto(
            id = "app-4",
            name = "Test App",
            description = "Description",
            category = categoryName,
            iconUrl = "https://example.com/icon.png"
        )

        val result = mapper.mapToAppListItem(dto)

        assertEquals(knownCategory, result.category)
    }

    @Test
    fun `mapper recognizes category ignoring surrounding spaces`() {
        val categoryName = "  ${knownCategory.toDisplayName()}  "

        val dto = CatalogItemDto(
            id = "app-5",
            name = "Test App",
            description = "Description",
            category = categoryName,
            iconUrl = "https://example.com/icon.png"
        )

        val result = mapper.mapToAppListItem(dto)

        assertEquals(knownCategory, result.category)
    }
}