package nl.rijksoverheid.mgo.sharedcore

/** Dutch copy of the MGO Android app, by the keys in [HEALTH_CATEGORIES_JSON]. */
internal val healthCategoriesCopy = mapOf(
    "mhc_health.heading" to "Gezondheid",
    "hc_problems.heading" to "Medische klachten",
    "hc_problems.short_description" to "Aandoeningen, klachten en diagnoses",
    "hc_allergies.heading" to "Allergieën en intoleranties",
    "hc_allergies.short_description" to "Overgevoeligheid voor stoffen, voeding en medicijnen",
    "hc_alerts.heading" to "Belangrijke punten",
    "hc_alerts.short_description" to "Medische waarschuwingen waar zorgverleners op moeten letten",
    "hc_vaccinations.heading" to "Vaccinaties",
    "hc_vaccinations.short_description" to "Gezette prikken en adviezen voor vaccinaties, zoals griep of corona",
    "hc_mental.heading" to "Welzijn",
    "hc_mental.short_description" to "Lichamelijk en mentaal functioneren in het dagelijks leven",
    "hc_lifestyle.heading" to "Leefstijl en situatie",
    "hc_lifestyle.short_description" to "Woonsituatie, gezin, werk, voeding en gebruik van middelen",
    "mhc_care_treatment.heading" to "Zorg",
    "hc_treatments.heading" to "Behandelingen",
    "hc_treatments.short_description" to "Ondergane operaties, ingrepen en aangevraagde behandelingen",
    "hc_plans.heading" to "Behandelplan",
    "hc_plans.short_description" to "Uw wensen en afspraken over uw behandeling",
    "hc_medication.heading" to "Medicijnen",
    "hc_medication.short_description" to "Medicijngebruik, doseringen en afspraken over inname",
    "hc_appointments.heading" to "Afspraken",
    "hc_appointments.short_description" to "Geplande en eerdere bezoeken aan een zorgverlener",
    "hc_documents.heading" to "Documenten en beelden",
    "hc_documents.short_description" to "Brieven, verslagen en medische beelden zoals foto’s en scans",
    "hc_devices.heading" to "Hulpmiddelen",
    "hc_devices.short_description" to "Gebruikte hulpmiddelen, prothesen en medische apparatuur",
    "mhc_examinations_results.heading" to "Onderzoek",
    "hc_measurements.heading" to "Metingen",
    "hc_measurements.short_description" to "Bloeddruk, gewicht, lengte en metingen van de huisarts",
    "hc_lab_results.heading" to "Uitslagen",
    "hc_lab_results.short_description" to "Resultaten van laboratoriumtesten, onderzoeken en verslagen",
    "mhc_personal_administration.heading" to "Persoonlijk",
    "hc_patient.heading" to "Administratie",
    "hc_patient.short_description" to "Persoonsgegevens, zorgverzekering en geregistreerde contactpersonen",
    "hc_care_team.heading" to "Zorgverleners",
    "hc_care_team.short_description" to "Behandelend zorgteam, mantelzorgers en hulp van anderen",
)

