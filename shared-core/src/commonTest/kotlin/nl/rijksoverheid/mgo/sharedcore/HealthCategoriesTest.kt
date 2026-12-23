package nl.rijksoverheid.mgo.sharedcore

import kotlin.test.Test
import kotlin.test.assertEquals

class HealthCategoriesTest {
    @Test
    fun getHealthCategoryGroupsReturnsTranslatedCategories() {
        val groups = getHealthCategoryGroups()

        assertEquals(listOf("Gezondheid", "Zorg", "Onderzoek", "Persoonlijk"), groups.map { it.heading })
        assertEquals(listOf(6, 6, 2, 2), groups.map { it.categories.size })
        assertEquals(
            HealthCategory("problems", "Medische klachten", "Aandoeningen, klachten en diagnoses", hasRecords = true),
            groups.first().categories.first(),
        )
        assertEquals(1, groups.flatMap { it.categories }.count { it.hasRecords })
    }
}
