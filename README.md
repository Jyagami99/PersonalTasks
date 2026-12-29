# PersonalTasks

Aplicativo Android para gerenciamento de tarefas pessoais, desenvolvido em Kotlin. O projeto oferece autenticação de usuários com Firebase Authentication e sincronização de tarefas pelo Cloud Firestore. Também contém implementações de persistência local com Room e SQLite.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-minSdk%2026-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Firebase](https://img.shields.io/badge/Firebase-Authentication%20%7C%20Firestore-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

## Índice

- [Português](#português)
  - [Visão geral](#visão-geral)
  - [Funcionalidades](#funcionalidades)
  - [Tecnologias](#tecnologias)
  - [Arquitetura e organização](#arquitetura-e-organização)
  - [Modelo de tarefa](#modelo-de-tarefa)
  - [Configuração e execução](#configuração-e-execução)
  - [Firebase](#firebase)
  - [Testes](#testes)
  - [Limitações conhecidas](#limitações-conhecidas)
- [English](#english)
  - [Overview](#overview)
  - [Features](#features)
  - [Technology stack](#technology-stack)
  - [Architecture](#architecture)
  - [Setup and run](#setup-and-run)
  - [Firebase configuration](#firebase-configuration)
  - [Known limitations](#known-limitations)
- [Licença](#licença)

---

# Português

## Visão geral

O **PersonalTasks** é um aplicativo Android nativo para organizar tarefas do dia a dia. O usuário pode criar tarefas, definir descrição, prazo, status e prioridade, consultar os itens cadastrados, editar informações e mover tarefas para uma lista de excluídas, de onde podem ser restauradas.

O fluxo principal utiliza Firebase Authentication para autenticação por e-mail e senha e Cloud Firestore para armazenar as tarefas. O código também mantém componentes de persistência local baseados em Room e SQLite, embora o controller utilizado pelas telas esteja conectado à implementação Firestore.

## Funcionalidades

### Autenticação

- Cadastro de usuário com e-mail e senha.
- Login com credenciais cadastradas no Firebase Authentication.
- Verificação de sessão ativa ao abrir a tela de login.
- Logout disponibilizado pela camada de autenticação.

### Gerenciamento de tarefas

- Listagem das tarefas ativas em uma lista com RecyclerView.
- Criação de tarefas com título, descrição, data limite, status e prioridade.
- Edição de tarefas existentes.
- Visualização dos detalhes em modo somente leitura.
- Exclusão lógica: tarefas são marcadas como excluídas em vez de removidas definitivamente.
- Listagem separada de tarefas excluídas.
- Restauração de tarefas excluídas.
- Seleção de data por meio de DatePicker.

### Campos de uma tarefa

| Campo | Descrição |
| --- | --- |
| Título | Nome ou resumo da tarefa |
| Descrição | Detalhamento da atividade |
| Data limite | Prazo no formato `YYYY-MM-DD` |
| Status | Situação textual da tarefa |
| Prioridade | Valor associado à prioridade (high, medium ou low) |
| Excluída | Indicador lógico utilizado para separar tarefas ativas e excluídas |

## Tecnologias

| Tecnologia | Uso no projeto |
| --- | --- |
| Kotlin 2.0.21 | Linguagem principal |
| Android SDK | Plataforma da aplicação |
| Android Gradle Plugin 8.8.2 | Build Android |
| Gradle Kotlin DSL | Configuração do build |
| AndroidX AppCompat / Activity / Core KTX | Componentes fundamentais da aplicação |
| Material Components | Componentes visuais |
| ConstraintLayout | Organização de layouts |
| RecyclerView | Listagem de tarefas |
| View Binding | Acesso tipado às views |
| Firebase Authentication | Cadastro e login por e-mail e senha |
| Cloud Firestore | Persistência remota das tarefas |
| Firebase Analytics | Dependência incluída no projeto |
| Room 2.7.2 | Camada de persistência local implementada |
| SQLite | Implementação alternativa de persistência local |
| Kotlin Coroutines | Suporte a operações assíncronas |
| JUnit / AndroidX Test / Espresso | Dependências de testes |

## Arquitetura e organização

O código está organizado por responsabilidade:

- `auth/`: integração com Firebase Authentication.
- `controller/`: coordenação das operações de tarefas.
- `model/`: entidade de tarefa, DAO, banco Room, implementação SQLite e integração Firestore.
- `adapter/`: adapters das listas e componentes de apresentação.
- `ui/`: Activities e interface do usuário.

Estrutura simplificada:

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/personaltasks/
│   ├── adapter/
│   │   ├── DeletedTaskAdapter.kt
│   │   ├── PrioritySpinnerAdapter.kt
│   │   ├── TaskAdapter.kt
│   │   └── TaskRvAdapter.kt
│   ├── auth/
│   │   └── AuthManager.kt
│   ├── controller/
│   │   └── TaskController.kt
│   ├── model/
│   │   ├── Constant.kt
│   │   ├── PriorityConstant.kt
│   │   ├── Task.kt
│   │   ├── TaskDao.kt
│   │   ├── TaskFirebase.kt
│   │   ├── TaskRoomDb.kt
│   │   └── TaskSqlite.kt
│   └── ui/
│       ├── DeletedTasksActivity.kt
│       ├── LoginActivity.kt
│       ├── MainActivity.kt
│       ├── OnTaskClickListener.kt
│       └── TaskFormActivity.kt
└── res/
    ├── layout/
    ├── menu/
    └── values/
```

### Fluxo de dados atual

1. `LoginActivity` utiliza `AuthManager` para autenticar ou cadastrar o usuário.
2. Após a autenticação, `MainActivity` carrega as tarefas ativas por meio de `TaskController`.
3. `TaskController` delega as operações para `TaskFirebase`.
4. `TaskFirebase` consulta ou grava documentos na coleção `tasks` do Cloud Firestore.
5. A propriedade `deleted` separa tarefas ativas (`false`) e excluídas (`true`).

O projeto também possui `TaskDao`, `TaskRoomDb` e `TaskSqlite`, mas essas implementações não são utilizadas pelo `TaskController` atual.

## Modelo de tarefa

A entidade `Task` contém os seguintes atributos:

| Atributo | Tipo Kotlin | Descrição |
| --- | --- | --- |
| `id` | `Int?` | Identificador da tarefa |
| `title` | `String` | Título |
| `description` | `String` | Descrição |
| `deadline` | `String` | Data limite |
| `status` | `String` | Status |
| `deleted` | `Boolean` | Indica exclusão lógica |
| `priority` | `String` | Prioridade |

Valores de prioridade definidos em `PriorityConstant`:

- `high`: alta.
- `medium`: média.
- `low`: baixa.

## Configuração e execução

### Pré-requisitos

- Android Studio.
- JDK compatível com a configuração do Android Gradle Plugin.
- Android SDK 35.
- Emulador ou dispositivo Android 8.0 (API 26) ou superior.
- Projeto Firebase configurado para Authentication e Cloud Firestore.

### Clonar o repositório

```bash
git clone https://github.com/Jyagami99/PersonalTasks.git
cd PersonalTasks
```

Abra o projeto no Android Studio, aguarde a sincronização do Gradle e execute a configuração `app` em um emulador ou dispositivo conectado.

Também é possível compilar pelo terminal:

Linux/macOS:

```bash
./gradlew assembleDebug
```

Windows:

```powershell
.\gradlew.bat assembleDebug
```

O APK de debug será gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Firebase

O projeto aplica o plugin Google Services e utiliza Firebase Authentication e Cloud Firestore. Para configurar uma instância própria:

1. Crie um projeto no [Firebase Console](https://console.firebase.google.com/).
2. Registre um aplicativo Android com o application ID `com.example.personaltasks`.
3. Ative o provedor de autenticação **E-mail/senha** em Authentication.
4. Crie um banco Cloud Firestore.
5. Baixe o arquivo `google-services.json` do aplicativo cadastrado.
6. Coloque o arquivo em `app/google-services.json`.
7. Configure as regras do Firestore para que cada usuário autenticado só possa acessar seus próprios dados.

### Estrutura de dados no Firestore

A implementação utiliza a coleção:

```text
tasks/
  {documentId}/
    id: number
    title: string
    description: string
    deadline: string
    status: string
    deleted: boolean
    priority: string
```

O identificador do usuário autenticado é consultado por `AuthManager.getCurrentUserId()`. **A implementação atual não grava esse UID como campo do documento nem aplica filtro por usuário nas consultas de tarefas.** Portanto, a separação de dados por usuário deve ser implementada no código e nas regras do Firestore antes de disponibilizar o aplicativo para múltiplos usuários em um ambiente real.

Não compartilhe credenciais ou arquivos de configuração com segredos. Revise as regras de segurança do Firebase antes de publicar o aplicativo.

## Testes

O projeto possui dependências para testes unitários e instrumentados:

- JUnit.
- AndroidX JUnit.
- Espresso.

Para executar os testes locais:

```bash
./gradlew test
```

Para executar os testes instrumentados em um dispositivo ou emulador:

```bash
./gradlew connectedAndroidTest
```

Esses comandos executam os testes encontrados no projeto; a documentação não presume que a suíte esteja integralmente validada.

## Limitações conhecidas

- A exclusão de tarefas é lógica, e não há operação de exclusão definitiva exposta pela interface atual.
- O UID do usuário autenticado ainda não está associado aos documentos de tarefa nem é usado para filtrar as consultas no Firestore.
- O `TaskController` utiliza Firestore; as implementações Room e SQLite permanecem no código, mas não fazem parte do fluxo principal atual.
- O tratamento de falhas do Firestore é limitado a callbacks de sucesso/falha e logs, sem apresentação consistente de erros ao usuário.
- A classe `PrioritySpinnerAdapter` existe, mas não contém implementação própria; a integração da prioridade na interface merece revisão.
- O projeto solicita autenticação por e-mail e senha; não há fluxo de login Google implementado nas Activities, apesar das dependências de credenciais Google presentes no Gradle.

---

# English

## Overview

**PersonalTasks** is a native Android application for managing personal tasks. It is built with Kotlin and provides email/password authentication through Firebase Authentication and remote task storage using Cloud Firestore.

The codebase also includes local persistence components based on Room and SQLite. However, the current UI controller delegates task operations to the Firestore implementation.

## Features

### Authentication

- Create an account using an email address and password.
- Sign in with Firebase Authentication.
- Detect an existing authenticated session when the login screen starts.
- Sign out through the authentication manager.

### Task management

- Display active tasks in a RecyclerView.
- Create tasks with a title, description, deadline, status, and priority.
- Edit existing tasks.
- View task details in read-only mode.
- Soft-delete tasks by setting the `deleted` flag.
- Display deleted tasks separately.
- Restore deleted tasks.
- Select a deadline using Android DatePickerDialog.

## Technology stack

| Technology | Purpose |
| --- | --- |
| Kotlin 2.0.21 | Main programming language |
| Android SDK 35 | Android platform |
| Android Gradle Plugin 8.8.2 | Android build tooling |
| Gradle Kotlin DSL | Build configuration |
| AndroidX | Core Android components |
| Material Components | UI components |
| ConstraintLayout | Layout composition |
| RecyclerView | Task lists |
| View Binding | Type-safe view access |
| Firebase Authentication | Email/password authentication |
| Cloud Firestore | Remote task persistence |
| Firebase Analytics | Included Firebase dependency |
| Room 2.7.2 | Implemented local persistence layer |
| SQLite | Alternative local persistence implementation |
| Kotlin Coroutines | Asynchronous programming support |
| JUnit / AndroidX Test / Espresso | Testing dependencies |

## Architecture

The source code is organized into the following packages:

- `auth/`: Firebase Authentication integration.
- `controller/`: coordinates task operations.
- `model/`: task model, DAO, Room database, SQLite implementation, and Firestore integration.
- `adapter/`: list adapters.
- `ui/`: Android Activities and user interface.

### Current data flow

1. `LoginActivity` uses `AuthManager` to register or authenticate the user.
2. `MainActivity` loads active tasks through `TaskController`.
3. `TaskController` delegates operations to `TaskFirebase`.
4. `TaskFirebase` reads and writes documents in the Cloud Firestore `tasks` collection.
5. The `deleted` property distinguishes active tasks (`false`) from deleted tasks (`true`).

Room and SQLite persistence classes are present in the repository, but they are not used by the current `TaskController`.

## Setup and run

### Requirements

- Android Studio.
- A JDK compatible with the configured Android Gradle Plugin.
- Android SDK 35.
- Android 8.0 (API 26) or later.
- A Firebase project configured for Authentication and Cloud Firestore.

### Clone the repository

```bash
git clone https://github.com/Jyagami99/PersonalTasks.git
cd PersonalTasks
```

Open the project in Android Studio, sync Gradle, and run the `app` configuration on an emulator or connected Android device.

You can also build from the command line.

Linux/macOS:

```bash
./gradlew assembleDebug
```

Windows:

```powershell
.\gradlew.bat assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Firebase configuration

1. Create a project in the [Firebase Console](https://console.firebase.google.com/).
2. Register an Android app using application ID `com.example.personaltasks`.
3. Enable the **Email/Password** sign-in provider in Firebase Authentication.
4. Create a Cloud Firestore database.
5. Download the app's `google-services.json` configuration file.
6. Place it at `app/google-services.json`.
7. Configure Firestore security rules so authenticated users can access only their own task data.

### Firestore data structure

The implementation uses a `tasks` collection. Each document stores the task ID, title, description, deadline, status, deleted flag, and priority.

**Important:** the current implementation retrieves the authenticated user's UID but does not store it in task documents or filter task queries by user. User-level data isolation must be implemented in both the application and Firestore security rules before using this application with multiple real users.

## Tests

Run local unit tests:

```bash
./gradlew test
```

Run instrumented tests on a connected device or emulator:

```bash
./gradlew connectedAndroidTest
```

The repository includes JUnit and AndroidX testing dependencies. These commands run the tests present in the project; they do not imply that the complete test suite has already been validated.

## Known limitations

- Tasks are soft-deleted; the current UI does not expose permanent deletion.
- Authenticated user IDs are not yet associated with Firestore task documents or used to scope task queries.
- Room and SQLite implementations exist but are not connected to the current task controller.
- Firestore error handling is limited and could provide more consistent feedback to users.
- The priority adapter is currently an empty class and the priority UI flow should be reviewed.
- Google credential dependencies are present, but the Activities currently implement email/password authentication only.

---

# Licença

Este projeto está licenciado sob a **MIT License**. Consulte o arquivo [LICENSE](LICENSE) para obter o texto completo.
