namespace Tuki.Finance.Domain;

/// <summary>
/// Cuentas con las que empieza cada tenant (TK-35): una por tipo, en cero. Las de personas
/// no tienen una de ejemplo, porque dependen de con quién trate cada uno.
/// </summary>
public static class SeedAccounts
{
    private static readonly (string Name, AccountKind Kind)[] Definitions =
    [
        ("Efectivo", AccountKind.Cash),
        ("Tarjeta", AccountKind.Card),
        ("Billetera digital", AccountKind.DigitalWallet),
    ];

    public static IEnumerable<Account> For(Guid tenantId, DateTimeOffset now) =>
        Definitions.Select(seed => new Account
        {
            Id = Guid.CreateVersion7(now),
            TenantId = tenantId,
            Name = seed.Name,
            Kind = seed.Kind,
            InitialBalanceCents = 0,
            CreatedAt = now,
        });
}
