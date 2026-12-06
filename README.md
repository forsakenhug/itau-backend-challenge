# Itaú Backend Challenge

[![Java CI](https://github.com/forsakenhug/itau-backend-challenge/actions/workflows/java.yml/badge.svg)](https://github.com/forsakenhug/itau-backend-challenge/actions/workflows/java.yml)

Implementação independente do desafio de backend: uma API REST que registra transações e calcula estatísticas sobre uma janela móvel de **60 segundos**. Não é um projeto oficial do Itaú.

## Stack

- Java 21 e Spring Boot
- Maven Wrapper e Bean Validation
- Armazenamento em memória, sem banco externo

## Rodar localmente

Pré-requisito: **JDK 21**. O Maven Wrapper baixa a versão fixada do Maven; não é preciso instalar o Maven separadamente.

~~~bash
./mvnw spring-boot:run
~~~


No PowerShell, use .\mvnw.cmd spring-boot:run.

A API sobe em http://localhost:8081.

## Endpoints

| Método | Rota | Comportamento |
| --- | --- | --- |
| POST | /transacao | Registra uma transação válida e retorna 201. |
| GET | /estatistica | Retorna contagem, soma, média, mínimo e máximo da janela recente. |
| DELETE | /transacao | Limpa as transações em memória e retorna 200. |

### Exemplo de ponta a ponta

O exemplo usa o instante atual para a transação cair dentro da janela de estatísticas.

~~~bash
curl -i http://localhost:8081/transacao \
  -H 'Content-Type: application/json' \
  -d "{\"valor\":123.45,\"dataHora\":\"$(date -u +%Y-%m-%dT%H:%M:%SZ)\"}"

curl http://localhost:8081/estatistica
~~~

O valor precisa ser não negativo e a data não pode estar no futuro. JSON inválido ou campos ausentes retornam 400; valor negativo ou data futura retornam 422. O armazenamento é volátil: reiniciar a aplicação apaga as transações. A janela de consulta é configurável em [application.properties](src/main/resources/application.properties).

## Decisões de implementação

- Comparação de timestamps por instante, independentemente do fuso informado no JSON.
- A janela considera o intervalo (agora - 60 s, agora]. Entradas antigas são aceitas, mas não entram no cálculo e não ocupam espaço na janela ativa.
- Valores monetários usam BigDecimal. A soma, o mínimo e o máximo são calculados em uma única passagem sobre um snapshot consistente da janela.

## Testes

~~~bash
./mvnw verify
~~~

No PowerShell, use .\mvnw.cmd verify. Os testes cobrem o limite da janela, agregação, validação e as rotas HTTP reais.
