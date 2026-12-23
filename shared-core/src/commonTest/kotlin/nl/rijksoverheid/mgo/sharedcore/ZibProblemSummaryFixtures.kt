package nl.rijksoverheid.mgo.sharedcore

/** The summaries of the conditions in [zibProblemFixtures], from the MGO web app. */
internal val zibProblemSummaryFixtures = listOf(
    """
{
    "id": "Fracture of wrist (disorder)",
    "label": "Fracture of wrist (disorder)",
    "children": [
        {
            "type": "HEALTH_UI_GROUP",
            "children": [
                {
                    "id": "r3.zib_problem.code",
                    "label": "Aandoening",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Fracture of wrist (disorder)",
                        "code": "31641000146105",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.body_site",
                    "label": "Locatie in het lichaam",
                    "type": "MULTIPLE_VALUES",
                    "value": [
                        {
                            "display": "Entire wrist region",
                            "code": "361289009",
                            "system": "http://snomed.info/sct"
                        }
                    ]
                },
                {
                    "id": "r3.zib_problem.clinical_status",
                    "label": "Status",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Active",
                        "code": "55561003",
                        "system": "http://snomed.info/sct"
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
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "summary.r3.zib_problem.group_period_of_time",
            "label": "Periode",
            "children": [
                {
                    "id": "r3.zib_problem.onset_date_time",
                    "label": "Startdatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2001"
                    }
                },
                {
                    "id": "r3.zib_problem.abatement_date_time",
                    "label": "Einddatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2002"
                    }
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "summary.group_recorded_by",
            "label": "Vastgelegd door",
            "children": [
                {
                    "id": "summary.organization",
                    "label": "Zorgaanbieder",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "Opties",
            "label": "Opties",
            "excludeFromPrint": true,
            "children": [
                {
                    "id": "summary.show_details",
                    "type": "REFERENCE_LINK",
                    "label": "Bekijk alle gegevens",
                    "reference": "Condition/zib-problem-01"
                }
            ]
        }
    ]
}
""",
    """
{
    "id": "Fracture of wrist (disorder)",
    "label": "Fracture of wrist (disorder)",
    "children": [
        {
            "type": "HEALTH_UI_GROUP",
            "children": [
                {
                    "id": "r3.zib_problem.code",
                    "label": "Aandoening",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Fracture of wrist (disorder)",
                        "code": "31641000146105",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.body_site",
                    "label": "Locatie in het lichaam",
                    "type": "MULTIPLE_VALUES",
                    "value": [
                        {
                            "display": "Entire wrist region",
                            "code": "361289009",
                            "system": "http://snomed.info/sct"
                        },
                        {
                            "display": "Hart",
                            "code": "80891009",
                            "system": "http://snomed.info/sct"
                        }
                    ]
                },
                {
                    "id": "r3.zib_problem.clinical_status",
                    "label": "Status",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Active",
                        "code": "55561003",
                        "system": "http://snomed.info/sct"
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
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "summary.r3.zib_problem.group_period_of_time",
            "label": "Periode",
            "children": [
                {
                    "id": "r3.zib_problem.onset_date_time",
                    "label": "Startdatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2001"
                    }
                },
                {
                    "id": "r3.zib_problem.abatement_date_time",
                    "label": "Einddatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2002"
                    }
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "summary.group_recorded_by",
            "label": "Vastgelegd door",
            "children": [
                {
                    "id": "summary.organization",
                    "label": "Zorgaanbieder",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "Opties",
            "label": "Opties",
            "excludeFromPrint": true,
            "children": [
                {
                    "id": "summary.show_details",
                    "type": "REFERENCE_LINK",
                    "label": "Bekijk alle gegevens",
                    "reference": "Condition/zib-problem-01"
                }
            ]
        }
    ]
}
""",
    """
{
    "id": "Fracture of wrist (disorder)",
    "label": "Fracture of wrist (disorder)",
    "children": [
        {
            "type": "HEALTH_UI_GROUP",
            "children": [
                {
                    "id": "r3.zib_problem.code",
                    "label": "Aandoening",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Fracture of wrist (disorder)",
                        "code": "31641000146105",
                        "system": "http://snomed.info/sct"
                    }
                },
                {
                    "id": "r3.zib_problem.body_site",
                    "label": "Locatie in het lichaam",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                },
                {
                    "id": "r3.zib_problem.clinical_status",
                    "label": "Status",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "Active",
                        "code": "55561003",
                        "system": "http://snomed.info/sct"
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
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "summary.r3.zib_problem.group_period_of_time",
            "label": "Periode",
            "children": [
                {
                    "id": "r3.zib_problem.onset_date_time",
                    "label": "Startdatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2001"
                    }
                },
                {
                    "id": "r3.zib_problem.abatement_date_time",
                    "label": "Einddatum",
                    "type": "SINGLE_VALUE",
                    "value": {
                        "display": "2002"
                    }
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "summary.group_recorded_by",
            "label": "Vastgelegd door",
            "children": [
                {
                    "id": "summary.organization",
                    "label": "Zorgaanbieder",
                    "type": "EMPTY_VALUE",
                    "display": "Niet ingevuld"
                }
            ]
        },
        {
            "type": "HEALTH_UI_GROUP",
            "id": "Opties",
            "label": "Opties",
            "excludeFromPrint": true,
            "children": [
                {
                    "id": "summary.show_details",
                    "type": "REFERENCE_LINK",
                    "label": "Bekijk alle gegevens",
                    "reference": "Condition/zib-problem-01"
                }
            ]
        }
    ]
}
""",
)