/** Copy of `health-categories.json` in the MGO Android app. */
internal const val HEALTH_CATEGORIES_JSON = """
[
    {
        "id": "health",
        "heading": "mhc_health.heading",
        "categories": [
            {
                "id": "problems",
                "icon": "health_cross",
                "heading": "hc_problems.heading",
                "description": "hc_problems.description",
                "short_description": "hc_problems.short_description",
                "subcategories": [
                    {
                        "id": "medical_complaints",
                        "heading": "zib_problem.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-Problem"
                        ]
                    }
                ]
            },
            {
                "id": "allergies",
                "icon": "allergy",
                "heading": "hc_allergies.heading",
                "description": "hc_allergies.description",
                "short_description": "hc_allergies.short_description",
                "subcategories": [
                    {
                        "id": "allergies_intolerances",
                        "heading": "zib_allergy_intolerance.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-AllergyIntolerance"
                        ]
                    }
                ]
            },
            {
                "id": "alerts",
                "icon": "emergency_home",
                "heading": "hc_alerts.heading",
                "description": "hc_alerts.description",
                "short_description": "hc_alerts.short_description",
                "subcategories": [
                    {
                        "id": "warnings",
                        "heading": "zib_alert.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-Alert"
                        ]
                    }
                ]
            },
            {
                "id": "vaccinations",
                "icon": "syringe",
                "heading": "hc_vaccinations.heading",
                "description": "hc_vaccinations.description",
                "short_description": "hc_vaccinations.short_description",
                "subcategories": [
                    {
                        "id": "vaccinations",
                        "heading": "zib_vaccination.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-Vaccination",
                            "http://nictiz.nl/fhir/StructureDefinition/imm-Vaccination-event"
                        ]
                    },
                    {
                        "id": "vaccination_recommendations",
                        "heading": "zib_vaccination_recommendation.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-VaccinationRecommendation"
                        ]
                    }
                ]
            },
            {
                "id": "mental_wellbeing",
                "icon": "psychology",
                "heading": "hc_mental.heading",
                "description": "hc_mental.description",
                "short_description": "hc_mental.short_description",
                "subcategories": [
                    {
                        "id": "mental_wellbeing_status",
                        "heading": "zib_functional_or_mental_status.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-FunctionalOrMentalStatus"
                        ]
                    }
                ]
            },
            {
                "id": "lifestyle",
                "icon": "nutrition",
                "heading": "hc_lifestyle.heading",
                "description": "hc_lifestyle.description",
                "short_description": "hc_lifestyle.short_description",
                "subcategories": [
                    {
                        "id": "living_conditions",
                        "heading": "zib_living_situation.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-LivingSituation"
                        ]
                    },
                    {
                        "id": "drug_use",
                        "heading": "zib_drug_use.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-DrugUse"
                        ]
                    },
                    {
                        "id": "alcohol_use",
                        "heading": "zib_alcohol_use.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-AlcoholUse"
                        ]
                    },
                    {
                        "id": "smoking_status",
                        "heading": "zib_tobacco_use.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-TobaccoUse"
                        ]
                    },
                    {
                        "id": "nutrition_advice",
                        "heading": "zib_nutrition_advice.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-NutritionAdvice"
                        ]
                    },
                    {
                        "id": "family_situation",
                        "heading": "zib_familiy_situation.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-FamilySituation"
                        ]
                    },
                    {
                        "id": "social_participation",
                        "heading": "zib_participation_in_society.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-ParticipationInSociety"
                        ]
                    }
                ]
            }
        ]
    },
    {
        "id": "care_treatment",
        "heading": "mhc_care_treatment.heading",
        "categories": [
            {
                "id": "treatments",
                "icon": "medical_services",
                "heading": "hc_treatments.heading",
                "description": "hc_treatments.description",
                "short_description": "hc_treatments.short_description",
                "subcategories": [
                    {
                        "id": "treatment_procedures",
                        "heading": "zib_procedure.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-Procedure"
                        ]
                    },
                    {
                        "id": "planned_care_appointments",
                        "heading": "zib_procedure_request.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-ProcedureRequest",
                            "http://fhir.nl/fhir/StructureDefinition/nl-core-episodeofcare"
                        ]
                    }
                ]
            },
            {
                "id": "plans",
                "icon": "patient_list",
                "heading": "hc_plans.heading",
                "description": "hc_plans.description",
                "short_description": "hc_plans.short_description",
                "subcategories": [
                    {
                        "id": "treatment_preferences",
                        "heading": "zib_treatment_directive.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-TreatmentDirective"
                        ]
                    },
                    {
                        "id": "advance_directives",
                        "heading": "zib_advance_directive.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-AdvanceDirective"
                        ]
                    },
                    {
                        "id": "care_plan",
                        "heading": "zib_care_plan.heading",
                        "profiles": [
                            "http://fhir.nl/fhir/StructureDefinition/nl-core-careplan"
                        ]
                    }
                ]
            },
            {
                "id": "medication",
                "icon": "pill",
                "heading": "hc_medication.heading",
                "description": "hc_medication.description",
                "short_description": "hc_medication.short_description",
                "subcategories": [
                    {
                        "id": "current_medication",
                        "heading": "zib_medication_use.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-MedicationUse"
                        ]
                    },
                    {
                        "id": "medication_agreements",
                        "heading": "zib_medication_agreement.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-MedicationAgreement"
                        ]
                    },
                    {
                        "id": "medication_administration_plan",
                        "heading": "zib_administration_agreement.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-AdministrationAgreement"
                        ]
                    }
                ]
            },
            {
                "id": "appointments",
                "icon": "calendar_today",
                "heading": "hc_appointments.heading",
                "description": "hc_appointments.description",
                "short_description": "hc_appointments.short_description",
                "subcategories": [
                    {
                        "id": "care_appointments",
                        "heading": "eAfspraak_appointment.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/eAfspraak-Appointment"
                        ]
                    },
                    {
                        "id": "care_contacts",
                        "heading": "zib_encounter.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-Encounter",
                            "http://nictiz.nl/fhir/StructureDefinition/gp-Encounter",
                            "http://nictiz.nl/fhir/StructureDefinition/gp-EncounterReport"
                        ]
                    }
                ]
            },
            {
                "id": "documents",
                "icon": "folder",
                "heading": "hc_documents.heading",
                "description": "hc_documents.description",
                "short_description": "hc_documents.short_description",
                "subcategories": [
                    {
                        "id": "documents",
                        "heading": "ihe_mhd_minimal_document_reference.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/IHE.MHD.Minimal.DocumentReference",
                            "http://medmij.nl/fhir/StructureDefinition/bbs-DocumentReference"
                        ]
                    }
                ]
            },
            {
                "id": "medical_devices",
                "icon": "health_and_safety",
                "heading": "hc_devices.heading",
                "description": "hc_devices.description",
                "short_description": "hc_devices.short_description",
                "subcategories": [
                    {
                        "id": "medical_aids",
                        "heading": "zib_medical_device.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-MedicalDevice",
                            "http://nictiz.nl/fhir/StructureDefinition/zib-MedicalDeviceProduct",
                            "http://nictiz.nl/fhir/StructureDefinition/zib-MedicalDeviceRequest"
                        ]
                    }
                ]
            }
        ]
    },
    {
        "id": "examinations_results",
        "heading": "mhc_examinations_results.heading",
        "categories": [
            {
                "id": "measurements",
                "icon": "vital_signs",
                "heading": "hc_measurements.heading",
                "description": "hc_measurements.description",
                "short_description": "hc_measurements.short_description",
                "subcategories": [
                    {
                        "id": "blood_pressure",
                        "heading": "zib_blood_pressure.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-BloodPressure"
                        ]
                    },
                    {
                        "id": "body_weight",
                        "heading": "zib_body_weight.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-BodyWeight"
                        ]
                    },
                    {
                        "id": "body_height",
                        "heading": "zib_body_height.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-BodyHeight"
                        ]
                    },
                    {
                        "id": "diagnostic_results",
                        "heading": "gp_diagnostic_result.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/gp-DiagnosticResult"
                        ]
                    },
                    {
                        "id": "general_measurements",
                        "heading": "zib_general_measurement.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-GeneralMeasurement"
                        ]
                    }
                ]
            },
            {
                "id": "lab_results",
                "icon": "labs",
                "heading": "hc_lab_results.heading",
                "description": "hc_lab_results.description",
                "short_description": "hc_lab_results.short_description",
                "subcategories": [
                    {
                        "id": "laboratory_test_results",
                        "heading": "zib_laboratory_test_result_observation.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-LaboratoryTestResult-Observation"
                        ]
                    },
                    {
                        "id": "gp_laboratory_results",
                        "heading": "gp_laboratory_result.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/gp-LaboratoryResult"
                        ]
                    },
                    {
                        "id": "lab_specimens",
                        "heading": "zib_laboratory_test_result_specimen.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-LaboratoryTestResult-Specimen"
                        ]
                    },
                    {
                        "id": "text_results",
                        "heading": "zib_text_result.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-TextResult"
                        ]
                    }
                ]
            }
        ]
    },
    {
        "id": "personal_administration",
        "heading": "mhc_personal_administration.heading",
        "categories": [
            {
                "id": "patient",
                "icon": "medical_information",
                "heading": "hc_patient.heading",
                "description": "hc_patient.description",
                "short_description": "hc_patient.short_description",
                "subcategories": [
                    {
                        "id": "personal_details",
                        "heading": "zib_patient.heading",
                        "profiles": [
                            "http://fhir.nl/fhir/StructureDefinition/nl-core-patient",
                            "http://nictiz.nl/fhir/StructureDefinition/nl-core-Patient"
                        ]
                    },
                    {
                        "id": "payment_insurance_details",
                        "heading": "zib_payer.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-Payer",
                            "http://fhir.nl/fhir/StructureDefinition/nl-core-organization",
                            "http://fhir.nl/fhir/StructureDefinition/nl-core-patient"
                        ]
                    },
                    {
                        "id": "contact_persons",
                        "heading": "zib_contact_person.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/nl-core-ContactPerson"
                        ]
                    }
                ]
            },
            {
                "id": "care_team",
                "icon": "group",
                "heading": "hc_care_team.heading",
                "description": "hc_care_team.description",
                "short_description": "hc_care_team.short_description",
                "subcategories": [
                    {
                        "id": "care_providers",
                        "heading": "zib_care_team.heading",
                        "profiles": [
                            "http://fhir.nl/fhir/StructureDefinition/nl-core-careteam",
                            "http://fhir.nl/fhir/StructureDefinition/nl-core-practitioner"
                        ]
                    },
                    {
                        "id": "support_from_others",
                        "heading": "zib_help_from_others.heading",
                        "profiles": [
                            "http://nictiz.nl/fhir/StructureDefinition/zib-HelpFromOthers"
                        ]
                    }
                ]
            }
        ]
    }
]
"""
