# InvenTrack 📦

Gerenciador de inventário de ativos de TI via linha de comando, em Java puro (sem dependências externas em runtime). Cadastra, busca, atualiza e remove ativos (notebooks, impressoras, switches, etc.), com persistência em arquivo CSV e resumo estatístico do inventário.

Criado como projeto de portfólio para praticar Programação Orientada a Objetos, arquitetura em camadas (model / repository / service / cli) e testes automatizados em Java.

## ✨ Funcionalidades

- Cadastro de ativos com tipo, status, localização, número de série e data de aquisição
- Listagem ordenada por nome
- Busca por nome, localização ou número de série
- Atualização de status (ex: `EM_ESTOQUE` → `ATIVO`)
- Remoção de ativos
- Resumo com contagem por tipo e por status
- Persistência automática em arquivo CSV — os dados não se perdem ao fechar o programa

## 🏗️ Arquitetura

```
model/        → Asset, AssetType, AssetStatus (entidades de domínio)
repository/   → Repository<T,ID> (interface) + AssetFileRepository (persistência em CSV)
service/      → AssetService (regras de negócio, não conhece persistência nem UI)
exception/    → AssetNotFoundException
cli/          → Menu (interface de linha de comando)
```

A camada de serviço depende apenas da interface `Repository`, não da implementação em arquivo — isso significa que dá pra trocar CSV por um banco de dados no futuro sem alterar nenhuma regra de negócio (Inversão de Dependência / Princípio Aberto-Fechado).

## 🚀 Como rodar

Requer **Java 17+**.

```bash
git clone https://github.com/HugoKaua/Inventrack.git
cd Inventrack
```

### Compilar e executar direto (sem Maven)

```bash
javac -d out $(find src/main -name "*.java")
java -cp out com.hugokaua.inventrack.cli.Menu
```

Isso cria (ou reaproveita) um arquivo `inventario.csv` no diretório atual. Pra usar outro arquivo/local:

```bash
java -cp out com.hugokaua.inventrack.cli.Menu meu_inventario.csv
```

### Com Maven

```bash
mvn package
java -jar target/inventrack.jar
```

## 🧪 Testes

```bash
mvn test
```

Os testes cobrem cadastro, busca, atualização de status, remoção, tratamento de erro (ativo inexistente) e contagem por tipo/status — com repositório em memória. A persistência em CSV é testada à parte, em um diretório temporário.

## 📸 Exemplo de uso

```
=== InvenTrack — Gerenciador de Inventário de TI ===
------------------------------------
1. Cadastrar ativo
2. Listar todos os ativos
3. Buscar ativo (nome/local/serial)
4. Atualizar status de um ativo
5. Remover ativo
6. Resumo do inventário
0. Sair
------------------------------------
Escolha uma opção: 6

--- Resumo por tipo ---
NOTEBOOK       3
IMPRESSORA     2
SWITCH         1
--- Resumo por status ---
ATIVO          4
EM_MANUTENCAO  1
EM_ESTOQUE     1
Total geral: 6
```

## 🛠️ Stack

Java 17+ · POO · Streams API · JUnit 5 · Maven

## 📄 Licença

MIT
