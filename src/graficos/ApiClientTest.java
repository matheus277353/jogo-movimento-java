package graficos;

/**
 * ApiClientTest — Teste de Integração da PokeAPI.
 *
 * Valida dois cenários:
 *  1. parseName() → testa o parser de JSON localmente (sem rede).
 *  2. fetchPokemonName() → faz uma requisição REAL à API e verifica
 *     se o nome retornado é não-nulo, não-vazio e não contém "erro".
 *
 * Para executar no terminal:
 *   javac -cp src src/graficos/ApiClient.java src/graficos/ApiClientTest.java
 *   java  -cp src -ea graficos.ApiClientTest
 */
public class ApiClientTest {

    private final ApiClient client = new ApiClient();

    // ─── Teste 1: parser local (sem rede) ───────────────────────────────────

    public void testParseNameComJsonValido() {
        // Simula o formato real da PokeAPI: o "name" do Pokemon vem após outros campos
        String fakeJson = "{\"id\":25,\"name\":\"pikachu\"}";
        String result = client.parseName(fakeJson);
        assert "pikachu".equals(result)
                : "FALHOU testParseNameComJsonValido: esperado 'pikachu', obtido '" + result + "'";
        System.out.println("[OK] testParseNameComJsonValido -> " + result);
    }

    public void testParseNameComJsonSemCampo() {
        String fakeJson = "{\"id\":25}";
        String result = client.parseName(fakeJson);
        assert "desconhecido".equals(result)
                : "FALHOU testParseNameComJsonSemCampo: esperado 'desconhecido', obtido '" + result + "'";
        System.out.println("[OK] testParseNameComJsonSemCampo -> " + result);
    }

    // ─── Teste 2: integração real com a PokeAPI ──────────────────────────────

    public void testFetchPokemonNameRetornaValorValido() {
        // Pikachu (ID 25) é um Pokémon estável e sempre presente na API
        String nome = client.fetchPokemonName(25);

        assert nome != null          : "FALHOU: resposta nula";
        assert !nome.isEmpty()       : "FALHOU: resposta vazia";
        assert !nome.contains("erro"): "FALHOU: resposta de erro -> " + nome;

        System.out.println("[OK] testFetchPokemonNameRetornaValorValido -> " + nome);
    }

    // ─── Runner ──────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        System.out.println("=== Iniciando Testes de Integração ===\n");

        ApiClientTest suite = new ApiClientTest();

        try {
            suite.testParseNameComJsonValido();
            suite.testParseNameComJsonSemCampo();
            suite.testFetchPokemonNameRetornaValorValido();

            System.out.println("\n=== Todos os testes passaram! ===");
        } catch (AssertionError e) {
            System.err.println("\n" + e.getMessage());
            System.exit(1);
        }
    }
}
