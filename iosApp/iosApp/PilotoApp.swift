import SwiftUI
import Shared

/// Ponto de entrada sem lógica: mostra a tela do módulo shared (Compose Multiplatform).
@main
struct PilotoApp: App {
    var body: some Scene {
        WindowGroup {
            TelaCompose().ignoresSafeArea()
        }
    }
}

struct TelaCompose: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(baseUrl: "http://localhost:8080")
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
