# Reglas del backend

Se suman a las del [AGENTS.md](../AGENTS.md) de la raíz.

- .NET 10. Un proyecto por servicio: `Tuki.Gateway`, `Tuki.Identity` y `Tuki.Finance`, más `Tuki.ServiceDefaults` para el código web común. No crees un proyecto por capa.
- En Identity y Finance, las capas `Domain`, `Application`, `Infrastructure` y `Api` se separan por **espacio de nombres** (`Tuki.Identity.Domain`, `Tuki.Finance.Api`...), no por carpeta. Las carpetas ordenan por tipo (`Controllers`, `Dtos`, `Models`, `Services`, `Interfaces`, `Data`); la tabla de qué capa lleva cada una está en [Arquitectura](../docs/arquitectura/arquitectura.md#capas-del-backend). Al crear un archivo, cambia el espacio de nombres que propone el IDE por el de su capa.
- `Api` depende de `Application`; `Infrastructure` implementa las interfaces de `Application`; `Domain` no depende de nada ni referencia EF Core ni ASP.NET.
- El compilador no impide que una capa use otra; lo vigilan los tests de `tests/Tuki.Tests/Architecture`. No los desactives ni los saltes para que pase un cambio.
- Dinero en `long` (centavos), con propiedades y columnas terminadas en `Cents`; nunca `decimal`.
- Los controladores solo llaman a un caso de uso. Sin lógica de negocio en ellos.
- Cada tabla de negocio lleva `tenant_id`. El tenant se obtiene por `ITenantContext` y EF Core aplica un filtro global.
- Cada servicio valida el JWT por sí mismo; no confía solo en el Gateway.
- Un test unitario por caso de uso y el test de aislamiento entre tenants.
- Los cambios de contrato de API se publican en OpenAPI antes de implementarse.
