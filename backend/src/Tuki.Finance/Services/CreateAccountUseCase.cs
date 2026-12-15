using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Crear una cuenta en el tenant de la sesión (TK-69).</summary>
public sealed class CreateAccountUseCase(
    ITenantContext session,
    ITenantSeeder seeder,
    IAccountRepository accounts,
    TimeProvider time
)
{
    /// <returns>La cuenta creada, o nulo si ya hay otra cuenta activa con ese nombre.</returns>
    public async Task<AccountDetails?> ExecuteAsync(
        string name,
        AccountKind kind,
        long initialBalanceCents,
        bool includeInTotal,
        CancellationToken cancellationToken
    )
    {
        // Antes que nada las semilla: si no, esta cuenta podría quitarle el nombre a una de ellas.
        await seeder.EnsureSeededAsync(cancellationToken);

        var now = time.GetUtcNow();
        var account = new Account
        {
            Id = Guid.CreateVersion7(now),
            TenantId = session.TenantId,
            Name = name,
            Kind = kind,
            InitialBalanceCents = initialBalanceCents,
            IncludeInTotal = includeInTotal,
            CreatedAt = now,
        };

        return await accounts.TryAddAsync(account, cancellationToken)
            ? AccountDetails.From(account, movementsNetCents: 0)
            : null;
    }
}
