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

/// The only category with data in this sample.
private let conditionsCategoryId = "problems"

private let organizationName = "Mocky hospital"

@MainActor
private final class ConditionsModel: ObservableObject {
    enum State {
        case loading
        case loaded([ZibProblem])
        case failed(String)
    }

    @Published private(set) var state = State.loading

    func load() async {
        guard case .loading = state else { return }
        do {
            let client = FhirClient(authorization: authorization, dvaTarget: dvaTarget)
            let conditions = try await client.getConditions()
            let problems = try conditions.map { try ZibProblemKt.parseZibProblem(resource: $0) }
            state = .loaded(problems)
        } catch {
            state = .failed("Ophalen mislukt: \(error.localizedDescription)")
        }
    }
}

struct HomeView: View {
    private let groups = HealthCategoriesKt.getHealthCategoryGroups()

    var body: some View {
        NavigationView {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    ForEach(groups, id: \.id) { group in
                        Text(group.heading)
                            .font(.title2.bold())
                            .padding(.top, 12)
                            .accessibilityAddTraits(.isHeader)
                        ForEach(group.categories, id: \.id) { category in
                            if category.id == conditionsCategoryId {
                                NavigationLink {
                                    ConditionsView(title: category.heading)
                                } label: {
                                    TitleCard(title: category.heading, subtitle: category.shortDescription, showsChevron: true)
                                }
                                .buttonStyle(.plain)
                            } else {
                                TitleCard(title: category.heading, subtitle: category.shortDescription)
                            }
                        }
                    }
                }
                .padding()
            }
            .background(Color(.systemGroupedBackground).ignoresSafeArea())
            .navigationTitle("Dossier")
        }
        .navigationViewStyle(.stack)
    }
}

private struct TitleCard: View {
    let title: String
    let subtitle: String?
    var showsChevron = false

    var body: some View {
        HStack {
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.headline).foregroundColor(.brand)
                if let subtitle {
                    Text(subtitle).font(.subheadline).foregroundColor(.secondary)
                }
            }
            Spacer()
            if showsChevron {
                Image(systemName: "chevron.right").foregroundColor(.secondary).accessibilityHidden(true)
            }
        }
        .padding()
        .background(Color(.secondarySystemGroupedBackground))
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .accessibilityElement(children: .combine)
    }
}

private struct ConditionsView: View {
    let title: String
    @StateObject private var model = ConditionsModel()

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                switch model.state {
                case .loading:
                    ProgressView().frame(maxWidth: .infinity)
                case let .loaded(problems):
                    if problems.isEmpty {
                        Text("Geen gegevens gevonden")
                    }
                    ForEach(Array(problems.enumerated()), id: \.offset) { _, problem in
                        let card = ZibProblemCardKt.zibProblemCard(problem: problem, organizationName: organizationName)
                        NavigationLink {
                            SummaryView(problem: problem)
                        } label: {
                            TitleCard(title: card.title, subtitle: card.description_, showsChevron: true)
                        }
                        .buttonStyle(.plain)
                    }
                case let .failed(message):
                    Text(message).foregroundColor(.red)
                }
            }
            .padding()
        }
        .background(Color(.systemGroupedBackground).ignoresSafeArea())
        .navigationTitle(title)
        // The model is new each time the user opens this screen, so this downloads again.
        .task { await model.load() }
    }
}

private struct SummaryView: View {
    let problem: ZibProblem

    var body: some View {
        let summary = ZibProblemSummaryKt.zibProblemSummary(problem: problem, organizationName: organizationName)
        List {
            ForEach(Array(summary.children.enumerated()), id: \.offset) { _, group in
                Section {
                    ForEach(group.children, id: \.id) { element in
                        if element is ReferenceLink {
                            NavigationLink(element.label) { DetailsView(problem: problem) }
                        } else {
                            FieldView(label: element.label, value: element.text)
                        }
                    }
                } header: {
                    if let label = group.label {
                        Text(label).textCase(nil)
                    }
                }
            }
        }
        .navigationTitle(summary.label)
    }
}

private struct FieldView: View {
    let label: String
    let value: String?

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text("\(label):")
                .font(.subheadline.bold())
                .foregroundColor(.brand)
            Text(value.flatMap { $0.isEmpty ? nil : $0 } ?? "Niet ingevuld")
        }
        .accessibilityElement(children: .combine)
    }
}

private struct DetailsView: View {
    let problem: ZibProblem

    var body: some View {
        List { ProblemFields(problem: problem) }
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
            FieldView(label: label, value: value)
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
