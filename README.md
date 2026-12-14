# 🍔 Mestre da Cozinha

Jogo arcade de gerenciamento de restaurante em **JavaFX** com visual retrô em **pixel art** e persistência em **PostgreSQL**.

> **Autor:** Henrique Jara Palma  
> **Disciplina:** Tópicos em Linguagem de Programação 2 — IFMS

---

## 🎮 Sobre o Jogo

Você controla o **Chef Henrique**, que precisa atender clientes no balcão em turnos cronometrados de 60 segundos, montar pratos rapidamente pelo teclado, gerenciar consumíveis e investir moedas em upgrades permanentes para enfrentar a avaliação final do **Crítico Gastronômico (Boss)**.

### Principais Recursos
- **Balcão dinâmico com 7 tipos de clientes:** Cliente Apressado, Estudante Faminto, Gourmet Exigente, Turista Curioso, Trabalhador no Almoço, Influencer Gastronômico e Vovó Simpática.
- **Modo Boss (Crítico Gastronômico):** Avaliação de 90 segundos em etapas, com diálogos em efeito *typewriter*.
- **Loja, Despensa e Upgrades:** Melhorias permanentes (*Fogão Rápido*, *Paciência do Cliente*, *Gorjeta Extra*) e consumíveis estratégicos.
- **Ranking, Conquistas e Áudio:** Persistência completa em banco de dados PostgreSQL, sistema de conquistas, exportação de ranking e efeitos sonoros.

---

## ⌨️ Controles no Gameplay

| Tecla | Ação |
| :--- | :--- |
| `1` a `8` | Adicionar ingrediente ao prato |
| `Q` / `W` / `E` | Entregar prato ao Cliente 1 / 2 / 3 |
| `Espaço` / `Delete` / `Backspace` | Limpar prato montado |
| `Z` | Usar **Café** (reduz perda de paciência / 2x pontos) |
| `X` | Usar **Sobremesa** (+50% paciência) |
| `C` | Usar **Tempero Dourado** (2x moedas) |

---

## 🛠️ Requisitos

- **Java JDK 11** (ou superior)
- **Maven** (ou NetBeans com Maven integrado)
- **PostgreSQL**

---

## 🗄️ Configuração do Banco de Dados

1. Crie o banco de dados no PostgreSQL:
   ```sql
   CREATE DATABASE mestre_cozinha_db;
   ```
2. Execute o script [`schema.sql`](schema.sql) dentro do banco `mestre_cozinha_db` para criar as tabelas e dados iniciais.
3. Caso seu usuário ou senha do PostgreSQL sejam diferentes do padrão, ajuste o arquivo [`src/main/resources/com/mycompany/mavenproject1/db.properties`](src/main/resources/com/mycompany/mavenproject1/db.properties):
   ```properties
   db.host=localhost
   db.port=5432
   db.name=mestre_cozinha_db
   db.user=postgres
   db.password=postgres
   ```

---

## ▶️ Como Executar

### Pelo NetBeans
1. Abra o projeto no **Apache NetBeans**.
2. Clique em **Run Project** (`F6`).

### Pelo terminal (Maven)
```bash
mvn clean javafx:run
```

---

## 📁 Estrutura do Projeto

- `src/main/java/.../controller/` — Controllers JavaFX das 9 telas (`Menu`, `Gameplay`, `Boss`, `Loja`, `Upgrades`, `Inventario`, `Ranking`, `Conquistas`, `Creditos`)
- `src/main/java/.../model/` — Entidades de domínio (`Jogador`, `Cliente`, `Pedido`, `Partida`, `Item`, `Upgrade`, `Conquista`)
- `src/main/java/.../dao/` — Camada de acesso a dados JDBC (`JogadorDAO`, `PartidaDAO`, `ItemDAO`, `UpgradeDAO`, `ConquistaDAO`)
- `src/main/java/.../database/` — Conexão com o PostgreSQL (`ConnectionFactory`, `DatabaseConnection`)
- `src/main/java/.../util/` — Serviços auxiliares (`GameContext`, `SoundManager`, `AchievementService`, `ExportadorRanking`, `DiagnosticoSistema`)
- `src/main/resources/.../` — Telas `.fxml`, `styles.css`, `db.properties` e sprites em `assets/`
