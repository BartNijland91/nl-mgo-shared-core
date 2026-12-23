import SharedCore
import SwiftUI

// Values for the MGO test environment.
private let authorization = "Basic bWdvOmhlYWx0aHlvdmVyemljaHQ="
private let dvaTarget =
    "eyJhbGciOiAiUlNBLU9BRVAtMjU2IiwgImVuYyI6ICJBMjU2R0NNIn0.kGfK3bfIskucdy1fi8c8XKFlaWclfSf9aDGgV9ayA6vIKU0TSlnWBgt4iFmduD5DDKlYZ6i3rIlrdYeXGaIj38x_qK3IVE8C9-_w7eK5dJYH8jbzsfRZgY2sZOhgkGq3SpE4nrDMqAL4QOpRLG7SnP3rCEAiodXCUt0-f6iHSltcV1xKWP2BQf4-oihVvG3zZTWGQphwIXauL4tZaIdMFkkOmPeDVaaQyL9dy0mdDDxjNjF_dy5Y4VVvzLkVfhk9zwDlQpuBy3vHPr-YhZNowPfixZ1TlqoIpH63x-g-yRjj-numtbDw2z5nhvy5Absf3GTPcWT9ejMQY1sPuyDNJw.A_7fmZMFQycV7u8r.W66e-GQVC6MgMzoajjUhXQOFhuU11adSWEQoTpC4PFnKElFIgL7NBlqYf6zVhjHN7YKRHR6toKiU1CNNiNlXNsSG7QKM_MgORbSuo0KLwea8DC0J1i0AlKXkxiZblYdGCS3-ZXcAwSG4RDZf2z3_hK6qdtnc2_aQv8wFaoFCw9crV5KGT93yle6ApsxRVQSjFDTgju-jXS2vB3bSbw-vxM2uXN72m02Nk_IyX9nwrXw22XdETJTQPL-BOk9LPcb1vtj5VQyv_BTlh6r2U8hJjIJSM3362nlJOGiZnfEXktM.c02sMQZW_l7A90zCQB_Oqw"

@main
struct SampleApp: App {
    var body: some Scene {
        WindowGroup {
            HomeView()
        }
    }
}

struct HomeView: View {
    @State private var fhirJson: String?
    @State private var problems: [ZibProblem] = []
    @State private var errorMessage: String?

    var body: some View {
        NavigationView {
            List {
                Section {
                    if let fhirJson {
                        NavigationLink("Toon FHIR-response") { FhirResponseView(json: fhirJson) }
                        NavigationLink("Toon alle gegevens") { ProblemsView(problems: problems) }
                    } else if let errorMessage {
                        Text(errorMessage).foregroundColor(.red)
                    } else {
                        ProgressView().frame(maxWidth: .infinity)
                    }
                } header: {
                    Text("iOS sample · URLSession").textCase(nil)
                }
            }
            .navigationTitle("Shared Core")
        }
        .navigationViewStyle(.stack)
        .task {
            do {
                let client = FhirClient(authorization: authorization, dvaTarget: dvaTarget)
                let response = try await client.getConditionsResponse()
                problems = try response.conditions.map { try ZibProblemKt.parseZibProblem(resource: $0) }
                fhirJson = response.json
            } catch {
                errorMessage = "Ophalen mislukt: \(error.localizedDescription)"
            }
        }
    }
}

private struct FhirResponseView: View {
    let json: String

    var body: some View {
        ScrollView {
            Text(json)
                .font(.caption.monospaced())
                .textSelection(.enabled)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding()
        }
        .navigationTitle("FHIR-response")
    }
}

private struct ProblemsView: View {
    let problems: [ZibProblem]

    var body: some View {
        List {
            if problems.isEmpty {
                Text("Geen gegevens gevonden")
            }
            ForEach(Array(problems.enumerated()), id: \.offset) { _, problem in
                Section { ProblemFields(problem: problem) }
            }
        }
        .navigationTitle("Alle gegevens")
    }
}

/// Shows the same fields, labels and order as the MGO web app.
private struct ProblemFields: View {
    let problem: ZibProblem

    private var fields: [(label: String, value: String?)] {
        [
            ("Aandoening", problem.code?.name),
            ("Einddatum", problem.abatementDateTime?.value),
            ("Extra uitleg", problem.note?.compactMap(\.text).joined(separator: "\n")),
            ("Identificatie", problem.identifier?.compactMap(\.value).joined(separator: ", ")),
            ("Onderwerp", problem.subject.flatMap { $0.display ?? $0.reference }),
            ("Probleemstatus", problem.clinicalStatus.problemStatusCodelist?.name),
            ("Soort klacht", problem.category?.map(\.name).joined(separator: ", ")),
            ("Startdatum", problem.onsetDateTime?.value),
            ("Vastgelegd door (zorgverlener)", problem.asserter.flatMap { $0.display ?? $0.reference }),
            ("Verificatie status codelijst", problem.verificationStatus.verificatieStatusCodelijst?.name),
            ("Aangedane kant", problem.bodySite?.flatMap(\.laterality).map(\.name).joined(separator: ", ")),
            ("Locatie in het lichaam", problem.bodySite?.map { $0.text ?? $0.coding.names }.joined(separator: ", ")),
        ]
    }

    var body: some View {
        ForEach(fields, id: \.label) { label, value in
            VStack(alignment: .leading, spacing: 2) {
                Text("\(label):")
                    .font(.subheadline.bold())
                    .foregroundColor(.brand)
                Text(value.flatMap { $0.isEmpty ? nil : $0 } ?? "Niet ingevuld")
            }
            .accessibilityElement(children: .combine)
        }
    }
}

private extension MgoCodeableConcept {
    var name: String { text ?? coding.names }
}

private extension [MgoCoding] {
    var names: String { compactMap { $0.display ?? $0.code }.joined(separator: ", ") }
}

private extension Color {
    static let brand = Color(UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? UIColor(red: 0.62, green: 0.78, blue: 0.95, alpha: 1)
            : UIColor(red: 0.08, green: 0.26, blue: 0.45, alpha: 1)
    })
}
