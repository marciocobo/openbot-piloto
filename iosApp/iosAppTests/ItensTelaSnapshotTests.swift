import SnapshotTesting
import XCTest
import Shared

/// Capturas da tela Itens nos quatro estados (design D12). Referências em __Snapshots__.
/// Para gravar de novo: variável SNAPSHOT_TESTING_RECORD=all (o CI faz isso pela opção "gravar referências").
final class ItensTelaSnapshotTests: XCTestCase {
    private func capturar(_ estado: String, file: StaticString = #filePath, testName: String = #function, line: UInt = #line) {
        let tela = MainViewControllerKt.ItensTelaViewController(estado: estado)
        assertSnapshot(
            of: tela,
            as: .image(drawHierarchyInKeyWindow: true, precision: 0.99, perceptualPrecision: 0.98, size: CGSize(width: 390, height: 844)),
            file: file,
            testName: testName,
            line: line
        )
    }

    func testPrincipal() { capturar("principal") }
    func testVazio() { capturar("vazio") }
    func testCarregando() { capturar("carregando") }
    func testErro() { capturar("erro") }
}
