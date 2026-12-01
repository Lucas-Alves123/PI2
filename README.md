# Rota Vital

Sistema de Gestão Logística de Hemocomponentes  
CESAR School · Infraestrutura de Software · ADS · 2026.2

## Integrantes

| Nome | GitHub |
|------|--------|
| Gabriel Farias | - |
| Gabriel Nogueira | - |
| Lucas Mateus | [@Lucas-Alves123](https://github.com/Lucas-Alves123) |
| Mirella Emily | [@mihebs](https://github.com/mihebs) |
| Myllena Cristiane | - |

## Sobre o projeto

O Rota Vital gerencia o fluxo de distribuição de hemocomponentes entre o hemocentro e os hospitais atendidos. O sistema recebe requisições hospitalares, valida a compatibilidade ABO/Rh, aplica a regra FEFO (*First-Expired, First-Out*) para reservar primeiro as bolsas com vencimento mais próximo e acompanha a expedição e a temperatura de transporte.

Todos os dados do repositório (hospitais, bolsas, motoristas, usuários e leituras) são sintéticos e criados apenas para uso acadêmico.

## Arquitetura

O sistema foi construído como um monolito modular seguindo DDD e arquitetura em três camadas. O detalhamento de domínio, glossário, ADRs, cenários de carga e o plano de refatoração (com cobertura JaCoCo) está em [`docs/arquitetura/`](docs/arquitetura/) (ver [`plano-refatoracao.md`](docs/arquitetura/plano-refatoracao.md)), e a especificação funcional usada na implementação está em [`specs/requisicao/spec.md`](specs/requisicao/spec.md).

### Contextos (Bounded Contexts)

Cada contexto fica no seu próprio pacote dentro de `src/main/java/br/cesar/rotavital/` e conversa com os demais apenas pelos serviços da camada de aplicação ou por eventos de domínio (`ApplicationEventPublisher` e `@EventListener`), sem acessar repositórios de outro contexto:

- `requisicao` (Core): registro de pedidos hospitalares, proteção das invariantes do agregado e alocação FEFO (consolida os contextos conceituais de Requisição e Alocação de `dominio.md` no mesmo módulo para manter a transação do agregado).
- `estoque` (Core): cadastro de bolsas, controle de validade, reserva e descarte.
- `expedicao` (Core): emissão de guias de expedição, saída para transporte e confirmação de entrega.
- `telemetria` (Suporte): registro de temperatura durante o transporte (faixa de 2 °C a 6 °C) e geração de alertas.
- `hospitais` (Suporte): cadastro e consulta de hospitais e unidades solicitantes.
- `notificacao` (Genérico): avisos internos gerados a partir dos eventos de domínio.
- `identidade` (Genérico): autenticação e perfis de acesso.
- `painel`: controller do dashboard principal que consolida indicadores consultando os serviços de cada contexto.

### Camadas e estrutura de pacotes

Cada contexto é dividido nas camadas `apresentacao`, `negocio` (`aplicacao` e `dominio`) e `dados`:

```text
br.cesar.rotavital/
├── requisicao/
│   ├── apresentacao/RequisicoesWebController.java
│   ├── negocio/
│   │   ├── aplicacao/RequisicaoService.java, AlocacaoFefoService.java, ConclusaoDaRequisicaoListener.java,
│   │   │             RequisicaoParaExpedicao.java, ResumoRequisicoes.java
│   │   └── dominio/Requisicao.java, Alocacao.java, StatusRequisicao.java, StatusAlocacao.java, Urgencia.java
│   │       └── eventos/RequisicaoAtendida.java
│   └── dados/RequisicaoRepositoryJpa.java, AlocacaoRepositoryJpa.java
├── estoque/
│   ├── apresentacao/EstoqueWebController.java
│   ├── negocio/
│   │   ├── aplicacao/EstoqueService.java, BolsaCandidata.java, ResumoEstoque.java
│   │   └── dominio/Bolsa.java, StatusBolsa.java
│   └── dados/BolsaRepositoryJpa.java
├── expedicao/
│   ├── apresentacao/ExpedicaoWebController.java
│   ├── negocio/
│   │   ├── aplicacao/ExpedicaoService.java
│   │   └── dominio/GuiaExpedicao.java, StatusExpedicao.java, eventos/GuiaEntregue.java, eventos/GuiaCancelada.java
│   └── dados/GuiaExpedicaoRepositoryJpa.java
├── hospitais/
│   ├── apresentacao/HospitaisWebController.java
│   ├── negocio/
│   │   ├── aplicacao/HospitalService.java
│   │   └── dominio/Hospital.java, Unidade.java
│   └── dados/HospitalRepositoryJpa.java
├── telemetria/
│   ├── apresentacao/TelemetriaWebController.java
│   ├── negocio/
│   │   ├── aplicacao/TelemetriaService.java
│   │   └── dominio/LeituraTelemetria.java
│   └── dados/LeituraTelemetriaRepositoryJpa.java
├── notificacao/
│   ├── negocio/
│   │   ├── aplicacao/NotificacaoService.java, EventosDeDominioListener.java
│   │   └── dominio/Notificacao.java, TipoNotificacao.java
│   └── dados/NotificacaoRepositoryJpa.java
├── identidade/
│   ├── apresentacao/SecurityConfig.java, LoginController.java, UsuarioLogadoAdvice.java
│   ├── negocio/
│   │   ├── aplicacao/AutenticacaoService.java
│   │   └── dominio/Usuario.java, PerfilUsuario.java
│   └── dados/UsuarioRepositoryJpa.java
├── painel/
│   └── apresentacao/DashboardWebController.java
└── shared/
    ├── apresentacao/ErrosDeRegraAdvice.java
    ├── TipoSanguineo.java
    ├── Validade.java
    ├── TipoAbo.java, TipoRh.java, Componente.java
    └── RegraDeNegocioException.java
```

Diferenças em relação ao plano original da Parte 2:
- Os objetos de valor `TipoSanguineo` e `Validade` ficaram no pacote `shared` para serem compartilhados entre `estoque` e `requisicao` sem duplicar regra de negócio.
- Os contextos conceituais de Requisição e Alocação (`dominio.md`) foram consolidados no módulo `requisicao` para manter as invariantes do agregado na mesma transação.
- Os eventos `AlertaTemperatura` (Telemetria -> Notificação) e de estoque (Estoque -> Notificação), previstos no mapa de contextos, não foram implementados nesta versão (foram implementados `RequisicaoAtendida`, `GuiaEntregue` e `GuiaCancelada`).
- A Expedição consulta a Requisição chamando a interface pública `RequisicaoService` diretamente, em vez de aguardar o evento `RequisicaoAtendida` como previsto inicialmente no plano.

### Onde estão o agregado, os objetos de valor e os eventos

- **Agregado `Requisicao`:** [`src/main/java/br/cesar/rotavital/requisicao/negocio/dominio/Requisicao.java`](src/main/java/br/cesar/rotavital/requisicao/negocio/dominio/Requisicao.java) é a raiz do agregado e o único ponto que altera a lista de `Alocacao`. Impede alocação além da quantidade pedida, bloqueia bolsa vencida ou duplicada e valida as mudanças de status.
- **Objetos de valor imutáveis:**
  - [`TipoSanguineo`](src/main/java/br/cesar/rotavital/shared/TipoSanguineo.java): valida ABO e Rh no construtor e verifica compatibilidade entre doador e receptor.
  - [`Validade`](src/main/java/br/cesar/rotavital/shared/Validade.java): valida a data no construtor, garante que o vencimento é posterior à coleta e compara qual bolsa vence antes no FEFO.
- **Eventos de domínio:**
  - `RequisicaoAtendida`: disparado quando a requisição completa todas as alocações e ouvido pelo contexto de Notificação.
  - `GuiaEntregue`: disparado ao confirmar a entrega da guia e ouvido pelos contextos de Requisição (para concluir o pedido) e Notificação.
  - `GuiaCancelada`: disparado ao cancelar uma guia em preparação ou em trânsito e ouvido pelos contextos de Requisição (que volta para `ATENDIDA`, com as mesmas bolsas reservadas, e pode receber nova guia) e Notificação.

### Apresentação: telas e tratamento de erros

- Na tela de Expedição, a seção "Nova Expedição" fica sempre visível; as guias aparecem em "Em andamento" (com Despachar, Confirmar entrega e Cancelar) e em "Histórico" (entregues e canceladas).
- A barra lateral mostra o nome do usuário logado (`UsuarioLogadoAdvice`) e o botão **Sair**, que encerra a sessão e volta ao login.
- Quando uma ação viola uma regra de negócio (`RegraDeNegocioException`, por exemplo CNPJ já cadastrado), `ErrosDeRegraAdvice` volta para a tela da seção com a mensagem da regra, em vez da página de erro genérica.

### Banco de dados (Flyway)

- [`V1__schema_inicial.sql`](src/main/resources/db/migration/V1__schema_inicial.sql): esquema inicial e dados sintéticos.
- [`V2__notificacao_expedicao_cancelada.sql`](src/main/resources/db/migration/V2__notificacao_expedicao_cancelada.sql): acrescenta o tipo de notificação `EXPEDICAO_CANCELADA`.

## Como rodar os testes

```bash
# Testes unitários do domínio, objetos de valor e regras de arquitetura (ArchUnit)
./mvnw test

# Suíte completa: unitários + ArchUnit + cenários BDD com Cucumber
./mvnw verify
```

- Os testes unitários ficam em `src/test/java/br/cesar/rotavital/`:
  - Domínio e objetos de valor (sem banco nem Spring): `RequisicaoTest`, `ValidadeTest`, `CompatibilidadeTest`, `BolsaTest`, `HospitalTest`, `GuiaExpedicaoTest`.
  - Aplicação: `NotificacaoDeExpedicaoTest`, `NomeDeExibicaoTest`.
  - Telas, com Spring MVC e segurança (`@WebMvcTest`, sem banco): `SairDaSessaoTest`, `UsuarioLogadoTest`, `MensagemDeErroNaTelaTest`.
  - Arquitetura: `RegrasDeArquiteturaTest` (ArchUnit).
- Os cenários Gherkin ficam em [`src/test/resources/features/h1_alocacao_fefo.feature`](src/test/resources/features/h1_alocacao_fefo.feature) e são executados pelo Cucumber (`AceitacaoIT` e `AlocacaoSteps`).

## Como subir a aplicação com Docker

```bash
cp .env.example .env
docker compose up -d --build
```

- Aplicação web: `http://localhost:8080`
- Health check: `http://localhost:8080/actuator/health`
- Logins de teste (senha `admin123`): `admin`, `estoque1`, `atend1`, `exped1`

## Deploy e esteira CI/CD

O workflow em [`.github/workflows/pipeline.yml`](.github/workflows/pipeline.yml) roda a cada push/PR executando `./mvnw verify -B`. Quando o push é na `main`, publica a imagem no GitHub Container Registry (`ghcr.io/lucas-alves123/rotavital:latest`), dispara o deploy no Render e valida a aplicação com um teste de fumaça em `/actuator/health`.

URL da aplicação publicada:

> **<https://rotavital.onrender.com>**

## Uso de IA (PO-CESAR-021 - Categoria Condicionado)

Conforme a política PO-CESAR-021 (categoria Condicionado), o uso de ferramentas de IA generativa no projeto seguiu o registro abaixo:

| Etapa | Ferramenta | Finalidade | Validação feita pelo grupo |
|-------|------------|------------|----------------------------|
| Documentação de arquitetura (`docs/arquitetura/`) | Gemini e Claude | Apoio na formatação dos textos de subdomínios, glossário, ADRs e diagramas Mermaid. | Revisão pelo grupo comparando com os conteúdos das aulas 006 e 007. |
| Especificação e BDD (`specs/`, `.feature`) | Gemini e Claude | Estruturação inicial da spec e escrita dos cenários Dado/Quando/Então. | Conferência das regras de negócio e execução dos cenários no Cucumber. |
| Código de domínio e camadas | Gemini e Claude | Apoio na refatoração de pacotes, criação dos objetos de valor e eventos do Spring. | Testes unitários cobrindo as invariantes do agregado e verificação de dependências com ArchUnit. |
| Testes e pipeline CI/CD | Gemini e Claude | Apoio na configuração do JUnit 5, Cucumber e GitHub Actions. | Execução local com `./mvnw verify` e checagem da esteira no GitHub. |
| Orçamento (`docs/arquitetura/orcamento.md`) | Calculadoras oficiais de nuvem | Os valores não foram gerados por IA; o assistente ajudou apenas na montagem das tabelas. | Consulta direta na calculadora oficial da AWS com registro de região e data. |
