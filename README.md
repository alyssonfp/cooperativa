# Cooperativa - API de Votação

API REST em Spring Boot para:
- cadastrar pautas
- abrir sessão de votação (duração padrão: 1 minuto)
- receber votos (Sim/Não) com 1 voto por CPF por pauta
- contabilizar resultado

## Requisitos
- Java 21

## Subir a aplicação

Persistente em arquivo (padrão, não perde dados com restart):

```cmd
.\mvnw.cmd spring-boot:run
```

O modo arquivo grava em `./data/cooperativa`.

Console do H2:
- `http://localhost:8080/h2`

## Endpoints

Base: `/api/v1`

### Criar pauta
`POST /api/v1/pautas`

Body:
```json
{
  "titulo": "Pauta 1",
  "descricao": "Texto opcional"
}
```

### Listar pautas
`GET /api/v1/pautas`

### Buscar pauta
`GET /api/v1/pautas/{id}`

### Abrir sessão
`POST /api/v1/pautas/{pautaId}/sessao`

Body opcional:
```json
{
  "duracaoEmMinutos": 5
}
```

### Votar
`POST /api/v1/pautas/{pautaId}/votos`

Body:
```json
{
  "cpfAssociado": "12345678909",
  "opcao": "SIM"
}
```

### Resultado
`GET /api/v1/pautas/{pautaId}/resultado`

## Integração

A API consulta o serviço externo:
- `GET https://user-info.herokuapp.com/users/{cpf}`

Config:
- `cooperativa.integracao.usuario.url-base`

Se o CPF for inválido (404), a API retorna erro de regra de negócio.
