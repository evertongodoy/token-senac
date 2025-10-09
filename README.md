# token-senac

Serviço **Spring Boot (Java 17)** que **gera tokens JWT RS256** para consumo por outros microserviços.  
Ele assina o token com **chave privada RSA** (PEM PKCS#8) e expõe um endpoint opcional para publicar a **chave pública** (em Base64), facilitando a **validação** pelos clientes.

## Sumário
1. [Arquitetura e Fluxo](#arquitetura-e-fluxo)
2. [Estrutura do Projeto](#estrutura-do-projeto)
3. [Classes e Responsabilidades](#classes-e-responsabilidades)
4. [Configuração](#configuração)
5. [Execução](#execução)
6. [Endpoints e Exemplos](#endpoints-e-exemplos)
7. [Validação em Outros Serviços](#validação-em-outros-serviços)
8. [Chaves e Certificados](#chaves-e-certificados)
9. [Boas Práticas](#boas-práticas)

## Arquitetura e Fluxo
1. O cliente faz um `POST /api/token` com parâmetros opcionais.
2. O `TokenService` cria o JWT com claims (`iss`, `sub`, `iat`, `exp`, `scope`).
3. O token é assinado via RS256 com a chave privada.
4. O `TokenResponse` retorna o token e metadados.
5. O endpoint `GET /api/token/public-key` retorna a chave pública Base64.

## Estrutura do Projeto
```
token-senac/
├── pom.xml
├── src/main/java/br/senac/sp/tokensenac/
│   ├── TokenSenacApplication.java
│   ├── controller/
│   │   ├── TokenController.java
│   │   ├── request/TokenRequest.java
│   │   └── response/TokenResponse.java
│   ├── provider/RsaKeyProvider.java
│   └── service/TokenService.java
└── src/main/resources/
    ├── application.yaml
    └── keys/
        ├── private_pkcs8.pem
        └── public.pem
```

## Classes e Responsabilidades
### TokenController
Exposição dos endpoints `/api/token` e `/api/token/public-key`.

### TokenService
Gera e assina o JWT conforme configurações do `application.yaml`.

### RsaKeyProvider
Carrega as chaves RSA do classpath (PKCS#8 para privada e X.509 para pública).

## Configuração
```yaml
app:
  jwt:
    issuer: "jwt-rs256-service"
    private-key-path: "keys/private_pkcs8.pem"
    public-key-path: "keys/public.pem"
    default-exp-minutes: 5
    default-sub: "aluno@senac.com.br"
    default-scope: "acesso-aluno"
```

## Execução
```bash
mvn clean package
java -jar target/token-senac-0.0.1-SNAPSHOT.jar
```

## Endpoints e Exemplos
### Gerar Token
`POST /api/token`
```json
{
  "timeExpire": 10,
  "sub": "everton.godoy@empresa.com",
  "scope": "consulta-videos"
}
```

### Chave Pública
`GET /api/token/public-key`

## Validação em Outros Serviços
Exemplo de validação de JWT RS256 usando a chave pública:
```java
Jwts.parser()
    .verifyWith(publicKey)
    .build()
    .parseSignedClaims(jwt);
```

## Chaves e Certificados
### Par RSA
```bash
# 1) Gere chave privada PKCS#1
openssl genrsa -out private_pkcs1.pem 2048
```
Para converter PKCS#1 → PKCS#8:
```bash
# 2) Converta para PKCS#8 (sem senha) — é essa que o Java lê
openssl pkcs8 -topk8 -inform PEM -in private_pkcs1.pem -nocrypt -out private_pkcs8.pem
```
Gerar a chave publica PEM
```bash
# 3) Gere a chave pública PEM
openssl rsa -in private_pkcs1.pem -pubout -out public.pem
```

Coloque os arquivos no diretorio abaixo:
* src/main/resources/keys/private_pkcs8.pem
* src/main/resources/keys/public.pem

### Certificado HTTPS (opcional)
```bash
keytool -genkeypair -alias token-senac -keyalg RSA -storetype PKCS12 -keystore server.p12 -storepass changeit -validity 365
```

## Boas Práticas
- Nunca versionar `private_pkcs8.pem`.
- Rotacionar chaves periodicamente.
- Usar HTTPS em produção.
- Tokens com expiração curta (5–15 minutos).

## Explicações Adicionais
 - A classe RsaKeyProvider é um bean singleton do Spring (@Component) e o Spring pré-instancia todos os singletons na subida do contexto (eager initialization).
 - Como nosso TokenService depende dele por injeção no construtor, o Spring precisa construir o RsaKeyProvider antes de criar o TokenService e antes de expor os controllers. Resultado: o construtor roda logo no início da aplicação.

    Em outras palavras, na sequência de boot do Spring:

   1. O Spring faz o component scan e encontra @Component, @Service, @Controller, etc.
   2. Cria os singletons (por padrão, eager) e resolve as dependências de construtor.
   3. Sobe os endpoints.
      * Nesse passo 2, o RsaKeyProvider é instanciado e lê suas chaves; se faltar arquivo/PEM inválido, a app falha cedo (fail-fast), o que é bom.


 - Método loadPrivateKeyFromPem:
 - Faz cinco coisas, em ordem, para transformar um arquivo PEM de chave privada em um objeto PrivateKey que o Java consegue usar:
 - 1 - Lê o arquivo PEM do classpath 
   * Abre src/main/resources/<path> (ex.: keys/private_pkcs8.pem) e carrega o conteúdo como String. 
   * Se o arquivo não existir, lança erro (“Arquivo não encontrado no classpath…”).
 - 2 - Remove cabeçalho/rodapé PEM
   * Remove o “envelope” do PEM e quebras de linha 
   * Um PEM de chave privada vem assim:
     ```text
     -----BEGIN PRIVATE KEY-----
     MIIEvQIBADANBgkqhkiG9w0BAQEFAASC...
     ...muitas linhas base64...
     -----END PRIVATE KEY-----
     ```
   * O método apaga as linhas BEGIN/END e todos os espaços/\n, ficando só com a string Base64 pura.
 - 3 - Decodifica o Base64 → bytes DER
   * Converte aquela string Base64 em um byte[] binário.
   * Esse binário é o conteúdo DER da chave privada em um formato padrão.
 - 4 - Cria/Envolve em um PKCS8EncodedKeySpec
    * Cria um objeto PKCS8EncodedKeySpec com o byte[].
    * PKCS#8 é o formato “moderno”/genérico para chaves privadas.
    * Criar o new PKCS8EncodedKeySpec(bytes) diz ao Java: “estes bytes representam uma chave privada em PKCS#8”.
 - 5 - Pede ao KeyFactory que monte a PrivateKey 
    * KeyFactory.getInstance("RSA") escolhe o algoritmo.
    * generatePrivate(spec) lê o DER/PKCS#8 e devolve um objeto PrivateKey pronto para ser usado para assinar (RS256).

  Pronto: retornamos um PrivateKey utilizável no JJWT (.signWith(privateKey, Jwts.SIG.RS256)).
  
  Por que precisa disso tudo?
    Bibliotecas Java trabalham com objetos Key, não com texto PEM.
    O PEM é só um “envelope textual” (Base64 + cabeçalhos). Precisamos transformar em bytes e dizer qual formato (PKCS#8) e qual algoritmo (RSA) para o Java remontar a chave.


 - Método loadPublicKeyFromPem:
 - Faz cinco coisas, no “caminho inverso”, para transformar um arquivo PEM de chave pública em um objeto PublicKey que o Java consegue usar:
 - 1 - Lê o arquivo PEM do classpath 
   * Usa ClassPathResource(path) para abrir, por exemplo, src/main/resources/keys/public.pem.
   * Se o arquivo não existir, lança erro (“Arquivo não encontrado no classpath…”).
 - 2 - Remove o “envelope” PEM e espaços/quebras de linha
   * Um PEM de pública vem assim:
     ```text
     -----BEGIN PUBLIC KEY-----
     MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8A...
     ... (base64 em várias linhas) ...
     -----END PUBLIC KEY-----
     ```
   * O método remove as linhas BEGIN/END e todos os espaços/\n, ficando só com a string Base64.
 - 3 - Decodifica o Base64 → bytes DER
   * Converte a string Base64 em byte[] (binário DER) que representa a chave pública.
 - 4 - Envolve em X509EncodedKeySpec
   * A forma padrão de chave pública nesse PEM é X.509 SubjectPublicKeyInfo. 
   * Ao criar new X509EncodedKeySpec(bytesDer) você informa ao Java: “estes bytes são uma chave pública em X.509”.
 - 5 - Pede ao KeyFactory("RSA") para montar a PublicKey
   * KeyFactory.getInstance("RSA").generatePublic(spec) “reconstrói” o objeto PublicKey usável para verificação (RS256).

  Pronto: você obtém um PublicKey para verificar JWTs assinados com a privada correspondente.

    Por que precisa disso?
    
    Bibliotecas Java (Nimbus, JJWT, Java Cryptography) não usam texto PEM direto.
    O PEM é um contêiner textual; você precisa convertê-lo para especificação de chave (X509EncodedKeySpec) e então para PublicKey.
