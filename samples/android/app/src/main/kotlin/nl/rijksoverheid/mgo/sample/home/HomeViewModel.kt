package nl.rijksoverheid.mgo.sample.home

import androidx.lifecycle.ViewModel
import nl.rijksoverheid.mgo.sharedcore.HealthCategoryGroup
import nl.rijksoverheid.mgo.sharedcore.getHealthCategoryGroups
import nl.rijksoverheid.mgo.sharedcore.getUiTexts

class HomeViewModel : ViewModel() {
    val title: String = getUiTexts().homeTitle
    val groups: List<HealthCategoryGroup> = getHealthCategoryGroups()
}
