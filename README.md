# Condomínio Viver Bem

[Repositório do Grupo 7](https://github.com/ramosjoaoo/condominio-viver-bem-grupo-7)

Projeto do Grupo 7 da PUC Goiás para a disciplina de Fundamentos de Computação III. Integrantes: João Pedro Ramos Cardoso e Lucas Mendonça.

O sistema controla os responsáveis pelas unidades de um condomínio, as reservas do salão de festas e a cobrança mensal de cada unidade. O administrador usa quatro abas em Swing. Os cadastros ficam em um arquivo de texto e voltam a aparecer ao abrir o programa.

## Executar

Extraia o projeto e abra a pasta que contém `executar.sh`, `executar.bat` e `ViverBem-E4.jar`. No VS Code, use **Arquivo → Abrir Pasta** e **Terminal → Novo Terminal**. O JAR que acompanha o projeto roda com Java 17 ou superior. Para recompilar, use um JDK com `javac` e `jar` no PATH.

| Ação | Linux | Windows (PowerShell) |
|---|---|---|
| Abrir as telas | `sh executar.sh` | `.\executar.bat` |
| Recompilar o código e gerar o JAR | `sh executar.sh compilar` | `.\executar.bat compilar` |
| Rodar os testes de domínio e persistência | `sh executar.sh teste` | `.\executar.bat teste` |
| Ver a demonstração em memória no terminal | `sh executar.sh demo` | `.\executar.bat demo` |

Também é possível abrir as telas com `java -jar ViverBem-E4.jar`. A entrada é `app.Principal`. A aplicação usa Java SE e Swing, com alvo de compilação Java 17.

## O que dá para fazer

| Requisito | Operação |
|---|---|
| RF01 | Cadastrar, buscar, listar, editar e remover responsáveis. O sistema verifica se existe uma unidade vinculada antes da remoção. |
| RF02 | Cadastrar e consultar apartamentos, coberturas e salas comerciais. A identificação de cada unidade é única. |
| RF03 | Atribuir um responsável cadastrado a uma unidade e substituir esse vínculo quando necessário. |
| RF04 | Reservar o salão por dia e consultar ou cancelar reservas. Apenas uma reserva ativa ocupa cada data. O cancelamento precisa ocorrer antes do dia reservado e com a competência aberta. |
| RF05 | Calcular a taxa da unidade conforme seu tipo e incluir as reservas ativas daquela unidade no mês. |
| RF06 | Gerar uma cobrança por unidade e competência, com a descrição e o valor de cada item. A emissão fecha os lançamentos daquela unidade naquele mês. |
| RF07 | Buscar responsáveis por nome sem diferenciar maiúsculas e minúsculas e listar as cobranças do mês em ordem de identificação da unidade. |
| RF08 | Gravar as alterações em arquivo de texto e recuperar cadastros, vínculos e cobranças ao abrir o sistema. |

## Dados de exemplo

O arquivo [dados/condominio.properties](dados/condominio.properties) contém 10 registros fictícios: três responsáveis, três unidades, três reservas e uma cobrança. Na aba **Cobranças**, consulte a competência **12/2026**. O apartamento **AP-101** tem taxa de **R$ 300,00** e uma reserva ativa de **R$ 150,00**, totalizando **R$ 450,00**. A reserva cancelada continua no histórico.

O formato é `java.util.Properties` em UTF-8. A chave `formato=1` identifica a versão. Cada conjunto tem um contador, como `unidades=3`. Os códigos preservam as relações entre registros. Por exemplo, `unidade.0.responsavel=3` aponta para o responsável de código 3. A ordem de leitura é responsáveis, unidades, reservas e cobranças. A cobrança guarda os valores da emissão, mesmo que a taxa da unidade mude depois.

Para conferir a persistência na interface, cadastre um responsável com um código livre, feche a janela e abra o programa novamente. Busque a pessoa na aba **Responsáveis**. Os testes automáticos usam diretórios temporários próprios.

## Organização e modelagem

| Pacote em `src/main/java` | Responsabilidade |
|---|---|
| `modelo` | Entidades, a classe abstrata `Unidade`, a interface `Taxavel` e as validações dos valores. |
| `servico` | Cadastros, regras de reserva, geração dos itens e histórico das cobranças. |
| `persistencia` | `ArquivoCondominio` lê e grava os dados em UTF-8. |
| `app` | Ponto de entrada, sessão da aplicação e demonstração pelo terminal. |
| `gui` | Janela principal, formulários e abas Swing. |
| `excecao` | `RegraNegocioException` comunica situações como uma reserva duplicada ou tentativa de excluir um responsável vinculado. |

`Unidade` concentra código, identificação, taxa-base e responsável. `Apartamento` cobra a taxa-base integral, `Cobertura` multiplica essa taxa por 1,50 e `SalaComercial` por 1,20. `Unidade` e `ReservaSalao` implementam `Taxavel`, o que permite calcular os dois tipos de lançamento com a mesma chamada. Os valores monetários usam `BigDecimal`. Uma `CobrancaMensal` compõe seus próprios `ItemCobranca` para preservar o valor e a descrição de cada lançamento.

A [UML final em PDF](docs/UML_Final.pdf) reúne, em uma página, os três tipos de unidade, seus responsáveis, as reservas e o cálculo das cobranças. A ligação de criação parte de `CobrancaService` para `CobrancaMensal`. A dependência de `Taxavel` parte de `CalculadoraItensCobranca`, que chama `calcularTaxa()` em cada lançamento. A versão [editável no draw.io](docs/UML_Final.drawio) acompanha o projeto, assim como a [proposta da E1](docs/Proposta_E1.pdf).

## Decisões de projeto e SOLID

**Responsabilidade única (SRP).** Na E4, o cálculo dos itens foi extraído de `CobrancaService` para `CalculadoraItensCobranca`. A calculadora seleciona os lançamentos da competência. O serviço verifica a duplicidade e mantém o histórico. Em [CobrancaService.java](src/main/java/servico/CobrancaService.java), o método `gerar` usa o resultado desse cálculo:

```java
List<ItemCobranca> itens = calculadora.calcular(unidade, competencia, reservas);
CobrancaMensal cobranca = new CobrancaMensal(codigo, competencia, unidade, itens);
cobrancas.add(cobranca);
```

**Aberto/fechado (OCP).** Em [CalculadoraItensCobranca.java](src/main/java/servico/CalculadoraItensCobranca.java), o laço trabalha com a interface `Taxavel`. Um novo subtipo de unidade pode definir sua própria taxa sem alterar esse laço:

```java
for (Taxavel lancamento : lancamentos) {
    itens.add(new ItemCobranca(lancamento.toString(), lancamento.calcularTaxa()));
}
```

Na gravação, `SessaoCondominio.alterar` aplica a operação a uma cópia do cadastro lida do arquivo. `ArquivoCondominio` grava em um arquivo temporário e depois substitui o arquivo principal. A sessão só atualiza o cadastro em memória quando a gravação termina. Se um arquivo estiver corrompido, a aplicação informa o erro de leitura.

## Divisão de tarefas prevista na E1

| Integrante | Frentes previstas |
|---|---|
| João Pedro | Hierarquia de unidades, cálculo das taxas e cobranças. |
| Lucas Mendonça | Responsáveis, reservas, persistência e telas de cadastro. |
| Ambos | Regras do condomínio, UML, integração, testes e revisão. |
