# API REST com Autenticação JWT usando Spring Boot

Este projeto tem como objetivo demonstrar a implementação de autenticação baseada em JWT (JSON Web Token) utilizando o ecossistema Spring Boot. A autenticação com JWT é uma abordagem moderna, segura e stateless (sem sessão), ideal para aplicações RESTful que demandam escalabilidade e separação entre back-end e front-end.

Neste repositório, você encontrará um passo a passo bem definido para construir uma API segura, cobrindo desde a configuração inicial até a geração e validação de tokens JWT.


## Dependências Utilizadas
O projeto utiliza as seguintes bibliotecas:
- **Spring Web**: Criação de aplicações web e RESTful.
- **Spring Data JPA**: Integração com o banco de dados utilizando ORM com JPA.
- **H2 Database**: Banco de dados em memória para testes e desenvolvimento.
- **Lombok**: Redução de código boilerplate com anotações úteis (como getters, setters e construtores).
- **Spring Security**: Framework de segurança do Spring para autenticação e autorização.
- 
  [**JJWT API**](https://mvnrepository.com/artifact/io.jsonwebtoken/jjwt-api)
-   
  [**JJWT IMPL**](https://mvnrepository.com/artifact/io.jsonwebtoken/jjwt-impl)
-   
  [**JJWT Jackson**](https://mvnrepository.com/artifact/io.jsonwebtoken/jjwt-jackson)


## Passo a Passo para Implementar Autenticação com JWT

A seguir está um guia completo para implementar autenticação com JWT utilizando Spring Boot, seguindo boas práticas de organização e segurança.
---

### 1. Criar as Entidades

No pacote `models` (ou `entities`), crie as seguintes classes:

- **User**: representa o usuário do sistema.
- **Role**: representa os papéis (roles) atribuídos aos usuários.

Além disso, defina um enumerador:

- **ERole**: define os papéis disponíveis no sistema, como `ADMIN` e `USER`.

Para acesso ao banco de dados, crie um repositório:

- **UserRepository**: interface responsável por operações com a entidade `User`.

---

### 2. Implementar Interfaces do Spring Security

Crie um pacote chamado `security.userdetails` para organizar as classes responsáveis pelos detalhes do usuário.

Implemente as interfaces:

- **UserDetails**: representa os dados do usuário, como nome de usuário, senha e permissões.
- **UserDetailsService**: fornece um método chamado `loadUserByUsername()` que carrega os detalhes do usuário com base no nome de usuário fornecido. Este método é utilizado pelo Spring Security durante o processo de autenticação.

---

### 3. Configurar Criação e Validação do Token JWT

Crie um pacote chamado `security.jwt` e dentro dele:

- Crie uma classe utilitária chamada `JwtUtil`, anotada como service.

Essa classe deve ser responsável por:

- Gerar tokens JWT.
- Validar tokens recebidos.
- Extrair informações dos tokens, como o nome do usuário.

No arquivo `application.properties`, adicione duas variáveis de ambiente:

- `api.app.jwtSecret`: chave secreta para assinar o token.
- `api.app.jwtExpirationMs`: tempo de expiração do token (em milissegundos).

Para gerar uma chave segura, utilize o comando no terminal Linux:
```bash
openssl rand -base64 64
```

### 4. Criar Filtro para Autenticação por Requisição

Implemente um filtro chamado `AuthTokenFilter`, que estende a classe `OncePerRequestFilter`.

Esse filtro será executado **uma vez por requisição** e tem as seguintes responsabilidades:

1. Interceptar todas as requisições HTTP.
2. Verificar se há um token JWT no cabeçalho `Authorization`.
3. Validar o token JWT.
4. Se válido, autenticar o usuário no contexto de segurança do Spring.

---

### 5. Lidar com Requisições Não Autorizadas (Opcional)

Implemente uma classe que estenda `AuthenticationEntryPoint` para lidar com tentativas de acesso não autorizadas.

Este componente é chamado automaticamente quando:

- Um cliente **não autenticado** tenta acessar uma rota protegida.
- É necessário retornar uma resposta **401 Unauthorized** e registrar o erro.

---

### 6. Criar a Configuração de Segurança

No pacote `security.config`, crie uma classe chamada `SecurityConfiguration`.

Anote a classe com:

- `@Configuration`: indica que é uma classe de configuração do Spring.
- `@EnableWebSecurity`: ativa a segurança da web no projeto Spring Boot.

Nesta configuração, defina:

- Os endpoints públicos (sem autenticação).
- Os endpoints protegidos (com autenticação).
- Os endpoints com acesso restrito por papel (como admin).

Implemente os seguintes métodos:

- `securityFilterChain`: define as regras de autorização para os endpoints.
- `authenticationManager`: fornece uma instância de `AuthenticationManager` para autenticar usuários.
- `passwordEncoder`: retorna uma instância de `PasswordEncoder` usando o algoritmo bcrypt para codificar senhas de forma segura.

---

### 7. Criar as Camadas de Serviço e Controlador

Implemente os componentes que vão interagir diretamente com a lógica de autenticação o **UserService** e **UserController**.

---

## Referências
Este projeto foi desenvolvido com base nos seguintes tutoriais, que serviram como inspiração e guia técnico para a implementação da autenticação com JWT no Spring Boot:

- [Spring Boot JWT Authentication example (by bezkoder.com)](https://www.bezkoder.com/spring-boot-jwt-authentication/)
- [Protegendo sua API REST com Spring Security e autenticando usuários com token JWT (por @felipeacelinoo)](https://medium.com/@felipeacelinoo/protegendo-sua-api-rest-com-spring-security-e-autenticando-usu%C3%A1rios-com-token-jwt-em-uma-aplica%C3%A7%C3%A3o-d70e5b0331f9)

A partir desses materiais, foram feitas adaptações, melhorias e personalizações para atender às necessidades específicas deste projeto.
