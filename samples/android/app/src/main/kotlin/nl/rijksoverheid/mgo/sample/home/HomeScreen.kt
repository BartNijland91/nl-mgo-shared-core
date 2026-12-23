package nl.rijksoverheid.mgo.sample.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import nl.rijksoverheid.mgo.sample.components.ScreenLayout
import nl.rijksoverheid.mgo.sample.components.SectionTitle
import nl.rijksoverheid.mgo.sample.components.TitleCard
import nl.rijksoverheid.mgo.sample.theme.SampleTheme
import nl.rijksoverheid.mgo.sharedcore.HealthCategoryGroup
import nl.rijksoverheid.mgo.sharedcore.getHealthCategoryGroups

@Composable
fun HomeScreen(title: String, groups: List<HealthCategoryGroup>, onOpenRecords: () -> Unit) {
    ScreenLayout(title, onBack = null) {
        groups.forEach { HealthCategorySection(it, onOpenRecords) }
    }
}

@Composable
private fun HealthCategorySection(group: HealthCategoryGroup, onOpenRecords: () -> Unit) {
    SectionTitle(group.heading)
    group.categories.forEach { category ->
        TitleCard(
            title = category.heading,
            subtitle = category.shortDescription,
            onClick = onOpenRecords.takeIf { category.hasRecords },
        )
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenPreview() {
    SampleTheme { HomeScreen("Dossier", getHealthCategoryGroups(), onOpenRecords = {}) }
}
