# Reglas del backend

Se suman a las del [AGENTS.md](../AGENTS.md) de la raíz.

- .NET 10. Proyectos `Tuki.Gateway`, `Tuki.Identity` y `Tuki.Finance`; los dos últimos con capas `Domain`, `Application`, `Infrastructure` y `Api`.
- `Api` depende de `Application`; `Infrastructure` implementa las interfaces de `Application`; `Domain` no depende de nada ni referencia EF Core ni ASP.NET.
- Dinero en `long` (centavos), con propiedades y columnas terminadas en `Cents`; nunca `decimal`.
- Los controladores solo llaman a un caso de uso. Sin lógica de negocio en ellos.
- Cada tabla de negocio lleva `tenant_id`. El tenant se obtiene por `ITenantContext` y EF Core aplica un filtro global.
- Cada servicio valida el JWT por sí mismo; no confía solo en el Gateway.
- Un test unitario por caso de uso y el test de aislamiento entre tenants.
- Los cambios de contrato de API se publican en OpenAPI antes de implementarse.
