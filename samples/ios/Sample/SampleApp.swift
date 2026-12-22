import SharedCore
import SwiftUI

@main
struct SampleApp: App {
    var body: some Scene {
        WindowGroup {
            PostView()
        }
    }
}

struct PostView: View {
    @State private var post: Posts?
    @State private var errorMessage: String?

    var body: some View {
        NavigationView {
            List {
                Section {
                    if let post {
                        FieldRow(label: "User ID:", value: String(post.userId))
                        FieldRow(label: "ID:", value: String(post.id))
                        FieldRow(label: "Title:", value: post.title)
                        FieldRow(label: "Body:", value: post.body)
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
                post = try await PostsClient().getPost()
            } catch {
                errorMessage = "Failed to fetch post: \(error.localizedDescription)"
            }
        }
    }
}

private struct FieldRow: View {
    let label: String
    let value: String

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(label)
                .font(.subheadline.bold())
                .foregroundColor(.brand)
            Text(value)
        }
        .padding(.vertical, 4)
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
