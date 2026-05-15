# 🐺 Projeto Graficos — Jogo de Movimentação com Integração PokeAPI

> Jogo 2D em Java com personagem animado controlado pelo teclado, integrado à **PokeAPI** para exibir o nome do Pokémon acima do personagem em tempo real.

## 🚀 Deploy / Publicação

> **Como este é um jogo desktop (Java Swing), o "deploy" consiste em gerar o JAR executável.**

```
# Compilar
javac -cp src src/graficos/*.java -d bin

# Rodar
java -cp bin:res graficos.Game

# Gerar JAR executável
jar cfe graficos.jar graficos.Game -C bin . -C res .
java -jar graficos.jar
```

## 🎮 Como Jogar

| Tecla | Ação |
|-------|------|
| `←` ou `A` | Mover para esquerda |
| `→` ou `D` | Mover para direita |

## 🌐 Integração com API Pública

- **API:** [PokeAPI](https://pokeapi.co/) — API REST pública e gratuita.
- **Endpoint usado:** `GET https://pokeapi.co/api/v2/pokemon/{id}`
- **Como funciona:** ao iniciar o jogo, uma thread separada consulta a API e retorna o nome do Pokémon (ex: **PIKACHU**), que é exibido em amarelo acima do personagem.
- **Sem travamento:** a requisição é assíncrona — o jogo inicia imediatamente, mostrando "CARREGANDO..." até a resposta chegar.

## 🧪 Testes de Integração

O arquivo `ApiClientTest.java` contém dois grupos de testes:

1. **Testes unitários do parser** — validam a extração do campo `"name"` do JSON sem precisar de rede.
2. **Teste de integração real** — faz uma chamada HTTP ao endpoint do Pikachu e valida que a resposta é um nome válido.

### Rodar os testes

```bash
# Compilar os testes
javac -cp src src/graficos/ApiClient.java src/graficos/ApiClientTest.java -d bin

# Executar com assert habilitado (-ea)
java -cp bin -ea graficos.ApiClientTest
```

Saída esperada:
```
=== Iniciando Testes de Integração ===

[OK] testParseNameComJsonValido -> pikachu
[OK] testParseNameComJsonSemCampo -> desconhecido
[OK] testFetchPokemonNameRetornaValorValido -> PIKACHU

=== Todos os testes passaram! ===
```

## 📁 Estrutura do Projeto

```
graficos/
├── src/graficos/
│   ├── Game.java            # Loop principal + renderização + integração API
│   ├── Spritesheet.java     # Carregamento de sprite sheets
│   ├── ApiClient.java       # Cliente HTTP → PokeAPI  ← NOVO
│   └── ApiClientTest.java   # Testes de integração    ← NOVO
└── res/
    ├── background.png
    ├── Walk.png
    └── ... (outros sprites)
```

## 🔗 Links

> **Repositório GitHub:** https://github.com/matheus277353/jogo-movimento-java
>
> **Deploy (JAR executável):** https://github.com/matheus277353/jogo-movimento-java/releases/download/v1.0-intermediaria/graficos.jar

---
*Etapa Intermediária — Integração com API Pública + Testes + Branch `entrega-intermediaria`*
