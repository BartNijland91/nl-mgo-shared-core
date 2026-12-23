package nl.rijksoverheid.mgo.sharedcore

import kotlinx.serialization.Serializable

@Serializable
data class ConditionBundle(val entry: List<Entry> = emptyList()) {
    @Serializable
    data class Entry(val resource: Condition? = null)
}

@Serializable
data class Condition(
    val resourceType: String,
    val id: String? = null,
    val code: CodeableConcept? = null,
    val onsetDateTime: String? = null,
) {
    val name: String?
        get() = code?.text ?: code?.coding?.firstNotNullOfOrNull { it.display }
}

@Serializable
data class CodeableConcept(
    val text: String? = null,
    val coding: List<Coding> = emptyList(),
)

@Serializable
data class Coding(
    val system: String? = null,
    val code: String? = null,
    val display: String? = null,
)
