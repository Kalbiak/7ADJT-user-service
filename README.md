# User Service

## Visão Geral
Serviço responsável pelo gerenciamento de usuários do sistema (pacientes, médicos e especialistas).  
Permite cadastro, atualização, consulta e exclusão de usuários, além de integrar com o fluxo de agendamento.

## Funcionalidade
- Cadastro e manutenção de usuários.
- Validação de CPF, e-mail e dados básicos.
- Publicação de eventos de novos agendamentos para o fluxo de triagem.

## Arquitetura
- Clean Architecture / Hexagonal.
- Comunicação assíncrona via RabbitMQ (evento `new-appointment`).
- Persistência em PostgreSQL.
- Exposição de APIs REST com Swagger/OpenAPI.

## Endpoints
- `POST /api/v1/users` - cria usuário.
- `GET /api/v1/users/{id}` - consulta usuário.
- `PUT /api/v1/users/{id}` - atualiza usuário.
- `DELETE /api/v1/users/{id}` - remove usuário.
- `GET /api/v1/users` - lista paginada.

## Mensageria
- Publica eventos `NewAppointmentEvent` no RabbitMQ para o `triage-service`.

## Banco de Dados
- Tabelas: `users`, `user_types`.

## Execução
```bash
mvn clean install

```

## Testes
- Cobertura garantida via JaCoCo (unitários e integração).

## Próximos Passos
- Suporte a autenticação/autorização.
- Integração com sistemas externos de identificação.
