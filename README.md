# WTC Messenger

App de CRM e mensageria para o relacionamento com clientes do World Trade Center, com app Android nativo (Kotlin + Jetpack Compose) e API REST em Java (Spring Boot + MongoDB). Projeto do WTC Challenge da FIAP (Análise e Desenvolvimento de Sistemas), versão final (Sprint 2).

## Funcionalidades

**Operador (`ADMIN_CRM`)**
- Lista de clientes com filtros por nome, tag e status
- Perfil 360°: dados, score, anotações, mensagens, campanhas e tarefas
- Anotações rápidas e exclusão de clientes, com log de auditoria
- Criação e exclusão de campanhas por segmento, com imagem e link
- Caixa de entrada com as conversas

**Cliente (`CLIENTE`)**
- Chat 1:1 com o operador
- Campanhas do seu segmento, com imagens e deep links
- Notificação local de novas mensagens (consulta à API a cada 3 segundos)

## Tecnologias

| Camada | Stack |
| --- | --- |
| Android | Kotlin, Jetpack Compose, Material 3, MVVM, Navigation Compose, Retrofit, OkHttp, Gson, Coroutines, Coil |
| API | Java 21, Spring Boot 4, Spring Security, JWT (JJWT), Spring Data MongoDB, WebSocket/STOMP, Lombok, Maven |
| Banco | MongoDB (local ou Atlas) |

## Estrutura

```text
android/   app Android
backend/   API Spring Boot e coleção do Postman
```

## Como executar

### 1. API

Requer JDK 21 e um MongoDB. Sem configuração, a API usa `mongodb://localhost:27017/wtc_messenger`. Para outro banco, defina `MONGODB_URI`.

```bash
# MongoDB local com Docker (opcional)
docker run -d -p 27017:27017 --name wtc-mongo mongo

cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080` e, com o banco vazio, cria dados de demonstração.

### 2. App

Abra a pasta `android/` no Android Studio e execute em um emulador (Android 8.0 ou superior). O emulador acessa a API local por `http://10.0.2.2:8080/`. Em um celular físico, altere `BASE_URL` em `RetrofitClient.kt` para o IP do seu computador.

O APK da [release](../../releases/latest) também usa o endereço do emulador, com a API rodando na sua máquina.

### Usuários de demonstração

| Perfil | E-mail | Senha |
| --- | --- | --- |
| Operador | `admin@wtc.com` | `1234` |
| Cliente | `cliente@wtc.com` | `1234` |

## Principais rotas

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/auth/login` | Login, retorna o JWT |
| `GET` / `POST` | `/api/customers` | Lista e cadastra clientes |
| `GET` / `DELETE` | `/api/customers/{id}` | Perfil 360° e exclusão |
| `PATCH` | `/api/customers/{id}/notes` | Adiciona anotação |
| `POST` | `/api/messages` | Envia mensagem |
| `GET` | `/api/messages/inbox/{customerId}` | Histórico da conversa |
| `PATCH` | `/api/messages/{messageId}/status` | Atualiza o status |
| `GET` / `POST` | `/api/segments/campaigns` | Lista e cria campanhas |
| `DELETE` | `/api/segments/campaigns/{id}` | Exclui campanha |

Todas as rotas em `/api/**` exigem `Authorization: Bearer <token>`. A coleção completa está em [`backend/WTC_Messenger_Backend.postman_collection.json`](backend/WTC_Messenger_Backend.postman_collection.json).

## Limitações conhecidas

Projeto acadêmico, não preparado para produção:
- As senhas de demonstração são gravadas e comparadas em texto puro
- A separação entre operador e cliente é feita no app; a API exige autenticação, mas não restringe rotas por perfil
- A chave do JWT é gerada a cada inicialização, então os tokens expiram quando a API reinicia

## Autor

João Victor Trevisan - [@trevisz](https://github.com/trevisz)
