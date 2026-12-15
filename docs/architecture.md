# Fundamentos arquiteturais

## Estilo e limites

O Crypto Settlement é um monólito modular organizado por capacidade de negócio. Cada módulo é dono de suas regras e modelos; não se cria um módulo `shared` até existir um conceito realmente compartilhado, com semântica e invariantes compatíveis.

Estrutura pretendida:

```text
br.com.nevvesdev.cryptoset
├── CryptoSettlementApplication.java
├── payment
│   ├── domain
│   ├── application
│   │   └── port
│   │       ├── in
│   │       └── out
│   └── adapter
│       ├── in
│       │   └── web
│       └── out
│           ├── rates
│           ├── query
│           └── persistence
├── settlement
│   ├── domain
│   ├── application
│   └── adapter
│       ├── in
│       │   └── web
│       └── out
│           ├── payment
│           ├── query
│           └── persistence
└── reconciliation
    ├── domain
    ├── application
    │   └── port
    │       ├── in
    │       └── out
    └── adapter
        ├── in
        │   └── web
        └── out
            ├── payment
            └── settlement
```

O desenho é um guia para o código que será introduzido conforme cada fluxo for implementado; não é necessário criar pacotes vazios. A classe de inicialização permanece no pacote raiz para que o Spring encontre os componentes dos módulos abaixo dele.

## Direção das dependências

1. `domain` contém regras e tipos do negócio; depende apenas do próprio domínio e de bibliotecas Java.
2. `application` coordena casos de uso, define portas de entrada e saída e pode depender do domínio.
3. `adapter` implementa portas ou traduz entradas externas para chamadas de aplicação; não contém regras centrais do negócio.
4. A inicialização/configuração conecta implementações concretas. Frameworks, banco de dados, APIs externas e detalhes de transporte permanecem fora do domínio.
5. Nenhum módulo importa internals de outro módulo. Integrações entre módulos devem ocorrer por contratos explícitos de aplicação ou eventos internos, definidos quando houver um caso de uso real.

Assim, as dependências apontam para dentro: adaptadores dependem de contratos internos, e o domínio não conhece Spring, HTTP, persistência ou provedores externos.
O adaptador `PaymentSettlementAdapter` conecta a porta de saída do módulo `payment` ao caso de uso do módulo `settlement`, mantendo os dois módulos de aplicação independentes.
Na reconciliação, adaptadores traduzem contratos de leitura públicos de `payment` e `settlement` para snapshots próprios do módulo; assim, não acessam diretamente os domínios ou repositórios desses módulos.

## Responsabilidades e nomes

- Casos de uso descrevem ações do negócio e ficam em `application`; portas de entrada expõem essas ações e portas de saída representam necessidades externas.
- Adaptadores de entrada (por exemplo, REST) validam e traduzem protocolos. Adaptadores de saída implementam integrações substituíveis, incluindo simuladores de teste.
- Entidades, objetos de valor e invariantes ficam no domínio. Tipos monetários devem usar precisão decimal apropriada, nunca ponto flutuante binário.
- Evitar classes genéricas como `Utils`, abstrações sem consumidor e estado mutável compartilhado entre módulos.
- Dependências concretas são conectadas na configuração; regras de negócio devem poder ser testadas sem iniciar o Spring.

## Erros e respostas da API

- Erros de validação de transporte são tratados na borda e respondidos como `400`; valores de cobrança inferiores a um satoshi após arredondamento como `422`; recursos inexistentes como `404`; conflitos com o estado do negócio como `409`.
- A camada HTTP traduz falhas conhecidas para respostas no formato Problem Details (RFC 9457). O domínio e os casos de uso não conhecem códigos HTTP.
- Respostas não expõem stack traces, credenciais, dados internos de persistência ou mensagens de provedores. Detalhes operacionais ficam em logs apropriados, associados a um identificador de correlação quando esse suporte for implementado.
- Tratar somente falhas conhecidas e previstas. Não converter exceções desconhecidas em sucesso ou em erros de negócio genéricos.

Essas convenções orientam as APIs do projeto. Endpoints de simulação são explicitamente desabilitados por padrão e só devem ser habilitados em ambientes controlados de teste.

## Estratégia de testes

- **Domínio:** testes unitários puros para invariantes e cálculos, sem Spring ou infraestrutura.
- **Aplicação:** testes dos casos de uso com implementações controladas das portas.
- **Adaptadores:** testes de integração apropriados ao protocolo ou tecnologia, usando serviços simulados quando aplicável.
- **Arquitetura:** testes ArchUnit verificam as regras de dependência entre domínio, aplicação e adaptadores.
- **Aplicação Spring:** testes de contexto são reservados para configuração e composição, não substituem os testes unitários das regras.

## Limite de segurança

As primeiras integrações usam simulações ou ambientes de teste. Não armazenar chaves privadas, assumir custódia ou transmitir transações reais. Uma integração futura não altera esse limite sem decisão explícita de escopo e revisão própria.
