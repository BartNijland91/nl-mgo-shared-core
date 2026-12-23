import SharedCore
import SwiftUI

@main
struct SampleApp: App {
    var body: some Scene {
        WindowGroup {
            HomeView()
        }
    }
}

private let texts = UiTextsKt.getUiTexts()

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
                            if category.hasRecords {
                                NavigationLink {
                                    RecordsView(title: category.heading)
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
            .navigationTitle(texts.homeTitle)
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

private struct RecordsView: View {
    let title: String
    // New each time the user opens this screen, so this downloads again.
    @State private var result: HealthRecordsResult?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let result {
                    if let message = result.message {
                        Text(message).foregroundColor(result.isError ? .red : .primary)
                    }
                    ForEach(Array(result.records.enumerated()), id: \.offset) { _, record in
                        NavigationLink {
                            SchemaView(title: record.summary.label, schema: record.summary, details: record.details)
                        } label: {
                            TitleCard(title: record.card.title, subtitle: record.card.description_, showsChevron: true)
                        }
                        .buttonStyle(.plain)
                    }
                } else {
                    ProgressView().frame(maxWidth: .infinity)
                }
            }
            .padding()
        }
        .background(Color(.systemGroupedBackground).ignoresSafeArea())
        .navigationTitle(title)
        .task {
            guard result == nil else { return }
            // This only throws when the user leaves the screen.
            result = try? await FhirClient().getMedicalRecords()
        }
    }
}

/// Shows the summary or the details of a record. Links in the schema open the details.
private struct SchemaView: View {
    let title: String
    let schema: HealthUiSchema
    let details: HealthUiSchema

    var body: some View {
        List {
            ForEach(Array(schema.children.enumerated()), id: \.offset) { _, group in
                Section {
                    ForEach(Array(group.fields.enumerated()), id: \.offset) { _, field in
                        FieldView(label: field.label, value: field.text)
                    }
                    ForEach(group.links, id: \.id) { link in
                        NavigationLink(link.text) {
                            SchemaView(title: texts.detailsTitle, schema: details, details: details)
                        }
                    }
                } header: {
                    if let label = group.label {
                        Text(label).textCase(nil)
                    }
                }
            }
        }
        .navigationTitle(title)
    }
}

private struct FieldView: View {
    let label: String
    let value: String

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text("\(label):")
                .font(.subheadline.bold())
                .foregroundColor(.brand)
            Text(value)
        }
        .accessibilityElement(children: .combine)
    }
}

private extension Color {
    static let brand = Color(UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? UIColor(red: 0.62, green: 0.78, blue: 0.95, alpha: 1)
            : UIColor(red: 0.08, green: 0.26, blue: 0.45, alpha: 1)
    })
}
