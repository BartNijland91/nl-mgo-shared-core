package nl.rijksoverheid.mgo.sharedcore

/** The details of the conditions in [zibProblemFixtures], from the MGO web app. */
internal val zibProblemDetailsFixtures = listOf(
    """
{
    "label": "Medische klacht",
    "children": [
        {
            "type": "HEALTH_UI_GROUP",
            "children": [
                {
                    "id": "r3.zib_problem.code",
                    "label": "Aandoening",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Fracture of wrist (disorder) (31641000146105 in codesysteem http://snomed.info/sct)",
                        "code": "31641000146105",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.abatement_date_time",
                    "label": "Einddatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2002"
                    }
                },
                {
                    "id": "r3.zib_problem.note",
                    "label": "Extra uitleg",
                    "type": "MULTIPLE_VALUES",
                    "value": [
                        {
                            "display": "Gevallen op de kunstijsbaan"
                        }
                    ]
                },
                {
                    "id": "r3.zib_problem.identifier",
                    "label": "Identificatie",
                    "type": "MULTIPLE_VALUES",
                    "value": [
                        {
                            "display": "1d1451f3-8fdf-11ec-5384-020000000000"
                        }
                    ]
                },
                {
                    "id": "r3.zib_problem.subject",
                    "label": "Onderwerp",
                    "type": "REFERENCE_VALUE",
                    "display": "Johan XXX_Helleman",
                    "reference": "Patient/nl-core-patient-01"
                },
                {
                    "id": "r3.zib_problem.clinical_status.problem_status_codelist",
                    "label": "Probleemstatus",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Active (55561003 in codesysteem http://snomed.info/sct)",
                        "code": "55561003",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.category",
                    "label": "Soort klacht",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                },
                {
                    "id": "r3.zib_problem.onset_date_time",
                    "label": "Startdatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2001"
                    }
                },
                {
                    "id": "r3.zib_problem.asserter",
                    "label": "Vastgelegd door (zorgverlener)",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                },
                {
                    "id": "r3.zib_problem.verification_status.verificatie_status_codelijst",
                    "label": "Verificatie status codelijst",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Unknown (UNK in codesysteem http://hl7.org/fhir/v3/NullFlavor)",
                        "code": "UNK",
                        "system": "http://hl7.org/fhir/v3/NullFlavor"
                    }
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "r3.zib_problem.body_site",
            "label": "Locatie in het lichaam",
            "children": [
                {
                    "id": "r3.zib_problem.body_site.laterality",
                    "label": "Aangedane kant",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Right (24028007 in codesysteem http://snomed.info/sct)",
                        "code": "24028007",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.body_site",
                    "label": "Locatie in het lichaam",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Entire wrist region (361289009 in codesysteem http://snomed.info/sct)",
                        "code": "361289009",
                        "system": "http://snomed.info/sct"
                    }
                }
            ]
        }
    ]
}
""",
    """
{
    "label": "Medische klacht",
    "children": [
        {
            "type": "HEALTH_UI_GROUP",
            "children": [
                {
                    "id": "r3.zib_problem.code",
                    "label": "Aandoening",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Fracture of wrist (disorder) (31641000146105 in codesysteem http://snomed.info/sct)",
                        "code": "31641000146105",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.abatement_date_time",
                    "label": "Einddatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2002"
                    }
                },
                {
                    "id": "r3.zib_problem.note",
                    "label": "Extra uitleg",
                    "type": "MULTIPLE_VALUES",
                    "value": [
                        {
                            "display": "Gevallen op de kunstijsbaan"
                        }
                    ]
                },
                {
                    "id": "r3.zib_problem.identifier",
                    "label": "Identificatie",
                    "type": "MULTIPLE_VALUES",
                    "value": [
                        {
                            "display": "1d1451f3-8fdf-11ec-5384-020000000000"
                        }
                    ]
                },
                {
                    "id": "r3.zib_problem.body_site",
                    "label": "Locatie in het lichaam",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Hart (80891009 in codesysteem http://snomed.info/sct)",
                        "code": "80891009",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.subject",
                    "label": "Onderwerp",
                    "type": "REFERENCE_VALUE",
                    "display": "Johan XXX_Helleman",
                    "reference": "Patient/nl-core-patient-01"
                },
                {
                    "id": "r3.zib_problem.clinical_status.problem_status_codelist",
                    "label": "Probleemstatus",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Active (55561003 in codesysteem http://snomed.info/sct)",
                        "code": "55561003",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.category",
                    "label": "Soort klacht",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                },
                {
                    "id": "r3.zib_problem.onset_date_time",
                    "label": "Startdatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2001"
                    }
                },
                {
                    "id": "r3.zib_problem.asserter",
                    "label": "Vastgelegd door (zorgverlener)",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                },
                {
                    "id": "r3.zib_problem.verification_status.verificatie_status_codelijst",
                    "label": "Verificatie status codelijst",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Unknown (UNK in codesysteem http://hl7.org/fhir/v3/NullFlavor)",
                        "code": "UNK",
                        "system": "http://hl7.org/fhir/v3/NullFlavor"
                    }
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "r3.zib_problem.body_site",
            "label": "Locatie in het lichaam",
            "children": [
                {
                    "id": "r3.zib_problem.body_site.laterality",
                    "label": "Aangedane kant",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Right (24028007 in codesysteem http://snomed.info/sct)",
                        "code": "24028007",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.body_site",
                    "label": "Locatie in het lichaam",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Entire wrist region (361289009 in codesysteem http://snomed.info/sct)",
                        "code": "361289009",
                        "system": "http://snomed.info/sct"
                    }
                }
            ]
        }
    ]
}
""",
    """
{
    "label": "Medische klacht",
    "children": [
        {
            "type": "HEALTH_UI_GROUP",
            "children": [
                {
                    "id": "r3.zib_problem.code",
                    "label": "Aandoening",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Fracture of wrist (disorder) (31641000146105 in codesysteem http://snomed.info/sct)",
                        "code": "31641000146105",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.abatement_date_time",
                    "label": "Einddatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2002"
                    }
                },
                {
                    "id": "r3.zib_problem.note",
                    "label": "Extra uitleg",
                    "type": "MULTIPLE_VALUES",
                    "value": [
                        {
                            "display": "Gevallen op de kunstijsbaan"
                        }
                    ]
                },
                {
                    "id": "r3.zib_problem.identifier",
                    "label": "Identificatie",
                    "type": "MULTIPLE_VALUES",
                    "value": [
                        {
                            "display": "1d1451f3-8fdf-11ec-5384-020000000000"
                        }
                    ]
                },
                {
                    "id": "r3.zib_problem.body_site",
                    "label": "Locatie in het lichaam",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                },
                {
                    "id": "r3.zib_problem.subject",
                    "label": "Onderwerp",
                    "type": "REFERENCE_VALUE",
                    "display": "Johan XXX_Helleman",
                    "reference": "Patient/nl-core-patient-01"
                },
                {
                    "id": "r3.zib_problem.clinical_status.problem_status_codelist",
                    "label": "Probleemstatus",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Active (55561003 in codesysteem http://snomed.info/sct)",
                        "code": "55561003",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.category",
                    "label": "Soort klacht",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                },
                {
                    "id": "r3.zib_problem.onset_date_time",
                    "label": "Startdatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2001"
                    }
                },
                {
                    "id": "r3.zib_problem.asserter",
                    "label": "Vastgelegd door (zorgverlener)",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                },
                {
                    "id": "r3.zib_problem.verification_status.verificatie_status_codelijst",
                    "label": "Verificatie status codelijst",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Unknown (UNK in codesysteem http://hl7.org/fhir/v3/NullFlavor)",
                        "code": "UNK",
                        "system": "http://hl7.org/fhir/v3/NullFlavor"
                    }
                }
            ]
        }
    ]
}
""",
)
