# Estrutura de Pacotes (CASI API)

- `br.com.casi.controllers`  
  Controllers REST (API layer)

- `br.com.casi.services`  
  Regras de negócio / casos de uso (service layer)

- `br.com.casi.repositories`  
  Repositórios JPA (data access)

- `br.com.casi.models`  
  Entidades JPA e enums (domain model)

- `br.com.casi.dtos`  
  DTOs de request/response

- `br.com.casi.mappers`  
  Mapeamento DTO <-> Entity (manual)

- `br.com.casi.exceptions`  
  Exceções e handler HTTP

- `br.com.casi.util`  
  Utilitários (CSV, etc.)

- `br.com.casi.services.importacao` / `br.com.casi.controllers.importacao`  
  Importação do legado (CSV)
