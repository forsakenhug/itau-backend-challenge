# Itaú Backend Challenge

Implementação independente do desafio de backend: uma API REST que registra transações e calcula estatísticas sobre uma janela móvel de **60 segundos**. Não é um projeto oficial do Itaú.

## Stack

- Java 21 e Spring Boot
- Maven Wrapper e Bean Validation
- Armazenamento em memória, sem banco externo

## Rodar localmente

Pré-requisito: JDK 21. O Maven Wrapper baixa a distribuição do Maven quando necessário.

~~~bash
./mvnw spring-boot:run
~~~

No PowerShell:

~~~powershell
.\mvnw.cmd spring-boot:run
~~~

A API sobe em http://localhost:8081.

## Endpoints

| Método | Rota | Comportamento |
| --- | --- | --- |
| POST | /transacao | Registra uma transação válida e retorna 201. |
| GET | /estatistica | Retorna contagem, soma, média, mínimo e máximo da janela recente. |
| DELETE | /transacao | Limpa as transações em memória. |

### Exemplo de ponta a ponta

O exemplo usa o instante atual para a transação cair dentro da janela de estatísticas.

~~~bash
curl -i http://localhost:8081/transacao \
  -H 'Content-Type: application/json' \
  -d "{\"valor\":123.45,\"dataHora\":\"$(date -u +%Y-%m-%dT%H:%M:%SZ)\"}"

curl http://localhost:8081/estatistica
~~~

O valor precisa ser não negativo e a data não pode estar no futuro. O armazenamento é volátil: reiniciar a aplicação apaga as transações. A janela de consulta é configurável em [application.properties](src/main/resources/application.properties).

## Testes

~~~bash
./mvnw test
~~~

No Windows, use .\mvnw.cmd test.
