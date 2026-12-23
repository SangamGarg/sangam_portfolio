import SwiftUI
import UIKit
import PortfolioKit

private struct SharedPDF: Identifiable {
    let id = UUID()
    let url: URL
}

private final class Host: NSObject, ObservableObject, PortfolioHost {
    @Published var document: SharedPDF?
    @Published var isDownloading = false
    @Published var showError = false
    @Published var errorMessage = ""
    private var temporaryFolder: URL?

    private func fail(_ message: String) {
        errorMessage = message
        showError = true
    }

    func openLink(url: String) {
        guard let target = URL(string: url) else {
            fail("The link is invalid.")
            return
        }
        UIApplication.shared.open(target, options: [:]) { [weak self] success in
            if !success { self?.fail("No app is available for this action.") }
        }
    }

    func downloadPdf(url: String, title: String) {
        guard !isDownloading, let target = URL(string: url), target.scheme == "https" else { return }
        isDownloading = true
        Task { @MainActor in
            defer { isDownloading = false }
            do {
                let (temporary, response) = try await URLSession.shared.download(from: target)
                guard let http = response as? HTTPURLResponse,
                      (200...299).contains(http.statusCode) else {
                    throw URLError(.badServerResponse)
                }
                let file = try FileHandle(forReadingFrom: temporary)
                let header = try file.read(upToCount: 5)
                try file.close()
                guard header == Data("%PDF-".utf8) else { throw URLError(.cannotDecodeContentData) }
                let dir = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
                try FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
                temporaryFolder = dir
                let destination = dir.appendingPathComponent("Sangam \(title).pdf")
                try FileManager.default.moveItem(at: temporary, to: destination)
                document = SharedPDF(url: destination)
            } catch {
                cleanUp()
                fail("Couldn’t download this PDF. Please try again.")
            }
        }
    }

    func cleanUp() {
        if let folder = temporaryFolder { try? FileManager.default.removeItem(at: folder) }
        temporaryFolder = nil
    }
}

private struct PortfolioView: UIViewControllerRepresentable {
    let host: Host
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(host: host)
    }
    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

private struct ShareView: UIViewControllerRepresentable {
    let url: URL
    func makeUIViewController(context: Context) -> UIActivityViewController {
        UIActivityViewController(activityItems: [url], applicationActivities: nil)
    }
    func updateUIViewController(_ controller: UIActivityViewController, context: Context) {}
}

@main
struct SangamPortfolioApp: App {
    @StateObject private var host = Host()

    var body: some Scene {
        WindowGroup {
            PortfolioView(host: host)
                .ignoresSafeArea()
                .overlay(alignment: .bottom) {
                    if host.isDownloading {
                        ProgressView("Downloading PDF…")
                            .padding().background(.regularMaterial, in: RoundedRectangle(cornerRadius: 18))
                    }
                }
                .sheet(item: $host.document, onDismiss: host.cleanUp) { doc in
                    ShareView(url: doc.url)
                }
                .alert("Portfolio", isPresented: $host.showError) {
                    Button("OK", role: .cancel) {}
                } message: {
                    Text(host.errorMessage)
                }
        }
    }
}
