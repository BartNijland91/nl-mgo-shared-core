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
            ConditionsView()
        }
    }
}

struct ConditionsView: View {
    @State private var conditions: [Condition]?
    @State private var errorMessage: String?

    var body: some View {
        NavigationView {
            List {
                Section {
                    if let conditions {
                        if conditions.isEmpty {
                            Text("No conditions found")
                        }
                        ForEach(Array(conditions.enumerated()), id: \.offset) { _, condition in
                            ConditionRow(condition: condition)
                        }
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
                conditions = try await FhirClient(authorization: authorization, dvaTarget: dvaTarget).getConditions()
            } catch {
                errorMessage = "Failed to fetch conditions: \(error.localizedDescription)"
            }
        }
    }
}

private struct ConditionRow: View {
    let condition: Condition

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            field("Name:", condition.name)
            field("Onset:", condition.onsetDateTime)
            field("ID:", condition.id)
        }
        .padding(.vertical, 4)
        .accessibilityElement(children: .combine)
    }

    private func field(_ label: String, _ value: String?) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(label)
                .font(.subheadline.bold())
                .foregroundColor(.brand)
            Text(value ?? "Unknown")
        }
    }
}

private extension Color {
    static let brand = Color(UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? UIColor(red: 0.62, green: 0.78, blue: 0.95, alpha: 1)
            : UIColor(red: 0.08, green: 0.26, blue: 0.45, alpha: 1)
    })
}
