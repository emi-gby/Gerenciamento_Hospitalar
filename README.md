# Gerenciamento_Hospitalar


Projeto final de POO (Programação Orientada á objetos)
UFC - Ciência da Computação - 2° Semestre

Nosso sistema foi feito pra desktop em Java, usando Swing para a implementação das telas, e foi pensado para gerenciar as rotinas de um hospital: cadastro de pacientes e funcionários, agendamento de consultas e cirurgias, prontuários e controle do estoque do banco de sangue.

## Funcionalidades:

**Administrador**:
* Listar, cadastrar e editar funcionários (médicos, recepcionistas e administradores)
* Redefinir a senha de um funcionário
* Remover funcionários (apenas administradores com nível de acesso 2)

**Médico**:
* Visualizar agenda unificada de consultas e cirurgias
* Concluir ou cancelar consultas
* Autorizar, realizar ou cancelar cirurgias (com baixa no estoque de sangue)
* Consultar e atualizar prontuários, registrando alergias, evolução e prescrições

**Recepcionista**:
* Cadastrar e editar pacientes
* Agendar, editar e cancelar consultas
* Solicitar e editar cirurgias
* Registrar doações e consultar o estoque do banco de sangue

## **Tecnologias**:
* Java 17 ou superior (desenvolvido e testado com JDK 21)
* Swing (interface gráfica)
* Persistência em arquivos de texto (dados/)



## Estrutura do Projeto

```text
Gerenciamento_Hospitalar/
├── dados/                                      # Persistência em arquivo texto
│   ├── funcionarios.txt
│   ├── pacientes.txt
│   ├── consultas.txt
│   ├── cirurgias.txt
│   └── sangue.txt
├── imagens/                                    # Avatares e ícones
│   ├── user.png
│   ├── medico.png
│   ├── adm.png
│   └── recepcionista.png
├── model/                                      # Entidades de domínio
│   ├── Pessoa.java
│   ├── Funcionario.java
│   ├── Administrador.java
│   ├── Recepcionista.java
│   ├── Medico.java
│   ├── Paciente.java
│   ├── Consulta.java
│   ├── Cirurgia.java
│   ├── Doacao.java
│   └── ItemAgenda.java
├── exception/                                  # Exceções personalizadas
│   └── EstoqueSangueInsuficienteException.java
├── service/                                    # Regras de negócio
│   └── HospitalService.java
├── arquivos/                                   # Persistência em disco
│   └── ArquivoManager.java                     # Gerenciador de arquivos
├── ui/                                         # Tema e componentes visuais
│   ├── UITheme.java                            # Paleta de cores e fontes
│   └── UIConfig.java                           # Padrão de botões, tabelas, cabeçalho e layout
├── view/                                       # Telas Swing
│   ├── TelaLogin.java
│   ├── TelaRecepcionista.java
│   ├── TelaMedico.java
│   └── TelaAdministrador.java
├── Main.java                                   # Classe de execução
└── README.md
```
## Conceitos de POO aplicados no projeto

* Herança: Pessoa → Funcionario → Medico, Recepcionista, Administrador; Pessoa → Paciente
* Classe abstrata: Funcionario, com o método abstrato getFuncionalidades()
* Interface: Autenticavel, implementada por Funcionario.
* Polimorfismo: exibirDadosBasicos() e getFuncionalidades() se comportam de forma diferente em cada tipo de funcionário.
* Encapsulamento: atributos protegidos/privados com acesso por getters e setters; a senha só é exposta para persistência.
* Tratamento de exceções: EstoqueSangueInsuficienteException (personalizada) e IllegalArgumentException/SecurityException nas regras de negócio.
* Separação em camadas: a interface (view) não acessa arquivos; tudo passa pelo HospitalService, que usa o ArquivoManager para persistir

### Requisitos:
- JDK 17 (foi testado com JDK 21).

(javac -d bin -encoding UTF-8 Main.java arquivos/*.java exception/*.java model/*.java security/*.java service/*.java ui/*.java view/*.java
java -cp bin Main)

## Como executar :

1. Abra o projeto em alguma IDE Java;
2. Compile e rode Main.java;
3. Use os dados de perfil apresentados abaixo para conseguir logar no sistema.

| Perfil                  | Nome                | Login              | Senha    |
| ----------------------- | ------------------- | ------------------ | -------- |
| Administrador (nível 2) | Mariana Admin       | admin.teste        | admin123 |
| Administrador (nível 1) | Ricardo Vasconcelos | ricardo.adm        | admin123 |
| Médico                  | Joana Teste         | med.teste          | med123   |
| Médico                  | Helena Vasconcelos  | helena.vasconcelos | med123   |
| Recepcionista           | Antonio Recepção    | recep.teste        | rec123   |
| Recepcionista           | Patrícia Duarte     | patricia.duarte    | rec123   |


*ps: dados fictícios, usados apenas pra demonstração;*


## Persistência

Os dados são guardados em arquivos de texto na pasta dados/, um arquivo por entidade e uma linha para cada registro.

| Arquivo          | Conteúdo                                                                                                                   |
| ---------------- | -------------------------------------------------------------------------------------------------------------------------- |
| funcionarios.txt | Tipo (MEDICO, RECEPCIONISTA ou ADMINISTRADOR), dados pessoais, login, senha e campos específicos do cargo<br>pacientes.txt |
| pacientes.txt    | Dados do paciente, id do prontuário, alergias e histórico clínico                                                          |
| consultas.txt    | Id, data/hora, CPF do paciente, matrícula do médico e status                                                               |
| cirurgias.txt    | Id, CPF, matrícula, data/hora, tipo, emergência, bolsas e status                                                           |
| sangue.txt       | Estoque por tipo sanguíneo (ESTOQUE) e histórico de doações (DOACAO)                                                       |


## Contribuidores:


| Nome            | Github                                                   |
| --------------- | -------------------------------------------------------- |
| Emilly Gabriela | [https://github.com/emi-gby](https://github.com/emi-gby) |
| Maria Isabelly  | https://github.com/isa-cc                                |

## Repositório:

- https://github.com/emi-gby/Gerenciamento_Hospitalar
