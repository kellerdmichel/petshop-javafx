<div align="center">

# 🐾 Pet Shop — Sistema de Gestão e Atendimentos

**Aplicação desktop em JavaFX 21 + JPA/Hibernate 6.5 + SQLite para gerenciamento de tutores, pets e atendimentos com múltiplos serviços.**

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-1E3A5F?style=for-the-badge)
![Hibernate](https://img.shields.io/badge/Hibernate-6.5.2-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-Local%20DB-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

</div>

<p align="center">
  <img width="1915" height="821" alt="image" src="https://github.com/user-attachments/assets/19949d2f-0ee3-478b-a028-3ee9e85c30cb" />
</p>

---

## 📑 Sumário
1. [Nome do Projeto](#-1-nome-do-projeto)
2. [Descrição do Problema](#-2-descrição-do-problema)
3. [Objetivo da Aplicação](#-3-objetivo-da-aplicação)
4. [Integrantes](#-4-integrantes)
5. [Principais Funcionalidades](#-5-principais-funcionalidades)
6. [Tecnologias Utilizadas](#-6-tecnologias-utilizadas)
7. [Estrutura Geral do Projeto](#-7-estrutura-geral-do-projeto)
8. [Instruções para Configurar e Executar](#-8-instruções-para-configurar-e-executar)
9. [Informações sobre o Banco de Dados](#-9-informações-sobre-o-banco-de-dados)
10. [Prints das Principais Telas](#-10-prints-das-principais-telas)
11. [Diagrama de Classes](#-11-diagrama-de-classes)
12. [Vídeo de Apresentação](#-12-vídeo-de-apresentação)

---

## 📌 1. Nome do Projeto
**Pet Shop — Sistema de Gestão e Atendimentos** (`demo1`)

---

## 🧩 2. Descrição do Problema
No dia a dia de um pet shop, controlar tutores, animais, serviços e atendimentos de forma manual ou em anotações soltas dificulta o acompanhamento do histórico e favorece erros de digitação e cálculo. Além disso, um único atendimento frequentemente reúne mais de uma ação para o mesmo pet — como realizar um **Banho** e uma **Consulta Veterinária** na mesma visita — exigindo um sistema capaz de associar múltiplos serviços a um atendimento, somar os valores automaticamente e persistir tudo com segurança.

---

## 🎯 3. Objetivo da Aplicação
Desenvolver uma aplicação desktop em **JavaFX** integrada ao **JPA/Hibernate** e **SQLite** seguindo arquitetura em camadas (`model`, `repository`, `controller`, `persistencia` e `view/resources`), contemplando operações CRUD, relacionamentos entre entidades, validações de entrada, bindings reativos na interface e controle de versão com Git e GitHub.

---

## 👥 4. Integrantes
* **Michel Felipe Keller** — Desenvolvimento, persistência e interface


---

## ✨ 5. Principais Funcionalidades

| Módulo | Recursos Implementados |
| :--- | :--- |
| **🩺 Atendimentos (Fluxo Principal)** | • Seleção de pet, data, status (*Agendado*, *Em andamento*, *Concluído*, *Cancelado*) e observações<br>• Seleção de **múltiplos serviços/ações** com `CheckBoxListCell` (ex.: *Banho* + *Consulta Veterinária* no mesmo atendimento)<br>• Prévia das ações marcadas e cálculo automático do valor total via `Bindings`<br>• Filtro por status e cálculo da receita dos atendimentos não cancelados<br>• Edição e exclusão com controle transacional |
| **👤 Tutores (CRUD)** | • Cadastro, edição, listagem, pesquisa por nome/telefone e exclusão<br>• Validação de campos obrigatórios e verificação de número de celular (rejeitando letras e exigindo 10 ou 11 dígitos com DDD) |
| **🐶 Pets (CRUD)** | • Cadastro, edição, listagem, pesquisa e exclusão vinculados a um tutor<br>• Seleção de espécie com opções predefinidas (*Cachorro*, *Gato*, *Papagaio*, *Calopsita*, *Coelho*, *Hamster*, *Tartaruga*) e suporte a digitação livre<br>• Validação numérica do peso do animal |

---

## 🛠️ 6. Tecnologias Utilizadas
* **Linguagem:** Java 21
* **Interface Gráfica:** JavaFX 21 (`FXML`, `TableView`, `ListView` com `CheckBoxListCell`, `Bindings`)
* **Persistência & ORM:** Jakarta Persistence (JPA) e Hibernate ORM `6.5.2.Final`
* **Banco de Dados:** SQLite (`sqlite-jdbc` `3.46.1.3`)
* **Logs:** SLF4J (`slf4j-simple` `2.0.13`)
* **Gerenciamento de Build:** Apache Maven
* **IDE & Versionamento:** IntelliJ IDEA, Git e GitHub

---

## 📁 7. Estrutura Geral do Projeto

```text
demo1/
├── docs/
│   ├── diagrama-classes.png
│   └── imagens/
│       ├── tela-inicial.png
│       ├── cadastro.png
│       └── listagem.png
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── module-info.java
│   │   │   └── org/example/demo1/
│   │   │       ├── Launcher.java
│   │   │       ├── HelloApplication.java
│   │   │       ├── HelloController.java
│   │   │       ├── model/
│   │   │       │   ├── Cliente.java
│   │   │       │   ├── Pet.java
│   │   │       │   ├── Servico.java
│   │   │       │   └── Atendimento.java
│   │   │       ├── repository/
│   │   │       │   ├── ClienteRepository.java
│   │   │       │   ├── PetRepository.java
│   │   │       │   ├── ServicoRepository.java
│   │   │       │   └── AtendimentoRepository.java
│   │   │       └── persistencia/
│   │   │           ├── JpaUtil.java
│   │   │           └── PersistenciaException.java
│   │   └── resources/
│   │       ├── META-INF/
│   │       │   └── persistence.xml
│   │       └── org/example/demo1/
│   │           └── hello-view.fxml
│   └── test/
├── .gitignore
├── pom.xml
└── README.md
```

---

## 🚀 8. Instruções para Configurar e Executar
**Clonar o repositório:**

Bash
git clone https://github.com/kellerdmichel/petshop-javafx.git

cd [petshop-javafx]

Abrir no IntelliJ IDEA:

Abra a pasta do projeto no IntelliJ IDEA com JDK 21 configurado.

Aguarde o Maven baixar as dependências do pom.xml (ou clique com o botão direito em pom.xml -> Maven -> Sync Project).

Compilar e rodar:

Compile com Build Project (Ctrl + F9).

Execute a classe Launcher (src/main/java/org/example/demo1/Launcher.java).

---

## 🗄️ 9. Informações sobre o Banco de Dados
A aplicação utiliza SQLite em arquivo local (petshop.db), configurado em src/main/resources/META-INF/persistence.xml com jdbc:sqlite:petshop.db e hibernate.hbm2ddl.auto definido como update.

Tabelas geradas/gerenciadas pelo Hibernate:

clientes — dados dos tutores

pets — pets vinculados ao tutor (@ManyToOne)

servicos — catálogo de serviços e preços

atendimentos — atendimentos vinculados ao pet (@ManyToOne) e valor total

atendimento_servicos — tabela de junção para múltiplos serviços por atendimento (@ManyToMany)

Arquivos de banco locais (*.db, *.db-journal) e diretórios de compilação (target/) estão listados no .gitignore.

---

## 🖼️ 10. Prints das Principais Telas


---


## 📐 11. Diagrama de Classes


classDiagram

    class Cliente {
        -Long id
        -String nome
        -String telefone
        -String observacoes
        -List~Pet~ pets
    }
    
    class Pet {
        -Long id
        -String nome
        -String especie
        -String raca
        -double pesoKg
        -Cliente tutor
    }

    class Servico {
        -Long id
        -String nome
        -BigDecimal preco
    }

    class Atendimento {
        -Long id
        -LocalDate dataAtendimento
        -String status
        -String observacoes
        -BigDecimal valorTotal
        -Pet pet
        -List~Servico~ servicos
        +recalcularTotal() void
    }

    Cliente "1" --> "0..*" Pet : tutor
    Pet "1" --> "0..*" Atendimento : pet
    Atendimento "0..*" --> "0..*" Servico : servicos

---

## 🎥 12. Vídeo de Apresentação
▶️ Assista à demonstração do projeto no YouTube:

---
