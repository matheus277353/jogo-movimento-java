package graficos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * ApiClient — integração com a PokeAPI (https://pokeapi.co/).
 *
 * Faz uma requisição HTTP GET para buscar o nome de um Pokémon pelo ID.
 * O nome é exibido na tela do jogo como o "personagem em campo".
 */
public class ApiClient {

    private static final String BASE_URL = "https://pokeapi.co/api/v2/pokemon/";

    /**
     * Busca o nome de um Pokémon pelo seu ID numérico.
     *
     * @param id ID do Pokémon (ex: 25 = Pikachu)
     * @return nome do Pokémon em letras maiúsculas, ou mensagem de erro
     */
    public String fetchPokemonName(int id) {
        String urlStr = BASE_URL + id;
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int status = conn.getResponseCode();
            if (status != 200) {
                return "POKEMON #" + id + " (erro " + status + ")";
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
            reader.close();

            // Extrai o campo "name" do JSON sem dependências externas
            return parseName(json.toString()).toUpperCase();

        } catch (IOException e) {
            return "SEM CONEXÃO";
        }
    }

    /**
     * Extrai o valor do campo "name" de um JSON simples da PokeAPI.
     * Exemplo: {"name":"pikachu", ...}  →  "pikachu"
     */
    String parseName(String json) {
        String key = "\"name\":\"";
        int start = json.indexOf(key);
        if (start == -1) return "desconhecido";
        start += key.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return "desconhecido";
        return json.substring(start, end);
    }
}
